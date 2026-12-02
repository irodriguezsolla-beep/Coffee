package com.example.coffee

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow

class CoffeeViewModel : ViewModel() {

    // Lista fija de cafés disponibles
    val listaCafes: List<String> = listOf("Cafe solo", "Cafe largo", "Cafe con leche")

    // ESTADOS: El 'private set' protege las variables para que solo el ViewModel pueda modificarlas

    //stateflo


    val saldo: MutableStateFlow<Int> = MutableStateFlow(0)


    // EVENTOS (Acciones que la UI le pide ejecutar al ViewModel)


    fun insertarMoneda(cantidad: Int) {
        if (cantidad != null && cantidad > 0) {
            saldo.value += cantidad

        }
    }
}
