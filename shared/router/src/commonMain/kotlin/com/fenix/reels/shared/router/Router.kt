package com.fenix.reels.shared.router

import com.fenix.reels.shared.core.LinkMode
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
    val categoryAlias: String? = null,
    val durationSec: Int? = null,
    val platform: String? = null,
    val linkUrl: String? = null,
    val linkMode: LinkMode? = null,
    val commands: List<String> = emptyList(),
    val attachments: List<String> = emptyList(),
    val steps: List<PlanStep>,
    val notes: String = "",
)

/**
 * Primera capa: interpreta el pedido y arma un DAG.
 * En Hito 0 es determinista; luego se conecta a una LLM nativa/free.
 */
class IntentOrchestrator {
    private val knownCommands = setOf(
        "crear_categoria",
        "investigar",
        "analizar_enlace",
        "generar_video",
        "replicar",
        "contradecir",
        "analizar",
        "reaccionar",
        "guardar",
    )

    private val mentionRegex = Regex("@([\\p{L}0-9_-]+)")
    private val durationRegex = Regex("(\\d{1,3})\\s*(s|seg|segundos|min|minutos)")
    private val urlRegex = Regex("https?://\\S+")

    fun plan(
        request: String,
        categoryId: String? = null,
        attachments: List<String> = emptyList(),
    ): Plan {
        val lower = request.lowercase()
        val mentions = mentionRegex.findAll(lower)
            .map { it.groupValues[1] }
            .toList()
        val commands = mentions.filter { it in knownCommands }
        val categoryAlias = mentions.firstOrNull { it !in knownCommands }
        val durationSec = durationRegex.find(lower)?.let { match ->
            val value = match.groupValues[1].toIntOrNull() ?: return@let null
            val unit = match.groupValues[2]
            if (unit.startsWith("min")) value * 60 else value
        }
        val platform = listOf("instagram", "tiktok", "youtube", "facebook")
            .firstOrNull { lower.contains(it) }
        val linkUrl = urlRegex.find(request)?.value
        val linkMode = when {
            "contradecir" in commands || "contradecir" in lower -> LinkMode.CONTRADECIR
            "replicar" in commands || "replicar" in lower -> LinkMode.REPLICAR
            "reaccionar" in commands || "reaccionar" in lower -> LinkMode.REACCIONAR
            "analizar" in commands || "analizar" in lower -> LinkMode.ANALIZAR
            linkUrl != null -> LinkMode.ANALIZAR
            else -> null
        }
        val wantsVideo = "generar_video" in commands || "video" in lower || "reel" in lower
        val wantsResearch = "investigar" in commands || "investig" in lower || linkUrl != null
        val wantsCategory = "crear_categoria" in commands

        val steps = buildList {
            if (wantsCategory) {
                add(PlanStep("category_create", "category_create", "text"))
            }
            if (linkUrl != null || "analizar_enlace" in commands) {
                add(PlanStep("intake", "link_intake", "web_extract"))
            }
            if (wantsResearch || linkUrl != null || wantsVideo) {
                add(PlanStep("research", "research", "text"))
            }
            if (linkUrl != null || wantsVideo) {
                add(PlanStep("brief", "response_brief", "text"))
            }
            if (wantsVideo) {
                add(PlanStep("script", "script", "text"))
                add(PlanStep("voice", "tts", "audio"))
                add(PlanStep("render", "video_render", "video"))
            } else if (!wantsCategory && linkUrl == null) {
                add(PlanStep("script", "script", "text"))
            }
        }

        val intent = when {
            wantsCategory -> "category_create"
            wantsVideo -> "video"
            linkUrl != null || "analizar_enlace" in commands -> "link_response"
            else -> "research"
        }

        return Plan(
            id = "plan-${(request + categoryId + durationSec).hashCode()}",
            intent = intent,
            categoryId = categoryId,
            categoryAlias = categoryAlias,
            durationSec = durationSec,
            platform = platform,
            linkUrl = linkUrl,
            linkMode = linkMode,
            commands = commands,
            attachments = attachments,
            steps = steps.distinctBy { it.id },
            notes = if (categoryAlias != null) "Categoría mencionada: @$categoryAlias" else "",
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
