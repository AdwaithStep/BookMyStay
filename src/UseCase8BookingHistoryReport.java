// Version 8.1

import java.util.*;

// -------------------- RESERVATION --------------------
class Reservation {
    private String reservationId;
    private String guestName;
    private String roomType;

    public Reservation(String reservationId, String guestName, String roomType) {
        this.reservationId = reservationId;
        this.guestName = guestName;
        this.roomType = roomType;
    }

    public String getReservationId() {
        return reservationId;
    }

    public String getGuestName() {
        return guestName;
    }

    public String getRoomType() {
        return roomType;
    }

    public void display() {
        System.out.println("ID: " + reservationId +
                " | Guest: " + guestName +
                " | Room: " + roomType);
    }
}

// -------------------- BOOKING HISTORY --------------------
class BookingHistory {

    // Stores confirmed bookings in order
    private List<Reservation> history = new ArrayList<>();

    // Add confirmed booking
    public void addReservation(Reservation reservation) {
        history.add(reservation);
    }

    // Retrieve all bookings
    public List<Reservation> getAllReservations() {
        return history;
    }
}

// -------------------- REPORT SERVICE --------------------
class BookingReportService {

    // Display all bookings
    public void displayAllBookings(List<Reservation> reservations) {

        System.out.println("\n=== Booking History ===");

        if (reservations.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }

        for (Reservation r : reservations) {
            r.display();
        }
    }

    // Generate summary report
    public void generateSummary(List<Reservation> reservations) {

        System.out.println("\n=== Booking Summary Report ===");

        Map<String, Integer> countByRoomType = new HashMap<>();

        for (Reservation r : reservations) {
            String type = r.getRoomType();
            countByRoomType.put(type, countByRoomType.getOrDefault(type, 0) + 1);
        }

        for (String type : countByRoomType.keySet()) {
            System.out.println(type + " → Total Booked: " + countByRoomType.get(type));
        }

        System.out.println("Total Reservations: " + reservations.size());
    }
}

// -------------------- MAIN APPLICATION --------------------
public class UseCase8BookingHistoryReport {

    public static void main(String[] args) {

        // Simulated confirmed bookings (from Use Case 6)
        Reservation r1 = new Reservation("RES-101", "Alice", "Single Room");
        Reservation r2 = new Reservation("RES-102", "Bob", "Double Room");
        Reservation r3 = new Reservation("RES-103", "Charlie", "Suite Room");
        Reservation r4 = new Reservation("RES-104", "Diana", "Single Room");

        // Initialize booking history
        BookingHistory history = new BookingHistory();

        // Store confirmed reservations
        history.addReservation(r1);
        history.addReservation(r2);
        history.addReservation(r3);
        history.addReservation(r4);

        // Reporting service
        BookingReportService reportService = new BookingReportService();

        // Display all bookings
        reportService.displayAllBookings(history.getAllReservations());

        // Generate summary
        reportService.generateSummary(history.getAllReservations());
    }
}