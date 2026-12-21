package org.gridworld;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {

    // ---------------- Scenario Tests ----------------

    @Test
    @DisplayName("Reward maximization scenario runs successfully")
    void runsRewardMaximizationScenario() {
        assertDoesNotThrow(() -> Main.main(new String[] { "1" }));
    }

    @Test
    @DisplayName("Alternative optimal paths scenario runs successfully")
    void runsAlternativeOptimalPathsScenario() {
        assertDoesNotThrow(() -> Main.main(new String[] { "2" }));
    }

    @Test
    @DisplayName("Obstacle avoidance scenario runs successfully")
    void runsObstacleAvoidanceScenario() {
        assertDoesNotThrow(() -> Main.main(new String[] { "3" }));
    }

    @Test
    @DisplayName("Unreachable goal scenario runs successfully")
    void runsUnreachableGoalScenario() {
        assertDoesNotThrow(() -> Main.main(new String[] { "4" }));
    }

    @Test
    @DisplayName("Open grid scenario runs successfully")
    void runsOpenGridScenario() {
        assertDoesNotThrow(() -> Main.main(new String[] { "5" }));
    }

    @Test
    @DisplayName("Narrow passage scenario runs successfully")
    void runsNarrowPassageScenario() {
        assertDoesNotThrow(() -> Main.main(new String[] { "6" }));
    }

    // ---------------- Benchmark Tests ----------------

    @Test
    @DisplayName("Benchmark mode runs all scenarios")
    void runsBenchmarkMode() {

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        try (PrintStream captured = new PrintStream(
                output, true, StandardCharsets.UTF_8)) {

            System.setOut(captured);
            Main.main(new String[]{"--benchmark"});

        } finally {
            System.setOut(originalOut);
        }

        String text = output.toString(StandardCharsets.UTF_8);

        assertTrue(text.contains("GRIDWORLD - SEARCH BENCHMARK"));
        assertEquals(6L, text.lines()
                .filter(line -> line.contains("Validation passed."))
                .count());
    }
}