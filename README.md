# Java Concurrency Visual Lab

**UML first → JUnit RED/GREEN → IntelliJ DEBUG → REFACTOR**  
*NYONGA ACADEMY | independent public workshop*

> **Status: work in progress.** This is a standalone, in-process teaching example — **not** a production-ready concurrent library and not a distributed lock.

## Try the example

Requirements: Java 21, Maven 3.9+.

```bash
mvn clean test
```

The `workshop` branch contains [AdmissionGate.java](src/main/java/org/nyonga/academy/concurrency/AdmissionGate.java), [AdmissionGateTest.java](src/test/java/org/nyonga/academy/concurrency/AdmissionGateTest.java), and [a PlantUML blueprint](docs/blueprints/01-admission-gate.puml).

The example demonstrates:
- Exclusive admission and accounting with `ReentrantLock`.
- Idempotent permit release with `AtomicBoolean.compareAndSet()`.
- Graceful draining using `Condition.awaitNanos()` / `signalAll()`.
- A bounded condition wait which does **not** include time acquiring the lock.
- Timeout leaves admissions closed and existing permits valid.

### Source vs local workshop

**This public preview contains four JUnit tests** written specifically for the standalone example. The separate, isolated local learning laboratory reported **ten GREEN tests** as of 2 December 2026. Those original ten tests and the original 13-series blueprints have **not** been imported or independently verified here. They must not be represented as public passing tests.

## How we learn

We visualize a race, force the RED, observe both thread stacks (breakpoints, logpoints, `Threads` and `Frames`), fix the invariant, and refactor without changing behavior.

Roadmap: [docs/ROADMAP.md](docs/ROADMAP.md). Future topics include JCStress, AQS internals, interruption and true deadline budgeting.

## Boundaries

One JVM only. An admission permit is not a remote message acknowledgment, distributed lease, or persistent transaction. Do not use this workshop sample in a financial or production application without separate engineering review.

## Français

Atelier pédagogique Java sur la concurrence : diagrammes PlantUML, TDD avec scénarios RED/GREEN, débogueur IntelliJ, puis refactoring. Le dépôt est publié progressivement, sans réutiliser le code applicatif privé.

## License

License not selected. Public source visibility does not by itself grant reuse permissions.
