package model

class Reservation(
    val reservationId: String,
    val student: Student,
    val event: CommunityEvent,
    status: ReservationStatus
) {
    var status: ReservationStatus = status
        private set

    internal fun cancelByStudent() {
        require(status == ReservationStatus.ACTIVE && event.status == EventStatus.UPCOMING) {
            "Only active reservations for upcoming events can be cancelled."
        }
        status = ReservationStatus.USER_CANCELLED
    }

    internal fun cancelByEvent() {
        check(status == ReservationStatus.ACTIVE && event.status == EventStatus.CANCELLED)
        status = ReservationStatus.EVENT_CANCELLED
    }
}
