package io.hunknownn.urljarvis.domain.url

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals

class TagTest {
    @Test
    fun `태그 이름은 공백과 대소문자를 정규화한다`() {
        assertEquals("spring boot", Tag.normalizeName("  Spring   Boot "))
    }

    @Test
    fun `빈 이름과 30자 초과 이름은 거부한다`() {
        assertThrows<IllegalArgumentException> { Tag.normalizeName("   ") }
        assertThrows<IllegalArgumentException> { Tag.normalizeName("a".repeat(Tag.MAX_NAME_LENGTH + 1)) }
    }
}
