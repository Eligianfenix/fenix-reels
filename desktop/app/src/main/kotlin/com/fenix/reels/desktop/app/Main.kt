package com.fenix.reels.desktop.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.fenix.reels.shared.core.Category
import com.fenix.reels.shared.core.CategoryKind
import com.fenix.reels.shared.core.CategoryProfile
import com.fenix.reels.shared.core.LinkIntake
import com.fenix.reels.shared.core.LinkMode
import java.time.Instant
import java.util.UUID

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "Fénix Reels — Fundaciones") {
        MaterialTheme {
            App()
        }
    }
}

@Composable
private fun App() {
    val categories = remember {
        mutableStateListOf(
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
    }
    val links = remember { mutableStateListOf<LinkIntake>() }

    var showCategoryDialog by remember { mutableStateOf(false) }
    var showLinkDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Fénix Reels", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Fundaciones: categorías dinámicas, ingesta de enlaces y cola de trabajos.",
            style = MaterialTheme.typography.bodyMedium,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { showCategoryDialog = true }) { Text("Nueva categoría") }
            Button(onClick = { showLinkDialog = true }) { Text("Enviar enlace") }
        }

        Text("Categorías", style = MaterialTheme.typography.titleLarge)
        LazyColumn(
            modifier = Modifier.fillMaxWidth().height(220.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(categories, key = { it.id }) { category ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(category.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${category.slug} · ${category.kind.name.lowercase()} · " +
                                "${category.profile.defaultDurationSec}s · ${category.profile.templateSet}",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }

        Text("Enlaces recibidos", style = MaterialTheme.typography.titleLarge)
        if (links.isEmpty()) {
            Text("Todavía no enviaste enlaces.", style = MaterialTheme.typography.bodySmall)
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().height(160.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(links, key = { it.id }) { link ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(link.url, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "modo=${link.mode.name.lowercase()} · estado=${link.status}",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCategoryDialog) {
        CategoryDialog(
            onDismiss = { showCategoryDialog = false },
            onCreate = { name, slug, duration ->
                categories += Category(
                    id = UUID.randomUUID().toString(),
                    slug = slug,
                    name = name,
                    kind = CategoryKind.EDITORIAL,
                    sortOrder = categories.size,
                    profile = CategoryProfile(defaultDurationSec = duration),
                    createdAt = Instant.now().toString(),
                    updatedAt = Instant.now().toString(),
                )
                showCategoryDialog = false
            },
        )
    }

    if (showLinkDialog) {
        LinkDialog(
            onDismiss = { showLinkDialog = false },
            onCreate = { url, mode, categoryId ->
                links += LinkIntake(
                    id = UUID.randomUUID().toString(),
                    url = url,
                    mode = mode,
                    categoryId = categoryId,
                    status = "queued",
                    createdAt = Instant.now().toString(),
                )
                showLinkDialog = false
            },
            categories = categories,
        )
    }
}

@Composable
private fun CategoryDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, Int) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var slug by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("90") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nueva categoría") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre") })
                OutlinedTextField(value = slug, onValueChange = { slug = it }, label = { Text("Slug") })
                OutlinedTextField(value = duration, onValueChange = { duration = it }, label = { Text("Duración (s)") })
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val safeSlug = slug.ifBlank {
                        name.lowercase().replace(" ", "-").replace(Regex("[^a-z0-9-]"), "")
                    }
                    onCreate(name.ifBlank { "Sin nombre" }, safeSlug.ifBlank { "categoria" }, duration.toIntOrNull() ?: 90)
                },
            ) { Text("Crear") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

@Composable
private fun LinkDialog(
    onDismiss: () -> Unit,
    onCreate: (String, LinkMode, String?) -> Unit,
    categories: List<Category>,
) {
    var url by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf(LinkMode.ANALIZAR) }
    var categoryId by remember { mutableStateOf<String?>(categories.firstOrNull()?.id) }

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
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LinkMode.entries.forEach { option ->
                        TextButton(onClick = { mode = option }) {
                            Text(if (mode == option) "✓ ${option.name.lowercase()}" else option.name.lowercase())
                        }
                    }
                }
                Text("Categoría", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.take(4).forEach { category ->
                        TextButton(onClick = { categoryId = category.id }) {
                            Text(if (categoryId == category.id) "✓ ${category.name}" else category.name)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onCreate(url.ifBlank { "https://ejemplo.com" }, mode, categoryId) },
            ) { Text("Encolar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}
