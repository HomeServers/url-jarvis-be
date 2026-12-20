package io.hunknownn.urljarvis.application.service

import io.hunknownn.urljarvis.application.port.out.crawling.CrawlResult
import io.hunknownn.urljarvis.application.port.out.crawling.WebCrawler
import io.hunknownn.urljarvis.application.port.out.embedding.EmbeddingClient
import io.hunknownn.urljarvis.application.port.out.persistence.UrlChunkRepository
import io.hunknownn.urljarvis.application.port.out.persistence.UrlRepository
import io.hunknownn.urljarvis.domain.url.CrawlStatus
import io.hunknownn.urljarvis.domain.url.Url
import io.hunknownn.urljarvis.infrastructure.config.ChunkingProperties
import io.hunknownn.urljarvis.infrastructure.config.CrawlDebugProperties
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.mockingDetails
import org.mockito.Mockito.`when`
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CrawlPipelineServiceTest {
    private val urlRepository = mock(UrlRepository::class.java)
    private val chunkRepository = mock(UrlChunkRepository::class.java)
    private val embeddingClient = object : EmbeddingClient {
        override fun embed(text: String) = floatArrayOf(1f)
        override fun embedBatch(texts: List<String>, batchIndex: Int, totalBatches: Int) = texts.map { embed(it) }
    }

    private fun runPipeline(crawler: WebCrawler) {
        `when`(urlRepository.findById(1L)).thenReturn(Url(id = 1, userId = 1, url = "https://a.com", domain = "a.com"))
        CrawlPipelineService(
            urlRepository, chunkRepository, crawler,
            TextChunkingService(ChunkingProperties()), embeddingClient, CrawlDebugProperties()
        ).executePipeline(1L)
    }

    private fun chunkCalls() = mockingDetails(chunkRepository).invocations.map { it.method.name }

    private fun lastStatus() = mockingDetails(urlRepository).invocations
        .last { it.method.name == "updateStatus" }.arguments[1]

    @Test
    fun `크롤링이 실패하면 기존 청크를 건드리지 않는다`() {
        runPipeline(object : WebCrawler {
            override fun crawl(url: String): CrawlResult = throw RuntimeException("410")
        })

        assertTrue(chunkCalls().isEmpty())
        assertEquals(CrawlStatus.FAILED, lastStatus())
    }

    @Test
    fun `크롤링이 성공하면 본문 청크만 지우고 새로 저장한다`() {
        runPipeline(object : WebCrawler {
            override fun crawl(url: String) = CrawlResult("본문 내용입니다. 충분히 긴 문장입니다.", "제목", null)
        })

        assertEquals(listOf("deleteContentChunksByUrlId", "saveAll"), chunkCalls())
        assertEquals(CrawlStatus.CRAWLED, lastStatus())
    }
}
