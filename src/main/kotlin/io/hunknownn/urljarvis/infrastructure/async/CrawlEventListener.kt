package io.hunknownn.urljarvis.infrastructure.async

import io.hunknownn.urljarvis.application.service.CrawlPipelineService
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Component
import org.springframework.transaction.event.TransactionPhase
import org.springframework.transaction.event.TransactionalEventListener

@Component
class CrawlEventListener(
    private val crawlPipelineService: CrawlPipelineService
) {
    private val log = LoggerFactory.getLogger(javaClass)

    /**
     * URL 저장 트랜잭션이 커밋된 뒤에 실행한다.
     * 커밋 전에 비동기로 시작하면 새 URL이 아직 조회되지 않아 PENDING에 멈출 수 있다.
     */
    @Async("crawlExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    fun handleCrawlRequested(event: CrawlRequestedEvent) {
        log.info("Received crawl event for URL ID: {}", event.urlId)
        crawlPipelineService.executePipeline(event.urlId)
    }
}
