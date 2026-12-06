package com.name.backend;

import com.name.backend.config.GameRules;
import com.name.backend.scoring.PointsTable;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PointsTableTest {

    @Test
    void matchesTheFrontendPointsTable() {
        int[] expected = {25, 18, 15, 12, 10, 8, 6, 4, 2, 1};
        for (int i = 0; i < expected.length; i++) {
            assertEquals(expected[i], PointsTable.pointsFor(i + 1), "position " + (i + 1));
        }
    }

    @Test
    void maxScoreIsFiveWins() {
        assertEquals(GameRules.TOTAL_RACES * PointsTable.pointsFor(1), GameRules.MAX_SCORE);
    }

    @Test
    void rejectsPositionsOffTheGrid() {
        assertThrows(IllegalArgumentException.class, () -> PointsTable.pointsFor(0));
        assertThrows(IllegalArgumentException.class, () -> PointsTable.pointsFor(GameRules.GRID_SIZE + 1));
    }
}
