# Interviewer Answer & Explanation Pack

This is reviewer-only material. Candidate-facing files should contain the code and the question, not the answer or the intended teaching point.

For every code example below, the expected console output is shown. Follow-up variations include their expected output or compile/runtime behaviour. Treat these as calibration notes, not scripts: accept other correct approaches when the candidate explains the trade-offs.

## Q01 — Equality, hash-based collections and sorted sets

**Candidate code**

```java
record Employee(int id, String name) {}

Set<Employee> employees = new HashSet<>();
employees.add(new Employee(1, "Alex"));
employees.add(new Employee(1, "Alex"));
System.out.println(employees.size());
```

**Output**
```text
1
```

Records automatically generate value-based `equals()` and `hashCode()` using their components. The two separately created records have equal component values, so the set treats them as duplicates.

**Follow-up: what if this were a TreeSet instead?**

```java
Set<Employee> employees = new TreeSet<>();
employees.add(new Employee(1, "Alex"));
employees.add(new Employee(1, "Alex"));
System.out.println(employees.size());
```

**Result:** the second add throws a `ClassCastException` at runtime. A `TreeSet` needs a natural ordering (`Comparable`) or an explicit `Comparator`; this record provides neither. It is not a hash/equality question at that point—the sorted set needs to know how to compare employees.

For example, supply a comparator:

```java
Set<Employee> employees = new TreeSet<>(
    Comparator.comparingInt(Employee::id).thenComparing(Employee::name)
);
employees.add(new Employee(1, "Alex"));
employees.add(new Employee(1, "Alex"));
System.out.println(employees.size());
```

**Output**
```text
1
```

A `TreeSet` uses its comparison result to determine whether elements are duplicates. If the comparator returns zero, the second value is not added. This is why a comparator should normally be consistent with `equals()`.

**Follow-up: what if Employee were a normal class (POJO), not a record?**

If it does not override `equals()` and `hashCode()`, the original `HashSet` example prints:

```text
2
```

The default `Object.equals()` is identity-based, so two separate instances are different. A POJO can still implement value equality by overriding both methods. Ask why overriding only one is incorrect: equal objects must have equal hash codes for hash-based collections to work properly.

**What this validates:** value equality, the equals/hashCode contract, hash-based versus sorted collections, and awareness that records generate methods a plain class does not.

## Q02 — Inheritance, overriding and polymorphism

**Candidate code**
```java
Animal animal = new Dog();
animal.speak();
```

**Output**
```text
Dog
```

The object is a Dog, so the overridden instance method is selected at runtime (dynamic dispatch). The variable's declared type, Animal, controls which members are available at compile time.

**Follow-up: what if we uncomment `animal.fetch()`?**

**Result:** compilation fails. The compiler checks members against the declared type Animal, and Animal does not declare fetch(). The runtime object being a Dog does not make Dog-only methods available through an Animal reference.

Fields and static methods are hidden rather than dynamically overridden. Ask the candidate to distinguish overloading (compile-time method selection) from overriding (runtime dispatch).

## Q03 — Overloading and method resolution

**Candidate code**
```java
static void process(Object value) { System.out.println("Object"); }
static void process(String value) { System.out.println("String"); }
static void process(Integer value) { System.out.println("Integer"); }

process("hello");
process(42);
// process(null);
```

**Output while the null call is commented out**
```text
String
Integer
```

The compiler chooses the most specific applicable overload: a String argument selects `process(String)`; the int literal is boxed to Integer and selects `process(Integer)`.

**Follow-up: what happens if we uncomment `process(null)`?**

**Result:** compilation fails with an ambiguous-method error. Null can be passed to either String or Integer, and neither type is more specific than the other. The compiler cannot choose between the two overloads.

**Follow-up: how could you make the call compile?**

Cast null to the intended type:
```java
process((String) null);
```
**Output**
```text
String
```

**What this validates:** compile-time overload resolution, reference conversions/boxing, and understanding that ambiguity is detected by the compiler rather than at runtime.

## Q04 — Streams

**Candidate code**
```java
var employees = List.of(
    new Employee("Sam", true), new Employee("Jo", false),
    new Employee("Sam", true), new Employee("Alex", true)
);
var names = employees.stream()
    .filter(Employee::active)
    .map(Employee::name)
    .distinct()
    .sorted()
    .toList();
System.out.println(names);
```

**Output**
```text
[Alex, Sam]
```

- `filter` keeps active employees.
- `map` transforms Employee objects into names.
- `distinct` removes duplicate names.
- `sorted` sorts names in natural order.
- `toList` is the terminal operation and returns an unmodifiable list.

Intermediate operations are generally lazy; the terminal operation triggers traversal. Streams are not reusable. Prefer stateless, side-effect-free operations. Parallel streams are not automatically faster and can be unsafe with shared mutable state.

