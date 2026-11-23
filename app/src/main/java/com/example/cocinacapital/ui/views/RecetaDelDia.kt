package com.example.cocinacapital.ui.views

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cocinacapital.data.remote.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class RecetaViewModel(private val repo: CartaRepository = CartaRepository(Servicios.recetas)) : ViewModel() {
    var sugerencia by mutableStateOf("Buscando receta…")
        private set

    init { cargar() }

    fun cargar() {
        viewModelScope.launch {
            sugerencia = try {
                repo.sugerencia()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                "Receta no disponible"
            }
        }
    }
}

@Composable
fun RecetaDelDia(modelo: RecetaViewModel = viewModel()) {
    Text("Inspiración de cocina · TheMealDB", style = MaterialTheme.typography.titleSmall)
    Text(modelo.sugerencia)
    TextButton(onClick = modelo::cargar) { Text("Consultar otra receta") }
}
