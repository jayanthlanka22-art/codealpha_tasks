package com.hotel.reservation.service;

import com.hotel.reservation.model.Reservation;
import com.hotel.reservation.model.ReservationStatus;
import com.hotel.reservation.model.Room;
import com.hotel.reservation.model.RoomType;
import com.hotel.reservation.model.StandardRoom;
import com.hotel.reservation.model.DeluxeRoom;
import com.hotel.reservation.model.SuiteRoom;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Central application service coordinating inventory, bookings, and persistence.
 */
public class HotelService {

    private final Map<Integer, Room> roomsByNumber = new LinkedHashMap<Integer, Room>();
    private final List<Reservation> reservations = new ArrayList<Reservation>();
    private final FileStorageService fileStorageService;
    private final PaymentService paymentService;
    private int reservationSequence = 1;

    public HotelService(FileStorageService fileStorageService, PaymentService paymentService) {
        this.fileStorageService = fileStorageService;
        this.paymentService = paymentService;
    }

    /**
     * Loads persisted data on startup or seeds a default hotel inventory.
     */
    public void initialize() throws IOException {
        List<Room> defaultRooms = createDefaultInventory();
        fileStorageService.initializeStorage(defaultRooms);

        roomsByNumber.clear();
        for (Room room : fileStorageService.loadRooms()) {
            roomsByNumber.put(room.getRoomNumber(), room);
        }

        reservations.clear();
        reservations.addAll(fileStorageService.loadReservations());
        reservationSequence = calculateNextReservationSequence();
        synchronizeRoomAvailabilityWithReservations();
    }

    public List<Room> getAllRooms() {
        return new ArrayList<Room>(roomsByNumber.values());
    }

    public List<Room> getAvailableRooms() {
        List<Room> availableRooms = new ArrayList<Room>();
        for (Room room : roomsByNumber.values()) {
            if (room.isAvailable()) {
                availableRooms.add(room);
            }
        }
        availableRooms.sort(Comparator.comparingInt(Room::getRoomNumber));
        return availableRooms;
    }

    public List<Room> searchAvailableRooms(RoomType roomType) {
        List<Room> matches = new ArrayList<Room>();
        for (Room room : roomsByNumber.values()) {
            if (room.isAvailable() && room.getRoomType() == roomType) {
                matches.add(room);
            }
        }
        matches.sort(Comparator.comparingInt(Room::getRoomNumber));
        return matches;
    }

    public Optional<Room> findRoomByNumber(int roomNumber) {
        return Optional.ofNullable(roomsByNumber.get(roomNumber));
    }

    public List<Reservation> getAllReservations() {
        return new ArrayList<Reservation>(reservations);
    }

    public List<Reservation> getReservationsByGuest(String guestName) {
        String normalized = guestName.trim().toLowerCase();
        List<Reservation> matches = new ArrayList<Reservation>();
        for (Reservation reservation : reservations) {
            if (reservation.getGuestName().toLowerCase().contains(normalized)) {
                matches.add(reservation);
            }
        }
        return matches;
    }

    public Optional<Reservation> findReservationById(String reservationId) {
        String normalized = reservationId.trim().toUpperCase();
        for (Reservation reservation : reservations) {
            if (reservation.getReservationId().equalsIgnoreCase(normalized)) {
                return Optional.of(reservation);
            }
        }
        return Optional.empty();
    }

    /**
     * Books a room, simulates payment, persists changes, and returns the receipt.
     */
    public BookingResult bookRoom(
            String guestName,
            int roomNumber,
            LocalDate checkIn,
            LocalDate checkOut) throws IOException {
        validateBookingDates(checkIn, checkOut);

        Room room = roomsByNumber.get(roomNumber);
        if (room == null) {
            throw new IllegalArgumentException("Room #" + roomNumber + " does not exist.");
        }
        if (!room.isAvailable()) {
            throw new IllegalStateException("Room #" + roomNumber + " is not available.");
        }
        if (hasOverlappingReservation(roomNumber, checkIn, checkOut)) {
            throw new IllegalStateException("Room #" + roomNumber + " is already reserved for overlapping dates.");
        }

        double totalCost = paymentService.calculateTotalCost(room, checkIn, checkOut);
        String reservationId = generateReservationId();

        Reservation reservation = new Reservation(
                reservationId,
                guestName,
                roomNumber,
                room.getRoomType(),
                checkIn,
                checkOut,
                totalCost,
                ReservationStatus.CONFIRMED
        );

        room.markUnavailable();
        reservations.add(reservation);
        persistAll();

        String receipt = paymentService.buildReceipt(
                reservationId,
                guestName,
                room,
                checkIn,
                checkOut,
                totalCost
        );

        return new BookingResult(reservation, receipt);
    }

