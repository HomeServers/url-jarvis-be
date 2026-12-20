package io.hunknownn.urljarvis.application.port.`in`

import io.hunknownn.urljarvis.domain.url.Tag
import io.hunknownn.urljarvis.domain.url.TagWithCount

/** 태그 관리 + URL-태그 연결 Input Port */
interface ManageTagUseCase {
    /** 사용자의 전체 태그 목록 (URL 개수 포함) */
    fun getTags(userId: Long): List<TagWithCount>

    /** 특정 URL에 달린 태그 */
    fun getUrlTags(userId: Long, urlId: Long): List<Tag>

    /** 여러 URL의 태그를 한 번에 조회 (목록 화면의 N+1 방지) */
    fun getTagsByUrlIds(urlIds: Collection<Long>): Map<Long, List<Tag>>

    fun createTag(userId: Long, name: String, color: String? = null): Tag

    /** 태그 이름/색상 변경. null인 필드는 유지한다. */
    fun updateTag(userId: Long, tagId: Long, name: String? = null, color: String? = null): Tag

    /** 태그 삭제. 연결된 url_tags는 FK CASCADE로 함께 지워진다. */
    fun deleteTag(userId: Long, tagId: Long)

    /** URL의 태그를 주어진 이름 목록으로 교체한다. 없는 태그는 새로 만든다. */
    fun setUrlTags(userId: Long, urlId: Long, tagNames: List<String>): List<Tag>

    /** URL에 태그를 추가한다. 없는 태그는 새로 만든다. */
    fun addUrlTags(userId: Long, urlId: Long, tagNames: List<String>): List<Tag>

    /** URL에서 태그 연결만 해제한다 (태그 자체는 남는다). */
    fun removeUrlTag(userId: Long, urlId: Long, tagId: Long): List<Tag>
}
