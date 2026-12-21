package com.ameer.diagnostics.obd

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothSocket
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.UUID

/**
 * Classic Bluetooth SPP transport for paired ELM327-compatible adapters.
 * This does not imply support for BLE, Wi-Fi, USB, J2534 or proprietary VCIs.
 */
class BluetoothElm327Transport(
    private val adapter: BluetoothAdapter,
    private val deviceAddress: String
) : VCITransport {
    private val sppUuid: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    @Volatile private var socket: BluetoothSocket? = null
    @Volatile private var connected = false

    override val isConnected: Boolean get() = connected && socket?.isConnected == true

    @SuppressLint("MissingPermission")
    override suspend fun connect() = withContext(Dispatchers.IO) {
        check(!isConnected) { "Adapter is already connected" }
        val device = adapter.getRemoteDevice(deviceAddress)
        var candidate: BluetoothSocket? = null
        try {
            candidate = device.createRfcommSocketToServiceRecord(sppUuid)
            candidate.connect()
        } catch (secureError: Exception) {
            if (secureError is CancellationException) throw secureError
            runCatching { candidate?.close() }
            candidate = null
            try {
                candidate = device.createInsecureRfcommSocketToServiceRecord(sppUuid)
                candidate.connect()
            } catch (insecureError: Exception) {
                runCatching { candidate?.close() }
                if (insecureError is CancellationException) throw insecureError
                throw IOException(
                    "Could not open Bluetooth SPP. Pair the ELM327 adapter in Android Bluetooth settings first.",
                    insecureError
                )
            }
        }
        socket = candidate
        connected = true
    }

    override suspend fun disconnect() = withContext(Dispatchers.IO) {
        connected = false
        runCatching { socket?.close() }
        socket = null
    }

    override suspend fun write(command: String) = withContext(Dispatchers.IO) {
        val active = socket?.takeIf { isConnected } ?: error("VCI is not connected")
        require(Elm327CommandPolicy.isAllowed(command)) {
            "Command rejected by read-only ELM transport allowlist"
        }
        active.outputStream.write((command.uppercase() + "\r").toByteArray(Charsets.US_ASCII))
        active.outputStream.flush()
    }

    override suspend fun readResponse(timeoutMs: Long): String = withContext(Dispatchers.IO) {
        val active = socket?.takeIf { isConnected } ?: error("VCI is not connected")
        require(timeoutMs in 100L..15_000L)
        val output = StringBuilder()
        val buffer = ByteArray(256)
        val input = active.inputStream
        val started = System.nanoTime()
        while ((System.nanoTime() - started) / 1_000_000 < timeoutMs) {
            val available = input.available()
            if (available > 0) {
                val count = input.read(buffer, 0, minOf(buffer.size, available))
                if (count < 0) break
                output.append(String(buffer, 0, count, Charsets.US_ASCII))
                if (output.contains(">")) break
            } else {
                delay(10)
            }
        }
        output.toString().trim()
    }
}
