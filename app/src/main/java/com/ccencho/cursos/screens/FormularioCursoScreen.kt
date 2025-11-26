package com.ccencho.cursos.screens


import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ccencho.authfirebaseappgarcia.screens.RegistroScreen
import com.ccencho.cursos.model.Curso

@Composable
fun FormularioCursoScreen(
    cursoActual: Curso? = null,     // null = nuevo curso
    onGuardar: (String, String) -> Unit,
    onCancelar: () -> Unit
) {
    var titulo by remember { mutableStateOf(cursoActual?.getTitulo() ?: "") }
    var descripcion by remember { mutableStateOf(cursoActual?.getDescripcion() ?: "") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        Text(
            if (cursoActual == null) "Nuevo Curso" else "Editar Curso",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = titulo,
            onValueChange = { titulo = it },
            label = { Text("Título") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = descripcion,
            onValueChange = { descripcion = it },
            label = { Text("Descripción") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = { onGuardar(titulo, descripcion) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar")
        }

        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = onCancelar,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancelar")
        }
    }
}
