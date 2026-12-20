package io.hunknownn.urljarvis.domain.tag

data class Tag(
    val id: Long = 0,
    val userId: Long,
    val name: String,
    val color: String? = null,
    val urlCount: Int = 0,
)
