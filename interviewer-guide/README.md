# Interviewer guide

## Suggested 60-minute flow
- 5 min: introductions and role context
- 15 min: fundamentals and verbal follow-ups
- 10 min: short coding prompt or code review
- 20 min: practical coding or engineering depth
- 10 min: Java-to-Kotlin transition and candidate questions

Don't ask all 15. Choose questions based on the candidate's experience and the time available. The current priority set is Q01, Q02, Q03, Q04, Q05, Q07, Q08, Q09, Q10, Q11, Q12, Q13 and Q15.

## Candidate versus reviewer material

Candidate-facing code in `questions/` should contain only the code they need to inspect or complete. Keep follow-up questions verbal and keep expected answers, outputs and variations in `answers/README.md`. Q05 and Q09 are suitable short coding prompts that can be pasted into Webex chat.

## Question selection notes

- **Q01 Equality:** ask what the HashSet size prints. Then ask verbally what changes with TreeSet, and what changes if Employee becomes a normal class without equals/hashCode.
- **Q02 Polymorphism:** ask why the overridden method on the Dog object is called, and why a Dog-only method cannot be called through an Animal reference.
- **Q03 Overloading:** ask what the call prints. Then change the declared variable type from Collection<String> to List<String> and ask why the selected overload changes. Contrast compile-time overload resolution with runtime overriding.
- **Q04 Streams:** ask them to explain the pipeline and output. Then remove toList(): what is the type of names, and what does println show? Listen for lazy evaluation and the need for a terminal operation.
- **Q05 Null handling:** give the short scaffold and ask them to implement a safe department-name lookup. Discuss guard clauses, Optional and Kotlin safe-call/Elvis syntax.
- **Q06 Collections:** back burner. Ask which collection they would choose for repeated membership checks and why, if useful.
- **Q07 Control flow:** ask what the nested-loop example prints. Follow up: “What's the difference between break and a labelled break?”
- **Q08 Exceptions:** ask about the output and why returning zero is problematic. Probe checked versus unchecked exceptions and a better return/error strategy.
- **Q09 Discount:** ask them to implement the stated 10-or-more boundary. Discuss tests at 9, 10 and 11, invalid values and money representation.
- **Q10 Code review:** ask “What do you think of this code? What issues do you see?” Keep the revised implementation hidden initially; optionally show it after their review and ask what behaviour changes.
- **Q11 Concurrency:** ask why count++ can lose updates. Ask for two fixes: synchronized and AtomicInteger.
- **Q12 Generics:** ask what the generic method does and prints. Change List<String> to List<Object> or List<?> and ask what changes; optionally ask for a high-level explanation of type erasure.
- **Q13 Resources:** let the candidate notice the missing close and explain try-with-resources.
- **Q14 Service design/testing:** back burner, not required for the standard interview.
- **Q15 Java to Kotlin:** ask them to explain or translate the simple filter/map pipeline. Look for conceptual understanding rather than memorised syntax.

## Scoring (1–4)
1 — Weak: struggles to explain or make progress, little awareness of risks.
2 — Developing: partial understanding; needs prompts; misses important cases.
3 — Competent: sound explanation and workable approach; identifies key cases.
4 — Strong: clear mental model, thoughtful trade-offs, robust solution and tests.

Rate evidence across fundamentals, problem-solving, code quality, testing, engineering judgement, communication and Kotlin adaptability. Write observable evidence, not personality impressions.

Use `answers/README.md` for exact outputs, expected compile/runtime behaviour, sample solutions and interviewer-only follow-ups. Accept other correct approaches when the candidate can explain their trade-offs.
