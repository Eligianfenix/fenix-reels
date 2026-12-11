package com.fenix.reels.desktop.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.fenix.reels.shared.core.Category
import com.fenix.reels.shared.core.CategoryKind
import com.fenix.reels.shared.core.CategoryProfile
import com.fenix.reels.shared.core.ChatModel
import com.fenix.reels.shared.core.InfraApi
import com.fenix.reels.shared.core.InfraServer
import com.fenix.reels.shared.core.LinkIntake
import com.fenix.reels.shared.core.LinkMode
import com.fenix.reels.shared.core.loadCategoriesSeed
import com.fenix.reels.shared.core.loadInfraSeed
import com.fenix.reels.shared.core.loadModelsSeed
import com.fenix.reels.shared.core.normalizeSlug
import com.fenix.reels.shared.database.ArtifactRepository
import com.fenix.reels.shared.database.CategoryRepository
import com.fenix.reels.shared.database.JvmDatabaseFactory
import com.fenix.reels.shared.database.LinkRepository
import com.fenix.reels.shared.database.LinkSnapshotRepository
import com.fenix.reels.shared.database.SessionRepository
import com.fenix.reels.shared.database.SettingsRepository
import com.fenix.reels.shared.database.StoredArtifact
import com.fenix.reels.shared.database.StoredMessage
import com.fenix.reels.shared.database.StoredSession
import com.fenix.reels.shared.database.StoredSnapshot
import com.fenix.reels.shared.database.StoredTask
import com.fenix.reels.shared.database.TaskRepository
import com.fenix.reels.shared.router.CreationMode
import com.fenix.reels.shared.router.IntentOrchestrator
import com.fenix.reels.shared.router.Plan
import com.fenix.reels.shared.network.LinkFetcher
import com.fenix.reels.shared.network.SnapshotStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.awt.Desktop
import java.awt.FileDialog
import java.awt.Frame
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.time.Instant
import java.time.LocalTime
import java.util.UUID
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "Fénix Reels") {
        MaterialTheme {
            App()
        }
    }
}

private enum class AppView { CHAT, HISTORY, TASKS, SETTINGS, USAGE }

private enum class ChatRole { USER, SYSTEM }

private enum class AttachmentKind { IMAGE, VIDEO, AUDIO, FILE }

private data class Attachment(val name: String, val path: String, val kind: AttachmentKind)

private data class Artifact(
    val id: String,
    val kind: String,
    val name: String,
    val path: String,
    val mime: String,
)

private data class ChatMessage(
    val id: String,
    val role: ChatRole,
    val text: String,
    val categoryName: String? = null,
    val plan: Plan? = null,
    val attachments: List<Attachment> = emptyList(),
    val artifacts: List<Artifact> = emptyList(),
    val pendingRequest: String? = null,
    val taskId: String? = null,
    val createdAt: String = Instant.now().toString(),
    val time: String = LocalTime.now().toString().take(5),
)

@Serializable
private data class AttachmentDto(val name: String, val path: String, val kind: String)

@Serializable
private data class ArtifactDto(val id: String, val kind: String, val name: String, val path: String, val mime: String)

private val chatJson = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
}

private fun ChatMessage.toStored(sessionId: String): StoredMessage = StoredMessage(
    id = id,
    sessionId = sessionId,
    role = role.name,
    body = text,
    categoryName = categoryName,
    planJson = plan?.let { chatJson.encodeToString(it) },
    attachmentsJson = chatJson.encodeToString(
        attachments.map { AttachmentDto(it.name, it.path, it.kind.name) },
    ),
    artifactsJson = chatJson.encodeToString(
        artifacts.map { ArtifactDto(it.id, it.kind, it.name, it.path, it.mime) },
    ),
    pendingRequest = pendingRequest,
    createdAt = createdAt,
)

private fun StoredMessage.toChat(): ChatMessage = ChatMessage(
    id = id,
    role = runCatching { ChatRole.valueOf(role) }.getOrDefault(ChatRole.SYSTEM),
    text = body,
    categoryName = categoryName,
    plan = planJson?.let { runCatching { chatJson.decodeFromString<Plan>(it) }.getOrNull() },
    attachments = runCatching {
        chatJson.decodeFromString<List<AttachmentDto>>(attachmentsJson).map {
            Attachment(it.name, it.path, runCatching { AttachmentKind.valueOf(it.kind) }.getOrDefault(AttachmentKind.FILE))
        }
    }.getOrDefault(emptyList()),
    artifacts = runCatching {
        chatJson.decodeFromString<List<ArtifactDto>>(artifactsJson).map {
            Artifact(it.id, it.kind, it.name, it.path, it.mime)
        }
    }.getOrDefault(emptyList()),
    pendingRequest = pendingRequest,
    createdAt = createdAt,
    time = createdAt.substringAfter('T', createdAt).take(5),
)

private val mediaExtensions = mapOf(
    "image" to setOf("jpg", "jpeg", "png", "webp", "gif"),
    "video" to setOf("mp4", "mov", "mkv", "webm"),
    "audio" to setOf("mp3", "wav", "ogg", "m4a", "flac"),
    "file" to setOf("md", "txt", "docx", "pdf", "html", "htm"),
)

