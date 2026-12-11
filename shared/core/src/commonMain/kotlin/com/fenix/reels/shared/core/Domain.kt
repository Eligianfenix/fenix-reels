package com.fenix.reels.shared.core

import kotlinx.serialization.Serializable

@Serializable
data class Category(
    val id: String,
    val slug: String,
    val name: String,
    val description: String = "",
    val kind: CategoryKind = CategoryKind.EDITORIAL,
    val parentId: String? = null,
    val channelId: String? = null,
    val color: String = "#FFB300",
    val icon: String = "folder",
    val sortOrder: Int = 0,
    val profile: CategoryProfile = CategoryProfile(),
    val active: Boolean = true,
    val version: Int = 1,
    val createdAt: String = "",
    val updatedAt: String = "",
)

@Serializable
data class CategoryProfile(
    val defaultFormat: String = "9:16",
    val defaultDurationSec: Int = 90,
    val defaultVoice: String = "es-AR-ElenaNeural",
    val templateSet: String = "default",
    val promptProfile: String = "default",
    val cta: String = "question",
    val hashtags: List<String> = emptyList(),
    val allowedModes: List<LinkMode> = listOf(LinkMode.REPLICAR, LinkMode.CONTRADECIR, LinkMode.ANALIZAR),
    val tone: String = "informativo",
    val styleNotes: String = "",
    /** Ficha técnica: cómo debe razonar la IA dentro de esta categoría. */
    val reasoningGuide: String = "",
    /** Ficha técnica: controles que el plan debe cumplir antes de publicar. */
    val checklist: List<String> = emptyList(),
    /** Ficha técnica: política de fuentes y verificación. */
    val sourcesPolicy: String = "",
)

@Serializable
enum class CategoryKind {
    EDITORIAL,
    FORMAT,
    TOPIC,
    TAG,
}

@Serializable
enum class SocialNetwork {
    INSTAGRAM,
    FACEBOOK,
    X,
    YOUTUBE,
    TIKTOK,
    OTHER,
}

@Serializable
data class SocialAccount(
    val id: String,
    val network: SocialNetwork,
    val handle: String,
    val displayName: String = "",
    val status: String = "active",
    val credentialRef: String = "",
)

@Serializable
data class Channel(
    val id: String,
    val name: String,
    val vertical: String,
    val brandJson: String = "{}",
    val voiceProfile: String = "default",
    val templateSet: String = "default",
    val active: Boolean = true,
    val socialAccountIds: List<String> = emptyList(),
    val categoryIds: List<String> = emptyList(),
)

@Serializable
data class Project(
    val id: String,
    val channelId: String,
    val categoryId: String? = null,
    val title: String,
    val brief: String = "",
    val vertical: String = "news",
    val status: ProjectStatus = ProjectStatus.DRAFT,
    val createdAt: String = "",
    val updatedAt: String = "",
)

@Serializable
enum class ProjectStatus {
    DRAFT,
    PLANNING,
    RUNNING,
    REVIEW,
    DONE,
    FAILED,
}

@Serializable
data class Job(
    val id: String,
    val projectId: String,
    val type: JobType,
    val status: JobStatus = JobStatus.QUEUED,
    val step: String = "",
    val inputJson: String = "{}",
    val outputJson: String = "{}",
    val attempts: Int = 0,
    val error: String = "",
    val costEstimate: Double = 0.0,
    val createdAt: String = "",
    val updatedAt: String = "",
)

@Serializable
enum class JobType {
    RESEARCH,
    SCRIPT,
    VOICE,
    ASSETS,
    RENDER,
    QA,
    PUBLISH,
}

@Serializable
enum class JobStatus {
    QUEUED,
    RUNNING,
    PAUSED,
    DONE,
    FAILED,
    CANCELLED,
}

@Serializable
data class JobEvent(
    val id: String,
    val jobId: String,
    val state: String,
    val message: String = "",
    val providerId: String = "",
    val modelId: String = "",
    val keyLabel: String = "",
    val tokensIn: Long = 0,
    val tokensOut: Long = 0,
    val latencyMs: Long = 0,
    val cost: Double = 0.0,
    val createdAt: String = "",
)

@Serializable
enum class ProviderKind {
    DIRECT,
    SELF_HOSTED,
    RELAY,
    AGGREGATOR,
    LOCAL,
}

@Serializable
enum class ProviderTier {
    FREE,
    PAID,
    SPONSOR,
}

