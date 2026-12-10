package com.fenix.reels.shared.database

import com.fenix.reels.shared.core.Category as DomainCategory
import com.fenix.reels.shared.core.CategoryKind
import com.fenix.reels.shared.core.CategoryProfile
import com.fenix.reels.shared.database.Category as DbCategory
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class CategoryRepository(private val database: FenixReelsDatabase) {
    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    fun list(includeInactive: Boolean = false): List<DomainCategory> =
        database.categoriesQueries.selectAll().executeAsList()
            .map { it.toDomain() }
            .filter { includeInactive || it.active }

    fun get(id: String): DomainCategory? =
        database.categoriesQueries.selectById(id).executeAsOneOrNull()?.toDomain()

    fun upsert(category: DomainCategory) {
        database.categoriesQueries.insert(
            id = category.id,
            slug = category.slug,
            name = category.name,
            description = category.description,
            kind = category.kind.name,
            parent_id = category.parentId,
            channel_id = category.channelId,
            color = category.color,
            icon = category.icon,
            sort_order = category.sortOrder.toLong(),
            profile_json = json.encodeToString(category.profile),
            active = if (category.active) 1 else 0,
            version = category.version.toLong(),
            created_at = category.createdAt,
            updated_at = category.updatedAt,
        )
    }

    fun delete(id: String) {
        database.categoriesQueries.deleteById(id)
    }

    fun archive(id: String) {
        val current = get(id) ?: return
        upsert(current.copy(active = false, version = current.version + 1))
    }

    private fun DbCategory.toDomain(): DomainCategory = DomainCategory(
        id = id,
        slug = slug,
        name = name,
        description = description,
        kind = runCatching { CategoryKind.valueOf(kind) }.getOrDefault(CategoryKind.EDITORIAL),
        parentId = parent_id,
        channelId = channel_id,
        color = color,
        icon = icon,
        sortOrder = sort_order.toInt(),
        profile = runCatching { json.decodeFromString<CategoryProfile>(profile_json) }
            .getOrDefault(CategoryProfile()),
        active = active != 0L,
        version = version.toInt(),
        createdAt = created_at,
        updatedAt = updated_at,
    )
}
