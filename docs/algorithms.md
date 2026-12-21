
# Search algorithms

[Back to README](../README.md)

## Problem

Find a path that maximizes total reward within a fixed step limit.

Each valid move gives the agent the reward of the destination cell plus the step penalty. Cells can be revisited and their rewards collected again.

The search stops when the goal is reached. Walls and other terminal cells cannot be traversed.

## Backtracking

Backtracking recursively explores valid paths up to the step limit and retains the solution with the highest total reward.

When two solutions have the same reward, the first one found is retained.

It provides a reference solver for small search problems.

## A*

A* minimizes path cost using the priority function:

`f(n) = g(n) + h(n)`

To make cost minimization equivalent to reward maximization, rewards are converted into positive transition costs.

Let:

- `T` be the step limit.
- `k` be the number of steps taken.
- `M` be the maximum non-negative cell reward plus one.
- `R` be the total reward.

Each transition has a cost of `M - reward`.

When the goal is reached, `(T - k) * M` is added to the cost.

For any completed non-empty path:

`totalCost = T * M - R`

Since `T` and `M` are constant, minimizing cost is equivalent to maximizing reward.

A zero-step solution has zero cost and zero reward.

### Heuristic

A* uses Manhattan distance. Each valid transition moves one cell and has a cost of at least one, making Manhattan distance admissible and consistent under the current reward model.

### State representation

A search state contains:

- Current position.
- Steps used.
- Total accumulated reward.

A* uses position and steps used as its duplicate detection key.

For states with the same position and step count, the state with the lower accumulated cost is retained.

## Validation

Both algorithms are checked through unit tests, integration tests, differential testing and mutation testing.

See [benchmark results](benchmark.md) for the comparison of search effort and execution time.
