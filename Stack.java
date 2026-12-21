import java.util.ArrayList;

public class Stack<E> {
    private LinkedList<E> list = new LinkedList<>();

    // Both operations use the head, so the newest item comes out first.
    public void push(E item) {
        list.addFirst(item);
    }

    public E pop() {
        return list.remove();
    }

    public void forgetOldest() {
        list.removeLast();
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
