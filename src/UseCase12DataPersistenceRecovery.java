// Version 12.1

import java.io.*;
import java.util.*;

// -------------------- RESERVATION --------------------
class Reservation implements Serializable {
    private static final long serialVersionUID = 1L;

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

    public String getRoomType() {
        return roomType;
    }

    public void display() {
        System.out.println(reservationId + " | " + guestName + " | " + roomType);
    }
}

// -------------------- INVENTORY --------------------
class RoomInventory implements Serializable {
    private static final long serialVersionUID = 1L;

    private Map<String, Integer> inventory = new HashMap<>();

    public void addRoomType(String type, int count) {
        inventory.put(type, count);
    }

    public void decrement(String type) {
        inventory.put(type, inventory.get(type) - 1);
    }

    public void increment(String type) {
        inventory.put(type, inventory.getOrDefault(type, 0) + 1);
    }

    public void display() {
        System.out.println("\n=== Inventory ===");
        for (String key : inventory.keySet()) {
            System.out.println(key + " → " + inventory.get(key));
        }
    }
}

// -------------------- BOOKING HISTORY --------------------
class BookingHistory implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<Reservation> reservations = new ArrayList<>();

    public void addReservation(Reservation r) {
        reservations.add(r);
    }

    public List<Reservation> getReservations() {
        return reservations;
    }

    public void display() {
        System.out.println("\n=== Booking History ===");
        for (Reservation r : reservations) {
            r.display();
        }
    }
}

// -------------------- PERSISTENCE SERVICE --------------------
class PersistenceService {

    private static final String FILE_NAME = "booking_data.ser";

    // Save state
    public static void save(RoomInventory inventory, BookingHistory history) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {

            oos.writeObject(inventory);
            oos.writeObject(history);

            System.out.println("✅ System state saved successfully.");

        } catch (IOException e) {
            System.out.println("❌ Error saving data: " + e.getMessage());
        }
    }

    // Load state
    public static Object[] load() {

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {

            RoomInventory inventory = (RoomInventory) ois.readObject();
            BookingHistory history = (BookingHistory) ois.readObject();

            System.out.println("✅ System state restored successfully.");

            return new Object[]{inventory, history};

        } catch (FileNotFoundException e) {
            System.out.println("⚠ No previous data found. Starting fresh.");
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("⚠ Error loading data. Starting fresh.");
        }

        return null;
    }
}

// -------------------- MAIN --------------------
public class UseCase12DataPersistenceRecovery {

    public static void main(String[] args) {

        RoomInventory inventory;
        BookingHistory history;

        // Try loading saved state
        Object[] loaded = PersistenceService.load();

        if (loaded != null) {
            inventory = (RoomInventory) loaded[0];
            history = (BookingHistory) loaded[1];
        } else {
            // Initialize fresh state
            inventory = new RoomInventory();
            history = new BookingHistory();

            inventory.addRoomType("Single Room", 2);
            inventory.addRoomType("Double Room", 2);
        }

        // Display current state
        inventory.display();
        history.display();

        // Simulate new booking
        System.out.println("\nAdding new booking...");

        Reservation newRes = new Reservation("RES-200", "New Guest", "Single Room");

        if (inventory != null) {
            inventory.decrement("Single Room");
        }

        history.addReservation(newRes);

        // Save state before exit
        PersistenceService.save(inventory, history);

        System.out.println("\nSystem shutting down...");
    }
}