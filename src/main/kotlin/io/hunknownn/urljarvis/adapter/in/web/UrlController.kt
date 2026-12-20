package io.hunknownn.urljarvis.adapter.`in`.web

import io.hunknownn.urljarvis.adapter.`in`.web.dto.request.RegisterUrlRequest
import io.hunknownn.urljarvis.adapter.`in`.web.dto.request.UpdateMemoRequest
import io.hunknownn.urljarvis.adapter.`in`.web.dto.request.UrlTagsRequest
import io.hunknownn.urljarvis.adapter.`in`.web.dto.response.ApiResponse
import io.hunknownn.urljarvis.adapter.`in`.web.dto.response.TagResponse
import io.hunknownn.urljarvis.adapter.`in`.web.dto.response.UrlResponse
import io.hunknownn.urljarvis.application.port.`in`.ManageTagUseCase
import io.hunknownn.urljarvis.application.port.`in`.ManageUrlUseCase
import io.hunknownn.urljarvis.application.port.`in`.RegisterUrlUseCase
import io.hunknownn.urljarvis.domain.url.Url
import io.hunknownn.urljarvis.infrastructure.security.AuthenticatedUser
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/urls")
class UrlController(
    private val registerUrlUseCase: RegisterUrlUseCase,
    private val manageUrlUseCase: ManageUrlUseCase,
    private val manageTagUseCase: ManageTagUseCase
) {
    @PostMapping
    fun register(
        @RequestBody @Valid request: RegisterUrlRequest
    ): ResponseEntity<ApiResponse<UrlResponse>> {
        val url = registerUrlUseCase.register(AuthenticatedUser.getId(), request.url)
        return ResponseEntity.status(HttpStatus.ACCEPTED)
            .body(ApiResponse.ok(UrlResponse.from(url)))
    }

    /** [tags]가 주어지면 해당 태그를 모두 가진 URL만 조회한다 (예: ?tags=kotlin,백엔드) */
    @GetMapping
    fun getUrls(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int,
        @RequestParam(required = false) tags: List<String>?
    ): ResponseEntity<ApiResponse<Map<String, Any>>> {
        val userId = AuthenticatedUser.getId()
        val urlPage = manageUrlUseCase.getUrls(userId, page, size, tags ?: emptyList())
        val response = mapOf(
            "content" to withTags(urlPage.content),
            "page" to urlPage.number,
            "size" to urlPage.size,
            "totalElements" to urlPage.totalElements,
            "totalPages" to urlPage.totalPages
        )
        return ResponseEntity.ok(ApiResponse.ok(response))
    }

    @GetMapping("/{id}")
    fun getUrl(@PathVariable id: Long): ResponseEntity<ApiResponse<UrlResponse>> {
        val userId = AuthenticatedUser.getId()
        val url = manageUrlUseCase.getUrl(userId, id)
        return ResponseEntity.ok(ApiResponse.ok(UrlResponse.from(url, manageTagUseCase.getUrlTags(userId, id))))
    }

    @DeleteMapping("/{id}")
    fun deleteUrl(@PathVariable id: Long): ResponseEntity<Void> {
        manageUrlUseCase.deleteUrl(AuthenticatedUser.getId(), id)
        return ResponseEntity.noContent().build()
    }

    @PostMapping("/{id}/recrawl")
    fun recrawlUrl(@PathVariable id: Long): ResponseEntity<ApiResponse<UrlResponse>> {
        val userId = AuthenticatedUser.getId()
        val url = manageUrlUseCase.recrawlUrl(userId, id)
        return ResponseEntity.accepted()
            .body(ApiResponse.ok(UrlResponse.from(url, manageTagUseCase.getUrlTags(userId, id))))
    }

    /** 메모 저장/수정/삭제 (memo가 null이거나 빈 문자열이면 삭제) */
    @PutMapping("/{id}/memo")
    fun updateMemo(
        @PathVariable id: Long,
        @RequestBody @Valid request: UpdateMemoRequest
    ): ResponseEntity<ApiResponse<UrlResponse>> {
        val userId = AuthenticatedUser.getId()
        val url = manageUrlUseCase.updateMemo(userId, id, request.memo)
        return ResponseEntity.ok(ApiResponse.ok(UrlResponse.from(url, manageTagUseCase.getUrlTags(userId, id))))
    }

    /** URL의 태그를 요청한 목록으로 통째로 교체 */
    @PutMapping("/{id}/tags")
    fun setTags(
        @PathVariable id: Long,
        @RequestBody @Valid request: UrlTagsRequest
    ): ResponseEntity<ApiResponse<List<TagResponse>>> {
        val tags = manageTagUseCase.setUrlTags(AuthenticatedUser.getId(), id, request.tags)
        return ResponseEntity.ok(ApiResponse.ok(tags.map { TagResponse.from(it) }))
    }

    /** URL에 태그 추가 (기존 태그는 유지) */
    @PostMapping("/{id}/tags")
    fun addTags(
        @PathVariable id: Long,
        @RequestBody @Valid request: UrlTagsRequest
    ): ResponseEntity<ApiResponse<List<TagResponse>>> {
        val tags = manageTagUseCase.addUrlTags(AuthenticatedUser.getId(), id, request.tags)
        return ResponseEntity.ok(ApiResponse.ok(tags.map { TagResponse.from(it) }))
    }

    /** URL에서 태그 연결 해제 (태그 자체는 남는다) */
    @DeleteMapping("/{id}/tags/{tagId}")
    fun removeTag(
        @PathVariable id: Long,
        @PathVariable tagId: Long
    ): ResponseEntity<ApiResponse<List<TagResponse>>> {
        val tags = manageTagUseCase.removeUrlTag(AuthenticatedUser.getId(), id, tagId)
        return ResponseEntity.ok(ApiResponse.ok(tags.map { TagResponse.from(it) }))
    }

    /** 목록 조회 시 URL별 태그를 한 번에 붙인다 (N+1 방지) */
    private fun withTags(urls: List<Url>): List<UrlResponse> {
        val tagsByUrlId = manageTagUseCase.getTagsByUrlIds(urls.map { it.id })
        return urls.map { UrlResponse.from(it, tagsByUrlId[it.id] ?: emptyList()) }
    }
}
