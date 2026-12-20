package io.hunknownn.urljarvis.adapter.`in`.web.dto.request

import jakarta.validation.constraints.NotEmpty

data class AddTagsRequest(
    @field:NotEmpty
    val tags: List<String>,
)
