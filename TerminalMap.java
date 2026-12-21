import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;

public class TerminalMap {
    private static class Edge {
        final String to;
        final int minutes;

        Edge(String to, int minutes) {
            this.to = to;
            this.minutes = minutes;
        }
    }

    // LinkedHashMap prints the locations in the order we added them.
    private HashMap<String, ArrayList<Edge>> routes = new LinkedHashMap<>();

    public boolean has(String name) {
        return routes.containsKey(name);
    }

    public boolean addLocation(String name) {
        if (has(name)) {
            return false;
        }
        routes.put(name, new ArrayList<>());
        return true;
    }

    public boolean addRoute(String from, String to, int minutes) {
        if (!has(from) || !has(to) || from.equals(to) || minutes <= 0) {
            return false;
        }
        for (Edge edge : routes.get(from)) {
            if (edge.to.equals(to)) {
                return false;
            }
        }
        // A cart can travel in either direction.
        routes.get(from).add(new Edge(to, minutes));
        routes.get(to).add(new Edge(from, minutes));
        return true;
    }

    public void show() {
        System.out.println("Neighbours and travel times in minutes");
        for (String place : routes.keySet()) {
            System.out.print(place + " ->");
            for (Edge edge : routes.get(place)) {
                System.out.print("  " + edge.to + " (" + edge.minutes + ")");
            }
            System.out.println();
        }
    }

    // Dijkstra's algorithm picks the nearest unfinished location each time.
    public String shortestPath(String start, String end) {
        if (!has(start) || !has(end)) {
            return null;
        }
        HashMap<String, Long> distance = new HashMap<>();
        HashMap<String, String> previous = new HashMap<>();
        HashMap<String, Boolean> done = new HashMap<>();
        for (String place : routes.keySet()) {
            distance.put(place, Long.MAX_VALUE);
            done.put(place, false);
        }
        distance.put(start, 0L);

        while (!done.get(end)) {
            String nearest = null;
            long best = Long.MAX_VALUE;
            for (String place : routes.keySet()) {
                if (!done.get(place) && distance.get(place) < best) {
                    nearest = place;
                    best = distance.get(place);
                }
            }
            if (nearest == null) {
                return null;
            }

            done.put(nearest, true);
            for (Edge edge : routes.get(nearest)) {
                long time = best + edge.minutes;
                if (time < distance.get(edge.to)) {
                    distance.put(edge.to, time);
                    previous.put(edge.to, nearest);
                }
            }
        }

        // The previous stops lead from the gate back to the start.
        ArrayList<String> path = new ArrayList<>();
        String place = end;
        while (place != null) {
            path.add(place);
            place = previous.get(place);
        }
        Collections.reverse(path);
        return String.join(" -> ", path) + " (" + distance.get(end) + " min)";
    }

    public TerminalMap copy() {
        TerminalMap result = new TerminalMap();
        for (String place : routes.keySet()) {
            // Edges never change. Only the lists need new copies.
            result.routes.put(place, new ArrayList<>(routes.get(place)));
        }
        return result;
    }
}