**Useful follow-ups:** When is a loop clearer? What would happen if the terminal operation were removed?

## Q05 — Null handling and Optional

The example creates an employee whose department is absent:

```java
record Department(String name) {}
record Employee(Department department) {}

Employee employee = new Employee(null);
```

Directly calling `employee.department().name()` throws a `NullPointerException`.

**One safe approach using guard clauses**
```java
static String departmentName(Employee employee) {
    if (employee == null || employee.department() == null) {
        return "Unknown";
    }
    return employee.department().name();
}

System.out.println(departmentName(new Employee(null)));
System.out.println(departmentName(new Employee(new Department("Finance"))));
```

**Output**
```text
Unknown
Finance
```

**An Optional-based approach**
```java
static Optional<String> departmentName(Employee employee) {
    return Optional.ofNullable(employee)
        .map(Employee::department)
        .map(Department::name);
}

System.out.println(departmentName(new Employee(null)));
System.out.println(departmentName(new Employee(new Department("Finance"))));
```

**Output**
```text
Optional.empty
Optional[Finance]
```

`Optional.ofNullable(value)` is the important starting point when the value itself might be null. `Optional.of(value)` throws if value is null. `map` safely stops and returns empty if a mapping step returns null. A caller can then use `orElse("Unknown")`, `orElseGet(...)`, or `ifPresent(...)` depending on the contract.

**Kotlin tidbit**
```kotlin
val departmentName = employee?.department?.name ?: "Unknown"
```
The safe-call operator `?.` stops the chain when a value is null; the Elvis operator `?:` supplies a fallback. Kotlin's type system distinguishes nullable and non-null types, but Java interop can expose platform types that still need care.

**Reviewer note:** Optional is most commonly useful as a return type to represent a possibly absent result. It is not necessary to wrap every field or parameter in Optional. Clarify whether absence should be represented as null, Optional.empty, a default, or a validation error.

## Q06 — Choosing a collection for repeated lookups

**Candidate prompt:** We have a collection of blocked account IDs. We check whether an ID is present thousands of times. Which collection would you choose, and why? What would change if we needed to preserve insertion order or allow duplicates?

Example:
```java
List<String> blocked = List.of("A12", "B34", "C56");
String candidate = "B34";
System.out.println(blocked.contains(candidate));
```

**Output**
```text
true
```

A `List` is fine for a small collection or when order/duplicates matter. For frequent membership checks, a `HashSet` is usually a better fit: average lookup is O(1), versus O(n) for a list scan. A `LinkedHashSet` preserves insertion order while enforcing uniqueness. A `TreeSet` keeps sorted order, with O(log n) lookup, and needs comparable elements or a comparator.

**Example using a set**
```java
Set<String> blocked = new HashSet<>(List.of("A12", "B34", "C56"));
System.out.println(blocked.contains("B34"));
```

**Output**
```text
true
```

The conversion has a cost, so it makes sense when the collection is reused for many lookups. The intended question is not “name the fastest collection”; it is “choose based on required behaviour, data size and operations”.

## Q07 — Control flow and tracing

**Original code**
```java
int total = 0;
for (int i = 1; i <= 5; i++) {
    if (i == 3) continue;
    total += i;
}
System.out.println(total);
```

**Output**
```text
12
```

The loop adds 1, 2, 4 and 5. When `i == 3`, `continue` skips the rest of that iteration and proceeds to the next iteration.

**Follow-up: what if we change `continue` to `break`?**

**Output**
```text
3
```

When `i == 3`, `break` exits the loop entirely. Only 1 and 2 have been added.

**Optional follow-up:** ask what a labelled break does in nested loops. It exits the labelled outer loop, not merely the innermost loop.

## Q08 — Exceptions

Checked exceptions must be caught or declared; unchecked exceptions are subclasses of `RuntimeException` (or `Error`). Catch exceptions where recovery, translation or meaningful handling is possible. Avoid swallowing them or catching overly broad types without a reason. Preserve causes when wrapping exceptions.

**Useful follow-up:** when should a method throw an exception versus return a result that represents failure?

## Q09 — Discount calculator and boundary conditions

**Candidate code**
```java
static double total(double price, int quantity) {
    // Apply a 10% discount when quantity is 10 or more.
    return price * quantity;
}

System.out.println(total(12.50, 9));
System.out.println(total(12.50, 10));
```

**Output from the starter implementation**
```text
112.5
125.0
```

The starter method does not yet apply the discount. A correct implementation should clarify whether the discount applies at exactly 10, then apply it at and above that boundary.

One possible simple implementation (not recommended for production money calculations):
```java
static double total(double price, int quantity) {
    double subtotal = price * quantity;
    return quantity >= 10 ? subtotal * 0.90 : subtotal;
}
```

