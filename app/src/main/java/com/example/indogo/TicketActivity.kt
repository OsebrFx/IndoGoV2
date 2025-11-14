package com.example.indogo

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.indogo.printer.TicketPrinter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.*

class TicketActivity : AppCompatActivity() {

    private lateinit var flight: Flight
    private var ticketPrinter: TicketPrinter? = null
    private val scope = CoroutineScope(Dispatchers.Main + Job())

    companion object {
        private const val BLUETOOTH_PERMISSION_REQUEST = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.flight_ticket_layout)

        // Get flight data from intent
        flight = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra("flight", Flight::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra("flight")
        } ?: run {
            Toast.makeText(this, "Error loading flight data", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Initialize printer
        ticketPrinter = TicketPrinter(this)

        setupUI()
        loadFlightData()
        checkBluetoothPermissions()
    }

    override fun onDestroy() {
        super.onDestroy()
        // Disconnect printer when activity is destroyed
        ticketPrinter?.disconnect()
        scope.cancel()
    }

    private fun setupUI() {
        // Back button
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        // Download/Print button
        findViewById<Button>(R.id.btnDownload).apply {
            text = "Imprimer le Ticket"
            setOnClickListener {
                if (hasBluetoothPermissions()) {
                    printTicket()
                } else {
                    requestBluetoothPermissions()
                }
            }
        }
    }

    /**
     * Check if Bluetooth permissions are granted
     */
    private fun hasBluetoothPermissions(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.BLUETOOTH_SCAN
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.BLUETOOTH
            ) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.BLUETOOTH_ADMIN
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    /**
     * Check and request Bluetooth permissions
     */
    private fun checkBluetoothPermissions() {
        if (!hasBluetoothPermissions()) {
            requestBluetoothPermissions()
        }
    }

    /**
     * Request Bluetooth permissions
     */
    private fun requestBluetoothPermissions() {
        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_SCAN
            )
        } else {
            arrayOf(
                Manifest.permission.BLUETOOTH,
                Manifest.permission.BLUETOOTH_ADMIN
            )
        }

