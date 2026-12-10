package com.fenix.reels.shared.database

import com.fenix.reels.shared.core.LinkIntake
import com.fenix.reels.shared.core.LinkMode
import com.fenix.reels.shared.database.Link_intake as DbLink

class LinkRepository(private val database: FenixReelsDatabase) {
    fun list(): List<LinkIntake> =
        database.linksQueries.selectAll().executeAsList().map { it.toDomain() }

    fun create(link: LinkIntake) {
        database.linksQueries.insert(
            id = link.id,
            url = link.url,
            kind = link.kind,
            mode = link.mode.name,
            category_id = link.categoryId,
            user_id = link.userId,
            status = link.status,
            created_at = link.createdAt,
        )
    }

    private fun DbLink.toDomain(): LinkIntake = LinkIntake(
        id = id,
        url = url,
        kind = kind,
        mode = runCatching { LinkMode.valueOf(mode) }.getOrDefault(LinkMode.ANALIZAR),
        categoryId = category_id,
        userId = user_id,
        status = status,
        createdAt = created_at,
    )
}
