package model

enum class ReservationStatus(val label: String) {
    ACTIVE("Active"),
    USER_CANCELLED("User Cancelled"),
    COMPLETED("Completed"),
    EVENT_CANCELLED("Event Cancelled")
}
