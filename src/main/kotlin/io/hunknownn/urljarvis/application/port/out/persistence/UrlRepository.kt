package io.hunknownn.urljarvis.application.port.out.persistence

import io.hunknownn.urljarvis.domain.url.CrawlStatus
import io.hunknownn.urljarvis.domain.url.Url
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface UrlRepository {
    fun save(url: Url): Url
    fun findById(id: Long): Url?
    fun findByUserIdAndUrl(userId: Long, url: String): Url?
    fun findByUserId(userId: Long, pageable: Pageable): Page<Url>

    /** 주어진 태그를 모두 가진 URL만 조회 (AND 조건) */
    fun findByUserIdAndAllTagNames(userId: Long, tagNames: Collection<String>, pageable: Pageable): Page<Url>
    fun findByIdAndUserId(id: Long, userId: Long): Url?
    fun deleteById(id: Long)
    fun updateStatus(id: Long, status: CrawlStatus, failReason: String? = null)

    /** 메모만 갱신 (null이면 삭제) */
    fun updateMemo(id: Long, memo: String?)
}
