package io.hunknownn.urljarvis.adapter.`in`.web

import io.hunknownn.urljarvis.adapter.`in`.web.dto.request.AddTagsRequest
import io.hunknownn.urljarvis.adapter.`in`.web.dto.response.ApiResponse
import io.hunknownn.urljarvis.adapter.`in`.web.dto.response.TagResponse
import io.hunknownn.urljarvis.application.port.`in`.ManageTagUseCase
import io.hunknownn.urljarvis.infrastructure.security.AuthenticatedUser
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api")
class TagController(
    private val manageTagUseCase: ManageTagUseCase,
) {
    @GetMapping("/tags")
    fun getTags(): ResponseEntity<ApiResponse<List<TagResponse>>> {
        val tags = manageTagUseCase.getTags(AuthenticatedUser.getId())
            .map { TagResponse.from(it) }
        return ResponseEntity.ok(ApiResponse.ok(tags))
    }

    @PostMapping("/urls/{urlId}/tags")
    fun addTagsToUrl(
        @PathVariable urlId: Long,
        @RequestBody @Valid request: AddTagsRequest,
    ): ResponseEntity<ApiResponse<List<TagResponse>>> {
        val tags = manageTagUseCase.addTagsToUrl(AuthenticatedUser.getId(), urlId, request.tags)
            .map { TagResponse(id = it.id, name = it.name, color = it.color) }
        return ResponseEntity.ok(ApiResponse.ok(tags))
    }

    @DeleteMapping("/urls/{urlId}/tags/{tagId}")
    fun removeTagFromUrl(
        @PathVariable urlId: Long,
        @PathVariable tagId: Long,
    ): ResponseEntity<ApiResponse<List<TagResponse>>> {
        val tags = manageTagUseCase.removeTagFromUrl(AuthenticatedUser.getId(), urlId, tagId)
            .map { TagResponse(id = it.id, name = it.name, color = it.color) }
        return ResponseEntity.ok(ApiResponse.ok(tags))
    }
}