**Output**
```text
112.5
112.5
```

For money, prefer `BigDecimal` constructed from strings (or integer minor units such as pence) and define a rounding policy. Avoid `new BigDecimal(12.50)`, which captures the binary floating-point approximation.

**Suggested tests:** quantities 9, 10 and 11; zero and negative quantity; zero/negative price; rounding; invalid inputs. Ask what the business rule should be rather than assuming every edge case.

## Q10 — Code review and refactoring

**Candidate prompt:** Read the method and talk through anything you would change. Pick one improvement and explain how you would check that behaviour has not changed.

```java
static List<String> names(List<String> input) {
    List<String> result = new ArrayList<>();
    if (input != null) {
        for (String value : input) {
            if (value != null && !value.isEmpty()) result.add(value.toUpperCase());
        }
    }
    return result;
}

System.out.println(names(Arrays.asList("alex", null, "", "sam")));
```

**Output**
```text
[ALEX, SAM]
```

This is primarily a code-review conversation, not necessarily a second coding exercise. Ask the candidate to identify issues, prioritise them, and optionally implement one small change.

**Things a strong candidate might raise**
- What should null input mean: empty result, or invalid input? Make the contract explicit.
- Should whitespace-only strings be ignored? Current code keeps them because `" "` is not empty.
- Use `Locale.ROOT` for locale-independent machine transformations.
- Extract a predicate or use a stream only if it improves readability; the loop is already understandable.
- Add tests before refactoring, including null input, null elements, empty strings, whitespace and locale-sensitive text.

**One possible revised implementation**
```java
static List<String> names(List<String> input) {
    if (input == null) return List.of();

    return input.stream()
        .filter(Objects::nonNull)
        .map(String::trim)
        .filter(name -> !name.isEmpty())
        .map(name -> name.toUpperCase(Locale.ROOT))
        .toList();
}

System.out.println(names(Arrays.asList("alex", null, "", " sam ")));
```

**Output**
```text
[ALEX, SAM]
```

This version intentionally changes the whitespace behaviour by trimming values and dropping whitespace-only entries. The candidate should notice and discuss that behaviour change rather than blindly refactor.

## Q11 — Concurrency

Race conditions occur when threads access shared mutable state without adequate coordination. `synchronized` provides mutual exclusion and visibility; atomic classes support atomic operations; concurrent collections are designed for concurrent access. A thread-safe container does not automatically make a multi-step check-then-act operation atomic.

**Useful follow-up:** why is incrementing a shared plain `int` not thread-safe? What does atomicity mean for a check-then-act operation?

## Q12 — Generics

Generics provide compile-time type safety and reduce casts. Java generics are invariant: a `List<String>` is not a `List<Object>`, even though String is an Object.

For example:
```java
static <T> T first(List<T> values) {
    return values.isEmpty() ? null : values.get(0);
}

List<String> words = List.of("one", "two");
System.out.println(first(words));
```

**Output**
```text
one
```

**Useful explanation:** `List<String>` can only contain strings through its typed API. `List<Object>` can contain any object. `List<?>` means a list of some unknown element type: you can safely read elements as Object, but cannot add an arbitrary String or other value (apart from null).

**Useful follow-up:** why use a generic method or generic class? What problem does it solve compared with using Object and casting? Type erasure is an optional deeper discussion, not a requirement.

## Q13 — Resource lifecycle

**Candidate code**
```java
BufferedReader reader = new BufferedReader(new StringReader("hello"));
System.out.println(reader.readLine());
```

**Output**
```text
hello
```

The reader is not explicitly closed. In real code, resources such as files, streams, sockets and database connections should have a clear owner and lifecycle.

**One appropriate implementation**
```java
try (BufferedReader reader =
         new BufferedReader(new StringReader("hello"))) {
    System.out.println(reader.readLine());
}
```

**Output**
```text
hello
```

Try-with-resources closes the resource automatically, including when an exception occurs in the try body. It works with `AutoCloseable` resources. If both the body and close operation throw, the body exception remains primary and the close exception is recorded as a suppressed exception.

**Reviewer note:** Do not lead with “how do you use try-with-resources?” Let the candidate notice the lifecycle issue.

## Q14 — Service design and testability

This question is intended to validate how a candidate structures business logic and isolates dependencies, rather than repeat the money/rounding discussion in Q09.

**Candidate prompt:** Imagine a service that retrieves a customer's transactions from a repository and calculates a summary. Where would you put the calculation? How would you test it without connecting to a real database?

**Good answer signals**
- Keep business rules in a method/class that can be tested independently.
- Put database access behind a repository or other dependency.
- Inject the dependency rather than constructing a database client inside the service.
- Test normal cases, empty results and error behaviour.
- Avoid unnecessary layers for a trivial feature; explain the trade-off.

