package com.mobilekeyboard.app.hid

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothHidDevice
import android.bluetooth.BluetoothHidDeviceAppSdpSettings
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.Context
import com.mobilekeyboard.app.keys.KeyStroke
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.concurrent.Executors

/**
 * Registers the phone as a Bluetooth HID keyboard and sends key strokes to
 * the connected host. Callers must hold the Bluetooth permissions first.
 */
@SuppressLint("MissingPermission")
class HidKeyboard private constructor(private val context: Context) {

    enum class Registration { NOT_STARTED, PENDING, REGISTERED, UNSUPPORTED }

    private val _registration = MutableStateFlow(Registration.NOT_STARTED)
    val registration: StateFlow<Registration> = _registration

    private val _connectedDevice = MutableStateFlow<BluetoothDevice?>(null)
    val connectedDevice: StateFlow<BluetoothDevice?> = _connectedDevice

    val adapter: BluetoothAdapter? =
        context.getSystemService(BluetoothManager::class.java)?.adapter

    private val executor = Executors.newSingleThreadExecutor()

    @Volatile private var hid: BluetoothHidDevice? = null
    @Volatile private var proxyRequested = false
    @Volatile private var pendingConnect: BluetoothDevice? = null

    private val sdpSettings = BluetoothHidDeviceAppSdpSettings(
        "MobileKeyboard",
        "Phone keyboard",
        "MobileKeyboard",
        BluetoothHidDevice.SUBCLASS1_KEYBOARD,
        KeyboardReport.DESCRIPTOR,
    )

    private val callback = object : BluetoothHidDevice.Callback() {
        override fun onAppStatusChanged(pluggedDevice: BluetoothDevice?, registered: Boolean) {
            if (registered) {
                _registration.value = Registration.REGISTERED
            } else if (_registration.value == Registration.PENDING) {
                _registration.value = Registration.UNSUPPORTED
            }
        }

        override fun onConnectionStateChanged(device: BluetoothDevice, state: Int) {
            when (state) {
                BluetoothProfile.STATE_CONNECTED -> _connectedDevice.value = device
                BluetoothProfile.STATE_DISCONNECTED -> {
                    if (_connectedDevice.value?.address == device.address) {
                        _connectedDevice.value = null
                    }
                    val next = pendingConnect
                    if (next != null && next.address != device.address) {
                        pendingConnect = null
                        hid?.connect(next)
                    }
                }
            }
        }
    }

    private val serviceListener = object : BluetoothProfile.ServiceListener {
        override fun onServiceConnected(profile: Int, proxy: BluetoothProfile) {
            if (profile != BluetoothProfile.HID_DEVICE) return
            val device = proxy as BluetoothHidDevice
            hid = device
            val ok = try {
                device.registerApp(sdpSettings, null, null, executor, callback)
            } catch (e: RuntimeException) {
                false
            }
            if (!ok) _registration.value = Registration.UNSUPPORTED
        }

        override fun onServiceDisconnected(profile: Int) {
            if (profile != BluetoothProfile.HID_DEVICE) return
            hid = null
            proxyRequested = false
            pendingConnect = null
            _connectedDevice.value = null
            if (_registration.value != Registration.UNSUPPORTED) {
                _registration.value = Registration.NOT_STARTED
            }
        }
    }

    /** Connects to the HID Device profile and registers as a keyboard. Repeat-safe. */
    fun start() {
        val bt = adapter
        if (bt == null) {
            _registration.value = Registration.UNSUPPORTED
            return
        }
        if (proxyRequested || _registration.value == Registration.UNSUPPORTED) return
        proxyRequested = true
        _registration.value = Registration.PENDING
        val ok = try {
            bt.getProfileProxy(context, serviceListener, BluetoothProfile.HID_DEVICE)
        } catch (e: RuntimeException) {
            false
        }
        if (!ok) {
            proxyRequested = false
            _registration.value = Registration.UNSUPPORTED
        }
    }

    /** Paired devices whose Bluetooth class is Computer. */
    fun pairedLaptops(): List<BluetoothDevice> = try {
        adapter?.bondedDevices.orEmpty()
            .filter { it.bluetoothClass?.majorDeviceClass == BluetoothClass.Device.Major.COMPUTER }
            .sortedBy { (it.name ?: it.address).lowercase() }
    } catch (e: SecurityException) {
        emptyList()
    }

    /**
     * Connects to [device]. Does nothing if it is already connected; if a
     * different device is connected, disconnects it first.
     */
    fun connectTo(device: BluetoothDevice) {
        val proxy = hid ?: return
        val current = _connectedDevice.value
        when {
            current?.address == device.address -> Unit
            current != null -> {
                pendingConnect = device
                proxy.disconnect(current)
            }
            else -> proxy.connect(device)
        }
    }

    fun disconnect() {
        pendingConnect = null
        val current = _connectedDevice.value ?: return
        hid?.disconnect(current)
    }

    /** Sends one press and release of [stroke] to the connected host. */
    fun send(stroke: KeyStroke) {
        val proxy = hid ?: return
        val device = _connectedDevice.value ?: return
        executor.execute {
            proxy.sendReport(device, KeyboardReport.REPORT_ID, KeyboardReport.press(stroke))
            proxy.sendReport(device, KeyboardReport.REPORT_ID, KeyboardReport.release())
        }
    }

    /** Unregisters and releases the profile proxy. */
    fun stop() {
        pendingConnect = null
        val proxy = hid
        if (proxy != null) {
            try {
                proxy.unregisterApp()
            } catch (e: RuntimeException) {
                // Already unregistered.
            }
            adapter?.closeProfileProxy(BluetoothProfile.HID_DEVICE, proxy)
        }
        hid = null
        proxyRequested = false
        _connectedDevice.value = null
        if (_registration.value != Registration.UNSUPPORTED) {
            _registration.value = Registration.NOT_STARTED
        }
    }

    companion object {
        @Volatile private var instance: HidKeyboard? = null

        fun get(context: Context): HidKeyboard =
            instance ?: synchronized(this) {
                instance ?: HidKeyboard(context.applicationContext).also { instance = it }
            }
    }
}
