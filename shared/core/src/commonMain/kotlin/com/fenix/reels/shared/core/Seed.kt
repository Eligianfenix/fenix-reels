package com.fenix.reels.shared.core

import kotlinx.serialization.json.Json

private val seedJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
    explicitNulls = false
}

fun parseCategoriesSeed(json: String): List<Category> =
    seedJson.decodeFromString<List<Category>>(json)

fun parseModelsSeed(json: String): List<ChatModel> =
    seedJson.decodeFromString<List<ChatModel>>(json)

fun parseInfraSeed(json: String): InfraSeed =
    seedJson.decodeFromString<InfraSeed>(json)
