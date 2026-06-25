package com.hotel.reservation.model;

/**
 * Enumeration of supported room categories in the hotel inventory.
 */
public enum RoomType {
    STANDARD("Standard", 3999.00),
    DELUXE("Deluxe", 6999.00),
    SUITE("Suite", 12999.00);

    private final String displayName;
    private final double basePricePerNight;

    RoomType(String displayName, double basePricePerNight) {
        this.displayName = displayName;
        this.basePricePerNight = basePricePerNight;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getBasePricePerNight() {
        return basePricePerNight;
    }

    public static RoomType fromString(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Room type cannot be null or empty.");
        }
        String normalized = value.trim().toUpperCase();
        for (RoomType type : values()) {
            if (type.name().equals(normalized) || type.displayName.equalsIgnoreCase(value.trim())) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown room type: " + value);
    }
}
