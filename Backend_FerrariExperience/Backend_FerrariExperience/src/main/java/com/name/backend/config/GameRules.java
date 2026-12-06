package com.name.backend.config;

/**
 * Single source of truth for the game rules. Every value mirrors a constant that is
 * currently hard-coded in the frontend (CarFactory, MainGame, GrandPrix, PlayerPositionTracker),
 * so the backend validates against exactly the same numbers the game uses.
 */
public final class GameRules {
    private GameRules() {
    }

    // Player / upgrades (CarFactory.PLAYER_START_SPEED, MainGame.upgradePlayerSpeed)
    public static final float START_SPEED = 60f;
    public static final float MAX_SPEED = 100f;
    public static final float UPGRADE_STEP = 10f;
    public static final int UPGRADE_COST = 8;
    public static final int START_CURRENCY = 100;

    // Race format (MainGame.totalRaces, PlayerPositionTracker.DEFAULT_GRID_SIZE, GrandPrix.RACE_DURATION)
    public static final int TOTAL_RACES = 5;
    public static final int GRID_SIZE = 10;
    public static final float RACE_DURATION_SECONDS = 15f;

    // Opponents (CarFactory)
    public static final float MIN_OPPONENT_SPEED = 50f;
    public static final float MAX_OPPONENT_SPEED = 95f;

    // Scoring: a win is worth 25, so five wins is the highest score the game can produce.
    public static final int MAX_POINTS_PER_RACE = 25;
    public static final int MAX_SCORE = TOTAL_RACES * MAX_POINTS_PER_RACE;
}
