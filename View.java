import java.util.ArrayList;
import java.util.Locale;

public class View {
    public static void passengers(Airport airport, String name, String number) {
        int count = 0;
        for (Passenger person : airport.passengers.values()) {
            boolean sameName = person.name.toUpperCase(Locale.ROOT).contains(name);
            boolean sameFlight = number.isEmpty() || person.flightNumber.equals(number);
            if (sameName && sameFlight) {
                System.out.println(person);
                count++;
            }
        }
        if (count == 0) {
            System.out.println("No matching passengers.");
        }
    }

    public static void flights(Airport airport, String status) {
        int count = 0;
        for (Flight flight : airport.flights.values()) {
            if (status.isEmpty() || flight.status.equalsIgnoreCase(status)) {
                System.out.println(flight);
                count++;
            }
        }
        if (count == 0) {
            System.out.println("No matching flights.");
        }
    }

    private static void bags(String place, ArrayList<Baggage> items) {
        for (Baggage bag : items) {
            System.out.println(place + "  " + bag);
        }
    }

    public static void waitingBags(Airport airport) {
        int total = 0;
        for (Flight flight : airport.flights.values()) {
            bags("Hall", flight.hall.items());
            bags("Gate", flight.atGate.items());
            total += flight.hall.size() + flight.atGate.size();
        }
        System.out.println("Waiting to load " + total);
    }

    public static void flightDetails(Flight flight) {
        if (flight == null) {
            System.out.println("Flight not found.");
            return;
        }
        System.out.println(flight);
        bags("Hall", flight.hall.items());
        bags("Gate", flight.atGate.items());
        bags("Hold", flight.hold.items());
        bags("Arrivals", flight.arrivals.items());
        bags("Claimed", flight.delivered);
    }

    public static void dispatchOrder(Airport airport) {
        System.out.println("Dispatch order for waiting flights");
        int position = 1;
        for (Flight flight : airport.waiting.items()) {
            System.out.println(position + ". " + flight);
            position++;
        }
        if (position == 1) {
            System.out.println("No waiting flights.");
        }
    }
}
