import java.util.Locale;  // Use consistent rules when converting codes to uppercase.
import java.util.Scanner;  // Read keyboard input one line at a time.

public class Main {  // Direct menu choices to the airport methods.
    private static Scanner input = new Scanner(System.in);  // One scanner handles every prompt.
    private static Airport airport = new Airport();  // The current airport can change on undo.
    private static Stack<Airport> history = new Stack<>();  // Keep old states, newest first.

    private static String read(String prompt) {  // Keep asking until the line has some text.
        while (true) {  // Ask again until the input is usable.
            System.out.print(prompt + " > ");  // Keep the answer beside the prompt.
            if (!input.hasNextLine()) {  // Stop safely if the input stream ends.
                System.exit(0);  // End the program instead of reading a missing line.
            }
            String answer = input.nextLine().trim();  // Trim the ends and keep spaces in names.
            if (!answer.isEmpty()) {  // A blank answer cannot become a name or an ID.
                return answer;  // Return the first usable line.
            }
            System.out.println("Please enter a value.");
        }
    }

    private static String code(String prompt) {  // Use uppercase IDs and flight numbers.
        return read(prompt).toUpperCase(Locale.ROOT);  // Treat mh200 and MH200 as one code.
    }

    private static int number(String prompt, int min, int max) {  // Both limits are inclusive.
        while (true) {
            String answer = read(prompt);  // Read a whole line so no newline is left behind.
            try {  // Conversion can fail if the text is not an integer.
                int value = Integer.parseInt(answer);  // For example, "2" becomes 2.
                if (value >= min && value <= max) {  // Accept the endpoints as well.
                    return value;  // Let the caller use the validated number.
                }
            } catch (NumberFormatException e) {  // A number can also be too large for int.
                System.out.println("Please enter a whole number.");
                continue;  // Retry without printing the range message too.
            }
            System.out.println("Enter a number from " + min + " to " + max + ".");
        }
    }

    private static void menu() {  // Only print the options. The main loop reads the choice.
        System.out.println();  // Leave a gap after the previous result.
        System.out.println("AIRPORT MENU");
        System.out.println(" 1  Terminal map         8  Unload last bag");
        System.out.println(" 2  Add flight           9  Depart flight");
        System.out.println(" 3  Check in            10  Cancel flight");
        System.out.println(" 4  View records        11  Remove passenger");
        System.out.println(" 5  Assign next flight  12  Undo last change");
        System.out.println(" 6  Route bags          13  Search");
        System.out.println(" 7  Load bags            0  Exit");
    }

    private static boolean terminal() {  // Return true only when the map changes.
        System.out.println("1 Add location   2 Add route   3 Show map   4 Find path");
        int choice = number("Map option", 1, 4);  // This choice belongs to the map submenu.
        if (choice == 1) {  // Add a location before connecting it to any roads.
            String name = code("Location");  // Use uppercase names as map keys.
            if (airport.map.addLocation(name)) {  // The map checks for duplicates.
                System.out.println("Added " + name);
                return true;  // Only a new location needs an undo record.
            }
            System.out.println("Location already exists.");
        } else if (choice == 2) {
            String from = code("From");  // Read the starting point first.
            String to = code("To");  // A two-way road also allows the return trip.
            int minutes = number("Travel time in minutes", 1, Integer.MAX_VALUE);  // Positive only.
            if (airport.map.addRoute(from, to, minutes)) {  // The map checks both endpoints.
                System.out.println("Added " + from + " <-> " + to + " (" + minutes + " min)");
                return true;  // Report a change only after both edges are stored.
            }
            System.out.println("Use two different existing locations with no direct route.");
        } else if (choice == 3) {
            airport.map.show();  // Display the neighbour lists without moving any bags.
        } else {
            String path = airport.map.shortestPath(code("From"), code("To"));  // From comes first.
            if (path == null) {  // Either a location is missing or the two are disconnected.
                System.out.println("No route found. Check both locations and their links.");
            } else {
                System.out.println(path);  // The result already includes the total travel time.
            }
        }
        return false;  // A read-only query or failed edit leaves the map unchanged.
    }

    private static boolean newFlight() {  // The constructor expects the slot before the priority.
        String flight = code("Flight number");  // Use the same case as flight searches.
        String destination = read("Destination");  // Keep the city's original spelling.
        int slot = number("Departure slot (earlier is smaller)", 1, Integer.MAX_VALUE);
        int priority = number("Priority (1 urgent, 2 normal)", 1, 2);  // 1 means urgent.
        String gate = code("Gate name");  // The airport checks that this location exists.
        return airport.addFlight(new Flight(flight, destination, slot, priority, gate));
    }

