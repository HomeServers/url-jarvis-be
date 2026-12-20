package io.hunknownn.urljarvis.domain.url

import java.time.LocalDateTime

data class Url(
    val id: Long = 0,
    val userId: Long,
    val url: String,
    val title: String? = null,
    val description: String? = null,
    val thumbnail: String? = null,
    val domain: String,
    val status: CrawlStatus = CrawlStatus.PENDING,
    val failReason: String? = null,
    /** 사용자가 직접 남긴 코멘트. 검색 시 별도 청크로 임베딩된다. */
    val memo: String? = null,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
) {
    companion object {
        const val MAX_MEMO_LENGTH = 2000
    }
}
