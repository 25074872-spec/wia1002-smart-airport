import java.util.ArrayList;

public class Queue<E> {
    private LinkedList<E> list = new LinkedList<>();

    public void enqueue(E item) {
        list.add(item);
    }

    public E dequeue() {
        return list.remove();
    }

    public E peek() {
        return list.peek();
    }

    public boolean isEmpty() {
        return list.isEmpty();
    }

    public int size() {
        return list.size();
    }

    public ArrayList<E> items() {
        return list.items();
    }
}
