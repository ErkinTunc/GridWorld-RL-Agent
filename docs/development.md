# Development guide

[Back to README](../README.md)

## Setup

Install JDK 21 and Git. The repository includes the Gradle Wrapper.

```bash
git clone https://github.com/ErkinTunc/GridWorld-RL-Agent.git
cd GridWorld-RL-Agent
java -version
./gradlew --version
./gradlew clean build
```

On Windows PowerShell, replace `./gradlew` with `.\gradlew.bat`.

## Common commands

```bash
./gradlew --console=plain -q :app:run
./gradlew --console=plain -q :app:run --args="1"
./gradlew --console=plain -q :app:run --args="--benchmark"
./gradlew clean build
```

The project uses JUnit Jupiter and GitHub Actions. Check the build output and CI after changing behavior.

## Adding an algorithm

Inspect `SearchAlgorithm` and existing implementations first. Follow the same result contract, reuse the search model, register the implementation where algorithms are selected, and add tests and benchmark coverage. Exact registration points must be checked in the source.


## Test quality

```bash
# Unit and integration tests
./gradlew :app:test

# Code coverage
./gradlew :app:jacocoTestReport

# Mutation testing
./gradlew :app:pitest
```

### Reports

<div align="center">

| Tool   | Report                                          |
| ------ | ----------------------------------------------- |
| JUnit  | `app/build/reports/tests/test/index.html`       |
| JaCoCo | `app/build/reports/jacoco/test/html/index.html` |
| PIT    | `app/build/reports/pitest/index.html`           |

</div>

GitHub Actions runs tests and generates coverage reports on pushes and pull requests. Mutation testing is available through manual workflow runs.


## Resuming work

Check `git status`, `git log -10 --oneline` and `git tag --list`. Read the requirements, architecture, algorithm notes and roadmap. Run the clean build and benchmark before modifying code. Compare the output with the recorded baseline.

Before committing, review the diff, run tests, update affected documentation and avoid committing generated build output.
