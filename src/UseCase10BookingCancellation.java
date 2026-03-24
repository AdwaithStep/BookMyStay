// Version 10.1

import java.util.*;

// -------------------- RESERVATION --------------------
class Reservation {
    private String reservationId;
    private String guestName;
    private String roomType;
    private String roomId;
    private boolean cancelled;

    public Reservation(String reservationId, String guestName, String roomType, String roomId) {
        this.reservationId = reservationId;
        this.guestName = guestName;
        this.roomType = roomType;
        this.roomId = roomId;
        this.cancelled = false;
    }

    public String getReservationId() {
        return reservationId;
    }

    public String getRoomType() {
        return roomType;
    }

    public String getRoomId() {
        return roomId;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public void cancel() {
        this.cancelled = true;
    }

    public void display() {
        System.out.println("ID: " + reservationId +
                " | Guest: " + guestName +
                " | Room: " + roomType +
                " | Room ID: " + roomId +
                " | Cancelled: " + cancelled);
    }
}

// -------------------- INVENTORY --------------------
class RoomInventory {

    private Map<String, Integer> inventory = new HashMap<>();

    public void addRoomType(String type, int count) {
        inventory.put(type, count);
    }

    public void increment(String type) {
        inventory.put(type, inventory.getOrDefault(type, 0) + 1);
    }

    public void decrement(String type) {
        inventory.put(type, inventory.get(type) - 1);
    }

    public int getAvailability(String type) {
        return inventory.getOrDefault(type, 0);
    }
}

// -------------------- RESERVATION STORE --------------------
class ReservationStore {

    private Map<String, Reservation> reservations = new HashMap<>();

    public void addReservation(Reservation r) {
        reservations.put(r.getReservationId(), r);
    }

    public Reservation getReservation(String id) {
        return reservations.get(id);
    }
}

// -------------------- CANCELLATION SERVICE --------------------
class CancellationService {

    // Stack for rollback (LIFO)
    private Stack<String> releasedRoomIds = new Stack<>();

    public void cancelReservation(String reservationId,
                                  ReservationStore store,
                                  RoomInventory inventory) {

        Reservation reservation = store.getReservation(reservationId);

        // Validation
        if (reservation == null) {
            System.out.println("❌ Reservation not found: " + reservationId);
            return;
        }

        if (reservation.isCancelled()) {
            System.out.println("❌ Reservation already cancelled: " + reservationId);
            return;
        }

        // Perform cancellation
        System.out.println("\nProcessing cancellation for " + reservationId);

        // Step 1: mark cancelled
        reservation.cancel();

        // Step 2: rollback room ID
        String roomId = reservation.getRoomId();
        releasedRoomIds.push(roomId);

        // Step 3: restore inventory
        inventory.increment(reservation.getRoomType());

        // Step 4: confirmation
        System.out.println("✅ Cancellation successful");
        System.out.println("Room released: " + roomId);
    }

    // Show rollback history (LIFO order)
    public void showReleasedRooms() {
        System.out.println("\n=== Released Room IDs (LIFO) ===");

        if (releasedRoomIds.isEmpty()) {
            System.out.println("No released rooms.");
            return;
        }

        for (String id : releasedRoomIds) {
            System.out.println(id);
        }
    }
}

// -------------------- MAIN --------------------
public class UseCase10BookingCancellation {

    public static void main(String[] args) {

        RoomInventory inventory = new RoomInventory();
        inventory.addRoomType("Single Room", 1);

        ReservationStore store = new ReservationStore();

        // Simulated booking
        Reservation r1 = new Reservation("RES-101", "Alice", "Single Room", "SR-001");
        inventory.decrement("Single Room");

        store.addReservation(r1);

        System.out.println("Initial Reservation:");
        r1.display();

        // Cancellation service
        CancellationService cancelService = new CancellationService();

        // Valid cancellation
        cancelService.cancelReservation("RES-101", store, inventory);

        // Invalid cancellation (already cancelled)
        cancelService.cancelReservation("RES-101", store, inventory);

        // Invalid cancellation (non-existent)
        cancelService.cancelReservation("RES-999", store, inventory);

        // Show rollback history
        cancelService.showReleasedRooms();

        System.out.println("\nFinal Inventory: " +
                inventory.getAvailability("Single Room"));
    }
}