// Version 11.1

import java.util.*;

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

// -------------------- THREAD-SAFE INVENTORY --------------------
class RoomInventory {

    private Map<String, Integer> inventory = new HashMap<>();

    public RoomInventory() {
        inventory.put("Single Room", 2);
    }

    public synchronized boolean allocateRoom(String roomType, String guestName) {

        int available = inventory.getOrDefault(roomType, 0);

        if (available <= 0) {
            System.out.println("❌ No room available for " + guestName);
            return false;
        }

        // Critical section: updating shared state
        inventory.put(roomType, available - 1);

        System.out.println("✅ Allocated " + roomType + " to " + guestName);
        System.out.println("Remaining " + roomType + ": " + (available - 1));

        return true;
    }
}

// -------------------- BOOKING QUEUE --------------------
class BookingQueue {
    private Queue<Reservation> queue = new LinkedList<>();

    public synchronized void addRequest(Reservation r) {
        queue.offer(r);
    }

    public synchronized Reservation getNext() {
        return queue.poll();
    }

    public synchronized boolean isEmpty() {
        return queue.isEmpty();
    }
}

// -------------------- WORKER THREAD --------------------
class BookingWorker implements Runnable {

    private BookingQueue queue;
    private RoomInventory inventory;

    public BookingWorker(BookingQueue queue, RoomInventory inventory) {
        this.queue = queue;
        this.inventory = inventory;
    }

    @Override
    public void run() {

        while (true) {

            Reservation reservation;

            // synchronized fetch
            synchronized (queue) {
                if (queue.isEmpty()) break;
                reservation = queue.getNext();
            }

            if (reservation != null) {
                inventory.allocateRoom(
                        reservation.getRoomType(),
                        reservation.getGuestName()
                );

                // Simulate processing time (helps expose race conditions if not synchronized)
                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}

// -------------------- MAIN --------------------
public class UseCase11ConcurrentBookingSimulation {

    public static void main(String[] args) {

        BookingQueue queue = new BookingQueue();
        RoomInventory inventory = new RoomInventory();

        // Simulate multiple booking requests
        queue.addRequest(new Reservation("Alice", "Single Room"));
        queue.addRequest(new Reservation("Bob", "Single Room"));
        queue.addRequest(new Reservation("Charlie", "Single Room"));
        queue.addRequest(new Reservation("Diana", "Single Room"));

        // Create multiple threads (simulating concurrent users)
        Thread t1 = new Thread(new BookingWorker(queue, inventory));
        Thread t2 = new Thread(new BookingWorker(queue, inventory));

        // Start threads
        t1.start();
        t2.start();

        // Wait for completion
        try {
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("\nAll booking requests processed.");
    }
}