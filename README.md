# GridWorld: Reward-Based Search

[![Java CI](https://github.com/ErkinTunc/GridWorld-RL-Agent/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/ErkinTunc/GridWorld-RL-Agent/actions/workflows/ci.yml)

A Java agent that finds a path to a goal while maximizing rewards within a fixed step limit. Unlike a shortest-path problem, a longer path can be better if it collects extra rewards.

Built as part of our M1 Algorithms for Problem Solving course at UCA-ISIMA.

`Java 21` · `Gradle` · `JUnit Jupiter 6` · `JaCoCo` · `PIT` · `GitHub Actions`

## Demo

The interactive CLI displays the grid, selected path, actions, reward, cost, expanded nodes and execution time.

<div align="center">

![A* search result in the reward maximization scenario](docs/imgs/demo/astar-result.webp)

</div>

Both Backtracking and A* find a path with a reward of 8 in this scenario, but A* expands 9 nodes instead of 44.

## Benchmark

Across six scenarios, A* expanded **91.9% fewer nodes in total**
than Backtracking. 

Both algorithms returned the same reward and cost for reachable goals 
and correctly handled the unreachable goal.

<div align="center">

| Scenario                  | Backtracking (nodes) | A* (nodes) | Reduction |
| :------------------------ | -------------------: | ---------: | --------: |
| Reward maximization       |                   44 |          9 |     79.5% |
| Alternative optimal paths |                  125 |         20 |     84.0% |
| Obstacle avoidance        |                  335 |         24 |     92.8% |
| Unreachable goal          |                  143 |         18 |     87.4% |
| Open grid                 |                  483 |         15 |     96.9% |
| Narrow passage            |                   33 |          8 |     75.8% |
| **Total**                 |            **1,163** |     **94** | **91.9%** |

*Values represent expanded nodes. Lower is better.*

</div>

A* had a lower median execution time in five of the six scenarios. 
Backtracking was slightly faster in the narrow passage scenario.

<details>
<summary><b>View benchmark output</b></summary>

<br>

![Benchmark results — Part 1](docs/imgs/demo/benchmark-part1.webp)

![Benchmark results — Part 2](docs/imgs/demo/benchmark-part2.webp)

</details>

<sub>5 warm-up runs and 21 measurement runs per scenario. Execution times are reported as medians.</sub>

[Full benchmark results and methodology](docs/benchmark.md)


## Run locally

Requires Java 21. The Gradle Wrapper is included.

```bash
# Interactive mode
./gradlew --console=plain -q :app:run

# Run a single scenario
./gradlew --console=plain -q :app:run --args="1"

# Benchmark all scenarios
./gradlew --console=plain -q :app:run --args="--benchmark"

# Build and test
./gradlew clean build
```

On Windows PowerShell, replace `./gradlew` with `.\gradlew.bat`.


## Testing

<div align="center">

| Metric                        |           Result |
| ----------------------------- | ---------------: |
| JUnit tests                   |              183 |
| Line coverage                 |           94.40% |
| Branch coverage               |           91.74% |
| Mutation score                | 99.22% (128/129) |
| Search package mutation score |     100% (73/73) |

</div>

- Unit and integration tests.
- 250 reproducible randomized search problems.
- Automated builds and coverage reports through GitHub Actions.

Mutation testing targets the domain, environment and search packages. One surviving mutant remains in redundant bounds validation.


To run the tests and generate quality reports:

```bash
# Unit and integration tests
./gradlew :app:test

# Code coverage
./gradlew :app:jacocoTestReport

# Mutation testing
./gradlew :app:pitest
```



## Architecture

- Backtracking and A* implement a shared `SearchAlgorithm` interface.
- Rewards are transformed into positive costs to support A* search.
- A* identifies duplicate states by position and step count.
- Environment, search, CLI and benchmarking are separated.

<p align="center">
  <a href="https://raw.githubusercontent.com/ErkinTunc/GridWorld-RL-Agent/main/docs/imgs/UMLs/svg/UML_GridWorld-v0.3.0.2.svg">
    <img src="docs/imgs/UMLs/UML_GridWorld-v0.3.0.2.png" alt="GridWorld UML class diagram" width="900">
  </a>
  <br>
  <sub>Click the diagram to view it in full resolution.</sub>
</p>

## Documentation

- [Architecture](docs/architecture.md)
- [Search algorithms](docs/algorithms.md)
- [Benchmark results](docs/benchmark.md)
- [Design decisions](docs/decisions.md)
- [Development guide](docs/development.md)
- [Roadmap](docs/roadmap.md)
- [Changelog](CHANGELOG.md)


## Team
- [Jean-Baptiste Largeron](https://github.com/Veetel): A* implementation, search architecture, state transitions and successor generation, search tests and Javadoc.
- [Erkin Tunc](https://github.com/ErkinTunc): GridWorld environment and reward model, Backtracking implementation, CLI, benchmark, Gradle/CI, integration tests and UML.

Both contributed to the search model and its validation.

