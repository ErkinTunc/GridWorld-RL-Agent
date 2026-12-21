package org.gridworld.search;

import java.util.List;

import org.gridworld.domain.Cell;
import org.gridworld.domain.CellType;
import org.gridworld.domain.GridMap;
import org.gridworld.domain.Position;
import org.gridworld.environment.Direction;
import org.gridworld.environment.GridWorld;
import org.gridworld.environment.StepResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SearchIntegrationTest {

    // ---------------- Test Fixtures ----------------

    private static final Cell EMPTY = new Cell(CellType.EMPTY, 0);
    private static final Cell WALL = new Cell(CellType.WALL, 0);
    private static final Cell GOAL = new Cell(CellType.TERMINAL, 10);
    private static final Cell BONUS = new Cell(CellType.EMPTY, 3);
    private static final Cell TRAP = new Cell(CellType.TERMINAL, -10);

    private final Position start = new Position(0, 0);

    private final List<SearchAlgorithm> algorithms = List.of(
            new BacktrackingSearch(),
            new AStarSearch());

    // ---------------- Path Finding Tests ----------------

    @Test
    @DisplayName("Search algorithms find path in open grid")
    void solvesOpenGrid() {

        Cell[][] cells = {
                { EMPTY, EMPTY, EMPTY },
                { EMPTY, EMPTY, EMPTY },
                { EMPTY, EMPTY, GOAL }
        };

        assertOptimalSolutions(cells, new Position(2, 2), 6, 6L, 60L);
    }

    @Test
    @DisplayName("Search algorithms find path with obstacles")
    void solvesGridWithObstacles() {

        Cell[][] cells = {
                { EMPTY, WALL, GOAL },
                { EMPTY, EMPTY, EMPTY },
                { EMPTY, EMPTY, EMPTY }
        };

        assertOptimalSolutions(cells, new Position(0, 2), 6, 6L, 60L);
    }

    @Test
    @DisplayName("Search algorithms find path through narrow passage")
    void solvesNarrowPassage() {

        Cell[][] cells = {
                { EMPTY, EMPTY, WALL },
                { WALL, EMPTY, WALL },
                { WALL, EMPTY, GOAL }
        };

        assertOptimalSolutions(cells, new Position(2, 2), 6, 6L, 60L);
    }

    // ---------------- Reward Optimization Tests ----------------

    @Test
    @DisplayName("Search algorithms select path with highest reward")
    void selectsHighestRewardPath() {

        Cell[][] cells = {
                { EMPTY, EMPTY, GOAL },
                { WALL, BONUS, TRAP }
        };

        assertOptimalSolutions(cells, new Position(0, 2), 4, 9L, 35L);
    }

    // ---------------- Edge Case Tests ----------------

    @Test
    @DisplayName("Search algorithms report when target is unreachable")
    void reportsUnreachableTarget() {

        Cell[][] cells = {
                { EMPTY, WALL, GOAL },
                { EMPTY, WALL, EMPTY }
        };

        assertNoSolution(cells, new Position(0, 2), 4);
    }

    @Test
    @DisplayName("Search algorithms accept a zero-step solution")
    void acceptsZeroStepSolution() {

        Cell[][] cells = {{ EMPTY }};

        assertOptimalSolutions(cells, start, 0, 0L, 0L);
    }

    @Test
    @DisplayName("Search algorithms cannot reach another cell with zero steps")
    void rejectsGoalWithZeroSteps() {

        Cell[][] cells = {{ EMPTY, GOAL }};

        assertNoSolution(cells, new Position(0, 1), 0);
    }

    // ---------------- Search Assertions ----------------

    /**
     * Checks that both algorithms return the expected reward and cost
     * without changing the environment.
     * Each returned path is also checked and executed in the grid.
     */
    private void assertOptimalSolutions(
            Cell[][] cells,
            Position goal,
            int maxSteps,
            long expectedReward,
            long expectedCost) {

        GridWorld world = createWorld(cells);

        SearchProblem problem = new SearchProblem(
                world, start, goal, maxSteps);

        for (SearchAlgorithm algorithm : algorithms) {

            SearchResult result = algorithm.search(problem);

            assertTrue(result.pathFound());
            assertEquals(expectedReward, result.totalReward());
            assertEquals(expectedCost, result.totalCost());
            assertEquals(start, world.position());

            assertPathStructure(result, goal, maxSteps);
            assertPathExecution(world, result, goal);
        }
    }

    /**
     * Checks that both algorithms return an empty result when the
     * goal cannot be reached and leave the agent at its start position.
     */
    private void assertNoSolution(
            Cell[][] cells,
            Position goal,
            int maxSteps) {

        GridWorld world = createWorld(cells);

        SearchProblem problem = new SearchProblem(
                world, start, goal, maxSteps);

        for (SearchAlgorithm algorithm : algorithms) {

            SearchResult result = algorithm.search(problem);

            assertFalse(result.pathFound());
            assertTrue(result.path().isEmpty());
            assertTrue(result.actions().isEmpty());
            assertEquals(0L, result.totalReward());
            assertEquals(0L, result.totalCost());
            assertEquals(start, world.position());
        }
    }

    // ---------------- Path Assertions ----------------

    private void assertPathStructure(
            SearchResult result,
            Position goal,
            int maxSteps) {

        assertEquals(start, result.path().getFirst());
        assertEquals(goal, result.path().getLast());

        assertEquals(result.actions().size() + 1, result.path().size());
        assertTrue(result.actions().size() <= maxSteps);
    }

    /**
     * Executes the returned actions in the environment to check that
     * each move matches the path and produces the expected total reward.
     * The environment is reset before and after the execution.
     */
    private void assertPathExecution(
            GridWorld world,
            SearchResult result,
            Position goal) {

        world.reset();

        long totalReward = 0L;
        int stepCount = result.actions().size();

        for (int i = 0; i < stepCount; i++) {

            Direction action = result.actions().get(i);
            Position previous = world.position();

            StepResult step = world.step(action);

            assertNotEquals(previous, step.position());
            assertEquals(result.path().get(i + 1), step.position());

            boolean isLastStep = i == stepCount - 1;
            assertEquals(isLastStep, step.isTerminal());

            totalReward += step.reward();
        }

        assertEquals(goal, world.position());
        assertEquals(result.totalReward(), totalReward);

        world.reset();
    }

    // ---------------- Helper Methods ----------------

    private GridWorld createWorld(Cell[][] cells) {
        return new GridWorld(new GridMap(cells), start, -1);
    }
}