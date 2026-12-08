package com.example.proyecto_moviles

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.proyecto_moviles.data.MediaEntry
import com.example.proyecto_moviles.data.MediaRepository
import com.example.proyecto_moviles.data.NekoDatabase
import com.example.proyecto_moviles.ui.MediaViewModel
import com.example.proyecto_moviles.ui.MediaViewModelFactory
import com.example.proyecto_moviles.ui.theme.Proyecto_MovilesTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: MediaViewModel by viewModels {
        MediaViewModelFactory(MediaRepository(NekoDatabase.obtener(applicationContext).mediaDao()))
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { Proyecto_MovilesTheme { NekoLogApp(viewModel) } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NekoLogApp(viewModel: MediaViewModel) {
    val media by viewModel.media.collectAsStateWithLifecycle()
    var tipoFiltro by remember { mutableStateOf("Todo") }
    var mostrandoFormulario by remember { mutableStateOf(false) }
    var editando by remember { mutableStateOf<MediaEntry?>(null) }
    var porEliminar by remember { mutableStateOf<MediaEntry?>(null) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(if (mostrandoFormulario) if (editando == null) "Nuevo título" else "Editar título" else "NekoLog", fontWeight = FontWeight.Bold)
                        if (!mostrandoFormulario) Text("Tu estantería de anime y manga", style = MaterialTheme.typography.labelMedium)
                    }
                },
                navigationIcon = {
                    if (mostrandoFormulario) TextButton(onClick = { mostrandoFormulario = false }) { Text("Volver") }
                    else Text("✦", modifier = Modifier.padding(horizontal = 18.dp), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleLarge)
                }
            )
        },
        floatingActionButton = {
            if (!mostrandoFormulario) FloatingActionButton(onClick = { editando = null; mostrandoFormulario = true }) {
                Text("+", style = MaterialTheme.typography.headlineMedium)
            }
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        if (mostrandoFormulario) {
            MediaForm(
                entry = editando,
                modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
                onCancel = { mostrandoFormulario = false },
                onSave = { entry ->
                    val nuevo = editando == null
                    viewModel.guardar(entry) {
                        mostrandoFormulario = false
                        editando = null
                        scope.launch { snackbar.showSnackbar(if (nuevo) "Título agregado a tu lista" else "Cambios guardados") }
                    }
                }
            )
        } else {
            val filtrados = if (tipoFiltro == "Todo") media else media.filter { it.tipo == tipoFiltro }
            Column(Modifier.fillMaxSize().padding(padding)) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Todo", "Anime", "Manga").forEach { tipo ->
                        FilterChip(selected = tipoFiltro == tipo, onClick = { tipoFiltro = tipo }, label = { Text(tipo) })
                    }
                }
                Text(filtrados.size.toString() + " títulos", modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp), style = MaterialTheme.typography.titleMedium)
                if (filtrados.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("📚", style = MaterialTheme.typography.displaySmall)
                            Spacer(Modifier.height(12.dp))
                            Text(if (tipoFiltro == "Todo") "Tu lista empieza aquí" else "Aún no tienes títulos de " + tipoFiltro, style = MaterialTheme.typography.titleMedium)
                            Text("Toca + para agregar anime o manga.")
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filtrados, key = { it.id }) { entry ->
                            MediaCard(entry, onEdit = { editando = entry; mostrandoFormulario = true }, onDelete = { porEliminar = entry })
                        }
                    }
                }
            }
        }
    }

    porEliminar?.let { entry ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("Quitar de mi lista") },
            text = { Text("¿Quieres eliminar «" + entry.titulo + "»? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.eliminar(entry) {
                        porEliminar = null
                        scope.launch { snackbar.showSnackbar("Título eliminado") }
                    }
                }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { porEliminar = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun MediaCard(entry: MediaEntry, onEdit: () -> Unit, onDelete: () -> Unit) {
    ElevatedCard(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(entry.titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(entry.tipo, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
                AssistChip(onClick = {}, label = { Text(entry.estado) })
            }
            if (entry.progreso > 0) Text(
                (if (entry.tipo == "Anime") "Episodios vistos: " else "Capítulos leídos: ") + entry.progreso,
                style = MaterialTheme.typography.bodyMedium
            )
            if (entry.tipo == "Manga" && entry.enColeccion) Text("✓ En mi colección", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
            if (entry.notas.isNotBlank()) Text(entry.notas, style = MaterialTheme.typography.bodyMedium)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onEdit) { Text("Editar") }
                TextButton(onClick = onDelete) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            }
        }
    }
}

@Composable
private fun MediaForm(entry: MediaEntry?, modifier: Modifier = Modifier, onCancel: () -> Unit, onSave: (MediaEntry) -> Unit) {
    var titulo by remember(entry) { mutableStateOf(entry?.titulo.orEmpty()) }
    var tipo by remember(entry) { mutableStateOf(entry?.tipo ?: "Anime") }
    var estado by remember(entry) { mutableStateOf(entry?.estado ?: "Pendiente") }
    var progreso by remember(entry) { mutableStateOf(entry?.progreso?.takeIf { it > 0 }?.toString().orEmpty()) }
    var enColeccion by remember(entry) { mutableStateOf(entry?.enColeccion ?: false) }
    var notas by remember(entry) { mutableStateOf(entry?.notas.orEmpty()) }
    var error by remember { mutableStateOf<String?>(null) }
    val estados = if (tipo == "Anime") listOf("Pendiente", "Viendo", "Visto") else listOf("Pendiente", "Leyendo", "Leído")

    Column(modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(if (entry == null) "Agrega algo a tu lista" else "Actualiza la información", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(titulo, { titulo = it; error = null }, label = { Text("Título *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Text("Tipo", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Anime", "Manga").forEach { option ->
                FilterChip(selected = tipo == option, onClick = {
                    tipo = option
                    estado = "Pendiente"
                    if (option == "Anime") enColeccion = false
                }, label = { Text(option) })
            }
        }
        Text("Estado", style = MaterialTheme.typography.labelLarge)
        estados.forEach { option ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = estado == option, onClick = { estado = option })
                Text(option)
            }
        }
        OutlinedTextField(
            progreso, { progreso = it.filter(Char::isDigit); error = null },
            label = { Text(if (tipo == "Anime") "Episodios vistos (opcional)" else "Capítulos leídos (opcional)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        if (tipo == "Manga") Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = enColeccion, onCheckedChange = { enColeccion = it })
            Text("Ya lo tengo en mi colección")
        }
        OutlinedTextField(notas, { notas = it }, label = { Text("Notas (opcional)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Text("* Campo obligatorio", style = MaterialTheme.typography.labelSmall)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onCancel) { Text("Cancelar") }
            Button(onClick = {
                val avance = progreso.toIntOrNull()
                error = when {
                    titulo.isBlank() -> "El título es obligatorio."
                    progreso.isNotBlank() && avance == null -> "El progreso debe ser un número válido."
                    else -> null
                }
                if (error == null) onSave(MediaEntry(
                    id = entry?.id ?: 0, titulo = titulo.trim(), tipo = tipo, estado = estado,
                    progreso = avance ?: 0, enColeccion = tipo == "Manga" && enColeccion, notas = notas.trim()
                ))
            }) { Text("Guardar") }
        }
    }
}