        ActivityCompat.requestPermissions(
            this,
            permissions,
            BLUETOOTH_PERMISSION_REQUEST
        )
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == BLUETOOTH_PERMISSION_REQUEST) {
            if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                Toast.makeText(this, "Permissions Bluetooth accordées", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(
                    this,
                    "Permissions Bluetooth requises pour l'impression",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    /**
     * Print ticket using ESC/POS printer
     */
    private fun printTicket() {
        scope.launch {
            try {
                // Show loading dialog
                val dialog = AlertDialog.Builder(this@TicketActivity)
                    .setTitle("Impression en cours")
                    .setMessage("Connexion à l'imprimante Gainsha GA-E200I...")
                    .setCancelable(false)
                    .create()
                dialog.show()

                // Connect and print in background
                val result = withContext(Dispatchers.IO) {
                    try {
                        // Connect to printer
                        if (!ticketPrinter!!.isConnected()) {
                            if (!ticketPrinter!!.connect()) {
                                return@withContext false
                            }
                        }

                        // Print ticket
                        ticketPrinter!!.printTicket(
                            flight = flight,
                            passengerName = findViewById<TextView>(R.id.tvPassengerName).text.toString(),
                            flightType = findViewById<TextView>(R.id.tvFlightType).text.toString(),
                            boardingTime = findViewById<TextView>(R.id.tvBoardingTime).text.toString(),
                            gate = findViewById<TextView>(R.id.tvGate).text.toString(),
                            terminal = findViewById<TextView>(R.id.tvTerminal).text.toString(),
                            seatNumber = findViewById<TextView>(R.id.tvSeatNumber).text.toString()
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                        false
                    }
                }

                // Dismiss dialog
                dialog.dismiss()

                // Show result
                if (result) {
                    Toast.makeText(
                        this@TicketActivity,
                        "Ticket imprimé avec succès!",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    AlertDialog.Builder(this@TicketActivity)
                        .setTitle("Erreur d'impression")
                        .setMessage("Impossible d'imprimer le ticket. Vérifiez que:\n" +
                                "1. L'imprimante Gainsha GA-E200I est allumée\n" +
                                "2. Le Bluetooth est activé\n" +
                                "3. L'imprimante est appariée avec cet appareil")
                        .setPositiveButton("OK", null)
                        .show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(
                    this@TicketActivity,
                    "Erreur: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun loadFlightData() {
        // Set current date
        val currentDate = SimpleDateFormat("dd MMMM yyyy", Locale.ENGLISH).format(Date())
        findViewById<TextView>(R.id.tvDate).text = currentDate

        // Update flight route
        updateFlightRoute()

        // Update passenger details
        updatePassengerDetails()

        // Update boarding details
        updateBoardingDetails()
    }

    private fun updateFlightRoute() {
        // Find departure layout and update
        val departureLayout = findViewById<android.widget.LinearLayout>(R.id.layoutDeparture)
        (departureLayout.getChildAt(0) as? TextView)?.text = flight.departureCode
        (departureLayout.getChildAt(1) as? TextView)?.text = getAirportName(flight.departureCode)

        // Find flight info layout and update duration
        val flightInfoLayout = findViewById<android.widget.LinearLayout>(R.id.layoutFlightInfo)
        for (i in 0 until flightInfoLayout.childCount) {
            val child = flightInfoLayout.getChildAt(i)
            if (child is TextView && child.text.contains("h")) {
                child.text = flight.duration
                break
            }
        }

        // Find arrival layout (it's the last LinearLayout in the RelativeLayout)
        val relativeLayout = departureLayout.parent as? android.widget.RelativeLayout
        relativeLayout?.let { parent ->
            for (i in 0 until parent.childCount) {
                val child = parent.getChildAt(i)
                if (child is android.widget.LinearLayout &&
                    child.id != R.id.layoutDeparture &&
                    child.id != R.id.layoutFlightInfo) {
                    (child.getChildAt(0) as? TextView)?.text = flight.arrivalCode
                    (child.getChildAt(1) as? TextView)?.text = getAirportName(flight.arrivalCode)
                    break
                }
            }
        }
    }

    private fun updatePassengerDetails() {
        findViewById<TextView>(R.id.tvPassengerName).text = "Shreya Kumar"
        findViewById<TextView>(R.id.tvFlightType).text = "Economy"
        findViewById<TextView>(R.id.tvFlightCode).text = generateFlightCode(flight.airlineName)
    }

    private fun updateBoardingDetails() {
        findViewById<TextView>(R.id.tvBoardingTime).text =
            calculateBoardingTime(flight.departureTime)
        findViewById<TextView>(R.id.tvGate).text = "A5"
        findViewById<TextView>(R.id.tvTerminal).text = "T2"
        findViewById<TextView>(R.id.tvSeatNumber).text = "A5"
    }

    private fun getAirportName(code: String): String {
        return when (code) {
            "DEL" -> "Delhi International Airport"
            "BLR" -> "Bengaluru Airport India"
            "BOM" -> "Mumbai Chhatrapati Shivaji Airport"
            "MAA" -> "Chennai International Airport"
            "CCU" -> "Kolkata Netaji Subhas Airport"
            "HYD" -> "Hyderabad Rajiv Gandhi Airport"
            else -> "$code Airport"
        }
    }

    private fun generateFlightCode(airlineName: String): String {
        val airlineCode = when (airlineName.lowercase()) {
            "indigo" -> "IG"
            "air india" -> "AI"
            "spicejet" -> "SG"
            "vistara" -> "UK"
            "goair" -> "G8"
            else -> "XX"
        }
        val flightNumber = (1000..9999).random()
        return "$airlineCode-$flightNumber"
    }

    private fun calculateBoardingTime(departureTime: String): String {
        return try {
            val parts = departureTime.split(":")
            if (parts.size == 2) {
                var hour = parts[0].toInt()
                var minute = parts[1].toInt()

                // Boarding time is 45 minutes before departure
                minute -= 45
                if (minute < 0) {
                    minute += 60
                    hour -= 1
                }
                if (hour < 0) hour += 24

                val amPm = if (hour < 12) "AM" else "PM"
                val displayHour = when {
                    hour > 12 -> hour - 12
                    hour == 0 -> 12
                    else -> hour
                }

                String.format("%02d:%02d %s", displayHour, minute, amPm)
            } else {
                "08:15 AM"
            }
        } catch (e: Exception) {
            "08:15 AM"
        }
    }
}