// Version 9.1

import java.util.*;

// -------------------- CUSTOM EXCEPTION --------------------
class InvalidBookingException extends Exception {
    public InvalidBookingException(String message) {
        super(message);
    }
}

// -------------------- RESERVATION --------------------
class Reservation {
    private String guestName;
    private String roomType;

    public Reservation(String guestName, String roomType) {
        this.guestName = guestName;
        this.roomType = roomType;
    }

    public String getGuestName() {
        return guestName;
    }

    public String getRoomType() {
        return roomType;
    }
}

// -------------------- INVENTORY --------------------
class RoomInventory {
    private Map<String, Integer> inventory = new HashMap<>();

    public void addRoomType(String type, int count) {
        inventory.put(type, count);
    }

    public int getAvailability(String type) {
        return inventory.getOrDefault(type, -1);
    }

    public void decrement(String type) throws InvalidBookingException {
        int available = getAvailability(type);

        if (available <= 0) {
            throw new InvalidBookingException("Cannot allocate room. No availability for: " + type);
        }

        inventory.put(type, available - 1);
    }

    public boolean containsRoomType(String type) {
        return inventory.containsKey(type);
    }
}

// -------------------- VALIDATOR --------------------
class BookingValidator {

    public static void validate(Reservation reservation, RoomInventory inventory)
            throws InvalidBookingException {

        // Validate guest name
        if (reservation.getGuestName() == null || reservation.getGuestName().trim().isEmpty()) {
            throw new InvalidBookingException("Guest name cannot be empty.");
        }

        // Validate room type existence
        if (!inventory.containsRoomType(reservation.getRoomType())) {
            throw new InvalidBookingException("Invalid room type: " + reservation.getRoomType());
        }

        // Validate availability
        if (inventory.getAvailability(reservation.getRoomType()) <= 0) {
            throw new InvalidBookingException("No rooms available for: " + reservation.getRoomType());
        }
    }
}

// -------------------- BOOKING SERVICE --------------------
class BookingService {

    public void processBooking(Reservation reservation, RoomInventory inventory) {

        try {
            // Step 1: Validate (Fail Fast)
            BookingValidator.validate(reservation, inventory);

            // Step 2: Allocate (only if valid)
            inventory.decrement(reservation.getRoomType());

            // Step 3: Confirm booking
            System.out.println("✅ Booking Confirmed for " + reservation.getGuestName()
                    + " (" + reservation.getRoomType() + ")");

        } catch (InvalidBookingException e) {
            // Graceful failure handling
            System.out.println("❌ Booking Failed: " + e.getMessage());
        }
    }
}

// -------------------- MAIN --------------------
public class UseCase9ErrorHandlingValidation {

    public static void main(String[] args) {

        // Initialize inventory
        RoomInventory inventory = new RoomInventory();
        inventory.addRoomType("Single Room", 1);
        inventory.addRoomType("Double Room", 0); // No availability

        BookingService service = new BookingService();

        // Test cases (valid + invalid)

        Reservation r1 = new Reservation("Alice", "Single Room");   // valid
        Reservation r2 = new Reservation("", "Single Room");        // invalid name
        Reservation r3 = new Reservation("Bob", "Suite Room");      // invalid type
        Reservation r4 = new Reservation("Charlie", "Double Room"); // no availability
        Reservation r5 = new Reservation("David", "Single Room");   // becomes unavailable

        service.processBooking(r1, inventory);
        service.processBooking(r2, inventory);
        service.processBooking(r3, inventory);
        service.processBooking(r4, inventory);
        service.processBooking(r5, inventory);
    }
}