@Composable
private fun App() {
    val database = remember { JvmDatabaseFactory(File("data/fenix-reels.db")).create() }
    val categoryRepository = remember { CategoryRepository(database) }
    val linkRepository = remember { LinkRepository(database) }
    val sessionRepository = remember { SessionRepository(database) }
    val taskRepository = remember { TaskRepository(database) }
    val artifactRepository = remember { ArtifactRepository(database) }
    val settingsRepository = remember { SettingsRepository(database) }
    val snapshotRepository = remember { LinkSnapshotRepository(database) }
    val linkFetcher = remember { LinkFetcher() }
    val snapshotStore = remember { SnapshotStore(File("data/snapshots")) }
    val scope = rememberCoroutineScope()
    val categories = remember {
        mutableStateListOf<Category>().apply {
            val seed = loadCategoriesSeed(Path.of("data/seed/categories.json"))
            val persisted = categoryRepository.list()
            if (persisted.isEmpty()) {
                seed.forEach { categoryRepository.upsert(it) }
                addAll(seed)
            } else {
                val refreshed = persisted.map { saved ->
                    val fromSeed = seed.firstOrNull { it.id == saved.id || it.slug == saved.slug }
                    if (fromSeed != null && saved.profile.reasoningGuide.isBlank()) {
                        val merged = saved.copy(
                            name = fromSeed.name,
                            description = fromSeed.description,
                            profile = fromSeed.profile,
                            updatedAt = Instant.now().toString(),
                        )
                        categoryRepository.upsert(merged)
                        merged
                    } else {
                        saved
                    }
                }
                addAll(refreshed)
            }
        }
    }
    val models = remember {
        loadModelsSeed(Path.of("data/seed/models.json"))
            .ifEmpty { listOf(ChatModel("automatic", "Automático (router)", "router")) }
    }
    val infra = remember { loadInfraSeed(Path.of("data/seed/infra.json")) }
    val messages = remember { mutableStateListOf(welcomeMessage()) }
    val dbSessions = remember {
        mutableStateListOf<StoredSession>().apply { addAll(sessionRepository.list()) }
    }
    val attachments = remember { mutableStateListOf<Attachment>() }
    val selectedCategoryIds = remember { mutableStateListOf<String>() }
    val listState = rememberLazyListState()
    val orchestrator = remember { IntentOrchestrator() }

    var input by remember { mutableStateOf("") }
    var currentSessionId by remember { mutableStateOf<String?>(null) }
    var selectedModelId by remember {
        mutableStateOf(settingsRepository.get("chat.model")?.takeIf { it.isNotBlank() })
    }
    var activeMode by remember { mutableStateOf<CreationMode?>(null) }
    var sidebarOpen by remember { mutableStateOf(false) }
    var view by remember { mutableStateOf(AppView.CHAT) }
    var plusPanelOpen by remember { mutableStateOf(false) }
    var mentionVisible by remember { mutableStateOf(false) }
    var mentionStart by remember { mutableStateOf(-1) }
    var mentionQuery by remember { mutableStateOf("") }
    var showCategoryDialog by remember { mutableStateOf(false) }
    val inputFocus = remember { FocusRequester() }
    var focusTick by remember { mutableStateOf(0) }

    LaunchedEffect(focusTick) {
        runCatching { inputFocus.requestFocus() }
    }

    val selectedCategories = categories.filter { it.id in selectedCategoryIds }
    val activeModel = models.firstOrNull { it.id == selectedModelId }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    fun refreshSessions() {
        dbSessions.clear()
        dbSessions.addAll(sessionRepository.list())
    }

    fun sessionFor(text: String): String {
        currentSessionId?.let { return it }
        val id = UUID.randomUUID().toString()
        currentSessionId = id
        sessionRepository.ensureSession(
            id = id,
            title = text.take(56).ifBlank { "Sesión" },
            now = Instant.now().toString(),
        )
        refreshSessions()
        return id
    }

    fun saveMessage(message: ChatMessage) {
        val sessionId = sessionFor(message.text)
        sessionRepository.append(message.toStored(sessionId), touchAt = Instant.now().toString())
        refreshSessions()
    }

    fun recordArtifact(artifact: Artifact) {
        artifactRepository.create(
            StoredArtifact(
                id = artifact.id,
                taskId = null,
                sessionId = currentSessionId,
                kind = artifact.kind,
                name = artifact.name,
                path = artifact.path,
                mime = artifact.mime,
                createdAt = Instant.now().toString(),
            ),
        )
    }

    fun saveTask(plan: Plan, request: String, status: String): String {
        val id = UUID.randomUUID().toString()
        val now = Instant.now().toString()
        taskRepository.create(
            StoredTask(
                id = id,
                sessionId = currentSessionId,
                request = request,
                intent = plan.intent,
                mode = plan.mode,
                status = status,
                stepsJson = plan.steps.joinToString(",") { it.skill },
                error = "",
                createdAt = now,
                updatedAt = now,
            ),
        )
        return id
    }

    fun appendSystem(text: String) {
        val message = ChatMessage(
            id = UUID.randomUUID().toString(),
            role = ChatRole.SYSTEM,
            text = text,
        )
        messages += message
        saveMessage(message)
    }

    fun newSession() {
        messages.clear()
        messages += welcomeMessage()
        attachments.clear()
        selectedCategoryIds.clear()
        activeMode = null
        input = ""
        mentionVisible = false
        currentSessionId = null
        view = AppView.CHAT
    }

    fun insertMention(text: String, categoryId: String? = null) {
        val start = mentionStart.coerceAtLeast(0)
        val end = (start + 1 + mentionQuery.length).coerceAtMost(input.length)
        val before = input.substring(0, start)
        val after = input.substring(end)
        input = before + text + " " + after
        mentionVisible = false
        if (categoryId != null && categoryId !in selectedCategoryIds) {
            selectedCategoryIds += categoryId
        }
        focusTick++
    }

    fun pickMedia(kind: String) {
        val dialog = FileDialog(null as Frame?, "Adjuntar $kind", FileDialog.LOAD)
        dialog.isMultipleMode = true
        dialog.isVisible = true
        val allowed = mediaExtensions[kind].orEmpty()
        dialog.files
            ?.filter { it.extension.lowercase() in allowed }
            ?.forEach { file ->
                if (attachments.none { it.path == file.absolutePath }) {
                    attachments += Attachment(
                        name = file.name,
                        path = file.absolutePath,
                        kind = when (kind) {
                            "image" -> AttachmentKind.IMAGE
                            "video" -> AttachmentKind.VIDEO
                            "audio" -> AttachmentKind.AUDIO
                            else -> AttachmentKind.FILE
                        },
                    )
                }
            }
    }

    fun artifactFor(plan: Plan, request: String, categoryName: String?): Artifact? {
        val mode = CreationMode.fromId(plan.mode) ?: return null
        if (mode.artifactKind == "IMAGE" || mode.artifactKind == "VIDEO" || mode.artifactKind == "AUDIO") {
            return null
        }
        val dir = File("data/artifacts").apply { mkdirs() }
        val fileName = "${mode.id}-${System.currentTimeMillis()}.md"
        val file = File(dir, fileName)
        val body = buildString {
            appendLine("# ${mode.label}")
            appendLine()
            appendLine("Pedido: $request")
            categoryName?.let { appendLine("Categoría: $it") }
            appendLine("Modelo: ${activeModel?.label ?: "Automático (router)"}")
            plan.durationSec?.let { appendLine("Duración: ${it}s") }
            plan.platform?.let { appendLine("Plataforma: $it") }
            plan.linkMode?.let { appendLine("Modo de enlace: ${it.name.lowercase()}") }
            appendLine()
            appendLine("## Plan")
            plan.steps.forEach { appendLine("- ${it.skill} (${it.capability})") }
            appendLine()
            appendLine("## Contenido")
            appendLine("Borrador generado desde el chat de Fénix Reels.")
            appendLine("La generación real de contenido se conecta en los hitos 2 y 3.")
        }
        file.writeText(body)
        return Artifact(
            id = UUID.randomUUID().toString(),
            kind = mode.artifactKind,
            name = fileName,
            path = file.absolutePath,
            mime = "text/markdown",
        )
    }

    fun send() {
        val clean = input.trim()
        if (clean.isEmpty() && attachments.isEmpty()) return
        val mentionedIds = Regex("@([\\p{L}0-9_-]+)")
            .findAll(clean)
            .map { it.groupValues[1] }
            .mapNotNull { token ->
                categories.firstOrNull {
                    it.slug.equals(token, ignoreCase = true) || it.name.equals(token, ignoreCase = true)
                }?.id
            }
            .toList()
        val categoryIds = (mentionedIds + selectedCategoryIds).distinct()
        val category = categories.firstOrNull { it.id == categoryIds.firstOrNull() }
        val plan = orchestrator.plan(
            request = clean,
            categoryIds = categoryIds,
            mode = activeMode?.id,
            modelId = selectedModelId,
            attachments = attachments.map { it.path },
        )

        plan.linkUrl?.let { url ->
            val intakeId = UUID.randomUUID().toString()
            linkRepository.create(
                LinkIntake(
                    id = intakeId,
                    url = url,
                    mode = plan.linkMode ?: LinkMode.ANALIZAR,
                    categoryId = categoryIds.firstOrNull(),
                    userId = "local",
                    status = "queued",
                    createdAt = Instant.now().toString(),
                ),
            )
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        val extracted = linkFetcher.fetch(url)
                        val files = snapshotStore.save(intakeId, extracted)
                        snapshotRepository.create(
                            StoredSnapshot(
                                id = UUID.randomUUID().toString(),
                                intakeId = intakeId,
                                url = extracted.url,
                                finalUrl = extracted.finalUrl,
                                title = extracted.title,
                                author = extracted.author,
                                publishedAt = extracted.publishedAt,
                                siteName = extracted.siteName,
                                hash = extracted.hash,
                                htmlPath = files.htmlPath,
                                textPath = files.textPath,
                                videoPath = extracted.videoUrl,
                                audioPath = "",
                                createdAt = Instant.now().toString(),
                            ),
                        )
                        extracted to files
                    }
                }
                result.onSuccess { (extracted, files) ->
                    val body = buildString {
                        appendLine("Enlace analizado: ${extracted.title.ifBlank { url }}")
                        extracted.siteName.takeIf { it.isNotBlank() }?.let { appendLine("Medio: $it") }
                        extracted.author.takeIf { it.isNotBlank() }?.let { appendLine("Autor: $it") }
                        extracted.publishedAt.takeIf { it.isNotBlank() }?.let { appendLine("Publicado: $it") }
                        appendLine("URL final: ${extracted.finalUrl}")
                        appendLine("Hash: ${extracted.hash.take(16)}…")
                        appendLine()
                        appendLine(extracted.text.take(600))
                    }
                    val message = ChatMessage(
                        id = UUID.randomUUID().toString(),
                        role = ChatRole.SYSTEM,
                        text = body,
                        artifacts = listOf(
                            Artifact(
                                id = UUID.randomUUID().toString(),
                                kind = "SNAPSHOT",
                                name = "page.html",
                                path = files.htmlPath,
                                mime = "text/html",
                            ),
                            Artifact(
                                id = UUID.randomUUID().toString(),
                                kind = "TEXT",
                                name = "content.md",
                                path = files.textPath,
                                mime = "text/markdown",
                            ),
                        ),
                    )
                    messages += message
                    saveMessage(message)
                }.onFailure { error ->
                    appendSystem("No se pudo leer el enlace: ${error.message ?: "error de red"}")
                }
            }
        }

        val userMessage = ChatMessage(
            id = UUID.randomUUID().toString(),
            role = ChatRole.USER,
            text = clean.ifBlank { "(adjuntos)" },
            categoryName = category?.name,
            attachments = attachments.toList(),
        )
        messages += userMessage
        saveMessage(userMessage)

        if (plan.requiresAuthorization) {
            val proposed = CreationMode.fromId(plan.proposedMode)
            val taskId = saveTask(plan, clean, "waiting_authorization")
            val systemMessage = ChatMessage(
                id = UUID.randomUUID().toString(),
                role = ChatRole.SYSTEM,
                text = "Para crear ${proposed?.label?.lowercase() ?: "contenido"} necesito tu autorización. " +
                    "No se envió nada al servidor todavía.",
                categoryName = category?.name,
                plan = plan,
                pendingRequest = clean,
                taskId = taskId,
            )
            messages += systemMessage
            saveMessage(systemMessage)
        } else {
            val artifact = artifactFor(plan, clean, category?.name)
            artifact?.let { recordArtifact(it) }
            val taskId = when {
                plan.intent == "chat" -> null
                plan.steps.isEmpty() -> saveTask(plan, clean, "done")
                else -> saveTask(plan, clean, "queued")
            }
            val systemMessage = ChatMessage(
                id = UUID.randomUUID().toString(),
                role = ChatRole.SYSTEM,
                text = when {
                    plan.intent == "chat" -> "Chat normal. Nada se envió al servidor."
                    plan.steps.isEmpty() -> "Sin trabajo pendiente."
                    else -> "Plan generado:"
                },
                categoryName = category?.name,
                plan = plan,
                artifacts = listOfNotNull(artifact),
                taskId = taskId,
            )
            messages += systemMessage
            saveMessage(systemMessage)
        }
        input = ""
        attachments.clear()
        mentionVisible = false
        focusTick++
    }

    fun authorize(message: ChatMessage) {
        val plan = message.plan ?: return
        val mode = CreationMode.fromId(plan.proposedMode)
        val request = message.pendingRequest.orEmpty()
        activeMode = mode
        val confirmed = orchestrator.plan(
            request = request,
            categoryIds = plan.categoryIds,
            mode = mode?.id,
            modelId = plan.modelId,
        )
        val artifact = artifactFor(confirmed, request, message.categoryName)
        artifact?.let { recordArtifact(it) }
        val taskId = message.taskId ?: saveTask(confirmed, request, "queued")
        if (message.taskId != null) {
            taskRepository.updateStatus(
                id = message.taskId,
                status = if (confirmed.steps.isEmpty()) "done" else "queued",
                error = "",
                now = Instant.now().toString(),
            )
        }
        val systemMessage = ChatMessage(
            id = UUID.randomUUID().toString(),
            role = ChatRole.SYSTEM,
            text = "Autorizado. Plan generado:",
            categoryName = message.categoryName,
            plan = confirmed,
            artifacts = listOfNotNull(artifact),
            taskId = taskId,
        )
        messages += systemMessage
        saveMessage(systemMessage)
    }

    fun download(artifact: Artifact) {
        val targetDir = File(System.getProperty("user.home"), "Descargas/fenix-reels").apply { mkdirs() }
        val target = File(targetDir, artifact.name)
        runCatching { Files.copy(File(artifact.path).toPath(), target.toPath()) }
        appendSystem("Descargado en ${target.absolutePath}")
    }

    fun share(artifact: Artifact) {
        runCatching {
            Toolkit.getDefaultToolkit().systemClipboard
                .setContents(StringSelection(File(artifact.path).absolutePath), null)
        }
        appendSystem("Ruta copiada al portapapeles: ${artifact.path}")
    }

    fun open(path: String) {
        runCatching { Desktop.getDesktop().open(File(path)) }
            .onFailure { appendSystem("No se pudo abrir el archivo: $path") }
    }

    val mentionItems = remember(mentionQuery, categories) {
        val commands = listOf(
            MentionItem("@crear_categoria", "Crear una categoría", "crear_categoria"),
            MentionItem("@investigar", "Investigar el tema", "investigar"),
            MentionItem("@analizar_enlace", "Analizar un enlace", "analizar_enlace"),
            MentionItem("@generar_video", "Generar un video", "generar_video"),
            MentionItem("@replicar", "Replicar/difundir", "replicar"),
            MentionItem("@contradecir", "Contradecir con evidencia", "contradecir"),
            MentionItem("@analizar", "Analizar contexto", "analizar"),
            MentionItem("@reaccionar", "Preparar reacción", "reaccionar"),
        )
        val categoryItems = categories.map {
            MentionItem("@${it.slug}", "${it.name} · ${it.description}", "category:${it.id}")
        }
        (categoryItems + commands).filter {
            mentionQuery.isBlank() ||
                it.label.contains(mentionQuery, ignoreCase = true) ||
                it.description.contains(mentionQuery, ignoreCase = true)
        }
    }

    Row(modifier = Modifier.fillMaxSize()) {
        if (sidebarOpen) {
            Sidebar(
                current = view,
                onNavigate = {
                    view = it
                    sidebarOpen = false
                },
                onNewSession = { newSession() },
                onClose = { sidebarOpen = false },
            )
        }

        Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
            TopBar(
                onMenu = { sidebarOpen = !sidebarOpen },
                title = when (view) {
                    AppView.CHAT -> "Fénix Reels"
                    AppView.HISTORY -> "Historial"
                    AppView.TASKS -> "Tareas"
                    AppView.SETTINGS -> "Ajustes"
                    AppView.USAGE -> "Panel de uso"
                },
                subtitle = when (view) {
                    AppView.CHAT -> "Chat de producción · @fichas · modos · modelos"
                    AppView.USAGE -> "Servidores y APIs en un solo lugar"
                    else -> "Fénix Reels · fundaciones"
                },
                onUsage = { view = AppView.USAGE },
            )

            when (view) {
                AppView.CHAT -> ChatScreen(
                    messages = messages,
                    listState = listState,
                    input = input,
                    onInputChange = { newValue ->
                        input = newValue
                        val at = newValue.lastIndexOf('@')
                        if (at >= 0) {
                            val query = newValue.substring(at + 1)
                            if (query.none { it.isWhitespace() }) {
                                mentionStart = at
                                mentionQuery = query
                                mentionVisible = true
                            } else {
                                mentionVisible = false
                            }
                        } else {
                            mentionVisible = false
                        }
                    },
                    onSend = { send() },
                    plusOpen = plusPanelOpen,
                    onPlus = { plusPanelOpen = !plusPanelOpen },
                    onDismissPlus = { plusPanelOpen = false },
                    onPickMedia = { kind -> pickMedia(kind) },
                    onPickMode = { mode ->
                        activeMode = if (activeMode == mode) null else mode
                        plusPanelOpen = false
                    },
                    onInsertCommand = { command ->
                        input = if (input.isBlank()) "$command " else "$input $command "
                        plusPanelOpen = false
                        focusTick++
                    },
                    onNewCategory = {
                        plusPanelOpen = false
                        showCategoryDialog = true
                    },
                    activeMode = activeMode,
                    onClearMode = { activeMode = null },
                    models = models,
                    activeModel = activeModel,
                    onSelectModel = { model ->
                        selectedModelId = model?.id
                        settingsRepository.set(
                            "chat.model",
                            model?.id ?: "",
                            Instant.now().toString(),
                        )
                    },
                    selectedCategories = selectedCategories,
                    onRemoveCategory = { selectedCategoryIds.remove(it.id) },
                    attachments = attachments,
                    onRemoveAttachment = { attachments.remove(it) },
                    mentionVisible = mentionVisible,
                    mentionItems = mentionItems,
                    onMentionSelected = { item ->
                        if (item.action.startsWith("category:")) {
                            insertMention(item.label, item.action.removePrefix("category:"))
                        } else {
                            insertMention(item.label)
                        }
                    },
                    onDismissMention = { mentionVisible = false },
                    onAuthorize = { authorize(it) },
                    onReject = { appendSystem("Creación cancelada. No se envió nada.") },
                    onOpenArtifact = { open(it.path) },
                    onDownloadArtifact = { download(it) },
                    onShareArtifact = { share(it) },
                    inputFocus = inputFocus,
                )

                AppView.HISTORY -> HistoryScreen(
                    sessions = dbSessions.toList(),
                    messageCount = { id -> sessionRepository.messages(id).size },
                    onOpen = { id ->
                        messages.clear()
                        messages.addAll(sessionRepository.messages(id).map { it.toChat() })
                        currentSessionId = id
                        view = AppView.CHAT
                    },
                )

                AppView.TASKS -> TasksScreen(
                    tasks = remember(view) { taskRepository.list() },
                    artifacts = remember(view) { artifactRepository.list() },
                    onOpen = { view = AppView.CHAT },
                )

                AppView.SETTINGS -> SettingsScreen(
                    onManageCategories = { view = AppView.CHAT },
                    models = models,
                )

                AppView.USAGE -> UsageScreen(infra.servers, infra.apis)
            }
        }
    }

    if (showCategoryDialog) {
        CategoryDialog(
            existingSlugs = categories.map { it.slug }.toSet(),
            onDismiss = { showCategoryDialog = false },
            onCreate = { name, duration, kind, reasoning ->
                val slug = normalizeSlug(name)
                val created = Category(
                    id = UUID.randomUUID().toString(),
                    slug = slug,
                    name = name,
                    kind = kind,
                    sortOrder = categories.size,
                    profile = CategoryProfile(
                        defaultDurationSec = duration,
                        reasoningGuide = reasoning,
                    ),
                    createdAt = Instant.now().toString(),
                    updatedAt = Instant.now().toString(),
                )
                categoryRepository.upsert(created)
                categories += created
                if (created.id !in selectedCategoryIds) selectedCategoryIds += created.id
                showCategoryDialog = false
            },
        )
    }
}

