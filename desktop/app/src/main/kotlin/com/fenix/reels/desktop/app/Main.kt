package com.fenix.reels.desktop.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.fenix.reels.shared.core.Category
import com.fenix.reels.shared.core.CategoryKind
import com.fenix.reels.shared.core.CategoryProfile
import com.fenix.reels.shared.core.LinkIntake
import com.fenix.reels.shared.core.LinkMode
import com.fenix.reels.shared.core.loadCategoriesSeed
import com.fenix.reels.shared.core.normalizeSlug
import com.fenix.reels.shared.database.CategoryRepository
import com.fenix.reels.shared.database.JvmDatabaseFactory
import com.fenix.reels.shared.database.LinkRepository
import com.fenix.reels.shared.router.IntentOrchestrator
import com.fenix.reels.shared.router.Plan
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import java.nio.file.Path
import java.time.Instant
import java.time.LocalTime
import java.util.UUID

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "Fénix Reels") {
        MaterialTheme {
            App()
        }
    }
}

private enum class AppView { CHAT, HISTORY, TASKS, SETTINGS, USAGE }

private enum class ChatRole { USER, SYSTEM }

private data class Attachment(val name: String, val path: String)

private data class ChatMessage(
    val id: String,
    val role: ChatRole,
    val text: String,
    val categoryName: String? = null,
    val plan: Plan? = null,
    val attachments: List<Attachment> = emptyList(),
    val time: String = LocalTime.now().toString().take(5),
)

private data class ChatSession(
    val id: String,
    val title: String,
    val messages: List<ChatMessage>,
)

