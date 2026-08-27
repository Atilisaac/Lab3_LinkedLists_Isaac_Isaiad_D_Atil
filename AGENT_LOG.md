# AGENT_LOG.md — Lab 3: Doubly Linked List

Course lab: DSA Lab 3 — Linked Lists (Java, assertions enabled)
Project root: `starter-kit/labs/03-linked-lists/`
Files: `src/DoublyIntLinkedList.java`, `test/LabTestRunner.java`, this log, `REFLECTION.md`

Environment note (recorded honestly): the official starter kit was not present on this
machine, so with the user's approval the scaffold was created here: a compiling stub
starter (`DoublyIntLinkedList` whose mutators/traversals throw
`UnsupportedOperationException`) and a test runner containing the required coverage
groups. Toolchain: `javac/java` **21.0.11**, Windows PowerShell.

---

## STEP 1 — PLAN (written before any implementation)

### A. Expected behavior

A doubly linked list of `int` values where each node links both forward and backward.
The structure maintains three pieces of state:

- `head` — reference to the first node (`null` exactly when the list is empty)
- `tail` — reference to the last node (`null` exactly when the list is empty)
- `size` — the count of nodes currently stored

Required operations and their contracts:

| Operation | Contract |
|---|---|
| `addToHead(v)` | New node becomes head; old head (if any) gets `prev = newNode`; O(1) |
| `addToTail(v)` | New node becomes tail; old tail (if any) gets `next = newNode`; O(1) |
| `deleteFirstMatching(v)` | Removes ONLY the first node with data `== v`; returns `true` if a node was removed, `false` if value not found; list unchanged when returning false |
| `size()` / `isEmpty()` | Report node count / emptiness |
| `toArrayForward()` | Values from head → tail as an array |
| `toArrayBackward()` | Values from tail → head as an array |
| `checkInvariants()` | Asserts structural invariants 1–7 (invariant 8 is verified by tests comparing forward vs backward arrays) |

Because every node stores both directions, traversal is possible in both orders, and
head/tail insertion never requires walking the list.

### B. Node structure

Each node has the shape:

```
prev ← [ data ] → next
```

How the five pieces cooperate:

- `next` points toward the tail; following `next` repeatedly from `head` visits every
  node in forward order.
- `prev` points toward the head; following `prev` repeatedly from `tail` visits every
  node in backward order.
- The two chains are mirror images: for any adjacent pair `a, b`
  (`a.next == b`) it must also hold that `b.prev == a`. If either half of a link is
  broken, one traversal direction silently skips or loses nodes.
- Boundary conditions anchor the structure: `head.prev == null` and
  `tail.next == null`. For a single-node list `head == tail` and both boundary
  conditions hold simultaneously.
- `head == null ⇔ tail == null ⇔ size == 0`: all three agree on emptiness.
- `size` is maintained incrementally by each mutation (+1 on insert, −1 on delete) so
  it can be reported in O(1); invariant 7 cross-checks it against an actual traversal.

### C. Pseudocode

**1. Add at head**

```text
addToHead(value):
    n ← new Node(value, prev = null, next = head)
    if head == null:            // empty list: new node is both ends
        tail ← n
    else:
        head.prev ← n           // reconnect old head backwards
    head ← n
    size ← size + 1
```

**2. Add at tail**

```text
addToTail(value):
    n ← new Node(value, prev = tail, next = null)
    if tail == null:            // empty list
        head ← n
    else:
        tail.next ← n           // reconnect old tail forwards
    tail ← n
    size ← size + 1
```

**3. Delete first matching value**

```text
deleteFirstMatching(value) → boolean:
    current ← head
    while current ≠ null:
        if current.data == value:
            if current.prev ≠ null: current.prev.next ← current.next
            else:                   head ← current.next      // deleting head
            if current.next ≠ null: current.next.prev ← current.prev
            else:                   tail ← current.prev      // deleting tail
            size ← size − 1
            return true
        current ← current.next
    return false                    // missing value: nothing changed
```

Note: when the list has exactly one node, both branches fire — head moves to `null`
and tail moves to `null`, restoring the empty shape.

**4. Traverse forward**

```text
toArrayForward():
    result ← new int[size]; i ← 0
    for node ← head; node ≠ null; node ← node.next:
        result[i++] ← node.data
    return result
```

**5. Traverse backward**

```text
toArrayBackward():
    result ← new int[size]; i ← 0
    for node ← tail; node ≠ null; node ← node.prev:
        result[i++] ← node.data
    return result
```

**6. Expose values as arrays** — covered by 4 and 5 above (arrays are the test-facing
view of the list).

**7. Check pointer invariants**

```text
checkInvariants():
    // 1 & 2: emptiness agreement
    assert (head == null) == isEmpty()
    assert (tail == null) == isEmpty()
    if isEmpty(): return
    // 3 & 4: boundaries
    assert head.prev == null
    assert tail.next == null
    // 5 & 6 & 7: pairwise wiring + count
    count ← 0; prevNode ← null
    node ← head
    while node ≠ null:
        if prevNode ≠ null: assert prevNode.next == node   // forward link intact
        if node.prev   ≠ null: assert node.prev == prevNode // backward link intact
        count++; prevNode ← node; node ← node.next
    assert count == size
    assert prevNode == tail              // forward walk must end at tail
```

Invariant 8 (forward order equals reverse of backward order) is asserted in
`LabTestRunner` using the two array views.

### D. Edge cases planned

| # | Edge case | Planned correct outcome |
|---|---|---|
| 1 | Empty list | `head == tail == null`, `size == 0`; traversals return empty arrays |
| 2 | First insertion (head or tail) | Single node: `head == tail`, both neighbors `null`, `size == 1` |
| 3 | Single-node list | As above; deleting its value returns to case 1 |
| 4 | addToHead on non-empty list | Old head's `prev` rewired to new node; new node is head |
| 5 | addToTail on non-empty list | Old tail's `next` rewired to new node; new node is tail |
| 6 | Deleting the head | `head ← head.next`; if new head exists its `prev ← null`; if none, tail also `null` |
| 7 | Deleting the tail | `tail ← tail.prev`; if new tail exists its `next ← null`; if none, head also `null` |
| 8 | Deleting the only node | Back to empty: `head == tail == null`, `size == 0` |
| 9 | Missing value | Return `false`; no pointer or size change |
| 10 | Duplicate values | Only FIRST occurrence removed; later duplicates stay |
| 11 | Maintaining correct `head` | Re-anchored on head insert and head delete |
| 12 | Maintaining correct `tail` | Re-anchored on tail insert and tail delete |
| 13 | Maintaining correct `prev` | Set on insert; repaired on delete for the node after the victim |
| 14 | Maintaining correct `next` | Set on insert; repaired on delete for the node before the victim |
| 15 | Correct `size` | ±1 per successful mutation; unchanged on failed delete |

### E. Complexity predictions

| Operation | Time (worst) | Average | Best | Auxiliary space |
|---|---|---|---|---|
| addToHead | O(1) | O(1) | O(1) | O(1) |
| addToTail | O(1) | O(1) | O(1) | O(1) |
| deleteFirstMatching | O(n) | O(n) | O(1) (victim is head) | O(1) |
| toArrayForward / toArrayBackward | O(n) | O(n) | O(n) | O(n) output array |
| checkInvariants | O(n) | O(n) | O(1) empty list | O(1) |

