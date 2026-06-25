package com.hotel.reservation.model;

/**
 * Lifecycle states for a hotel reservation.
 */
public enum ReservationStatus {
    CONFIRMED("Confirmed"),
    CANCELLED("Cancelled");

    private final String displayName;

    ReservationStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static ReservationStatus fromString(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Reservation status cannot be null or empty.");
        }
        String normalized = value.trim().toUpperCase();
        for (ReservationStatus status : values()) {
            if (status.name().equals(normalized) || status.displayName.equalsIgnoreCase(value.trim())) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown reservation status: " + value);
    }
}
