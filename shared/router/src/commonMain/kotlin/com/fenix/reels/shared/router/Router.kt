package com.fenix.reels.shared.router

import com.fenix.reels.shared.core.LinkMode
import kotlinx.serialization.Serializable

/** Modos de creación que el usuario puede autorizar desde el chat. */
enum class CreationMode(
    val id: String,
    val label: String,
    val description: String,
    val artifactKind: String,
) {
    GUION("guion", "Crear guión", "Guión, documento o informe", "DOCUMENT"),
    PLAN("plan", "Modo plan", "Plan y especificación antes de ejecutar", "DOCUMENT"),
    BUILD("build", "Modo build", "Construcción y código", "DOCUMENT"),
    IMAGEN("imagen", "Crear imágenes", "Genera o edita imágenes", "IMAGE"),
    VIDEO("video", "Video", "Genera videos y reels", "VIDEO"),
    MUSICA("musica", "Crear música", "Pistas de audio y voz", "AUDIO"),
    CANVAS("canvas", "Canvas", "Diapositivas y documentos visuales", "DECK"),
    RESEARCH("research", "Deep Research", "Informes detallados con fuentes", "DOCUMENT"),
    TAREA("tarea", "Tarea", "Programar o encolar una tarea", "TASK"),
    ;

    companion object {
        fun fromId(id: String?): CreationMode? =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) }
    }
}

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
    val mode: String? = null,
    val proposedMode: String? = null,
    val requiresAuthorization: Boolean = false,
    val modelId: String? = null,
    val categoryId: String? = null,
    val categoryAlias: String? = null,
    val categoryIds: List<String> = emptyList(),
    val categoryAliases: List<String> = emptyList(),
    val durationSec: Int? = null,
    val platform: String? = null,
    val linkUrl: String? = null,
    val linkMode: LinkMode? = null,
    val commands: List<String> = emptyList(),
    val skills: List<String> = emptyList(),
    val artifactKind: String? = null,
    val attachments: List<String> = emptyList(),
    val steps: List<PlanStep> = emptyList(),
    val notes: String = "",
)

