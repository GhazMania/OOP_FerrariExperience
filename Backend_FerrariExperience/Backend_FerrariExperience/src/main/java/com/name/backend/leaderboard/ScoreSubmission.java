package com.name.backend.leaderboard;

import com.name.backend.config.GameRules;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Body of POST /api/leaderboard. The score cap blocks obviously impossible (cheated) scores. */
public record ScoreSubmission(
        @NotBlank @Size(max = 60) String playerName,
        @Min(0) @Max(GameRules.MAX_SCORE) int score) {
}
