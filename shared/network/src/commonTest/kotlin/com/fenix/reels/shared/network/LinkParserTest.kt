package com.fenix.reels.shared.network

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LinkParserTest {
    private val html = """
        <html>
          <head>
            <title>La inflación de marzo &amp; el impacto</title>
            <meta name="description" content="Un análisis del dato">
            <meta property="og:site_name" content="Fénix News">
            <meta property="article:published_time" content="2026-03-12T10:00:00Z">
            <meta name="author" content="Redacción">
            <link rel="canonical" href="https://ejemplo.com/nota">
          </head>
          <body>
            <script>alert('no')</script>
            <h1>Inflación</h1>
            <p>El dato fue del <b>3,5%</b> mensual.</p>
            <p>Impacto en salarios.</p>
          </body>
        </html>
    """.trimIndent()

    @Test
    fun extraeMetadatosYTexto() {
        val link = LinkParser.extract("https://ejemplo.com/nota?utm=1", html)
        assertEquals("La inflación de marzo & el impacto", link.title)
        assertEquals("Un análisis del dato", link.description)
        assertEquals("Fénix News", link.siteName)
        assertEquals("Redacción", link.author)
        assertEquals("https://ejemplo.com/nota", link.canonicalUrl)
        assertTrue(link.text.contains("3,5%"))
        assertTrue(link.text.contains("Impacto en salarios"))
        assertTrue(!link.text.contains("alert"))
        assertEquals(64, link.hash.length)
    }

    @Test
    fun decodificaEntidadesYNumericos() {
        assertEquals("á & <b>", LinkParser.decodeEntities("&#225; &amp; &lt;b&gt;"))
    }

    @Test
    fun sha256ConVectorConocido() {
        assertEquals(
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
            Sha256.hex("abc"),
        )
    }
}
