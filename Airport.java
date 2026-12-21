import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;

public class Airport {
    TerminalMap map = new TerminalMap();
    HashMap<String, Passenger> passengers = new LinkedHashMap<>();
    HashMap<String, Flight> flights = new LinkedHashMap<>();
    FlightQueue waiting = new FlightQueue();
    HashMap<String, String> busyGates = new HashMap<>();
    int nextPassenger = 1;
    int nextBag = 1;

    public Airport() {
        map.addLocation("HALL");
    }

    public void addExamples() {
        map.addLocation("COUNTER");
        map.addLocation("SECURITY");
        map.addLocation("A1");
        map.addLocation("C3");
        map.addRoute("COUNTER", "HALL", 1);
        map.addRoute("HALL", "A1", 9);
        map.addRoute("HALL", "SECURITY", 2);
        map.addRoute("SECURITY", "A1", 3);
        map.addRoute("HALL", "C3", 4);
        addFlight(new Flight("AK101", "Penang", 1, 2, "C3"));
        addFlight(new Flight("MH300", "Kuching", 3, 1, "A1"));
        addFlight(new Flight("MH200", "Langkawi", 2, 1, "A1"));
    }

    private boolean error(String message) {
        System.out.println(message);
        return false;
    }

    public boolean addFlight(Flight flight) {
        if (flights.containsKey(flight.number)) {
            return error("Flight number already exists.");
        }
        if (!map.has(flight.gate)) {
            return error("Add that gate to the map first.");
        }
        if (flight.slot < 1 || flight.priority < 1 || flight.priority > 2) {
            return error("Use a positive slot and priority 1 or 2.");
        }
        flights.put(flight.number, flight);
        waiting.add(flight);
        System.out.println("Added " + flight);
        return true;
    }

    public boolean checkIn(String id, String name, String number, int count) {
        if (passengers.containsKey(id)) {
            return error("Passenger ID already exists.");
        }
        Flight flight = flights.get(number);
        if (flight == null || !flight.status.equals("Waiting")) {
            return error("Choose a waiting flight for check-in.");
        }
        if (count < 0 || count > 20) {
            return error("Use 0 to 20 bags per passenger.");
        }

        Passenger person = new Passenger(id, name, number, count, nextPassenger);
        nextPassenger++;
        passengers.put(id, person);
        System.out.println("Checked in " + person);
        for (int i = 0; i < count; i++) {
            Baggage bag = new Baggage("B" + nextBag, id, number, flight.gate);
            nextBag++;
            flight.hall.enqueue(bag);
            System.out.println(bag);
        }
        return true;
    }

    public boolean assignNext() {
        for (Flight flight : waiting.items()) {
            if (busyGates.containsKey(flight.gate)) {
                System.out.println(flight.number + " waits. " + flight.gate
                        + " is in use by " + busyGates.get(flight.gate) + ".");
            } else {
                waiting.remove(flight);
                flight.status = "Boarding";
                busyGates.put(flight.gate, flight.number);
                System.out.println("Now boarding " + flight);
                return true;
            }
        }
        return error("No waiting flight has a free gate.");
    }

    private boolean boarding(Flight flight) {
        return flight != null && flight.status.equals("Boarding");
    }

    public boolean route(String number) {
        Flight flight = flights.get(number);
        if (!boarding(flight)) {
            return error("Choose a boarding flight.");
        }
        if (flight.hall.isEmpty()) {
            return error("No bags waiting in the hall.");
        }
        String path = map.shortestPath("HALL", flight.gate);
        if (path == null) {
            return error("No route to this gate. The bags stay in the hall.");
        }
        System.out.println("Fastest route for " + number);
        System.out.println(path);
        flight.routeBags();
        return true;
    }

    public boolean load(String number) {
        Flight flight = flights.get(number);
        if (!boarding(flight)) {
            return error("Choose a boarding flight.");
        }
        if (flight.atGate.isEmpty()) {
            return error("No bags at the gate. Route the bags first.");
        }
        flight.loadBags();
        System.out.println("Top of hold " + flight.hold.peek().id);
        return true;
    }

    public boolean unload(String number) {
        Flight flight = flights.get(number);
        if (boarding(flight) && !flight.hold.isEmpty()) {
            flight.unloadAtGate();
            return true;
        }
        if (flight != null && !flight.arrivals.isEmpty()) {
            flight.deliverOne();
            return true;
        }
        return error("No loaded bag to unload for this flight.");
    }

    public boolean depart(String number) {
        Flight flight = flights.get(number);
        if (!boarding(flight)) {
            return error("Choose a boarding flight.");
        }
        if (!flight.hall.isEmpty() || !flight.atGate.isEmpty()) {
            return error("Load all bags before departure.");
        }
        flight.depart();
        busyGates.remove(flight.gate);
        System.out.println(number + " departed. Gate " + flight.gate + " is free.");
        System.out.println("Bags at destination " + flight.arrivals.size());
        return true;
    }

    public boolean cancel(String number) {
        Flight flight = flights.get(number);
        if (flight == null || flight.status.equals("Cancelled")
                || flight.status.equals("Departed")) {
            return error("Only a waiting or boarding flight can be cancelled.");
        }
        if (boarding(flight)) {
            busyGates.remove(flight.gate);
        } else {
            waiting.remove(flight);
        }
        int bags = flight.hall.size() + flight.atGate.size() + flight.hold.size();
        flight.hall = new Queue<>();
        flight.atGate = new Queue<>();
        flight.hold = new Stack<>();
        flight.status = "Cancelled";

        // Use a separate list because we remove entries from the map.
        int removed = 0;
        for (Passenger person : new ArrayList<>(passengers.values())) {
            if (person.flightNumber.equals(number)) {
                passengers.remove(person.id);
                removed++;
            }
        }
        System.out.println(number + " cancelled. Passengers removed " + removed);
        System.out.println("Bags released " + bags);
        return true;
    }

    public boolean removePassenger(String id) {
        Passenger person = passengers.get(id);
        if (person == null) {
            return error("Passenger not found.");
        }
        Flight flight = flights.get(person.flightNumber);
        if (flight.status.equals("Departed")) {
            return error("This passenger has already departed.");
        }
        flight.removeBags(id);
        passengers.remove(id);
        System.out.println("Removed " + id + ". Bags released " + person.bagCount);
        return true;
    }

    public Airport copy() {
        Airport result = new Airport();
        result.map = map.copy();
        result.nextPassenger = nextPassenger;
        result.nextBag = nextBag;
        result.busyGates.putAll(busyGates);
        // Passenger details never change, but a flight can change status.
        result.passengers.putAll(passengers);
        for (Flight flight : flights.values()) {
            Flight duplicate = flight.copy();
            result.flights.put(duplicate.number, duplicate);
        }
        result.waiting = waiting.copy(result.flights);
        return result;
    }
}
