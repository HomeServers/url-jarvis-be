package io.hunknownn.urljarvis.application.port.`in`

import io.hunknownn.urljarvis.domain.url.Url
import org.springframework.data.domain.Page

interface ManageUrlUseCase {
    /** [tagNames]가 비어 있지 않으면 해당 태그를 모두 가진 URL만 반환한다 (AND 조건). */
    fun getUrls(userId: Long, page: Int, size: Int, tagNames: List<String> = emptyList()): Page<Url>
    fun getUrl(userId: Long, urlId: Long): Url
    fun deleteUrl(userId: Long, urlId: Long)
    fun recrawlUrl(userId: Long, urlId: Long): Url

    /** 메모 저장/수정/삭제. 빈 문자열이나 null이면 메모를 지운다. */
    fun updateMemo(userId: Long, urlId: Long, memo: String?): Url
}
