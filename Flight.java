import java.util.ArrayList;  // Used for claimed bags and for copying stack order.

public class Flight {  // Each flight tracks its own bags from check-in to collection.
    final String number;  // Look up the flight by this number.
    final String destination;  // The city shown in the flight list.
    final int slot;  // A smaller slot means an earlier departure.
    final int priority;  // Priority 1 is urgent. Priority 2 is normal.
    final String gate;  // The planned gate may still be busy.
    String status = "Waiting";  // Only waiting flights accept new check-ins.

    Queue<Baggage> hall = new Queue<>();  // Bags enter this queue at check-in.
    Queue<Baggage> atGate = new Queue<>();  // Keep the same order at the gate.
    Stack<Baggage> hold = new Stack<>();  // The last bag loaded sits on top.
    Stack<Baggage> arrivals = new Stack<>();  // Bags still waiting for collection.
    ArrayList<Baggage> delivered = new ArrayList<>();  // Keep a record of bags already claimed.
    // The slot comes before the priority in the constructor.
    public Flight(String number, String destination, int slot, int priority, String gate) {
        this.number = number;  // The number stays fixed for the life of the flight.
        this.destination = destination;
        this.slot = slot;  // Compare slots only when priorities match.
        this.priority = priority;
        this.gate = gate;  // The airport reserves this gate at boarding time.
    }

    public boolean comesBefore(Flight other) {  // Should this flight go ahead of the other one?
        if (priority != other.priority) {  // Check urgency before looking at departure times.
            return priority < other.priority;  // A smaller priority number wins.
        }
        return slot < other.slot;  // A strict comparison keeps ties in arrival order.
    }

    public String toString() {  // Use the same format for search results and updates.
        String type = "Normal";  // Normal is the default for priority 2.
        if (priority == 1) {
            type = "Urgent";  // Show the label for priority 1.
        }
        return number + "  " + destination + "  Slot " + slot + "  "
                + type + "  " + gate + "  " + status;
    }

    public void routeBags() {  // Move all waiting bags to the gate in check-in order.
        while (!hall.isEmpty()) {  // Stop once the hall queue is empty.
            Baggage bag = hall.dequeue();  // Take the bag that has waited longest.
            atGate.enqueue(bag);  // Join the back of the gate queue.
            System.out.println("Routed " + bag.id + " to " + gate);
        }
    }

    public void loadBags() {  // Each bag moves once, so b bags take O(b) time.
        while (!atGate.isEmpty()) {  // Stop when no bags are left at this gate.
            Baggage bag = atGate.dequeue();  // Load the front bag first.
            bag.status = "Loaded";  // The bag stops waiting once it is loaded.
            hold.push(bag);  // If B1 goes in before B2, B2 ends up on top.
            System.out.println("Loaded " + bag.id);
        }
    }

    public void unloadAtGate() {  // Return just one bag before departure.
        Baggage bag = hold.pop();  // The airport checks that the hold has a bag.
        bag.status = "Waiting";  // This bag needs to be loaded again.
        // This bag was loaded before any bags already back at the gate.
        Queue<Baggage> newLine = new Queue<>();  // Build the new line from the front.
        newLine.enqueue(bag);  // The bag we just removed goes first.
        while (!atGate.isEmpty()) {  // Keep the other bags in their current order.
            newLine.enqueue(atGate.dequeue());  // Move one old bag to the back.
        }
        atGate = newLine;  // Replace the empty queue with the rebuilt one.
        System.out.println("Unloaded " + bag.id + " back to " + gate);
    }

    public void depart() {  // The airport checks both waiting queues first.
        status = "Departed";  // The flight can no longer accept changes at the gate.
        // Move the whole stack out of the active gate without reversing it.
        arrivals = hold;  // Keep the same top bag for collection.
        hold = new Stack<>();  // Start with an empty hold after the transfer.
    }

    public void deliverOne() {  // Hand the top bag to its owner after departure.
        Baggage bag = arrivals.pop();  // Take the last bag loaded among those left.
        bag.status = "Delivered";  // Mark this bag as claimed.
        delivered.add(bag);  // Keep the order in which owners collected their bags.
        System.out.println("Delivered " + bag.id + " to " + bag.ownerId);
    }
    // Filter one queue without changing the order of the bags we keep.
    private void removeFromQueue(Queue<Baggage> line, String ownerId) {
        int oldSize = line.size();  // Process each original bag exactly once.
        for (int i = 0; i < oldSize; i++) {
            Baggage bag = line.dequeue();  // Take the next original bag from the front.
            if (!bag.ownerId.equals(ownerId)) {  // Match IDs by their text.
                line.enqueue(bag);  // Let other owners' bags rejoin the queue.
            }
        }
    }

    public void removeBags(String ownerId) {  // Remove one person's bags before takeoff.
        removeFromQueue(hall, ownerId);  // Check bags still waiting in the hall.
        removeFromQueue(atGate, ownerId);  // Check bags already at the gate.
        Stack<Baggage> keep = new Stack<>();  // Hold other passengers' bags temporarily.
        while (!hold.isEmpty()) {  // Empty the hold one bag at a time.
            Baggage bag = hold.pop();
            if (!bag.ownerId.equals(ownerId)) {  // Keep only bags owned by other passengers.
                keep.push(bag);  // The first transfer reverses the order.
            }
        }
        // A second reversal puts the remaining bags back in order.
        while (!keep.isEmpty()) {  // Move the saved bags back onto the plane.
            hold.push(keep.pop());  // The original top bag returns last if we kept it.
        }
    }

    private Stack<Baggage> copyStack(Stack<Baggage> original) {  // Keep the original stack intact.
        Stack<Baggage> result = new Stack<>();
        ArrayList<Baggage> bags = original.items();  // items() lists the top bag first.
        for (int i = bags.size() - 1; i >= 0; i--) {  // Push the bottom bag first.
            result.push(bags.get(i).copy());  // Save each bag's current status.
        }
        return result;  // Keep the original order with new bag objects.
    }

    public Flight copy() {  // Save this flight for a possible undo.
        Flight result = new Flight(number, destination, slot, priority, gate);  // Empty containers.
        result.status = status;  // Restore the saved state, even for departed flights.
        for (Baggage bag : hall.items()) {  // Read the hall queue from front to back.
            result.hall.enqueue(bag.copy());  // Give the saved flight its own copy of the bag.
        }
        for (Baggage bag : atGate.items()) {  // Copy the gate queue separately.
            result.atGate.enqueue(bag.copy());  // Enqueue in the same order.
        }
        result.hold = copyStack(hold);  // Keep the next bag to unload on top.
        result.arrivals = copyStack(arrivals);  // Copy the arrival stack in the same order.
        for (Baggage bag : delivered) {  // Include bags passengers have already claimed.
            result.delivered.add(bag.copy());  // Keep the delivery history in order.
        }
        return result;  // Later changes to this flight leave the saved copy alone.
    }
}
