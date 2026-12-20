package io.hunknownn.urljarvis.application.port.out.persistence

import io.hunknownn.urljarvis.domain.url.Tag
import io.hunknownn.urljarvis.domain.url.TagWithCount

/**
 * 태그 저장/조회 + URL-태그 연결 Output Port.
 *
 * 태그는 사용자별로 독립적이며, name은 정규화된 값(소문자)으로 저장된다.
 */
interface TagRepository {
    fun save(tag: Tag): Tag
    fun findByIdAndUserId(id: Long, userId: Long): Tag?
    fun findByUserIdAndName(userId: Long, name: String): Tag?
    fun findByUserIdAndNames(userId: Long, names: Collection<String>): List<Tag>
    fun findAllByUserIdWithCount(userId: Long): List<TagWithCount>
    fun deleteById(id: Long)

    /** 특정 URL에 달린 태그 목록 */
    fun findTagsByUrlId(urlId: Long): List<Tag>

    /** 여러 URL의 태그를 한 번에 조회 (목록 화면의 N+1 방지) */
    fun findTagsByUrlIds(urlIds: Collection<Long>): Map<Long, List<Tag>>

    /** 주어진 태그를 *모두* 가진 URL id 목록 (AND 조건 필터링) */
    fun findUrlIdsHavingAllTags(userId: Long, tagNames: Collection<String>): List<Long>

    fun attach(urlId: Long, tagId: Long)
    fun detach(urlId: Long, tagId: Long)

    /** URL에 달린 태그 연결을 주어진 목록으로 교체 */
    fun replaceUrlTags(urlId: Long, tagIds: Collection<Long>)
}
