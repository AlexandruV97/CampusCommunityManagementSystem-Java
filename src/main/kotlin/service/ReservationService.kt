package service

import model.EventStatus
import model.Reservation
import model.ReservationStatus
import model.Student
import repository.CampusRepository

class ReservationService(private val repository: CampusRepository) {
    fun makeReservation(studentId: String, eventId: String): Reservation {
        val student = findStudent(studentId)
        val event = requireNotNull(repository.findEvent(eventId)) { "Event not found." }
        require(event.status == EventStatus.UPCOMING) { "This event is closed for reservations." }
        require(repository.reservationsForEvent(event).none {
            it.student === student && it.status == ReservationStatus.ACTIVE
        }) { "You already have an active reservation for this event." }
        require(repository.remainingCapacity(event) > 0) { "This event is full." }

        val reservation = Reservation(repository.nextReservationId(), student, event, ReservationStatus.ACTIVE)
        repository.addReservation(reservation)
        return reservation
    }

    fun viewReservations(studentId: String): List<Reservation> =
        repository.reservationsForStudent(findStudent(studentId))

    fun cancelReservation(studentId: String, reservationId: String): Reservation {
        val student = findStudent(studentId)
        val reservation = requireNotNull(repository.findReservation(reservationId)) {
            "Reservation not found."
        }
        require(reservation.student === student) { "You can only cancel your own reservations." }
        reservation.cancelByStudent()
        return reservation
    }

    private fun findStudent(studentId: String): Student =
        requireNotNull(repository.findStudent(studentId)) { "Student not found." }
}
