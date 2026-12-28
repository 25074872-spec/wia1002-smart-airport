import java.util.ArrayList;  // Only used to list items without removing them.

public class LinkedList<E> {  // E is the type of item stored in each node.
    private class Node {  // Only this list needs to know how nodes are linked.
        E data;  // The item itself, such as a bag or a flight.
        Node next;  // The next node, or null at the end.

        Node(E data) {  // A new node starts with no link to another node.
            this.data = data;  // Save the item passed to the constructor.
        }
    }

    private Node head;  // Queues and stacks both remove from this end.
    private Node tail;  // Keep the last node so appending takes O(1) time.
    private int count;  // Start at zero and update this on each insertion or removal.

    public void add(E data) {  // Queue.enqueue adds at the tail.
        Node node = new Node(data);  // Wrap the item in a node we can link.
        if (isEmpty()) {  // An empty list has no old tail to link from.
            head = node;  // The first node is also the head.
        } else {
            tail.next = node;  // Join the old tail to the new node.
        }
        tail = node;  // Both branches end with the new node at the back.
        count++;  // Count the new item once.
    }

    public void addFirst(E data) {  // Stack.push adds at the head.
        Node node = new Node(data);
        node.next = head;  // Link to the old head before replacing it.
        head = node;  // The new item will come out first.
        if (isEmpty()) {  // The count still holds the old size here.
            tail = node;  // The first node must be both head and tail.
        }
        count++;  // Now the list has one more item.
    }

    public E remove() {  // Remove the head in O(1) time and return its item.
        if (isEmpty()) {  // Check before reading head.data.
            return null;  // There is no item to return.
        }
        E first = head.data;  // Save the item before moving the head.
        head = head.next;  // Skip the old head. The new head may be null.
        count--;  // Update the count before checking for an empty list.
        // The last node was also the tail.
        if (isEmpty()) {
            tail = null;  // Drop the last reference to the removed tail.
        }
        return first;  // Give the caller the item inside the node.
    }

    public void removeLast() {  // Undo uses this to discard the oldest saved state.
        if (count <= 1) {  // These lists have no second-to-last node.
            remove();  // remove already handles both cases.
            return;  // Stop before trying to follow a missing link.
        }
        Node current = head;  // A singly linked list has no link back from the tail.
        while (current.next != tail) {  // Stop one node before the old tail.
            current = current.next;  // Finding that node can take O(n) time.
        }
        current.next = null;  // Cut the link to the old tail.
        tail = current;  // The previous node is now last.
        count--;  // Exactly one node was removed.
    }

    public E peek() {  // Look at the front without changing any links.
        if (isEmpty()) {
            return null;  // An empty list has no front item.
        }
        return head.data;  // Repeated calls return the same item until the head changes.
    }

    public boolean isEmpty() {
        return count == 0;  // Check the count in O(1) time.
    }

    public int size() {
        return count;  // Reading the stored count takes O(1) time.
    }

    // A copy of the order lets us print items without removing them.
    public ArrayList<E> items() {
        ArrayList<E> result = new ArrayList<>();  // Collect references in head-to-tail order.
        Node current = head;  // Use a local pointer so head stays in place.
        while (current != null) {  // Stop at the end of the chain.
            result.add(current.data);  // The item is shared with the original list.
            current = current.next;  // Move forward one node.
        }
        return result;  // The caller can change this list without changing the links.
    }
}
