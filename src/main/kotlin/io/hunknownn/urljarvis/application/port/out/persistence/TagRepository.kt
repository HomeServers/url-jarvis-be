package io.hunknownn.urljarvis.application.port.out.persistence

import io.hunknownn.urljarvis.domain.tag.Tag

interface TagRepository {
    fun findByUserId(userId: Long): List<Tag>
    fun findTagsWithUrlCount(userId: Long): List<Tag>
    fun findByUserIdAndName(userId: Long, name: String): Tag?
    fun findByIdAndUserId(id: Long, userId: Long): Tag?
    fun save(tag: Tag): Tag
}
