package com.fenix.reels.shared.database

import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals

class DatabaseSmokeTest {
    @Test
    fun creaEsquemaYLeeCategorias() {
        val dir = Files.createTempDirectory("fenix-reels-db").toFile()
        val db = JvmDatabaseFactory(File(dir, "test.db")).create()
        val queries = db.categoriesQueries
        queries.insert(
            id = "c1",
            slug = "noticias",
            name = "Noticias",
            description = "",
            kind = "EDITORIAL",
            parent_id = null,
            channel_id = null,
            color = "#FFB300",
            icon = "folder",
            sort_order = 0,
            profile_json = "{}",
            active = 1,
            version = 1,
            created_at = "2026-12-10T00:00:00Z",
            updated_at = "2026-12-10T00:00:00Z",
        )
        val rows = queries.selectAll().executeAsList()
        assertEquals(1, rows.size)
        assertEquals("noticias", rows.first().slug)

        // Abrir la misma base otra vez no debe recrear ni romper el esquema.
        val reopened = JvmDatabaseFactory(File(dir, "test.db")).create()
        assertEquals(1, reopened.categoriesQueries.selectAll().executeAsList().size)
    }
}
