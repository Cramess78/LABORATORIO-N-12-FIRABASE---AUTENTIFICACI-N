package com.ccencho.cursos.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ccencho.cursos.model.Curso
import com.google.firebase.auth.FirebaseAuth

@Composable
fun CursosScreen(
    cursos: List<Curso> = emptyList(),
    onAddCurso: () -> Unit = {},
    onEditCurso: (String) -> Unit = {},
    onDeleteCurso: (String) -> Unit = {},
    onBack: () -> Unit = {},
    onSignOut: () -> Unit = {}
) {

    // Filtramos los cursos por el usuario actual
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid
    val cursosUsuario = cursos.filter { it.userId == currentUserId }

    Column(Modifier.fillMaxSize()) {

        // Botón volver
        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Text("Volver")
        }
        // Botón agregar curso
        Button(
            onClick = onAddCurso,
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Text("Nuevo Curso")
        }
        if (cursosUsuario.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(20.dp)
            ) {
                Text("No hay cursos aún.\nPulsa 'Nuevo Curso' para agregar uno.")
            }
        } else {
            LazyColumn(Modifier.fillMaxSize()) {
                items(cursosUsuario) { curso ->
                    Card(
                        Modifier.fillMaxWidth().padding(8.dp)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(curso.getTitulo(), style = MaterialTheme.typography.titleMedium)
                            Text(curso.getDescripcion(), style = MaterialTheme.typography.bodyMedium)

                            Row {
                                TextButton(onClick = { onEditCurso(curso.getId()) }) {
                                    Text("Editar")
                                }
                                TextButton(onClick = { onDeleteCurso(curso.getId()) }) {
                                    Text("Eliminar")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Botón cerrar sesión
        Button(
            onClick = onSignOut,
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Text("Cerrar sesión")
        }
    }
}
