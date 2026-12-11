package com.fenix.reels.shared.database

data class StoredSession(
    val id: String,
    val title: String,
    val createdAt: String,
    val updatedAt: String,
)

data class StoredMessage(
    val id: String,
    val sessionId: String,
    val role: String,
    val body: String,
    val categoryName: String?,
    val planJson: String?,
    val attachmentsJson: String,
    val artifactsJson: String,
    val pendingRequest: String?,
    val createdAt: String,
)

class SessionRepository(private val database: FenixReelsDatabase) {
    fun list(): List<StoredSession> =
        database.sessionsQueries.selectSessions().executeAsList().map {
            StoredSession(it.id, it.title, it.created_at, it.updated_at)
        }

    fun messages(sessionId: String): List<StoredMessage> =
        database.sessionsQueries.selectMessages(sessionId).executeAsList().map {
            StoredMessage(
                id = it.id,
                sessionId = it.session_id,
                role = it.role,
                body = it.body,
                categoryName = it.category_name,
                planJson = it.plan_json,
                attachmentsJson = it.attachments_json,
                artifactsJson = it.artifacts_json,
                pendingRequest = it.pending_request,
                createdAt = it.created_at,
            )
        }

    fun ensureSession(id: String, title: String, now: String) {
        if (database.sessionsQueries.selectSession(id).executeAsOneOrNull() == null) {
            database.sessionsQueries.insertSession(id, title, now, now)
        }
    }

    fun append(message: StoredMessage, touchAt: String? = null) {
        database.sessionsQueries.insertMessage(
            id = message.id,
            session_id = message.sessionId,
            role = message.role,
            body = message.body,
            category_name = message.categoryName,
            plan_json = message.planJson,
            attachments_json = message.attachmentsJson,
            artifacts_json = message.artifactsJson,
            pending_request = message.pendingRequest,
            created_at = message.createdAt,
        )
        if (touchAt != null) {
            database.sessionsQueries.touchSession(touchAt, message.sessionId)
        }
    }

    fun rename(id: String, title: String, now: String) {
        database.sessionsQueries.renameSession(title, now, id)
    }

    fun delete(id: String) {
        database.sessionsQueries.deleteMessages(id)
        database.sessionsQueries.deleteSession(id)
    }
}
