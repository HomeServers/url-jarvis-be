package io.hunknownn.urljarvis.domain.url

import java.time.LocalDateTime

/**
 * 사용자별 태그. URL을 카테고리로 묶는 데 사용한다.
 *
 * name은 항상 [normalizeName]을 통과한 값으로 저장되며, (userId, name)에 UNIQUE 제약이 걸려 있다.
 */
data class Tag(
    val id: Long = 0,
    val userId: Long,
    val name: String,
    val color: String? = null,
    val createdAt: LocalDateTime = LocalDateTime.now()
) {
    companion object {
        const val MAX_NAME_LENGTH = 30

        private val CONSECUTIVE_WHITESPACE = Regex("\\s+")

        /**
         * 태그 이름 정규화: 앞뒤 공백 제거 → 연속 공백 1칸 → 소문자.
         * "Kotlin"과 "kotlin"이 별도 태그로 중복 생성되는 것을 막는다.
         */
        fun normalizeName(raw: String): String {
            val normalized = raw.trim().replace(CONSECUTIVE_WHITESPACE, " ").lowercase()
            require(normalized.isNotEmpty()) { "태그 이름은 비어 있을 수 없습니다" }
            require(normalized.length <= MAX_NAME_LENGTH) { "태그 이름은 ${MAX_NAME_LENGTH}자 이하여야 합니다" }
            return normalized
        }
    }
}

/** 태그 + 해당 태그가 달린 URL 개수 (태그 목록 화면용) */
data class TagWithCount(
    val tag: Tag,
    val urlCount: Long
)
