package com.eiprilcrim.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eiprilcrim.R
import com.eiprilcrim.ui.utils.rememberIsLandscape

data class PreguntaQuiz(
    val id: Int,
    val pregunta: String,
    val opciones: List<String>,
    val respuestaCorrecta: Int,
    val explicacion: String,
    val nivel: String // "Fácil", "Medio", "Difícil"
)

val preguntasQuizBaseInicial = listOf(
    PreguntaQuiz(
        id = 1,
        pregunta = "¿Cuál es el propósito fundamental de la Cadena de Custodia?",
        opciones = listOf(
            "Garantizar la autenticidad e integridad de la evidencia física.",
            "Acelerar el proceso de detención del sospechoso.",
            "Sustituir la toma de fotografías en el lugar de los hechos.",
            "Eliminar la necesidad de dictámenes periciales."
        ),
        respuestaCorrecta = 0,
        explicacion = "La cadena de custodia asegura la trazabilidad y preservación del indicio desde su hallazgo hasta el juicio.",
        nivel = "Fácil"
    ),
    PreguntaQuiz(
        id = 2,
        pregunta = "¿Qué disciplina se encarga del estudio y clasificación de huellas dactilares?",
        opciones = listOf(
            "Balística Forense",
            "Dactiloscopía",
            "Documentoscopía",
            "Toxicología Forense"
        ),
        respuestaCorrecta = 1,
        explicacion = "La dactiloscopía analiza los dibujos papilares de las yemas de los dedos para la identificación humana.",
        nivel = "Fácil"
    ),
    PreguntaQuiz(
        id = 3,
        pregunta = "¿Cuál es la primera acción requerida al arribar al lugar de los hechos?",
        opciones = listOf(
            "Preservar y acordonar la escena del crimen",
            "Entrevistar a los medios de comunicación",
            "Recolectar rápidamente todos los objetos",
            "Limpiar las manchas biológicas"
        ),
        respuestaCorrecta = 0,
        explicacion = "Acordonar la escena evita la contaminación, pérdida o alteración de los indicios por personas ajenas.",
        nivel = "Medio"
    ),
    PreguntaQuiz(
        id = 4,
        pregunta = "¿Qué constituye un 'indicio' en la investigación criminológica?",
        opciones = listOf(
            "Todo elemento material sensible relacionado con el hecho investigado",
            "Una suposición o rumor sin sustento técnico",
            "La sentencia dictada por el juez de control",
            "La declaración pública del fiscal"
        ),
        respuestaCorrecta = 0,
        explicacion = "Un indicio es cualquier objeto, marca o señal que permite inferir la comisión de un delito.",
        nivel = "Medio"
    ),
    PreguntaQuiz(
        id = 5,
        pregunta = "¿Cómo se debe embalar correctamente una muestra biológica húmeda?",
        opciones = listOf(
            "Secar al aire a temperatura ambiente y guardar en bolsa de papel",
            "Guardar en bolsa plástica hermética sin secar",
            "Aplicar calor directo con secador y plástico",
            "Sumergir en solución desinfectante"
        ),
        respuestaCorrecta = 0,
        explicacion = "El secado ambiental y el empaque en papel evitan la proliferación de bacterias y hongos que degradan el ADN.",
        nivel = "Difícil"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    casoId: Int? = null,
    onVolver: () -> Unit = {},
    onQuizFinalizado: (correctas: Int, total: Int) -> Unit = { _, _ -> }
) {
    val listaPreguntas = remember { mutableStateListOf(*preguntasQuizBaseInicial.toTypedArray()) }
    var nivelSeleccionado by rememberSaveable { mutableStateOf("Todos") } // "Todos", "Fácil", "Medio", "Difícil"

    val preguntasFiltradas = if (nivelSeleccionado == "Todos") {
        listaPreguntas
    } else {
        listaPreguntas.filter { it.nivel == nivelSeleccionado }
    }

    var indicePregunta by rememberSaveable { mutableIntStateOf(0) }
    var opcionSeleccionada by rememberSaveable { mutableIntStateOf(-1) }
    var respuestasCorrectas by rememberSaveable { mutableIntStateOf(0) }
    var mensajeValidacion by rememberSaveable { mutableStateOf("") }
    var mostrarDialogoSalida by remember { mutableStateOf(false) }
    var mostrarDialogoAgregar by remember { mutableStateOf(false) }

    // Campos para agregar nuevo quiz / pregunta
    var nuevaPreguntaTexto by remember { mutableStateOf("") }
    var op1 by remember { mutableStateOf("") }
    var op2 by remember { mutableStateOf("") }
    var op3 by remember { mutableStateOf("") }
    var op4 by remember { mutableStateOf("") }
    var respuestaCorrectaIndex by remember { mutableIntStateOf(0) }
    var explicacionTexto by remember { mutableStateOf("") }
    var nivelNuevo by remember { mutableStateOf("Fácil") }

    val isLandscape = rememberIsLandscape()

    val intentoSalir = {
        if (indicePregunta > 0 || opcionSeleccionada != -1 || respuestasCorrectas > 0) {
            mostrarDialogoSalida = true
        } else {
            onVolver()
        }
    }

    BackHandler {
        intentoSalir()
    }

    if (mostrarDialogoSalida) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoSalida = false },
            title = { Text("Salir de la evaluación") },
            text = { Text("Si sales ahora perderás tu progreso actual. ¿Deseas salir?") },
            confirmButton = {
                TextButton(onClick = {
                    mostrarDialogoSalida = false
                    onVolver()
                }) {
                    Text("Salir", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoSalida = false }) {
                    Text("Cancelar")
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    // Diálogo para agregar nuevo quiz
    if (mostrarDialogoAgregar) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoAgregar = false },
            title = { Text("Agregar Nuevo Quiz / Pregunta") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = nuevaPreguntaTexto,
                        onValueChange = { nuevaPreguntaTexto = it },
                        label = { Text("Pregunta") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = op1,
                        onValueChange = { op1 = it },
                        label = { Text("Opción 1 (Índice 0)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = op2,
                        onValueChange = { op2 = it },
                        label = { Text("Opción 2 (Índice 1)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = op3,
                        onValueChange = { op3 = it },
                        label = { Text("Opción 3 (Índice 2)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = op4,
                        onValueChange = { op4 = it },
                        label = { Text("Opción 4 (Índice 3)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = explicacionTexto,
                        onValueChange = { explicacionTexto = it },
                        label = { Text("Explicación de la respuesta") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Nivel de dificultad:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Fácil", "Medio", "Difícil").forEach { niv ->
                            FilterChip(
                                selected = nivelNuevo == niv,
                                onClick = { nivelNuevo = niv },
                                label = { Text(niv) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (nuevaPreguntaTexto.isNotBlank() && op1.isNotBlank() && op2.isNotBlank()) {
                        val nuevasOpc = listOf(op1, op2, op3.ifBlank { "N/A" }, op4.ifBlank { "N/A" })
                        val nuevaP = PreguntaQuiz(
                            id = listaPreguntas.size + 1,
                            pregunta = nuevaPreguntaTexto,
                            opciones = nuevasOpc,
                            respuestaCorrecta = 0,
                            explicacion = explicacionTexto.ifBlank { "Sin explicación adicional." },
                            nivel = nivelNuevo
                        )
                        listaPreguntas.add(nuevaP)
                        nuevaPreguntaTexto = ""
                        op1 = ""; op2 = ""; op3 = ""; op4 = ""
                        explicacionTexto = ""
                        mostrarDialogoAgregar = false
                    }
                }) {
                    Text("Guardar Quiz")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoAgregar = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AnimatedVisibility(visible = !isLandscape) {
                TopAppBar(
                    title = {
                        Text(
                            text = if (casoId != null) "Análisis de Caso #$casoId" else "Quiz de Criminología",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { intentoSalir() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Volver",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { mostrarDialogoAgregar = true }) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Agregar Quiz",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Text(
                text = if (casoId != null) "Evaluación de evidencias del caso" else stringResource(R.string.modulo_quiz),
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (casoId != null) "Analiza las preguntas y demuestra tu criterio pericial." else stringResource(R.string.modulo_quiz_desc),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Filtros por nivel
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Todos", "Fácil", "Medio", "Difícil").forEach { nivel ->
                    FilterChip(
                        selected = nivelSeleccionado == nivel,
                        onClick = {
                            nivelSeleccionado = nivel
                            indicePregunta = 0
                            opcionSeleccionada = -1
                            respuestasCorrectas = 0
                        },
                        label = { Text(nivel, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (preguntasFiltradas.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No hay preguntas en el nivel '$nivelSeleccionado'.",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = { mostrarDialogoAgregar = true }) {
                            Text("Agregar Quiz para este nivel")
                        }
                    }
                }
            } else {
                // Barra de progreso "Pregunta X de Y"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pregunta ${indicePregunta + 1} de ${preguntasFiltradas.size} ($nivelSeleccionado)",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    val progreso = (indicePregunta + 1).toFloat() / preguntasFiltradas.size.toFloat()
                    Text(
                        text = "${(progreso * 100).toInt()}%",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                val progreso = (indicePregunta + 1).toFloat() / preguntasFiltradas.size.toFloat()
                LinearProgressIndicator(
                    progress = { progreso },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primaryContainer,
                    gapSize = 0.dp,
                    drawStopIndicator = {}
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Asegurar que indicePregunta no exceda el límite si se filtró
                if (indicePregunta >= preguntasFiltradas.size) {
                    indicePregunta = 0
                }
                val preguntaActual = preguntasFiltradas[indicePregunta]

                // Tarjeta con la pregunta y opciones
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = preguntaActual.pregunta,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 24.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "[${preguntaActual.nivel}]",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        preguntaActual.opciones.forEachIndexed { index, opcionText ->
                            val esSeleccionada = opcionSeleccionada == index
                            val esCorrecta = index == preguntaActual.respuestaCorrecta

                            val colorBorde = when {
                                opcionSeleccionada == -1 -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                esSeleccionada && esCorrecta -> MaterialTheme.colorScheme.primary
                                esSeleccionada && !esCorrecta -> MaterialTheme.colorScheme.error
                                esCorrecta && opcionSeleccionada != -1 -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                            }

                            val colorFondo = when {
                                opcionSeleccionada == -1 -> MaterialTheme.colorScheme.surface
                                esSeleccionada && esCorrecta -> MaterialTheme.colorScheme.primaryContainer
                                esSeleccionada && !esCorrecta -> MaterialTheme.colorScheme.errorContainer
                                esCorrecta && opcionSeleccionada != -1 -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.surface
                            }

                            val colorTexto = when {
                                opcionSeleccionada == -1 -> MaterialTheme.colorScheme.onSurface
                                esSeleccionada && esCorrecta -> MaterialTheme.colorScheme.primary
                                esSeleccionada && !esCorrecta -> MaterialTheme.colorScheme.error
                                esCorrecta && opcionSeleccionada != -1 -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp)
                                    .border(width = 1.dp, color = colorBorde, shape = RoundedCornerShape(12.dp))
                                    .clickable {
                                        if (opcionSeleccionada == -1) {
                                            opcionSeleccionada = index
                                            mensajeValidacion = ""
                                            if (index == preguntaActual.respuestaCorrecta) {
                                                respuestasCorrectas++
                                            }
                                        }
                                    },
                                colors = CardDefaults.cardColors(containerColor = colorFondo),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = opcionText,
                                    color = colorTexto,
                                    fontSize = 14.sp,
                                    fontWeight = if (esSeleccionada || (opcionSeleccionada != -1 && esCorrecta)) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }

                        if (opcionSeleccionada != -1) {
                            Spacer(modifier = Modifier.height(16.dp))
                            val fueCorrecta = opcionSeleccionada == preguntaActual.respuestaCorrecta

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (fueCorrecta) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                    else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = if (fueCorrecta) "✓ ¡Correcto!" else "✗ Respuesta incorrecta",
                                        color = if (fueCorrecta) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = preguntaActual.explicacion,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp
                                    )
                                }
                            }
                        }
                    }
                }

                if (mensajeValidacion.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = mensajeValidacion,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (opcionSeleccionada == -1) {
                            mensajeValidacion = "Selecciona una opción antes de continuar."
                        } else {
                            if (indicePregunta < preguntasFiltradas.size - 1) {
                                indicePregunta++
                                opcionSeleccionada = -1
                                mensajeValidacion = ""
                            } else {
                                onQuizFinalizado(respuestasCorrectas, preguntasFiltradas.size)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        text = if (indicePregunta < preguntasFiltradas.size - 1) "Siguiente pregunta" else "Ver resultados",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
