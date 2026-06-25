package com.hotel.reservation.model;

/**
 * Standard room subclass — entry-level accommodation with essential amenities.
 */
public class StandardRoom extends Room {

    private static final double STANDARD_RATE = 3999.00;

    public StandardRoom(int roomNumber, boolean available) {
        super(roomNumber, available);
    }

    @Override
    public RoomType getRoomType() {
        return RoomType.STANDARD;
    }

    @Override
    public double getPricePerNight() {
        return STANDARD_RATE;
    }

    @Override
    public String getAmenities() {
        return "Queen bed, Wi-Fi, flat-screen TV, ensuite bathroom";
    }
}
