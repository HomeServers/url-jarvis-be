package io.hunknownn.urljarvis.adapter.`in`.web.dto.request

import jakarta.validation.constraints.NotBlank

data class SearchRequest(
    @field:NotBlank(message = "검색어는 필수입니다")
    val query: String = "",
    val topK: Int = 5,
    /** 지정하면 해당 태그를 모두 가진 URL로 검색 범위를 좁힌다 (전체 검색에만 적용) */
    val tags: List<String> = emptyList()
)
