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

    // ---------------- Console Colors ----------------

    private static final String RESET = "\u001B[0m";
    private static final String RED = "\u001B[31m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String CYAN = "\u001B[36m";
    private static final String GRAY = "\u001B[90m";
    private static final String BOLD = "\u001B[1m";

    // ---------------- Benchmark Configuration ----------------

    private static final int WARMUP_RUNS = 5;
    private static final int MEASUREMENT_RUNS = 21;

    // ---------------- Display Configuration ----------------

    private static final String TABLE_HEADER = String.format(Locale.ROOT,
            "%-15s | %5s | %8s | %8s | %5s | %8s | %11s",
            "Algorithm", "Found", "Reward", "Cost",
            "Steps", "Expanded", "Median (ms)");

    private static final String SEPARATOR = "-".repeat(TABLE_HEADER.length());

    // ---------------- Constructor ----------------

    private SearchBenchmark() {
    }

    // ---------------- Public Methods ----------------

    /**
     * Runs the benchmark for every scenario and compares both search results.
     */
    public static void run() {

        SearchAlgorithm backtracking = new BacktrackingSearch();
        SearchAlgorithm aStar = new AStarSearch();

        System.out.println(
                colorize("GRIDWORLD - SEARCH BENCHMARK", BOLD + CYAN));

        System.out.printf("Warm-up runs: %d | Measurement runs: %d%n",
                WARMUP_RUNS, MEASUREMENT_RUNS);

        for (Scenario scenario : ScenarioFactory.createAll()) {

            Measurement first = measure(
                    backtracking, createProblem(scenario));

            Measurement second = measure(
                    aStar, createProblem(scenario));

            validateResults(first.result(), second.result());

            printScenarioHeader(scenario.title());

            printMeasurement("Backtracking", first);
            printMeasurement("A*", second);

            System.out.println(colorize(SEPARATOR, GRAY));
            System.out.println(colorize("Validation passed.", GREEN));
        }
    }

    /**
     * Runs the algorithm several times and calculates the median search time.
     * Warm-up runs and result validation are not included in the measurements.
     * All measured runs must return the same result.
     *
     * @param algorithm the algorithm to measure
     * @param problem the problem used for each run
     * @return the search result and median duration in nanoseconds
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
     * Checks whether two algorithms agree on path existence, reward and cost.
     * The algorithms may return different paths.
     *
     * @throws IllegalStateException if the results do not agree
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

    /**
     * Follows the returned path and checks the goal, reward and cost.
     * If no path was found, checks that the failure result is empty.
     */
    private static void validateSolution(
            SearchProblem problem, SearchResult result) {

        Objects.requireNonNull(result, "Result cannot be null");

        if (!result.pathFound()) {

            if (!result.path().isEmpty()
                    || !result.actions().isEmpty()
                    || result.totalReward() != 0L
                    || result.totalCost() != 0L) {

                throw new IllegalStateException(
                        "Invalid failure result");
            }

            return;
        }

        SearchState state = problem.initialState();

        if (result.path().size() != result.actions().size() + 1
                || !result.path().getFirst().equals(state.position())) {

            throw new IllegalStateException(
                    "Invalid path structure");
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

    /**
     * Finds the transition that matches both the action and the next position.
     * This checks that the action list and the path describe the same move.
     */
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

        throw new IllegalStateException(
                "Invalid transition in path");
    }

    // ---------------- Display Helpers ----------------

    private static void printScenarioHeader(String title) {

        System.out.println();

        System.out.println(colorize(title, BOLD + CYAN));
        System.out.println(colorize(SEPARATOR, GRAY));
        System.out.println(colorize(TABLE_HEADER, BOLD));
        System.out.println(colorize(SEPARATOR, GRAY));
    }

    private static void printMeasurement(
            String algorithm, Measurement measurement) {

        SearchResult result = measurement.result();
        boolean found = result.pathFound();

        System.out.printf(Locale.ROOT,
                "%-15s | %s | %s | %s | %s | %s | %s%n",
                algorithm,
                formatMetric(found ? "Yes" : "No", 5,
                        found ? GREEN : RED),
                formatMetric(found ? result.totalReward() : "N/A", 8,
                        found ? GREEN : GRAY),
                formatMetric(found ? result.totalCost() : "N/A", 8,
                        found ? YELLOW : GRAY),
                formatMetric(found ? result.actions().size() : "N/A", 5,
                        found ? RESET : GRAY),
                formatMetric(result.expandedNodes(), 8, CYAN),
                formatMetric(String.format(Locale.ROOT, "%.4f",
                        measurement.medianNanos() / 1_000_000.0),
                        11, YELLOW));
    }

    private static String formatMetric(
            Object value, int width, String color) {

        return colorize(
                String.format(Locale.ROOT, "%" + width + "s", value),
                color);
    }

    private static String colorize(String value, String color) {

        return color + value + RESET;
    }
}