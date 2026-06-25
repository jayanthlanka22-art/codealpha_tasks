package com.hotel.reservation.model;

/**
 * Suite subclass — top-tier accommodation with separate living space and luxury services.
 */
public class SuiteRoom extends Room {

    private static final double SUITE_RATE = 12999.00;

    public SuiteRoom(int roomNumber, boolean available) {
        super(roomNumber, available);
    }

    @Override
    public RoomType getRoomType() {
        return RoomType.SUITE;
    }

    @Override
    public double getPricePerNight() {
        return SUITE_RATE;
    }

    @Override
    public String getAmenities() {
        return "Separate living area, king bed, panoramic view, jacuzzi, concierge service, lounge access";
    }
}
