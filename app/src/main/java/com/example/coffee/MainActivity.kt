package com.example.coffee

// Importaciones necesarias para el ciclo de vida, registros (Logs) y elementos visuales de Jetpack Compose
import android.os.Bundle
import android.os.SystemClock
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.coffee.ui.theme.CoffeeTheme

// Clase principal de la aplicación. Hereda de ComponentActivity para poder usar Jetpack Compose.
class MainActivity : ComponentActivity() {

    // Variables para guardar las marcas de tiempo (en milisegundos) desde que arrancó el dispositivo
    private var tiempoActivo: Long = 0L
    private var tiempoPause: Long = 0L

    // 1. Primer método que se ejecuta al crear la pantalla por primera vez
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // Permite que la app dibuje debajo de la barra de estado y de navegación

        // Define la interfaz de usuario (UI) utilizando Jetpack Compose
        setContent {
            CoffeeTheme { // Aplica los colores y tipografías del tema de la app
                // Scaffold proporciona la estructura básica de pantalla (márgenes seguros, barras, etc.)
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // Llama a nuestra función principal IU respetando los márgenes del sistema
                    IU(modifier = Modifier.padding(innerPadding))
                }
            }
        }
        Log.d("Estado", "OnCreate()") // Imprime un mensaje de depuración en el Logcat
    }

    // 2. Se ejecuta cuando la pantalla está a punto de hacerse visible para el usuario
    override fun onStart() {
        super.onStart()
        tiempoActivo = SystemClock.elapsedRealtime() // Guarda el momento exacto en que empieza a estar activa

        // Si tiempoPause no es 0, significa que la app ya había sido pausada antes
        if (tiempoPause != 0L) {
            val tiempoActual = SystemClock.elapsedRealtime()
            // Calcula los segundos que pasaron desde que se pausó hasta ahora
            val tiempoEnPausaSeg = (tiempoActual - tiempoPause) / 1000.0
            Log.d("Estado", "2. onStart: La pantalla es visible nuevamente.")
            Log.d("Tiempo", "La app estuvo pausada durante: $tiempoEnPausaSeg segundos")
        } else {
            Log.d("Estado", "2. onStart: La pantalla es visible por primera vez")
        }
    }

    // 3. Se ejecuta cuando la app ya es visible y el usuario puede interactuar con ella
    override fun onResume() {
        super.onResume()
        Log.d("Estado", "OnResume()")
    }

    // 4. Se ejecuta cuando la app pierde el foco (ej. el usuario pulsa el botón Home o cambia de app)
    override fun onPause() {
        super.onPause()
        tiempoPause = SystemClock.elapsedRealtime() // Guarda el momento exacto en que se pausa

        if (tiempoActivo != 0L) {
            val tiempoActual2 = SystemClock.elapsedRealtime()
            // Calcula cuántos segundos estuvo el usuario usando la app antes de salir
            val tiempoEnPausaSeg2 = (tiempoActual2 - tiempoActivo) / 1000.0
            Log.d("Estado", "4. onPause: La pantalla perdió el foco")
            Log.d("Tiempo", "La app estuvo activa durante: $tiempoEnPausaSeg2 segundos")
        } else {
            Log.d("Estado", "4. onPause: La pantalla perdió el foco por primera vez")
        }
    }

    // 5. Se ejecuta cuando la pantalla deja de ser completamente visible
    override fun onStop() {
        super.onStop()
        Log.d("Estado", "OnStop()")
    }

    // 6. Se ejecuta justo antes de que la aplicación se cierre y se destruya de la memoria
    override fun onDestroy() {
        super.onDestroy()
        Log.d("Estado", "OnDestroy()")
    }
}

// =========================================================================================
// COMPONENTES VISUALES (JETPACK COMPOSE)
// =========================================================================================

