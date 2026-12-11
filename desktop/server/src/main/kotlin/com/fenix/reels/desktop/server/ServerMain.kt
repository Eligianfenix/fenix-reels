package com.fenix.reels.desktop.server

import com.fenix.reels.shared.core.Category
import com.fenix.reels.shared.core.CategoryKind
import com.fenix.reels.shared.core.CategoryProfile
import com.fenix.reels.shared.core.loadCategoriesSeed
import com.fenix.reels.shared.core.normalizeSlug
import com.fenix.reels.shared.database.CategoryRepository
import com.fenix.reels.shared.database.JvmDatabaseFactory
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationCallPipeline
import io.ktor.server.application.call
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.request.path
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.patch
import io.ktor.server.routing.post
import io.ktor.server.routing.routing
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.nio.file.Path
import java.time.Instant
import java.util.UUID

private val database = JvmDatabaseFactory(File("data/fenix-reels.db")).create()
private val categoryRepository = CategoryRepository(database)

private fun seedIfEmpty() {
    if (categoryRepository.list(includeInactive = true).isEmpty()) {
        loadCategoriesSeed(Path.of("data/seed/categories.json"))
            .forEach { categoryRepository.upsert(it) }
    }
}

@Serializable
private data class CategoryPatch(
    val name: String? = null,
    val slug: String? = null,
    val description: String? = null,
    val kind: CategoryKind? = null,
    val parentId: String? = null,
    val channelId: String? = null,
    val color: String? = null,
    val icon: String? = null,
    val sortOrder: Int? = null,
    val profile: CategoryProfile? = null,
    val active: Boolean? = null,
)

@Serializable
private data class CategoryCreate(
    val slug: String = "",
    val name: String = "",
    val description: String = "",
    val kind: CategoryKind = CategoryKind.EDITORIAL,
    val parentId: String? = null,
    val channelId: String? = null,
    val color: String = "#FFB300",
    val icon: String = "folder",
    val sortOrder: Int = 0,
    val profile: CategoryProfile = CategoryProfile(),
    val active: Boolean = true,
)

fun main() {
    seedIfEmpty()
    embeddedServer(Netty, port = 8080, host = "127.0.0.1") {
        module()
    }.start(wait = true)
}

fun Application.module() {
    install(ContentNegotiation) {
        json(
            Json {
                ignoreUnknownKeys = true
                explicitNulls = false
            },
        )
    }
    intercept(ApplicationCallPipeline.Plugins) {
        val expected = System.getenv("FENIX_SERVER_TOKEN").orEmpty()
        if (expected.isNotBlank() && call.request.path() != "/health") {
            if (call.request.headers["Authorization"] != "Bearer $expected") {
                call.respond(HttpStatusCode.Unauthorized, mapOf("error" to "no autorizado"))
                finish()
            }
        }
    }
    install(CallLogging)
    install(StatusPages) {
        exception<Throwable> { call, cause ->
            call.respond(
                HttpStatusCode.InternalServerError,
                mapOf("error" to (cause.message ?: "internal error")),
            )
        }
    }

    routing {
        get("/health") {
            call.respond(mapOf("status" to "ok", "service" to "fenix-reels-server"))
        }

        get("/categories") {
            val includeInactive = call.request.queryParameters["all"] == "true"
            call.respond(categoryRepository.list(includeInactive))
        }

        get("/categories/{id}") {
            val id = call.parameters["id"].orEmpty()
            val category = categoryRepository.get(id)
            if (category == null) {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "categoría no encontrada"))
            } else {
                call.respond(category)
            }
        }

        post("/categories") {
            val input = call.receive<CategoryCreate>()
            val name = input.name.trim()
            val slug = normalizeSlug(input.slug.ifBlank { name })
            when {
                name.isBlank() -> call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "el nombre no puede estar vacío"),
                )
                slug.isBlank() -> call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "el slug no puede estar vacío"),
                )
                categoryRepository.list(includeInactive = true).any { it.slug == slug } -> call.respond(
                    HttpStatusCode.Conflict,
                    mapOf("error" to "ya existe una categoría con ese slug"),
                )
                else -> {
                    val now = Instant.now().toString()
                    val created = Category(
                        id = UUID.randomUUID().toString(),
                        slug = slug,
                        name = name,
                        description = input.description,
                        kind = input.kind,
                        parentId = input.parentId,
                        channelId = input.channelId,
                        color = input.color,
                        icon = input.icon,
                        sortOrder = input.sortOrder,
                        profile = input.profile,
                        active = input.active,
                        version = 1,
                        createdAt = now,
                        updatedAt = now,
                    )
                    categoryRepository.upsert(created)
                    call.respond(HttpStatusCode.Created, created)
                }
            }
        }

        patch("/categories/{id}") {
            val id = call.parameters["id"].orEmpty()
            val current = categoryRepository.get(id)
            if (current == null) {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "categoría no encontrada"))
                return@patch
            }
            val patch = call.receive<CategoryPatch>()
            val name = patch.name?.trim()?.ifBlank { current.name } ?: current.name
            val slug = normalizeSlug(patch.slug?.ifBlank { current.slug } ?: current.slug)
            val duplicate = categoryRepository.list(includeInactive = true)
                .any { it.id != id && it.slug == slug }
            when {
                slug.isBlank() -> call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "el slug no puede estar vacío"),
                )
                duplicate -> call.respond(
                    HttpStatusCode.Conflict,
                    mapOf("error" to "ya existe una categoría con ese slug"),
                )
                else -> {
                    val updated = current.copy(
                        slug = slug,
                        name = name,
                        description = patch.description ?: current.description,
                        kind = patch.kind ?: current.kind,
                        parentId = patch.parentId ?: current.parentId,
                        channelId = patch.channelId ?: current.channelId,
                        color = patch.color ?: current.color,
                        icon = patch.icon ?: current.icon,
                        sortOrder = patch.sortOrder ?: current.sortOrder,
                        profile = patch.profile ?: current.profile,
                        active = patch.active ?: current.active,
                        version = current.version + 1,
                        updatedAt = Instant.now().toString(),
                    )
                    categoryRepository.upsert(updated)
                    call.respond(updated)
                }
            }
        }

        delete("/categories/{id}") {
            val id = call.parameters["id"].orEmpty()
            val current = categoryRepository.get(id)
            if (current == null) {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "categoría no encontrada"))
            } else {
                categoryRepository.upsert(
                    current.copy(
                        active = false,
                        version = current.version + 1,
                        updatedAt = Instant.now().toString(),
                    ),
                )
                call.respond(HttpStatusCode.NoContent)
            }
        }
    }
}
