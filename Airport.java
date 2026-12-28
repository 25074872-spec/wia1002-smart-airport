import java.util.ArrayList;  // Take a snapshot of the passenger list before deleting entries.
import java.util.HashMap;  // Use IDs and gate names as lookup keys.
import java.util.LinkedHashMap;  // Keep passengers and flights in registration order.

public class Airport {  // Coordinate flights, passengers and baggage at one airport.
    TerminalMap map = new TerminalMap();  // All flights share this terminal map.
    HashMap<String, Passenger> passengers = new LinkedHashMap<>();  // ID to passenger.
    HashMap<String, Flight> flights = new LinkedHashMap<>();  // Number to flight.
    FlightQueue waiting = new FlightQueue();  // Order flights by priority, then slot.
    HashMap<String, String> busyGates = new HashMap<>();  // Gate name to flight number.
    int nextPassenger = 1;  // The next check-in gets this sequence number.
    int nextBag = 1;  // Use one bag counter across all flights.

    public Airport() {  // Even an empty airport needs a starting point.
        map.addLocation("HALL");  // All baggage routes start here.
    }

    public void addExamples() {  // Add a small map and three flights for testing.
        map.addLocation("COUNTER");  // Register the locations before connecting them.
        map.addLocation("SECURITY");
        map.addLocation("A1");
        map.addLocation("C3");
        map.addRoute("COUNTER", "HALL", 1);  // Travel times are in minutes.
        map.addRoute("HALL", "A1", 9);  // This direct route takes nine minutes.
        map.addRoute("HALL", "SECURITY", 2);  // The alternative route starts here.
        map.addRoute("SECURITY", "A1", 3);  // The second leg makes five minutes in total.
        map.addRoute("HALL", "C3", 4);  // C3 is a second gate, independent of A1.
        addFlight(new Flight("AK101", "Penang", 1, 2, "C3"));  // Normal priority.
        addFlight(new Flight("MH300", "Kuching", 3, 1, "A1"));  // Shares A1 with MH200.
        addFlight(new Flight("MH200", "Langkawi", 2, 1, "A1"));  // Earlier urgent flight.
    }

    private boolean error(String message) {  // Print the reason and signal failure.
        System.out.println(message);
        return false;  // A failed request adds nothing to the undo stack.
    }

    public boolean addFlight(Flight flight) {  // Register the flight in two places.
        if (flights.containsKey(flight.number)) {  // A number must identify just one flight.
            return error("Flight number already exists.");
        }
        if (!map.has(flight.gate)) {  // The gate must exist. It may still be busy.
            return error("Add that gate to the map first.");
        }
        if (flight.slot < 1 || flight.priority < 1 || flight.priority > 2) {  // Validate both.
            return error("Use a positive slot and priority 1 or 2.");
        }
        flights.put(flight.number, flight);  // Store the flight for searches.
        waiting.add(flight);  // The queue and the lookup table share this flight.
        System.out.println("Added " + flight);
        return true;  // The caller can now save the old airport for undo.
    }
    // Check the whole request before creating a passenger or a bag.
    public boolean checkIn(String id, String name, String number, int count) {
        if (passengers.containsKey(id)) {  // IDs must be unique, even across flights.
            return error("Passenger ID already exists.");
        }
        Flight flight = flights.get(number);  // A missing flight number returns null.
        if (flight == null || !flight.status.equals("Waiting")) {  // Check null first.
            return error("Choose a waiting flight for check-in.");
        }
        if (count < 0 || count > 20) {  // Allow passengers to travel without checked bags.
            return error("Use 0 to 20 bags per passenger.");
        }

        Passenger person = new Passenger(id, name, number, count, nextPassenger);  // Save order.
        nextPassenger++;  // Reserve the next number for the next person.
        passengers.put(id, person);  // Use the ID so we can find this passenger quickly.
        System.out.println("Checked in " + person);
        for (int i = 0; i < count; i++) {  // Make one bag for each piece checked in.
            Baggage bag = new Baggage("B" + nextBag, id, number, flight.gate);  // One ID per bag.
            nextBag++;  // Zero bags leave this counter unchanged.
            flight.hall.enqueue(bag);  // Join the back of this flight's hall queue.
            System.out.println(bag);
        }
        return true;  // A passenger with no bags still checked in successfully.
    }

    public boolean assignNext() {  // Pick the first waiting flight that has a free gate.
        for (Flight flight : waiting.items()) {  // Read a copy of the order so removal is safe.
            if (busyGates.containsKey(flight.gate)) {  // Skip this flight if its gate is busy.
                System.out.println(flight.number + " waits. " + flight.gate
                        + " is in use by " + busyGates.get(flight.gate) + ".");
            } else {
                waiting.remove(flight);  // Leave skipped flights in their original order.
                flight.status = "Boarding";  // The flight now owns a gate and check-in closes.
                busyGates.put(flight.gate, flight.number);  // Reserve the gate.
                System.out.println("Now boarding " + flight);
                return true;  // Stop after assigning one flight.
            }
        }
        return error("No waiting flight has a free gate.");
    }

    private boolean boarding(Flight flight) {  // Check the flight and its state together.
        return flight != null && flight.status.equals("Boarding");  // Check for null first.
    }

