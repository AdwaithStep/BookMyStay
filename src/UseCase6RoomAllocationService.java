// Version 6.1

import java.util.*;

// -------------------- ROOM DOMAIN --------------------
abstract class Room {
    private String roomType;
    private int numberOfBeds;
    private double pricePerNight;

    public Room(String roomType, int numberOfBeds, double pricePerNight) {
        this.roomType = roomType;
        this.numberOfBeds = numberOfBeds;
        this.pricePerNight = pricePerNight;
    }

    public String getRoomType() {
        return roomType;
    }

    public abstract void displayRoomDetails();
}

class SingleRoom extends Room {
    public SingleRoom() {
        super("Single Room", 1, 2000.0);
    }

    public void displayRoomDetails() {
        System.out.println("Single Room | ₹2000");
    }
}

class DoubleRoom extends Room {
    public DoubleRoom() {
        super("Double Room", 2, 3500.0);
    }

    public void displayRoomDetails() {
        System.out.println("Double Room | ₹3500");
    }
}

class SuiteRoom extends Room {
    public SuiteRoom() {
        super("Suite Room", 3, 6000.0);
    }

    public void displayRoomDetails() {
        System.out.println("Suite Room | ₹6000");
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

// -------------------- BOOKING QUEUE --------------------
class BookingRequestQueue {
    private Queue<Reservation> queue = new LinkedList<>();

    public void addRequest(Reservation r) {
        queue.offer(r);
    }

    public Reservation getNextRequest() {
        return queue.poll(); // removes from queue (FIFO)
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }
}

// -------------------- INVENTORY --------------------
class RoomInventory {
    private Map<String, Integer> inventory = new HashMap<>();

    public void addRoomType(String type, int count) {
        inventory.put(type, count);
    }

    public int getAvailability(String type) {
        return inventory.getOrDefault(type, 0);
    }

    public void decrement(String type) {
        inventory.put(type, inventory.get(type) - 1);
    }
}

// -------------------- BOOKING SERVICE --------------------
class BookingService {

    // Tracks allocated room IDs per room type
    private Map<String, Set<String>> allocatedRooms = new HashMap<>();

    // Global set to ensure uniqueness
    private Set<String> allRoomIds = new HashSet<>();

    // Process queue
    public void processBookings(BookingRequestQueue queue, RoomInventory inventory) {

        while (!queue.isEmpty()) {

            Reservation request = queue.getNextRequest();
            String type = request.getRoomType();

            System.out.println("\nProcessing request for " + request.getGuestName());

            int available = inventory.getAvailability(type);

            // Check availability
            if (available <= 0) {
                System.out.println("❌ No rooms available for " + type);
                continue;
            }

            // Generate unique room ID
            String roomId = generateRoomId(type);

            // Ensure uniqueness (defensive check)
            if (allRoomIds.contains(roomId)) {
                System.out.println("⚠ Duplicate room ID detected! Skipping...");
                continue;
            }

            // Allocate room
            allRoomIds.add(roomId);

            allocatedRooms
                    .computeIfAbsent(type, k -> new HashSet<>())
                    .add(roomId);

            // Update inventory immediately (atomic step)
            inventory.decrement(type);

            // Confirm booking
            System.out.println("✅ Booking Confirmed!");
            System.out.println("Guest: " + request.getGuestName());
            System.out.println("Room Type: " + type);
            System.out.println("Room ID: " + roomId);
        }
    }

    // Simple unique ID generator
    private String generateRoomId(String type) {
        return type.substring(0, 2).toUpperCase() + "-" + UUID.randomUUID().toString().substring(0, 5);
    }

    // Display allocated rooms
    public void displayAllocations() {
        System.out.println("\n=== Allocated Rooms ===");

        for (String type : allocatedRooms.keySet()) {
            System.out.println(type + " → " + allocatedRooms.get(type));
        }
    }
}

// -------------------- MAIN --------------------
public class UseCase6RoomAllocationService {

    public static void main(String[] args) {

        // Initialize inventory
        RoomInventory inventory = new RoomInventory();
        inventory.addRoomType("Single Room", 2);
        inventory.addRoomType("Double Room", 1);
        inventory.addRoomType("Suite Room", 1);

        // Create booking queue
        BookingRequestQueue queue = new BookingRequestQueue();

        queue.addRequest(new Reservation("Alice", "Single Room"));
        queue.addRequest(new Reservation("Bob", "Single Room"));
        queue.addRequest(new Reservation("Charlie", "Single Room")); // should fail
        queue.addRequest(new Reservation("Diana", "Suite Room"));

        // Process bookings
        BookingService service = new BookingService();
        service.processBookings(queue, inventory);

        // Show final allocations
        service.displayAllocations();
    }
}