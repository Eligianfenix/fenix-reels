package com.fenix.reels.shared.network

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

@kotlinx.serialization.Serializable
data class SnapshotFiles(
    val hash: String,
    val htmlPath: String,
    val textPath: String,
    val metaPath: String,
)

/**
 * Guarda el snapshot de un enlace en disco:
 * HTML original, texto extraído y metadatos.
 */
class SnapshotStore(private val baseDir: File) {
    private val json = Json {
        prettyPrint = true
        encodeDefaults = true
    }

    fun save(intakeId: String, link: ExtractedLink): SnapshotFiles {
        val folder = File(baseDir, link.hash.ifBlank { intakeId }).apply { mkdirs() }
        val htmlFile = File(folder, "page.html").apply { writeText(link.html) }
        val textFile = File(folder, "content.md").apply {
            writeText(
                buildString {
                    appendLine("# ${link.title.ifBlank { link.url }}")
                    appendLine()
                    appendLine("- URL: ${link.url}")
                    appendLine("- Final: ${link.finalUrl}")
                    link.siteName.takeIf { it.isNotBlank() }?.let { appendLine("- Medio: $it") }
                    link.author.takeIf { it.isNotBlank() }?.let { appendLine("- Autor: $it") }
                    link.publishedAt.takeIf { it.isNotBlank() }?.let { appendLine("- Publicado: $it") }
                    appendLine("- Hash: ${link.hash}")
                    appendLine()
                    appendLine("---")
                    appendLine()
                    appendLine(link.text)
                },
            )
        }
        val metaFile = File(folder, "meta.json").apply {
            writeText(
                json.encodeToString(
                    link.copy(html = "", text = link.text.take(2_000)),
                ),
            )
        }
        return SnapshotFiles(
            hash = link.hash,
            htmlPath = htmlFile.absolutePath,
            textPath = textFile.absolutePath,
            metaPath = metaFile.absolutePath,
        )
    }
}
