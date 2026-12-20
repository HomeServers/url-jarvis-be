package io.hunknownn.urljarvis.adapter.`in`.web.dto.response

import io.hunknownn.urljarvis.domain.url.Tag
import io.hunknownn.urljarvis.domain.url.TagWithCount

data class TagResponse(
    val id: Long,
    val name: String,
    val color: String?
) {
    companion object {
        fun from(tag: Tag): TagResponse = TagResponse(
            id = tag.id,
            name = tag.name,
            color = tag.color
        )
    }
}

/** 태그 목록 화면용. 해당 태그가 달린 URL 개수를 함께 내려준다. */
data class TagWithCountResponse(
    val id: Long,
    val name: String,
    val color: String?,
    val urlCount: Long
) {
    companion object {
        fun from(source: TagWithCount): TagWithCountResponse = TagWithCountResponse(
            id = source.tag.id,
            name = source.tag.name,
            color = source.tag.color,
            urlCount = source.urlCount
        )
    }
}