private data class MentionItem(
    val label: String,
    val description: String,
    val action: String,
)

private fun welcomeMessage() = ChatMessage(
    id = UUID.randomUUID().toString(),
    role = ChatRole.SYSTEM,
    text = "Escribí un pedido. Usá @ para elegir una o más fichas de categoría o una skill. " +
        "El menú + agrega fotos, cámara, archivos, audio y modos de creación. " +
        "Sin un modo activo, esto es un chat normal: nada se envía al servidor.",
)

@Composable
private fun TopBar(
    onMenu: () -> Unit,
    title: String,
    subtitle: String,
    onUsage: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(onClick = onMenu) { Text("☰") }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall)
        }
        TextButton(onClick = onUsage) { Text("📊 Uso") }
    }
}

@Composable
private fun Sidebar(
    current: AppView,
    onNavigate: (AppView) -> Unit,
    onNewSession: () -> Unit,
    onClose: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(250.dp)
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text("Fénix Reels", style = MaterialTheme.typography.titleLarge)
        Text("v0.4.0 · fundaciones", style = MaterialTheme.typography.labelSmall)
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        SidebarButton("Chat", current == AppView.CHAT) { onNavigate(AppView.CHAT) }
        SidebarButton("Historial", current == AppView.HISTORY) { onNavigate(AppView.HISTORY) }
        SidebarButton("Cola de tareas", current == AppView.TASKS) { onNavigate(AppView.TASKS) }
        SidebarButton("Ajustes", current == AppView.SETTINGS) { onNavigate(AppView.SETTINGS) }
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        Button(onClick = onNewSession, modifier = Modifier.fillMaxWidth()) { Text("Nueva sesión") }
        TextButton(onClick = onClose, modifier = Modifier.fillMaxWidth()) { Text("Cerrar menú") }
    }
}

