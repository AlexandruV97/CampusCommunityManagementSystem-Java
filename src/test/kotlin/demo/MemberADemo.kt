package demo

import repository.SeedData
import service.EventService
import service.ReservationService
import ui.StudentMenu
import util.ConsoleInput
import util.EventPrinter

object MemberADemo {
    @JvmStatic
    fun main(args: Array<String>) {
        val repository = SeedData.createRepository()
        val menu = StudentMenu(EventService(repository), ReservationService(repository), EventPrinter(repository))

        ConsoleInput.runSession {
            println("MEMBER A DEMO | Tasks 1–3")
            repository.students.forEach { println("${it.studentId} | ${it.fullName}") }
            val id = ConsoleInput.text("Student ID: ")
            val student = repository.findStudent(id)
            if (student == null) println("Student not found.") else menu.show(student)
        }
    }
}
