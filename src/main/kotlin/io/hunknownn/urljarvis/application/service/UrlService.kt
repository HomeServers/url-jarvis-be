package io.hunknownn.urljarvis.application.service

import io.hunknownn.urljarvis.adapter.`in`.web.exception.UrlNotFoundException
import io.hunknownn.urljarvis.application.port.`in`.ManageUrlUseCase
import io.hunknownn.urljarvis.application.port.`in`.RegisterUrlUseCase
import io.hunknownn.urljarvis.application.port.out.embedding.EmbeddingClient
import io.hunknownn.urljarvis.application.port.out.event.CrawlEventPublisher
import io.hunknownn.urljarvis.application.port.out.persistence.UrlChunkRepository
import io.hunknownn.urljarvis.application.port.out.persistence.UrlRepository
import io.hunknownn.urljarvis.domain.url.CrawlStatus
import io.hunknownn.urljarvis.domain.url.Tag
import io.hunknownn.urljarvis.domain.url.Url
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.net.URI
import java.time.LocalDateTime

@Service
class UrlService(
    private val urlRepository: UrlRepository,
    private val urlChunkRepository: UrlChunkRepository,
    private val crawlEventPublisher: CrawlEventPublisher,
    private val embeddingClient: EmbeddingClient
) : RegisterUrlUseCase, ManageUrlUseCase {

    private val log = LoggerFactory.getLogger(javaClass)

    @Transactional
    override fun register(userId: Long, url: String): Url {
        val existing = urlRepository.findByUserIdAndUrl(userId, url)
        if (existing != null) {
            throw io.hunknownn.urljarvis.adapter.`in`.web.exception.UrlDuplicateException(existing.id)
        }

        val domain = URI.create(url).host ?: throw IllegalArgumentException("Invalid URL: $url")

        val saved = urlRepository.save(
            Url(userId = userId, url = url, domain = domain)
        )

        crawlEventPublisher.publishCrawlRequested(saved.id)
        log.info("URL 등록: id={}, url={}, domain={}", saved.id, url, domain)
        return saved
    }

    override fun getUrls(userId: Long, page: Int, size: Int, tagNames: List<String>): Page<Url> {
        val normalizedTags = tagNames.mapNotNull { runCatching { Tag.normalizeName(it) }.getOrNull() }
        if (normalizedTags.isEmpty()) {
            val pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt", "id"))
            return urlRepository.findByUserId(userId, pageable)
        }
        return urlRepository.findByUserIdAndAllTagNames(userId, normalizedTags, PageRequest.of(page, size))
    }

    override fun getUrl(userId: Long, urlId: Long): Url =
        urlRepository.findByIdAndUserId(urlId, userId)
            ?: throw UrlNotFoundException(urlId)

    @Transactional
    override fun deleteUrl(userId: Long, urlId: Long) {
        val url = urlRepository.findByIdAndUserId(urlId, userId)
            ?: throw UrlNotFoundException(urlId)
        urlChunkRepository.deleteByUrlId(url.id)
        urlRepository.deleteById(url.id)
        log.info("URL 삭제: id={}, url={}", url.id, url.url)
    }

    @Transactional
    override fun recrawlUrl(userId: Long, urlId: Long): Url {
        val url = urlRepository.findByIdAndUserId(urlId, userId)
            ?: throw UrlNotFoundException(urlId)
        if (url.status == CrawlStatus.CRAWLING) {
            throw io.hunknownn.urljarvis.adapter.`in`.web.exception.UrlCrawlingInProgressException(urlId)
        }
        // 기존 본문 청크는 재크롤링이 성공했을 때 파이프라인에서 교체한다 (실패해도 검색 유지)
        urlRepository.updateStatus(url.id, CrawlStatus.PENDING)
        crawlEventPublisher.publishCrawlRequested(url.id)
        log.info("URL 재크롤링 요청: id={}, url={}", url.id, url.url)
        return url.copy(status = CrawlStatus.PENDING)
    }

    @Transactional
    override fun updateMemo(userId: Long, urlId: Long, memo: String?): Url {
        val url = urlRepository.findByIdAndUserId(urlId, userId)
            ?: throw UrlNotFoundException(urlId)

        val trimmed = memo?.trim()?.takeIf { it.isNotEmpty() }
        require(trimmed == null || trimmed.length <= Url.MAX_MEMO_LENGTH) {
            "메모는 ${Url.MAX_MEMO_LENGTH}자 이하여야 합니다"
        }

        // 행 전체를 저장하면 동시에 진행 중인 크롤링 결과(상태, 제목)를 덮어쓰므로 메모만 갱신한다
        urlRepository.updateMemo(urlId, trimmed)
        reindexMemo(urlId, trimmed)
        log.info("메모 수정: urlId={}, {}자", urlId, trimmed?.length ?: 0)
        return url.copy(memo = trimmed, updatedAt = LocalDateTime.now())
    }

    /**
     * 메모를 별도 청크로 임베딩해 시맨틱 검색 대상에 포함시킨다.
     * 임베딩 서버 장애로 메모 저장 자체가 실패하면 안 되므로 색인 실패는 로그만 남긴다.
     */
    private fun reindexMemo(urlId: Long, memo: String?) {
        try {
            if (memo == null) {
                urlChunkRepository.deleteMemoChunk(urlId)
                return
            }
            val content = "$MEMO_CHUNK_PREFIX$memo"
            urlChunkRepository.upsertMemoChunk(urlId, content, embeddingClient.embed(content))
        } catch (e: Exception) {
            log.warn("메모 색인 실패 (메모 자체는 저장됨): urlId={}, reason={}", urlId, e.message)
        }
    }

    companion object {
        /** 검색 결과에서 본문 청크와 구분하기 위한 메모 청크 접두사 */
        private const val MEMO_CHUNK_PREFIX = "[메모] "
    }
}
