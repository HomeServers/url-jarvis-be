package io.hunknownn.urljarvis.adapter.`in`.web.dto.request

import io.hunknownn.urljarvis.domain.url.Tag
import io.hunknownn.urljarvis.domain.url.Url
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class CreateTagRequest(
    @field:NotBlank(message = "태그 이름은 필수입니다")
    @field:Size(max = Tag.MAX_NAME_LENGTH, message = "태그 이름은 30자 이하여야 합니다")
    val name: String = "",
    val color: String? = null
)

/** 이름/색상 부분 수정. null인 필드는 기존 값을 유지한다. */
data class UpdateTagRequest(
    @field:Size(max = Tag.MAX_NAME_LENGTH, message = "태그 이름은 30자 이하여야 합니다")
    val name: String? = null,
    val color: String? = null
)

/** URL에 달 태그 이름 목록. 존재하지 않는 이름은 새 태그로 생성된다. */
data class UrlTagsRequest(
    @field:Size(max = 20, message = "태그는 최대 20개까지 지정할 수 있습니다")
    val tags: List<String> = emptyList()
)

/** null 또는 빈 문자열이면 메모를 삭제한다. */
data class UpdateMemoRequest(
    @field:Size(max = Url.MAX_MEMO_LENGTH, message = "메모는 2000자 이하여야 합니다")
    val memo: String? = null
)
