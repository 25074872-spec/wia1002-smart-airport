public class Passenger {
    final String id;
    final String name;
    final String flightNumber;
    final int bagCount;
    final int order;

    public Passenger(String id, String name, String flightNumber, int bagCount, int order) {
        this.id = id;
        this.name = name;
        this.flightNumber = flightNumber;
        this.bagCount = bagCount;
        this.order = order;
    }

    public String toString() {
        return "#" + order + "  " + id + "  " + name + "  " + flightNumber
                + "  Bags " + bagCount;
    }
}
