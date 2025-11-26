package com.ccencho.cursos.nav

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavHostController
import com.ccencho.authfirebaseappgarcia.screens.LoginScreen
import com.ccencho.authfirebaseappgarcia.screens.RegistroScreen
import com.ccencho.cursos.screens.HomeScreen
import com.ccencho.cursos.screens.CursosScreen
import com.ccencho.cursos.screens.FormularioCursoScreen
import com.ccencho.cursos.model.Curso
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun AppNav() {
    val navController = rememberNavController()
    AppNavGraph(navController)
}

@Composable
fun AppNavGraph(navController: NavHostController) {

    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()
    val userId = auth.currentUser?.uid ?: ""

    var cursosList by remember { mutableStateOf<List<Curso>>(emptyList()) }

    // cambios en vivo
    LaunchedEffect(userId) {
        if (userId.isBlank()) return@LaunchedEffect

        db.collection("cursos")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, _ ->
                cursosList = snapshot?.documents?.map { doc: DocumentSnapshot ->
                    Curso(
                        doc.id,
                        doc.getString("titulo") ?: "",
                        doc.getString("descripcion") ?: "",
                        doc.getString("userId") ?: ""
                    )
                } ?: emptyList()
            }
    }

    NavHost(navController = navController, startDestination = "login") {

        // LOGIN
        composable("login") {
            LoginScreen(
                onNavigateToRegister = { navController.navigate("register") },
                onLoginSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        // REGISTRO
        composable("register") {
            RegistroScreen(
                onRegisterSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // HOME
        composable("home") {
            HomeScreen(
                onLogout = {
                    FirebaseAuth.getInstance().signOut()
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onCursosClick = {
                    navController.navigate("cursos")
                }
            )
        }

        // CURSOS
        composable("cursos") {
            CursosScreen(
                cursos = cursosList,
                onAddCurso = {
                    navController.navigate("nuevo_curso") },
                onEditCurso = { cursoId ->
                    navController.navigate("editar_curso/$cursoId") },
                onDeleteCurso = { cursoId ->
                    if (cursoId.isNotBlank()) {
                        db.collection("cursos").document(cursoId).delete()
                    }
                },
                onBack = { navController.popBackStack() },

                onSignOut = {
                    FirebaseAuth.getInstance().signOut()
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        // NUEVO CURSO
        composable("nuevo_curso") {
            FormularioCursoScreen(
                cursoActual = null,
                onGuardar = { titulo, descripcion ->
                    val uid = auth.currentUser?.uid ?: ""
                    if (uid.isNotBlank()) {
                        db.collection("cursos").add(
                            mapOf(
                                "titulo" to titulo,
                                "descripcion" to descripcion,
                                "userId" to uid
                            )
                        )
                    }
                    navController.popBackStack()
                },
                onCancelar = { navController.popBackStack() }
            )
        }

        // EDITAR CURSO
        composable("editar_curso/{id}") { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id") ?: ""

            var cursoToEdit by remember { mutableStateOf<Curso?>(null) }

            // Cargar curso sin loaders
            LaunchedEffect(id, cursosList) {
                if (id.isBlank()) return@LaunchedEffect

                val local = cursosList.find { it.getId() == id }

                if (local != null) {
                    cursoToEdit = local
                } else {
                    db.collection("cursos").document(id).get()
                        .addOnSuccessListener { doc ->
                            if (doc.exists()) {
                                cursoToEdit = Curso(
                                    doc.id,
                                    doc.getString("titulo") ?: "",
                                    doc.getString("descripcion") ?: "",
                                    doc.getString("userId") ?: ""
                                )
                            }
                        }
                }
            }

            FormularioCursoScreen(
                cursoActual = cursoToEdit,
                onGuardar = { titulo, descripcion ->
                    if (id.isNotBlank()) {
                        db.collection("cursos")
                            .document(id)
                            .update(
                                mapOf(
                                    "titulo" to titulo,
                                    "descripcion" to descripcion
                                )
                            )
                    }
                    navController.popBackStack()
                },
                onCancelar = { navController.popBackStack() }
            )
        }
    }
}
