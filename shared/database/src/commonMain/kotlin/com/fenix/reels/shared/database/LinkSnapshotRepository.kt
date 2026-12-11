package com.fenix.reels.shared.database

import kotlinx.serialization.Serializable

@Serializable
data class StoredSnapshot(
    val id: String,
    val intakeId: String?,
    val url: String,
    val finalUrl: String,
    val title: String,
    val author: String,
    val publishedAt: String,
    val siteName: String,
    val hash: String,
    val htmlPath: String,
    val textPath: String,
    val videoPath: String,
    val audioPath: String,
    val createdAt: String,
)

class LinkSnapshotRepository(private val database: FenixReelsDatabase) {
    fun list(): List<StoredSnapshot> =
        database.linkSnapshotsQueries.selectSnapshots().executeAsList().map { it.toDomain() }

    fun byIntake(intakeId: String): List<StoredSnapshot> =
        database.linkSnapshotsQueries.selectByIntake(intakeId).executeAsList().map { it.toDomain() }

    fun create(snapshot: StoredSnapshot) {
        database.linkSnapshotsQueries.insertSnapshot(
            id = snapshot.id,
            intake_id = snapshot.intakeId,
            url = snapshot.url,
            final_url = snapshot.finalUrl,
            title = snapshot.title,
            author = snapshot.author,
            published_at = snapshot.publishedAt,
            site_name = snapshot.siteName,
            hash = snapshot.hash,
            html_path = snapshot.htmlPath,
            text_path = snapshot.textPath,
            video_path = snapshot.videoPath,
            audio_path = snapshot.audioPath,
            created_at = snapshot.createdAt,
        )
    }

    fun delete(id: String) {
        database.linkSnapshotsQueries.deleteSnapshot(id)
    }

    private fun com.fenix.reels.shared.database.Link_snapshot.toDomain(): StoredSnapshot = StoredSnapshot(
        id = id,
        intakeId = intake_id,
        url = url,
        finalUrl = final_url,
        title = title,
        author = author,
        publishedAt = published_at,
        siteName = site_name,
        hash = hash,
        htmlPath = html_path,
        textPath = text_path,
        videoPath = video_path,
        audioPath = audio_path,
        createdAt = created_at,
    )
}
