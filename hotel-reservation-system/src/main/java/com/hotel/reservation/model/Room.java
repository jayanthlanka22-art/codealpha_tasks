package com.hotel.reservation.model;

import com.hotel.reservation.util.CurrencyUtils;

/**
 * Abstract base class for all hotel room categories.
 * Subclasses (Standard, Deluxe, Suite) specialize pricing and amenities
 * while sharing common inventory behavior.
 */
public abstract class Room {

    private final int roomNumber;
    private boolean available;

    protected Room(int roomNumber, boolean available) {
        if (roomNumber <= 0) {
            throw new IllegalArgumentException("Room number must be a positive integer.");
        }
        this.roomNumber = roomNumber;
        this.available = available;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public boolean isAvailable() {
        return available;
    }

    /**
     * Each concrete room subclass declares its category.
     */
    public abstract RoomType getRoomType();

    /**
     * Nightly rate is defined by the specific room subclass.
     */
    public abstract double getPricePerNight();

    /**
     * Human-readable list of amenities for display and receipts.
     */
    public abstract String getAmenities();

    /**
     * Marks the room as occupied for an active reservation.
     */
    public void markUnavailable() {
        this.available = false;
    }

    /**
     * Releases the room back to inventory after cancellation or checkout.
     */
    public void markAvailable() {
        this.available = true;
    }

    /**
     * Factory method that builds the correct subclass from persisted type data.
     */
    public static Room createRoom(int roomNumber, RoomType type, boolean available) {
        switch (type) {
            case STANDARD:
                return new StandardRoom(roomNumber, available);
            case DELUXE:
                return new DeluxeRoom(roomNumber, available);
            case SUITE:
                return new SuiteRoom(roomNumber, available);
            default:
                throw new IllegalArgumentException("Unsupported room type: " + type);
        }
    }

    @Override
    public String toString() {
        return String.format(
                "Room #%d | %s | %s/night | %s | %s",
                roomNumber,
                getRoomType().getDisplayName(),
                CurrencyUtils.format(getPricePerNight()),
                getAmenities(),
                available ? "Available" : "Occupied"
        );
    }
}
