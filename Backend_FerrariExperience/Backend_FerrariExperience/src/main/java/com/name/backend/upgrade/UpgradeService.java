package com.name.backend.upgrade;

import com.name.backend.config.GameRules;
import org.springframework.stereotype.Service;

/** Server-side version of MainGame.upgradePlayerSpeed(). */
@Service
public class UpgradeService {

    public UpgradeResult upgradeSpeed(UpgradeRequest request) {
        float speed = request.currentSpeed();
        int currency = request.currency();

        if (speed >= GameRules.MAX_SPEED) {
            return new UpgradeResult(false, speed, currency, "Maximum Speed Reached");
        }
        if (currency < GameRules.UPGRADE_COST) {
            return new UpgradeResult(false, speed, currency, "Insufficient Points");
        }

        float newSpeed = Math.min(GameRules.MAX_SPEED, speed + GameRules.UPGRADE_STEP);
        return new UpgradeResult(true, newSpeed, currency - GameRules.UPGRADE_COST,
                "Upgrade successful");
    }
}
