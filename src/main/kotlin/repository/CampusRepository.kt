package repository

import model.Administrator
import model.CommunityEvent
import model.Reservation
import model.ReservationStatus
import model.Student
import model.User

class CampusRepository {
    private val studentList = mutableListOf<Student>()
    private val administratorList = mutableListOf<Administrator>()
    private val eventList = mutableListOf<CommunityEvent>()
    private val reservationList = mutableListOf<Reservation>()

    val students: List<Student> get() = studentList.toList()
    val events: List<CommunityEvent> get() = eventList.toList()
    val reservations: List<Reservation> get() = reservationList.toList()

    internal fun addStudent(student: Student) {
        studentList.add(student)
    }

    internal fun addAdministrator(administrator: Administrator) {
        administratorList.add(administrator)
    }

    internal fun addEvent(event: CommunityEvent) {
        eventList.add(event)
    }

    internal fun addReservation(reservation: Reservation) {
        reservationList.add(reservation)
    }

    fun findStudent(id: String): Student? =
        studentList.find { it.studentId.equals(id.trim(), ignoreCase = true) }

    fun findUser(username: String): User? {
        val name = username.trim()
        return administratorList.find { it.username.equals(name, ignoreCase = true) }
            ?: studentList.find { it.username.equals(name, ignoreCase = true) }
    }

    fun findEvent(id: String): CommunityEvent? =
        eventList.find { it.eventId.equals(id.trim(), ignoreCase = true) }

    fun findReservation(id: String): Reservation? =
        reservationList.find { it.reservationId.equals(id.trim(), ignoreCase = true) }

    fun reservationsForEvent(event: CommunityEvent): List<Reservation> =
        reservationList.filter { it.event === event }

    fun reservationsForStudent(student: Student): List<Reservation> =
        reservationList.filter { it.student === student }

    fun occupiedCapacity(event: CommunityEvent): Int =
        reservationsForEvent(event).count {
            it.status == ReservationStatus.ACTIVE || it.status == ReservationStatus.COMPLETED
        }

    fun remainingCapacity(event: CommunityEvent): Int =
        event.details.maximumCapacity - occupiedCapacity(event)

    internal fun nextEventId(): String = nextId("E", eventList.map { it.eventId })

    internal fun nextReservationId(): String = nextId("R", reservationList.map { it.reservationId })

    private fun nextId(prefix: String, ids: List<String>): String {
        val highest = ids.maxOfOrNull { it.removePrefix(prefix).toInt() } ?: 0
        return prefix + (highest + 1).toString().padStart(3, '0')
    }
}
