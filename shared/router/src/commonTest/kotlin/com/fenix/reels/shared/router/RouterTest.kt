package com.fenix.reels.shared.router

import com.fenix.reels.shared.core.LinkMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RouterTest {
    private val orchestrator = IntentOrchestrator()

    @Test
    fun detectaEnlace() {
        val plan = orchestrator.plan("Analizá https://ejemplo.com/nota", "cat-news")
        assertEquals("link_response", plan.intent)
        assertEquals("cat-news", plan.categoryId)
        assertEquals("https://ejemplo.com/nota", plan.linkUrl)
        assertTrue(plan.steps.any { it.skill == "link_intake" })
    }

    @Test
    fun detectaVideo() {
        val plan = orchestrator.plan("Hacé un video sobre el tema")
        assertEquals("video", plan.intent)
        assertTrue(plan.steps.any { it.skill == "video_render" })
    }

    @Test
    fun planPorDefectoEsInvestigacion() {
        val plan = orchestrator.plan("Investigá el tema")
        assertEquals("research", plan.intent)
        assertTrue(plan.steps.isNotEmpty())
    }

    @Test
    fun interpretaPedidoComplejoConMencionesDuracionYPlataforma() {
        val request = """
            @economia usá el enlace https://ejemplo.com/nota y generá un video de 45 segundos
            para Instagram con la intención de contradecir lo que dice la noticia.
            Usá @investigar para obtener información suficiente para contradecirla.
        """.trimIndent()
        val plan = orchestrator.plan(request)
        assertEquals("economia", plan.categoryAlias)
        assertEquals(45, plan.durationSec)
        assertEquals("instagram", plan.platform)
        assertEquals(LinkMode.CONTRADECIR, plan.linkMode)
        assertEquals("video", plan.intent)
        assertTrue(plan.commands.contains("investigar"))
        assertTrue(plan.steps.any { it.skill == "link_intake" })
        assertTrue(plan.steps.any { it.skill == "research" })
        assertTrue(plan.steps.any { it.skill == "video_render" })
    }

    @Test
    fun interpretaMinutos() {
        val plan = orchestrator.plan("@noticias generá un video de 2 minutos")
        assertEquals(120, plan.durationSec)
        assertEquals("noticias", plan.categoryAlias)
    }

    @Test
    fun interpretaCrearCategoria() {
        val plan = orchestrator.plan("@crear_categoria Economía")
        assertEquals("category_create", plan.intent)
        assertTrue(plan.steps.any { it.skill == "category_create" })
    }
}
