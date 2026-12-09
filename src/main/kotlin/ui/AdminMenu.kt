package ui

import model.CommunityEvent
import model.EventStatus
import model.Organiser
import service.AdminService
import util.ConsoleInput
import util.EventPrinter

class AdminMenu(
    private val adminService: AdminService,
    private val printer: EventPrinter
) {
    fun show() {
        while (true) {
            println("\nADMINISTRATOR MENU")
            println("1. View Community Events")
            println("2. Add and Modify Community Events")
            println("3. Cancel Community Event")
            println("0. Return")

            val choice = ConsoleInput.choice()
            if (choice == 0) return
            ConsoleInput.runAction {
                when (choice) {
                    1 -> viewEvents()
                    2 -> manageEvents()
                    3 -> cancelEvent()
                    else -> println("Invalid option.")
                }
            }
        }
    }

    private fun viewEvents() {
        println("\n1. All Events")
        println("2. Upcoming Events")
        println("3. Completed Events")
        println("4. Cancelled Events")
        println("0. Return")

        val choice = ConsoleInput.choice()
        val status = when (choice) {
            1 -> null
            2 -> EventStatus.UPCOMING
            3 -> EventStatus.COMPLETED
            4 -> EventStatus.CANCELLED
            0 -> return
            else -> {
                println("Invalid option.")
                return
            }
        }
        val events = adminService.getEvents(status)
        if (events.isEmpty()) println("No matching events found.")
        events.forEach(printer::printEvent)
    }

    private fun manageEvents() {
        println("\n1. Add New Event")
        println("2. Modify Existing Event")
        println("0. Return")
        when (ConsoleInput.choice()) {
            1 -> {
                val event = adminService.addEvent(readDetails())
                println("Event ${event.eventId} created.")
                printer.printEvent(event)
            }
            2 -> modifyEvent()
            0 -> return
            else -> println("Invalid option.")
        }
    }

    private fun modifyEvent() {
        if (!printer.printEventList(adminService.getEvents())) return
        val id = ConsoleInput.optional("Event ID to modify, or Enter to return: ")
        if (id.isEmpty()) return

        val event = adminService.getEvent(id)
        println("Press Enter to keep the value in brackets.")
        val updated = adminService.modifyEvent(event.eventId, readDetails(event.details))
        println("Event ${updated.eventId} updated.")
        printer.printEvent(updated)
    }

    private fun readDetails(current: CommunityEvent.Details? = null): CommunityEvent.Details {
        fun prompt(label: String, value: Any?): String =
            if (value == null) "$label: " else "$label [$value]: "

        val title = ConsoleInput.text(prompt("Title", current?.title), current?.title)
        val category = ConsoleInput.text(prompt("Category", current?.category), current?.category)
        val organiser = ConsoleInput.text(prompt("Organiser", current?.organiser?.name), current?.organiser?.name)
        val date = ConsoleInput.date(prompt("Date (YYYY-MM-DD)", current?.date), current?.date)
        val time = ConsoleInput.time(prompt("Time (HH:mm)", current?.time), current?.time)
        val location = ConsoleInput.text(prompt("Location", current?.location), current?.location)
        val capacity = ConsoleInput.positiveNumber(prompt("Maximum capacity", current?.maximumCapacity), current?.maximumCapacity)
        return CommunityEvent.Details(title, category, Organiser(organiser), date, time, location, capacity)
    }

    private fun cancelEvent() {
        if (!printer.printEventList(adminService.getEvents(EventStatus.UPCOMING))) return
        val id = ConsoleInput.optional("Event ID to cancel, or Enter to return: ")
        if (id.isEmpty()) return

        val event = adminService.getEvent(id)
        if (!ConsoleInput.confirm("Cancel ${event.details.title}?")) return
        val affected = adminService.cancelEvent(event.eventId)
        println("Event ${event.eventId} cancelled. Affected reservations: $affected.")
    }

}
