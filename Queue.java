import java.util.ArrayList;  // items() returns a list for viewing or copying.

public class Queue<E> {  // FIFO means the first item in is the first item out.
    private LinkedList<E> list = new LinkedList<>();  // Each queue owns a separate list.

    public void enqueue(E item) {  // Add a new arrival at the back.
        list.add(item);  // A tail pointer makes this O(1).
    }

    public E dequeue() {  // Take the oldest item still in the queue.
        return list.remove();  // Remove the head, or return null if empty.
    }

    public E peek() {  // Check who is next without taking them out.
        return list.peek();  // The item stays at the front.
    }

    public boolean isEmpty() {  // Use this before taking a bag from the queue.
        return list.isEmpty();  // The list tracks whether any nodes remain.
    }

    public int size() {
        return list.size();  // Read the stored count in O(1) time.
    }

    public ArrayList<E> items() {  // Read the queue from front to back.
        return list.items();  // The queue stays intact. The items are shared.
    }
}
