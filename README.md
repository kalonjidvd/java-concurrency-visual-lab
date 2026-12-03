# Java Concurrency Visual Lab

**UML FIRST → TDD RED/GREEN → IntelliJ DEBUG → REFACTOR**  
*NYONGA ACADEMY | public learning workshop*

> **Public preview / Work in progress.** This is an independent educational repository, not a production synchronization framework.

## Browse the workshop

The **[`workshop` branch](../../tree/workshop)** contains the first standalone Java 21 example, JUnit 5 tests, a PlantUML diagram, and a GitHub Actions workflow.

The `main` branch is a minimal public landing page. **Runnable Java examples are currently in `workshop`, not `main`.**

## Our method

PlantUML sequence diagrams → reproduce a defect → JUnit RED → inspect the thread stacks in IntelliJ → GREEN → refactor → document the invariant.

Our separate local experimental workspace reported **10 passing JUnit tests** as of 2 December 2026; these original tests have **not** been imported in full. Public test counts should be read from the `workshop` branch and its CI results.

## Scope

Educational, **single-JVM** concurrency only. The repository does not provide a production-ready library or distributed locking guarantees. Future topics include JCStress, AbstractQueuedSynchronizer, interruption, and bounded drain deadlines.

## Français

Laboratoire pédagogique de concurrence Java : diagrammes UML, tests JUnit, débogage des threads, lecture des piles d'appels, puis refactoring.

## License

No license chosen yet. Public visibility alone does not grant reuse rights.
