# Roadmap — visual concurrency workshop

## Public preview
- [x] Separate public repository with independent Git history.
- [x] Standalone admission-permit example (CAS + lock + condition).
- [x] PlantUML demonstration and JUnit tests.
- [ ] Review public CI result after the first push.
- [ ] Transfer *audited* original local lab experiments and diagrams.
- [ ] Publish explanations of RED / GREEN / DEBUG and stack traces.

## Coming next
- [ ] Deterministic race-condition demonstrations.
- [ ] Bounded drain: global deadline, late releases, interrupts.
- [ ] JCStress actor tests and outcome classification.
- [ ] AbstractQueuedSynchronizer internals.
- [ ] Decide on an explicit open-source license.

## Separate, future project
A reusable `AdmissionGate` / `DrainCoordinator` library is a possible future extraction. The public workshop is *educational*, not a published production API. A library requires a separate API review, lifecycle contract, stress testing, and release process.
