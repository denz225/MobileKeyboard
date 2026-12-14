package com.mobilekeyboard.app.ui

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.mobilekeyboard.app.hid.HidKeyboard

@SuppressLint("MissingPermission")
class MainActivity : ComponentActivity() {

    private lateinit var keyboard: HidKeyboard

    private var hasPermission by mutableStateOf(false)
    private var permanentlyDenied by mutableStateOf(false)
    private var bluetoothOn by mutableStateOf(false)
    private var pairedVersion by mutableIntStateOf(0)

    private val requiredPermissions: Array<String> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_ADVERTISE)
        } else {
            emptyArray()
        }

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            refreshPermission()
        }

    private val systemPromptLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            refreshBluetooth()
            pairedVersion++
        }

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                BluetoothAdapter.ACTION_STATE_CHANGED -> refreshBluetooth()
                BluetoothDevice.ACTION_BOND_STATE_CHANGED -> pairedVersion++
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        keyboard = HidKeyboard.get(this)
        val filter = IntentFilter().apply {
            addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
            addAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED)
        }
        ContextCompat.registerReceiver(this, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        refreshPermission()
        refreshBluetooth()

        setContent {
            MaterialTheme {
                Surface {
                    App()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshPermission()
        refreshBluetooth()
        pairedVersion++
    }

    override fun onDestroy() {
        unregisterReceiver(receiver)
        if (isFinishing) keyboard.stop()
        super.onDestroy()
    }

    private fun refreshPermission() {
        val granted = requiredPermissions.all {
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        }
        hasPermission = granted
        val askedBefore = getPreferences(MODE_PRIVATE).getBoolean(KEY_ASKED, false)
        permanentlyDenied = !granted && askedBefore && requiredPermissions.none {
            ActivityCompat.shouldShowRequestPermissionRationale(this, it)
        }
    }

    private fun refreshBluetooth() {
        bluetoothOn = keyboard.adapter?.isEnabled == true
    }

    private fun onAllowPermission() {
        if (permanentlyDenied) {
            startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))
            )
        } else {
            getPreferences(MODE_PRIVATE).edit().putBoolean(KEY_ASKED, true).apply()
            permissionLauncher.launch(requiredPermissions)
        }
    }

    private fun onTurnOnBluetooth() {
        systemPromptLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
    }

    private fun onAddLaptop() {
        systemPromptLauncher.launch(
            Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE)
                .putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, DISCOVERABLE_SECONDS)
        )
    }

    @Composable
    private fun App() {
        val registration by keyboard.registration.collectAsState()
        val connected by keyboard.connectedDevice.collectAsState()
        var selectedAddress by rememberSaveable { mutableStateOf<String?>(null) }
        var selectedName by rememberSaveable { mutableStateOf("") }
        var showPairingSteps by rememberSaveable { mutableStateOf(false) }

        val ready = keyboard.adapter != null && hasPermission && bluetoothOn
        LaunchedEffect(ready) {
            if (ready) keyboard.start()
        }

        when {
            keyboard.adapter == null || registration == HidKeyboard.Registration.UNSUPPORTED ->
                UnsupportedScreen()
            !hasPermission -> PermissionScreen(permanentlyDenied, ::onAllowPermission)
            !bluetoothOn -> BluetoothOffScreen(::onTurnOnBluetooth)
            selectedAddress != null -> {
                val address = selectedAddress
                KeyboardScreen(
                    laptopName = selectedName,
                    connected = connected?.address == address,
                    onSend = keyboard::send,
                    onBack = {
                        keyboard.disconnect()
                        selectedAddress = null
                    },
                )
            }
            else -> {
                val version = pairedVersion
                val laptops = remember(version) {
                    keyboard.pairedLaptops().map { Laptop(it.address, it.name ?: it.address, it) }
                }
                HomeScreen(
                    laptops = laptops,
                    showPairingSteps = showPairingSteps,
                    onAddLaptop = {
                        showPairingSteps = true
                        onAddLaptop()
                    },
                    onSelect = { laptop ->
                        keyboard.connectTo(laptop.device)
                        selectedName = laptop.name
                        selectedAddress = laptop.address
                    },
                )
            }
        }
    }

    private companion object {
        const val KEY_ASKED = "asked_bluetooth_permission"
        const val DISCOVERABLE_SECONDS = 120
    }
}