@Composable
private fun SidebarButton(label: String, selected: Boolean, onClick: () -> Unit) {
    if (selected) {
        Button(onClick = onClick, modifier = Modifier.fillMaxWidth()) { Text(label) }
    } else {
        TextButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) { Text(label) }
    }
}

@Composable
private fun ChatScreen(
    messages: List<ChatMessage>,
    listState: androidx.compose.foundation.lazy.LazyListState,
    input: String,
    onInputChange: (String) -> Unit,
    onSend: () -> Unit,
    plusOpen: Boolean,
    onPlus: () -> Unit,
    onDismissPlus: () -> Unit,
    onPickMedia: (String) -> Unit,
    onPickMode: (CreationMode) -> Unit,
    onInsertCommand: (String) -> Unit,
    onNewCategory: () -> Unit,
    activeMode: CreationMode?,
    onClearMode: () -> Unit,
    models: List<ChatModel>,
    activeModel: ChatModel?,
    onSelectModel: (ChatModel?) -> Unit,
    selectedCategories: List<Category>,
    onRemoveCategory: (Category) -> Unit,
    attachments: List<Attachment>,
    onRemoveAttachment: (Attachment) -> Unit,
    mentionVisible: Boolean,
    mentionItems: List<MentionItem>,
    onMentionSelected: (MentionItem) -> Unit,
    onDismissMention: () -> Unit,
    onAuthorize: (ChatMessage) -> Unit,
    onReject: () -> Unit,
    onOpenArtifact: (Artifact) -> Unit,
    onDownloadArtifact: (Artifact) -> Unit,
    onShareArtifact: (Artifact) -> Unit,
    inputFocus: FocusRequester,
) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(messages, key = { it.id }) { message ->
                MessageCard(
                    message = message,
                    onAuthorize = onAuthorize,
                    onReject = onReject,
                    onOpenArtifact = onOpenArtifact,
                    onDownloadArtifact = onDownloadArtifact,
                    onShareArtifact = onShareArtifact,
                )
            }
        }

        if (attachments.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(attachments, key = { it.path }) { attachment ->
                    Card {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "${attachmentIcon(attachment.kind)} ${attachment.name}",
                                style = MaterialTheme.typography.labelMedium,
                            )
                            TextButton(onClick = { onRemoveAttachment(attachment) }) { Text("×") }
                        }
                    }
                }
            }
        }

        if (mentionVisible) {
            Card(modifier = Modifier.fillMaxWidth().heightIn(max = 190.dp)) {
                if (mentionItems.isEmpty()) {
                    Text(
                        "Sin coincidencias. Podés crear una categoría con @crear_categoria.",
                        modifier = Modifier.padding(10.dp),
                        style = MaterialTheme.typography.bodySmall,
                    )
                } else {
                    LazyColumn {
                        items(mentionItems, key = { it.label }) { item ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(item.label)
                                        Text(item.description, style = MaterialTheme.typography.labelSmall)
                                    }
                                },
                                onClick = { onMentionSelected(item) },
                            )
                        }
                    }
                }
            }
            TextButton(onClick = onDismissMention) { Text("Cerrar sugerencias") }
        }

        if (plusOpen) {
            PlusPanel(
                activeMode = activeMode,
                onPickMedia = onPickMedia,
                onPickMode = onPickMode,
                onInsertCommand = onInsertCommand,
                onNewCategory = onNewCategory,
                onClose = onDismissPlus,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ModelSelector(
                models = models,
                activeModel = activeModel,
                onSelectModel = onSelectModel,
            )
            activeMode?.let { mode ->
                ModeChip(mode = mode, onClear = onClearMode)
            }
            selectedCategories.forEach { category ->
                CategoryChip(category = category, onRemove = { onRemoveCategory(category) })
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(onClick = onPlus) { Text("+") }

            OutlinedTextField(
                value = input,
                onValueChange = onInputChange,
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(inputFocus)
                    .onPreviewKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown && event.key == Key.Enter) {
                            onSend()
                            true
                        } else {
                            false
                        }
                    },
                placeholder = { Text("Pedido, @ficha, enlace o adjunto…") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSend() }),
            )

            Button(onClick = onSend, enabled = input.isNotBlank()) { Text("Enviar") }
        }

        Text(
            when {
                activeMode != null -> "Modo ${activeMode.label} autorizado. Se enviará al servidor cuando envíes el mensaje."
                else -> "Chat normal: nada se envía al servidor hasta que envíes el mensaje. " +
                    "Los modos de creación requieren autorización."
            },
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
private fun PlusPanel(
    activeMode: CreationMode?,
    onPickMedia: (String) -> Unit,
    onPickMode: (CreationMode) -> Unit,
    onInsertCommand: (String) -> Unit,
    onNewCategory: () -> Unit,
    onClose: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(10.dp).heightIn(max = 350.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MediaTile("🖼", "Fotos", Modifier.weight(1f)) { onPickMedia("image") }
                MediaTile("📷", "Cámara", Modifier.weight(1f)) { onPickMedia("video") }
                MediaTile("📄", "Archivos", Modifier.weight(1f)) { onPickMedia("file") }
                MediaTile("🎙", "Audio", Modifier.weight(1f)) { onPickMedia("audio") }
            }
            Text(
                "Cámara: en Linux abre el selector de video. La cámara en vivo llega con Android.",
                style = MaterialTheme.typography.labelSmall,
            )
            HorizontalDivider()
            CreationMode.entries.forEach { mode ->
                OptionRow(
                    icon = modeIcon(mode),
                    title = mode.label,
                    subtitle = mode.description,
                    selected = activeMode == mode,
                    onClick = { onPickMode(mode) },
                )
            }
            HorizontalDivider()
            Text("Acciones", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(onClick = { onInsertCommand("@investigar") }) { Text("@investigar") }
                TextButton(onClick = { onInsertCommand("@analizar_enlace") }) { Text("@analizar_enlace") }
                TextButton(onClick = onNewCategory) { Text("@crear_categoria") }
            }
            TextButton(onClick = onClose) { Text("Cerrar menú") }
        }
    }
}

