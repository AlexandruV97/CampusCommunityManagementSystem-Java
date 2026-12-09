package util

import model.CommunityEvent
import model.Reservation
import repository.CampusRepository
import java.time.format.DateTimeFormatter
import java.util.Locale

class EventPrinter(private val repository: CampusRepository) {
    private val dateFormat = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.UK)
    private val timeFormat = DateTimeFormatter.ofPattern("HH:mm")

    fun printEvent(event: CommunityEvent) {
        val details = event.details
        val remaining = repository.remainingCapacity(event)
        println("\nEvent ID: ${event.eventId}")
        println("Title: ${details.title}")
        println("Category: ${details.category}")
        println("Organiser: ${details.organiser.name}")
        println("Date: ${details.date.format(dateFormat)}")
        println("Time: ${details.time.format(timeFormat)}")
        println("Location: ${details.location}")
        println("Maximum capacity: ${details.maximumCapacity}")
        println("Reservations: ${details.maximumCapacity - remaining}")
        println("Remaining capacity: $remaining")
        println("Status: ${event.displayStatus(remaining)}")
    }

    fun printEventList(events: List<CommunityEvent>): Boolean {
        if (events.isEmpty()) {
            println("No matching events found.")
            return false
        }

        events.forEach { event ->
            val details = event.details
            val status = event.displayStatus(repository.remainingCapacity(event))
            println("${event.eventId} | ${details.title} | ${details.date.format(dateFormat)} | $status")
        }
        return true
    }

    fun printConfirmation(reservation: Reservation) {
        val details = reservation.event.details
        println("******************************")
        println("CAMPUS COMMUNITY")
        println("EVENT RESERVATION")
        println("Student: ${reservation.student.fullName}")
        println("Student ID: ${reservation.student.studentId}")
        println("Event: ${details.title}")
        println("Category: ${details.category}")
        println("Date: ${details.date.format(dateFormat)}")
        println("Time: ${details.time.format(timeFormat)}")
        println("Location: ${details.location}")
        println("Reservation ID: ${reservation.reservationId}")
        println("******************************")
    }

    fun printReservation(reservation: Reservation) {
        val event = reservation.event
        val details = event.details
        println("\nReservation ID: ${reservation.reservationId}")
        println("Event: ${event.details.title} (${event.eventId})")
        println("Date: ${details.date.format(dateFormat)}")
        println("Time: ${details.time.format(timeFormat)}")
        println("Location: ${details.location}")
        println("Status: ${reservation.status.label}")
    }
}
