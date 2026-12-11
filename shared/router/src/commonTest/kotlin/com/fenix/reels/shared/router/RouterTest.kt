package com.fenix.reels.shared.router

import com.fenix.reels.shared.core.LinkMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RouterTest {
    private val orchestrator = IntentOrchestrator()

    @Test
    fun chatNormalNoGeneraPasosNiEnviaTrabajo() {
        val plan = orchestrator.plan("Hola, ¿cómo estás?")
        assertEquals("chat", plan.intent)
        assertTrue(plan.steps.isEmpty())
        assertFalse(plan.requiresAuthorization)
    }

    @Test
    fun crearSinAutorizacionPideConfirmacion() {
        val plan = orchestrator.plan("Hacé un video de 30 segundos para Instagram")
        assertEquals("confirm", plan.intent)
        assertTrue(plan.requiresAuthorization)
        assertEquals("video", plan.proposedMode)
        assertEquals(30, plan.durationSec)
        assertEquals("instagram", plan.platform)
        assertTrue(plan.steps.isEmpty())
    }

    @Test
    fun modoElegidoAutorizaLaCreacion() {
        val plan = orchestrator.plan("Hacé un video de 30 segundos", mode = "video")
        assertEquals("video", plan.intent)
        assertEquals("video", plan.mode)
        assertFalse(plan.requiresAuthorization)
        assertTrue(plan.steps.any { it.skill == "video_render" })
    }

    @Test
    fun detectaEnlace() {
        val plan = orchestrator.plan("Analizá https://ejemplo.com/nota", "cat-news")
        assertEquals("link_response", plan.intent)
        assertEquals("cat-news", plan.categoryId)
        assertEquals("https://ejemplo.com/nota", plan.linkUrl)
        assertTrue(plan.steps.any { it.skill == "link_intake" })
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
        val plan = orchestrator.plan(request, mode = "video")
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
    fun interpretaMinutosYModeloPreferido() {
        val plan = orchestrator.plan(
            "@noticias generá un video de 2 minutos",
            mode = "video",
            modelId = "deepseek-v4-flash",
        )
        assertEquals(120, plan.durationSec)
        assertEquals("noticias", plan.categoryAlias)
        assertEquals("deepseek-v4-flash", plan.modelId)
    }

    @Test
    fun interpretaCrearCategoria() {
        val plan = orchestrator.plan("@crear_categoria Economía")
        assertEquals("category_create", plan.intent)
        assertTrue(plan.steps.any { it.skill == "category_create" })
    }

    @Test
    fun adjuntoPdfSeLee() {
        val plan = orchestrator.plan("Leé este PDF y resumilo", attachments = listOf("/tmp/informe.pdf"))
        assertTrue(plan.skills.contains("doc_read"))
        assertTrue(plan.steps.any { it.skill == "doc_read" })
    }

    @Test
    fun aceptaVariasCategorias() {
        val plan = orchestrator.plan(
            "@economia @politica explicá la medida",
            categoryIds = listOf("cat-economia", "cat-politics"),
        )
        assertEquals(listOf("cat-economia", "cat-politics"), plan.categoryIds)
        assertEquals(listOf("economia", "politica"), plan.categoryAliases)
    }

    @Test
    fun tareaSeAutorizaConModo() {
        val plan = orchestrator.plan("Programá una tarea para mañana", mode = "tarea")
        assertEquals("tarea", plan.intent)
        assertTrue(plan.steps.any { it.skill == "schedule_task" })
    }
}
