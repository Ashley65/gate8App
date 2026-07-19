package com.gate8.app.network

import kotlinx.serialization.Serializable

@Serializable
data class TtsRequest(
    val text: String,
    val voice: String,
    val speed: Float
)

@Serializable
data class TtsResponse(
    val filename: String,
    val download_url: String? = null,
    val status: String
)