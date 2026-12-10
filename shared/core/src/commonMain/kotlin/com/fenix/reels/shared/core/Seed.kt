package com.fenix.reels.shared.core

import kotlinx.serialization.json.Json

private val seedJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
    explicitNulls = false
}

fun parseCategoriesSeed(json: String): List<Category> =
    seedJson.decodeFromString<List<Category>>(json)
