package io.hunknownn.urljarvis.infrastructure.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "url-jarvis.openai")
data class OpenAiProperties(
    val apiKey: String = "",
    val model: String = "gpt-5.6-luna",
    val maxTokens: Int = 500
)