**Optional sketch**
```java
interface TransactionRepository {
    List<Transaction> findForCustomer(String customerId);
}

class TransactionSummaryService {
    private final TransactionRepository repository;

    TransactionSummaryService(TransactionRepository repository) {
        this.repository = repository;
    }

    List<Transaction> transactionsFor(String customerId) {
        return repository.findForCustomer(customerId);
    }
}
```

There is no console output for this sketch. It is a discussion aid, not a required implementation. Ask how a fake repository could be supplied in a unit test.

## Q15 — Java to Kotlin transition

**Candidate code**
```java
record Employee(String name, boolean active) {}

var names = List.of(new Employee("Sam", true), new Employee("Jo", false))
    .stream()
    .filter(Employee::active)
    .map(Employee::name)
    .toList();

System.out.println(names);
```

**Output**
```text
[Sam]
```

**One idiomatic Kotlin equivalent**
```kotlin
data class Employee(val name: String, val active: Boolean)

val names = listOf(
    Employee("Sam", true),
    Employee("Jo", false)
)
    .filter { it.active }
    .map { it.name }

println(names)
```

**Output**
```text
[Sam]
```

**Reviewer notes:** use this to explore the candidate's ability to read or reason about Kotlin, not to test memorised syntax. Useful discussion points include data classes, `val` versus `var`, nullable types and safe calls, collection mutability, lambdas and extension functions. `val` makes the reference read-only; it does not guarantee deep immutability. Java platform types can weaken Kotlin's null-safety guarantees.

---

## Coding Exercise A — Transaction Summary

The starter's sample input should produce:

```text
[COFFEE, RENT]
```

The runnable interviewer solution in `answers/TransactionSummary.java` prints the same output. A straightforward loop is a good solution. Streams are also acceptable if readable.

```java
import java.util.List;
import java.util.Locale;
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
            .map(s -> s.toUpperCase(Locale.ROOT))
            .toList();
    }
}
```

Discuss whether missing descriptions should be ignored or rejected, whether returning an unmodifiable list is desirable, and whether null input should mean an empty result or invalid input. This sample skips null elements/descriptions and returns an empty list for null input.

## Coding Exercise B — Word Frequency

The runnable reference class prints the same counts from both the enhanced-for loop and Stream implementations:

```text
{java=2, kotlin=1, is=1, fun=1}
{java=2, kotlin=1, is=1, fun=1}
```

The candidate should not need advanced regular-expression knowledge. A simple English-text solution is sufficient for this exercise.

**Loop solution**
```java
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

static Map<String, Integer> countWords(String text) {
    Map<String, Integer> counts = new HashMap<>();
    if (text == null || text.isBlank()) return counts;

    String[] words = text.toLowerCase(Locale.ROOT).split("[^a-z0-9]+");
    for (String word : words) {
        if (!word.isBlank()) {
            counts.merge(word, 1, Integer::sum);
        }
    }
    return counts;
}

System.out.println(countWords("Java, Kotlin! java is fun."));
```

**Output** (HashMap iteration order is not guaranteed; these are the entries):
```text
{java=2, kotlin=1, is=1, fun=1}
```

The regex means “one or more characters that are not a–z or 0–9”, so punctuation and spaces act as separators. This intentionally keeps the exercise to basic ASCII/English text; Unicode-aware tokenisation can be an optional extension, not an expectation.

**Stream alternative**
```java
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

static Map<String, Long> countWordsWithStreams(String text) {
    if (text == null || text.isBlank()) return Map.of();

    return Arrays.stream(text.toLowerCase(Locale.ROOT).split("[^a-z0-9]+"))
        .filter(word -> !word.isBlank())
        .collect(Collectors.groupingBy(
            word -> word,
            Collectors.counting()
        ));
}

System.out.println(countWordsWithStreams("Java, Kotlin! java is fun."));
```

**Output** (map iteration order is not guaranteed):
```text
{java=2, kotlin=1, is=1, fun=1}
```

The stream version splits the text, creates a stream of tokens, filters empty tokens, groups by each token, and counts each group. `Collectors.counting()` produces `Long` values, hence the return type `Map<String, Long>`.

A candidate who writes a correct loop should not be marked down for not knowing the collector syntax. Streams are an optional follow-up: “Can you think of a more declarative way to express this?”

## Suggested coding assessment

Score each dimension 1–4:
- **Clarification:** asks/identifies assumptions.
- **Correctness:** handles normal cases and edge cases.
- **Structure:** readable, appropriately decomposed code.
- **Testing:** checks representative and boundary inputs.
- **Reasoning:** explains decisions and trade-offs.

A simple, correct solution with clear reasoning is stronger than a clever solution the candidate cannot explain.