@Composable
private fun MediaTile(icon: String, label: String, modifier: Modifier, onClick: () -> Unit) {
    Card(modifier = modifier.clickable(onClick = onClick)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(icon, style = MaterialTheme.typography.headlineSmall)
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun OptionRow(
    icon: String,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(icon, style = MaterialTheme.typography.titleMedium)
        Column(modifier = Modifier.weight(1f)) {
            Text(if (selected) "✓ $title" else title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun ModelSelector(
    models: List<ChatModel>,
    activeModel: ChatModel?,
    onSelectModel: (ChatModel?) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        TextButton(onClick = { expanded = !expanded }) {
            Text("Modelo: ${activeModel?.label ?: "Automático (router)"} ▾")
        }
        if (expanded) {
            Card(modifier = Modifier.widthIn(min = 260.dp, max = 420.dp)) {
                Column(
                    modifier = Modifier
                        .heightIn(max = 240.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(6.dp),
                ) {
                    OptionRow(
                        icon = if (activeModel == null) "✓" else "•",
                        title = "Automático (router)",
                        subtitle = "El router elige proveedor, modelo y clave",
                        selected = activeModel == null,
                        onClick = {
                            onSelectModel(null)
                            expanded = false
                        },
                    )
                    HorizontalDivider()
                    models.filter { it.id != "automatic" }.forEach { model ->
                        OptionRow(
                            icon = if (activeModel?.id == model.id) "✓" else "•",
                            title = model.label,
                            subtitle = "${model.provider} · ${if (model.free) "gratis" else "con costo"}",
                            selected = activeModel?.id == model.id,
                            onClick = {
                                onSelectModel(model)
                                expanded = false
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeChip(mode: CreationMode, onClear: () -> Unit) {
    Card {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("${modeIcon(mode)} ${mode.label}", style = MaterialTheme.typography.labelMedium)
            TextButton(onClick = onClear) { Text("×") }
        }
    }
}

@Composable
private fun CategoryChip(category: Category, onRemove: () -> Unit) {
    Card {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("@${category.slug}", style = MaterialTheme.typography.labelMedium)
            TextButton(onClick = onRemove) { Text("×") }
        }
    }
}

@Composable
private fun MessageCard(
    message: ChatMessage,
    onAuthorize: (ChatMessage) -> Unit,
    onReject: () -> Unit,
    onOpenArtifact: (Artifact) -> Unit,
    onDownloadArtifact: (Artifact) -> Unit,
    onShareArtifact: (Artifact) -> Unit,
) {
    val isUser = message.role == ChatRole.USER
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
    ) {
        Card(modifier = Modifier.widthIn(max = 760.dp)) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(if (isUser) "Vos" else "Fénix", style = MaterialTheme.typography.labelMedium)
                    if (message.categoryName != null) {
                        Text("@${message.categoryName}", style = MaterialTheme.typography.labelSmall)
                    }
                    Text(message.time, style = MaterialTheme.typography.labelSmall)
                }
                Text(message.text, style = MaterialTheme.typography.bodyMedium)
                if (message.attachments.isNotEmpty()) {
                    Text(
                        "Adjuntos: " + message.attachments.joinToString { it.name },
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
                message.plan?.let { plan ->
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            "Intención: ${plan.intent}${plan.mode?.let { " · modo $it" } ?: ""}",
                            style = MaterialTheme.typography.labelMedium,
                        )
                        plan.modelId?.let { Text("Modelo: $it (prioridad)", style = MaterialTheme.typography.bodySmall) }
                        if (plan.categoryAliases.isNotEmpty()) {
                            Text(
                                "Fichas: " + plan.categoryAliases.joinToString { "@$it" },
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        plan.durationSec?.let { Text("Duración: ${it}s", style = MaterialTheme.typography.bodySmall) }
                        plan.platform?.let { Text("Plataforma: $it", style = MaterialTheme.typography.bodySmall) }
                        plan.linkMode?.let {
                            Text("Modo de enlace: ${it.name.lowercase()}", style = MaterialTheme.typography.bodySmall)
                        }
                        plan.commands.takeIf { it.isNotEmpty() }?.let {
                            Text("Comandos: " + it.joinToString { "@$it" }, style = MaterialTheme.typography.bodySmall)
                        }
                        plan.skills.takeIf { it.isNotEmpty() }?.let {
                            Text("Skills: " + it.joinToString(), style = MaterialTheme.typography.bodySmall)
                        }
                        plan.steps.forEach { step ->
                            Text("• ${step.skill} (${step.capability})", style = MaterialTheme.typography.bodySmall)
                        }
                        if (plan.notes.isNotBlank()) {
                            Text(plan.notes, style = MaterialTheme.typography.labelSmall)
                        }
                        if (plan.requiresAuthorization) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Button(onClick = { onAuthorize(message) }) { Text("Autorizar") }
                                TextButton(onClick = onReject) { Text("No") }
                            }
                        }
                    }
                }
                message.artifacts.forEach { artifact ->
                    ArtifactCard(
                        artifact = artifact,
                        onOpen = { onOpenArtifact(artifact) },
                        onDownload = { onDownloadArtifact(artifact) },
                        onShare = { onShareArtifact(artifact) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ArtifactCard(
    artifact: Artifact,
    onOpen: () -> Unit,
    onDownload: () -> Unit,
    onShare: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                "${artifactIcon(artifact.kind)} ${artifact.kind} · ${artifact.name}",
                style = MaterialTheme.typography.labelMedium,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onOpen) { Text("Ver") }
                TextButton(onClick = onDownload) { Text("Descargar") }
                TextButton(onClick = onShare) { Text("Compartir") }
            }
        }
    }
}

@Composable
private fun HistoryScreen(
    sessions: List<StoredSession>,
    messageCount: (String) -> Int,
    onOpen: (String) -> Unit,
) {
    Screen("Historial", "Sesiones guardadas en SQLite.") {
        if (sessions.isEmpty()) {
            Text(
                "Todavía no hay sesiones guardadas. Enviá un mensaje y quedará acá.",
                style = MaterialTheme.typography.bodySmall,
            )
        }
        sessions.forEach { session ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(session.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${messageCount(session.id)} mensajes · ${session.updatedAt.take(16).replace('T', ' ')}",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    TextButton(onClick = { onOpen(session.id) }) { Text("Abrir") }
                }
            }
        }
        Text(
            "Las sesiones se guardan en `data/fenix-reels.db` y sobreviven al reinicio.",
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
private fun TasksScreen(
    tasks: List<StoredTask>,
    artifacts: List<StoredArtifact>,
    onOpen: () -> Unit,
) {
    val pending = tasks.filter { it.status == "queued" || it.status == "waiting_authorization" }
    val done = tasks.filter { it.status == "done" }
    val failed = tasks.filter { it.status == "failed" }

    fun statusLabel(status: String): String = when (status) {
        "waiting_authorization" -> "Esperando autorización"
        "queued" -> "En proceso"
        "done" -> "Terminada"
        "failed" -> "Fallida"
        else -> status
    }

    Screen("Cola de tareas", "Tareas guardadas en SQLite, con sus resultados.") {
        Text("En proceso (${pending.size})", style = MaterialTheme.typography.titleMedium)
        pending.forEach { task ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(task.request.take(70), style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${task.intent}${task.mode?.let { " · $it" } ?: ""} · ${statusLabel(task.status)}",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Text("Pasos: ${task.stepsJson}", style = MaterialTheme.typography.labelSmall)
                    }
                    TextButton(onClick = onOpen) { Text("Abrir chat") }
                }
            }
        }

        Text("Terminadas (${done.size})", style = MaterialTheme.typography.titleMedium)
        done.forEach { task ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(task.request.take(70), style = MaterialTheme.typography.titleSmall)
                        Text("${task.intent} · ${statusLabel(task.status)}", style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton(onClick = onOpen) { Text("Abrir chat") }
                }
            }
        }

        Text("Resultados (${artifacts.size})", style = MaterialTheme.typography.titleMedium)
        artifacts.forEach { artifact ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "${artifactIcon(artifact.kind)} ${artifact.name}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    TextButton(onClick = onOpen) { Text("Abrir chat") }
                }
            }
        }

        Text("Fallidas (${failed.size})", style = MaterialTheme.typography.titleMedium)
        failed.forEach { task ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(task.request.take(70), style = MaterialTheme.typography.titleSmall)
                    Text(task.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        Text(
            "Los estados se actualizan al enviar y al autorizar. La ejecución real llega en el Hito 1.",
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
private fun SettingsScreen(onManageCategories: () -> Unit, models: List<ChatModel>) {
    Screen("Ajustes", "Servidor, modelos y preferencias. Las APIs viven en el Panel de uso.") {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Servidor", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = "",
                    onValueChange = {},
                    label = { Text("URL del servidor (Hito 1)") },
                )
                Text("Modelos de chat", style = MaterialTheme.typography.titleMedium)
                models.filter { it.id != "automatic" }.forEach { model ->
                    Text(
                        "${model.priority}. ${model.label} · ${model.provider}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Text(
                    "El modelo elegido en el chat tiene prioridad en el router; los demás no responden salvo fallo o falta de cuota.",
                    style = MaterialTheme.typography.labelSmall,
                )
                TextButton(onClick = onManageCategories) { Text("Gestionar categorías en el chat") }
            }
        }
        Text("La conexión real de APIs se implementa en el Hito 1.", style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun UsageScreen(serversSeed: List<InfraServer>, apisSeed: List<InfraApi>) {
    val servers = remember {
        mutableStateListOf<InfraServer>().apply { addAll(serversSeed) }
    }
    val apis = remember {
        mutableStateListOf<InfraApi>().apply { addAll(apisSeed) }
    }
    val apiKeys = remember { mutableStateMapOf<String, String>() }
    var keyDialogFor by remember { mutableStateOf<InfraApi?>(null) }
    var addDialog by remember { mutableStateOf(false) }
    var testResult by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    Screen("Panel de uso", "Servidores arriba, APIs debajo. Prendé, apagá y gestioná claves.") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Servidores", style = MaterialTheme.typography.titleMedium)
            servers.forEach { server ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(12.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(server.name, style = MaterialTheme.typography.titleMedium)
                            Text(server.detail, style = MaterialTheme.typography.bodySmall)
                            Text(
                                "${server.cost} · ${if (server.enabled) "encendido" else "apagado"}",
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                        Switch(
                            checked = server.enabled,
                            onCheckedChange = { value ->
                                val index = servers.indexOfFirst { it.id == server.id }
                                if (index >= 0) servers[index] = servers[index].copy(enabled = value)
                            },
                        )
                    }
                }
            }

            HorizontalDivider()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("APIs de IA", style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = { addDialog = true }) { Text("Agregar proveedor") }
            }
            apis.forEach { api ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(api.name, style = MaterialTheme.typography.titleMedium)
                                Text("${api.detail} · ${api.quota}", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    "Clave: " + when {
                                        apiKeys[api.id] != null -> "•••• configurada"
                                        api.keyLabel.isNotBlank() -> "${api.keyLabel} (sin cargar)"
                                        else -> "sin cargar"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                            Switch(
                                checked = api.enabled,
                                onCheckedChange = { value ->
                                    val index = apis.indexOfFirst { it.id == api.id }
                                    if (index >= 0) apis[index] = apis[index].copy(enabled = value)
                                },
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            TextButton(onClick = { keyDialogFor = api }) { Text("Cambiar clave") }
                            TextButton(onClick = {
                                testResult = testResult +
                                    (api.id to "Sin colector real todavía (Hito 7): no se probó la red.")
                            }) { Text("Probar conexión") }
                            testResult[api.id]?.let {
                                Text(it, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
            Text(
                "Los colectores de cuota y las pruebas de red se implementan en el Hito 7. " +
                    "El interruptor ya define qué recursos puede usar el router.",
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }

    keyDialogFor?.let { api ->
        var key by remember(api.id) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { keyDialogFor = null },
            title = { Text("Clave de ${api.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = key,
                        onValueChange = { key = it },
                        label = { Text("API key") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                    )
                    Text(
                        "La clave se guarda en memoria hasta el Hito 7. No se muestra ni se registra.",
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (key.isNotBlank()) apiKeys[api.id] = key
                        keyDialogFor = null
                    },
                ) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = { keyDialogFor = null }) { Text("Cancelar") } },
        )
    }

    if (addDialog) {
        var name by remember { mutableStateOf("") }
        var detail by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { addDialog = false },
            title = { Text("Agregar proveedor") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre") })
                    OutlinedTextField(value = detail, onValueChange = { detail = it }, label = { Text("Detalle / modelo") })
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (name.isNotBlank()) {
                            apis += InfraApi(
                                id = normalizeSlug(name),
                                name = name.trim(),
                                detail = detail.trim(),
                                enabled = true,
                                quota = "sin datos",
                            )
                        }
                        addDialog = false
                    },
                ) { Text("Agregar") }
            },
            dismissButton = { TextButton(onClick = { addDialog = false }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun Screen(title: String, subtitle: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(top = 8.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(subtitle, style = MaterialTheme.typography.bodySmall)
        content()
    }
}

@Composable
private fun CategoryDialog(
    existingSlugs: Set<String>,
    onDismiss: () -> Unit,
    onCreate: (String, Int, CategoryKind, String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("") }
    var reasoning by remember { mutableStateOf("") }
    var kind by remember { mutableStateOf(CategoryKind.EDITORIAL) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nueva ficha de categoría") },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre") })
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it },
                    label = { Text("Duración por defecto (opcional, ej. 90)") },
                )
                OutlinedTextField(
                    value = reasoning,
                    onValueChange = { reasoning = it },
                    label = { Text("¿Cómo debe razonar la IA en esta categoría?") },
                    minLines = 2,
                )
                Text("Tipo", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    CategoryKind.entries.forEach { option ->
                        TextButton(onClick = { kind = option }) {
                            Text(if (kind == option) "✓ ${option.name.lowercase()}" else option.name.lowercase())
                        }
                    }
                }
                Text(
                    "El alias @... se genera solo. La ficha guía el razonamiento y el plan.",
                    style = MaterialTheme.typography.labelSmall,
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val safeName = name.trim()
                    val slug = normalizeSlug(safeName)
                    when {
                        safeName.isBlank() -> error = "El nombre no puede estar vacío."
                        slug.isBlank() -> error = "No se pudo generar el alias."
                        existingSlugs.contains(slug) -> error = "Ya existe una categoría con ese alias."
                        else -> onCreate(
                            safeName,
                            duration.toIntOrNull()?.coerceAtLeast(1) ?: 90,
                            kind,
                            reasoning.trim(),
                        )
                    }
                },
            ) { Text("Crear") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

private fun modeIcon(mode: CreationMode): String = when (mode) {
    CreationMode.GUION -> "📝"
    CreationMode.PLAN -> "🧭"
    CreationMode.BUILD -> "🛠"
    CreationMode.IMAGEN -> "🎨"
    CreationMode.VIDEO -> "🎬"
    CreationMode.MUSICA -> "🎵"
    CreationMode.CANVAS -> "🖼"
    CreationMode.RESEARCH -> "🔎"
    CreationMode.TAREA -> "🗓"
}

private fun artifactIcon(kind: String): String = when (kind) {
    "IMAGE" -> "🖼"
    "VIDEO" -> "🎬"
    "AUDIO" -> "🎵"
    "DECK" -> "📊"
    "TASK" -> "🗓"
    else -> "📄"
}

private fun attachmentIcon(kind: AttachmentKind): String = when (kind) {
    AttachmentKind.IMAGE -> "🖼"
    AttachmentKind.VIDEO -> "🎬"
    AttachmentKind.AUDIO -> "🎵"
    AttachmentKind.FILE -> "📄"
}
