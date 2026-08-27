# REFLECTION.md — Lab 3: Doubly Linked List

Completed 2026-08-25. Everything below references events actually recorded in
`AGENT_LOG.md`; nothing here is invented.

## 1. Which invariant or edge case caused the most difficult failure?

The most difficult failure was self-inflicted and appeared while applying accepted
test-reviewer recommendation #9: my new "repeat delete of the same value" scenario
built the list `[10, 20, 30]` — containing only ONE occurrence of `20` — and then
expected the second `deleteFirstMatching(20)` to return `true`.

Failing assertion (verbatim): `assertion FAILED: repeat delete finds the second
occurrence`, in test group `duplicate values delete only first occurrence`
(`passed=87 failed=1`, full output in AGENT_LOG Step 7).

Root cause analysis showed the IMPLEMENTATION was correct: deleting `20` from
`[10, 20, 30]` leaves `[10, 30]`, so a second delete legitimately returns `false`.
The edge case I had mis-modeled was *duplicate values* itself — the fixture needed
`[10, 20, 20, 30]` before the semantics "second call finds the second occurrence"
could be asserted. Fixing the fixture (not the implementation) restored
`passed=88 failed=0`. The lesson: when a test fails, first ask whether the fixture
actually creates the precondition the assertion assumes.

## 2. How did measured operations compare with the complexity prediction?

Measured wall-clock time (`java -ea -cp out LabTestRunner bench`, median of 7 runs;
see AGENT_LOG Step 9):

- addToHead/addTail stayed in a small constant band across n = 10³ → 10⁵
  (~21–59 ns/op), matching the O(1) predictions enabled by maintained head/tail.
- Deleting the tail value forced a full scan: 26 100 → 257 100 → 665 100 ns.
  The first ratio (×9.9 for ×10 n) matches O(n) almost exactly. The third ratio
  (≈ ×2.6) fell below linear because per-element cost dropped from ~26 ns to ~6.7 ns
  at n = 100 000 — the same drop visible in `toArrayForward` ns/elem. This is a JIT/
  cache measurement artifact; total time still grows monotonically with n, so the
  theoretical O(n) stands unchanged (the lab rule: explain deviations, don't rewrite
  theory to fit noisy data).

## 3. Which agent recommendation was independently verified, and what evidence decided it?

The Plan-agent's recommendation #12 ("bound the invariant walk by `size` steps,
otherwise cyclic corruption loops forever") was verified independently twice:
- The Test-reviewer confirmed the implemented bound (`count < size`) genuinely turns a
  would-be infinite loop into a thrown AssertionError and called the invariant suite
  "genuinely discriminating".
- The Complexity-auditor separately confirmed the bound preserves the honest O(n)
  worst-case claim.
Decision evidence: both read-only audits plus the shipped code
(`checkInvariants()` walk bound) — three independent sources agreeing, which is why
this ACCEPTED decision required no further debate.

## 4. What implementation choice would you change for a much larger dataset?

Delete-by-value is dominated by the O(n) linear scan, so workloads with many
deletions on very large lists pay O(n) per removal. For much larger datasets I would
maintain an auxiliary index (e.g., a hash map from value to the chain of nodes holding
that value) to reach O(1)-amortized lookups before unlinking, or switch to a
structure with better cache locality (array-backed deque / chunked list), since
pointer-chasing traversal measured ~5–30 ns per element purely because each hop can
miss the CPU cache. Traversal-facing APIs would also return an iterator instead of
materializing an O(n) array on every call.

## 5. Identify one limitation that remains in the submitted solution.

`deleteFirstMatching` stops after the first match by design, so removing k duplicates
of one value costs k separate O(n) scans — up to O(n²) for pathological inputs — and
the class offers no bulk `removeAll(value)` or positional delete. Additionally (noted
by the reviewer, mitigated but not eliminated) the invariant checker lives inside the
class under test, so a deliberately neutered build could pass those specific
assertions vacuously; the independent forward/backward array comparisons limit the
blast radius but do not remove the structural trust assumption.
