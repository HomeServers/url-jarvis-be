package io.hunknownn.urljarvis.application.service

import io.hunknownn.urljarvis.application.port.`in`.SearchUseCase
import io.hunknownn.urljarvis.application.port.`in`.SearchUseCase.SearchAnswer
import io.hunknownn.urljarvis.application.port.out.embedding.EmbeddingClient
import io.hunknownn.urljarvis.application.port.out.llm.LlmClient
import io.hunknownn.urljarvis.application.port.out.persistence.TagRepository
import io.hunknownn.urljarvis.application.port.out.persistence.UrlChunkRepository
import io.hunknownn.urljarvis.domain.search.SearchResult
import io.hunknownn.urljarvis.domain.url.Tag
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import kotlin.system.measureTimeMillis

/**
 * 하이브리드 검색 서비스.
 * 쿼리 임베딩 → 벡터 + 키워드 RRF 하이브리드 검색 → top-K 청크 컨텍스트 구성 → LLM 답변 생성.
 */
@Service
class SearchService(
    private val embeddingClient: EmbeddingClient,
    private val urlChunkRepository: UrlChunkRepository,
    private val tagRepository: TagRepository,
    private val llmClient: LlmClient
) : SearchUseCase {

    private val log = LoggerFactory.getLogger(javaClass)

    override fun searchAll(userId: Long, query: String, topK: Int, tagNames: List<String>): SearchAnswer {
        log.info("전체 검색 시작: userId={}, query='{}', topK={}, tags={}", userId, query, topK, tagNames)

        // 태그 필터가 있으면 대상 URL을 먼저 좁힌다. 해당하는 URL이 없으면 검색을 건너뛴다.
        val urlIdFilter = resolveTagFilter(userId, tagNames)
        if (urlIdFilter != null && urlIdFilter.isEmpty()) {
            log.info("태그 조건에 맞는 URL 없음: tags={}", tagNames)
            return SearchAnswer(answer = "해당 태그가 달린 URL이 없습니다.", sources = emptyList())
        }

        val queryEmbedding: FloatArray
        val embedTime = measureTimeMillis {
            queryEmbedding = embeddingClient.embed(query)
        }
        log.info("[임베딩] {}ms", embedTime)

        val results: List<SearchResult>
        val searchTime = measureTimeMillis {
            results = urlChunkRepository.searchByUserId(userId, queryEmbedding, query, topK, urlIdFilter)
        }
        log.info("[하이브리드 검색] {}ms - {}건 (최고 점수: {})", searchTime, results.size, results.firstOrNull()?.score ?: 0.0)

        return buildAnswer(query, results)
    }

    override fun searchByUrl(userId: Long, urlId: Long, query: String, topK: Int): SearchAnswer {
        log.info("URL 내 검색 시작: userId={}, urlId={}, query='{}', topK={}", userId, urlId, query, topK)

        val queryEmbedding: FloatArray
        val embedTime = measureTimeMillis {
            queryEmbedding = embeddingClient.embed(query)
        }
        log.info("[임베딩] {}ms", embedTime)

        val results: List<SearchResult>
        val searchTime = measureTimeMillis {
            results = urlChunkRepository.searchByUrlId(urlId, queryEmbedding, query, topK)
        }
        log.info("[하이브리드 검색] {}ms - {}건 (최고 점수: {})", searchTime, results.size, results.firstOrNull()?.score ?: 0.0)

        return buildAnswer(query, results)
    }

    /** 태그 이름 목록을 URL id 집합으로 변환한다. 필터가 없으면 null(= 전체 대상). */
    private fun resolveTagFilter(userId: Long, tagNames: List<String>): List<Long>? {
        val normalized = tagNames.mapNotNull { runCatching { Tag.normalizeName(it) }.getOrNull() }
        if (normalized.isEmpty()) return null
        return tagRepository.findUrlIdsHavingAllTags(userId, normalized)
    }

    private fun buildAnswer(query: String, results: List<SearchResult>): SearchAnswer {
        if (results.isEmpty()) {
            log.warn("검색 결과 없음: query='{}'", query)
            return SearchAnswer(
                answer = "관련된 정보를 찾을 수 없습니다.",
                sources = emptyList()
            )
        }

        val maxScore = results.maxOf { it.score }
        val normalizedResults = if (maxScore > 0) {
            results.map { it.copy(score = it.score / maxScore) }
        } else {
            results
        }

        val context = normalizedResults.groupBy { it.urlId }.entries.mapIndexed { i, (_, chunks) ->
            val first = chunks.first()
            val contents = chunks.mapIndexed { j, c ->
                "${j + 1}. ${c.matchedChunkContent}"
            }.joinToString("\n")
            "[출처 ${i + 1}]\nURL: ${first.url}\n제목: ${first.title ?: "없음"}\n\n$contents"
        }.joinToString("\n\n")

        val answer: String
        val llmTime = measureTimeMillis {
            answer = llmClient.generate(query, context)
        }
        log.info("[LLM] {}ms - answer={}자", llmTime, answer.length)
        log.info("[검색 완료] query='{}', sources={}건", query, normalizedResults.size)

        return SearchAnswer(answer = answer, sources = normalizedResults)
    }
}
