package com.example.indogo.printer

import android.content.Context
import com.example.indogo.Flight
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Ticket Printer - Handles printing flight tickets
 */
class TicketPrinter(context: Context) {

    private val printer = EscPosPrinter(context)

    /**
     * Initialize printer and connect
     */
    fun connect(): Boolean {
        if (!printer.initBluetooth()) {
            return false
        }
        return printer.connectToGainshaPrinter()
    }

    /**
     * Disconnect from printer
     */
    fun disconnect() {
        printer.disconnect()
    }

    /**
     * Check if printer is connected
     */
    fun isConnected(): Boolean {
        return printer.isConnected()
    }

    /**
     * Print flight ticket
     */
    fun printTicket(
        flight: Flight,
        passengerName: String = "Shreya Kumar",
        flightType: String = "Economy",
        boardingTime: String = "08:15 AM",
        gate: String = "A5",
        terminal: String = "T2",
        seatNumber: String = "A5"
    ): Boolean {
        if (!isConnected()) {
            return false
        }

        try {
            // Print header
            printer.setAlignment(EscPosPrinter.ALIGN_CENTER)
            printer.setTextSize(EscPosPrinter.TEXT_LARGE)
            printer.setBold(true)
            printer.printText("IndiGo")
            printer.printNewLine()
            printer.setBold(false)

            printer.setTextSize(EscPosPrinter.TEXT_NORMAL)
            printer.printText("E-Ticket")
            printer.printNewLine()
            printer.printLine("=", 32)

            // Date
            val currentDate = SimpleDateFormat("dd MMMM yyyy", Locale.ENGLISH).format(Date())
            printer.setAlignment(EscPosPrinter.ALIGN_CENTER)
            printer.setBold(true)
            printer.printText(currentDate)
            printer.printNewLine()
            printer.setBold(false)
            printer.printNewLine()

            // Flight route
            printer.setAlignment(EscPosPrinter.ALIGN_CENTER)
            printer.setTextSize(EscPosPrinter.TEXT_DOUBLE)
            printer.setBold(true)
            printer.printText("${flight.departureCode} -> ${flight.arrivalCode}")
            printer.printNewLine()
            printer.setTextSize(EscPosPrinter.TEXT_NORMAL)
            printer.setBold(false)

            printer.setAlignment(EscPosPrinter.ALIGN_LEFT)
            printer.printText("${getAirportName(flight.departureCode)}")
            printer.printNewLine()
            printer.printText("${getAirportName(flight.arrivalCode)}")
            printer.printNewLine()
            printer.printNewLine()

            // Flight duration
            printer.setAlignment(EscPosPrinter.ALIGN_CENTER)
            printer.printText("Duration: ${flight.duration}")
            printer.printNewLine()
            printer.printLine("-", 32)

            // Passenger information
            printer.setAlignment(EscPosPrinter.ALIGN_LEFT)
            printer.setBold(true)
            printer.printText("PASSENGER INFORMATION")
            printer.printNewLine()
            printer.setBold(false)
            printer.printLine("-", 32)

            printer.printText("Name: $passengerName")
            printer.printNewLine()
            printer.printText("Flight Type: $flightType")
            printer.printNewLine()
            printer.printText("Flight Code: ${generateFlightCode(flight.airlineName)}")
            printer.printNewLine()
            printer.printLine("-", 32)

            // Boarding details
            printer.setBold(true)
            printer.printText("BOARDING DETAILS")
            printer.printNewLine()
            printer.setBold(false)
            printer.printLine("-", 32)

            printer.printText("Boarding Time: $boardingTime")
            printer.printNewLine()
            printer.printText("Gate: $gate")
            printer.printNewLine()
            printer.printText("Terminal: $terminal")
            printer.printNewLine()
            printer.printText("Seat: $seatNumber")
            printer.printNewLine()
            printer.printLine("-", 32)

            // Flight times
            printer.setBold(true)
            printer.printText("FLIGHT TIMES")
            printer.printNewLine()
            printer.setBold(false)
            printer.printLine("-", 32)

            printer.printText("Departure: ${flight.departureTime}")
            printer.printNewLine()
            printer.printText("Arrival: ${flight.arrivalTime}")
            printer.printNewLine()
            printer.printLine("-", 32)

            // Price
            printer.setAlignment(EscPosPrinter.ALIGN_CENTER)
            printer.setTextSize(EscPosPrinter.TEXT_DOUBLE_HEIGHT)
            printer.setBold(true)
            printer.printText("Total: ${flight.price} INR")
            printer.printNewLine()
            printer.setTextSize(EscPosPrinter.TEXT_NORMAL)
            printer.setBold(false)
            printer.printLine("=", 32)

            // Promo code if available
            if (flight.promoCode.isNotEmpty()) {
                printer.setAlignment(EscPosPrinter.ALIGN_CENTER)
                printer.printText(flight.promoCode)
                printer.printNewLine()
                printer.printLine("-", 32)
            }

            // Footer
            printer.setAlignment(EscPosPrinter.ALIGN_CENTER)
            printer.printText("Thank you for choosing")
            printer.printNewLine()
            printer.setBold(true)
            printer.printText(flight.airlineName)
            printer.printNewLine()
            printer.setBold(false)
            printer.printNewLine()
            printer.printText("Have a safe flight!")
            printer.printNewLine()

            // Feed and cut
            printer.feedAndCut()

            return true
        } catch (e: Exception) {
            e.printStackTrace()
            return false
        }
    }

    private fun getAirportName(code: String): String {
        return when (code) {
            "DEL" -> "Delhi International Airport"
            "BLR" -> "Bengaluru Airport India"
            "BOM" -> "Mumbai Chhatrapati Shivaji"
            "MAA" -> "Chennai International"
            "CCU" -> "Kolkata Netaji Subhas"
            "HYD" -> "Hyderabad Rajiv Gandhi"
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
}
