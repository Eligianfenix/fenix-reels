package com.fenix.reels.shared.network

import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SnapshotStoreTest {
    @Test
    fun guardaHtmlTextoYMetadatos() {
        val dir = Files.createTempDirectory("fenix-snapshot").toFile()
        val link = LinkParser.extract(
            "https://ejemplo.com/nota",
            "<html><head><title>Nota</title></head><body><p>Texto</p></body></html>",
        )
        val files = SnapshotStore(File(dir, "snapshots")).save("intake-1", link)

        assertTrue(File(files.htmlPath).exists())
        assertTrue(File(files.textPath).exists())
        assertTrue(File(files.metaPath).exists())
        assertEquals(link.hash, files.hash)
        assertTrue(File(files.textPath).readText().contains("Texto"))
        assertTrue(File(files.metaPath).readText().contains(link.hash))
    }
}
