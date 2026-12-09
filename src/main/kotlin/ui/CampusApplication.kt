package ui

import repository.CampusRepository
import util.ConsoleInput

class CampusApplication(
    private val repository: CampusRepository,
    private val studentMenu: StudentMenu,
    private val adminMenu: AdminMenu
) {
    fun start() {
        while (true) {
            println("\nCAMPUS COMMUNITY MANAGEMENT SYSTEM")
            println("1. Student")
            println("2. Administrator")
            println("0. Exit")
            when (ConsoleInput.choice()) {
                1 -> selectStudent()
                2 -> adminMenu.show()
                0 -> return
                else -> println("Invalid option.")
            }
        }
    }

    private fun selectStudent() {
        println("\nSELECT STUDENT")
        repository.students.forEach { println("${it.studentId} | ${it.fullName}") }
        while (true) {
            val id = ConsoleInput.optional("Student ID, or Enter to return: ")
            if (id.isEmpty()) return
            val student = repository.findStudent(id)
            if (student == null) {
                println("Student not found. Enter a predefined student ID.")
            } else {
                studentMenu.show(student)
                return
            }
        }
    }
}
