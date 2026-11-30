# Interviewer Answer & Explanation Pack

This folder is interviewer reference material. It is deliberately separate from the candidate-facing prompts. These are example answers, not the only acceptable solutions.

Use answers to calibrate reviewers and prepare follow-up questions. Evaluate the candidate's reasoning and implementation—not whether they reproduce these exact examples.

## Q01 — Equality, collections and mutability
- A record's generated equality/hash code is value-based across its record components.
- `==` compares references for objects; `equals` compares logical equality when overridden.
- Hash-based collections use `hashCode` to find a bucket and `equals` to distinguish entries. Equal objects must have equal hash codes.
- Mutating fields used by `equals/hashCode` while an object is a key in a `HashMap`/`HashSet` can make it difficult to find/remove.
- Probe: why use an immutable key? What happens if only `equals` is overridden?

## Q02 — Inheritance, overriding and polymorphism
- An overridden instance method is selected at runtime based on the object's actual class (dynamic dispatch).
- A variable's declared type controls which members are available at compile time.
- Fields and static methods are hidden, not dynamically overridden.
- Probe: explain the difference between overload resolution and overriding.

## Q03 — Overloading and method resolution
- Overloads are resolved at compile time using the declared argument types and applicable conversion rules.
- Overriding is runtime dispatch for an instance method already selected by the compiler.
- `null` can make overloads ambiguous when multiple unrelated reference-type overloads match.
- Probe: what changes if the argument is cast to a particular type?

## Q04 — Streams
- A stream pipeline has a source, intermediate operations and a terminal operation. Intermediate operations are generally lazy.
- A terminal operation triggers traversal; streams are not reusable.
- Prefer stateless, side-effect-free operations. Parallel streams are not automatically faster and can be unsafe with shared mutable state.
- Probe: when is a loop clearer? What does `toList()` guarantee about mutability?

## Q05 — Null handling
- Null represents absence but creates runtime risk when dereferenced.
- Make API contracts clear; validate at boundaries. Use `Optional` primarily as a return type for a potentially absent value, not indiscriminately for fields/parameters.
- Avoid nested null checks where a clear guard clause or transformation is simpler.
- Probe: distinguish empty collection, absent value and invalid input.

## Q06 — Choosing collections
- `List`: ordered sequence, duplicates allowed, index-based access.
- `Set`: uniqueness; ordering depends on implementation (`HashSet`, `LinkedHashSet`, `TreeSet`).
- `Map`: key-to-value association; key uniqueness.
- Choose based on required operations and semantics, not familiarity. Consider complexity, ordering, mutability and thread-safety.
- Probe: what data structure suits fast membership checks? When do you need insertion order?

## Q07 — Control flow and tracing
- Strong candidates trace execution carefully, including branches, loop boundaries, mutation and return paths.
- Ask them to articulate intermediate state rather than guess the output.
- Probe: change one condition or boundary and ask how behaviour changes.

## Q08 — Exceptions
- Checked exceptions must be caught or declared; unchecked exceptions are subclasses of `RuntimeException` (or `Error`).
- Catch exceptions where recovery, translation or meaningful handling is possible. Avoid swallowing them or catching overly broad types without a reason.
- Preserve causes when wrapping exceptions. Use `try-with-resources` for closeable resources.
- Probe: when should an exception be thrown vs returning a result?

## Q09 — Discount calculator / boundaries
- Clarify business rules first: percentage units, maximum discount, rounding, invalid inputs, currency precision and whether discounts may exceed the original price.
- Use `BigDecimal` for money, with explicit rounding policy; avoid binary floating-point for monetary arithmetic.
- Keep calculation pure where possible and test boundaries.
- Probe: zero, negative amount, 0%/100%, over-100%, rounding, null/invalid values.

## Q10 — Refactoring
- Preserve observable behaviour while improving clarity or structure.
- Look for duplicated logic, unclear names, long methods, hidden side effects, unnecessary complexity and poor separation of concerns.
- Small steps with tests are safer than a large rewrite.
- Probe: what would they change first, and how would they prove behaviour stayed the same?

