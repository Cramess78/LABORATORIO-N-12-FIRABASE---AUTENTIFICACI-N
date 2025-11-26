package com.ccencho.cursos.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ccencho.cursos.viewmodel.CursosViewModel

@Composable
fun EditCursoScreen(
    cursoId: String,
    viewModel: CursosViewModel = viewModel(),
    onDone: () -> Unit
) {
    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var cargado by remember { mutableStateOf(false) }

    // Cargar datos reales del curso
    LaunchedEffect(cursoId) {
        viewModel.getCurso(cursoId) { curso ->
            if (curso != null) {
                titulo = curso.getTitulo()
                descripcion = curso.getDescripcion()
                cargado = true
            }
        }
    }

    // Mientras carga
    if (!cargado) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    // UI normal
    Column(
        Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.Center
    ) {

        OutlinedTextField(
            value = titulo,
            onValueChange = { titulo = it },
            label = { Text("Título") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = descripcion,
            onValueChange = { descripcion = it },
            label = { Text("Descripción") },
            modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
        )

        Button(
            onClick = {
                viewModel.actualizarCurso(cursoId, titulo, descripcion)
                onDone()
            },
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
        ) {
            Text("Guardar")
        }
    }
}