    public boolean route(String number) {  // Route all bags on this flight along one path.
        Flight flight = flights.get(number);
        if (!boarding(flight)) {  // Only a boarding flight has a reserved gate.
            return error("Choose a boarding flight.");
        }
        if (flight.hall.isEmpty()) {  // Avoid a path search when there are no bags to move.
            return error("No bags waiting in the hall.");
        }
        String path = map.shortestPath("HALL", flight.gate);  // Find one path for all bags.
        if (path == null) {  // A gate can exist without a route to it.
            return error("No route to this gate. The bags stay in the hall.");
        }
        System.out.println("Fastest route for " + number);  // Show the path before moving bags.
        System.out.println(path);
        flight.routeBags();  // Move the bags only after a successful search.
        return true;
    }

    public boolean load(String number) {  // Load every bag waiting at this gate.
        Flight flight = flights.get(number);
        if (!boarding(flight)) {  // Keep the hold closed until boarding starts.
            return error("Choose a boarding flight.");
        }
        if (flight.atGate.isEmpty()) {  // At least one bag must be ready to load.
            return error("No bags at the gate. Route the bags first.");
        }
        flight.loadBags();  // Move the gate queue into the hold.
        System.out.println("Top of hold " + flight.hold.peek().id);  // peek keeps the bag on top.
        return true;
    }

    public boolean unload(String number) {  // The same command handles two stages of the trip.
        Flight flight = flights.get(number);
        if (boarding(flight) && !flight.hold.isEmpty()) {  // Before takeoff, check the hold.
            flight.unloadAtGate();  // Return one bag to the gate for reloading.
            return true;
        }
        if (flight != null && !flight.arrivals.isEmpty()) {  // After takeoff, check arrivals.
            flight.deliverOne();  // Give one bag to its owner.
            return true;
        }
        return error("No loaded bag to unload for this flight.");
    }

    public boolean depart(String number) {  // Release a gate only after all bags are loaded.
        Flight flight = flights.get(number);
        if (!boarding(flight)) {  // Only a boarding flight can depart.
            return error("Choose a boarding flight.");
        }
        if (!flight.hall.isEmpty() || !flight.atGate.isEmpty()) {  // Both queues must be empty.
            return error("Load all bags before departure.");
        }
        flight.depart();  // Move the loaded stack to arrivals.
        busyGates.remove(flight.gate);  // Another flight may now use this gate.
        System.out.println(number + " departed. Gate " + flight.gate + " is free.");
        System.out.println("Bags at destination " + flight.arrivals.size());
        return true;  // Keep the flight record so passengers can collect bags.
    }

    public boolean cancel(String number) {  // Cancel a waiting or boarding flight.
        Flight flight = flights.get(number);
        if (flight == null || flight.status.equals("Cancelled")  // Check for null first.
                || flight.status.equals("Departed")) {  // A flight that left cannot be cancelled.
            return error("Only a waiting or boarding flight can be cancelled.");
        }
        if (boarding(flight)) {  // Only a boarding flight owns its gate.
            busyGates.remove(flight.gate);  // Free the gate for the next flight.
        } else {
            waiting.remove(flight);  // A waiting flight has no gate to release.
        }
        int bags = flight.hall.size() + flight.atGate.size() + flight.hold.size();  // Count first.
        flight.hall = new Queue<>();  // Drop bags still waiting in the hall.
        flight.atGate = new Queue<>();  // Clear the bags waiting at the gate.
        flight.hold = new Stack<>();  // Clear the loaded bags too.
        flight.status = "Cancelled";  // Keep the cancelled flight visible in searches.

        // Use a separate list because we remove entries from the map.
        int removed = 0;  // Count only passengers booked on this flight.
        for (Passenger person : new ArrayList<>(passengers.values())) {  // Scan the copy safely.
            if (person.flightNumber.equals(number)) {  // Leave other flights' passengers alone.
                passengers.remove(person.id);  // Delete the matching entry in the map.
                removed++;  // Count one passenger regardless of bag count.
            }
        }
        System.out.println(number + " cancelled. Passengers removed " + removed);
        System.out.println("Bags released " + bags);
        return true;
    }

    public boolean removePassenger(String id) {  // Keep the flight and its other passengers.
        Passenger person = passengers.get(id);  // Look up the passenger by the exact ID.
        if (person == null) {  // Stop before reading a missing passenger's flight number.
            return error("Passenger not found.");
        }
        Flight flight = flights.get(person.flightNumber);  // Find the booked flight.
        if (flight.status.equals("Departed")) {  // Keep records once the flight has left.
            return error("This passenger has already departed.");
        }
        flight.removeBags(id);  // Clear this owner's bags from the hall, gate and hold.
        passengers.remove(id);  // The booking can now be removed safely.
        System.out.println("Removed " + id + ". Bags released " + person.bagCount);
        return true;
    }

    public Airport copy() {  // Capture the airport just before a possible change.
        Airport result = new Airport();  // Build a separate airport for the undo stack.
        result.map = map.copy();  // Copy each location's list of neighbours.
        result.nextPassenger = nextPassenger;  // Undo restores the check-in order counter too.
        result.nextBag = nextBag;  // An undone check-in should not leave a gap in bag IDs.
        result.busyGates.putAll(busyGates);  // Keys and values here are immutable strings.
        // Passenger details never change, but a flight can change status.
        result.passengers.putAll(passengers);  // Share the fixed passenger records.
        for (Flight flight : flights.values()) {  // Include waiting, boarding and past flights.
            Flight duplicate = flight.copy();  // Give each copy its own bags.
            result.flights.put(duplicate.number, duplicate);  // Keep the same lookup key.
        }
        result.waiting = waiting.copy(result.flights);  // Link the queue to the new map.
        return result;  // The history stack itself stays in Main.
    }
}
