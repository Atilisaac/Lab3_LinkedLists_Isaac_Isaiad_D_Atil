import java.util.Arrays;

/**
 * Lab 3 test runner - plain Java assertions, no external framework.
 * Run with:  javac -d out src/*.java test/*.java
 *            java -ea -cp out LabTestRunner
 */
public class LabTestRunner {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("bench")) {
            runBenchmark();
            return;
        }
        System.out.println("=== Lab 3: Doubly Linked List tests (-ea) ===");

        runGroup("empty list shape", LabTestRunner::testEmptyList);
        runGroup("first insertion at head", LabTestRunner::testFirstInsertionHead);
        runGroup("first insertion at tail", LabTestRunner::testFirstInsertionTail);
        runGroup("single node shape", LabTestRunner::testSingleNode);
        runGroup("add to head on non-empty list", LabTestRunner::testAddHeadNonEmpty);
        runGroup("add to tail on non-empty list", LabTestRunner::testAddTailNonEmpty);
        runGroup("delete head", LabTestRunner::testDeleteHead);
        runGroup("delete middle node", LabTestRunner::testDeleteMiddle);
        runGroup("delete tail", LabTestRunner::testDeleteTail);
        runGroup("delete the only node", LabTestRunner::testDeleteOnlyNode);
        runGroup("delete missing value leaves list unchanged", LabTestRunner::testMissingValue);
        runGroup("STUDENT: failed delete keeps backward view intact", LabTestRunner::testStudentFailedDeleteKeepsBackwardView);
        runGroup("STUDENT: delete on empty list returns false", LabTestRunner::testStudentDeleteOnEmpty);
        runGroup("duplicate values delete only first occurrence", LabTestRunner::testDuplicates);
        runGroup("forward traversal order", LabTestRunner::testForwardTraversal);
        runGroup("backward traversal order", LabTestRunner::testBackwardTraversal);
        runGroup("invariants hold after every mutation", LabTestRunner::testInvariantsAfterMutations);

        System.out.println("=============================================");
        System.out.println("passed=" + passed + " failed=" + failed);
        if (failed > 0) {
            System.out.println("RESULT: FAIL");
            System.exit(1);
        }
        System.out.println("RESULT: PASS");
    }

    // ------------------------------------------------------------------
    // Required coverage
    // ------------------------------------------------------------------

    static void testEmptyList() {
        DoublyIntLinkedList list = new DoublyIntLinkedList();
        check("isEmpty() is true", list.isEmpty());
        check("size == 0", list.size() == 0);
        check("head data is null when empty", list.peekHeadData() == null);
        check("tail data is null when empty", list.peekTailData() == null);
        check("forward traversal of empty list is empty array",
                list.toArrayForward().length == 0);
        check("backward traversal of empty list is empty array",
                list.toArrayBackward().length == 0);
        checkInvariantsHold("empty list", list);
    }

    static void testFirstInsertionHead() {
        DoublyIntLinkedList list = new DoublyIntLinkedList();
        list.addToHead(10);
        check("size == 1 after first addAtHead", list.size() == 1);
        check("head data == 10", Integer.valueOf(10).equals(list.peekHeadData()));
        check("tail data == 10 (head==tail)", Integer.valueOf(10).equals(list.peekTailData()));
        checkInvariantsHold("one node added at head", list);
    }

    static void testFirstInsertionTail() {
        DoublyIntLinkedList list = new DoublyIntLinkedList();
        list.addToTail(7);
        check("size == 1 after first addAtTail", list.size() == 1);
        check("head data == 7", Integer.valueOf(7).equals(list.peekHeadData()));
        check("tail data == 7 (head==tail)", Integer.valueOf(7).equals(list.peekTailData()));
        checkInvariantsHold("one node added at tail", list);
    }

    static void testSingleNode() {
        DoublyIntLinkedList list = new DoublyIntLinkedList();
        list.addToTail(42);
        check("single node: size == 1", list.size() == 1);
        check("single node: head == tail value",
                list.peekHeadData().equals(list.peekTailData()));
        checkInvariantsHold("single node list", list);
    }

    static void testAddHeadNonEmpty() {
        DoublyIntLinkedList list = new DoublyIntLinkedList();
        list.addToTail(20);
        list.addToHead(10);
        check("head becomes newly inserted 10",
                Integer.valueOf(10).equals(list.peekHeadData()));
        check("old head 20 still reachable as tail",
                Integer.valueOf(20).equals(list.peekTailData()));
        check("order forward [10, 20]", Arrays.equals(new int[]{10, 20}, list.toArrayForward()));
        check("size == 2", list.size() == 2);
        checkInvariantsHold("after addToHead on non-empty list", list);
    }

    static void testAddTailNonEmpty() {
        DoublyIntLinkedList list = new DoublyIntLinkedList();
        list.addToTail(10);
        list.addToTail(20);
        check("tail becomes newly inserted 20",
                Integer.valueOf(20).equals(list.peekTailData()));
        check("head stays 10", Integer.valueOf(10).equals(list.peekHeadData()));
        check("order forward [10, 20]", Arrays.equals(new int[]{10, 20}, list.toArrayForward()));
        check("size == 2", list.size() == 2);
        checkInvariantsHold("after addToTail on non-empty list", list);
    }

    static void testDeleteHead() {
        DoublyIntLinkedList list = new DoublyIntLinkedList();
        list.addToTail(10);
        list.addToTail(20);
        boolean deleted = list.deleteFirstMatching(10);
        check("delete of existing head returns true", deleted);
        check("new head is 20", Integer.valueOf(20).equals(list.peekHeadData()));
        check("size drops to 1", list.size() == 1);
        check("order forward [20]", Arrays.equals(new int[]{20}, list.toArrayForward()));
        check("order backward [20] (new head.prev repaired)",
                Arrays.equals(new int[]{20}, list.toArrayBackward()));
        checkInvariantsHold("after deleting head", list);
    }

    static void testDeleteMiddle() {
        DoublyIntLinkedList list = new DoublyIntLinkedList();
        list.addToTail(10);
        list.addToTail(20);
        list.addToTail(30);
        boolean deleted = list.deleteFirstMatching(20);
        check("delete of middle returns true", deleted);
        check("order forward [10, 30]", Arrays.equals(new int[]{10, 30}, list.toArrayForward()));
        check("order backward [30, 10] (prev link of surviving tail repaired)",
                Arrays.equals(new int[]{30, 10}, list.toArrayBackward()));
        check("size == 2", list.size() == 2);
        checkInvariantsHold("after deleting middle node", list);
    }

    static void testDeleteTail() {
        DoublyIntLinkedList list = new DoublyIntLinkedList();
        list.addToTail(10);
        list.addToTail(20);
        boolean deleted = list.deleteFirstMatching(20);
        check("delete of existing tail returns true", deleted);
        check("tail now 10", Integer.valueOf(10).equals(list.peekTailData()));
        check("head unchanged 10", Integer.valueOf(10).equals(list.peekHeadData()));
        check("size drops to 1", list.size() == 1);
        check("order forward [10]", Arrays.equals(new int[]{10}, list.toArrayForward()));
        check("order backward [10] (new tail.next repaired)",
                Arrays.equals(new int[]{10}, list.toArrayBackward()));
        checkInvariantsHold("after deleting tail", list);
    }

    static void testDeleteOnlyNode() {
        DoublyIntLinkedList list = new DoublyIntLinkedList();
        list.addToTail(99);
        boolean deleted = list.deleteFirstMatching(99);
        check("deleting only node returns true", deleted);
        check("list empty again", list.isEmpty());
        check("size back to 0", list.size() == 0);
        check("head null (peek null)", list.peekHeadData() == null);
        check("tail null (peek null)", list.peekTailData() == null);
        checkInvariantsHold("after deleting only node", list);
    }

    static void testMissingValue() {
        DoublyIntLinkedList list = new DoublyIntLinkedList();
        list.addToTail(1);
        list.addToTail(2);
        list.addToTail(3);
        boolean deleted = list.deleteFirstMatching(777);
        check("delete of missing value returns false", !deleted);
        check("list unchanged after missing delete",
                Arrays.equals(new int[]{1, 2, 3}, list.toArrayForward()));
        check("size unchanged", list.size() == 3);
        check("head anchor unchanged after missing delete",
                Integer.valueOf(1).equals(list.peekHeadData()));
        check("tail anchor unchanged after missing delete",
                Integer.valueOf(3).equals(list.peekTailData()));
        checkInvariantsHold("after failed delete", list);
    }

    /**
     * STUDENT-AUTHORED ASSERTION (Test-First Checkpoint re-run, 2026-08-26).
     * Behavior under test: a FAILED delete (value not present) is a pure no-op
     * in BOTH link directions - the backward (tail->head) view must be
     * byte-identical afterwards. The existing missing-value group only checks
     * the forward array; a scan that corrupted prev links while returning
     * false would pass it but silently truncate toArrayBackward().
     * Against the original stub starter this fails for one clear reason:
     * addToTail throws UnsupportedOperationException before any assertion runs.
     */
    static void testStudentFailedDeleteKeepsBackwardView() {
        DoublyIntLinkedList list = new DoublyIntLinkedList();
        list.addToTail(4);
        list.addToTail(5);
        list.addToTail(6);
        boolean deleted = list.deleteFirstMatching(999);
        check("student: delete of absent value returns false", !deleted);
        check("student: backward view unchanged -> [6, 5, 4]",
                Arrays.equals(new int[]{6, 5, 4}, list.toArrayBackward()));
        check("student: size untouched by failed delete", list.size() == 3);
        checkInvariantsHold("student: failed-delete backward-view scenario", list);
    }

    /**
     * STUDENT-AUTHORED ASSERTION (Step 3).
     * Behavior under test: deleting from an EMPTY list must return false and
     * leave head/tail/size untouched. Fails for one clear reason: the starter
     * stub throws UnsupportedOperationException instead of returning false.
     */
    static void testStudentDeleteOnEmpty() {
        DoublyIntLinkedList list = new DoublyIntLinkedList();
        boolean deleted = list.deleteFirstMatching(123);
        check("delete on empty list returns false", !deleted);
        check("empty list still empty after failed delete", list.isEmpty());
        check("size still 0 after failed delete", list.size() == 0);
        checkInvariantsHold("empty list after failed delete", list);
    }

    static void testDuplicates() {
        DoublyIntLinkedList list = new DoublyIntLinkedList();
        list.addToTail(10);
        list.addToTail(20);
        list.addToTail(20);
        list.addToTail(30);
        boolean deleted = list.deleteFirstMatching(20);
        check("duplicate delete returns true", deleted);
        check("only FIRST 20 removed -> [10, 20, 30]",
                Arrays.equals(new int[]{10, 20, 30}, list.toArrayForward()));
        check("size == 3", list.size() == 3);
        checkInvariantsHold("after duplicate delete", list);

        DoublyIntLinkedList headDup = new DoublyIntLinkedList();
        headDup.addToTail(20);
        headDup.addToTail(20);
        headDup.addToTail(30);
        boolean deletedHeadDup = headDup.deleteFirstMatching(20);
        check("duplicate-at-head delete returns true", deletedHeadDup);
        check("duplicate at head: first removed -> [20, 30]",
                Arrays.equals(new int[]{20, 30}, headDup.toArrayForward()));
        checkInvariantsHold("after duplicate-at-head delete", headDup);

        DoublyIntLinkedList repeat = new DoublyIntLinkedList();
        repeat.addToTail(10);
        repeat.addToTail(20);
        repeat.addToTail(20);
        repeat.addToTail(30);
        boolean firstPass = repeat.deleteFirstMatching(20);
        boolean secondPass = repeat.deleteFirstMatching(20);
        check("first delete of duplicate value returns true", firstPass);
        check("repeat delete finds the second occurrence", secondPass);
        check("both occurrences gone -> [10, 30]",
                Arrays.equals(new int[]{10, 30}, repeat.toArrayForward()));
        checkInvariantsHold("after repeated deletes of same value", repeat);

        DoublyIntLinkedList tailDup = new DoublyIntLinkedList();
        tailDup.addToTail(10);
        tailDup.addToTail(20);
        tailDup.addToTail(20);
        boolean deletedTailDup = tailDup.deleteFirstMatching(20);
        check("duplicate-at-tail delete returns true", deletedTailDup);
        check("duplicate at tail: FIRST 20 removed -> [10, 20]",
                Arrays.equals(new int[]{10, 20}, tailDup.toArrayForward()));
        check("duplicate at tail: backward view -> [20, 10] (survivor.prev repaired)",
                Arrays.equals(new int[]{20, 10}, tailDup.toArrayBackward()));
        check("duplicate at tail: size == 2", tailDup.size() == 2);
        check("duplicate at tail: surviving 20 still anchored as tail",
                Integer.valueOf(20).equals(tailDup.peekTailData()));
        checkInvariantsHold("after duplicate-at-tail delete", tailDup);
    }

    static void testForwardTraversal() {
        DoublyIntLinkedList list = new DoublyIntLinkedList();
        int[] expected = {5, 6, 7, 8};
        for (int v : expected) {
            list.addToTail(v);
        }
        check("forward matches insertion order",
                Arrays.equals(expected, list.toArrayForward()));
        checkInvariantsHold("forward traversal scenario", list);
    }

    static void testBackwardTraversal() {
        DoublyIntLinkedList list = new DoublyIntLinkedList();
        int[] inserted = {5, 6, 7, 8};
        int[] reversed = {8, 7, 6, 5};
        for (int v : inserted) {
            list.addToTail(v);
        }
        check("backward matches reverse insertion order",
                Arrays.equals(reversed, list.toArrayBackward()));
        checkInvariantsHold("backward traversal scenario", list);
    }

    static void testInvariantsAfterMutations() {
        DoublyIntLinkedList list = new DoublyIntLinkedList();
        String[] stages = {"initial"};
        checkInvariantsHold(stages[0] + " (empty)", list);
        list.addToHead(2);
        checkInvariantsHold("after addToHead(2)", list);
        list.addToTail(4);
        checkInvariantsHold("after addToTail(4)", list);
        list.addToHead(1);
        checkInvariantsHold("after addToHead(1)", list);
        list.deleteFirstMatching(4);
        checkInvariantsHold("after delete(4)", list);
        list.deleteFirstMatching(1);
        checkInvariantsHold("after delete(head 1)", list);
        list.deleteFirstMatching(2);
        checkInvariantsHold("after delete(last 2)", list);
        list.addToTail(9);
        check("re-insert after draining recovers anchors -> [9]",
                Arrays.equals(new int[]{9}, list.toArrayForward()));
        check("head re-anchored after drain+insert",
                Integer.valueOf(9).equals(list.peekHeadData()));
        check("tail re-anchored after drain+insert",
                Integer.valueOf(9).equals(list.peekTailData()));
        checkInvariantsHold("after re-insert into emptied list", list);
        check("[10,20,30] example wiring", threeNodeWiringExample());
    }

    /**
     * Builds [10] <-> [20] <-> [30] and verifies head/tail and neighbor wiring.
     * Deep pointer checks are delegated to checkInvariants().
     */
    static boolean threeNodeWiringExample() {
        DoublyIntLinkedList list = new DoublyIntLinkedList();
        list.addToTail(10);
        list.addToTail(20);
        list.addToTail(30);
        boolean ok = Integer.valueOf(10).equals(list.peekHeadData())
                && Integer.valueOf(30).equals(list.peekTailData())
                && Arrays.equals(new int[]{10, 20, 30}, list.toArrayForward())
                && Arrays.equals(new int[]{30, 20, 10}, list.toArrayBackward());
        try {
            list.checkInvariants();
        } catch (Throwable t) {
            return false;
        }
        return ok;
    }

    // ------------------------------------------------------------------
    // Harness helpers
    // ------------------------------------------------------------------

    static void runGroup(String name, Runnable body) {
        int beforeFailed = failed;
        try {
            body.run();
        } catch (Throwable t) {
            failed++;
            System.out.println("[FAIL] " + name + " threw " + t.getClass().getSimpleName()
                    + ": " + t.getMessage());
            return;
        }
        if (failed == beforeFailed) {
            System.out.println("[ok]   " + name);
        } else {
            System.out.println("[FAIL] " + name + " (see assertion above)");
        }
    }

    static void check(String name, boolean condition) {
        if (condition) {
            passed++;
        } else {
            failed++;
            System.out.println("  assertion FAILED: " + name);
        }
    }

    static void checkInvariantsHold(String stage, DoublyIntLinkedList list) {
        try {
            list.checkInvariants();
            check("invariants hold: " + stage, true);
        } catch (Throwable t) {
            check("invariants hold: " + stage + " -> "
                    + t.getClass().getSimpleName() + ": " + t.getMessage(), false);
        }
    }

    // ------------------------------------------------------------------
    // Complexity measurement (run with: java -cp out LabTestRunner bench)
    // COUNTED QUANTITY: wall-clock nanoseconds via System.nanoTime.
    // This is EXECUTION TIME per operation, not an operation count and
    // not memory. Median of 7 timed runs after warmup; GC/JIT noise means
    // small values are approximate. Predictions: per-op time for addHead /
    // addTail stays roughly flat as n grows (O(1)); deleting the value at
    // the tail forces a full O(n) scan so its single-call time should grow
    // ~10x per 10x growth of n; traversal ns/element stays roughly flat.
    // ------------------------------------------------------------------

    static void runBenchmark() {
        int[] sizes = {1_000, 10_000, 100_000};
        System.out.println("=== Complexity measurement (median of 7 runs, after warmup) ===");
        System.out.println("counted quantity: elapsed nanos per operation");
        for (int n : sizes) {
            long headNsPerOp = medianNanos(n, 7) / n;
            long deleteNs = medianDeleteLastNanos(n);
            long forwardNsPerElem = medianForwardNanos(n) / n;
            System.out.printf(
                    "n=%7d  addToHead=%5d ns/op   deleteTailValue=%9d ns/call   toArrayForward=%4d ns/elem%n",
                    n, headNsPerOp, deleteNs, forwardNsPerElem);
        }
        long tailNs1k = medianAddTailNanos(1_000);
        long tailNs100k = medianAddTailNanos(100_000);
        System.out.println("addToTail ns/op at n=1_000: " + (tailNs1k / 1_000)
                + ", at n=100_000: " + (tailNs100k / 100_000));
    }

    static long medianNanos(int n, int runs) {
        medianWarmup(n);
        long[] samples = new long[runs];
        for (int r = 0; r < runs; r++) {
            DoublyIntLinkedList list = new DoublyIntLinkedList();
            long start = System.nanoTime();
            for (int i = 0; i < n; i++) {
                list.addToHead(i);
            }
            samples[r] = System.nanoTime() - start;
        }
        return median(samples);
    }

    static void medianWarmup(int n) {
        for (int w = 0; w < 3; w++) {
            DoublyIntLinkedList list = new DoublyIntLinkedList();
            for (int i = 0; i < n; i++) {
                list.addToHead(i);
            }
        }
    }

    static long medianAddTailNanos(int n) {
        long[] samples = new long[7];
        for (int r = 0; r < 7; r++) {
            DoublyIntLinkedList list = new DoublyIntLinkedList();
            long start = System.nanoTime();
            for (int i = 0; i < n; i++) {
                list.addToTail(i);
            }
            samples[r] = System.nanoTime() - start;
        }
        return median(samples);
    }

    /** Builds [0..n-1] untimed, then times ONE deleteFirstMatching(n - 1):
     *  the victim sits at the tail, forcing a full O(n) scan. */
    static long medianDeleteLastNanos(int n) {
        long[] samples = new long[7];
        for (int r = 0; r < 7; r++) {
            DoublyIntLinkedList list = new DoublyIntLinkedList();
            for (int i = 0; i < n; i++) {
                list.addToTail(i);
            }
            long start = System.nanoTime();
            boolean deleted = list.deleteFirstMatching(n - 1);
            samples[r] = System.nanoTime() - start;
            if (!deleted || list.size() != n - 1) {
                throw new IllegalStateException("benchmark delete misbehaved");
            }
        }
        return median(samples);
    }

    static long medianForwardNanos(int n) {
        DoublyIntLinkedList list = new DoublyIntLinkedList();
        for (int i = 0; i < n; i++) {
            list.addToTail(i);
        }
        list.toArrayForward();
        long[] samples = new long[7];
        for (int r = 0; r < 7; r++) {
            long start = System.nanoTime();
            int[] values = list.toArrayForward();
            samples[r] = System.nanoTime() - start;
            if (values.length != n) {
                throw new IllegalStateException("benchmark traversal wrong length");
            }
        }
        return median(samples);
    }

    static long median(long[] values) {
        long[] sorted = values.clone();
        java.util.Arrays.sort(sorted);
        return sorted[sorted.length / 2];
    }
}
