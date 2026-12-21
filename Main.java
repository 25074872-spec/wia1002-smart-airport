import java.util.Locale;
import java.util.Scanner;

public class Main {
    private static Scanner input = new Scanner(System.in);
    private static Airport airport = new Airport();
    private static Stack<Airport> history = new Stack<>();

    private static String read(String prompt) {
        while (true) {
            System.out.print(prompt + " > ");
            if (!input.hasNextLine()) {
                System.exit(0);
            }
            String answer = input.nextLine().trim();
            if (!answer.isEmpty()) {
                return answer;
            }
            System.out.println("Please enter a value.");
        }
    }

    private static String code(String prompt) {
        return read(prompt).toUpperCase(Locale.ROOT);
    }

    private static int number(String prompt, int min, int max) {
        while (true) {
            String answer = read(prompt);
            try {
                int value = Integer.parseInt(answer);
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
                continue;
            }
            System.out.println("Enter a number from " + min + " to " + max + ".");
        }
    }

    private static void menu() {
        System.out.println();
        System.out.println("AIRPORT MENU");
        System.out.println(" 1  Terminal map         8  Unload last bag");
        System.out.println(" 2  Add flight           9  Depart flight");
        System.out.println(" 3  Check in            10  Cancel flight");
        System.out.println(" 4  View records        11  Remove passenger");
        System.out.println(" 5  Assign next flight  12  Undo last change");
        System.out.println(" 6  Route bags          13  Search");
        System.out.println(" 7  Load bags            0  Exit");
    }

    private static boolean terminal() {
        System.out.println("1 Add location   2 Add route   3 Show map   4 Find path");
        int choice = number("Map option", 1, 4);
        if (choice == 1) {
            String name = code("Location");
            if (airport.map.addLocation(name)) {
                System.out.println("Added " + name);
                return true;
            }
            System.out.println("Location already exists.");
        } else if (choice == 2) {
            String from = code("From");
            String to = code("To");
            int minutes = number("Travel time in minutes", 1, Integer.MAX_VALUE);
            if (airport.map.addRoute(from, to, minutes)) {
                System.out.println("Added " + from + " <-> " + to + " (" + minutes + " min)");
                return true;
            }
            System.out.println("Use two different existing locations with no direct route.");
        } else if (choice == 3) {
            airport.map.show();
        } else {
            String path = airport.map.shortestPath(code("From"), code("To"));
            if (path == null) {
                System.out.println("No route found. Check both locations and their links.");
            } else {
                System.out.println(path);
            }
        }
        return false;
    }

    private static boolean newFlight() {
        String flight = code("Flight number");
        String destination = read("Destination");
        int slot = number("Departure slot (earlier is smaller)", 1, Integer.MAX_VALUE);
        int priority = number("Priority (1 urgent, 2 normal)", 1, 2);
        String gate = code("Gate name");
        return airport.addFlight(new Flight(flight, destination, slot, priority, gate));
    }

    private static boolean checkIn() {
        String id = code("Passenger ID");
        String name = read("Name");
        String flight = code("Flight number");
        int count = number("Number of bags (0 to 20)", 0, 20);
        return airport.checkIn(id, name, flight, count);
    }

    private static void byStatus() {
        String status = read("Status (Waiting, Boarding, Departed, Cancelled)");
        View.flights(airport, status);
    }

    private static void view() {
        System.out.println("1 Passengers   2 Flights   3 Flights by status");
        System.out.println("4 Waiting bags   5 Dispatch order");
        int option = number("View option", 1, 5);
        switch (option) {
            case 1: View.passengers(airport, "", ""); break;
            case 2: View.flights(airport, ""); break;
            case 3: byStatus(); break;
            case 4: View.waitingBags(airport); break;
            case 5: View.dispatchOrder(airport); break;
        }
    }

    private static void search() {
        System.out.println("1 Passenger ID   2 Name   3 Passengers on a flight");
        System.out.println("4 Flight number and bags   5 Flight status");
        int option = number("Search option", 1, 5);
        switch (option) {
            case 1:
                Passenger person = airport.passengers.get(code("Passenger ID"));
                if (person == null) {
                    System.out.println("Passenger not found.");
                } else {
                    System.out.println(person);
                }
                break;
            case 2: View.passengers(airport, code("Part of name"), ""); break;
            case 3: View.passengers(airport, "", code("Flight number")); break;
            case 4: View.flightDetails(airport.flights.get(code("Flight number"))); break;
            case 5: byStatus(); break;
        }
    }

    private static boolean change(int choice) {
        switch (choice) {
            case 1: return terminal();
            case 2: return newFlight();
            case 3: return checkIn();
            case 5: return airport.assignNext();
            case 6: return airport.route(code("Flight number"));
            case 7: return airport.load(code("Flight number"));
            case 8: return airport.unload(code("Flight number"));
            case 9: return airport.depart(code("Flight number"));
            case 10: return airport.cancel(code("Flight number"));
            case 11: return airport.removePassenger(code("Passenger ID"));
            default: return false;
        }
    }

    public static void main(String[] args) {
        System.out.println("Smart Airport Baggage & Flight Dispatch System");
        System.out.println("1 Sample map and flights   2 Start with HALL only");
        if (number("Start", 1, 2) == 1) {
            airport.addExamples();
        }
        while (true) {
            menu();
            int choice = number("Choice", 0, 13);
            if (choice == 0) {
                System.out.println("Goodbye.");
                break;
            } else if (choice == 4) {
                view();
            } else if (choice == 13) {
                search();
            } else if (choice == 12) {
                if (history.isEmpty()) {
                    System.out.println("Nothing to undo.");
                } else {
                    airport = history.pop();
                    System.out.println("Last change undone.");
                }
            } else {
                // Save the old state only when something actually changes.
                Airport before = airport.copy();
                if (change(choice)) {
                    history.push(before);
                    if (history.size() > 10) {
                        history.forgetOldest();
                    }
                }
            }
        }
    }
}
