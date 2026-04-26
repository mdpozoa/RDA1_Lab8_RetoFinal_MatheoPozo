package com.gustavo.miproyect1 // Asegúrate que coincida con tu paquete

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.createSavedStateHandle
import com.gustavo.miproyect1.data.ReviewPreferences
import com.gustavo.miproyect1.ui.theme.ReviewViewModel

class MainActivity : ComponentActivity() {

    private val tag = "LIFECYCLE_DEBUG"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(tag, "onCreate: La Activity se está creando")

        setContent {
            // Factory para inyectar dependencias al ViewModel
            val factory = viewModelFactory {
                initializer {
                    ReviewViewModel(
                        savedStateHandle = createSavedStateHandle(),
                        repository = ReviewPreferences(applicationContext)
                    )
                }
            }
            val viewModel: ReviewViewModel = viewModel(factory = factory)

            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ReviewScreen(viewModel)
                }
            }
        }
    }

    // Registro de los 6 eventos del ciclo de vida
    override fun onStart() { super.onStart(); Log.d(tag, "onStart: Visible") }
    override fun onResume() { super.onResume(); Log.d(tag, "onResume: Interactuable") }
    override fun onPause() { super.onPause(); Log.d(tag, "onPause: Pierde foco") }
    override fun onStop() { super.onStop(); Log.d(tag, "onStop: No visible") }
    override fun onDestroy() { super.onDestroy(); Log.d(tag, "onDestroy: Destruida") }
}

@Composable
fun ReviewScreen(viewModel: ReviewViewModel) {
    val rating by viewModel.rating.observeAsState(0)
    val comment by viewModel.comment.collectAsState()
    val draftDisk by viewModel.draftFromDisk.collectAsState("")

    // BackHandler: Activo solo si hay texto escrito [cite: 126, 147]
    BackHandler(enabled = comment.isNotEmpty()) {
        Log.d("NAV", "Gesto 'Atrás' bloqueado por comentario en curso")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Sistema de Reseñas Resiliente", style = MaterialTheme.typography.headlineMedium)

        // Puntaje (Rating) [cite: 121, 146]
        Text("Calificación: $rating estrellas")
        Slider(
            value = rating.toFloat(),
            onValueChange = { viewModel.updateRating(it.toInt()) },
            valueRange = 0f..5f,
            steps = 4
        )

        // Campo de Comentario [cite: 146]
        OutlinedTextField(
            value = comment,
            onValueChange = { viewModel.updateComment(it) },
            label = { Text("Escribe tu reseña...") },
            modifier = Modifier.fillMaxWidth()
        )

        // Botón para persistencia en Disco [cite: 125, 142]
        Button(onClick = { viewModel.saveReviewToDisk() }) {
            Text("Guardar Borrador")
        }

        // Muestra lo que hay guardado en el DataStore
        if (draftDisk.isNotEmpty()) {
            Card(modifier = Modifier.padding(top = 20.dp)) {
                Text(
                    text = "Borrador en disco: $draftDisk",
                    modifier = Modifier.padding(8.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}