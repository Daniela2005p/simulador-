
package com.example.simuladordeenergia.home


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.math.round
import java.util.Locale

/**
 * Vista Compose (Material3) para añadir un electrodoméstico y calcular su consumo energético.
 * Archivo: AddDeviceAndConsumptionView.kt
 * Ajustado a Material3 y al paquete com.example.simuladordeenergia.home
 */

@Composable
fun AddDeviceAndConsumptionScreen(
    onSave: ((DeviceData) -> Unit)? = null // callback opcional si quieres guardar en la BD
) {
    val focusManager = LocalFocusManager.current

    var name by remember { mutableStateOf("") }
    var powerText by remember { mutableStateOf("") } // potencia en W
    var qtyText by remember { mutableStateOf("1") }
    var hoursText by remember { mutableStateOf("") } // horas por día
    var priceText by remember { mutableStateOf("") } // tarifa por kWh

    var showResult by remember { mutableStateOf(false) }

    // Resultados calculados
    var kWhPerDay by remember { mutableStateOf(0.0) }
    var kWhPerMonth by remember { mutableStateOf(0.0) }
    var costPerMonth by remember { mutableStateOf(0.0) }

    fun parseDoubleOrZero(s: String) = s.replace(',', '.').toDoubleOrNull() ?: 0.0
    fun parseIntOrOne(s: String) = s.toIntOrNull() ?: 1

    fun calculate() {
        val power = parseDoubleOrZero(powerText)
        val qty = parseIntOrOne(qtyText).coerceAtLeast(1)
        val hours = parseDoubleOrZero(hoursText).coerceAtLeast(0.0)
        val price = parseDoubleOrZero(priceText)

        // kWh por día = (W * h * cantidad) / 1000
        val kwhDay = (power * hours * qty) / 1000.0
        val kwhMonth = kwhDay * 30.0 // aproximación
        val costMonth = kwhMonth * price

        // redondear a 3 decimales
        kWhPerDay = (round(kwhDay * 1000.0) / 1000.0)
        kWhPerMonth = (round(kwhMonth * 1000.0) / 1000.0)
        costPerMonth = (round(costMonth * 100.0) / 100.0)

        showResult = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Text(text = "Añadir electrodoméstico", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nombre") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = powerText,
                onValueChange = { powerText = it.filterAllowedNumericInput() },
                label = { Text("Potencia (W)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions.Default.copy(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.weight(1f)
            )

            OutlinedTextField(
                value = qtyText,
                onValueChange = { qtyText = it.filterDigitsOnly() },
                label = { Text("Cantidad") },
                singleLine = true,
                keyboardOptions = KeyboardOptions.Default.copy(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.width(110.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = hoursText,
                onValueChange = { hoursText = it.filterAllowedNumericInput() },
                label = { Text("Horas por día") },
                singleLine = true,
                keyboardOptions = KeyboardOptions.Default.copy(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.weight(1f)
            )

            OutlinedTextField(
                value = priceText,
                onValueChange = { priceText = it.filterAllowedNumericInput() },
                label = { Text("Tarifa (por kWh)") },
                placeholder = { Text("ej. 0.20") },
                singleLine = true,
                keyboardOptions = KeyboardOptions.Default.copy(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                modifier = Modifier.width(140.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Button(onClick = {
                focusManager.clearFocus(true)
                calculate()
            }) {
                Text("Calcular consumo")
            }

            Button(onClick = {
                // Guardar si el callback fue provisto
                val device = DeviceData(
                    name = name.ifBlank { "Sin nombre" },
                    powerWatts = parseDoubleOrZero(powerText),
                    quantity = parseIntOrOne(qtyText),
                    hoursPerDay = parseDoubleOrZero(hoursText),
                    pricePerKwh = parseDoubleOrZero(priceText)
                )
                onSave?.invoke(device)
            }) {
                Text("Guardar (opcional)")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (showResult) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = "Resultados", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "kWh por día:", style = MaterialTheme.typography.bodyMedium)
                        Text(text = "${kWhPerDay.format(3)} kWh", style = MaterialTheme.typography.bodyMedium)
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "kWh por mes (30d):", style = MaterialTheme.typography.bodyMedium)
                        Text(text = "${kWhPerMonth.format(3)} kWh", style = MaterialTheme.typography.bodyMedium)
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Costo estimado/mes:", style = MaterialTheme.typography.bodyMedium)
                        Text(text = "${costPerMonth.format(2)}", style = MaterialTheme.typography.bodyMedium)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(text = "Dispositivo: ${name.ifBlank { "Sin nombre" }}", style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = "Potencia: ${powerText.ifBlank { "0" }} W • Horas/día: ${hoursText.ifBlank { "0" }} • Cantidad: ${qtyText.ifBlank { "1" }}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

// ----------------- Helpers y modelos -----------------

data class DeviceData(
    val name: String,
    val powerWatts: Double,
    val quantity: Int,
    val hoursPerDay: Double,
    val pricePerKwh: Double
)

// Formatea Double a string con n decimales
private fun Double.format(decimals: Int): String =
    String.format(Locale.getDefault(), "%.${decimals}f", this)

// Filtros para entradas de texto
private fun String.filterAllowedNumericInput(): String {
    // permite dígitos, coma y punto; evita múltiples puntos
    val filtered = this.replace(Regex("[^0-9.,]"), "")
    val firstDotIndex = filtered.indexOf('.')
    val firstCommaIndex = filtered.indexOf(',')

    // si hay más de un punto, quitar extras
    val withSingleDot = if (firstDotIndex >= 0) {
        val before = filtered.substring(0, firstDotIndex + 1)
        val after = filtered.substring(firstDotIndex + 1).replace(".", "")
        before + after
    } else filtered

    // idem para comas (pero no convertir comas a puntos aún)
    val withSingleComma = if (firstCommaIndex >= 0) {
        val before = withSingleDot.substring(0, firstCommaIndex + 1)
        val after = withSingleDot.substring(firstCommaIndex + 1).replace(",", "")
        before + after
    } else withSingleDot

    return withSingleComma
}

private fun String.filterDigitsOnly(): String = this.replace(Regex("[^0-9]"), "")

// ----------------- Preview -----------------

@Preview(showBackground = true)
@Composable
fun AddDeviceAndConsumptionPreview() {
    MaterialTheme {
        Surface {
            AddDeviceAndConsumptionScreen(onSave = null)
        }
    }
}


