# Coding Exercises

These are intended for the practical portion of an interview. Give the candidate the prompt and starter class, but keep the `answers/` folder for interviewer reference.

Candidates may use an IDE, run the code, and write tests or small examples. Ask them to explain trade-offs as they work.

## Exercise A — Transaction Summary (15–20 minutes)

File: `TransactionSummary.java`

Given a list of transactions:
1. Ignore transactions that are not `COMPLETED`.
2. Ignore transactions with a non-positive amount.
3. Return the completed transaction descriptions, trimmed and converted to uppercase.
4. Preserve the original order.
5. Handle a null input list sensibly (ask the candidate what behaviour they would choose).

Follow-ups: implement with loops and then streams; discuss nulls, immutability, tests, and whether the method should mutate its input.

## Exercise B — Word Frequency (15–20 minutes)

File: `WordFrequency.java`

Implement a method that counts words in a sentence, case-insensitively. Treat spaces and punctuation as separators, ignore blank tokens, and return counts.

This exercise uses basic English letters and digits. Advanced regular-expression or Unicode tokenisation knowledge is not expected.

Example input: `"Java, Kotlin! java is fun."`

Expected counts: `java=2, kotlin=1, is=1, fun=1`

Follow-ups: ask the candidate to explain their approach, then optionally whether they can express it using Java Streams. Discuss ordering, complexity, empty/null input, and how they would test it. A correct enhanced-for loop is a perfectly good answer; Streams are an optional extension.

## Interview guidance

- Pick one exercise, not both, in a standard 60-minute interview.
- Start with a working straightforward solution; optimisation is secondary.
- Encourage the candidate to clarify requirements and test edge cases.
- Don't penalise syntax lookup. Assess reasoning, structure, correctness, and communication.
