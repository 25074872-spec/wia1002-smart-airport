public class Passenger {  // One check-in record per passenger.
    final String id;  // Unique key in the airport's passenger map.
    final String name;  // Two passengers can share a name.
    final String flightNumber;  // Use this number to look up the current flight.
    final int bagCount;  // Count at check-in, even after the bags are claimed.
    final int order;  // The first passenger to check in gets 1.
    // All five fields stay fixed after check-in.
    public Passenger(String id, String name, String flightNumber, int bagCount, int order) {
        this.id = id;  // "this.id" is the field. The other "id" is the argument.
        this.name = name;  // Keep the original spelling for display.
        this.flightNumber = flightNumber;  // Keep the booking even if the flight changes status.
        this.bagCount = bagCount;  // Zero means the passenger has no checked bags.
        this.order = order;  // Removing another passenger does not change this number.
    }

    public String toString() {  // println uses this text when it prints a passenger.
        return "#" + order + "  " + id + "  " + name + "  " + flightNumber  // Show order first.
                + "  Bags " + bagCount;
    }
}
