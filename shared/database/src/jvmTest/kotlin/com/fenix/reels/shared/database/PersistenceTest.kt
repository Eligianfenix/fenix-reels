package com.fenix.reels.shared.database

import java.io.File
import java.nio.file.Files
import java.sql.DriverManager
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class PersistenceTest {
    private fun database(): FenixReelsDatabase {
        val dir = Files.createTempDirectory("fenix-reels-persist").toFile()
        return JvmDatabaseFactory(File(dir, "test.db")).create()
    }

    @Test
    fun sesionesYMensajesPersisten() {
        val db = database()
        val sessions = SessionRepository(db)
        val now = "2026-12-11T00:00:00Z"

        sessions.ensureSession("s1", "Primera sesión", now)
        sessions.append(
            StoredMessage(
                id = "m1",
                sessionId = "s1",
                role = "USER",
                body = "Hola",
                categoryName = null,
                planJson = null,
                attachmentsJson = "[]",
                artifactsJson = "[]",
                pendingRequest = null,
                createdAt = now,
            ),
            touchAt = now,
        )

        assertEquals(1, sessions.list().size)
        val messages = sessions.messages("s1")
        assertEquals(1, messages.size)
        assertEquals("Hola", messages.first().body)

        sessions.rename("s1", "Sesión renombrada", now)
        assertEquals("Sesión renombrada", sessions.list().first().title)

        sessions.delete("s1")
        assertEquals(0, sessions.list().size)
        assertEquals(0, sessions.messages("s1").size)
    }

    @Test
    fun tareasYArtefactosSeRegistran() {
        val db = database()
        val tasks = TaskRepository(db)
        val artifacts = ArtifactRepository(db)
        val now = "2026-12-11T00:00:00Z"

        tasks.create(
            StoredTask(
                id = "t1",
                sessionId = "s1",
                request = "Hacé un guión",
                intent = "guion",
                mode = "guion",
                status = "queued",
                stepsJson = "doc_create",
                error = "",
                createdAt = now,
                updatedAt = now,
            ),
        )
        assertEquals(1, tasks.list().size)
        assertEquals(1, tasks.byStatus("queued").size)

        tasks.updateStatus("t1", "done", "", now)
        assertEquals("done", tasks.list().first().status)
        assertEquals(0, tasks.byStatus("queued").size)

        artifacts.create(
            StoredArtifact(
                id = "a1",
                taskId = "t1",
                sessionId = "s1",
                kind = "DOCUMENT",
                name = "guion.md",
                path = "/tmp/guion.md",
                mime = "text/markdown",
                createdAt = now,
            ),
        )
        assertEquals(1, artifacts.list().size)
        assertEquals(1, artifacts.bySession("s1").size)
        assertEquals("guion.md", artifacts.list().first().name)
    }

    @Test
    fun ajustesSeGuardanYSeRecuperan() {
        val db = database()
        val settings = SettingsRepository(db)
        val now = "2026-12-11T00:00:00Z"

        assertNull(settings.get("chat.model"))
        settings.set("chat.model", "deepseek-v4-flash", now)
        assertEquals("deepseek-v4-flash", settings.get("chat.model"))
        assertNotNull(settings.all()["chat.model"])

        settings.set("chat.model", "gpt-oss-120b", now)
        assertEquals("gpt-oss-120b", settings.get("chat.model"))

        settings.delete("chat.model")
        assertNull(settings.get("chat.model"))
    }

    @Test
    fun migraUnaBaseExistenteSinVersionDeEsquema() {
        val dir = Files.createTempDirectory("fenix-reels-legacy").toFile()
        val file = File(dir, "legacy.db")
        DriverManager.getConnection("jdbc:sqlite:${file.absolutePath}").use { connection ->
            connection.createStatement().use { statement ->
                statement.executeUpdate(
                    """
                    CREATE TABLE category (
                        id TEXT NOT NULL PRIMARY KEY,
                        slug TEXT NOT NULL UNIQUE,
                        name TEXT NOT NULL,
                        description TEXT NOT NULL DEFAULT '',
                        kind TEXT NOT NULL,
                        parent_id TEXT,
                        channel_id TEXT,
                        color TEXT NOT NULL DEFAULT '#FFB300',
                        icon TEXT NOT NULL DEFAULT 'folder',
                        sort_order INTEGER NOT NULL DEFAULT 0,
                        profile_json TEXT NOT NULL DEFAULT '{}',
                        active INTEGER NOT NULL DEFAULT 1,
                        version INTEGER NOT NULL DEFAULT 1,
                        created_at TEXT NOT NULL,
                        updated_at TEXT NOT NULL
                    )
                    """.trimIndent(),
                )
                statement.executeUpdate(
                    """
                    INSERT INTO category(id, slug, name, kind, created_at, updated_at)
                    VALUES ('c1', 'noticias', 'Noticias', 'EDITORIAL', 'now', 'now')
                    """.trimIndent(),
                )
            }
        }

        val db = JvmDatabaseFactory(file).create()
        assertEquals(1, db.categoriesQueries.selectAll().executeAsList().size)
        // Las tablas nuevas se crearon por migración.
        db.sessionsQueries.insertSession("s1", "Sesión migrada", "now", "now")
        assertEquals(1, db.sessionsQueries.selectSessions().executeAsList().size)
        db.settingsQueries.upsertSetting("chat.model", "auto", "now")
        assertEquals("auto", db.settingsQueries.selectSetting("chat.model").executeAsOneOrNull())
    }
}
