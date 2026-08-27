/**
 * Lab 3 - Doubly linked list storing int values.
 *
 * Shape:  prev <- [data] -> next
 * head: first node (head.prev == null)   tail: last node (tail.next == null)
 * All mutators keep head, tail, size and both link directions consistent.
 */
public class DoublyIntLinkedList {

    /** One link in the chain. */
    private static class Node {
        int data;
        Node prev;
        Node next;

        Node(int data, Node prev, Node next) {
            this.data = data;
            this.prev = prev;
            this.next = next;
        }
    }

    private Node head; // first node or null when empty
    private Node tail; // last node or null when empty
    private int size;  // number of nodes

    /** @return true if the list has no nodes. */
    public boolean isEmpty() {
        return size == 0;
    }

    /** @return the number of nodes currently stored. */
    public int size() {
        return size;
    }

    /** @return data of the first node, or null if the list is empty. */
    public Integer peekHeadData() {
        return head == null ? null : Integer.valueOf(head.data);
    }

    /** @return data of the last node, or null if the list is empty. */
    public Integer peekTailData() {
        return tail == null ? null : Integer.valueOf(tail.data);
    }

    /**
     * Inserts value at the front of the list in O(1).
     */
    public void addToHead(int value) {
        Node node = new Node(value, null, head);
        if (head == null) {
            tail = node;
        } else {
            head.prev = node;
        }
        head = node;
        size++;
    }

    /**
     * Inserts value at the back of the list in O(1).
     */
    public void addToTail(int value) {
        Node node = new Node(value, tail, null);
        if (tail == null) {
            head = node;
        } else {
            tail.next = node;
        }
        tail = node;
        size++;
    }

    /**
     * Deletes only the FIRST node whose data equals value.
     *
     * @return true if a node was deleted, false if value was not found
     *         (an empty list or an absent value leaves everything unchanged).
     */
    public boolean deleteFirstMatching(int value) {
        Node current = head;
        while (current != null) {
            if (current.data == value) {
                if (current.prev != null) {
                    current.prev.next = current.next;
                } else {
                    head = current.next; // victim was the head
                }
                if (current.next != null) {
                    current.next.prev = current.prev;
                } else {
                    tail = current.prev; // victim was the tail
                }
                size--;
                return true;
            }
            current = current.next;
        }
        return false;
    }

    /** @return values from head to tail. */
    public int[] toArrayForward() {
        int[] result = new int[size];
        int i = 0;
        for (Node node = head; node != null; node = node.next) {
            result[i++] = node.data;
        }
        return result;
    }

    /** @return values from tail to head. */
    public int[] toArrayBackward() {
        int[] result = new int[size];
        int i = 0;
        for (Node node = tail; node != null; node = node.prev) {
            result[i++] = node.data;
        }
        return result;
    }

    /**
     * Verifies structural invariants after mutations:
     *  1. head == null iff empty          2. tail == null iff empty
     *  3. non-empty => head.prev == null  4. non-empty => tail.next == null
     *  5. n.next != null => n.next.prev == n (for every node)
     *  6. strict biconditional form: node.prev is null exactly at head,
     *     otherwise it IS the immediately preceding node (a spurious null
     *     prev mid-list is corruption and is caught too)
     *  7. nodes counted by traversal == size (walk bounded by size: a cycle
     *     is reported as corruption instead of looping forever)
     *  (8. forward vs backward agreement is checked by tests via arrays)
     *
     * @throws AssertionError naming the first violated invariant.
     */
    public void checkInvariants() {
        check((head == null) == isEmpty(), "Invariant 1: head == null exactly when empty");
        check((tail == null) == isEmpty(), "Invariant 2: tail == null exactly when empty");
        if (isEmpty()) {
            return; // best case O(1): nothing further to verify
        }
        check(head.prev == null, "Invariant 3: head.prev == null on non-empty list");
        check(tail.next == null, "Invariant 4: tail.next == null on non-empty list");
        int count = 0;
        Node previousNode = null;
        Node node = head;
        while (node != null) {
            check(count < size,
                    "Invariant 7: walk exceeded size - broken structure (possible cycle)");
            if (previousNode != null) {
                check(previousNode.next == node,
                        "Invariant 5: previousNode.next must point forward to this node");
            }
            check(previousNode == null ? node.prev == null : node.prev == previousNode,
                    "Invariant 6 (strict): node.prev must be the immediately preceding "
                            + "node (null exactly at head)");
            count++;
            previousNode = node;
            node = node.next;
        }
        check(count == size, "Invariant 7: traversed node count must equal size");
        check(previousNode == tail, "Forward walk from head must end exactly at tail");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
