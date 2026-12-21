# Search algorithms

[Back to README](../README.md)

## Problem

Find a path to the goal that maximizes collected reward within a fixed step limit. A longer path may be preferable to a shorter one. The application also reports path cost.

This is reward-based classical search, not reinforcement learning: the documented algorithms search a model rather than learn a policy from experience.

## Backtracking

Backtracking explores candidate paths recursively and returns to an earlier decision when a branch is finished or cannot produce a valid solution. For a bounded search, it can serve as a reference implementation if all relevant branches are considered and pruning is sound.

## A*

Classical A* prioritizes nodes using path cost and a heuristic estimate. A reward-maximization variant must use a priority or bound compatible with its objective; standard shortest-path optimality guarantees cannot simply be transferred to it.

## State and correctness

The demo contains a repeated position. Position alone is therefore not necessarily enough to identify equivalent states: remaining steps and reward history may affect future choices. Verify the actual state representation and reward collection rules before changing duplicate detection.

The following implementation details require source inspection before this document can serve as a formal algorithm specification:

- Exact state fields, reward collection and revisit rules.
- Objective ordering and cost tie-breaking.
- A* priority function, heuristic bound, pruning and termination.
- Backtracking pruning and restoration of state.
- Expansion counting and treatment of unreachable goals.

## Validation

Compare reachability, reward and cost against the reference solver. Test the step boundary, obstacles, repeated positions, alternative solutions and unreachable goals. For small instances, independently enumerate valid paths to verify the optimum. See [benchmark results](benchmark.md).
