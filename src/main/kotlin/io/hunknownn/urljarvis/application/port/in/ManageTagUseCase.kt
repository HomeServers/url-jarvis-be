package io.hunknownn.urljarvis.application.port.`in`

import io.hunknownn.urljarvis.domain.tag.Tag

interface ManageTagUseCase {
    fun getTags(userId: Long): List<Tag>
    fun addTagsToUrl(userId: Long, urlId: Long, tagNames: List<String>): List<Tag>
    fun removeTagFromUrl(userId: Long, urlId: Long, tagId: Long): List<Tag>
}
