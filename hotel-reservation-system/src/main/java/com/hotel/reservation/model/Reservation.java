package com.hotel.reservation.model;

import com.hotel.reservation.util.CurrencyUtils;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Immutable reservation record linking a guest to a room and stay dates.
 */
public class Reservation {

    private final String reservationId;
    private final String guestName;
    private final int roomNumber;
    private final RoomType roomType;
    private final LocalDate checkInDate;
    private final LocalDate checkOutDate;
    private final double totalCost;
    private ReservationStatus status;

    public Reservation(
            String reservationId,
            String guestName,
            int roomNumber,
            RoomType roomType,
            LocalDate checkInDate,
            LocalDate checkOutDate,
            double totalCost,
            ReservationStatus status) {
        if (reservationId == null || reservationId.trim().isEmpty()) {
            throw new IllegalArgumentException("Reservation ID is required.");
        }
        if (guestName == null || guestName.trim().isEmpty()) {
            throw new IllegalArgumentException("Guest name is required.");
        }
        if (checkInDate == null || checkOutDate == null) {
            throw new IllegalArgumentException("Check-in and check-out dates are required.");
        }
        if (!checkOutDate.isAfter(checkInDate)) {
            throw new IllegalArgumentException("Check-out date must be after check-in date.");
        }
        if (totalCost < 0) {
            throw new IllegalArgumentException("Total cost cannot be negative.");
        }
        if (status == null) {
            throw new IllegalArgumentException("Reservation status is required.");
        }

        this.reservationId = reservationId.trim();
        this.guestName = guestName.trim();
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.totalCost = totalCost;
        this.status = status;
    }

    public String getReservationId() {
        return reservationId;
    }

    public String getGuestName() {
        return guestName;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public RoomType getRoomType() {
        return roomType;
    }

    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    public LocalDate getCheckOutDate() {
        return checkOutDate;
    }

    public long getNumberOfNights() {
        return ChronoUnit.DAYS.between(checkInDate, checkOutDate);
    }

    public double getTotalCost() {
        return totalCost;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void cancel() {
        this.status = ReservationStatus.CANCELLED;
    }

    public boolean isConfirmed() {
        return status == ReservationStatus.CONFIRMED;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }
        Reservation that = (Reservation) object;
        return Objects.equals(reservationId, that.reservationId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(reservationId);
    }

    @Override
    public String toString() {
        return String.format(
                "%s | Guest: %s | Room #%d (%s) | %s to %s | %d night(s) | %s | %s",
                reservationId,
                guestName,
                roomNumber,
                roomType.getDisplayName(),
                checkInDate,
                checkOutDate,
                getNumberOfNights(),
                CurrencyUtils.format(totalCost),
                status.getDisplayName()
        );
    }
}