/**
 * Primera capa: interpreta el pedido y arma un DAG.
 * No ejecuta nada y no llama a ningún proveedor.
 *
 * Regla de autorización: una creación (video, imagen, documento, etc.) solo se
 * planifica cuando el usuario eligió un modo o usó un comando explícito. Si la
 * IA detecta intención de crear sin autorización, el plan vuelve con
 * [Plan.requiresAuthorization] y sin pasos, para que la UI pida confirmación.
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
    ): Plan = plan(
        request = request,
        categoryIds = listOfNotNull(categoryId),
        mode = null,
        modelId = null,
        attachments = attachments,
    )

    fun plan(
        request: String,
        categoryIds: List<String> = emptyList(),
        mode: String? = null,
        modelId: String? = null,
        attachments: List<String> = emptyList(),
    ): Plan {
        val lower = request.lowercase()
        val mentions = mentionRegex.findAll(lower).map { it.groupValues[1] }.toList()
        val commands = mentions.filter { it in knownCommands }
        val categoryAliases = mentions.filter { it !in knownCommands }
        val durationSec = durationRegex.find(lower)?.let { match ->
            val value = match.groupValues[1].toIntOrNull() ?: return@let null
            if (match.groupValues[2].startsWith("min")) value * 60 else value
        }
        val platform = listOf("instagram", "tiktok", "youtube", "facebook", "x")
            .firstOrNull { lower.contains(it) }
        val linkUrl = urlRegex.find(request)?.value
        val linkMode = when {
            "contradecir" in commands || lower.contains("contradecir") -> LinkMode.CONTRADECIR
            "replicar" in commands || lower.contains("replicar") -> LinkMode.REPLICAR
            "reaccionar" in commands || lower.contains("reaccionar") -> LinkMode.REACCIONAR
            "guardar" in commands -> LinkMode.GUARDAR
            "analizar" in commands || lower.contains("analizar") -> LinkMode.ANALIZAR
            linkUrl != null -> LinkMode.ANALIZAR
            else -> null
        }

        // Intención detectada por lenguaje natural (sin ejecutar nada).
        val detectedMode = detectMode(lower)
        val commandMode = when {
            "generar_video" in commands -> CreationMode.VIDEO
            "crear_categoria" in commands -> null
            "investigar" in commands -> CreationMode.RESEARCH
            else -> null
        }
        val authorizedMode = CreationMode.fromId(mode) ?: commandMode
        val effectiveMode = authorizedMode ?: detectedMode
        val requiresAuthorization = authorizedMode == null &&
            detectedMode != null &&
            "crear_categoria" !in commands

        val detectedSkills = buildList {
            if (linkUrl != null || "analizar_enlace" in commands) add("link_intake")
            if (attachmentNeedsReading(attachments) || looksLikeDocRead(lower)) add("doc_read")
            if (looksLikeDocCreate(lower)) add("doc_create")
            if (looksLikeImage(lower)) add("image_generate")
            if (looksLikeAudio(lower)) add("audio_generate")
            if (looksLikeDeck(lower)) add("deck_render")
            if ("investigar" in commands || looksLikeResearch(lower)) add("research")
            if ("replicar" in commands || "contradecir" in commands || "reaccionar" in commands) {
                add("response_brief")
            }
        }

        val steps = if (requiresAuthorization) {
            emptyList()
        } else {
            stepsFor(
                mode = effectiveMode,
                commands = commands,
                linkUrl = linkUrl,
                attachments = attachments,
                lower = lower,
            )
        }

        val intent = when {
            "crear_categoria" in commands -> "category_create"
            requiresAuthorization -> "confirm"
            effectiveMode != null -> effectiveMode.id
            linkUrl != null || "analizar_enlace" in commands -> "link_response"
            steps.isNotEmpty() -> steps.first().skill
            else -> "chat"
        }

        val notes = when {
            requiresAuthorization ->
                "La IA detectó intención de ${effectiveMode?.label?.lowercase()}. " +
                    "Necesita autorización explícita: elegí el modo o confirmá en el mensaje."
            effectiveMode == null ->
                "Chat normal: no se envía trabajo al servidor hasta que lo pidas."
            categoryAliases.isNotEmpty() ->
                "Fichas activas: " + categoryAliases.joinToString { "@$it" }
            else -> ""
        }

        return Plan(
            id = "plan-${(request + categoryIds + mode + modelId + durationSec).hashCode()}",
            intent = intent,
            mode = authorizedMode?.id,
            proposedMode = if (requiresAuthorization) detectedMode?.id else null,
            requiresAuthorization = requiresAuthorization,
            modelId = modelId,
            categoryId = categoryIds.firstOrNull(),
            categoryAlias = categoryAliases.firstOrNull(),
            categoryIds = categoryIds,
            categoryAliases = categoryAliases,
            durationSec = durationSec,
            platform = platform,
            linkUrl = linkUrl,
            linkMode = linkMode,
            commands = commands,
            skills = (detectedSkills + steps.map { it.skill }).distinct(),
            artifactKind = effectiveMode?.artifactKind,
            attachments = attachments,
            steps = steps,
            notes = notes,
        )
    }

    private fun detectMode(lower: String): CreationMode? = when {
        lower.contains("crear_categoria") -> null
        Regex("\\b(video|reel|clip)\\b").containsMatchIn(lower) -> CreationMode.VIDEO
        Regex("\\b(imagen|foto|ilustraci[oó]n|miniatura|portada)\\b").containsMatchIn(lower) ->
            CreationMode.IMAGEN
        Regex("\\b(m[uú]sica|pista|canci[oó]n|narraci[oó]n)\\b").containsMatchIn(lower) ->
            CreationMode.MUSICA
        Regex("\\b(canvas|diapositiva|presentaci[oó]n|deck|slide)\\b").containsMatchIn(lower) ->
            CreationMode.CANVAS
        Regex("\\b(guion|gui[oó]n|documento|informe|escrib[ií])\\b").containsMatchIn(lower) ->
            CreationMode.GUION
        Regex("\\b(deep research|investigaci[oó]n profunda)\\b").containsMatchIn(lower) ->
            CreationMode.RESEARCH
        Regex("\\b(tarea|program[aá]|agend[aá]|encol[aá])\\b").containsMatchIn(lower) ->
            CreationMode.TAREA
        Regex("\\b(build|compil[aá]|c[oó]digo)\\b").containsMatchIn(lower) -> CreationMode.BUILD
        else -> null
    }

    private fun stepsFor(
        mode: CreationMode?,
        commands: List<String>,
        linkUrl: String?,
        attachments: List<String>,
        lower: String,
    ): List<PlanStep> = buildList {
        if ("crear_categoria" in commands) {
            add(PlanStep("category_create", "category_create", "text"))
        }
        if (linkUrl != null || "analizar_enlace" in commands) {
            add(PlanStep("intake", "link_intake", "web_extract"))
        }
        if (attachmentNeedsReading(attachments)) {
            add(PlanStep("doc_read", "doc_read", "file_extract"))
        }
        when (mode) {
            CreationMode.GUION -> {
                if (linkUrl != null) add(PlanStep("research", "research", "text"))
                add(PlanStep("doc", "doc_create", "document"))
            }
            CreationMode.PLAN -> {
                add(PlanStep("plan", "plan_create", "document"))
            }
            CreationMode.BUILD -> {
                add(PlanStep("build", "build_plan", "text"))
                add(PlanStep("apply", "build_apply", "code"))
            }
            CreationMode.IMAGEN -> {
                add(PlanStep("prompt", "image_prompt", "text"))
                add(PlanStep("image", "image_generate", "image"))
            }
            CreationMode.VIDEO -> {
                add(PlanStep("research", "research", "text"))
                add(PlanStep("script", "script", "text"))
                add(PlanStep("voice", "tts", "audio"))
                add(PlanStep("render", "video_render", "video"))
            }
            CreationMode.MUSICA -> {
                add(PlanStep("lyrics", "lyrics", "text"))
                add(PlanStep("music", "audio_generate", "audio"))
            }
            CreationMode.CANVAS -> {
                add(PlanStep("outline", "deck_outline", "text"))
                add(PlanStep("deck", "deck_render", "deck"))
            }
            CreationMode.RESEARCH -> {
                add(PlanStep("research", "research", "text"))
                add(PlanStep("report", "doc_create", "document"))
            }
            CreationMode.TAREA -> {
                add(PlanStep("schedule", "schedule_task", "text"))
            }
            null -> {
                if ("investigar" in commands || looksLikeResearch(lower)) {
                    add(PlanStep("research", "research", "text"))
                }
            }
        }
        if (mode == null && linkUrl == null && isEmpty() && looksLikeDocRead(lower)) {
            add(PlanStep("read", "doc_read", "file_extract"))
        }
    }

    private fun attachmentNeedsReading(attachments: List<String>): Boolean =
        attachments.any { path ->
            val ext = path.substringAfterLast('.', "").lowercase()
            ext in setOf("pdf", "docx", "md", "txt", "html", "htm")
        }

    private fun looksLikeDocRead(lower: String): Boolean =
        Regex("\\b(le[eé]|leer|resum[ií]|resume|analiz[aá]|extrae)\\b").containsMatchIn(lower) &&
            Regex("\\b(pdf|docx|documento|archivo|adjunto)\\b").containsMatchIn(lower)

    private fun looksLikeDocCreate(lower: String): Boolean =
        Regex("\\b(guion|gui[oó]n|documento|informe|escrib[ií])\\b").containsMatchIn(lower)

    private fun looksLikeImage(lower: String): Boolean =
        Regex("\\b(imagen|foto|ilustraci[oó]n|miniatura|portada)\\b").containsMatchIn(lower)

    private fun looksLikeAudio(lower: String): Boolean =
        Regex("\\b(m[uú]sica|pista|canci[oó]n|narraci[oó]n|voz)\\b").containsMatchIn(lower)

    private fun looksLikeDeck(lower: String): Boolean =
        Regex("\\b(canvas|diapositiva|presentaci[oó]n|deck|slide)\\b").containsMatchIn(lower)

    private fun looksLikeResearch(lower: String): Boolean =
        Regex("\\b(investig|investigaci[oó]n|fuentes|deep research)\\b").containsMatchIn(lower)
}

/**
 * Segunda capa: elige proveedor/modelo/clave y ejecuta.
 *
 * Si [Plan.modelId] está definido, ese modelo tiene prioridad y los demás no
 * responden, salvo que falle o no tenga cuota.
 */
class ExecutionRouter {
    suspend fun execute(step: PlanStep, preferredModelId: String? = null): String {
        val model = preferredModelId ?: "auto"
        return "stub:${step.id}:${step.skill}:${step.capability}:$model"
    }
}