    /**
     * Cancels a reservation and immediately releases the room back to inventory.
     */
    public Reservation cancelReservation(String reservationId) throws IOException {
        Reservation reservation = findReservationById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found: " + reservationId));

        if (!reservation.isConfirmed()) {
            throw new IllegalStateException("Reservation " + reservationId + " is already cancelled.");
        }

        reservation.cancel();

        Room room = roomsByNumber.get(reservation.getRoomNumber());
        if (room != null) {
            if (!hasOtherConfirmedReservationsForRoom(reservation.getRoomNumber(), reservation.getReservationId())) {
                room.markAvailable();
            }
        }

        persistAll();
        return reservation;
    }

    public String buildReceiptForReservation(String reservationId) {
        Reservation reservation = findReservationById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found: " + reservationId));

        Room room = roomsByNumber.get(reservation.getRoomNumber());
        if (room == null) {
            room = Room.createRoom(
                    reservation.getRoomNumber(),
                    reservation.getRoomType(),
                    false
            );
        }

        return paymentService.buildReceipt(
                reservation.getReservationId(),
                reservation.getGuestName(),
                room,
                reservation.getCheckInDate(),
                reservation.getCheckOutDate(),
                reservation.getTotalCost()
        );
    }

    public double previewBookingCost(int roomNumber, LocalDate checkIn, LocalDate checkOut) {
        validateBookingDates(checkIn, checkOut);
        Room room = roomsByNumber.get(roomNumber);
        if (room == null) {
            throw new IllegalArgumentException("Room #" + roomNumber + " does not exist.");
        }
        return paymentService.calculateTotalCost(room, checkIn, checkOut);
    }

    private void persistAll() throws IOException {
        fileStorageService.saveRooms(getAllRooms());
        fileStorageService.saveReservations(reservations);
    }

    private boolean hasOverlappingReservation(int roomNumber, LocalDate checkIn, LocalDate checkOut) {
        for (Reservation reservation : reservations) {
            if (!reservation.isConfirmed()) {
                continue;
            }
            if (reservation.getRoomNumber() != roomNumber) {
                continue;
            }
            boolean overlaps = checkIn.isBefore(reservation.getCheckOutDate())
                    && checkOut.isAfter(reservation.getCheckInDate());
            if (overlaps) {
                return true;
            }
        }
        return false;
    }

    private boolean hasOtherConfirmedReservationsForRoom(int roomNumber, String excludedReservationId) {
        for (Reservation reservation : reservations) {
            if (!reservation.isConfirmed()) {
                continue;
            }
            if (reservation.getRoomNumber() != roomNumber) {
                continue;
            }
            if (reservation.getReservationId().equalsIgnoreCase(excludedReservationId)) {
                continue;
            }
            return true;
        }
        return false;
    }

    private void synchronizeRoomAvailabilityWithReservations() {
        for (Room room : roomsByNumber.values()) {
            room.markAvailable();
        }
        for (Reservation reservation : reservations) {
            if (reservation.isConfirmed()) {
                Room room = roomsByNumber.get(reservation.getRoomNumber());
                if (room != null) {
                    room.markUnavailable();
                }
            }
        }
    }

    private int calculateNextReservationSequence() {
        int maxSequence = 0;
        for (Reservation reservation : reservations) {
            String id = reservation.getReservationId();
            if (id.startsWith("RES-")) {
                try {
                    int value = Integer.parseInt(id.substring(4));
                    if (value > maxSequence) {
                        maxSequence = value;
                    }
                } catch (NumberFormatException ignored) {
                    // Non-standard IDs are ignored when calculating the next sequence.
                }
            }
        }
        return maxSequence + 1;
    }

    private String generateReservationId() {
        String id = String.format("RES-%04d", reservationSequence);
        reservationSequence++;
        return id;
    }

    private void validateBookingDates(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null) {
            throw new IllegalArgumentException("Check-in and check-out dates are required.");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new IllegalArgumentException("Check-out date must be after check-in date.");
        }
        if (checkIn.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Check-in date cannot be in the past.");
        }
    }

    private List<Room> createDefaultInventory() {
        List<Room> defaultRooms = new ArrayList<Room>();
        defaultRooms.add(new StandardRoom(101, true));
        defaultRooms.add(new StandardRoom(102, true));
        defaultRooms.add(new StandardRoom(103, true));
        defaultRooms.add(new DeluxeRoom(201, true));
        defaultRooms.add(new DeluxeRoom(202, true));
        defaultRooms.add(new DeluxeRoom(203, true));
        defaultRooms.add(new SuiteRoom(301, true));
        defaultRooms.add(new SuiteRoom(302, true));
        return defaultRooms;
    }

    /**
     * Value object returned after a successful booking transaction.
     */
    public static class BookingResult {
        private final Reservation reservation;
        private final String receipt;

        public BookingResult(Reservation reservation, String receipt) {
            this.reservation = reservation;
            this.receipt = receipt;
        }

        public Reservation getReservation() {
            return reservation;
        }

        public String getReceipt() {
            return receipt;
        }
    }
}
