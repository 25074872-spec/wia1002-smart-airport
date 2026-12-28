import java.util.ArrayList;  // Each location has its own list of direct routes.
import java.util.Collections;  // reverse turns the path around for display.
import java.util.HashMap;  // Look up travel times and previous stops by name.
import java.util.LinkedHashMap;  // Remember the order in which we added places.

public class TerminalMap {  // A weighted graph of locations connected by two-way roads.
    private static class Edge {  // The list containing this edge gives the starting point.
        final String to;  // Name of the neighbouring location.
        final int minutes;  // Travel time along this one road.

        Edge(String to, int minutes) {  // The same road has a second edge for the return trip.
            this.to = to;  // Store just the neighbour's name.
            this.minutes = minutes;  // An existing road keeps its travel time.
        }
    }

    // LinkedHashMap prints the locations in the order we added them.
    private HashMap<String, ArrayList<Edge>> routes = new LinkedHashMap<>();  // Adjacency list.

    public boolean has(String name) {  // Check that the location has been registered.
        return routes.containsKey(name);  // A place may exist even if it has no roads.
    }

    public boolean addLocation(String name) {  // Add a new vertex to the map.
        if (has(name)) {  // Replacing an existing list would lose its roads.
            return false;
        }
        routes.put(name, new ArrayList<>());  // Start with no neighbours.
        return true;
    }
    // Each road needs two known, distinct locations and a positive travel time.
    public boolean addRoute(String from, String to, int minutes) {
        if (!has(from) || !has(to) || from.equals(to) || minutes <= 0) {  // Reject bad links.
            return false;
        }
        for (Edge edge : routes.get(from)) {  // Check only the roads leaving this location.
            if (edge.to.equals(to)) {  // A direct road to this neighbour already exists.
                return false;  // Keep the original travel time.
            }
        }
        // A cart can travel in either direction.
        routes.get(from).add(new Edge(to, minutes));  // Record the outward trip.
        routes.get(to).add(new Edge(from, minutes));  // Use the same time both ways.
        return true;  // Both ends now list each other.
    }

    public void show() {  // Visiting all locations and roads takes O(V + E) time.
        System.out.println("Neighbours and travel times in minutes");
        for (String place : routes.keySet()) {  // Print each starting point once.
            System.out.print(place + " ->");  // Stay on this line for its neighbours.
            for (Edge edge : routes.get(place)) {  // Visit only the roads from this location.
                System.out.print("  " + edge.to + " (" + edge.minutes + ")");
            }
            System.out.println();  // A location with no roads still gets a line.
        }
    }

    // Dijkstra's algorithm picks the nearest unfinished location each time.
    public String shortestPath(String start, String end) {  // Dijkstra takes O(V^2 + E) here.
        if (!has(start) || !has(end)) {  // Check both names before reading their lists.
            return null;  // An unknown endpoint has no route.
        }
        HashMap<String, Long> distance = new HashMap<>();  // Best time found so far.
        HashMap<String, String> previous = new HashMap<>();  // How we got there.
        HashMap<String, Boolean> done = new HashMap<>();  // Which times are final.
        for (String place : routes.keySet()) {  // Set up a row for each location.
            distance.put(place, Long.MAX_VALUE);  // Infinity for now.
            done.put(place, false);  // We have not settled this location.
        }
        distance.put(start, 0L);  // Only the start has a known time at first.

        while (!done.get(end)) {  // Stop once the destination's time is final.
            String nearest = null;  // Start each round with no candidate.
            long best = Long.MAX_VALUE;  // Any reachable time will beat this value.
            for (String place : routes.keySet()) {  // Scan all V locations for the closest one.
                if (!done.get(place) && distance.get(place) < best) {  // Skip finished places.
                    nearest = place;  // Remember the closest candidate so far.
                    best = distance.get(place);  // The next candidate must beat this time.
                }
            }
            if (nearest == null) {  // All remaining locations are unreachable.
                return null;  // There is no path to the destination.
            }

            done.put(nearest, true);  // Positive travel times make this choice final.
            for (Edge edge : routes.get(nearest)) {  // Try every road from the chosen location.
                long time = best + edge.minutes;  // Add one road to the best known route.
                if (time < distance.get(edge.to)) {  // Relax the edge only if it saves time.
                    distance.put(edge.to, time);  // Replace the old time.
                    previous.put(edge.to, nearest);  // Update the previous stop.
                }
            }
        }

        // The previous stops lead from the gate back to the start.
        ArrayList<String> path = new ArrayList<>();  // Collect the stops in reverse order.
        String place = end;  // Begin at the destination.
        while (place != null) {  // The starting point has no previous stop.
            path.add(place);  // Include both ends of the path.
            place = previous.get(place);  // Step back one stop.
        }
        Collections.reverse(path);  // Put the starting point first.
        return String.join(" -> ", path) + " (" + distance.get(end) + " min)";
    }

    public TerminalMap copy() {  // Give each saved airport its own map.
        TerminalMap result = new TerminalMap();
        for (String place : routes.keySet()) {  // Include places with no roads.
            // Edges never change. Only the lists need new copies.
            result.routes.put(place, new ArrayList<>(routes.get(place)));  // A separate list.
        }
        return result;  // New roads will affect only the map we edit.
    }
}
