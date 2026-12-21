import java.util.ArrayList;

public class LinkedList<E> {
    private class Node {
        E data;
        Node next;

        Node(E data) {
            this.data = data;
        }
    }

    private Node head;
    private Node tail;
    private int count;

    public void add(E data) {
        Node node = new Node(data);
        if (isEmpty()) {
            head = node;
        } else {
            tail.next = node;
        }
        tail = node;
        count++;
    }

    public void addFirst(E data) {
        Node node = new Node(data);
        node.next = head;
        head = node;
        if (isEmpty()) {
            tail = node;
        }
        count++;
    }

    public E remove() {
        if (isEmpty()) {
            return null;
        }
        E first = head.data;
        head = head.next;
        count--;
        // The last node was also the tail.
        if (isEmpty()) {
            tail = null;
        }
        return first;
    }

    public void removeLast() {
        if (count <= 1) {
            remove();
            return;
        }
        Node current = head;
        while (current.next != tail) {
            current = current.next;
        }
        current.next = null;
        tail = current;
        count--;
    }

    public E peek() {
        if (isEmpty()) {
            return null;
        }
        return head.data;
    }

    public boolean isEmpty() {
        return count == 0;
    }

    public int size() {
        return count;
    }

    // A copy of the order lets us print items without removing them.
    public ArrayList<E> items() {
        ArrayList<E> result = new ArrayList<>();
        Node current = head;
        while (current != null) {
            result.add(current.data);
            current = current.next;
        }
        return result;
    }
}
