package com.hotel.reservation.service;

import com.hotel.reservation.model.Reservation;
import com.hotel.reservation.model.ReservationStatus;
import com.hotel.reservation.model.Room;
import com.hotel.reservation.model.RoomType;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles durable storage of room inventory and reservations using
 * BufferedReader/BufferedWriter against CSV text files.
 */
public class FileStorageService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final String ROOMS_HEADER = "roomNumber,roomType,available";
    private static final String RESERVATIONS_HEADER =
            "reservationId,guestName,roomNumber,roomType,checkIn,checkOut,totalCost,status";

    private final Path dataDirectory;
    private final Path roomsFile;
    private final Path reservationsFile;

    public FileStorageService(String dataDirectoryPath) {
        this.dataDirectory = Paths.get(dataDirectoryPath);
        this.roomsFile = dataDirectory.resolve("rooms.csv");
        this.reservationsFile = dataDirectory.resolve("reservations.csv");
    }

    /**
     * Ensures the data directory exists and seeds default inventory when files are missing.
     */
    public void initializeStorage(List<Room> defaultRooms) throws IOException {
        if (!Files.exists(dataDirectory)) {
            Files.createDirectories(dataDirectory);
        }
        if (!Files.exists(roomsFile)) {
            saveRooms(defaultRooms);
        }
        if (!Files.exists(reservationsFile)) {
            saveReservations(new ArrayList<Reservation>());
        }
    }

    /**
     * Reads all rooms from disk using BufferedReader line-by-line parsing.
     */
    public List<Room> loadRooms() throws IOException {
        List<Room> rooms = new ArrayList<Room>();
        try (BufferedReader reader = Files.newBufferedReader(roomsFile, StandardCharsets.UTF_8)) {
            String line;
            boolean headerSkipped = false;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                if (!headerSkipped) {
                    headerSkipped = true;
                    continue;
                }
                rooms.add(parseRoomLine(trimmed));
            }
        }
        return rooms;
    }

    /**
     * Reads all reservations from disk using BufferedReader.
     */
    public List<Reservation> loadReservations() throws IOException {
        List<Reservation> reservations = new ArrayList<Reservation>();
        try (BufferedReader reader = Files.newBufferedReader(reservationsFile, StandardCharsets.UTF_8)) {
            String line;
            boolean headerSkipped = false;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                if (!headerSkipped) {
                    headerSkipped = true;
                    continue;
                }
                reservations.add(parseReservationLine(trimmed));
            }
        }
        return reservations;
    }

    /**
     * Persists the full room inventory immediately after any availability change.
     */
    public void saveRooms(List<Room> rooms) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(roomsFile, StandardCharsets.UTF_8)) {
            writer.write(ROOMS_HEADER);
            writer.newLine();
            for (Room room : rooms) {
                writer.write(formatRoomLine(room));
                writer.newLine();
            }
        }
    }

    /**
     * Persists all reservations immediately after booking or cancellation.
     */
    public void saveReservations(List<Reservation> reservations) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(reservationsFile, StandardCharsets.UTF_8)) {
            writer.write(RESERVATIONS_HEADER);
            writer.newLine();
            for (Reservation reservation : reservations) {
                writer.write(formatReservationLine(reservation));
                writer.newLine();
            }
        }
    }

    public Path getRoomsFile() {
        return roomsFile;
    }

    public Path getReservationsFile() {
        return reservationsFile;
    }

    private Room parseRoomLine(String line) throws IOException {
        String[] parts = line.split(",", -1);
        if (parts.length != 3) {
            throw new IOException("Invalid room record: " + line);
        }
        try {
            int roomNumber = Integer.parseInt(parts[0].trim());
            RoomType roomType = RoomType.fromString(parts[1].trim());
            boolean available = Boolean.parseBoolean(parts[2].trim());
            return Room.createRoom(roomNumber, roomType, available);
        } catch (IllegalArgumentException exception) {
            throw new IOException("Failed to parse room line: " + line, exception);
        }
    }

    private Reservation parseReservationLine(String line) throws IOException {
        String[] parts = line.split(",", -1);
        if (parts.length != 8) {
            throw new IOException("Invalid reservation record: " + line);
        }
        try {
            String reservationId = parts[0].trim();
            String guestName = parts[1].trim();
            int roomNumber = Integer.parseInt(parts[2].trim());
            RoomType roomType = RoomType.fromString(parts[3].trim());
            LocalDate checkIn = LocalDate.parse(parts[4].trim(), DATE_FORMAT);
            LocalDate checkOut = LocalDate.parse(parts[5].trim(), DATE_FORMAT);
            double totalCost = Double.parseDouble(parts[6].trim());
            ReservationStatus status = ReservationStatus.fromString(parts[7].trim());
            return new Reservation(
                    reservationId,
                    guestName,
                    roomNumber,
                    roomType,
                    checkIn,
                    checkOut,
                    totalCost,
                    status
            );
        } catch (IllegalArgumentException | DateTimeParseException exception) {
            throw new IOException("Failed to parse reservation line: " + line, exception);
        }
    }

    private String formatRoomLine(Room room) {
        return room.getRoomNumber()
                + ","
                + room.getRoomType().name()
                + ","
                + room.isAvailable();
    }

    private String formatReservationLine(Reservation reservation) {
        return reservation.getReservationId()
                + ","
                + escapeCsv(reservation.getGuestName())
                + ","
                + reservation.getRoomNumber()
                + ","
                + reservation.getRoomType().name()
                + ","
                + reservation.getCheckInDate().format(DATE_FORMAT)
                + ","
                + reservation.getCheckOutDate().format(DATE_FORMAT)
                + ","
                + String.format("%.2f", reservation.getTotalCost())
                + ","
                + reservation.getStatus().name();
    }

    private String escapeCsv(String value) {
        if (value.contains(",") || value.contains("\"")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
