package com.name.backend.leaderboard;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class LeaderboardService {
    public static final int DEFAULT_LIMIT = 10;
    public static final int MAX_LIMIT = 50;

    private final LeaderboardRepository repository;

    public LeaderboardService(LeaderboardRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<LeaderboardRow> top(int limit) {
        int size = Math.max(1, Math.min(limit, MAX_LIMIT));
        List<LeaderboardEntry> entries =
                repository.findAllByOrderByScoreDescIdAsc(PageRequest.of(0, size));

        List<LeaderboardRow> rows = new ArrayList<>();
        for (int i = 0; i < entries.size(); i++) {
            LeaderboardEntry entry = entries.get(i);
            rows.add(new LeaderboardRow(i + 1, entry.getPlayerName(), entry.getScore()));
        }
        return rows;
    }

    @Transactional
    public SubmissionResult submit(ScoreSubmission submission) {
        String name = submission.playerName().trim();
        LeaderboardEntry saved = repository.save(new LeaderboardEntry(name, submission.score()));

        // Same ordering as top(): higher score first, then earlier submission first.
        long ahead = repository.countByScoreGreaterThan(saved.getScore())
                + repository.countByScoreAndIdLessThan(saved.getScore(), saved.getId());
        return new SubmissionResult((int) ahead + 1, saved.getPlayerName(), saved.getScore());
    }
}
