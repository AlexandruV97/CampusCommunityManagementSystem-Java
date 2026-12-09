package model

import java.time.LocalDate
import java.time.LocalTime

class CommunityEvent(
    val eventId: String,
    details: Details,
    status: EventStatus = EventStatus.UPCOMING
) {
    data class Details(
        val title: String,
        val category: String,
        val organiser: Organiser,
        val date: LocalDate,
        val time: LocalTime,
        val location: String,
        val maximumCapacity: Int
    ) {
        init {
            require(title.isNotBlank()) { "Event title is required." }
            require(category.isNotBlank()) { "Category is required." }
            require(organiser.name.isNotBlank()) { "Organiser name is required." }
            require(location.isNotBlank()) { "Location is required." }
            require(maximumCapacity > 0) { "Capacity must be a positive integer." }
        }
    }

    var details: Details = details
        private set
    var status: EventStatus = status
        private set

    internal fun updateDetails(details: Details) {
        this.details = details
    }

    internal fun cancel() {
        require(status == EventStatus.UPCOMING) { "Only upcoming events can be cancelled." }
        status = EventStatus.CANCELLED
    }

    fun displayStatus(remainingCapacity: Int): String =
        if (status == EventStatus.UPCOMING && remainingCapacity == 0) "Full" else status.label
}