## Q11 — Concurrency
- Race conditions occur when threads access shared mutable state without adequate coordination.
- `synchronized` provides mutual exclusion and visibility; atomic classes support atomic operations; concurrent collections are designed for concurrent access.
- Thread safety is a design property. Avoid assuming a thread-safe container makes compound operations atomic.
- Probe: why is incrementing a plain int not thread-safe? What does atomicity mean for check-then-act?

## Q12 — Generics
- Generics provide compile-time type safety and reduce casts.
- Java generics are invariant: `List<Dog>` is not a subtype of `List<Animal>`.
- PECS: producer extends, consumer super, when variance is needed.
- Probe: why can you read an `? extends T` but not safely add a T? What is type erasure?

## Q13 — Resource lifecycle
- Use try-with-resources for `AutoCloseable` resources; resources close even when an exception occurs.
- Understand ownership: whoever opens/creates a resource generally owns closing it, unless documented otherwise.
- Probe: what happens if both the body and close throw? Why is explicit finally often inferior?

## Q14 — Service design
- Separate responsibilities, validate input, keep domain logic testable and make external dependencies explicit.
- Consider error contracts, idempotency, observability, transaction boundaries and dependency injection appropriate to scale.
- Avoid unnecessary abstraction for a tiny problem; explain trade-offs.
- Probe: how would you unit-test without a database/network? What belongs in the service vs repository?

## Q15 — Java to Kotlin transition
- Kotlin is interoperable with Java, but nullability, mutability, data classes, extension functions, properties, lambdas and scope functions affect idiomatic code.
- A Java `Optional`-returning API may appear differently from Kotlin APIs; platform types from Java need care.
- Kotlin's `val` means read-only reference, not necessarily deeply immutable object.
- Probe: translate a simple Java data class/method; discuss nullable types and collection mutability.

---

## Coding Exercise A — Transaction Summary

A straightforward loop is a good solution. Streams are also acceptable if readable.

```java
import java.util.List;
import java.util.Objects;

public class TransactionSummary {
    record Transaction(String description, int amountInPence, Status status) {}
    enum Status { COMPLETED, PENDING, FAILED }

    static List<String> summarise(List<Transaction> transactions) {
        if (transactions == null) return List.of();

        return transactions.stream()
            .filter(Objects::nonNull)
            .filter(t -> t.status() == Status.COMPLETED)
            .filter(t -> t.amountInPence() > 0)
            .map(Transaction::description)
            .filter(Objects::nonNull)
            .map(String::trim)
            .filter(s -> !s.isEmpty())
            .map(String::toUpperCase)
            .toList();
    }
}
```

Discuss: Locale-sensitive uppercasing (for machine-stable output use `toUpperCase(Locale.ROOT)`); whether missing descriptions should be ignored or rejected; and whether returning an unmodifiable list is desirable. This sample chooses to skip null elements/descriptions and return an empty list for null input—candidates should clarify requirements.

## Coding Exercise B — Word Frequency

```java
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class WordFrequency {
    static Map<String, Integer> countWords(String text) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        if (text == null || text.isBlank()) return counts;

        for (String word : text.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}]+")) {
            if (!word.isBlank()) counts.merge(word, 1, Integer::sum);
        }
        return counts;
    }
}
```

A loop with `Map.merge` is concise and understandable. `LinkedHashMap` preserves first-seen order, though the prompt does not require ordering. Discuss Unicode, punctuation, locale, empty input and complexity (linear in the input length, ignoring map-operation details).

## Suggested coding assessment

Score each dimension 1–4:
- **Clarification:** asks/identifies assumptions.
- **Correctness:** handles normal cases and edge cases.
- **Structure:** readable, appropriately decomposed code.
- **Testing:** checks representative and boundary inputs.
- **Reasoning:** explains decisions and trade-offs.

A candidate who produces a correct, simple loop and explains it well should not be marked down for not using streams.
