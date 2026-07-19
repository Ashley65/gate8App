package com.gate8.app.network

import com.gate8.app.BuildKonfig
import io.ktor.client.*
import io.ktor.client.call.body
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType


class Gate8ApiClient {

    // Create a custom JSON parser that guarantees unknown keys are ignored
    private val lenientJson = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val client = HttpClient {
        install(ContentNegotiation) {
            json(lenientJson)
        }

        defaultRequest {
            url("https://tnigelproject.co.uk/v1/")
            header("CF-Access-Client-Id", BuildKonfig.CLIENT_ID)
            header("CF-Access-Client-Secret", BuildKonfig.CLIENT_SECRET)
        }
    }

    suspend fun fetchModels(): List<AiModel> {
        return try {
            // 1. Fetch the raw response
            val response: HttpResponse = client.get("models")
            val rawJson = response.bodyAsText()

            // 2. Force the parse manually to bypass Ktor header checks
            val aiResponse = lenientJson.decodeFromString<AiModelResponse>(rawJson)

            // 3. Return the clean list to the UI
            aiResponse.data

        } catch (e: Exception) {
            // Print the exact crash reason if it fails again
            println("GATE8 ERROR: ${e.stackTraceToString()}")
            emptyList()
        }
    }

    suspend fun generateSpeech(text: String, voice: String, speed: Float): TtsResponse? {
        return try {
            // Clean up the voice string (e.g., "Kokoro - am_michael" -> "am_michael")
            val cleanVoice = voice.substringAfter("- ").trim()

            val requestPayload = TtsRequest(
                text = text,
                voice = cleanVoice,
                speed = speed
            )

            val response: HttpResponse = client.post("tts/generate") {
                contentType(ContentType.Application.Json)
                setBody(requestPayload)
            }

            // Parse the successful response
            lenientJson.decodeFromString<TtsResponse>(response.bodyAsText())

        } catch (e: Exception) {
            println("GATE8 TTS ERROR: ${e.stackTraceToString()}")
            null
        }
    }



}