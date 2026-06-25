package com.hotel.reservation.ui;

import com.hotel.reservation.model.Reservation;
import com.hotel.reservation.model.Room;
import com.hotel.reservation.model.RoomType;
import com.hotel.reservation.service.FileStorageService;
import com.hotel.reservation.service.HotelService;
import com.hotel.reservation.service.HotelService.BookingResult;
import com.hotel.reservation.service.PaymentService;
import com.hotel.reservation.util.CurrencyUtils;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/**
 * Console entry point providing an interactive, validated menu-driven interface.
 */
public class Main {

    private static final DateTimeFormatter DATE_INPUT_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final String DATA_DIRECTORY = "data";

    private final Scanner scanner;
    private final HotelService hotelService;
    private boolean running;

    public Main(HotelService hotelService) {
        this.scanner = new Scanner(System.in);
        this.hotelService = hotelService;
        this.running = true;
    }

    public static void main(String[] args) {
        FileStorageService fileStorageService = new FileStorageService(DATA_DIRECTORY);
        PaymentService paymentService = new PaymentService();
        HotelService hotelService = new HotelService(fileStorageService, paymentService);

        try {
            hotelService.initialize();
        } catch (IOException exception) {
            System.err.println("Failed to initialize hotel data: " + exception.getMessage());
            return;
        }

        Main application = new Main(hotelService);
        application.run();
    }

    public void run() {
        printWelcomeBanner();
        while (running) {
            printMainMenu();
            int choice = readMenuChoice(0, 7);
            handleMenuChoice(choice);
        }
        scanner.close();
        System.out.println("\nThank you for using Grand Plaza Hotel Reservation System. Goodbye!");
    }

    private void handleMenuChoice(int choice) {
        switch (choice) {
            case 1:
                searchAvailableRooms();
                break;
            case 2:
                bookRoom();
                break;
            case 3:
                viewReservationsByGuest();
                break;
            case 4:
                viewBookingReceipt();
                break;
            case 5:
                cancelReservation();
                break;
            case 6:
                viewAllRooms();
                break;
            case 7:
                viewAllReservations();
                break;
            case 0:
                running = false;
                break;
            default:
                System.out.println("Invalid option. Please try again.");
        }
        if (running && choice != 0) {
            pauseForUser();
        }
    }

    private void searchAvailableRooms() {
        System.out.println("\n--- Search Available Rooms ---");
        System.out.println("Filter by category:");
        System.out.println("  1. All available rooms");
        System.out.println("  2. Standard only");
        System.out.println("  3. Deluxe only");
        System.out.println("  4. Suite only");
        int filterChoice = readMenuChoice(1, 4);

        List<Room> results;
        switch (filterChoice) {
            case 2:
                results = hotelService.searchAvailableRooms(RoomType.STANDARD);
                break;
            case 3:
                results = hotelService.searchAvailableRooms(RoomType.DELUXE);
                break;
            case 4:
                results = hotelService.searchAvailableRooms(RoomType.SUITE);
                break;
            default:
                results = hotelService.getAvailableRooms();
        }

        if (results.isEmpty()) {
            System.out.println("No rooms match your search criteria.");
            return;
        }

        System.out.println("\nAvailable Rooms:");
        System.out.println("--------------------------------------------------------------------------------");
        for (Room room : results) {
            System.out.println(room);
        }
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("Total available: " + results.size());
    }

    private void bookRoom() {
        System.out.println("\n--- Book a Room ---");

        List<Room> availableRooms = hotelService.getAvailableRooms();
        if (availableRooms.isEmpty()) {
            System.out.println("Sorry, no rooms are currently available.");
            return;
        }

        System.out.println("Currently available rooms:");
        for (Room room : availableRooms) {
            System.out.printf(
                    "  Room #%d | %s | %s per night%n",
                    room.getRoomNumber(),
                    room.getRoomType().getDisplayName(),
                    CurrencyUtils.format(room.getPricePerNight())
            );
        }

        String guestName = readNonEmptyString("Enter guest full name: ");
        int roomNumber = readPositiveInt("Enter room number to book: ");

        Room selectedRoom = hotelService.findRoomByNumber(roomNumber).orElse(null);
        if (selectedRoom == null) {
            System.out.println("Error: Room #" + roomNumber + " does not exist.");
            return;
        }
        if (!selectedRoom.isAvailable()) {
            System.out.println("Error: Room #" + roomNumber + " is not available.");
            return;
        }

        LocalDate checkIn = readFutureDate("Enter check-in date (yyyy-MM-dd): ");
        LocalDate checkOut = readDateAfter("Enter check-out date (yyyy-MM-dd): ", checkIn);

        try {
            double estimatedCost = hotelService.previewBookingCost(roomNumber, checkIn, checkOut);
            System.out.printf("%nEstimated total (incl. GST & fees): %s%n", CurrencyUtils.format(estimatedCost));
            boolean confirm = readYesNo("Confirm booking and proceed with payment simulation? (y/n): ");
            if (!confirm) {
                System.out.println("Booking cancelled by user.");
                return;
            }

            BookingResult result = hotelService.bookRoom(guestName, roomNumber, checkIn, checkOut);
            System.out.println("\nBooking successful!");
            System.out.println(result.getReservation());
            System.out.println();
            System.out.println(result.getReceipt());
        } catch (IllegalArgumentException | IllegalStateException exception) {
            System.out.println("Booking failed: " + exception.getMessage());
        } catch (IOException exception) {
            System.out.println("Failed to save booking: " + exception.getMessage());
        }
    }

