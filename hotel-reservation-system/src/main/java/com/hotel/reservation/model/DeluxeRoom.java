package com.hotel.reservation.model;

/**
 * Deluxe room subclass — upgraded comfort with premium in-room features.
 */
public class DeluxeRoom extends Room {

    private static final double DELUXE_RATE = 6999.00;

    public DeluxeRoom(int roomNumber, boolean available) {
        super(roomNumber, available);
    }

    @Override
    public RoomType getRoomType() {
        return RoomType.DELUXE;
    }

    @Override
    public double getPricePerNight() {
        return DELUXE_RATE;
    }

    @Override
    public String getAmenities() {
        return "King bed, city view, minibar, premium Wi-Fi, coffee machine, bathrobes";
    }
}
