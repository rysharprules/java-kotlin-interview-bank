# Interviewer guide

## Suggested 60-minute flow
- 5 min: introductions and role context
- 10 min: fundamentals (equality, polymorphism, null handling)
- 20 min: coding/problem solving (collections, streams, testing/refactoring)
- 15 min: engineering judgement (concurrency, errors, service design)
- 10 min: Java-to-Kotlin transition and candidate questions

Don't ask all 15. A balanced core set: Q01, Q04, Q06, Q09, Q11 and Q15. Use the others as alternatives or follow-ups.

## What to look for
Prefer clear reasoning, asking clarifying questions, decomposition, tests, and trade-offs over perfect syntax or trivia. Candidates may use an IDE and explain their approach. Probe assumptions and edge cases.

## Scoring (1–4)
1 — Weak: struggles to explain or make progress, little awareness of risks.
2 — Developing: partial understanding; needs prompts; misses important cases.
3 — Competent: sound explanation and workable approach; identifies key cases.
4 — Strong: clear mental model, thoughtful trade-offs, robust solution and tests.

Rate evidence across fundamentals, problem-solving, code quality, testing, engineering judgement, communication and Kotlin adaptability. Write observable evidence, not personality impressions.

## Answer signals / follow-ups

Use `answers/README.md` for the full interviewer reference, including exact console output and the expected behaviour of code variations.

- **Q01 Equality:** records provide value-based equals/hashCode; a HashSet contains one of the duplicate values. A TreeSet needs Comparable or a Comparator; without one, adding the second element throws ClassCastException. A plain class without equals/hashCode uses identity equality by default.
- **Q02 Polymorphism:** overridden instance methods dispatch at runtime. Compile-time type controls accessible members.
- **Q03 Overloading:** overload selection is compile-time. String wins for a string literal, Integer for 42 via boxing; process(null) is ambiguous between unrelated String and Integer overloads.
- **Q04 Streams:** intermediate operations are lazy; terminal operations trigger traversal. Avoid side effects. Stream.toList() returns an unmodifiable list.
- **Q05 Null:** choose a clear contract (validation, nullable return, Optional, domain result). Optional.ofNullable handles a possibly-null starting value. Kotlin safe-call and Elvis operators provide concise null handling.
- **Q06 Collections:** List membership scans linearly; HashSet average lookup is constant time. Consider conversion cost, duplicates, ordering and memory.
- **Q07 Control flow:** output is 12; continue skips 3. Replacing it with break exits at 3 and output becomes 3.
- **Q08 Exceptions:** discuss validation, exception boundaries, checked/unchecked exceptions, propagation and recovery.
- **Q09 Discount:** clarify the 10-or-more boundary; test 9/10/11, invalid values and rounding. Money should generally use BigDecimal or integer minor units, not binary floating point.
- **Q10 Refactoring:** ask the candidate to review the code, prioritise improvements and explain how they would preserve behaviour with tests. Consider null policy, whitespace, Locale.ROOT and readability.
- **Q11 Concurrency:** count++ is read-modify-write and not atomic. Use AtomicInteger, synchronized, or appropriate locking; volatile alone does not make increment atomic.
- **Q12 Generics:** generics provide compile-time type safety. List<?> is safely readable as Object but not writable with an arbitrary value; List<Object> is not a supertype of List<String>.
- **Q13 Resources:** resources need a clear lifecycle and should be closed, preferably with try-with-resources. AutoCloseable and suppressed exceptions are useful deeper points.
- **Q14 Service design:** validate whether the candidate separates business logic from data access and can test the service with a fake repository, without a real database.
- **Q15 Kotlin transition:** translate the filter/map pipeline. Look for understanding of data classes, val/var, null safety, collection mutability and Java platform types; syntax memorisation is not the goal.
