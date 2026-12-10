package com.fenix.reels.shared.core

import kotlin.test.Test
import kotlin.test.assertEquals

class SlugTest {
    @Test
    fun normalizaAcentosYEspacios() {
        assertEquals("economia", normalizeSlug("Economía"))
        assertEquals("noticias-y-politica", normalizeSlug("Noticias y Política"))
        assertEquals("nandu", normalizeSlug("Ñandú"))
    }

    @Test
    fun colapsaSeparadoresYRecorta() {
        assertEquals("a-b", normalizeSlug("  A  ---  B  "))
        assertEquals("", normalizeSlug("   "))
    }

    @Test
    fun parseaSemillaMinima() {
        val json = """[{"id":"x","slug":"noticias","name":"Noticias","kind":"EDITORIAL"}]"""
        val categories = parseCategoriesSeed(json)
        assertEquals(1, categories.size)
        assertEquals("noticias", categories.first().slug)
    }
}
