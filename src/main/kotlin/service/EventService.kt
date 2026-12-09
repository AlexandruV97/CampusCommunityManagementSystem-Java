package service

import model.CommunityEvent
import repository.CampusRepository
import java.time.format.DateTimeFormatter
import java.util.Locale

class EventService(private val repository: CampusRepository) {
    enum class SearchField {
        TITLE, CATEGORY, ORGANISER, DATE
    }

    private val displayDate = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.UK)

    fun getAllEvents(): List<CommunityEvent> = repository.events

    fun searchEvents(field: SearchField, query: String): List<CommunityEvent> {
        val keyword = query.trim()
        require(keyword.isNotEmpty()) { "Enter a search term." }

        return repository.events.filter { event ->
            val details = event.details
            when (field) {
                SearchField.TITLE -> details.title.contains(keyword, ignoreCase = true)
                SearchField.CATEGORY -> details.category.contains(keyword, ignoreCase = true)
                SearchField.ORGANISER -> details.organiser.name.contains(keyword, ignoreCase = true)
                SearchField.DATE -> details.date.toString().contains(keyword) ||
                    details.date.format(displayDate).contains(keyword, ignoreCase = true)
            }
        }
    }
}
