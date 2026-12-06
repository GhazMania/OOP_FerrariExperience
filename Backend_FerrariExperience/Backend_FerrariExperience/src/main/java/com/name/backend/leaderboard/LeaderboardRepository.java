package com.name.backend.leaderboard;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LeaderboardRepository extends JpaRepository<LeaderboardEntry, Long> {

    /** Highest score first; on a tie the run that was submitted earlier ranks higher. */
    List<LeaderboardEntry> findAllByOrderByScoreDescIdAsc(Pageable pageable);

    long countByScoreGreaterThan(int score);

    long countByScoreAndIdLessThan(int score, Long id);
}
