package org.gridworld.benchmark;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.gridworld.domain.Cell;
import org.gridworld.domain.CellType;
import org.gridworld.domain.Position;
import org.gridworld.environment.Direction;
import org.gridworld.scenario.Scenario;
import org.gridworld.search.AStarSearch;
import org.gridworld.search.SearchAlgorithm;
import org.gridworld.search.SearchProblem;
import org.gridworld.search.SearchResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SearchBenchmarkTest {

    // ---------------- Test Fixtures ----------------

    private final Position start = new Position(0, 0);
    private final Position goal = new Position(1, 1);

    private SearchProblem problem;
    private SearchResult validResult;

    @BeforeEach
    void setUp() {

        Cell empty = new Cell(CellType.EMPTY, 0);
        Cell terminal = new Cell(CellType.TERMINAL, 10);

        Scenario scenario = new Scenario(
                "Test grid",
                new Cell[][]{
                        {empty, empty},
                        {empty, terminal}
                },
                start, goal, 2, -1);

        problem = SearchBenchmark.createProblem(scenario);

        validResult = new SearchResult(
                true,
                List.of(start, new Position(1, 0), goal),
                List.of(Direction.DOWN, Direction.RIGHT),
                14L, 8L, 3);
    }

    // ---------------- Measurement Tests ----------------

    @Test
    @DisplayName("Benchmark uses five warm-up and twenty-one measured runs")
    void measuresSearchAfterWarmup() {

        AtomicInteger calls = new AtomicInteger();
        SearchAlgorithm aStar = new AStarSearch();

        SearchAlgorithm algorithm = p -> {
            calls.incrementAndGet();
            return aStar.search(p);
        };

        Measurement measurement = SearchBenchmark.measure(algorithm, problem);

        assertEquals(26, calls.get());
        assertTrue(measurement.medianNanos() >= 0);
        assertTrue(measurement.result().pathFound());
        assertEquals(8L, measurement.result().totalReward());
        assertEquals(14L, measurement.result().totalCost());
    }

    @Test
    @DisplayName("Benchmark rejects a result that changes between runs")
    void rejectsChangingResults() {

        AtomicInteger calls = new AtomicInteger();

        SearchAlgorithm algorithm = p -> new SearchResult(
                true,
                validResult.path(),
                validResult.actions(),
                validResult.totalCost(),
                validResult.totalReward(),
                calls.incrementAndGet());

        assertThrows(IllegalStateException.class,
                () -> SearchBenchmark.measure(algorithm, problem));
    }

    // ---------------- Result Comparison Tests ----------------

    @Test
    @DisplayName("Equivalent solutions can use different paths")
    void acceptsDifferentOptimalPaths() {

        SearchResult alternative = new SearchResult(
                true,
                List.of(start, new Position(0, 1), goal),
                List.of(Direction.RIGHT, Direction.DOWN),
                14L, 8L, 5);

        assertDoesNotThrow(() ->
                SearchBenchmark.validateResults(validResult, alternative));
    }

    @Test
    @DisplayName("Benchmark rejects different path-found status")
    void rejectsDifferentPathFoundStatus() {

        SearchResult found = new SearchResult(
                true, List.of(start), List.of(), 0L, 0L, 0);

        SearchResult notFound = new SearchResult(
                false, List.of(), List.of(), 0L, 0L, 1);

        assertThrows(IllegalStateException.class, () ->
                SearchBenchmark.validateResults(found, notFound));
    }

    @Test
    @DisplayName("Benchmark rejects different rewards")
    void rejectsDifferentRewards() {

        SearchResult different = new SearchResult(
                true, validResult.path(), validResult.actions(),
                14L, 7L, 3);

        assertThrows(IllegalStateException.class, () ->
                SearchBenchmark.validateResults(validResult, different));
    }

    @Test
    @DisplayName("Benchmark rejects different costs")
    void rejectsDifferentCosts() {

        SearchResult different = new SearchResult(
                true, validResult.path(), validResult.actions(),
                15L, 8L, 3);

        assertThrows(IllegalStateException.class, () ->
                SearchBenchmark.validateResults(validResult, different));
    }

    // ---------------- Solution Validation Tests ----------------

    @Test
    @DisplayName("Benchmark rejects actions that do not match the path")
    void rejectsInvalidPath() {

        SearchResult invalid = new SearchResult(
                true,
                List.of(start, new Position(0, 1), goal),
                validResult.actions(),
                14L, 8L, 3);

        assertThrows(IllegalStateException.class, () ->
                SearchBenchmark.measure(p -> invalid, problem));
    }

    @Test
    @DisplayName("Benchmark rejects an incorrect total reward")
    void rejectsInvalidReward() {

        SearchResult invalid = new SearchResult(
                true, validResult.path(), validResult.actions(),
                14L, 7L, 3);

        assertThrows(IllegalStateException.class, () ->
                SearchBenchmark.measure(p -> invalid, problem));
    }

    @Test
    @DisplayName("Benchmark rejects an incorrect total cost")
    void rejectsInvalidCost() {

        SearchResult invalid = new SearchResult(
                true, validResult.path(), validResult.actions(),
                15L, 8L, 3);

        assertThrows(IllegalStateException.class, () ->
                SearchBenchmark.measure(p -> invalid, problem));
    }

    @Test
    @DisplayName("Failed searches must have an empty result")
    void rejectsInvalidFailureResult() {

        SearchResult invalid = new SearchResult(
                false, List.of(start), List.of(), 0L, 0L, 1);

        assertThrows(IllegalStateException.class, () ->
                SearchBenchmark.measure(p -> invalid, problem));
    }
}