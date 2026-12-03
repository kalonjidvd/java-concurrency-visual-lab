# Java Concurrency Visual Lab

**UML-first, test-driven Java concurrency experiments | NYONGA ACADEMY**

> **Public preview — work in progress.** This is an independent learning laboratory, **not** a production-ready synchronization library.

## Engineering approach

**PlantUML → RED → IntelliJ DEBUG → GREEN → REFACTOR → regression tests**

We study thread interleavings, atomicity, lock ownership, synchronization, and the Java Memory Model through small, executable examples.

## First public exercise

The `AdmissionGate` example shows:
- in-process admission control with `ReentrantLock`;
- idempotent permit closure with `AtomicBoolean.compareAndSet`;
- coordination between permit release and a bounded drain using `Condition`;
- JUnit 5 tests for concurrent permit closure, closure, and timeout.

This **standalone example** was independently prepared for the public workshop. It is *not* a direct copy of the larger private application or the full local laboratory.

## Running locally

Requirements: **Java 21** and **Maven 3.9+**.

```bash
mvn clean test
```

See `src/test/java/org/nyonga/academy/concurrency/AdmissionGateTest.java` and `docs/blueprints/01-admission-gate.puml`.

## Learning milestones and roadmap

The separately maintained local laboratory has reported **10 passing JUnit tests** covering deterministic races, CAS, lock contention, admission/closure ordering, and successful condition draining. Those ten tests **have not been migrated to this public repository**. The public repository contains only the exercises visible in its own source tree, which must be independently tested.

Next: controlled RED demonstrations, timeout and interruption edge cases, debugger walkthroughs, JCStress, and AQS. Read [the roadmap](docs/ROADMAP.md).

## Scope

This is an **in-process** concurrency model. It does not coordinate independent JVMs, guarantee external message delivery, or replace persistent transactions.

## Français

Laboratoire pédagogique Java sur la concurrence : **UML d'abord**, scénarios **JUnit RED/GREEN**, observations du débogueur IntelliJ (Threads, Frames, logpoints), puis refactoring. La publication est progressive et distincte des projets applicatifs privés.

## License

No license has been selected yet. Public visibility does not itself grant redistribution rights.
