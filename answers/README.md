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

**Result:** the first add throws a `ClassCastException` at runtime. A `TreeSet` needs a natural ordering (`Comparable`) or an explicit `Comparator`; this record provides neither. It attempts to compare the first element as it is inserted, so the failure happens before a second value is added. It is not a hash/equality question at that point—the sorted set needs to know how to compare employees.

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
static void process(Collection<String> values) {
    System.out.println("Collection");
}

static void process(List<String> values) {
    System.out.println("List");
}

Collection<String> values = List.of("one", "two");
process(values);
```

**Output**
```text
Collection
```

Although the object created by `List.of(...)` is a List, the variable is declared as `Collection<String>`. Overload resolution happens at compile time and uses the declared (compile-time) type of the argument expression. Therefore `process(Collection<String>)` is selected.

**Follow-up: what if line 9 were changed to `List<String> values = List.of(...)`?**

**Output**
```text
List
```

Now the compiler sees a List argument, so the more specific `process(List<String>)` overload is selected.

This is a useful contrast with overriding: overload selection is compile-time; overridden instance-method dispatch is runtime and uses the actual object's class. This is the key distinction to listen for.

## Q04 — Streams

**Candidate code output**
```text
[Alex, Sam]
```

- `filter` keeps active employees.
- `map` transforms Employee objects into names.
- `distinct` removes duplicate names.
- `sorted` sorts names in natural order.
- `toList` is the terminal operation and returns an unmodifiable list.

**Follow-up: what if we remove `.toList()`? What is `names`, and what does println print?**

The expression assigned to `names` is now a `Stream<String>`, not a List. Since the pipeline has no terminal operation, it has not been executed. Printing the stream prints its stream description/identity, not the employee names; the exact identity/hash portion is not stable. It will look broadly like:
```text
java.util.stream.ReferencePipeline$...
```

The important answer is that intermediate operations are lazy and a terminal operation such as `toList()`, `collect()`, `forEach()` or `count()` is needed to consume the stream. Do not require an exact stream identity string.

Streams are not reusable. Prefer stateless, side-effect-free operations. Parallel streams are not automatically faster and can be unsafe with shared mutable state.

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

The updated candidate example uses nested loops and a labelled break.

**Output**
```text
1,1
1,2
1,3
2,1
```

When row 2, column 2 is reached, `break outer` exits the outer loop entirely. An ordinary `break` would exit only the innermost loop; the outer loop would continue with row 3.

**Follow-up:** “What's the difference between break and a labelled break?”

A good answer: ordinary `break` exits the nearest enclosing loop or switch. A labelled break exits the statement carrying that label, which is useful for leaving nested loops in one step.

## Q08 — Exceptions

The candidate example currently prints:
```text
0
0
```

The problem is that a valid age of zero and invalid input both produce the same result. Returning a magic value loses information and can hide bad input.

**One better option: return OptionalInt**
```java
static OptionalInt parseAge(String input) {
    try {
        return OptionalInt.of(Integer.parseInt(input));
    } catch (NumberFormatException e) {
        return OptionalInt.empty();
    }
}

System.out.println(parseAge("0"));
System.out.println(parseAge("unknown"));
```

**Output**
```text
OptionalInt[0]
OptionalInt.empty
```

The key change in the catch is returning `OptionalInt.empty()` rather than `0`. Another valid choice is to let `NumberFormatException` propagate if the caller is expected to handle invalid input.

**Checked vs unchecked**
- Checked exceptions must be caught or declared in the method signature (for example, `IOException`).
- Unchecked exceptions are subclasses of `RuntimeException`; the compiler does not require them to be caught or declared (for example, `NumberFormatException`).
- Catch where you can recover, translate, or add useful context. Avoid swallowing exceptions or catching overly broad types without a reason.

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

**Candidate prompt:** “What do you think of this code? What issues do you see?”

**Original output**
```text
[ALEX, SAM]
```

This is a short code-review discussion. Ask the candidate to identify and prioritise issues, not to rewrite the whole method. Useful observations include:
- Null input silently returns an empty list. Is that the intended contract?
- Null elements are ignored.
- Whitespace-only strings are retained because `isEmpty()` does not trim.
- `toUpperCase()` uses the default locale; `Locale.ROOT` is safer for machine-oriented transformations.
- The method is readable, and a stream rewrite is not automatically an improvement.
- Tests should capture existing behaviour before changing it.

**Reviewer-only revised implementation (do not show initially)**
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

This version deliberately trims values and drops whitespace-only entries, so it changes behaviour. Keep it as an optional extension only after the candidate has reviewed the original; asking them to compare the two can reveal whether they notice behavioural changes.

## Q11 — Concurrency

The issue is that `count++` is a read-modify-write sequence, not one atomic operation. Two threads can read the same old value and overwrite one another's increments. The final count can therefore be lower than the total number of calls.

**Two standard fixes**

Synchronize the increment and read:
```java
static class SynchronizedCounter {
    private int count;
    synchronized void increment() { count++; }
    synchronized int value() { return count; }
}
```

Or use an atomic type:
```java
static class AtomicCounter {
    private final AtomicInteger count = new AtomicInteger();
    void increment() { count.incrementAndGet(); }
    int value() { return count.get(); }
}
```

Both make the increment thread-safe. `AtomicInteger` is concise for a simple counter; `synchronized` is useful when a larger group of operations must be protected together. `volatile` alone does not make `count++` atomic.

## Q12 — Generics

**Candidate code**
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

Start by asking: “What is happening here, and what does it print?” The method is generic: the compiler infers `T` as String from the declared argument type `List<String>`, so the result is a String and no cast is needed at the call site.

**Follow-up: what if we change the declared type on the list?**
- `List<Object> words = List.of("one", "two");` is valid; the generic method infers `T` as Object. `println` still prints `one`, but the result's compile-time type is Object.
- `List<?> words = List.of("one", "two");` is also valid. The method infers a captured unknown type; the returned value can be passed to println as Object.
- `List<String>` is not assignable to `List<Object>`; generic types are invariant.

**Further follow-up: what is type erasure?**

Java implements generics largely through compile-time type checking. At runtime, generic type parameters are erased (typically to their bound, or Object when unbounded), with compiler-inserted casts where needed. This is why you cannot normally write `new T()` or check `instanceof List<String>` directly.

Do not expect a detailed bytecode explanation. The main signal is that the candidate understands compile-time type safety and can explain the broad idea of erasure.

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

## Q14 — Service design and testability (back burner)

Keep this as an optional question rather than part of the standard interview. It is mainly about testability and dependency isolation.

If used, ask conversationally: “How would you test a service that depends on a repository without connecting to a real database?” A reasonable answer is to provide a fake or mock repository, stub the expected return values, and verify the service's behaviour. Candidates may mention Mockito or another mocking library, but do not require a particular framework. For a simple service, a hand-written fake may be enough.

This is not a priority for the current role-specific interview, so it is fine to skip.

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
