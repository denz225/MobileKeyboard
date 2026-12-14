package com.mobilekeyboard.app.ui

import android.bluetooth.BluetoothDevice
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

data class Laptop(val address: String, val name: String, val device: BluetoothDevice)

@Composable
private fun MessageScreen(message: String, buttonText: String? = null, onClick: () -> Unit = {}) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(message, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        if (buttonText != null) {
            Spacer(Modifier.height(24.dp))
            Button(onClick = onClick) { Text(buttonText) }
        }
    }
}

@Composable
fun PermissionScreen(permanentlyDenied: Boolean, onAllow: () -> Unit) {
    val message = if (permanentlyDenied) {
        "MobileKeyboard needs the Nearby devices permission to act as a Bluetooth keyboard for your laptop. " +
            "Turn it on in the app's settings."
    } else {
        "MobileKeyboard needs the Nearby devices permission to act as a Bluetooth keyboard for your laptop."
    }
    MessageScreen(message, "Allow", onAllow)
}

@Composable
fun BluetoothOffScreen(onTurnOn: () -> Unit) {
    MessageScreen("Bluetooth is off", "Turn on Bluetooth", onTurnOn)
}

@Composable
fun UnsupportedScreen() {
    MessageScreen("This phone can't act as a Bluetooth keyboard")
}

@Composable
fun HomeScreen(
    laptops: List<Laptop>,
    showPairingSteps: Boolean,
    onAddLaptop: () -> Unit,
    onSelect: (Laptop) -> Unit,
) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Button(onClick = onAddLaptop, modifier = Modifier.fillMaxWidth()) { Text("Add laptop") }
        if (showPairingSteps) {
            Spacer(Modifier.height(12.dp))
            Text(
                "On your laptop: Settings › Bluetooth & devices › Add device › Bluetooth, then choose this phone.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Spacer(Modifier.height(24.dp))
        Text("Paired laptops", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        LazyColumn(Modifier.fillMaxWidth()) {
            items(laptops, key = { it.address }) { laptop ->
                Text(
                    laptop.name,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(laptop) }
                        .padding(vertical = 16.dp),
                )
                HorizontalDivider()
            }
        }
    }
}
