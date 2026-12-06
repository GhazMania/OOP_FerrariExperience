package com.name.backend.leaderboard;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/leaderboard")
public class LeaderboardController {
    private final LeaderboardService service;

    public LeaderboardController(LeaderboardService service) {
        this.service = service;
    }

    @GetMapping
    public List<LeaderboardRow> top(
            @RequestParam(defaultValue = "" + LeaderboardService.DEFAULT_LIMIT) int limit) {
        return service.top(limit);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SubmissionResult submit(@Valid @RequestBody ScoreSubmission submission) {
        return service.submit(submission);
    }
}
