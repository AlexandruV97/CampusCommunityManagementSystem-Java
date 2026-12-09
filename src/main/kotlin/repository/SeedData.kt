package repository

import model.Administrator
import model.CommunityEvent
import model.EventStatus
import model.EventStatus.CANCELLED
import model.EventStatus.UPCOMING
import model.Organiser
import model.Reservation
import model.ReservationStatus
import model.ReservationStatus.ACTIVE
import model.ReservationStatus.COMPLETED
import model.ReservationStatus.EVENT_CANCELLED
import model.ReservationStatus.USER_CANCELLED
import model.Student
import java.time.LocalDate
import java.time.LocalTime

object SeedData {
    fun createRepository(): CampusRepository = CampusRepository().apply {
        seedStudents()
        addAdministrator(Administrator("admin", "Admin123"))
        seedEvents()
        seedReservations()
    }

    private fun CampusRepository.seedStudents() {
        val password = "Student123"
        addStudent(Student("S001", "Aisha Khan", "Computing", "aisha.khan@student.ac.uk", "aisha", password))
        addStudent(Student("S002", "Daniel Green", "Business Management", "daniel.green@student.ac.uk", "daniel", password))
        addStudent(Student("S003", "Maya Patel", "Cyber Security", "maya.patel@student.ac.uk", "maya", password))
        addStudent(Student("S004", "Omar Hassan", "Software Engineering", "omar.hassan@student.ac.uk", "omar", password))
        addStudent(Student("S005", "Emily Carter", "Psychology", "emily.carter@student.ac.uk", "emily", password))
        addStudent(Student("S006", "Lucas Martin", "Digital Marketing", "lucas.martin@student.ac.uk", "lucas", password))
    }

    private fun CampusRepository.seedEvents() {
        // The assessment supplies the starting status independently of the computer date.
        fun event(
            id: String, title: String, category: String, organiser: String,
            date: String, time: String, location: String, capacity: Int, status: EventStatus
        ) {
            val details = CommunityEvent.Details(
                title, category, Organiser(organiser), LocalDate.parse(date),
                LocalTime.parse(time), location, capacity
            )
            addEvent(CommunityEvent(id, details, status))
        }

        event("E001", "Python Coding Workshop", "Academic", "Helen Moore", "2026-10-14", "14:00", "Computing Lab B12", 6, UPCOMING)
        event("E002", "Five-a-Side Football", "Sports", "Alex Turner", "2026-10-16", "17:00", "Sports Hall", 4, UPCOMING)
        event("E003", "Careers in Technology", "Careers", "Rachel Adams", "2026-10-20", "13:00", "Lecture Hall 2", 6, UPCOMING)
        event("E004", "Student Wellbeing Workshop", "Wellbeing", "Sarah Lewis", "2026-10-05", "11:00", "Room C05", 5, EventStatus.COMPLETED)
        event("E005", "Community Volunteering Day", "Volunteering", "James Wilson", "2026-10-02", "09:00", "Community Hub", 6, EventStatus.COMPLETED)
        event("E006", "International Students Social", "Social", "Maria Costa", "2026-10-18", "18:00", "Student Union", 5, CANCELLED)
    }

    private fun CampusRepository.seedReservations() {
        fun reservation(id: String, studentId: String, eventId: String, status: ReservationStatus) {
            val student = checkNotNull(findStudent(studentId))
            val event = checkNotNull(findEvent(eventId))
            addReservation(Reservation(id, student, event, status))
        }

        reservation("R001", "S001", "E001", ACTIVE)
        reservation("R002", "S002", "E001", ACTIVE)
        reservation("R003", "S003", "E001", USER_CANCELLED)
        reservation("R004", "S001", "E002", ACTIVE)
        reservation("R005", "S002", "E002", ACTIVE)
        reservation("R006", "S004", "E002", ACTIVE)
        reservation("R007", "S005", "E002", ACTIVE)
        reservation("R008", "S006", "E003", ACTIVE)
        reservation("R009", "S001", "E004", COMPLETED)
        reservation("R010", "S003", "E004", COMPLETED)
        reservation("R011", "S004", "E005", COMPLETED)
        reservation("R012", "S005", "E005", USER_CANCELLED)
        reservation("R013", "S002", "E006", EVENT_CANCELLED)
        reservation("R014", "S006", "E006", EVENT_CANCELLED)
    }
}
