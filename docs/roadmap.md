# Roadmap

[Back to README](../README.md)

## Current documented baseline

The README reports a Java 21 application with Backtracking, A*, an interactive CLI, six benchmark scenarios, tests and CI. The UML reference is v0.3.0.2; this does not establish a Git release version.

## Next: stabilize the baseline

- [ ] Verify documentation against source and lab requirements.
- [ ] Run a clean build and benchmark from a fresh clone.
- [ ] Record benchmark environment, commit SHA and expansion semantics.
- [ ] Verify README links and team attribution.
- [ ] Review open issues and choose a release tag after checking existing tags.

## Later: improve validation

- [ ] Add independent exhaustive checks for small grids.
- [ ] Add larger and varied scenarios with reproducible inputs.
- [ ] Report timing dispersion and investigate memory usage if useful.
- [ ] Consider JMH if reliable JVM microbenchmarking becomes a project goal.

## Optional extensions

Additional search strategies, visualization or reinforcement learning are possible future directions, not implemented features or commitments. Choose an extension only after defining its objective and acceptance tests.
