import java.util.ArrayList;  // items() returns a list in stack order.

public class Stack<E> {  // LIFO means the last item in is the first one out.
    private LinkedList<E> list = new LinkedList<>();  // Each stack has its own linked list.

    // Both operations use the head, so the newest item comes out first.
    public void push(E item) {  // Put the new item on top.
        list.addFirst(item);  // The head of the list is the top of the stack.
    }

    public E pop() {  // Take the most recent item off the stack.
        return list.remove();  // Removing the head takes O(1) time.
    }

    public void forgetOldest() {  // Keep recent undo records when the history fills up.
        list.removeLast();  // Finding the node before the tail takes O(n) time.
    }

    public E peek() {  // Look at the top without removing it.
        return list.peek();  // Return null if the stack is empty.
    }

    public boolean isEmpty() {
        return list.isEmpty();  // Check before popping a bag or an airport snapshot.
    }

    public int size() {
        return list.size();  // Read the node count without walking the stack.
    }

    public ArrayList<E> items() {  // List items from top to bottom.
        return list.items();  // Copying this order takes O(n) time and leaves the stack alone.
    }
}
