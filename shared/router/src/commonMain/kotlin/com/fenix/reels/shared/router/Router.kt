package com.fenix.reels.shared.router

import kotlinx.serialization.Serializable

@Serializable
data class PlanStep(
    val id: String,
    val skill: String,
    val capability: String,
    val required: List<String> = listOf("text"),
    val maxCostUsd: Double = 0.0,
    val allowRelays: Boolean = true,
)

@Serializable
data class Plan(
    val id: String,
    val intent: String,
    val categoryId: String? = null,
    val steps: List<PlanStep>,
    val notes: String = "",
)

/**
 * Primera capa: interpreta el pedido y arma un DAG.
 * En Hito 0 es determinista; luego se conecta a una LLM nativa/free.
 */
class IntentOrchestrator {
    fun plan(request: String, categoryId: String? = null): Plan {
        val normalized = request.lowercase()
        val steps = when {
            "enlace" in normalized || "link" in normalized || "http" in normalized -> listOf(
                PlanStep("intake", "link_intake", "web_extract"),
                PlanStep("research", "research", "text"),
                PlanStep("brief", "response_brief", "text"),
            )
            "video" in normalized || "reel" in normalized -> listOf(
                PlanStep("research", "research", "text"),
                PlanStep("script", "script", "text"),
                PlanStep("voice", "tts", "audio"),
                PlanStep("render", "video_render", "video"),
            )
            else -> listOf(
                PlanStep("research", "research", "text"),
                PlanStep("script", "script", "text"),
            )
        }
        return Plan(
            id = "plan-${request.hashCode()}",
            intent = when {
                "enlace" in normalized || "link" in normalized || "http" in normalized -> "link_response"
                "video" in normalized || "reel" in normalized -> "video"
                else -> "research"
            },
            categoryId = categoryId,
            steps = steps,
        )
    }
}

/**
 * Segunda capa: selecciona proveedor/modelo/clave y ejecuta.
 * En Hito 0 es un stub; el router real llega en Hito 1.
 */
class ExecutionRouter {
    suspend fun execute(step: PlanStep): String {
        return "stub:${step.id}:${step.skill}:${step.capability}"
    }
}
