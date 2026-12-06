package com.name.backend.leaderboard;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Fills an empty leaderboard with the four rivals that used to be hard-coded in
 * the frontend's LeaderboardShow, so the board is never empty on first launch.
 */
@Component
public class LeaderboardSeeder implements ApplicationRunner {
    private final LeaderboardRepository repository;

    public LeaderboardSeeder(LeaderboardRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (repository.count() > 0) {
            return;
        }
        repository.saveAll(List.of(
                new LeaderboardEntry("Lewis Hamilton - Ferrari", 65),
                new LeaderboardEntry("Max Verstappen - Red Bull Racing", 57),
                new LeaderboardEntry("Raiya Bintang Mahawira - Goyim Racing", 46),
                new LeaderboardEntry("Affan Nur Ihsan - Goyim Racing", 1)));
    }
}