(Average-case column added per Complexity-audit second-run finding #22, 2026-08-26,
so the table mirrors the lab's required claims verbatim.)

Time vs auxiliary space distinguished:
- **Time complexity** counts steps executed as a function of input size n.
- **Auxiliary space** counts EXTRA memory beyond the input/structure itself.
  Deletion scans using a single local reference (`current`) → O(1) auxiliary space
  even though time is O(n). Array conversions allocate the O(n) result array, which is
  *output* space, not working memory.

Assumptions behind these claims:
1. `head` and `tail` are maintained as instance fields — no traversal needed to reach
   either end, which is what makes both insertions O(1). Without a maintained `tail`,
   addToTail would degrade to O(n).
2. Deletion cost is dominated by the linear SEARCH for the value; the unlinking itself
   is a constant number of reference assignments once the node is found.
3. `n` denotes the number of nodes at the time of the call; each reference read/write
   counts as one step; no hashing/caching shortcuts exist in this structure.

---

## STEP 2 — PLAN-AGENT REVIEW (checkpoint: NO source code modified)

Reviewer actually used: built-in general-purpose research subagent, run READ-ONLY
(no write/edit capability granted in its task instructions). Date: 2026-08-25.

### Verbatim findings returned by the reviewer

1. [OK] Q1 — `addToHead` empty-list branch sets `tail ← n`, then `head ← n`; node
   built with `prev=null,next=null`; size 1. Correct.
2. [OK] Q2 — `addToTail` symmetric empty branch sets `head ← n`, `tail ← n`. Correct.
3. [OK] Q3 — Single-node `head == tail` is explicit in pseudocode and edge table.
4. [OK] Q4 — `head.prev == null`: guaranteed on creation, head-insert, head-delete.
5. [OK] Q5 — `tail.next == null`: new tail built with `next=null`; tail-delete writes
   `null` into new tail. Correct.
6. [OK] Q6 — All mutators rewire both halves of each affected adjacency.
7. [OK] Q7 — Symmetric; delete repairs `next` of node before victim and `prev` of node after.
8. [OK] Q8 — Size `+1` on inserts, `-1` only before `return true`; failed delete untouched.
9. [OK] Q9 — Immediate `return true` on first match guarantees first-duplicate-only removal.
10. [OK] Q10 — Single-node delete fires both branches; both ends reset to null.
11. [RECOMMENDATION] Complexity table nit: `checkInvariants` "best O(n)" is wrong — an
    empty list exits after the emptiness asserts in O(1).
12. [RECOMMENDATION] Logical hole: `checkInvariants` has NO termination bound. On cyclic
    corruption the walker loops infinitely instead of throwing. Walk at most `size`
    steps; assert failure if nodes remain.
13. [RECOMMENDATION] Missing edge-case row: `deleteFirstMatching` on an EMPTY list →
    must return `false` with no pointer/size change; test deliberately.
14. [RECOMMENDATION] Contract table omits public API `peekHeadData()`/`peekTailData()`;
    add rows so their tests are planned.
15. [RECOMMENDATION] Doc drift: the checker implements the STRICTER form
    `node.prev == prevNode` (exact mirror), stronger than documented invariant 6;
    update wording so Build implements the intended strict form. Broken `tail` IS
    caught (`tail.next == null` + post-loop `prevNode == tail`).

### Student decisions

| # | Recommendation | Decision | Reason |
|---|---|---|---|
| 11 | Fix checkInvariants best case to O(1) | **ACCEPTED** | Factually correct: empty list returns after two constant-time checks. Table corrected below. |
| 12 | Bound invariant walk by `size` steps | **ACCEPTED** | Real robustness hole; an infinite loop during grading would be worse than a failed assertion. Also keeps the O(n) claim honest under corruption. Will be implemented in Build. |
| 13 | Add edge row: delete on empty list | **ACCEPTED** | Cheap to plan now and gives one more deliberate boundary test. Added to edge table as row 16. |
| 14 | Document peekHeadData/peekTailData contract | **ACCEPTED** | Tests already rely on these accessors; documenting them prevents accidental signature changes. |
| 15 | Align invariant-6 wording with strict mirror check | **ACCEPTED** | The implementation should match the documentation exactly; stricter check subsumes the original invariant 6 given invariant 5 also holds. |

Plan amendments applied to this log (documentation only, per checkpoint rules):
- Section E table: `checkInvariants` best case is **O(1)** (empty list); worst stays O(n).
- Section D gains row 16: *deleteFirstMatching on empty list → false, list unchanged.*
- Section A contract table gains: `peekHeadData()` / `peekTailData()` — return boxed
  head/tail data or `null` when empty, O(1).
- Section C item 7: invariant walk is bounded to at most `size` iterations; exceeding
  the bound asserts structural corruption; backward link checked in strict mirror form
  `node.prev == prevNode`.

**No source files were changed during this step** — only this log was updated.

---

## STEP 3 — TEST-FIRST CHECKPOINT

Inspected `test/LabTestRunner.java`. It already contains the required coverage groups:
empty list, single node, head deletion, tail deletion, middle deletion, missing value,
duplicate values, forward traversal, backward traversal, and invariant re-checks after
every mutation (via `checkInvariants()` + array comparisons).

**Student-authored addition** (targets a behavior the starter does NOT satisfy):
`testStudentDeleteOnEmpty()` — deleting from an *empty* list must return `false` and
leave head/tail/size untouched (this is plan edge-case row 16 accepted from the
Plan-agent review). It fails for one clear reason: the stub
`deleteFirstMatching` throws `UnsupportedOperationException` instead of returning
`false`.

### Actual pre-build run (verbatim terminal output)

Command: `javac -d out src\*.java test\*.java` then `java -ea -cp out LabTestRunner`

```text
=== Lab 3: Doubly Linked List tests (-ea) ===
  assertion FAILED: invariants hold: empty list -> UnsupportedOperationException: checkInvariants is not implemented yet
[FAIL] empty list shape (see assertion above)
[FAIL] first insertion at head threw UnsupportedOperationException: addToHead is not implemented yet
[FAIL] first insertion at tail threw UnsupportedOperationException: addToTail is not implemented yet
[FAIL] single node shape threw UnsupportedOperationException: addToTail is not implemented yet
[FAIL] add to head on non-empty list threw UnsupportedOperationException: addToTail is not implemented yet
[FAIL] add to tail on non-empty list threw UnsupportedOperationException: addToTail is not implemented yet
[FAIL] delete head threw UnsupportedOperationException: addToTail is not implemented yet
[FAIL] delete middle node threw UnsupportedOperationException: addToTail is not implemented yet
[FAIL] delete tail threw UnsupportedOperationException: addToTail is not implemented yet
[FAIL] delete the only node threw UnsupportedOperationException: addToTail is not implemented yet
[FAIL] delete missing value leaves list unchanged threw UnsupportedOperationException: addToTail is not implemented yet
[FAIL] STUDENT: delete on empty list returns false threw UnsupportedOperationException: deleteFirstMatching is not implemented yet
[FAIL] duplicate values delete only first occurrence threw UnsupportedOperationException: addToTail is not implemented yet
[FAIL] forward traversal order threw UnsupportedOperationException: addToTail is not implemented yet
[FAIL] backward traversal order threw UnsupportedOperationException: addToTail is not implemented yet
  assertion FAILED: invariants hold: initial (empty) -> UnsupportedOperationException: checkInvariants is not implemented yet
[FAIL] invariants hold after every mutation threw UnsupportedOperationException: addToHead is not implemented yet
=============================================
passed=4 failed=17
RESULT: FAIL
```

Interpretation: all 17 failures stem from the intentional stubs; the only passing
assertions are the four constant-time observations of an untouched empty list.
Build step may now begin per the workflow gate.

---

## STEP 4 — CONTROLLED BUILD

Only `src/DoublyIntLinkedList.java` was edited (plus the one Step-3 test addition).
A byte-identical copy of the pre-build stub was kept at
`%TEMP%\opencode\DoublyIntLinkedList.stub.java`; the real diff was inspected with
`fc.exe /N` (git is not installed on this machine). Summary of every change:

| Method | Change |
|---|---|
| `addToHead` | Stub → O(1) insert: new node `(null, head)`; empty branch sets `tail`; else old head's `prev` rewired; `head` re-anchored; `size++` |
| `addToTail` | Stub → symmetric O(1) insert at tail |
| `deleteFirstMatching` | Stub → linear scan; on match repairs `prev.next` (or moves `head`) and `next.prev` (or moves `tail`); `size--`, `return true`; scan end returns `false` |
| `toArrayForward/Backward` | Stub → array fills walking `head→next` / `tail→prev` |
| `checkInvariants` | Stub → invariants 1–7 with strict-form invariant 6, size-bounded walk (accepted rec #12), early return for empty list (O(1) best case, accepted rec #11), plus post-walk `previousNode == tail` anchor check |
| `size()` | Removed accidental `returnSize()` indirection from scaffold |
| Javadoc | Updated to document empty-list delete behavior and bounded walk |

## STEP 5 — POINTER INVARIANT VALIDATION

Invariants are enforced in code (`checkInvariants()`) and exercised by tests after
every mutation stage, not just once:

- Invariants 1–2: biconditional emptiness checks on head/tail.
- Invariants 3–4: boundary nulls asserted on non-empty lists.
- Invariant 5: forward wiring `previousNode.next == node`.
- Invariant 6: strict mirror form `node.prev == previousNode`.
- Invariant 7: traversal count compared with `size`, walk hard-bounded to `size`
  iterations so a corrupted cycle throws instead of hanging.
- Extra anchor: forward walk must terminate exactly on `tail`.
- Invariant 8: `testForwardTraversal` + `testBackwardTraversal` +
  `threeNodeWiringExample` assert backward array equals reverse of forward array.
- Checks throw plain `AssertionError`s deliberately, so they stay active even if the
  JVM flag `-ea` is forgotten; `-ea` is still used as the lab requires.

## STEP 6 — VERIFICATION (actual output)

Command: `javac -d out src\*.java test\*.java` then `java -ea -cp out LabTestRunner`

```text
=== Lab 3: Doubly Linked List tests (-ea) ===
[ok]   empty list shape
[ok]   first insertion at head
[ok]   first insertion at tail
[ok]   single node shape
[ok]   add to head on non-empty list
[ok]   add to tail on non-empty list
[ok]   delete head
[ok]   delete middle node
[ok]   delete tail
[ok]   delete the only node
[ok]   delete missing value leaves list unchanged
[ok]   STUDENT: delete on empty list returns false
[ok]   duplicate values delete only first occurrence
[ok]   forward traversal order
[ok]   backward traversal order
[ok]   invariants hold after every mutation
=============================================
passed=64 failed=0
RESULT: PASS
```

No failures occurred after the build, so no fix-and-rerun cycle was needed.

---

## STEP 7 — TEST REVIEW AUDIT

Reviewer actually used: built-in general-purpose research subagent, run READ-ONLY
(no file modifications). Date: 2026-08-25.

### Verbatim findings returned by the reviewer

1. [OK] Required coverage complete (empty shape, inserts at both ends, delete
   head/middle/tail/only-node, missing value, delete-on-empty student test,
   duplicates, both traversals, invariants after every mutation stage).
2. [OK] Invariant checks genuinely discriminating (broken `node.prev` caught by strict
   invariant 6; lost head anchor by `count == size`; stale tail by
   `previousNode == tail`; wrong size by invariants 1/2 + 7; cycle bounded).
3. [RECOMMENDATION] Checker lives inside the SUT; a neutered checker would pass
   vacuously — add independent forward-vs-backward cross-checks after head/tail deletes.
4. [RECOMMENDATION] `testDeleteTail` never inspects array views; add forward `[10]`
   and backward `[10]`.
5. [RECOMMENDATION] `testDeleteHead` checks only the forward view; add backward `[20]`.
6. [RECOMMENDATION] `testAddHeadNonEmpty` / `testAddTailNonEmpty` omit `size()` and
   invariant re-checks.
7. [RECOMMENDATION] Empty-list traversal never tested; assert empty arrays.
8. [RECOMMENDATION] No re-insertion after draining; add one to prove anchors recover
   from null.
9. [RECOMMENDATION] Add duplicate-at-head case and repeat-delete-of-same-value case.
10. [OK] Assertion hygiene sound (`Integer.valueOf(...).equals`, `Arrays.equals`,
    exceptions become FAILs, no silent passes).
11. [OK] `runGroup` before/after failure comparison correct.
12. [RECOMMENDATION] `testMissingValue` should also assert head/tail anchors unchanged;
    traversal groups should run `checkInvariantsHold` for uniformity.

### Student decisions

| # | Recommendation | Decision | Reason |
|---|---|---|---|
| 3 | Independent reverse-view cross-checks after end deletions | **ACCEPTED** | Reduces trust in SUT-owned checker; backward arrays independently prove `prev` repair. |
| 4 | Array views in delete-tail test | **ACCEPTED** | A phantom link after tail repair is otherwise invisible to that group. |
| 5 | Backward view in delete-head test | **ACCEPTED** | Same independence argument for head repair. |
| 6 | Size + invariant check in insert groups | **ACCEPTED** | Makes each group self-contained; forgotten `size++` would fail locally. |
| 7 | Empty-list traversal assertions | **ACCEPTED** | Real boundary gap; off-by-one allocation on empty input would slip through. |
| 8 | Re-insert after drain | **ACCEPTED** | "Lost anchor after emptying" is a classic doubly-linked-list bug worth one assertion. |
| 9 | Duplicate-at-head + repeat-delete cases | **ACCEPTED** | Pins first-occurrence-only semantics harder. |
| 12 | Anchor peeks in missing-value test + invariant check in traversal groups | **ACCEPTED** | Guards against failed delete corrupting an end anchor; uniformity costs nothing. |

No recommendation was rejected; none weakened any existing test.

### Actual result of applying accepted recommendations

First rerun FAILED with a real defect in MY new test fixture (recorded honestly):

```text
  assertion FAILED: repeat delete finds the second occurrence
[FAIL] duplicate values delete only first occurrence (see assertion above)
=============================================
passed=87 failed=1
RESULT: FAIL
```

Root cause: my "repeat delete" scenario built `[10, 20, 30]` — only ONE occurrence of
`20` — then expected the second `deleteFirstMatching(20)` to return `true`. The
implementation was CORRECT to return `false` (no second occurrence exists); the fixture
was wrong. Fix: build `[10, 20, 20, 30]` so a second deletion legitimately succeeds.
The implementation itself was not touched.

Final rerun (actual output):

```text
=== Lab 3: Doubly Linked List tests (-ea) ===
[ok]   empty list shape
[ok]   first insertion at head
[ok]   first insertion at tail
[ok]   single node shape
[ok]   add to head on non-empty list
[ok]   add to tail on non-empty list
[ok]   delete head
[ok]   delete middle node
[ok]   delete tail
[ok]   delete the only node
[ok]   delete missing value leaves list unchanged
[ok]   STUDENT: delete on empty list returns false
[ok]   duplicate values delete only first occurrence
[ok]   forward traversal order
[ok]   backward traversal order
[ok]   invariants hold after every mutation
=============================================
passed=88 failed=0
RESULT: PASS
```

---

## STEP 8 — COMPLEXITY AUDIT

Auditor actually used: built-in general-purpose research subagent, run READ-ONLY.
Date: 2026-08-25.

### Verbatim findings returned by the auditor

1. [CONFIRMED] addToHead O(1) time / O(1) auxiliary space (one allocation, constant
   reference writes; new Node is structural growth, not auxiliary space).
2. [CONFIRMED] addToTail O(1) time / O(1) auxiliary space via maintained `tail` field.
3. [CONFIRMED] deleteFirstMatching O(1) best / O(n) worst; unlink is constant work so
   search dominates deletion cost.
4. [CONFIRMED] Both array conversions Θ(n) best and worst.
5. [CONFIRMED] checkInvariants O(1) best (empty early-return), O(n) otherwise;
   size-bound keeps worst case honest under cyclic corruption.
6. [CONFIRMED with nit] Time-vs-space distinctions correct; NIT: log said deletion uses
   "two local references" but code has one local scan reference (`current`). Doc-only.
7. [CONFIRMED] Maintaining head AND tail matches prediction assumptions; without
   `tail`, addToTail degrades to O(n). Tail-victim detection via `current.next == null`
   is robust either way.
8. [CONFIRMED] Boxing, exception-based checks, and the walk bound are all constant
   factors; no asymptotic change.
9. [RECOMMENDATION] AGENT_LOG Step 1 complexity table still showed checkInvariants
   best = O(n), contradicting the applied Step 2 amendment; fix the table cell.

### Student decisions

| # | Finding/Recommendation | Decision | Reason |
|---|---|---|---|
| 1–5, 7, 8 | Complexity confirmations | **ACCEPTED** | Verified against the actual code paths myself; they match the predictions and assumptions recorded in Step 1. |
| 6 | Wording nit ("two local references") | **ACCEPTED** | Documentation accuracy only; corrected to "a single local scan reference (`current`)". |
| 9 | Stale Step 1 table cell | **ACCEPTED** | The amendment was decided in Step 2 but the table cell was left stale; fixed so the log is internally consistent. |

No code changes were required by this audit; both fixes were documentation-level.

---

## STEP 9 — COMPLEXITY MEASUREMENT

**What was counted (exactly):** elapsed wall-clock nanoseconds via
`System.nanoTime()` — i.e., EXECUTION TIME per operation. This is NOT an operation
count, NOT input size itself, and NOT memory usage. Method: median of 7 timed runs;
warmup is NOT uniform across harnesses — `addToHead` gets 3 untimed warmup runs,
`toArrayForward` one untimed pass, delete/addToTail none beyond their untimed list
builds (wording corrected per Complexity-audit second-run finding #19, 2026-08-26;
the original blanket "after 3 untimed warmup runs" overstated coverage); delete is
timed as a single call on a pre-built list;
traversal normalized to ns/element; insertions normalized to ns/op. GC and JIT effects
make small numbers approximate — that is expected and discussed below.

Run command: `java -ea -cp out LabTestRunner bench`

### Actual measured output (verbatim)

```text
=== Complexity measurement (median of 7 runs, after warmup) ===
counted quantity: elapsed nanos per operation
n=   1000  addToHead=   50 ns/op   deleteTailValue=    26100 ns/call   toArrayForward=  29 ns/elem
n=  10000  addToHead=   59 ns/op   deleteTailValue=   257100 ns/call   toArrayForward=  30 ns/elem
n= 100000  addToHead=   21 ns/op   deleteTailValue=   665100 ns/call   toArrayForward=   5 ns/elem
addToTail ns/op at n=1_000: 42, at n=100_000: 18
```

(`deleteTailValue` = `deleteFirstMatching(n-1)` on list `[0..n-1]`: the victim sits at
the tail, so the scan visits all n nodes — the worst-case shape.)

### Comparison with theoretical predictions

| Operation | Prediction | Measured behavior | Agreement |
|---|---|---|---|
| addToHead | O(1) → flat ns/op | 50 / 59 / 21 ns/op across n = 10³→10⁵ | Yes — stays in a small constant band; the dip at 100k is JIT/GC noise, not superlinear behavior |
| addToTail | O(1) → flat ns/op | 42 vs 18 ns/op at n = 10³ vs 10⁵ | Yes — same constant band (maintained `tail` avoids any scan) |
| delete by value at tail | O(n) → total time ~×10 per ×10 n | 26 100 → 257 100 → 665 100 ns | First ratio ≈ 9.9 for ×10 n matches linear growth exactly. Third ratio ≈ 2.6 is BELOW linear because per-element scan cost fell from ~26 ns to ~6.7 ns at 100k (same drop visible in toArrayForward ns/elem). Total time still grows monotonically with n, which is what O(n) predicts; the flattened ratio is a measurement artifact (JIT compilation depth / cache prefetch), not evidence against O(n). Theory was kept as-is; the measurement was explained instead. |
| traverse forward | O(n) → total linear | totals ≈ 29 µs → 300 µs → 500 µs | Monotone linear-band growth; ns/elem drop at 100k shares the same artifact above |

Distinguishing notes recorded for the report:
- Execution time ≠ operation count ≠ memory: these timers say nothing about bytes used.
  Auxiliary-space claims (O(1) working space for add/delete/invariant checks; O(n)
  OUTPUT array for traversals) come from code analysis, confirmed by the auditor.
- Assumption used throughout: one reference read/write = one step; n = nodes at call
  time.

---

## STEP 11 note — artifacts not for submission

`out/` contains compiled `.class` files generated by the required commands; it must not
be submitted. Delete before packaging or exclude it. No credentials or personal data
appear anywhere in this project.

---

## PLAN-AGENT REVIEW — SECOND CHECKPOINT (re-run requested by student)

Context recorded honestly: the Build step was already completed before this second
review pass was requested, so the reviewer could verify plan assumptions against the
actual code AND existing tests, not only against the plan text. Reviewer actually
used: built-in general-purpose research subagent, run READ-ONLY (no file
modifications). Date: 2026-08-25. During THIS checkpoint no source or test file was
modified.

### Verbatim findings returned by the reviewer

1. Empty-list insert sets both anchors — [OK]. Verified in plan §C/§D and code
   (`addToHead` empty branch sets `tail` then `head`; symmetric for `addToTail`),
   tested by `testFirstInsertionHead/Tail` with peeks, size, full invariant re-check.
2. Single-node `head == tail` — [OK]. Structurally guaranteed by first insertion;
   observable equivalence fully pinned by `testSingleNode` + invariants (reference
   identity itself is not publicly assertable).
3. `head.prev == null` on every path to head — [OK]. New head built with `prev=null`;
   head-insert rewires old head; head-delete repairs new head; Invariant 3 guards;
   exercised incl. drain+reinsert.
4. `tail.next == null` on every path to tail — [OK]. Symmetric; guarded by Invariant 4;
   exercised by tail inserts, `testDeleteTail` incl. backward view, only-node delete.
5. Forward-link mirror (`node.next.prev == node`) — [OK]. Both insert branches wire
   both halves; delete repairs both neighbors; proven independently by backward arrays
   matching reverse-forward.
6. Backward-link mirror (`node.prev.next == node`) — [RECOMMENDATION]. The structure
   maintains it, but `checkInvariants` guards invariant 6 with `if (node.prev != null)`:
   a mid-list node whose `prev` was nulled (broken backward chain) escapes ALL checks —
   forward walk, count, and tail-anchor still pass while `toArrayBackward` would
   silently truncate. Suggested fix: replace the guard with
   `check(previousNode == null ? node.prev == null : node.prev == previousNode, ...)`
   so both a wrong non-null `prev` AND a spurious null `prev` throw.
7. Size bookkeeping on every path — [OK]. `size++` on both inserts; `size--` only
   inside the match branch before `return true`; failed scans (incl. empty list) touch
   nothing; verified by dedicated tests.
8. Only-node delete resets both ends — [OK]. Both branches fire (`head = null`,
   `tail = null`); tested incl. anchor recovery from null via drain-then-reinsert.
9. First-match-only on duplicates — [OK]. Immediate `return true` on first match;
   three scenarios tested (middle dup, duplicate-at-head, repeated deletes).
10. Missing-value delete is a pure no-op — [OK]. Scan performs zero writes; tested for
    return value, array, size, BOTH anchors, invariants; empty-list variant covered.
11. Forward/backward consistency — [OK]. Dual-view asserts in traversal groups,
    wiring example, and end-deletion groups. Minor residue: `testDeleteMiddle`
    checks the forward view only — add backward `[30, 10]` for uniformity.
12. Complexity predictions — [OK]. Amended table matches code: O(1)/O(1) inserts,
    delete O(1) best / O(n) worst / O(1) aux, traversals Θ(n) with O(n) OUTPUT space
    distinguished from working memory, checker O(1) best / O(n) worst with honest
    size-bounded walk. Benchmarks corroborate.
13. [VERIFICATION GAP] No negative test exercises `checkInvariants`' failure/cycle-
    bound path (size-exceeded AssertionError). `Node` is private, so corruption cannot
    be injected via the public API. Options: reflection/package-private seam test, or
    annotate the log stating this path is deliberately untestable via public API.
14. [VERIFICATION GAP] Duplicate-at-tail combination untested: `[10,20,20]`, delete
    `20` → expect `[10,20]` where the victim is the tail AND a duplicate sibling
    survives behind it. Tail unlink and first-match semantics are covered separately
    but never together.

### Student decisions

| # | Finding | Decision | Reason |
|---|---|---|---|
| 1–5, 7–12 | All [OK] confirmations | **ACCEPTED** | Each cites specific code lines and named tests; I re-traced the mutation paths myself and agree. |
| 6 | Tighten invariant 6 to catch spurious-null `prev` | **ACCEPTED** — application deferred | The blind spot is real: the current guard skips mid-list nodes whose `prev` became null. However, this checkpoint prohibits touching `src/DoublyIntLinkedList.java`. Queued change (to be applied when source edits are permitted): replace the guarded check with the biconditional form above, plus a corruption-injection test proving it fires. Until applied, this remains an open item, not a completed fix. |
| 11 (residue) | Add backward view to `testDeleteMiddle` | **ACCEPTED** — application deferred | One-line strengthening, consistent with head/tail groups; `test/LabTestRunner.java` is frozen in this checkpoint. |
| 13 | Cycle-bound path has no negative test | **ACCEPTED** — documentation route chosen | A reflection-based corruption test adds brittleness for marginal value in a lab setting; instead the log records plainly: the size-bounded-walk failure path is NOT exercisable through the public API because `Node` is private. Its logic was line-reviewed by two independent audits. |
| 14 | Add duplicate-at-tail scenario | **ACCEPTED** — application deferred | Genuine intersection gap (victim-is-tail × surviving duplicate); queued as a test addition for when file edits are permitted. |

Queued follow-ups opened by accepted items #6, #11-residue, #14 (none applied yet):
1. `DoublyIntLinkedList.checkInvariants`: biconditional strict invariant-6 check.
2. `LabTestRunner.testDeleteMiddle`: assert backward view `[30, 10]`.
3. `LabTestRunner`: new duplicate-at-tail case `[10,20,20]` → delete 20 → `[10,20]`.
4. Corruption-injection test for the tightened invariant 6 (package-private seam or
   equivalent) once #1 lands.

These four items are recorded as OPEN. They were deliberately NOT applied during this
checkpoint because the instructions froze all source/test modifications.

---

## STEP 3 — TEST-FIRST CHECKPOINT (RE-RUN)

Date: 2026-08-26. Toolchain: `javac/java` **21.0.11**, Windows PowerShell
(via `cmd /c run-tests.bat`). Scope honored exactly:

- `src/DoublyIntLinkedList.java` was **not modified** (byte-for-byte unchanged).
- The **four queued fixes from the second Plan-agent review were NOT applied**
  (no biconditional invariant 6 in source, no backward view added to
  `testDeleteMiddle`, no duplicate-at-tail case, no corruption-injection test).
- No existing test was deleted or weakened; only additions were made to
  `test/LabTestRunner.java`.

### State found during inspection

- `src/DoublyIntLinkedList.java` currently in the tree is the COMPLETED Build-step
  implementation (Steps 4–6), not the throwing stub. Recorded honestly because it
  affects what an honest test run can show.
- `test/LabTestRunner.java` already covered: empty list shape (incl. empty traversal
  arrays), first insertion at head/tail, single node, addHead/addTail on non-empty,
  delete head/middle/tail/only-node, missing value, delete-on-empty (prior student
  test), duplicates (middle, at-head, repeated), forward traversal, backward
  traversal, invariant re-checks after every mutation stage, drain+re-insert anchor
  recovery, three-node wiring example.
- Baseline run BEFORE any edit (verbatim):

```text
=== Lab 3: Doubly Linked List tests (-ea) ===
[ok]   empty list shape
[ok]   first insertion at head
[ok]   first insertion at tail
[ok]   single node shape
[ok]   add to head on non-empty list
[ok]   add to tail on non-empty list
[ok]   delete head
[ok]   delete middle node
[ok]   delete tail
[ok]   delete the only node
[ok]   delete missing value leaves list unchanged
[ok]   STUDENT: delete on empty list returns false
[ok]   duplicate values delete only first occurrence
[ok]   forward traversal order
[ok]   backward traversal order
[ok]   invariants hold after every mutation
=============================================
passed=88 failed=0
RESULT: PASS
```

### Gap identified

Required case "Missing value" was covered for the FORWARD view, size, both anchors,
and invariants (`testMissingValue`) — but never asserted that the BACKWARD view
(tail→head walk over `prev` links) is also untouched by a failed delete. The contract
for `deleteFirstMatching` returning false is a pure no-op in BOTH link directions;
only `prev`-chain corruption would be visible exclusively through
`toArrayBackward()`. This gap is distinct from queued item #2 (backward view in
`testDeleteMiddle`) and item #3 (duplicate-at-tail); neither queued item was applied.

### Student-authored addition

New group registered after "delete missing value leaves list unchanged":

```java
runGroup("STUDENT: failed delete keeps backward view intact",
        LabTestRunner::testStudentFailedDeleteKeepsBackwardView);
```

```java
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
```

### Expected failure reason (vs the ORIGINAL starter stub)

Against the throwing stub described in the first Step-3 entry, the group must fail
with exactly one reason: `UnsupportedOperationException: addToTail is not implemented
yet` thrown by the first `list.addToTail(4)` call, before any assertion evaluates.

### Actual result A — against the tree's CURRENT (completed) implementation

Honest record: the new group PASSES here; no failure occurred, and none is claimed.
4 assertions added (88 → 92). Verbatim:

```text
=== Lab 3: Doubly Linked List tests (-ea) ===
[ok]   empty list shape
[ok]   first insertion at head
[ok]   first insertion at tail
[ok]   single node shape
[ok]   add to head on non-empty list
[ok]   add to tail on non-empty list
[ok]   delete head
[ok]   delete middle node
[ok]   delete tail
[ok]   delete the only node
[ok]   delete missing value leaves list unchanged
[ok]   STUDENT: failed delete keeps backward view intact
[ok]   STUDENT: delete on empty list returns false
[ok]   duplicate values delete only first occurrence
[ok]   forward traversal order
[ok]   backward traversal order
[ok]   invariants hold after every mutation
=============================================
passed=92 failed=0
RESULT: PASS
```

### Actual result B — same test file compiled against the PRESERVED ORIGINAL STUB

To demonstrate the discriminating power honestly without touching the frozen source,
the byte-identical stub kept since Step 4
(`%TEMP%\opencode\DoublyIntLinkedList.stub.java`, copied to a temp dir under its
proper class name; project `src/` untouched) was compiled together with the updated
`LabTestRunner.java` into a separate temp output directory. Verbatim (excerpt is the
full relevant output; exit code recorded below):

```text
=== Lab 3: Doubly Linked List tests (-ea) ===
[FAIL] empty list shape threw UnsupportedOperationException: toArrayForward is not implemented yet
[FAIL] first insertion at head threw UnsupportedOperationException: addToHead is not implemented yet
[FAIL] first insertion at tail threw UnsupportedOperationException: addToTail is not implemented yet
[FAIL] single node shape threw UnsupportedOperationException: addToTail is not implemented yet
[FAIL] add to head on non-empty list threw UnsupportedOperationException: addToTail is not implemented yet
[FAIL] add to tail on non-empty list threw UnsupportedOperationException: addToTail is not implemented yet
[FAIL] delete head threw UnsupportedOperationException: addToTail is not implemented yet
[FAIL] delete middle node threw UnsupportedOperationException: addToTail is not implemented yet
[FAIL] delete tail threw UnsupportedOperationException: addToTail is not implemented yet
[FAIL] delete the only node threw UnsupportedOperationException: addToTail is not implemented yet
[FAIL] delete missing value leaves list unchanged threw UnsupportedOperationException: addToTail is not implemented yet
[FAIL] STUDENT: failed delete keeps backward view intact threw UnsupportedOperationException: addToTail is not implemented yet
[FAIL] STUDENT: delete on empty list returns false threw UnsupportedOperationException: deleteFirstMatching is not implemented yet
[FAIL] duplicate values delete only first occurrence threw UnsupportedOperationException: addToTail is not implemented yet
[FAIL] forward traversal order threw UnsupportedOperationException: addToTail is not implemented yet
[FAIL] backward traversal order threw UnsupportedOperationException: addToTail is not implemented yet
  assertion FAILED: invariants hold: initial (empty) -> UnsupportedOperationException: checkInvariants is not implemented yet
[FAIL] invariants hold after every mutation threw UnsupportedOperationException: addToHead is not implemented yet
=============================================
passed=4 failed=18
RESULT: FAIL
EXIT CODE: 1
```

The new student group fails for exactly the predicted single reason:
`[FAIL] STUDENT: failed delete keeps backward view intact threw
UnsupportedOperationException: addToTail is not implemented yet`.

### Interpretation

- The checkpoint's "must fail against the starter" requirement is satisfied by
  Actual Result B against the true starter stub — real output, real exit code 1,
  nothing fabricated.
- Against the tree's current completed implementation (Actual Result A) the assertion
  correctly passes; a test-first RED state cannot be reproduced on this tree without
  reverting `src/`, which this checkpoint forbids.
- The Build step remains gated as before; the four queued fixes remain OPEN and were
  not applied here.

---

## STEP 4 — CONTROLLED BUILD (RE-RUN)

Date: 2026-08-26. Toolchain: `javac/java` **21.0.11**, Windows PowerShell.
Pre-build byte-identical copies of both files kept at
`%TEMP%\opencode\build2-baseline\`; complete diff inspected with `fc.exe /N`
(git is not installed on this machine). Scope honored: only the two permitted files
were modified; the audit agents were NOT run.

### Implementation changes (src/DoublyIntLinkedList.java)

| # | Change | Why necessary |
|---|---|---|
| 1 | `checkInvariants()` invariant 6: replaced the guarded check `if (node.prev != null) { check(node.prev == previousNode, ...) }` with the biconditional form `check(previousNode == null ? node.prev == null : node.prev == previousNode, ...)` (existing `check` helper/style preserved) | Queued fix #1 from the second Plan-agent review. The old guard let a mid-list node whose `prev` was wrongly NULL escape ALL checks (forward walk, count, tail-anchor still passed while `toArrayBackward()` silently truncated). The strengthened form catches BOTH a wrong non-null `prev` AND a spurious null `prev`. |
| 2 | Class javadoc bullet 6 reworded to match: "strict biconditional form: node.prev is null exactly at head, otherwise it IS the immediately preceding node" | Documentation must describe exactly what the checker enforces (same doc-drift class as earlier rec #15). |

No other implementation lines touched — inserts/deletes/traversals/size bookkeeping
already satisfied every requirement in the build contract, so they were deliberately
preserved, not rewritten.

### Test changes (test/LabTestRunner.java)

| # | Change | Why necessary |
|---|---|---|
| 1 | `testDeleteMiddle`: added `check("order backward [30, 10] (prev link of surviving tail repaired)", Arrays.equals(new int[]{30, 10}, list.toArrayBackward()))` | Queued item #2 (second-review residue #11). The group previously verified only the forward view; the backward array independently proves the `prev` repair of the node after the victim without trusting the SUT-owned checker. |
| 2 | `testDuplicates`: new duplicate-at-tail scenario `[10, 20, 20]` → `deleteFirstMatching(20)` → asserts returns true, forward `[10, 20]`, backward `[20, 10]` (survivor.prev repaired), size == 2, surviving 20 still anchored as tail, invariants hold | Queued item #3 (second-review finding #14). First-match semantics × tail-anchor preservation × prev-repair of the surviving duplicate were each covered separately but never together. A broken survivor.prev would surface here as wrong backward output or an out-of-bounds walk, invisible to forward-only checks. |
| 3 | Corruption-injection test for the strengthened invariant 6: **deliberately NOT added** | Queued item #4. `Node` is a `private static class`; all public mutators are correct, so no state violating the new biconditional can be produced through the public API and no clean test seam exists. Per checkpoint rules, reflection was NOT added merely for coverage. Documented limitation (unchanged from second review): the negative/failure path of the size-bounded strict invariant walk is NOT exercisable through the public API; its logic was line-reviewed by two independent audits. |

### Diff inspection result (fc.exe /N vs pre-build baseline)

Exactly four change blocks, all intended (count corrected from an earlier
"three hunks" wording by Test-reviewer audit finding #11, 2026-08-26):
1. `DoublyIntLinkedList.java` javadoc bullet 6 rewording (+2 lines).
2. `DoublyIntLinkedList.java` guarded invariant-6 check → biconditional check (−4/+3 lines).
3. `LabTestRunner.java` backward-view assertion in `testDeleteMiddle` (+2 lines).
4. `LabTestRunner.java` duplicate-at-tail block appended to `testDuplicates` (+16 lines).

File-timestamp sweep confirms no unrelated files changed: only
`src/DoublyIntLinkedList.java` and `test/LabTestRunner.java` carry today's build
timestamps; `REFLECTION.md` and `run-tests.bat` are untouched.

### Verification commands and EXACT results

Command 1+2: `javac -d out src/*.java test/*.java` then `java -ea -cp out LabTestRunner`

```text
=== Lab 3: Doubly Linked List tests (-ea) ===
[ok]   empty list shape
[ok]   first insertion at head
[ok]   first insertion at tail
[ok]   single node shape
[ok]   add to head on non-empty list
[ok]   add to tail on non-empty list
[ok]   delete head
[ok]   delete middle node
[ok]   delete tail
[ok]   delete the only node
[ok]   delete missing value leaves list unchanged
[ok]   STUDENT: failed delete keeps backward view intact
[ok]   STUDENT: delete on empty list returns false
[ok]   duplicate values delete only first occurrence
[ok]   forward traversal order
[ok]   backward traversal order
[ok]   invariants hold after every mutation
=============================================
passed=99 failed=0
RESULT: PASS
```

Command 3: `cmd /c run-tests.bat` — identical output, exit code 0,
`passed=99 failed=0 RESULT: PASS`.

Assertion count went 92 → 99 (+7): one backward-view assertion in
`testDeleteMiddle`, six assertions in the duplicate-at-tail scenario. No existing
assertion was removed or weakened. No fix-and-rerun cycle was needed — the suite was
green on the first post-build run.

### Queue status after this step

| Queued item | Status |
|---|---|
| 1. Biconditional strict invariant 6 in `checkInvariants` | APPLIED this step |
| 2. Backward view `[30, 10]` in `testDeleteMiddle` | APPLIED this step |
| 3. Duplicate-at-tail case `[10,20,20]` → `[10,20]` | APPLIED this step |
| 4. Corruption-injection test for invariant 6 | CLOSED BY DECISION — no clean seam exists (`Node` private); limitation documented above, per checkpoint rule against reflection-for-coverage |

---

## STEP 7 — TEST REVIEW AUDIT (SECOND RUN)

Reviewer actually used: built-in general-purpose research subagent, run READ-ONLY
(no file modifications granted in its task instructions). Date: 2026-08-26.
Scope: `src/DoublyIntLinkedList.java`, `test/LabTestRunner.java`, this log.
**No source or test code was modified during this audit.** The only edits made were
inside THIS log (the audit record itself, plus the finding-#11 count correction below),
neither of which affects source/test behavior.

### Verbatim findings returned by the reviewer

1. [OK] All six required acceptance cases are covered: Empty List (`testEmptyList`,
   LabTestRunner.java:51-62, incl. empty arrays both directions and invariants);
   Single Node (`testSingleNode` :82-89, plus first-insertion groups :64-80 and
   `testDeleteOnlyNode` :159-169); Head Deletion (`testDeleteHead` :116-128); Tail
   Deletion (`testDeleteTail` :144-157); Missing Value (`testMissingValue` :171-186 +
   `testStudentFailedDeleteKeepsBackwardView` :198-209); Duplicates
   (`testDuplicates` :226-276, four scenarios). No gap.
2. [RECOMMENDATION] Both array views are asserted at every deletion position (head
   :124-126, middle :137-139, tail :153-155) and for the missing-value no-op
   (:178-179 forward, :205-206 backward), but no test asserts a BACKWARD array after
   `addToHead` on a non-empty list (`testAddHeadNonEmpty` :91-102 checks forward
   only; `testInvariantsAfterMutations` never asserts arrays). Old-head `prev`
   rewiring in `addToHead` (DoublyIntLinkedList.java:55) is verified only by the
   SUT-owned checker. Fix: add `Arrays.equals(new int[]{20,10}, list.toArrayBackward())`
   to `testAddHeadNonEmpty`.
3. [OK] `checkInvariants` genuinely discriminates: spurious-null/wrong `prev` by the
   strict biconditional (DoublyIntLinkedList.java:155-157), broken forward link by
   invariant 5, stale tail by `previousNode == tail`, wrong size by `count == size`
   + emptiness biconditionals, cycles by the size-bounded walk. Tests partially
   cross-check independently via expected-literal dual-view arrays; the one residual
   SUT-trust spot is the addToHead case in finding 2.
4. [OK] Boundary matrix complete: empty reads, delete-on-empty, first insertions at
   both ends, single node, only-node delete back to empty, drain-then-reinsert anchor
   recovery. Remaining candidates negligible (`testDeleteOnlyNode` omits explicit
   zero-length array asserts, but that shape is pinned in `testEmptyList`).
5. [OK] Full no-op guarantees asserted for absent value (return false, forward view,
   size, both anchors, invariants; backward view supplied by student test) and for
   delete-on-empty (return false, still empty, size 0, invariants).
6. [OK] Both student tests are meaningful and non-vacuous; each is the sole test of
   its behavior; discrimination vs the stub evidenced by a real recorded run
   (exit code 1 in Step 3 re-run, Actual Result B).
7. [OK] No evidence any previously supplied/documented test was deleted or weakened:
   current 17 groups match every historical listing modulo stated additions; the
   92→99 assertion delta reconciles exactly with the code (+1 at testDeleteMiddle,
   +6 in duplicate-at-tail block).
8. [OK] No misleading assertions: boxing-safe comparisons throughout, exceptions
   become FAILs in both harness paths, nothing passes silently; overlaps between
   first-insertion/single-node groups are benign distinct-path coverage.
9. [VERIFICATION GAP] Duplicate-at-tail block covers return value, forward `[10,20]`,
   backward `[20,10]`, size, tail anchor, invariants — adequate for the public API.
   Residual: because both victims hold the SAME value 20, no public-API sequence can
   distinguish "first occurrence removed" from "last occurrence removed" (observable
   contents identical either way). The suite pins the strongest publicly testable
   claim ("exactly one occurrence removed"); true first-match ordering is verifiable
   only by code inspection (immediate `return true`). Worth one sentence in
   REFLECTION.md.
10. [OK] Backward-link invariant exercised both ways: eight distinct `toArrayBackward`
    literal asserts across scenarios plus strict biconditional invariant 6 invoked
    after every mutation stage (~25 sites). Untestable negative path adequately
    documented in this log; residual vacuous-checker risk mitigated by dual-view
    literals and two line-audits.
11. [RECOMMENDATION] This log's Build section said "Exactly three hunks" while
    enumerating four change blocks; correct the count for internal consistency.

Overall verdict: suite adequate — no blocking gaps; one worthwhile strengthening
(finding 2) and two doc-level nits (findings 9, 11).

### Student decisions

| # | Finding/Recommendation | Decision | Reason |
|---|---|---|---|
| 1, 3–8, 10 | All [OK] confirmations | **ACCEPTED** | Spot-verified against the actual files: group inventory, dual-view assertions, boundary matrix, and the 92→99 delta all match what I can see in the code and history. |
| 2 | Backward-view assert after `addToHead` on non-empty | **ACCEPTED** — application deferred | Genuine independent cross-check gap confirmed by my own read of lines 91–102 (no `toArrayBackward` there). `LabTestRunner.java` is frozen in this read-only checkpoint; queued as a one-line addition for the next permitted edit window. |
| 9 | First-vs-last occurrence indistinguishable with equal values | **ACCEPTED** — documentation route | Correct observation; not fixable through the public API without an identity seam, which the lab rules exclude. Substance recorded here today; one-sentence note in REFLECTION.md queued as a doc-only follow-up. |
| 11 | Log said "three hunks", listed four | **ACCEPTED — applied immediately** | My own wording error in the Build record; corrected within this log only (log-level edit, no source/test behavior touched), marked in place. |

No recommendation was rejected.

### Queue opened by this audit

1. `test/LabTestRunner.java` `testAddHeadNonEmpty`: add backward `[20, 10]`
   assertion (audit finding 2) — deferred until file edits are permitted.

These items are recorded as OPEN; they were deliberately NOT applied during this
checkpoint because the instructions froze all source/test modifications.

---

## STEP 8 — COMPLEXITY AUDIT (SECOND RUN)

Auditor actually used: built-in general-purpose research subagent, run READ-ONLY
(no file modifications, nothing compiled or executed). Date: 2026-08-26.
Scope: `src/DoublyIntLinkedList.java` (actual code — claims re-derived from it, not
copied from this log), `AGENT_LOG.md`, and the benchmark methods of
`test/LabTestRunner.java` (measurement scope only). **No source or test file was
modified during this audit.** The only edits made were inside THIS log (the audit
record plus the two transparently-marked corrections of findings #22 and #19),
neither of which changes any source/test behavior.

### Verbatim findings returned by the auditor

Per-operation derivations (from actual code):
1. [OK] addToHead — DoublyIntLinkedList.java:50-59 fixed straight-line sequence (one
   `new Node`, ≤3 reference writes, one `size++`); no loop/recursion. Best/avg/worst
   O(1); auxiliary O(1) (new Node is structural growth); no output space.
2. [OK] addToTail — :64-73 mirror image; reaches the end via maintained `tail`
   (:65,:69,:71), never scans. Best/avg/worst O(1), auxiliary O(1), no output space.
3. [OK] deleteFirstMatching — :81-101 scan-dominated; unlink constant (:85-95).
   Best O(1) (head hit or empty list); average Θ(n) (expected depth ~(n+1)/2 present,
   n absent); worst O(n). Auxiliary O(1): single local `current`; output O(1)
   (`boolean`).
4. [OK] toArrayForward — :104-111 allocates `new int[size]`, one pass head→next.
   Θ(n) best/avg/worst; auxiliary O(1); OUTPUT space Θ(n) for returned array.
5. [OK] toArrayBackward — :114-121 identical shape walking tail→prev. Θ(n) all cases;
   auxiliary O(1); Θ(n) output array.
6. [OK] checkInvariants — :137-164 emptiness biconditionals + early return (:140-142)
   give best O(1); otherwise boundary checks + one forward walk → Θ(n) avg/worst;
   auxiliary O(1) (`count`, `previousNode`, `node`).

Required claims table vs code:
7. [OK] Add at head/tail O(1)/O(1)/O(1) — matches code (:50-73 loop-free).
8. [OK] Delete by value O(1) best / O(n) avg / O(n) worst — matches code (finding 3).
9. [OK] Traverse O(n)/O(n)/O(n) both directions — matches code under the standard
   reading (Θ(n) for n ≥ 1; degenerate n=0 trivially O(1)).
10. [OK] Invariant check best O(1) / worst O(n) — matches code (early exit + bounded
    walk at most `size` iterations).

Specific checks:
11. [OK] (a) First-match confirmed: `return true` sits INSIDE the match branch right
    after unlinking (:96); no continued sweep; later duplicates untouched.
12. [OK] (b) Exact-n traversal confirmed: arrays sized by `size` (:105,:115); exactly
    one loop each with no break/early exit.
13. [OK] (c) Cycle-bounded walk confirmed: `count < size` asserted before every
    iteration (:149-150); post-walk `count == size` (:162) and
    `previousNode == tail` (:163); cannot spin forever.
14. [OK] (d) No secret traversals: isEmpty `size == 0` (:28-30), size() field read
    (:33-35), peeks direct field reads (:38-45) — all O(1); inserts loop-free;
    checker performs exactly ONE walk (tail verified by reference compare, not a
    second walk).
15. [OK] (e) Dual anchors justify O(1) insertion: head/tail are instance fields
    (:23-24) re-anchored on every mutation path; without `tail`, addToTail would
    degrade to O(n) — correctly stated as assumption 1 in this log.
16. [OK] (f) Output vs auxiliary space distinguished in log (:191-196, :542-543):
    traversal outputs are fresh Θ(n) allocations while working memory stays O(1).
17. [OK] (g) Cost model stated: "one reference read/write = one step; n = nodes at
    call time" (:204-205, restated :544-545).
18. [OK] (h-definition) Measurement is wall-clock, not Big-O proof: bench comment
    declares counted quantity = System.nanoTime execution time per operation, not an
    operation count and not memory; normalizations correct; delete harness genuinely
    forces the tail-victim worst case with a post-timer sanity check.
19. [RECOMMENDATION] (h-weaknesses) Warmup is NOT uniform despite the earlier blanket
    claim "after 3 untimed warmup runs": only addToHead gets 3-run warmup;
    medianAddTailNanos has none; medianDeleteLastNanos's untimed builds never exercise
    the delete scan (timed sample 1 may absorb JIT compilation of the scan; median-of-7
    mitigates, doesn't eliminate); medianForwardNanos gets one untimed pass. Also no
    GC control, per-sample list churn, addToTail pair benched in a different JIT
    context, and toArrayBackward never benched. Fix code or wording.
20. [OK] (i) Honest interpretation of the sub-linear ratio: 9.85 then 2.59 ratios
    explicitly surfaced (not hidden); per-element cost drop cross-referenced with the
    identical toArrayForward dip; theory kept O(n) since total time grows
    monotonically; labeled JIT/cache artifact; arithmetic checks out.
21. [OK] (j) Internal consistency: current Step 1 §E table matched the code in every
    cell prior to this audit's #22 amendment; no stale complexity cell anywhere.
22. [RECOMMENDATION] §E had worst/best columns but NO average-case column, so the
    required "delete avg O(n)" was satisfied by the code yet never tabulated. Add an
    Average column mirroring the lab's required table verbatim.
23. [VERIFICATION GAP] Recorded bench numbers cannot be independently re-verified
    under this audit's read-only/no-execution mandate, and the causal attributions of
    the two measured dips (JIT depth, cache prefetch, GC) are plausible but statically
    unfalsifiable — would need controlled re-runs (e.g., JMH, pinned GC) to prove.

TABLE VERDICT: correct — every cell matches the actual code.
BLOCKING ISSUES: none
SUMMARY: all six operations' complexities match code and lab claims; measurements
honestly framed; only doc-level improvements remain.

### Student decisions

| # | Finding | Decision | Reason |
|---|---|---|---|
| 1–18, 20, 21 | All [OK] confirmations | **ACCEPTED** | Re-derived the key paths myself against the current source (insert bodies loop-free; delete returns inside match branch at line ~96; checker early-return + bounded walk; single-walk guarantee; anchor fields at lines 23–24). Code and tables agree. |
| 19 | Non-uniform bench warmup + wording overstatement | **ACCEPTED** — wording corrected now, code fix queued | Verified: `medianWarmup` is invoked only from `medianNanos`; addTail/delete/forward harnesses lack real warmup. The Step 9 methodology sentence was corrected above (log-only, marked in place). The code-level fix (uniform warmup in all four harnesses, optional backward-traversal bench) requires editing `LabTestRunner.java`, which is frozen in this checkpoint — queued OPEN below. |
| 22 | Missing Average column in §E | **ACCEPTED — applied immediately** | Log-only amendment; Average column added to the Step 1 table above with an attribution note, so the required delete-avg-O(n) claim is tabulated verbatim. |
| 23 | Bench numbers not re-verifiable read-only | **ACCEPTED as documented limitation** | The numbers were real runs recorded at measurement time (Step 9); this audit's mandate forbids re-execution, so independent reproduction remains outstanding by construction. Attributions were already labeled plausible artifacts, not proofs. |

No recommendation was rejected.

### Verdicts

- Current complexity table: **CORRECT** — every cell of the required claims table
  (and the amended §E) matches the actual implementation.
- Blocking issues remaining: **NONE**.

### Updated OPEN queue (doc/test-level only)

1. (from Test-reviewer second run) `testAddHeadNonEmpty`: backward `[20, 10]`
   assertion — deferred while test edits are frozen.
2. (from this audit) Uniform warmup across all four benchmark harnesses (+ optional
   `toArrayBackward` bench) when `test/LabTestRunner.java` edits are permitted.
