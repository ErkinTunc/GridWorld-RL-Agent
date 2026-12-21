package org.gridworld.search;

import java.util.Random;

import org.gridworld.domain.Cell;
import org.gridworld.domain.CellType;
import org.gridworld.domain.GridMap;
import org.gridworld.domain.Position;
import org.gridworld.environment.GridWorld;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Differential tests comparing A* and Backtracking
 * on reproducible, randomly generated search problems.
 */
class SearchDifferentialTest {

    // ---------------- Test Configuration ----------------

    private static final long SEED = 42L;
    private static final int TEST_CASES = 250;

    private static final int MIN_GRID_SIZE = 2;
    private static final int MAX_GRID_SIZE = 4;
    private static final int MAX_STEPS = 8;
    private static final int MAX_STEP_PENALTY_MAGNITUDE = 3;

    // ---------------- Cell Configuration ----------------

    private static final int GOAL_REWARD = 10;
    private static final int NEGATIVE_TERMINAL_REWARD = -10;
    private static final int MIN_EMPTY_REWARD = -4;
    private static final int MAX_EMPTY_REWARD = 6;

    // Distribution: 20% walls, 10% negative terminals, 70% empty.
    private static final int CELL_TYPE_ROLL_BOUND = 10;
    private static final int WALL_THRESHOLD = 2;
    private static final int TERMINAL_THRESHOLD = 3;

    private final SearchAlgorithm backtracking = new BacktrackingSearch();

    private final SearchAlgorithm aStar = new AStarSearch();

    // ---------------- Differential Tests ----------------

    /**
     * Verifies that A* agrees with Backtracking on path
     * availability, total reward and total cost.
     *
     * A fixed seed makes failures reproducible. Both reachable
     * and unreachable problems must be represented.
     */
    @Test
    @DisplayName("A* and Backtracking agree on randomized grids")
    void algorithmsAgreeOnRandomizedGrids() {

        Random random = new Random(SEED);
        int reachableCases = 0;

        for (int caseIndex = 0; caseIndex < TEST_CASES; caseIndex++) {

            SearchProblem problem = createRandomProblem(random);

            SearchResult expected = backtracking.search(problem);
            SearchResult actual = aStar.search(problem);

            String context = "Seed: " + SEED + ", case: " + caseIndex;

            assertEquals(expected.pathFound(),
                    actual.pathFound(),
                    "Path availability mismatch. " + context);

            assertEquals(expected.totalReward(),
                    actual.totalReward(),
                    "Total reward mismatch. " + context);

            assertEquals(expected.totalCost(),
                    actual.totalCost(),
                    "Total cost mismatch. " + context);

            if (actual.pathFound()) {
                reachableCases++;
            }
        }

        assertTrue(reachableCases > 0, "Expected at least one reachable grid");

        assertTrue(reachableCases < TEST_CASES, "Expected at least one unreachable grid");
    }

    // ---------------- Helper Methods ----------------

    /**
     * Generates a random search problem with variable grid
     * dimensions, cell types, rewards and search constraints.
     *
     * The start and goal cells are explicitly configured to
     * prevent randomly generated walls or terminal cells
     * from replacing them.
     */
    private SearchProblem createRandomProblem(Random random) {

        int rows = randomBetween(random, MIN_GRID_SIZE, MAX_GRID_SIZE);

        int cols = randomBetween(random, MIN_GRID_SIZE, MAX_GRID_SIZE);

        Cell[][] cells = new Cell[rows][cols];

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                cells[row][col] = createRandomCell(random);
            }
        }

        Position start = new Position(0, 0);
        Position goal = new Position(rows - 1, cols - 1);

        cells[start.row()][start.col()] = new Cell(CellType.EMPTY, 0);

        cells[goal.row()][goal.col()] = new Cell(CellType.TERMINAL, GOAL_REWARD);

        int maxSteps = randomBetween(random, 0, MAX_STEPS);

        int stepPenalty = -randomBetween(random, 0, MAX_STEP_PENALTY_MAGNITUDE);

        GridWorld world = new GridWorld(
                new GridMap(cells), start, stepPenalty);

        return new SearchProblem(
                world, start, goal, maxSteps);
    }

    /**
     * Generates a cell according to the configured probability
     * distribution. Empty cells receive a random reward, while
     * walls and negative terminal cells have fixed rewards.
     */
    private Cell createRandomCell(Random random) {

        int roll = random.nextInt(CELL_TYPE_ROLL_BOUND);

        if (roll < WALL_THRESHOLD) {
            return new Cell(CellType.WALL, 0);
        }

        if (roll < TERMINAL_THRESHOLD) {
            return new Cell(
                    CellType.TERMINAL, NEGATIVE_TERMINAL_REWARD);
        }

        int reward = randomBetween(
                random, MIN_EMPTY_REWARD, MAX_EMPTY_REWARD);

        return new Cell(CellType.EMPTY, reward);
    }

    /**
     * Returns a random integer between min and max, inclusive.
     */
    private int randomBetween(Random random, int min, int max) {
        return min + random.nextInt(max - min + 1);
    }
}