package ui

import model.Student
import service.EventService
import service.EventService.SearchField
import service.ReservationService
import util.ConsoleInput
import util.EventPrinter

class StudentMenu(
    private val eventService: EventService,
    private val reservationService: ReservationService,
    private val printer: EventPrinter
) {
    fun show(student: Student) {
        while (true) {
            println("\nSTUDENT MENU")
            println("Welcome, ${student.fullName}")
            println("1. View and Search Community Events")
            println("2. Make Event Reservation")
            println("3. View and Cancel Reservations")
            println("0. Return")

            val choice = ConsoleInput.choice()
            if (choice == 0) return
            ConsoleInput.runAction {
                when (choice) {
                    1 -> viewAndSearchEvents()
                    2 -> makeReservation(student)
                    3 -> manageReservations(student)
                    else -> println("Invalid option.")
                }
            }
        }
    }

    private fun viewAndSearchEvents() {
        println("\n1. View All Events")
        println("2. Search by Title")
        println("3. Search by Category")
        println("4. Search by Organiser")
        println("5. Search by Date")
        println("0. Return")

        val choice = ConsoleInput.choice()
        val events = when (choice) {
            1 -> eventService.getAllEvents()
            2, 3, 4, 5 -> {
                val field = SearchField.entries[choice - 2]
                val prompt = if (field == SearchField.DATE) "Date (YYYY-MM-DD or DD MMM YYYY): " else "Search term: "
                eventService.searchEvents(field, ConsoleInput.text(prompt))
            }
            0 -> return
            else -> {
                println("Invalid option.")
                return
            }
        }
        if (!printer.printEventList(events)) return

        val eventId = ConsoleInput.optional("Event ID for details, or Enter to return: ")
        if (eventId.isEmpty()) return

        val event = requireNotNull(events.find { it.eventId.equals(eventId, ignoreCase = true) }) {
            "Event not found in the results."
        }
        printer.printEvent(event)
    }

    private fun makeReservation(student: Student) {
        if (!printer.printEventList(eventService.getAllEvents())) return
        val eventId = ConsoleInput.optional("Event ID to reserve, or Enter to return: ")
        if (eventId.isEmpty()) return

        val reservation = reservationService.makeReservation(student.studentId, eventId)
        printer.printConfirmation(reservation)
    }

    private fun manageReservations(student: Student) {
        val reservations = reservationService.viewReservations(student.studentId)
        if (reservations.isEmpty()) {
            println("No reservations found.")
            return
        }

        println("\nMY RESERVATION HISTORY")
        reservations.forEach(printer::printReservation)
        val id = ConsoleInput.optional("\nReservation ID to cancel, or Enter to return: ")
        if (id.isEmpty() || !ConsoleInput.confirm("Confirm reservation cancellation?")) return

        val reservation = reservationService.cancelReservation(student.studentId, id)
        println("Reservation ${reservation.reservationId} cancelled.")
        printer.printEvent(reservation.event)
    }
}
