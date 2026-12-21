import java.util.ArrayList;

public class Flight {
    final String number;
    final String destination;
    final int slot;
    final int priority;
    final String gate;
    String status = "Waiting";

    Queue<Baggage> hall = new Queue<>();
    Queue<Baggage> atGate = new Queue<>();
    Stack<Baggage> hold = new Stack<>();
    Stack<Baggage> arrivals = new Stack<>();
    ArrayList<Baggage> delivered = new ArrayList<>();

    public Flight(String number, String destination, int slot, int priority, String gate) {
        this.number = number;
        this.destination = destination;
        this.slot = slot;
        this.priority = priority;
        this.gate = gate;
    }

    public boolean comesBefore(Flight other) {
        if (priority != other.priority) {
            return priority < other.priority;
        }
        return slot < other.slot;
    }

    public String toString() {
        String type = "Normal";
        if (priority == 1) {
            type = "Urgent";
        }
        return number + "  " + destination + "  Slot " + slot + "  "
                + type + "  " + gate + "  " + status;
    }

    public void routeBags() {
        while (!hall.isEmpty()) {
            Baggage bag = hall.dequeue();
            atGate.enqueue(bag);
            System.out.println("Routed " + bag.id + " to " + gate);
        }
    }

    public void loadBags() {
        while (!atGate.isEmpty()) {
            Baggage bag = atGate.dequeue();
            bag.status = "Loaded";
            hold.push(bag);
            System.out.println("Loaded " + bag.id);
        }
    }

    public void unloadAtGate() {
        Baggage bag = hold.pop();
        bag.status = "Waiting";
        // This bag was loaded before any bags already back at the gate.
        Queue<Baggage> newLine = new Queue<>();
        newLine.enqueue(bag);
        while (!atGate.isEmpty()) {
            newLine.enqueue(atGate.dequeue());
        }
        atGate = newLine;
        System.out.println("Unloaded " + bag.id + " back to " + gate);
    }

    public void depart() {
        status = "Departed";
        // Move the whole stack out of the active gate without reversing it.
        arrivals = hold;
        hold = new Stack<>();
    }

    public void deliverOne() {
        Baggage bag = arrivals.pop();
        bag.status = "Delivered";
        delivered.add(bag);
        System.out.println("Delivered " + bag.id + " to " + bag.ownerId);
    }

    private void removeFromQueue(Queue<Baggage> line, String ownerId) {
        int oldSize = line.size();
        for (int i = 0; i < oldSize; i++) {
            Baggage bag = line.dequeue();
            if (!bag.ownerId.equals(ownerId)) {
                line.enqueue(bag);
            }
        }
    }

    public void removeBags(String ownerId) {
        removeFromQueue(hall, ownerId);
        removeFromQueue(atGate, ownerId);
        Stack<Baggage> keep = new Stack<>();
        while (!hold.isEmpty()) {
            Baggage bag = hold.pop();
            if (!bag.ownerId.equals(ownerId)) {
                keep.push(bag);
            }
        }
        // A second reversal puts the remaining bags back in order.
        while (!keep.isEmpty()) {
            hold.push(keep.pop());
        }
    }

    private Stack<Baggage> copyStack(Stack<Baggage> original) {
        Stack<Baggage> result = new Stack<>();
        ArrayList<Baggage> bags = original.items();
        for (int i = bags.size() - 1; i >= 0; i--) {
            result.push(bags.get(i).copy());
        }
        return result;
    }

    public Flight copy() {
        Flight result = new Flight(number, destination, slot, priority, gate);
        result.status = status;
        for (Baggage bag : hall.items()) {
            result.hall.enqueue(bag.copy());
        }
        for (Baggage bag : atGate.items()) {
            result.atGate.enqueue(bag.copy());
        }
        result.hold = copyStack(hold);
        result.arrivals = copyStack(arrivals);
        for (Baggage bag : delivered) {
            result.delivered.add(bag.copy());
        }
        return result;
    }
}
