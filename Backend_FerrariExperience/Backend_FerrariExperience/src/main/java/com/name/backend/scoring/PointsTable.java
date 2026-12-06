package com.name.backend.scoring;

import com.name.backend.config.GameRules;

import java.util.ArrayList;
import java.util.List;

/** Formula 1 points for a finishing position. Same table as GrandPrix.resultCalculator in the frontend. */
public final class PointsTable {
    private static final int[] POINTS = {25, 18, 15, 12, 10, 8, 6, 4, 2, 1};

    private PointsTable() {
    }

    /** @throws IllegalArgumentException if the position is not on the grid (1..GRID_SIZE) */
    public static int pointsFor(int position) {
        if (position < 1 || position > GameRules.GRID_SIZE) {
            throw new IllegalArgumentException(
                    "position must be between 1 and " + GameRules.GRID_SIZE);
        }
        return position <= POINTS.length ? POINTS[position - 1] : 0;
    }

    public static List<PointEntry> asList() {
        List<PointEntry> table = new ArrayList<>();
        for (int position = 1; position <= GameRules.GRID_SIZE; position++) {
            table.add(new PointEntry(position, pointsFor(position)));
        }
        return table;
    }

    public record PointEntry(int position, int points) {
    }
}
