package com.name.backend.config;

/** JSON view of {@link GameRules} returned by GET /api/config. */
public record GameConfig(
        float startSpeed,
        float maxSpeed,
        float upgradeStep,
        int upgradeCost,
        int startCurrency,
        int totalRaces,
        int gridSize,
        float raceDurationSeconds,
        float minOpponentSpeed,
        float maxOpponentSpeed,
        int maxScore) {

    public static GameConfig fromRules() {
        return new GameConfig(
                GameRules.START_SPEED,
                GameRules.MAX_SPEED,
                GameRules.UPGRADE_STEP,
                GameRules.UPGRADE_COST,
                GameRules.START_CURRENCY,
                GameRules.TOTAL_RACES,
                GameRules.GRID_SIZE,
                GameRules.RACE_DURATION_SECONDS,
                GameRules.MIN_OPPONENT_SPEED,
                GameRules.MAX_OPPONENT_SPEED,
                GameRules.MAX_SCORE);
    }
}
