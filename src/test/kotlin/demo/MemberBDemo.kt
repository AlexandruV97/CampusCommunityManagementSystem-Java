package demo

import repository.SeedData
import service.AdminService
import ui.AdminMenu
import util.ConsoleInput
import util.EventPrinter

object MemberBDemo {
    @JvmStatic
    fun main(args: Array<String>) {
        val repository = SeedData.createRepository()
        val menu = AdminMenu(AdminService(repository), EventPrinter(repository))
        ConsoleInput.runSession {
            println("MEMBER B DEMO | Tasks 4–6")
            menu.show()
        }
    }
}
