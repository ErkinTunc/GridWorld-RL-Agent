# Benchmark

[Back to README](../README.md)

The benchmark compares Backtracking (BT) and A* on the same six scenarios. The goal is to compare search effort and measured execution time without sacrificing the reported solution quality.

## Results

| Scenario | Reward | Cost | BT nodes | A* nodes | Reduction | BT median (ms) | A* median (ms) |
|---|---:|---:|---:|---:|---:|---:|---:|
| Reward maximization | 8 | 47 | 44 | 9 | 79.5% | 0.1954 | 0.1388 |
| Alternative optimal paths | 8 | 58 | 125 | 20 | 84.0% | 0.1029 | 0.0950 |
| Obstacle avoidance | 1 | 98 | 335 | 24 | 92.8% | 0.3593 | 0.0872 |
| Unreachable goal | — | — | 143 | 18 | 87.4% | 0.1012 | 0.0444 |
| Open grid | 6 | 60 | 483 | 15 | 96.9% | 0.2976 | 0.0478 |
| Narrow passage | 6 | 60 | 33 | 8 | 75.8% | 0.0160 | 0.0194 |

Both algorithms reported matching reward and cost on the five reachable scenarios and no path on the remaining scenario. Across the six cases, expanded nodes fell from 1,163 to 94 (91.9%). This is a weighted aggregate, not the mean of the six percentage reductions.

A* had a lower median time in five cases. In the narrow passage, BT took 0.0160 ms and A* took 0.0194 ms despite expanding more nodes. Queue and heuristic overhead are possible explanations, not measured causes.

## Method

- 5 warm-up runs and 21 measured runs per algorithm and scenario.
- The median is the middle (11th) sorted measurement.
- Node reduction = (BT nodes - A* nodes) / BT nodes × 100.
- Reward, cost and reachability are checked for agreement.
- Expanded nodes count non-goal states processed by the search, including states
    that cannot generate successors. A* skips outdated frontier entries before counting them.

Run from the repository root:

```bash
./gradlew --console=plain -q :app:run --args="--benchmark"
```

## Reproduction record

The numbers above are from the existing README measurements, not a new benchmark run. Record the following when repeating the experiment: commit SHA, date, CPU, RAM, OS, exact JDK build, JVM flags, scenario dimensions and step limits, timing boundaries, execution order and definition of an expanded node. These details have not been verified for the original run.

## Limitations

Six fixed scenarios do not establish general scalability or prove optimality. Matching results are a useful cross-check, not an independent correctness proof. Sub-millisecond timings are sensitive to JVM compilation, allocation, garbage collection and system load. Memory use and timing dispersion were not reported. Check that both algorithms count expansions in the same way before interpreting the reduction.

## Original output

<details>
<summary>View benchmark output</summary>

![Part 1](imgs/demo/benchmark-part1.webp)

![Part 2](imgs/demo/benchmark-part2.webp)

</details>
