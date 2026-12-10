package com.fenix.reels.shared.skills

import kotlinx.serialization.Serializable

@Serializable
data class SkillManifest(
    val id: String,
    val name: String,
    val version: String = "0.1.0",
    val capabilities: List<String> = emptyList(),
    val inputs: List<String> = emptyList(),
    val outputs: List<String> = emptyList(),
    val requirements: List<String> = emptyList(),
    val enabled: Boolean = true,
)

data class SkillContext(
    val jobId: String,
    val projectId: String,
    val workspace: String,
)

sealed interface SkillResult {
    data class Success(val output: String) : SkillResult
    data class Failure(val code: String, val message: String) : SkillResult
}

interface Skill {
    val manifest: SkillManifest
    suspend fun execute(context: SkillContext, input: String): SkillResult
}
