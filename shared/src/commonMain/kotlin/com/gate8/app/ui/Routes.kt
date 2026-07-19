package com.gate8.app.ui

import kotlinx.serialization.Serializable

@Serializable
data object LlmRoute

@Serializable
data object TtsRoute

@Serializable
data object HomeRoute

@Serializable
data object SettingsRoute


val routes = listOf(LlmRoute, TtsRoute, HomeRoute, SettingsRoute)