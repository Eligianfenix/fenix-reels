package com.fenix.reels.shared.network

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.client.statement.request
import io.ktor.http.HttpHeaders

/**
 * Descarga una URL y devuelve el contenido extraído.
 * No ejecuta JavaScript: para páginas que dependen de JS se guarda el HTML
 * obtenido y se marca en las notas del snapshot.
 */
class LinkFetcher(private val client: HttpClient = createHttpClient()) {
    suspend fun fetch(url: String): ExtractedLink {
        val response = client.get(url) {
            header(HttpHeaders.UserAgent, "FenixReels/0.6 (+https://github.com/Eligianfenix/fenix-reels)")
            header(HttpHeaders.Accept, "text/html,application/xhtml+xml,text/plain;q=0.9,*/*;q=0.8")
        }
        val finalUrl = response.request.url.toString()
        val html = response.bodyAsText()
        val parsed = LinkParser.extract(url = finalUrl, html = html)
        return parsed.copy(url = url, finalUrl = finalUrl)
    }
}
