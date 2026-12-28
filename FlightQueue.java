import java.util.ArrayList;  // Used to inspect the waiting order without changing it.
import java.util.HashMap;  // Look up copied flights by number during undo.

public class FlightQueue {  // This priority queue keeps flights sorted as they arrive.
    private Queue<Flight> line = new Queue<>();  // Only waiting flights belong here.

    public void add(Flight flight) {  // Inserting a flight takes one pass over the old queue.
        // Look at each old flight once. Equal flights keep their original order.
        int oldSize = line.size();  // New arrivals must not extend the loop.
        boolean inserted = false;  // The new flight has not joined the line yet.
        for (int i = 0; i < oldSize; i++) {  // Even an early insertion takes O(n) time.
            Flight current = line.dequeue();  // Hold one old flight aside for comparison.
            if (!inserted && flight.comesBefore(current)) {  // Insert once, before this flight.
                line.enqueue(flight);  // Put the new flight ahead of current.
                inserted = true;  // Do not insert it a second time.
            }
            line.enqueue(current);  // Always put the old flight back.
        }
        if (!inserted) {  // This also covers an empty queue.
            line.enqueue(flight);  // No old flight ranked below it, so it goes last.
        }
    }

    public void remove(Flight flight) {  // Remove a flight when it boards or is cancelled.
        int oldSize = line.size();  // Requeued flights must not be checked twice.
        for (int i = 0; i < oldSize; i++) {
            Flight current = line.dequeue();  // Take the next original flight.
            if (current != flight) {  // The map and queue use the same Flight object.
                line.enqueue(current);  // Keep every other flight in order.
            }
        }
    }

    // The order is already correct. Link it to the copied flight records.
    public FlightQueue copy(HashMap<String, Flight> flights) {  // Use the copied flights.
        FlightQueue result = new FlightQueue();
        for (Flight flight : line.items()) {  // Read the original line from front to back.
            result.line.enqueue(flights.get(flight.number));  // Reuse the copy in the map.
        }
        return result;  // The copy is ready without sorting again.
    }

    public ArrayList<Flight> items() {  // Let callers inspect the dispatch order.
        return line.items();  // Copy the order while keeping the flight references.
    }
}
