package com.fenix.reels.shared.core

import java.nio.file.Files
import java.nio.file.Path

fun loadCategoriesSeed(path: Path): List<Category> =
    if (Files.exists(path)) parseCategoriesSeed(Files.readString(path)) else emptyList()
