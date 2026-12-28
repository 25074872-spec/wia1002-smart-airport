public class Baggage {  // One object represents one bag, even when several bags share an owner.
    final String id;  // Each bag gets a label such as B1 or B2.
    final String ownerId;  // Match the passenger by ID when removing their bags.
    final String flightNumber;  // Use the owner's flight number.
    final String gate;  // The destination gate stays the same during routing.
    String status = "Waiting";  // A bag can be waiting in the hall or at the gate.
    // The airport supplies the label, owner and destination at check-in.
    public Baggage(String id, String ownerId, String flightNumber, String gate) {
        this.id = id;  // Keep this label through loading and delivery.
        this.ownerId = ownerId;  // Two bags from one passenger share the same owner ID.
        this.flightNumber = flightNumber;
        this.gate = gate;  // The gate tells us where to send this bag.
    }

    public Baggage copy() {  // Keep a separate bag for undo.
        Baggage bag = new Baggage(id, ownerId, flightNumber, gate);  // Defaults to Waiting.
        bag.status = status;  // Preserve Loaded or Delivered as well.
        return bag;  // Later changes to the original cannot change this copy.
    }

    public String toString() {  // Show the owner and destination alongside the bag's status.
        return id + "  Owner " + ownerId + "  " + flightNumber + "  " + gate + "  " + status;
    }
}
