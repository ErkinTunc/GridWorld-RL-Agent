# Design decisions

[Back to README](../README.md)

This file records design rationale. The entries below reconstruct decisions from the README and demo; they are not dated records of the original team discussions. Confirm the rationale with the team before marking them accepted.

## Shared search interface

**Observed design:** Backtracking and A* implement a shared `SearchAlgorithm` interface.

**Rationale:** Compare algorithms on the same problem and keep callers independent of the chosen strategy.

**Trade-off:** The shared contract must define result semantics and metrics consistently.

## Separate search from presentation

**Observed design:** Environment, scenarios, CLI and benchmark are separate concerns.

**Rationale:** Change output or measurement code without changing search behavior.

**Trade-off:** Additional interfaces and data structures require maintenance.

## Bounded reward-based search

**Observed design:** The objective is reward maximization within a step limit; the demo revisits a position.

**Rationale:** A detour may collect rewards that a shorter route misses.

**Trade-off:** Search states may need more information than position, increasing search complexity.

## Benchmark both algorithms

**Observed design:** Six scenarios, warm-up runs and median execution times.

**Rationale:** Compare search effort and runtime rather than assuming a heuristic is always faster.

**Trade-off:** Local measurements on small cases have limited generalizability.

## Recording future decisions

For each new decision, record its date, status, context, alternatives, chosen approach, consequences and related commit or issue. Preserve superseded decisions instead of silently rewriting history.
