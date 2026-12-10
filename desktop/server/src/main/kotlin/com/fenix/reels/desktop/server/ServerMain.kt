package com.fenix.reels.desktop.server

import com.fenix.reels.shared.core.Category
import com.fenix.reels.shared.core.CategoryKind
import com.fenix.reels.shared.core.CategoryProfile
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.call
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.routing
import java.time.Instant
import java.util.UUID

private val categories = mutableListOf(
    Category(
        id = "cat-news",
        slug = "noticias",
        name = "Noticias",
        kind = CategoryKind.EDITORIAL,
        profile = CategoryProfile(defaultDurationSec = 90, templateSet = "news_explainer"),
    ),
    Category(
        id = "cat-politics",
        slug = "politica",
        name = "Política",
        kind = CategoryKind.EDITORIAL,
        profile = CategoryProfile(defaultDurationSec = 120, templateSet = "politics_comment"),
    ),
    Category(
        id = "cat-humor",
        slug = "humor",
        name = "Humor",
        kind = CategoryKind.EDITORIAL,
        profile = CategoryProfile(defaultDurationSec = 30, templateSet = "humor_meme"),
    ),
    Category(
        id = "cat-reaction",
        slug = "reacciones",
        name = "Reacciones",
        kind = CategoryKind.EDITORIAL,
        profile = CategoryProfile(defaultDurationSec = 120, templateSet = "reaction_split"),
    ),
)

fun main() {
    embeddedServer(Netty, port = 8080, host = "127.0.0.1") {
        module()
    }.start(wait = true)
}

fun Application.module() {
    install(ContentNegotiation) {
        json()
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
            call.respond(categories)
        }

        post("/categories") {
            val input = call.receive<Category>()
            val now = Instant.now().toString()
            val created = input.copy(
                id = UUID.randomUUID().toString(),
                createdAt = now,
                updatedAt = now,
                version = 1,
            )
            categories += created
            call.respond(HttpStatusCode.Created, created)
        }
    }
}