// Función principal que organiza toda la interfaz verticalmente
@Composable
private fun IU(
    modifier: Modifier = Modifier,
    names: List<String> = listOf("Cafe solo", "Cafe largo", "Cafe con leche") // Lista de cafés disponibles
) {
    // ESTADOS: 'remember' guarda el valor en memoria entre redibujados de pantalla.
    // 'mutableStateOf' avisa a Compose para que redibuje la pantalla cuando el valor cambie.
    var textoMoneda by remember { mutableStateOf("") } // Guarda lo que el usuario escribe en el cuadro de texto
    var saldo by remember { mutableDoubleStateOf(0.0) } // Guarda el dinero total acumulado

    // Column apila los elementos uno debajo de otro
    Column(
        modifier = modifier
            .fillMaxWidth() // Ocupa todo el ancho disponible
            .padding(vertical = 4.dp), // Margen superior e inferior de 4dp
        horizontalAlignment = Alignment.CenterHorizontally // Centra todos los elementos horizontalmente
    ) {
        // Título superior de la aplicación
        Text(
            text = "Coffee",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        // Bloque superior para mostrar saldo e insertar monedas
        SeccionMonedas(
            // DATO DE BAJADA: Le pasamos lo que hay escrito actualmente para que lo pinte en la caja.
            textoMoneda = textoMoneda,

            // EVENTO DE SUBIDA (Cada tecla pulsada):
            // 'it' contiene el nuevo texto completo tras pulsar una tecla.
            // Ejemplo: si había "1" y pulsas "5", 'it' vale "15" y actualiza 'textoMoneda'.
            onTextoChange = { textoMoneda = it },

            // DATO DE BAJADA: Le pasamos el dinero total para que lo muestre en el título.
            saldo = saldo,

            // EVENTO DE SUBIDA (Al pulsar "Insertar moneda"):
            onInsertarMoneda = {
                // PASO A: Limpieza y conversión segura de texto a número.
                // 1. .replace(",", ".") -> Si el usuario escribe "1,50" con coma española, lo cambia a "1.50"
                //    porque Kotlin solo entiende puntos para los decimales.
                // 2. .toDoubleOrNull() -> Intenta convertir el texto a número decimal (Double).
                //    Si el usuario escribió letras o dejó la caja vacía, NO da error (crash), sino que devuelve 'null'.
                val cantidad = textoMoneda.replace(",", ".").toDoubleOrNull()

                // PASO B: Validación.
                // Comprobamos dos cosas: que sí sea un número válido (cantidad != null)
                // y que no sea cero ni un número negativo (cantidad > 0).
                if (cantidad != null && cantidad > 0) {
                    saldo += cantidad   // Suma la cantidad al saldo acumulado (saldo = saldo + cantidad)
                    textoMoneda = ""    // Vacía la caja de texto automáticamente para la siguiente moneda
                }
            }
        )

        // Recorre la lista de cafés y crea una tarjeta (BotonesCafes) por cada uno
        for (name in names) {
            BotonesCafes(name = name)
        }
    }
}

// Componente encargado del saldo, el campo de texto y el botón de insertar moneda
@Composable
fun SeccionMonedas(
    textoMoneda: String,              // Recibe el texto actual a mostrar
    onTextoChange: (String) -> Unit,  // Recibe la acción a ejecutar cuando el usuario escribe
    saldo: Double,                    // Recibe el saldo actual
    onInsertarMoneda: () -> Unit,     // Recibe la acción a ejecutar cuando se pulsa el botón
    modifier: Modifier = Modifier
) {
    // Column coloca el texto del saldo ARRIBA y la fila del campo+botón ABAJO
    Column(
        modifier = modifier
            .fillMaxWidth() // Ocupa el 100% del ancho de la pantalla
            .padding(horizontal = 8.dp, vertical = 8.dp) // Deja un margen exterior de 8dp por los 4 lados
    ) {
        // TEXTO DEL SALDO:
        // String.format("%.2f", saldo) formatea el número para que siempre muestre 2 decimales.
        // Ejemplo: si saldo es 2.5, lo convierte en "2.50" (o "2,50" según el idioma del móvil).
        Text(
            text = "Saldo actual: ${String.format("%.2f", saldo)} €",
            style = MaterialTheme.typography.titleMedium, // Aplica un tamaño de letra mediano-grande de Material 3
            modifier = Modifier.padding(bottom = 8.dp)    // Deja 8dp de aire debajo antes de la caja de texto
        )

        // FILA HORIZONTAL (Caja de texto a la izquierda + Botón a la derecha):
        Row(
            modifier = Modifier.fillMaxWidth(),
            // Centra verticalmente ambos elementos para que el botón quede alineado
            // con el medio de la caja de texto y no pegado arriba.
            verticalAlignment = Alignment.CenterVertically
        ) {
            // CAMPO DE TEXTO CON BORDE:
            OutlinedTextField(
                // El texto que se ve dentro de la caja (viene del estado 'textoMoneda')
                value = textoMoneda,

                // Se ejecuta cada vez que el usuario escribe o borra un carácter.
                // Llama a 'onTextoChange' para actualizar la variable en el padre.
                onValueChange = onTextoChange,

                // Texto guía que aparece dentro de la caja cuando está vacía, y sube al borde al escribir
                label = { Text("Importe (€)") },

                // Obliga a que todo se escriba en una sola línea (si pulsan Enter no crece hacia abajo)
                singleLine = true,

                // Configura el teclado del móvil: al tocar la caja, abre directamente el teclado
                // numérico con punto/coma decimal en lugar del teclado completo de letras.
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),

                // CLAVE DE DISEÑO (.weight(1f)):
                // En una Row, el botón ocupa primero el ancho exacto que necesita su texto ("Insertar moneda").
                // 'weight(1f)' le dice al OutlinedTextField: "ocupa TODO el espacio sobrante de la fila".
                modifier = Modifier.weight(1f)
            )

            // Separador invisible de 8dp para que la caja de texto y el botón no se toquen
            Spacer(modifier = Modifier.width(8.dp))

            // BOTÓN DE ACCIÓN:
            Button(
                // Al hacer clic, dispara la función 'onInsertarMoneda' que suma el saldo y limpia el texto
                onClick = onInsertarMoneda
            ) {
                Text("Insertar moneda") // Texto visible dentro del botón
            }
        }
    }
}

