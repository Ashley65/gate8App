package com.gate8.app.network
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AiModelResponse(
    val data: List<AiModel>
)

@Serializable
data class AiModel(
    val id: String,
    @SerialName("object")
    val objectType: String? = null,
    val owned_by: String? = null
)