    private static boolean checkIn() {  // Gather the details for one passenger.
        String id = code("Passenger ID");  // The ID becomes the passenger map key.
        String name = read("Name");  // Preserve spaces and capital letters in the name.
        String flight = code("Flight number");  // The flight must still be waiting.
        int count = number("Number of bags (0 to 20)", 0, 20);  // Zero bags is valid.
        return airport.checkIn(id, name, flight, count);  // Pass the validated input on.
    }

    private static void byStatus() {  // Both view and search can filter flights by status.
        String status = read("Status (Waiting, Boarding, Departed, Cancelled)");
        View.flights(airport, status);  // View compares the status without regard to case.
    }

    private static void view() {  // Display records without creating an undo entry.
        System.out.println("1 Passengers   2 Flights   3 Flights by status");
        System.out.println("4 Waiting bags   5 Dispatch order");
        int option = number("View option", 1, 5);  // Use a separate choice for this submenu.
        switch (option) {  // Run just one view, then return to the main loop.
            case 1: View.passengers(airport, "", ""); break;  // No name or flight filter.
            case 2: View.flights(airport, ""); break;  // An empty status includes every flight.
            case 3: byStatus(); break;  // Reuse the status filter.
            case 4: View.waitingBags(airport); break;  // Count the hall and gate queues.
            case 5: View.dispatchOrder(airport); break;  // Preview the dispatch order.
        }
    }

    private static void search() {  // Choose a lookup key or a filter.
        System.out.println("1 Passenger ID   2 Name   3 Passengers on a flight");
        System.out.println("4 Flight number and bags   5 Flight status");
        int option = number("Search option", 1, 5);  // Only search choices are valid here.
        switch (option) {
            case 1:  // A passenger ID identifies at most one person.
                Passenger person = airport.passengers.get(code("Passenger ID"));  // Average O(1).
                if (person == null) {  // Check for a missing key before printing.
                    System.out.println("Passenger not found.");
                } else {
                    System.out.println(person);  // Use the passenger's own display format.
                }
                break;  // Stop here even if there was no match.
            case 2: View.passengers(airport, code("Part of name"), ""); break;  // Any flight.
            case 3: View.passengers(airport, "", code("Flight number")); break;  // Any name.
            case 4: View.flightDetails(airport.flights.get(code("Flight number"))); break;
            case 5: byStatus(); break;  // Share the same filter as the view menu.
        }
    }

    private static boolean change(int choice) {  // Tell main whether to save an undo record.
        switch (choice) {  // Each return exits the method, so no break is needed.
            case 1: return terminal();  // The map menu includes both edits and queries.
            case 2: return newFlight();  // Build and register the flight.
            case 3: return checkIn();  // Create the passenger and any bags.
            case 5: return airport.assignNext();  // Skip flights whose gates are busy.
            case 6: return airport.route(code("Flight number"));  // Find a route, then move bags.
            case 7: return airport.load(code("Flight number"));  // Load the entire gate queue.
            case 8: return airport.unload(code("Flight number"));  // Unload just one bag.
            case 9: return airport.depart(code("Flight number"));  // Check both queues first.
            case 10: return airport.cancel(code("Flight number"));  // Clear linked bookings.
            case 11: return airport.removePassenger(code("Passenger ID"));  // One booking only.
            default: return false;  // No change to save.
        }
    }

    public static void main(String[] args) {  // The program starts here.
        System.out.println("Smart Airport Baggage & Flight Dispatch System");
        System.out.println("1 Sample map and flights   2 Start with HALL only");
        if (number("Start", 1, 2) == 1) {  // The airport already has HALL.
            airport.addExamples();  // Sample data is loaded before history starts.
        }
        while (true) {  // Keep handling choices until the user exits.
            menu();  // Print the options again after each action.
            int choice = number("Choice", 0, 13);  // Allow zero for exit.
            if (choice == 0) {  // Exit before copying or changing the airport.
                System.out.println("Goodbye.");
                break;  // Leave the main loop.
            } else if (choice == 4) {
                view();  // Viewing records leaves history untouched.
            } else if (choice == 13) {
                search();  // Searching does not add a snapshot.
            } else if (choice == 12) {
                if (history.isEmpty()) {  // Never pop an empty history stack.
                    System.out.println("Nothing to undo.");
                } else {
                    airport = history.pop();  // Restore the saved airport in one step.
                    System.out.println("Last change undone.");
                }
            } else {
                // Save the old state only when something actually changes.
                Airport before = airport.copy();  // Copy before trying the change.
                if (change(choice)) {  // Only successful changes return true.
                    history.push(before);  // Save the state from before this change.
                    if (history.size() > 10) {  // Allow up to ten undo steps.
                        history.forgetOldest();  // Discard the oldest snapshot.
                    }
                }
            }
        }
    }
}
