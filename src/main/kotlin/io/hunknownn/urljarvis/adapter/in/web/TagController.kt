package io.hunknownn.urljarvis.adapter.`in`.web

import io.hunknownn.urljarvis.adapter.`in`.web.dto.request.CreateTagRequest
import io.hunknownn.urljarvis.adapter.`in`.web.dto.request.UpdateTagRequest
import io.hunknownn.urljarvis.adapter.`in`.web.dto.response.ApiResponse
import io.hunknownn.urljarvis.adapter.`in`.web.dto.response.TagResponse
import io.hunknownn.urljarvis.adapter.`in`.web.dto.response.TagWithCountResponse
import io.hunknownn.urljarvis.application.port.`in`.ManageTagUseCase
import io.hunknownn.urljarvis.infrastructure.security.AuthenticatedUser
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/tags")
class TagController(
    private val manageTagUseCase: ManageTagUseCase
) {
    /** 사용자의 전체 태그 목록. URL 개수가 많은 순으로 정렬된다. */
    @GetMapping
    fun getTags(): ResponseEntity<ApiResponse<List<TagWithCountResponse>>> {
        val tags = manageTagUseCase.getTags(AuthenticatedUser.getId())
        return ResponseEntity.ok(ApiResponse.ok(tags.map { TagWithCountResponse.from(it) }))
    }

    @PostMapping
    fun createTag(
        @RequestBody @Valid request: CreateTagRequest
    ): ResponseEntity<ApiResponse<TagResponse>> {
        val tag = manageTagUseCase.createTag(AuthenticatedUser.getId(), request.name, request.color)
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.ok(TagResponse.from(tag)))
    }

    @PatchMapping("/{id}")
    fun updateTag(
        @PathVariable id: Long,
        @RequestBody @Valid request: UpdateTagRequest
    ): ResponseEntity<ApiResponse<TagResponse>> {
        val tag = manageTagUseCase.updateTag(AuthenticatedUser.getId(), id, request.name, request.color)
        return ResponseEntity.ok(ApiResponse.ok(TagResponse.from(tag)))
    }

    /** 태그 삭제. 연결된 URL에서도 함께 제거된다 (URL 자체는 남는다). */
    @DeleteMapping("/{id}")
    fun deleteTag(@PathVariable id: Long): ResponseEntity<Void> {
        manageTagUseCase.deleteTag(AuthenticatedUser.getId(), id)
        return ResponseEntity.noContent().build()
    }
}
