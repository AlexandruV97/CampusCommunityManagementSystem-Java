import repository.SeedData
import service.AdminService
import service.EventService
import service.ReservationService
import ui.AdminMenu
import ui.CampusApplication
import ui.StudentMenu
import util.ConsoleInput
import util.EventPrinter

fun main() {
    val repository = SeedData.createRepository()
    val printer = EventPrinter(repository)
    val application = CampusApplication(
        repository,
        StudentMenu(EventService(repository), ReservationService(repository), printer),
        AdminMenu(AdminService(repository), printer)
    )
    ConsoleInput.runSession(application::start)
}
