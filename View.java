import java.util.ArrayList;  // Holds the bags to print in their current order.
import java.util.Locale;  // Use the same case rules as Main when matching names.

public class View {  // These methods read the airport without changing it.
    public static void passengers(Airport airport, String name, String number) {  // Apply filters.
        int count = 0;  // Count only passengers who pass both filters.
        for (Passenger person : airport.passengers.values()) {  // A partial name is enough.
            boolean sameName = person.name.toUpperCase(Locale.ROOT).contains(name);
            boolean sameFlight = number.isEmpty() || person.flightNumber.equals(number);
            if (sameName && sameFlight) {  // Both filters must match. Empty filters match all.
                System.out.println(person);  // Passenger.toString formats the record.
                count++;  // Count this match once.
            }
        }
        if (count == 0) {  // A zero count also covers an empty passenger map.
            System.out.println("No matching passengers.");
        }
    }

    public static void flights(Airport airport, String status) {  // An empty status means all.
        int count = 0;
        for (Flight flight : airport.flights.values()) {  // Keep registration order.
            if (status.isEmpty() || flight.status.equalsIgnoreCase(status)) {  // Ignore case.
                System.out.println(flight);
                count++;  // Count only the flights we printed.
            }
        }
        if (count == 0) {  // Report an empty result only after checking every flight.
            System.out.println("No matching flights.");
        }
    }

    private static void bags(String place, ArrayList<Baggage> items) {  // Label each group.
        for (Baggage bag : items) {  // Keep the order supplied by the queue, stack or list.
            System.out.println(place + "  " + bag);  // Use the bag details from toString().
        }
    }

    public static void waitingBags(Airport airport) {  // Count bags still waiting to load.
        int total = 0;
        for (Flight flight : airport.flights.values()) {  // Each flight has two waiting queues.
            bags("Hall", flight.hall.items());  // List bags still in the hall.
            bags("Gate", flight.atGate.items());  // Include bags already at the gate.
            total += flight.hall.size() + flight.atGate.size();  // Exclude bags on the plane.
        }
        System.out.println("Waiting to load " + total);
    }

    public static void flightDetails(Flight flight) {  // Show all bags for a single flight.
        if (flight == null) {  // A number lookup can fail.
            System.out.println("Flight not found.");
            return;  // Stop before trying to read a field on null.
        }
        System.out.println(flight);  // Print the flight record before its bags.
        bags("Hall", flight.hall.items());  // Show the front of each queue first.
        bags("Gate", flight.atGate.items());
        bags("Hold", flight.hold.items());  // Show the top of each stack first.
        bags("Arrivals", flight.arrivals.items());  // These bags still need collecting.
        bags("Claimed", flight.delivered);  // Keep claimed bags in collection order.
    }

    public static void dispatchOrder(Airport airport) {  // Show who is waiting in priority order.
        System.out.println("Dispatch order for waiting flights");
        int position = 1;  // Start numbering flights at one.
        for (Flight flight : airport.waiting.items()) {  // Use the queue's existing order.
            System.out.println(position + ". " + flight);
            position++;  // Advance only when a flight was printed.
        }
        if (position == 1) {  // If nothing printed, the counter never moved.
            System.out.println("No waiting flights.");
        }
    }
}
