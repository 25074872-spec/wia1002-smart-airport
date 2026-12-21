public class Baggage {
    final String id;
    final String ownerId;
    final String flightNumber;
    final String gate;
    String status = "Waiting";

    public Baggage(String id, String ownerId, String flightNumber, String gate) {
        this.id = id;
        this.ownerId = ownerId;
        this.flightNumber = flightNumber;
        this.gate = gate;
    }

    public Baggage copy() {
        Baggage bag = new Baggage(id, ownerId, flightNumber, gate);
        bag.status = status;
        return bag;
    }

    public String toString() {
        return id + "  Owner " + ownerId + "  " + flightNumber + "  " + gate + "  " + status;
    }
}
