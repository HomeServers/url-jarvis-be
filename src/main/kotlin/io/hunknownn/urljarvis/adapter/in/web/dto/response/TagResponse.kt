package io.hunknownn.urljarvis.adapter.`in`.web.dto.response

import io.hunknownn.urljarvis.domain.tag.Tag

data class TagResponse(
    val id: Long,
    val name: String,
    val color: String? = null,
    val urlCount: Int = 0,
) {
    companion object {
        fun from(tag: Tag): TagResponse = TagResponse(
            id = tag.id,
            name = tag.name,
            color = tag.color,
            urlCount = tag.urlCount,
        )
    }
}