    private void viewReservationsByGuest() {
        System.out.println("\n--- View Reservations by Guest ---");
        String guestName = readNonEmptyString("Enter guest name (partial match supported): ");
        List<Reservation> matches = hotelService.getReservationsByGuest(guestName);

        if (matches.isEmpty()) {
            System.out.println("No reservations found for guest: " + guestName);
            return;
        }

        System.out.println("\nMatching Reservations:");
        System.out.println("--------------------------------------------------------------------------------");
        for (Reservation reservation : matches) {
            System.out.println(reservation);
        }
        System.out.println("--------------------------------------------------------------------------------");
    }

    private void viewBookingReceipt() {
        System.out.println("\n--- Booking Details / Receipt ---");
        String reservationId = readNonEmptyString("Enter reservation ID (e.g., RES-0001): ").toUpperCase();

        try {
            String receipt = hotelService.buildReceiptForReservation(reservationId);
            System.out.println();
            System.out.println(receipt);
        } catch (IllegalArgumentException exception) {
            System.out.println("Error: " + exception.getMessage());
        }
    }

    private void cancelReservation() {
        System.out.println("\n--- Cancel Reservation ---");
        String reservationId = readNonEmptyString("Enter reservation ID to cancel: ").toUpperCase();

        boolean confirm = readYesNo("Are you sure you want to cancel " + reservationId + "? (y/n): ");
        if (!confirm) {
            System.out.println("Cancellation aborted.");
            return;
        }

        try {
            Reservation cancelled = hotelService.cancelReservation(reservationId);
            System.out.println("Reservation cancelled successfully:");
            System.out.println(cancelled);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            System.out.println("Cancellation failed: " + exception.getMessage());
        } catch (IOException exception) {
            System.out.println("Failed to persist cancellation: " + exception.getMessage());
        }
    }

    private void viewAllRooms() {
        System.out.println("\n--- Full Room Inventory ---");
        List<Room> allRooms = hotelService.getAllRooms();
        System.out.println("--------------------------------------------------------------------------------");
        for (Room room : allRooms) {
            System.out.println(room);
        }
        System.out.println("--------------------------------------------------------------------------------");
    }

    private void viewAllReservations() {
        System.out.println("\n--- All Reservations ---");
        List<Reservation> allReservations = hotelService.getAllReservations();
        if (allReservations.isEmpty()) {
            System.out.println("No reservations on record.");
            return;
        }
        System.out.println("--------------------------------------------------------------------------------");
        for (Reservation reservation : allReservations) {
            System.out.println(reservation);
        }
        System.out.println("--------------------------------------------------------------------------------");
    }

    private int readMenuChoice(int min, int max) {
        while (true) {
            System.out.print("Enter your choice: ");
            try {
                String input = scanner.nextLine().trim();
                int value = Integer.parseInt(input);
                if (value < min || value > max) {
                    System.out.printf("Please enter a number between %d and %d.%n", min, max);
                    continue;
                }
                return value;
            } catch (NumberFormatException exception) {
                System.out.println("Invalid input. Please enter a numeric value.");
            }
        }
    }

    private int readPositiveInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                String input = scanner.nextLine().trim();
                int value = Integer.parseInt(input);
                if (value <= 0) {
                    System.out.println("Please enter a positive whole number.");
                    continue;
                }
                return value;
            } catch (NumberFormatException exception) {
                System.out.println("Invalid input. Please enter a valid room number.");
            }
        }
    }

    private String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("Input cannot be empty. Please try again.");
                continue;
            }
            return input;
        }
    }

    private LocalDate readFutureDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                String input = scanner.nextLine().trim();
                LocalDate date = LocalDate.parse(input, DATE_INPUT_FORMAT);
                if (date.isBefore(LocalDate.now())) {
                    System.out.println("Date cannot be in the past. Use format yyyy-MM-dd.");
                    continue;
                }
                return date;
            } catch (DateTimeParseException exception) {
                System.out.println("Invalid date format. Please use yyyy-MM-dd (e.g., 2026-07-15).");
            }
        }
    }

    private LocalDate readDateAfter(String prompt, LocalDate minimumDate) {
        while (true) {
            System.out.print(prompt);
            try {
                String input = scanner.nextLine().trim();
                LocalDate date = LocalDate.parse(input, DATE_INPUT_FORMAT);
                if (!date.isAfter(minimumDate)) {
                    System.out.println("Check-out must be after check-in (" + minimumDate + ").");
                    continue;
                }
                return date;
            } catch (DateTimeParseException exception) {
                System.out.println("Invalid date format. Please use yyyy-MM-dd (e.g., 2026-07-18).");
            }
        }
    }

    private boolean readYesNo(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("y") || input.equals("yes")) {
                return true;
            }
            if (input.equals("n") || input.equals("no")) {
                return false;
            }
            System.out.println("Please enter 'y' or 'n'.");
        }
    }

    private void pauseForUser() {
        System.out.print("\nPress Enter to return to the main menu...");
        scanner.nextLine();
    }

    private void printWelcomeBanner() {
        System.out.println("============================================================");
        System.out.println("       GRAND PLAZA HOTEL - RESERVATION SYSTEM v1.0          ");
        System.out.println("============================================================");
        System.out.println("Data is automatically loaded on startup and saved on change.");
        System.out.println("============================================================\n");
    }

    private void printMainMenu() {
        System.out.println("------------------------ MAIN MENU -------------------------");
        System.out.println("  1. Search Available Rooms");
        System.out.println("  2. Book a Room");
        System.out.println("  3. View Reservations by Guest");
        System.out.println("  4. View Booking Details / Receipt");
        System.out.println("  5. Cancel Reservation");
        System.out.println("  6. View Full Room Inventory");
        System.out.println("  7. View All Reservations");
        System.out.println("  0. Exit");
        System.out.println("------------------------------------------------------------");
    }
}
