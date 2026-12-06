package com.name.backend.web;

import com.name.backend.config.GameConfig;
import com.name.backend.scoring.PointsTable;
import com.name.backend.upgrade.UpgradeRequest;
import com.name.backend.upgrade.UpgradeResult;
import com.name.backend.upgrade.UpgradeService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class GameController {
    private final UpgradeService upgradeService;

    public GameController(UpgradeService upgradeService) {
        this.upgradeService = upgradeService;
    }

    @GetMapping("/config")
    public GameConfig config() {
        return GameConfig.fromRules();
    }

    @GetMapping("/points")
    public List<PointsTable.PointEntry> pointsTable() {
        return PointsTable.asList();
    }

    @GetMapping("/points/{position}")
    public PointsTable.PointEntry points(@PathVariable int position) {
        return new PointsTable.PointEntry(position, PointsTable.pointsFor(position));
    }

    @PostMapping("/upgrades/speed")
    public UpgradeResult upgradeSpeed(@Valid @RequestBody UpgradeRequest request) {
        return upgradeService.upgradeSpeed(request);
    }
}
