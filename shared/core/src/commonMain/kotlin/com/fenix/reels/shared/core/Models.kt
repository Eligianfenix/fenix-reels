package com.fenix.reels.shared.core

import kotlinx.serialization.Serializable

/** Modelo de chat/skills disponible para el selector manual. */
@Serializable
data class ChatModel(
    val id: String,
    val label: String,
    val provider: String,
    val kind: String = "chat",
    val capabilities: List<String> = listOf("chat", "skills"),
    val priority: Int = 100,
    val free: Boolean = true,
    val notes: String = "",
)

/** Servidor de infraestructura que el panel puede prender o apagar. */
@Serializable
data class InfraServer(
    val id: String,
    val name: String,
    val detail: String = "",
    val enabled: Boolean = true,
    val cost: String = "",
)

/** Proveedor de API de IA con su estado y cuota. */
@Serializable
data class InfraApi(
    val id: String,
    val name: String,
    val detail: String = "",
    val enabled: Boolean = true,
    val quota: String = "",
    val keyLabel: String = "",
)

@Serializable
data class InfraSeed(
    val servers: List<InfraServer> = emptyList(),
    val apis: List<InfraApi> = emptyList(),
)
