package com.fenix.reels.desktop.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.fenix.reels.shared.core.Category
import com.fenix.reels.shared.core.CategoryKind
import com.fenix.reels.shared.core.CategoryProfile
import com.fenix.reels.shared.core.LinkMode
import com.fenix.reels.shared.core.loadCategoriesSeed
import com.fenix.reels.shared.core.LinkIntake
import com.fenix.reels.shared.database.CategoryRepository
import com.fenix.reels.shared.database.JvmDatabaseFactory
import com.fenix.reels.shared.database.LinkRepository
import com.fenix.reels.shared.core.normalizeSlug
import com.fenix.reels.shared.router.IntentOrchestrator
import com.fenix.reels.shared.router.Plan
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

private enum class ChatRole { USER, SYSTEM }

private data class ChatMessage(
    val id: String,
    val role: ChatRole,
    val text: String,
    val categoryName: String? = null,
    val plan: Plan? = null,
    val time: String = LocalTime.now().toString().take(5),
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
    val messages = remember {
        mutableStateListOf(
            ChatMessage(
                id = "welcome",
                role = ChatRole.SYSTEM,
                text = "Elegí una categoría con el menú de abajo o escribí @ para convocarla. " +
                    "También podés pegar una URL de una nota o reel para analizarla.",
            ),
        )
    }
    val listState = rememberLazyListState()
    val orchestrator = remember { IntentOrchestrator() }

    var input by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<String?>(categories.firstOrNull()?.id) }
    var categoryMenuExpanded by remember { mutableStateOf(false) }
    var mentionMenuExpanded by remember { mutableStateOf(false) }
    var mentionStart by remember { mutableStateOf(-1) }
    var mentionQuery by remember { mutableStateOf("") }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var showLinkDialog by remember { mutableStateOf(false) }

    val selectedCategory = categories.firstOrNull { it.id == selectedCategoryId }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    fun send(text: String, categoryId: String? = selectedCategoryId, modeLabel: String = "") {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val category = categories.firstOrNull { it.id == categoryId }
        val header = if (modeLabel.isNotBlank()) "[$modeLabel] " else ""
        messages += ChatMessage(
            id = UUID.randomUUID().toString(),
            role = ChatRole.USER,
            text = header + clean,
            categoryName = category?.name,
        )
        val plan = orchestrator.plan(clean, categoryId)
        messages += ChatMessage(
            id = UUID.randomUUID().toString(),
            role = ChatRole.SYSTEM,
            text = "Plan generado:",
            categoryName = category?.name,
            plan = plan,
        )
        input = ""
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("Fénix Reels", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Chat de producción · categorías dinámicas · enlaces",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { showCategoryDialog = true }) { Text("Nueva categoría") }
                Button(onClick = { showLinkDialog = true }) { Text("Enlace") }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(messages, key = { it.id }) { message ->
                val isUser = message.role == ChatRole.USER
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
                ) {
                    Card(modifier = Modifier.widthIn(max = 620.dp)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    if (isUser) "Vos" else "Fénix",
                                    style = MaterialTheme.typography.labelMedium,
                                )
                                if (message.categoryName != null) {
                                    Text(
                                        "@${message.categoryName}",
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                }
                                Text(message.time, style = MaterialTheme.typography.labelSmall)
                            }
                            Text(message.text, style = MaterialTheme.typography.bodyMedium)
                            message.plan?.let { plan ->
                                Column(modifier = Modifier.padding(top = 6.dp)) {
                                    Text(
                                        "Intención: ${plan.intent}",
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                    plan.steps.forEach { step ->
                                        Text(
                                            "• ${step.skill} (${step.capability})",
                                            style = MaterialTheme.typography.bodySmall,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (selectedCategory != null) {
            Text(
                "Categoría activa: ${selectedCategory.name} · ${selectedCategory.profile.defaultDurationSec}s",
                style = MaterialTheme.typography.labelSmall,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box {
                TextButton(onClick = { categoryMenuExpanded = true }) {
                    Text("▾ ${selectedCategory?.name ?: "Categoría"}")
                }
                DropdownMenu(
                    expanded = categoryMenuExpanded,
                    onDismissRequest = { categoryMenuExpanded = false },
                ) {
                    categories.forEach { category ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(category.name)
                                    Text(
                                        "@${category.slug} · ${category.profile.defaultDurationSec}s",
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                }
                            },
                            onClick = {
                                selectedCategoryId = category.id
                                categoryMenuExpanded = false
                            },
                        )
                    }
                    HorizontalDivider()
                    DropdownMenuItem(
                        text = { Text("+ Nueva categoría") },
                        onClick = {
                            categoryMenuExpanded = false
                            showCategoryDialog = true
                        },
                    )
                }
            }

            val filtered = categories.filter {
                mentionQuery.isBlank() ||
                    it.name.contains(mentionQuery, ignoreCase = true) ||
                    it.slug.contains(mentionQuery, ignoreCase = true)
            }

            Box(modifier = Modifier.weight(1f)) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { newValue ->
                        input = newValue
                        val at = newValue.lastIndexOf('@')
                        if (at >= 0) {
                            val query = newValue.substring(at + 1)
                            if (query.none { it.isWhitespace() }) {
                                mentionStart = at
                                mentionQuery = query
                                mentionMenuExpanded = true
                            } else {
                                mentionMenuExpanded = false
                            }
                        } else {
                            mentionMenuExpanded = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Escribí un pedido, @categoría o pegá una URL…") },
                    singleLine = true,
                )

                DropdownMenu(
                    expanded = mentionMenuExpanded && filtered.isNotEmpty(),
                    onDismissRequest = { mentionMenuExpanded = false },
                ) {
                    filtered.forEach { category ->
                        DropdownMenuItem(
                            text = { Text("${category.name} (@${category.slug})") },
                            onClick = {
                                val startAt = mentionStart.coerceAtLeast(0)
                                val endAt = (startAt + 1 + mentionQuery.length).coerceAtMost(input.length)
                                input = input.removeRange(startAt, endAt).trimStart()
                                selectedCategoryId = category.id
                                mentionMenuExpanded = false
                            },
                        )
                    }
                }
            }

            Button(
                onClick = { send(input) },
                enabled = input.isNotBlank(),
            ) { Text("Enviar") }
        }
    }

    if (showCategoryDialog) {
        CategoryDialog(
            existingSlugs = categories.map { it.slug }.toSet(),
            onDismiss = { showCategoryDialog = false },
            onCreate = { name, slug, duration, kind ->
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

    if (showLinkDialog) {
        LinkDialog(
            categories = categories,
            defaultCategoryId = selectedCategoryId,
            onDismiss = { showLinkDialog = false },
            onCreate = { url, mode, categoryId ->
                selectedCategoryId = categoryId
                linkRepository.create(
                    LinkIntake(
                        id = UUID.randomUUID().toString(),
                        url = url,
                        mode = mode,
                        categoryId = categoryId,
                        userId = "local",
                        status = "queued",
                        createdAt = Instant.now().toString(),
                    ),
                )
                send(url, categoryId, "Enlace · ${mode.name.lowercase()}")
                showLinkDialog = false
            },
        )
    }
}

@Composable
private fun CategoryDialog(
    existingSlugs: Set<String>,
    onDismiss: () -> Unit,
    onCreate: (String, String, Int, CategoryKind) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var slug by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("90") }
    var error by remember { mutableStateOf<String?>(null) }
    var kind by remember { mutableStateOf(CategoryKind.EDITORIAL) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nueva categoría") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre") })
                OutlinedTextField(value = slug, onValueChange = { slug = it }, label = { Text("Slug") })
                OutlinedTextField(value = duration, onValueChange = { duration = it }, label = { Text("Duración (s)") })
                Text("Tipo", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    CategoryKind.entries.forEach { option ->
                        TextButton(onClick = { kind = option }) {
                            Text(if (kind == option) "✓ ${option.name.lowercase()}" else option.name.lowercase())
                        }
                    }
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val safeName = name.trim()
                    val safeSlug = normalizeSlug(slug.ifBlank { safeName })
                    when {
                        safeName.isBlank() -> error = "El nombre no puede estar vacío."
                        safeSlug.isBlank() -> error = "El slug no puede estar vacío."
                        existingSlugs.contains(safeSlug) -> error = "Ya existe una categoría con ese slug."
                        else -> onCreate(safeName, safeSlug, duration.toIntOrNull()?.coerceAtLeast(1) ?: 90, kind)
                    }
                },
            ) { Text("Crear") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

@Composable
private fun LinkDialog(
    categories: List<Category>,
    defaultCategoryId: String?,
    onDismiss: () -> Unit,
    onCreate: (String, LinkMode, String?) -> Unit,
) {
    var url by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf(LinkMode.ANALIZAR) }
    var categoryId by remember { mutableStateOf(defaultCategoryId) }
    var categoryMenu by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Enviar enlace") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("URL de la nota, reel o video") },
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("Modo", style = MaterialTheme.typography.labelLarge)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    LinkMode.entries.chunked(3).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            row.forEach { option ->
                                TextButton(onClick = { mode = option }) {
                                    Text(if (mode == option) "✓ ${option.name.lowercase()}" else option.name.lowercase())
                                }
                            }
                        }
                    }
                }
                Text("Categoría", style = MaterialTheme.typography.labelLarge)
                Box {
                    TextButton(onClick = { categoryMenu = true }) {
                        Text("▾ ${categories.firstOrNull { it.id == categoryId }?.name ?: "Elegir"}")
                    }
                    DropdownMenu(expanded = categoryMenu, onDismissRequest = { categoryMenu = false }) {
                        categories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text("${category.name} (@${category.slug})") },
                                onClick = {
                                    categoryId = category.id
                                    categoryMenu = false
                                },
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (url.isNotBlank()) {
                        onCreate(url.trim(), mode, categoryId)
                    }
                },
            ) { Text("Encolar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}
