package org.ufku.ii6task

import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Path
import io.github.cdimascio.dotenv.dotenv
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.engine.cio.endpoint
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.logging.SIMPLE
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.request.url
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlin.system.measureTimeMillis

class Server {
    private val dotenv = dotenv()
    private val key = dotenv.get("API_KEY")

    private val systemMessage = ChatMessage(
        role = "system",
        content = """
                Ты — помощник, который кратко советует,
                как лучше отдохнуть в любой ситуации. Отвечай чётко и по делу.
            """.trimIndent()
    )

    private val userMessage = ChatMessage(
        role = "user",
        content = """
            Хочу завтра хорошо отдохнуть
        """.trimIndent()
    )

    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(
                Json {
                    prettyPrint = true
                    ignoreUnknownKeys = true   // игнорировать лишние поля в ответе
                    encodeDefaults = true      // сериализовать значения по умолчанию
                    explicitNulls = false      // не писать null поля
                }
            )
        }
        install(HttpTimeout) {
            // не ограничивать длительность запроса (полезно для stream=true)
            requestTimeoutMillis = 100_000L
            // дать время на TCP/TLS рукопожатие
            connectTimeoutMillis = 30_000
        }
        install(Logging) {
            logger = Logger.Companion.SIMPLE      // или кастомный логгер (см. ниже)
            level  = LogLevel.ALL       // NONE | INFO | HEADERS | BODY | ALL
            // Скрыть токены и т.п.
            sanitizeHeader { it.equals("Authorization", ignoreCase = true) }
        }
        engine {
            // запас на уровень движка
            requestTimeout = 0 // 0 = бесконечно для CIO
            endpoint {
                connectTimeout = 30_000
                keepAliveTime = 30_000
                maxConnectionsPerRoute = 100
                pipelineMaxSize = 20
            }
        }
    }

    private val request: ChatRequest = ChatRequest(
        model = "zai-org/GLM-4.6:novita", // HuggingFaceTB/SmolLM3-3B:hf-inference   katanemo/Arch-Router-1.5B:hf-inference  zai-org/GLM-4.6:novita
        messages = listOf(systemMessage, userMessage),
    )

    fun setRequest(): Pair<ChatResponse, Long> = runBlocking {
        var response: ChatResponse? = null
        val elapsed = measureTimeMillis {
            response = client.post {
                url("https://router.huggingface.co/v1/chat/completions")
                header(HttpHeaders.Authorization, "Bearer $key")
                contentType(ContentType.Application.Json)
                setBody(request)
            }.body<ChatResponse>()
        }
        Pair(response ?: error("Пустой ответ сервера"), elapsed)
    }

}