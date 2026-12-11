package com.fenix.reels.shared.database

data class StoredTask(
    val id: String,
    val sessionId: String?,
    val request: String,
    val intent: String,
    val mode: String?,
    val status: String,
    val stepsJson: String,
    val error: String,
    val createdAt: String,
    val updatedAt: String,
)

class TaskRepository(private val database: FenixReelsDatabase) {
    fun list(): List<StoredTask> =
        database.tasksQueries.selectTasks().executeAsList().map { it.toDomain() }

    fun byStatus(status: String): List<StoredTask> =
        database.tasksQueries.selectByStatus(status).executeAsList().map { it.toDomain() }

    fun create(task: StoredTask) {
        database.tasksQueries.insertTask(
            id = task.id,
            session_id = task.sessionId,
            request = task.request,
            intent = task.intent,
            mode = task.mode,
            status = task.status,
            steps_json = task.stepsJson,
            error = task.error,
            created_at = task.createdAt,
            updated_at = task.updatedAt,
        )
    }

    fun updateStatus(id: String, status: String, error: String, now: String) {
        database.tasksQueries.updateTaskStatus(status, error, now, id)
    }

    fun delete(id: String) {
        database.tasksQueries.deleteTask(id)
    }

    private fun com.fenix.reels.shared.database.Task.toDomain(): StoredTask = StoredTask(
        id = id,
        sessionId = session_id,
        request = request,
        intent = intent,
        mode = mode,
        status = status,
        stepsJson = steps_json,
        error = error,
        createdAt = created_at,
        updatedAt = updated_at,
    )
}
