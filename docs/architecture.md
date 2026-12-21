# Architecture

[Back to README](../README.md)

GridWorld separates the search problem from the algorithms that solve it and the interfaces that display results.

## Responsibilities

| Component | Responsibility |
|---|---|
| Environment and reward model | Represent the grid, movement rules and rewards. |
| Search model | Represent states, transitions and valid successors. |
| `SearchAlgorithm` | Shared interface for search implementations. |
| Backtracking and A* | Explore the problem and return search results. |
| Scenarios | Provide repeatable problem instances. |
| CLI | Select scenarios and display paths and metrics. |
| Benchmark | Compare algorithms on the same inputs. |
| Tests and CI | Check behavior and build the project. |

## Execution flow

Conceptual flow (not a verified class-level call graph):

```mermaid
flowchart TD
    S[Scenario] --> P[Search problem]
    P --> A[SearchAlgorithm]
    A --> B[Backtracking]
    A --> C[A*]
    B --> R[Search result]
    C --> R
    R --> D[CLI / Benchmark]
```

## Class diagram

[Current UML reference (v0.3.0.2)](imgs/UMLs/svg/UML_GridWorld-v0.3.0.2.svg)

![Class diagram](imgs/UMLs/svg/UML_GridWorld-v0.3.0.2.svg)

Older diagrams are retained in `imgs/UMLs/` and `imgs/UMLs/old-UMLs/`. They are historical references, not necessarily the current implementation.

## Before changing the design

Read the [lab requirements](grid_world_lab_requirements.pdf), inspect the shared search interface and trace one scenario from input to result. Confirm the current package names and UML against the source before updating this document. Keep presentation and timing concerns out of search logic where practical.
