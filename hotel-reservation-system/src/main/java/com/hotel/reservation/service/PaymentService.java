package com.hotel.reservation.service;

import com.hotel.reservation.model.Room;
import com.hotel.reservation.util.CurrencyUtils;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Simulates payment processing and produces itemized cost breakdowns in INR.
 */
public class PaymentService {

    private static final double GST_RATE = 0.12;
    private static final double SERVICE_FEE = 499.00;

    /**
     * Calculates the full stay cost including GST and a flat service fee (INR).
     */
    public double calculateTotalCost(Room room, LocalDate checkIn, LocalDate checkOut) {
        validateDates(checkIn, checkOut);
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        double subtotal = room.getPricePerNight() * nights;
        double gst = subtotal * GST_RATE;
        return roundCurrency(subtotal + gst + SERVICE_FEE);
    }

    /**
     * Builds a printable receipt for a completed booking transaction.
     */
    public String buildReceipt(
            String reservationId,
            String guestName,
            Room room,
            LocalDate checkIn,
            LocalDate checkOut,
            double totalCost) {
        validateDates(checkIn, checkOut);
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        double subtotal = room.getPricePerNight() * nights;
        double gst = subtotal * GST_RATE;

        StringBuilder receipt = new StringBuilder();
        receipt.append("============================================================\n");
        receipt.append("                 GRAND PLAZA HOTEL - RECEIPT                 \n");
        receipt.append("============================================================\n");
        receipt.append(String.format("Reservation ID : %s%n", reservationId));
        receipt.append(String.format("Guest Name     : %s%n", guestName));
        receipt.append("------------------------------------------------------------\n");
        receipt.append(String.format("Room Number    : %d%n", room.getRoomNumber()));
        receipt.append(String.format("Room Category  : %s%n", room.getRoomType().getDisplayName()));
        receipt.append(String.format("Amenities      : %s%n", room.getAmenities()));
        receipt.append(String.format("Check-In       : %s%n", checkIn));
        receipt.append(String.format("Check-Out      : %s%n", checkOut));
        receipt.append(String.format("Nights         : %d%n", nights));
        receipt.append("------------------------------------------------------------\n");
        receipt.append(String.format("Rate/Night     : %s%n", padAmount(CurrencyUtils.format(room.getPricePerNight()))));
        receipt.append(String.format("Subtotal       : %s%n", padAmount(CurrencyUtils.format(subtotal))));
        receipt.append(String.format("GST (12%%)      : %s%n", padAmount(CurrencyUtils.format(gst))));
        receipt.append(String.format("Service Fee    : %s%n", padAmount(CurrencyUtils.format(SERVICE_FEE))));
        receipt.append("------------------------------------------------------------\n");
        receipt.append(String.format("TOTAL CHARGED  : %s%n", padAmount(CurrencyUtils.format(totalCost))));
        receipt.append("============================================================\n");
        receipt.append("Payment Status : APPROVED (Simulated)\n");
        receipt.append("Currency       : INR (Indian Rupees)\n");
        receipt.append("Thank you for choosing Grand Plaza Hotel!\n");
        receipt.append("============================================================\n");
        return receipt.toString();
    }

    public double getGstRate() {
        return GST_RATE;
    }

    public double getServiceFee() {
        return SERVICE_FEE;
    }

    private void validateDates(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null) {
            throw new IllegalArgumentException("Check-in and check-out dates are required.");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new IllegalArgumentException("Check-out date must be after check-in date.");
        }
    }

    private double roundCurrency(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private String padAmount(String formattedAmount) {
        return String.format("%14s", formattedAmount);
    }
}
