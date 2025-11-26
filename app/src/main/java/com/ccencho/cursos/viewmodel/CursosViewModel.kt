package com.ccencho.cursos.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.ccencho.cursos.model.Curso
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class CursosViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    var cursos = mutableStateOf(listOf<Curso>())
        private set

    init {
        cargarCursos()
    }

    private fun cargarCursos() {
        val userId = auth.currentUser?.uid ?: return

        db.collection("cursos")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snap, _ ->
                cursos.value = snap?.documents?.map { doc ->
                    Curso(
                        doc.id,
                        doc.getString("titulo") ?: "",
                        doc.getString("descripcion") ?: "",
                        doc.getString("userId") ?: ""
                    )
                } ?: emptyList()
            }
    }

    // 🔹 Obtener un curso por ID (para EditCursoScreen)
    fun getCurso(id: String, onResult: (Curso?) -> Unit) {
        db.collection("cursos").document(id).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    val curso = Curso(
                        doc.id,
                        doc.getString("titulo") ?: "",
                        doc.getString("descripcion") ?: "",
                        doc.getString("userId") ?: ""
                    )
                    onResult(curso)
                } else {
                    onResult(null)
                }
            }
            .addOnFailureListener {
                onResult(null)
            }
    }

    // 🔹 Actualizar curso (EditCursoScreen)
    fun actualizarCurso(id: String, titulo: String, descripcion: String) {
        val data = mapOf(
            "titulo" to titulo,
            "descripcion" to descripcion
        )

        db.collection("cursos").document(id).update(data)
    }

    // 🔹 Agregar curso
    fun agregarCurso(titulo: String, descripcion: String) {
        val userId = auth.currentUser?.uid ?: return

        val data = hashMapOf(
            "titulo" to titulo,
            "descripcion" to descripcion,
            "userId" to userId
        )

        db.collection("cursos").add(data)
    }

    // 🔹 Eliminar curso
    fun eliminarCurso(id: String) {
        db.collection("cursos").document(id).delete()
    }
}