@Serializable
enum class QuotaType {
    RENEWABLE_FREE,
    LIMITED_FREE,
    TRIAL,
    PAID,
    SPONSOR,
}

@Serializable
enum class ProviderHealth {
    OK,
    COOLDOWN,
    AUTH_FAIL,
    QUOTA_EXHAUSTED,
    UNVERIFIED,
    QUARANTINED,
}

@Serializable
data class Provider(
    val id: String,
    val name: String,
    val kind: ProviderKind = ProviderKind.DIRECT,
    val baseUrl: String = "",
    val tier: ProviderTier = ProviderTier.FREE,
    val quotaType: QuotaType = QuotaType.RENEWABLE_FREE,
    val renewal: String = "unknown",
    val capabilities: List<String> = listOf("text"),
    val health: ProviderHealth = ProviderHealth.UNVERIFIED,
    val enabled: Boolean = true,
    val lastVerifiedAt: String = "",
)

@Serializable
data class ProviderKey(
    val id: String,
    val providerId: String,
    val label: String,
    val secretRef: String,
    val priority: Int = 1,
    val status: String = "active",
    val rotationMode: String = "priority_failover",
    val cooldownUntil: String? = null,
    val usageToday: Long = 0,
    val usageMonth: Long = 0,
    val errorCount: Int = 0,
    val lastUsedAt: String = "",
)

@Serializable
data class ModelInfo(
    val id: String,
    val providerId: String,
    val name: String,
    val capabilities: List<String> = listOf("text"),
    val contextTokens: Long = 0,
    val qualityTier: String = "standard",
    val enabled: Boolean = true,
)

@Serializable
enum class ArtifactKind {
    RAW_HTML,
    CLEAN_MD,
    PDF,
    CHART_PNG,
    FINAL_REPORT,
    EVAL_TRACE,
    AUDIO,
    VIDEO,
    HLS,
    THUMBNAIL,
    SUBTITLE,
}

@Serializable
data class Artifact(
    val id: String,
    val jobId: String,
    val kind: ArtifactKind,
    val path: String,
    val sha256: String = "",
    val bytes: Long = 0,
    val mime: String = "",
    val createdAt: String = "",
)

@Serializable
enum class LinkMode {
    REPLICAR,
    CONTRADECIR,
    ANALIZAR,
    REACCIONAR,
    GUARDAR,
}

@Serializable
data class LinkIntake(
    val id: String,
    val url: String,
    val kind: String = "auto",
    val mode: LinkMode = LinkMode.ANALIZAR,
    val categoryId: String? = null,
    val userId: String = "",
    val status: String = "received",
    val createdAt: String = "",
)

@Serializable
data class LinkSnapshot(
    val id: String,
    val intakeId: String,
    val artifactId: String = "",
    val screenshotPath: String = "",
    val htmlPath: String = "",
    val videoPath: String = "",
    val audioPath: String = "",
    val transcriptPath: String = "",
    val sha256: String = "",
    val capturedAt: String = "",
)

@Serializable
data class LinkAnalysis(
    val id: String,
    val intakeId: String,
    val summary: String = "",
    val claimsJson: String = "[]",
    val entitiesJson: String = "[]",
    val omissionsJson: String = "[]",
    val sentiment: String = "neutral",
    val audience: String = "",
    val createdAt: String = "",
)

@Serializable
data class ResponseBrief(
    val id: String,
    val intakeId: String,
    val mode: LinkMode,
    val angle: String = "",
    val format: String = "9:16",
    val durationSec: Int = 90,
    val sourcesJson: String = "[]",
    val template: String = "default",
    val status: String = "draft",
)

@Serializable
enum class RenderStatus {
    QUEUED,
    RUNNING,
    DONE,
    FAILED,
    PAUSED,
}

@Serializable
data class RenderTask(
    val id: String,
    val projectId: String,
    val jobId: String,
    val skillId: String,
    val payloadJson: String = "{}",
    val status: RenderStatus = RenderStatus.QUEUED,
    val priority: Int = 0,
    val attempts: Int = 0,
    val leaseUntil: String? = null,
    val createdAt: String = "",
    val updatedAt: String = "",
)

@Serializable
sealed interface DomainResult<out T> {
    @Serializable
    data class Ok<T>(val value: T) : DomainResult<T>

    @Serializable
    data class Error(val code: String, val message: String) : DomainResult<Nothing>
}
