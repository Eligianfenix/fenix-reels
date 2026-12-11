package com.fenix.reels.shared.core

import java.nio.file.Files
import java.nio.file.Path

fun loadCategoriesSeed(path: Path): List<Category> =
    if (Files.exists(path)) parseCategoriesSeed(Files.readString(path)) else emptyList()

fun loadModelsSeed(path: Path): List<ChatModel> =
    if (Files.exists(path)) parseModelsSeed(Files.readString(path)) else emptyList()

fun loadInfraSeed(path: Path): InfraSeed =
    if (Files.exists(path)) parseInfraSeed(Files.readString(path)) else InfraSeed()
