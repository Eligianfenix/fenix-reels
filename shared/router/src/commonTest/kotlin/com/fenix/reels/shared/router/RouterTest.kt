package com.fenix.reels.shared.router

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
}
