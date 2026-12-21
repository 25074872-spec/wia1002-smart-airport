import java.util.ArrayList;
import java.util.HashMap;

public class FlightQueue {
    private Queue<Flight> line = new Queue<>();

    public void add(Flight flight) {
        // Look at each old flight once. Equal flights keep their original order.
        int oldSize = line.size();
        boolean inserted = false;
        for (int i = 0; i < oldSize; i++) {
            Flight current = line.dequeue();
            if (!inserted && flight.comesBefore(current)) {
                line.enqueue(flight);
                inserted = true;
            }
            line.enqueue(current);
        }
        if (!inserted) {
            line.enqueue(flight);
        }
    }

    public void remove(Flight flight) {
        int oldSize = line.size();
        for (int i = 0; i < oldSize; i++) {
            Flight current = line.dequeue();
            if (current != flight) {
                line.enqueue(current);
            }
        }
    }

    // The order is already correct. Link it to the copied flight records.
    public FlightQueue copy(HashMap<String, Flight> flights) {
        FlightQueue result = new FlightQueue();
        for (Flight flight : line.items()) {
            result.line.enqueue(flights.get(flight.number));
        }
        return result;
    }

    public ArrayList<Flight> items() {
        return line.items();
    }
}
