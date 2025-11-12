package org.ufku.ii6task

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class ChatMessage(val role: String, val content: String)


@Serializable
data class ChatRequest(
    val model: String,
    val messages: List<ChatMessage>,
    val thinking: Thinking,
    val maxTokens: Int,
    val temperature: Double
)

@Serializable
data class ChatChoice(
    val index: Int? = null,
    val message: ChatMessage? = null,
    @SerialName("finish_reason") val finishReason: String? = null
)

@Serializable
data class UsageInfo(
    val prompt_tokens: Int? = null,
    val completion_tokens: Int? = null,
    val total_tokens: Int? = null
)

@Serializable
data class ChatResponse(
    val choices: List<ChatChoice> = emptyList(),
    val usage: UsageInfo? = null
)

@Serializable
data class Thinking(val type: String)