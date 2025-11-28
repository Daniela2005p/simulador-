package com.example.simuladordeenergia
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.simuladordeenergia.home.AddDeviceAndConsumptionScreen
import com.example.simuladordeenergia.home.DeviceData
import androidx.compose.runtime.Composable

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppRoot {
                // Usamos el callback onSave para mostrar un Toast (prueba)
                AddDeviceAndConsumptionScreen(onSave = { device ->
                    showSavedToast(device)
                })
            }
        }
    }

    private fun showSavedToast(device: DeviceData) {
        val msg = "Guardado: ${device.name} • ${device.powerWatts} W • ${device.hoursPerDay} h/d • x${device.quantity}"
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
    }
}

/** Raíz visual simple para envolver MaterialTheme (puedes reemplazar por tu Theme real) */
@Composable
fun AppRoot(content: @Composable () -> Unit) {
    MaterialTheme {
        Surface {
            content()
        }
    }
}
