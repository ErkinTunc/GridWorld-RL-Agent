package org.gridworld.benchmark;

import java.util.Arrays;
import java.util.Locale;
import java.util.Objects;

import org.gridworld.domain.GridMap;
import org.gridworld.environment.GridWorld;
import org.gridworld.scenario.Scenario;
import org.gridworld.scenario.ScenarioFactory;
import org.gridworld.search.AStarSearch;
import org.gridworld.search.BacktrackingSearch;
import org.gridworld.search.SearchAlgorithm;
import org.gridworld.search.SearchProblem;
import org.gridworld.search.SearchResult;
import org.gridworld.search.SearchState;
import org.gridworld.search.Transition;

public final class SearchBenchmark {

    private static final int WARMUP_RUNS = 5;
    private static final int MEASUREMENT_RUNS = 21;

    private SearchBenchmark() {
    }

    // ---------------- Public Methods ----------------

    public static void main(String[] args) {

        SearchAlgorithm backtracking = new BacktrackingSearch();
        SearchAlgorithm aStar = new AStarSearch();

        System.out.printf("Warm-up runs: %d | Measurement runs: %d%n",
                WARMUP_RUNS, MEASUREMENT_RUNS);

        for (Scenario scenario : ScenarioFactory.createAll()) {

            Measurement first = measure(
                    backtracking, createProblem(scenario));

            Measurement second = measure(
                    aStar, createProblem(scenario));

            validateResults(first.result(), second.result());

            System.out.println();
            System.out.println(scenario.title());

            System.out.printf(
                    "%-20s | %6s | %8s | %8s | %5s | %9s | %12s%n",
                    "Algorithm", "Found", "Reward", "Cost",
                    "Steps", "Expanded", "Median (ms)");

            printMeasurement("Backtracking", first);
            printMeasurement("A*", second);

            System.out.println("Validation passed.");
        }
    }

    /**
     * Measures the median search time for a deterministic algorithm.
     */
    public static Measurement measure(
            SearchAlgorithm algorithm, SearchProblem problem) {

        Objects.requireNonNull(algorithm, "Algorithm cannot be null");
        Objects.requireNonNull(problem, "Problem cannot be null");

        for (int i = 0; i < WARMUP_RUNS; i++) {
            algorithm.search(problem);
        }

        long[] times = new long[MEASUREMENT_RUNS];
        SearchResult[] results = new SearchResult[MEASUREMENT_RUNS];

        for (int i = 0; i < MEASUREMENT_RUNS; i++) {

            long startTime = System.nanoTime();
            results[i] = algorithm.search(problem);
            times[i] = System.nanoTime() - startTime;
        }

        SearchResult result = results[0];

        validateSolution(problem, result);

        for (int i = 1; i < MEASUREMENT_RUNS; i++) {

            if (!result.equals(results[i])) {
                throw new IllegalStateException(
                        "Search result changed between runs");
            }
        }

        Arrays.sort(times);

        return new Measurement(
                result, times[MEASUREMENT_RUNS / 2]);
    }

    /**
     * Checks that two search results agree on success, reward and cost.
     */
    public static void validateResults(
            SearchResult r1, SearchResult r2) {

        Objects.requireNonNull(r1, "First result cannot be null");
        Objects.requireNonNull(r2, "Second result cannot be null");

        if (r1.pathFound() != r2.pathFound()
                || r1.totalReward() != r2.totalReward()
                || r1.totalCost() != r2.totalCost()) {

            throw new IllegalStateException(
                    "Search results do not agree");
        }
    }

    public static SearchProblem createProblem(Scenario scenario) {

        Objects.requireNonNull(scenario, "Scenario cannot be null");

        GridWorld world = new GridWorld(
                new GridMap(scenario.cells()),
                scenario.start(),
                scenario.stepPenalty());

        return new SearchProblem(
                world,
                scenario.start(),
                scenario.goal(),
                scenario.maxSteps());
    }

    // ---------------- Validation Helpers ----------------

    private static void validateSolution(
            SearchProblem problem, SearchResult result) {

        Objects.requireNonNull(result, "Result cannot be null");

        if (!result.pathFound()) {

            if (!result.path().isEmpty()
                    || !result.actions().isEmpty()
                    || result.totalReward() != 0L
                    || result.totalCost() != 0L) {

                throw new IllegalStateException("Invalid failure result");
            }

            return;
        }

        SearchState state = problem.initialState();

        if (result.path().size() != result.actions().size() + 1
                || !result.path().getFirst().equals(state.position())) {

            throw new IllegalStateException("Invalid path structure");
        }

        long cost = 0L;

        for (int i = 0; i < result.actions().size(); i++) {

            Transition transition = findTransition(
                    problem, state, result, i);

            state = transition.state();
            cost += transition.cost();
        }

        if (!problem.isGoal(state)
                || state.totalReward() != result.totalReward()
                || cost != result.totalCost()) {

            throw new IllegalStateException("Invalid solution");
        }
    }

    private static Transition findTransition(
            SearchProblem problem,
            SearchState state,
            SearchResult result,
            int index) {

        for (Transition transition : problem.successors(state)) {

            if (transition.action() == result.actions().get(index)
                    && transition.state().position()
                            .equals(result.path().get(index + 1))) {

                return transition;
            }
        }

        throw new IllegalStateException("Invalid transition in path");
    }

    // ---------------- Display Helpers ----------------

    private static void printMeasurement(
            String algorithm, Measurement measurement) {

        SearchResult result = measurement.result();

        System.out.printf(Locale.ROOT,
                "%-20s | %6s | %8s | %8s | %5s | %9d | %12.4f%n",
                algorithm,
                result.pathFound() ? "Yes" : "No",
                result.pathFound() ? result.totalReward() : "N/A",
                result.pathFound() ? result.totalCost() : "N/A",
                result.pathFound() ? result.actions().size() : "N/A",
                result.expandedNodes(),
                measurement.medianNanos() / 1_000_000.0);
    }
}