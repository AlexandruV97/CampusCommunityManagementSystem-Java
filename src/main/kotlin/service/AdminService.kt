package service

import model.CommunityEvent
import model.EventStatus
import model.ReservationStatus
import repository.CampusRepository

class AdminService(private val repository: CampusRepository) {
    fun getEvents(status: EventStatus? = null): List<CommunityEvent> =
        repository.events.filter { status == null || it.status == status }

    fun getEvent(eventId: String): CommunityEvent =
        requireNotNull(repository.findEvent(eventId)) { "Event not found." }

    fun addEvent(details: CommunityEvent.Details): CommunityEvent {
        val event = CommunityEvent(repository.nextEventId(), details)
        repository.addEvent(event)
        return event
    }

    fun modifyEvent(eventId: String, details: CommunityEvent.Details): CommunityEvent {
        val event = getEvent(eventId)
        val occupied = repository.occupiedCapacity(event)
        require(details.maximumCapacity >= occupied) {
            "Capacity must be at least the number of occupied places ($occupied)."
        }
        event.updateDetails(details)
        return event
    }

    fun cancelEvent(eventId: String): Int {
        val event = getEvent(eventId)
        val activeReservations = repository.reservationsForEvent(event).filter {
            it.status == ReservationStatus.ACTIVE
        }
        event.cancel()
        activeReservations.forEach { it.cancelByEvent() }
        return activeReservations.size
    }
}