@Composable
private fun App() {
    val database = remember { JvmDatabaseFactory(File("data/fenix-reels.db")).create() }
    val categoryRepository = remember { CategoryRepository(database) }
    val linkRepository = remember { LinkRepository(database) }
    val categories = remember {
        mutableStateListOf<Category>().apply {
            val persisted = categoryRepository.list()
            if (persisted.isEmpty()) {
                val seed = loadCategoriesSeed(Path.of("data/seed/categories.json"))
                seed.forEach { categoryRepository.upsert(it) }
                addAll(seed)
            } else {
                addAll(persisted)
            }
        }
    }
    val messages = remember { mutableStateListOf(welcomeMessage()) }
    val sessions = remember { mutableStateListOf<ChatSession>() }
    val attachments = remember { mutableStateListOf<Attachment>() }
    val listState = rememberLazyListState()
    val orchestrator = remember { IntentOrchestrator() }

    var input by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<String?>(categories.firstOrNull()?.id) }
    var sidebarOpen by remember { mutableStateOf(false) }
    var view by remember { mutableStateOf(AppView.CHAT) }
    var plusMenuExpanded by remember { mutableStateOf(false) }
    var mentionVisible by remember { mutableStateOf(false) }
    var mentionStart by remember { mutableStateOf(-1) }
    var mentionQuery by remember { mutableStateOf("") }
    var showCategoryDialog by remember { mutableStateOf(false) }
    val inputFocus = remember { FocusRequester() }
    var focusTick by remember { mutableStateOf(0) }

    LaunchedEffect(focusTick) {
        runCatching { inputFocus.requestFocus() }
    }

    val selectedCategory = categories.firstOrNull { it.id == selectedCategoryId }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    fun appendSystem(text: String) {
        messages += ChatMessage(
            id = UUID.randomUUID().toString(),
            role = ChatRole.SYSTEM,
            text = text,
        )
    }

    fun newSession() {
        if (messages.size > 1) {
            sessions += ChatSession(
                id = UUID.randomUUID().toString(),
                title = messages.lastOrNull { it.role == ChatRole.USER }?.text?.take(48) ?: "Sesión",
                messages = messages.toList(),
            )
        }
        messages.clear()
        messages += welcomeMessage()
        attachments.clear()
        input = ""
        mentionVisible = false
        view = AppView.CHAT
    }

    fun insertMention(text: String) {
        val start = mentionStart.coerceAtLeast(0)
        val end = (start + 1 + mentionQuery.length).coerceAtMost(input.length)
        val before = input.substring(0, start)
        val after = input.substring(end)
        input = before + text + " " + after
        mentionVisible = false
        focusTick++
    }

    fun pickAttachments() {
        val dialog = FileDialog(null as Frame?, "Adjuntar archivo", FileDialog.LOAD)
        dialog.isMultipleMode = true
        dialog.isVisible = true
        val allowed = setOf(
            "jpg", "jpeg", "png", "webp",
            "mp4", "mov", "mkv",
            "mp3", "wav", "ogg", "m4a",
            "md", "txt", "docx", "pdf", "html", "htm",
        )
        dialog.files
            ?.filter { it.extension.lowercase() in allowed }
            ?.forEach { file ->
                if (attachments.none { it.path == file.absolutePath }) {
                    attachments += Attachment(file.name, file.absolutePath)
                }
            }
    }

    fun send() {
        val clean = input.trim()
        if (clean.isEmpty() && attachments.isEmpty()) return
        val alias = Regex("@([\\p{L}0-9_-]+)")
            .findAll(clean)
            .map { it.groupValues[1] }
            .firstOrNull { token ->
                categories.any { it.slug.equals(token, ignoreCase = true) || it.name.equals(token, ignoreCase = true) }
            }
        val mentionedCategoryId = categories
            .firstOrNull { it.slug.equals(alias, ignoreCase = true) || it.name.equals(alias, ignoreCase = true) }
            ?.id
        val resolvedCategoryId = mentionedCategoryId ?: selectedCategoryId
        val category = categories.firstOrNull { it.id == resolvedCategoryId }
        val plan = orchestrator.plan(clean, resolvedCategoryId, attachments.map { it.path })

        plan.linkUrl?.let { url ->
            linkRepository.create(
                LinkIntake(
                    id = UUID.randomUUID().toString(),
                    url = url,
                    mode = plan.linkMode ?: LinkMode.ANALIZAR,
                    categoryId = resolvedCategoryId,
                    userId = "local",
                    status = "queued",
                    createdAt = Instant.now().toString(),
                ),
            )
        }

        messages += ChatMessage(
            id = UUID.randomUUID().toString(),
            role = ChatRole.USER,
            text = clean.ifBlank { "(adjuntos)" },
            categoryName = category?.name,
            attachments = attachments.toList(),
        )
        messages += ChatMessage(
            id = UUID.randomUUID().toString(),
            role = ChatRole.SYSTEM,
            text = "Plan generado:",
            categoryName = category?.name,
            plan = plan,
        )
        input = ""
        attachments.clear()
        mentionVisible = false
        focusTick++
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
            MentionItem("@${it.slug}", it.name, "category:${it.id}")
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
                subtitle = if (view == AppView.CHAT) {
                    "Chat de producción · @categorías · adjuntos · enlaces"
                } else {
                    "Fénix Reels · fundaciones"
                },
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
                    onPlus = { plusMenuExpanded = true },
                    plusExpanded = plusMenuExpanded,
                    onDismissPlus = { plusMenuExpanded = false },
                    categories = categories,
                    selectedCategory = selectedCategory,
                    onSelectCategory = {
                        selectedCategoryId = it.id
                        plusMenuExpanded = false
                    },
                    onInsertCommand = { command ->
                        input = if (input.isBlank()) "$command " else "$input $command "
                        plusMenuExpanded = false
                    },
                    onAttach = { pickAttachments() },
                    onOpenSettings = { view = AppView.SETTINGS },
                    onOpenUsage = { view = AppView.USAGE },
                    attachments = attachments,
                    onRemoveAttachment = { attachments.remove(it) },
                    mentionVisible = mentionVisible,
                    mentionItems = mentionItems,
                    onMentionSelected = { item ->
                        if (item.action.startsWith("category:")) {
                            val id = item.action.removePrefix("category:")
                            selectedCategoryId = id
                            insertMention(item.label)
                        } else {
                            insertMention(item.label)
                        }
                    },
                    onDismissMention = { mentionVisible = false },
                    onNewCategory = { showCategoryDialog = true },
                    inputFocus = inputFocus,
                )

                AppView.HISTORY -> HistoryScreen(
                    sessions = sessions,
                    currentMessages = messages,
                    onOpen = { session ->
                        messages.clear()
                        messages.addAll(session.messages)
                        view = AppView.CHAT
                    },
                )

                AppView.TASKS -> TasksScreen(
                    messages = messages,
                    onOpen = { view = AppView.CHAT },
                )

                AppView.SETTINGS -> SettingsScreen(
                    onManageCategories = { view = AppView.CHAT },
                )

                AppView.USAGE -> UsageScreen()
            }
        }
    }

    if (showCategoryDialog) {
        CategoryDialog(
            existingSlugs = categories.map { it.slug }.toSet(),
            onDismiss = { showCategoryDialog = false },
            onCreate = { name, duration, kind ->
                val slug = normalizeSlug(name)
                val created = Category(
                    id = UUID.randomUUID().toString(),
                    slug = slug,
                    name = name,
                    kind = kind,
                    sortOrder = categories.size,
                    profile = CategoryProfile(defaultDurationSec = duration),
                    createdAt = Instant.now().toString(),
                    updatedAt = Instant.now().toString(),
                )
                categoryRepository.upsert(created)
                categories += created
                selectedCategoryId = created.id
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
    text = "Escribí un pedido. Usá @ para convocar una categoría o una función. " +
        "Podés pegar un enlace o adjuntar archivos con el menú +.",
)

@Composable
private fun TopBar(onMenu: () -> Unit, title: String, subtitle: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(onClick = onMenu) { Text("☰") }
        Column {
            Text(title, style = MaterialTheme.typography.headlineMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall)
        }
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
        Text("v0.2.2 · fundaciones", style = MaterialTheme.typography.labelSmall)
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        SidebarButton("Chat", current == AppView.CHAT) { onNavigate(AppView.CHAT) }
        SidebarButton("Historial", current == AppView.HISTORY) { onNavigate(AppView.HISTORY) }
        SidebarButton("Tareas", current == AppView.TASKS) { onNavigate(AppView.TASKS) }
        SidebarButton("Ajustes", current == AppView.SETTINGS) { onNavigate(AppView.SETTINGS) }
        SidebarButton("Panel de uso", current == AppView.USAGE) { onNavigate(AppView.USAGE) }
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
    onPlus: () -> Unit,
    plusExpanded: Boolean,
    onDismissPlus: () -> Unit,
    categories: List<Category>,
    selectedCategory: Category?,
    onSelectCategory: (Category) -> Unit,
    onInsertCommand: (String) -> Unit,
    onAttach: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenUsage: () -> Unit,
    attachments: List<Attachment>,
    onRemoveAttachment: (Attachment) -> Unit,
    mentionVisible: Boolean,
    mentionItems: List<MentionItem>,
    onMentionSelected: (MentionItem) -> Unit,
    onDismissMention: () -> Unit,
    onNewCategory: () -> Unit,
    inputFocus: FocusRequester,
) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(messages, key = { it.id }) { message ->
                MessageCard(message)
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
                            Text("📎 ${attachment.name}", style = MaterialTheme.typography.labelMedium)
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

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box {
                TextButton(onClick = onPlus) { Text("+") }
                DropdownMenu(expanded = plusExpanded, onDismissRequest = onDismissPlus) {
                    categories.forEach { category ->
                        DropdownMenuItem(
                            text = { Text("${category.name} (@${category.slug})") },
                            onClick = { onSelectCategory(category) },
                        )
                    }
                    HorizontalDivider()
                    DropdownMenuItem(
                        text = { Text("Crear categoría") },
                        onClick = { onNewCategory() },
                    )
                    DropdownMenuItem(
                        text = { Text("Adjuntar archivo") },
                        onClick = { onAttach() },
                    )
                    DropdownMenuItem(
                        text = { Text("Analizar enlace") },
                        onClick = { onInsertCommand("@analizar_enlace") },
                    )
                    DropdownMenuItem(
                        text = { Text("Investigar") },
                        onClick = { onInsertCommand("@investigar") },
                    )
                    DropdownMenuItem(
                        text = { Text("Generar video") },
                        onClick = { onInsertCommand("@generar_video") },
                    )
                    HorizontalDivider()
                    DropdownMenuItem(
                        text = { Text("Ajustes") },
                        onClick = { onOpenSettings() },
                    )
                    DropdownMenuItem(
                        text = { Text("Panel de uso") },
                        onClick = { onOpenUsage() },
                    )
                }
            }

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
                placeholder = { Text("Pedido, @categoría, enlace o adjunto…") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSend() }),
            )

            Button(onClick = onSend, enabled = input.isNotBlank()) { Text("Enviar") }
        }

        if (selectedCategory != null) {
            Text(
                "Contexto: ${selectedCategory.name} · duración por defecto ${selectedCategory.profile.defaultDurationSec} s " +
                    "(opcional, podés pedir otra en el mensaje: \"45 segundos\", \"2 minutos\")",
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

@Composable
private fun MessageCard(message: ChatMessage) {
    val isUser = message.role == ChatRole.USER
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
    ) {
        Card(modifier = Modifier.widthIn(max = 720.dp)) {
            Column(modifier = Modifier.padding(12.dp)) {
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
                    Column(modifier = Modifier.padding(top = 6.dp)) {
                        Text("Intención: ${plan.intent}", style = MaterialTheme.typography.labelMedium)
                        plan.categoryAlias?.let { Text("Categoría: @$it", style = MaterialTheme.typography.bodySmall) }
                        plan.durationSec?.let { Text("Duración: ${it}s", style = MaterialTheme.typography.bodySmall) }
                        plan.platform?.let { Text("Plataforma: $it", style = MaterialTheme.typography.bodySmall) }
                        plan.linkMode?.let { Text("Modo de enlace: ${it.name.lowercase()}", style = MaterialTheme.typography.bodySmall) }
                        plan.commands.takeIf { it.isNotEmpty() }?.let {
                            Text("Comandos: " + it.joinToString { "@$it" }, style = MaterialTheme.typography.bodySmall)
                        }
                        plan.steps.forEach { step ->
                            Text("• ${step.skill} (${step.capability})", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryScreen(
    sessions: List<ChatSession>,
    currentMessages: List<ChatMessage>,
    onOpen: (ChatSession) -> Unit,
) {
    Screen("Historial", "Sesiones anteriores y sesión actual.") {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Sesión actual", style = MaterialTheme.typography.titleMedium)
                Text("${currentMessages.count { it.role == ChatRole.USER }} mensajes", style = MaterialTheme.typography.bodySmall)
            }
        }
        sessions.reversed().forEach { session ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(session.title, style = MaterialTheme.typography.titleMedium)
                        Text("${session.messages.count { it.role == ChatRole.USER }} mensajes", style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton(onClick = { onOpen(session) }) { Text("Abrir") }
                }
            }
        }
        Text(
            "La persistencia de sesiones se implementa en el Hito 2.",
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
private fun TasksScreen(messages: List<ChatMessage>, onOpen: () -> Unit) {
    val tasks = messages.filter { it.plan != null }
    Screen("Tareas", "En proceso, terminadas y fallidas.") {
        Text("En proceso (${tasks.size})", style = MaterialTheme.typography.titleMedium)
        tasks.forEach { message ->
            val plan = message.plan ?: return@forEach
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(plan.intent, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Pasos: " + plan.steps.joinToString { it.skill },
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    TextButton(onClick = onOpen) { Text("Abrir chat") }
                }
            }
        }
        Text("Terminadas (0)", style = MaterialTheme.typography.titleMedium)
        Text("Fallidas (0)", style = MaterialTheme.typography.titleMedium)
        Text(
            "Los estados reales de jobs se conectan en el Hito 1.",
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
private fun SettingsScreen(onManageCategories: () -> Unit) {
    Screen("Ajustes", "APIs, servicios, servidores y preferencias.") {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Servidor", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(value = "", onValueChange = {}, label = { Text("URL del servidor (Hito 1)") })
                Text("APIs y servicios", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Acá se van a cargar Oracle, Modal, Kaggle y las APIs de IA con sus claves y cuotas.",
                    style = MaterialTheme.typography.bodySmall,
                )
                TextButton(onClick = onManageCategories) { Text("Gestionar categorías en el chat") }
            }
        }
        Text("La conexión real de APIs se implementa en el Hito 1.", style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun UsageScreen() {
    Screen("Panel de uso", "Oracle, Modal, Kaggle, APIs y workers.") {
        UsageCard("Oracle Always Free", "Uso mínimo, CPU/red/RAM y riesgo de reclamo.", "Sin datos")
        UsageCard("Modal", "Crédito, gasto, GPU y Spend Limit.", "Sin datos")
        UsageCard("Kaggle", "Horas/semana, sesión y cola.", "Sin datos")
        UsageCard("APIs de IA", "RPM/RPD/TPM, errores y sponsors.", "Sin datos")
        Text(
            "Los colectores y alertas se implementan en el Hito 7. Este panel es el esqueleto de la pantalla.",
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
private fun UsageCard(title: String, description: String, status: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(description, style = MaterialTheme.typography.bodySmall)
            Text(status, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun Screen(title: String, subtitle: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall)
        Text(subtitle, style = MaterialTheme.typography.bodySmall)
        content()
    }
}

@Composable
private fun CategoryDialog(
    existingSlugs: Set<String>,
    onDismiss: () -> Unit,
    onCreate: (String, Int, CategoryKind) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("") }
    var kind by remember { mutableStateOf(CategoryKind.EDITORIAL) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nueva categoría") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre") })
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it },
                    label = { Text("Duración por defecto (opcional, ej. 90)") },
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
                    "El alias @... se genera solo. La duración se puede cambiar en cada pedido.",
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
                        )
                    }
                },
            ) { Text("Crear") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}
