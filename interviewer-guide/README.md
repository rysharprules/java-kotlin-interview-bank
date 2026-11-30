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

### Q01 Equality, collections, mutability
Record value equality; both record instances are equal, so HashSet stores one. Explain equals/hashCode contract. Mutable hash keys are dangerous. Kotlin data classes generate value equality.

### Q02 Polymorphism
Overridden instance methods dispatch at runtime. Compile-time type controls accessible members; Dog-specific fetch isn't on Animal. Discuss composition and interfaces.

### Q03 Overloading
Overload selection is compile-time. String wins for a string literal, Integer for 42 via boxing; process(null) is ambiguous between unrelated String and Integer overloads.

### Q04 Streams
Filter, map, distinct, sort, terminal toList. Intermediate operations are lazy. Avoid side effects; discuss flatMap and parallelism only when relevant.

### Q05 Null
Recognize null dereference; choose contract deliberately (validation, nullable return, Optional, domain result). Kotlin safe-call and Elvis; don't blindly replace all nulls with defaults.

### Q06 Collections
List contains linear scan; HashSet average constant-time lookup. Consider set conversion cost, duplicates, order, memory and hash quality. HashMap/LinkedHashMap/TreeMap trade-offs.

### Q07 Control flow
Output is 12. Continue skips 3. Labelled break exits the labelled loop; candidate should trace rather than guess.

### Q08 Exceptions
Invalid input and valid age 0 become indistinguishable. Discuss validation, error/result types, exception boundaries, checked/unchecked, propagation and try-with-resources.

### Q09 Testing
Boundary cases at 9/10/11, zero/negative, rounding, invalid inputs. Money should generally use BigDecimal or integer minor units, not binary floating point.

### Q10 Refactoring
Maintain behavior but clarify contract: null input, null elements, blank strings, locale-aware case conversion, immutability, tests. Readability beats cleverness.

### Q11 Concurrency
count++ is read-modify-write and not atomic. Use AtomicInteger, synchronized, or appropriate locking; volatile alone does not make increment atomic. Discuss visibility and race conditions.

### Q12 Generics
List<?> is safely readable as Object but not writable except null; List<Object> is not a supertype of List<String>. Bounded type parameters and PECS where relevant.

### Q13 Resources
Close resources, preferably try-with-resources. AutoCloseable, suppressed exceptions and cleanup on exceptional paths.

### Q14 Service design
Clarify definition of valid, null policy, currency, rounding, and scale. Use BigDecimal, separate concerns, test; consider large data, streaming/paging and grouping.

### Q15 Kotlin transition
Equivalent pipeline: filter active, map names. Expect val/var, data class, null safety, immutable List vs MutableList, extension functions and familiarity with Java platform types. Adaptability matters more than syntax memorization.
