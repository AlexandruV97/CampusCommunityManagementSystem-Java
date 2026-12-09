package verification

import model.EventStatus
import model.ReservationStatus
import repository.SeedData
import service.AdminService
import service.EventService
import service.EventService.SearchField
import service.ReservationService

object CampusServicesCheck {
    @JvmStatic
    fun main(args: Array<String>) {
        seedAndSearch()
        reservationAndEventLifecycle()
        println("Campus service checks passed.")
    }

    private fun seedAndSearch() {
        val repository = SeedData.createRepository()
        val events = EventService(repository)
        val admin = AdminService(repository)

        check(repository.students.size == 6)
        check(repository.reservations.size == 14)
        check(events.getAllEvents().map(repository::remainingCapacity) == listOf(4, 0, 5, 3, 5, 5))
        check(events.getAllEvents().map { it.displayStatus(repository.remainingCapacity(it)) } ==
            listOf("Upcoming", "Full", "Upcoming", "Completed", "Completed", "Cancelled"))
        check(admin.getEvents(EventStatus.UPCOMING).size == 3)
        check(admin.getEvents(EventStatus.COMPLETED).size == 2)
        check(admin.getEvents(EventStatus.CANCELLED).size == 1)
        check(events.searchEvents(SearchField.TITLE, "python").single().eventId == "E001")
        check(events.searchEvents(SearchField.CATEGORY, "sports").single().eventId == "E002")
        check(events.searchEvents(SearchField.ORGANISER, "Rachel Adams").single().eventId == "E003")
        check(events.searchEvents(SearchField.DATE, "05 Oct 2026").single().eventId == "E004")
        check(events.searchEvents(SearchField.DATE, "2026-10-02").single().eventId == "E005")

    }

    private fun reservationAndEventLifecycle() {
        val repository = SeedData.createRepository()
        val events = EventService(repository)
        val admin = AdminService(repository)
        val reservations = ReservationService(repository)
        val football = admin.getEvent("E002")
        val workshop = admin.getEvent("E001")

        expectRejected("full") { reservations.makeReservation("S003", "E002") }
        expectRejected("already") { reservations.makeReservation("s001", "e001") }
        expectRejected("closed") { reservations.makeReservation("S002", "E004") }
        expectRejected("closed") { reservations.makeReservation("S001", "E006") }
        expectRejected("Student not found") { reservations.makeReservation("S999", "E001") }
        expectRejected("own reservations") { reservations.cancelReservation("S002", "R001") }
        expectRejected("Only active") { reservations.cancelReservation("S001", "R009") }
        expectRejected("Only active") { reservations.cancelReservation("S002", "R013") }
        expectRejected("occupied places") {
            admin.modifyEvent("E002", football.details.copy(title = "Rejected", maximumCapacity = 3))
        }
        check(football.details.title == "Five-a-Side Football")

        reservations.cancelReservation("S001", "R004")
        check(repository.remainingCapacity(football) == 1)
        val rebooking = reservations.makeReservation("S001", "E002")
        check(rebooking.reservationId == "R015")
        check(football.displayStatus(repository.remainingCapacity(football)) == "Full")
        check(reservations.viewReservations("S001").any {
            it.reservationId == "R004" && it.status == ReservationStatus.USER_CANCELLED
        })

        expectRejected("Only upcoming") { admin.cancelEvent("E004") }
        val event = admin.addEvent(workshop.details.copy(title = "Kotlin Club"))
        check(event.eventId == "E007")
        check(events.searchEvents(SearchField.TITLE, "Kotlin").single() === event)
        val reservation = reservations.makeReservation("S003", "E007")
        check(reservation.reservationId == "R016")
        admin.modifyEvent("E007", event.details.copy(location = "Room 2", maximumCapacity = 1))
        check(reservation.event.details.location == "Room 2")
        check(event.displayStatus(repository.remainingCapacity(event)) == "Full")

        check(admin.cancelEvent("E001") == 2)
        check(workshop.status == EventStatus.CANCELLED)
        check(repository.remainingCapacity(workshop) == 6)
        check(repository.findReservation("R001")?.status == ReservationStatus.EVENT_CANCELLED)
        check(repository.findReservation("R002")?.status == ReservationStatus.EVENT_CANCELLED)
        check(repository.findReservation("R003")?.status == ReservationStatus.USER_CANCELLED)
        expectRejected("closed") { reservations.makeReservation("S003", "E001") }
        check(SeedData.createRepository().reservations.size == 14)
    }

    private fun expectRejected(reason: String, operation: () -> Unit) {
        val error = runCatching(operation).exceptionOrNull()
        check(error is IllegalArgumentException && error.message.orEmpty().contains(reason)) {
            "Expected a rejection mentioning '$reason', got $error."
        }
    }
}
