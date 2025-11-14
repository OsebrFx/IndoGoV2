package com.example.indogo.printer

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.widget.Toast
import java.io.IOException
import java.io.OutputStream
import java.nio.charset.Charset
import java.util.UUID

/**
 * ESC/POS Printer Manager for Gainsha GA-E200I
 * Supports ESC/POS command protocol
 */
class EscPosPrinter(private val context: Context) {

    private var bluetoothAdapter: BluetoothAdapter? = null
    private var bluetoothSocket: BluetoothSocket? = null
    private var outputStream: OutputStream? = null

    companion object {
        // Standard UUID for Bluetooth Serial Port Profile (SPP)
        private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

        // ESC/POS Commands
        private val ESC: Byte = 0x1B
        private val GS: Byte = 0x1D
        private val LF: Byte = 0x0A
        private val CR: Byte = 0x0D

        // Initialize printer
        val INIT = byteArrayOf(ESC, '@'.code.toByte())

        // Text alignment
        val ALIGN_LEFT = byteArrayOf(ESC, 'a'.code.toByte(), 0x00)
        val ALIGN_CENTER = byteArrayOf(ESC, 'a'.code.toByte(), 0x01)
        val ALIGN_RIGHT = byteArrayOf(ESC, 'a'.code.toByte(), 0x02)

        // Text size
        val TEXT_NORMAL = byteArrayOf(GS, '!'.code.toByte(), 0x00)
        val TEXT_DOUBLE_HEIGHT = byteArrayOf(GS, '!'.code.toByte(), 0x01)
        val TEXT_DOUBLE_WIDTH = byteArrayOf(GS, '!'.code.toByte(), 0x10)
        val TEXT_DOUBLE = byteArrayOf(GS, '!'.code.toByte(), 0x11)
        val TEXT_LARGE = byteArrayOf(GS, '!'.code.toByte(), 0x22)

        // Text style
        val BOLD_ON = byteArrayOf(ESC, 'E'.code.toByte(), 0x01)
        val BOLD_OFF = byteArrayOf(ESC, 'E'.code.toByte(), 0x00)
        val UNDERLINE_ON = byteArrayOf(ESC, '-'.code.toByte(), 0x01)
        val UNDERLINE_OFF = byteArrayOf(ESC, '-'.code.toByte(), 0x00)

        // Feed
        val LINE_FEED = byteArrayOf(LF)
        val FEED_PAPER_CUT = byteArrayOf(GS, 'V'.code.toByte(), 0x41, 0x00)

        // Cut paper
        val PAPER_CUT = byteArrayOf(GS, 'V'.code.toByte(), 0x00)
        val PAPER_PARTIAL_CUT = byteArrayOf(GS, 'V'.code.toByte(), 0x01)
    }

    /**
     * Initialize Bluetooth adapter
     */
    fun initBluetooth(): Boolean {
        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
        if (bluetoothAdapter == null) {
            showToast("Bluetooth n'est pas disponible sur cet appareil")
            return false
        }
        if (!bluetoothAdapter!!.isEnabled) {
            showToast("Veuillez activer le Bluetooth")
            return false
        }
        return true
    }

    /**
     * Get paired Bluetooth devices
     */
    fun getPairedDevices(): Set<BluetoothDevice>? {
        try {
            return bluetoothAdapter?.bondedDevices
        } catch (e: SecurityException) {
            showToast("Permission Bluetooth requise")
            return null
        }
    }

    /**
     * Connect to printer by device address
     */
    fun connect(deviceAddress: String): Boolean {
        try {
            if (bluetoothSocket != null && bluetoothSocket!!.isConnected) {
                disconnect()
            }

            val device = bluetoothAdapter?.getRemoteDevice(deviceAddress)
            bluetoothSocket = device?.createRfcommSocketToServiceRecord(SPP_UUID)

            bluetoothAdapter?.cancelDiscovery()
            bluetoothSocket?.connect()
            outputStream = bluetoothSocket?.outputStream

            if (bluetoothSocket?.isConnected == true) {
                showToast("Connecté à l'imprimante")
                // Initialize printer
                write(INIT)
                return true
            }
        } catch (e: SecurityException) {
            showToast("Permission Bluetooth requise")
        } catch (e: IOException) {
            showToast("Erreur de connexion: ${e.message}")
            e.printStackTrace()
        }
        return false
    }

    /**
     * Connect to Gainsha printer by searching for it
     */
    fun connectToGainshaPrinter(): Boolean {
        val devices = getPairedDevices()
        if (devices.isNullOrEmpty()) {
            showToast("Aucun périphérique Bluetooth apparié trouvé")
            return false
        }

        // Search for Gainsha printer
        val gainshaDevice = devices.find {
            it.name?.contains("Gainsha", ignoreCase = true) == true ||
            it.name?.contains("GA-E200I", ignoreCase = true) == true ||
            it.name?.contains("Printer", ignoreCase = true) == true
        }

        if (gainshaDevice != null) {
            return connect(gainshaDevice.address)
        } else {
            // If not found, try to connect to the first paired device
            showToast("Imprimante Gainsha non trouvée. Tentative avec le premier périphérique...")
            devices.firstOrNull()?.let {
                return connect(it.address)
            }
        }

        return false
    }

    /**
     * Disconnect from printer
     */
    fun disconnect() {
        try {
            outputStream?.close()
            bluetoothSocket?.close()
            outputStream = null
            bluetoothSocket = null
            showToast("Déconnecté de l'imprimante")
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    /**
     * Check if printer is connected
     */
    fun isConnected(): Boolean {
        return bluetoothSocket?.isConnected ?: false
    }

    /**
     * Write bytes to printer
     */
    private fun write(data: ByteArray) {
        try {
            outputStream?.write(data)
            outputStream?.flush()
        } catch (e: IOException) {
            showToast("Erreur d'écriture: ${e.message}")
            e.printStackTrace()
        }
    }

    /**
     * Print text
     */
    fun printText(text: String, charset: String = "UTF-8") {
        try {
            val data = text.toByteArray(Charset.forName(charset))
            write(data)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Print new line
     */
    fun printNewLine() {
        write(LINE_FEED)
    }

    /**
     * Print multiple new lines
     */
    fun printNewLines(lines: Int) {
        for (i in 0 until lines) {
            printNewLine()
        }
    }

    /**
     * Set text alignment
     */
    fun setAlignment(alignment: ByteArray) {
        write(alignment)
    }

    /**
     * Set text size
     */
    fun setTextSize(size: ByteArray) {
        write(size)
    }

    /**
     * Set bold
     */
    fun setBold(bold: Boolean) {
        write(if (bold) BOLD_ON else BOLD_OFF)
    }

    /**
     * Set underline
     */
    fun setUnderline(underline: Boolean) {
        write(if (underline) UNDERLINE_ON else UNDERLINE_OFF)
    }

    /**
     * Print line separator
     */
    fun printLine(char: String = "-", length: Int = 32) {
        printText(char.repeat(length))
        printNewLine()
    }

    /**
     * Feed and cut paper
     */
    fun feedAndCut() {
        printNewLines(3)
        write(PAPER_PARTIAL_CUT)
    }

    /**
     * Cut paper
     */
    fun cutPaper() {
        write(PAPER_CUT)
    }

    private fun showToast(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
}
