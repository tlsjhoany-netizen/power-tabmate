package com.powertabmate

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.io.OutputStream
import java.util.UUID
import kotlin.concurrent.thread

private val Purple = Color(0xFF8062D6)
private val Dark = Color(0xFF171820)
private val Panel = Color(0xFF252733)
private val SppUuid: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

class MainActivity : ComponentActivity() {
    private var socket: BluetoothSocket? = null
    private var output: OutputStream? = null

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestBtPermission()
        setContent { PowerTabmateScreen(
            getDevices = { bondedDevices() },
            connect = { device -> connectTo(device) },
            send = { command -> sendCommand(command) },
            disconnect = { closeConnection() }
        ) }
    }

    private fun requestBtPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT)
            != PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
        }
    }

    private fun bondedDevices(): List<BluetoothDevice> {
        return try {
            if (Build.VERSION.SDK_INT >= 31 &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT)
                != PackageManager.PERMISSION_GRANTED) return emptyList()
            BluetoothAdapter.getDefaultAdapter()?.bondedDevices?.toList()
                ?.sortedBy { it.name ?: it.address } ?: emptyList()
        } catch (_: SecurityException) { emptyList() }
    }

    private fun connectTo(device: BluetoothDevice) {
        thread {
            try {
                closeConnection()
                val s = device.createRfcommSocketToServiceRecord(SppUuid)
                s.connect()
                socket = s
                output = s.outputStream
            } catch (_: Exception) {
                closeConnection()
            }
        }
    }

    @Synchronized private fun sendCommand(command: String) {
        try {
            output?.write((command + "\n").toByteArray(Charsets.UTF_8))
            output?.flush()
        } catch (_: Exception) { closeConnection() }
    }

    @Synchronized private fun closeConnection() {
        try { output?.close() } catch (_: Exception) {}
        try { socket?.close() } catch (_: Exception) {}
        output = null
        socket = null
    }

    override fun onDestroy() {
        closeConnection()
        super.onDestroy()
    }
}

@Composable
private fun PowerTabmateScreen(
    getDevices: () -> List<BluetoothDevice>,
    connect: (BluetoothDevice) -> Unit,
    send: (String) -> Unit,
    disconnect: () -> Unit
) {
    var devices by remember { mutableStateOf(emptyList<BluetoothDevice>()) }
    var selected by remember { mutableStateOf("Selecciona tu PC") }
    var showDevices by remember { mutableStateOf(false) }
    var dragAccum by remember { mutableFloatStateOf(0f) }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Purple, background = Dark, surface = Panel
    )) {
        Column(
            modifier = Modifier.fillMaxSize().background(Dark).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("POWER TABMATE", color = Color.White, fontSize = 21.sp)
                    Text("Control inalámbrico para dibujo", color = Color.LightGray, fontSize = 12.sp)
                }
                Icon(Icons.Default.Bluetooth, contentDescription = null, tint = Purple)
            }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = {
                devices = getDevices()
                showDevices = true
            }, modifier = Modifier.fillMaxWidth()) {
                Text(selected, color = Color.White)
            }
            if (showDevices) {
                Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                    LazyColumn(Modifier.heightIn(max = 160.dp).padding(8.dp)) {
                        items(devices) { device ->
                            TextButton(onClick = {
                                selected = device.name ?: device.address
                                connect(device)
                                showDevices = false
                            }) {
                                Text(device.name ?: device.address, color = Color.White)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text("ATAJOS", color = Color.LightGray, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            val rows = listOf(
                listOf("UNDO" to "UNDO", "REDO" to "REDO", "BRUSH" to "BRUSH"),
                listOf("BORRADOR" to "ERASER", "CUENTAGOTAS" to "EYEDROPPER", "MANO" to "HAND"),
                listOf("ZOOM +" to "ZOOM_IN", "ROTAR ↻" to "ROTATE", "ZOOM -" to "ZOOM_OUT")
            )
            rows.forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { (label, command) ->
                        Button(
                            onClick = { send(command) },
                            modifier = Modifier.weight(1f).height(62.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Panel)
                        ) { Text(label, color = Color.White, fontSize = 11.sp) }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            Card(
                modifier = Modifier.fillMaxWidth().height(170.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Purple)
            ) {
                Box(
                    Modifier.fillMaxSize().pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { dragAccum = 0f },
                            onDrag = { change, amount ->
                                change.consume()
                                dragAccum += amount.y
                                if (dragAccum <= -22f) {
                                    send("ZOOM_IN"); dragAccum = 0f
                                } else if (dragAccum >= 22f) {
                                    send("ZOOM_OUT"); dragAccum = 0f
                                }
                            }
                        )
                    },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.ZoomIn, contentDescription = null, tint = Color.White, modifier = Modifier.size(34.dp))
                        Text("ZOOM CENTRAL", color = Color.White, fontSize = 17.sp)
                        Text("Desliza ↑ para acercar · ↓ para alejar", color = Color.White, fontSize = 11.sp)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = { send("FULLSCREEN") },
                modifier = Modifier.fillMaxWidth().height(58.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Fullscreen, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("PANTALLA COMPLETA")
            }
            Spacer(Modifier.weight(1f))
            Text("Mantén el receptor Power Tabmate abierto en Windows", color = Color.Gray, fontSize = 10.sp)
        }
    }
}
