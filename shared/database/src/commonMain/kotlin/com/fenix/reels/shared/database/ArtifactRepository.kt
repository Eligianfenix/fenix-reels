package com.fenix.reels.shared.database

import kotlinx.serialization.Serializable

@Serializable
data class StoredArtifact(
    val id: String,
    val taskId: String?,
    val sessionId: String?,
    val kind: String,
    val name: String,
    val path: String,
    val mime: String,
    val createdAt: String,
)

class ArtifactRepository(private val database: FenixReelsDatabase) {
    fun list(): List<StoredArtifact> =
        database.artifactsQueries.selectArtifacts().executeAsList().map { it.toDomain() }

    fun get(id: String): StoredArtifact? =
        database.artifactsQueries.selectArtifact(id).executeAsOneOrNull()?.toDomain()

    fun bySession(sessionId: String): List<StoredArtifact> =
        database.artifactsQueries.selectBySession(sessionId).executeAsList().map { it.toDomain() }

    fun create(artifact: StoredArtifact) {
        database.artifactsQueries.insertArtifact(
            id = artifact.id,
            task_id = artifact.taskId,
            session_id = artifact.sessionId,
            kind = artifact.kind,
            name = artifact.name,
            path = artifact.path,
            mime = artifact.mime,
            created_at = artifact.createdAt,
        )
    }

    fun delete(id: String) {
        database.artifactsQueries.deleteArtifact(id)
    }

    private fun com.fenix.reels.shared.database.Artifact.toDomain(): StoredArtifact = StoredArtifact(
        id = id,
        taskId = task_id,
        sessionId = session_id,
        kind = kind,
        name = name,
        path = path,
        mime = mime,
        createdAt = created_at,
    )
}
