package com.fenix.reels.shared.database

import com.fenix.reels.shared.core.RenderStatus
import com.fenix.reels.shared.core.RenderTask
import com.fenix.reels.shared.database.Render_queue as DbRender

class RenderQueueRepository(private val database: FenixReelsDatabase) {
    fun enqueue(task: RenderTask) {
        database.queueQueries.insert(
            id = task.id,
            project_id = task.projectId,
            job_id = task.jobId,
            skill_id = task.skillId,
            payload_json = task.payloadJson,
            status = task.status.name.lowercase(),
            priority = task.priority.toLong(),
            attempts = task.attempts.toLong(),
            lease_until = task.leaseUntil,
            created_at = task.createdAt,
            updated_at = task.updatedAt,
        )
    }

    fun nextQueued(): RenderTask? =
        database.queueQueries.selectQueued().executeAsList().firstOrNull()?.toDomain()

    fun updateStatus(id: String, status: RenderStatus, attempts: Int, leaseUntil: String?, updatedAt: String) {
        database.queueQueries.updateStatus(
            status = status.name.lowercase(),
            attempts = attempts.toLong(),
            lease_until = leaseUntil,
            updated_at = updatedAt,
            id = id,
        )
    }

    private fun DbRender.toDomain(): RenderTask = RenderTask(
        id = id,
        projectId = project_id,
        jobId = job_id,
        skillId = skill_id,
        payloadJson = payload_json,
        status = runCatching { RenderStatus.valueOf(status.uppercase()) }.getOrDefault(RenderStatus.QUEUED),
        priority = priority.toInt(),
        attempts = attempts.toInt(),
        leaseUntil = lease_until,
        createdAt = created_at,
        updatedAt = updated_at,
    )
}