// Componente que representa cada tarjeta individual de café
@Composable
fun BotonesCafes(name: String, modifier: Modifier = Modifier) {
    // Estado propio de cada tarjeta para saber si está desplegada (true) o plegada (false)
    var expanded by remember { mutableStateOf(false) }

    // Surface crea un contenedor con fondo de color (el color primario del tema) y bordes ligeramente elevados
    Surface(
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(vertical = 4.dp, horizontal = 8.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            // Fila superior con el nombre del café a la izquierda y el botón a la derecha
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = name,
                    modifier = Modifier.weight(1f) // Empuja el botón hacia el extremo derecho
                )
                // Botón con sombra que alterna el estado 'expanded' entre true y false
                ElevatedButton(
                    onClick = { expanded = !expanded }
                ) {
                    Text("Select")
                }
            }

            // Si la tarjeta está desplegada, muestra el texto de confirmación y el selector de azúcar
            if (expanded) {
                Text("Cafe selecionado: $name")
                Azucar(modifier = Modifier.padding(top = 16.dp))
            }
        }
    }
}

// Componente que muestra los 5 botones numéricos para elegir la cantidad de azúcar
@Composable
fun Azucar(
    modifier: Modifier = Modifier,
    numeros: List<Int> = listOf(1, 2, 3, 4, 5) // Niveles disponibles del 1 al 5
) {
    // Estado que recuerda qué nivel de azúcar está seleccionado (por defecto empieza en 1)
    var nivelSeleccionado by remember { mutableStateOf(1) }

    Column(modifier = modifier.fillMaxWidth()) {
        // Muestra dinámicamente el nivel elegido
        Text(
            text = "Nivel de azucar: $nivelSeleccionado",
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Fila que reparte los 5 botones horizontalmente
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp) // Separa cada botón por 8dp
        ) {
            // Crea un botón por cada número de la lista
            for (numero in numeros) {
                ElevatedButton(
                    onClick = { nivelSeleccionado = numero }, // Actualiza el nivel al pulsar el número
                    modifier = Modifier.weight(1f), // Todos los botones miden exactamente lo mismo de ancho
                    contentPadding = PaddingValues(0.dp) // Quita el relleno interno para que quepan bien los números
                ) {
                    Text(text = "$numero")
                }
            }
        }
    }
}

// Función exclusiva para Android Studio: permite ver una vista previa del diseño sin ejecutar el emulador
@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    CoffeeTheme {
        IU()
    }
}