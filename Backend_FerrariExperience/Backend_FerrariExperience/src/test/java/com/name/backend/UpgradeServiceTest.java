package com.name.backend;

import com.name.backend.upgrade.UpgradeRequest;
import com.name.backend.upgrade.UpgradeResult;
import com.name.backend.upgrade.UpgradeService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UpgradeServiceTest {
    private final UpgradeService service = new UpgradeService();

    @Test
    void upgradeCostsEightCoinsAndAddsTenSpeed() {
        UpgradeResult result = service.upgradeSpeed(new UpgradeRequest(60f, 100));
        assertTrue(result.success());
        assertEquals(70f, result.speed());
        assertEquals(92, result.currency());
    }

    @Test
    void exactlyEnoughCoinsStillWorksAndIsCharged() {
        UpgradeResult result = service.upgradeSpeed(new UpgradeRequest(60f, 8));
        assertTrue(result.success());
        assertEquals(0, result.currency());
    }

    @Test
    void notEnoughCoinsChangesNothing() {
        UpgradeResult result = service.upgradeSpeed(new UpgradeRequest(60f, 7));
        assertFalse(result.success());
        assertEquals(60f, result.speed());
        assertEquals(7, result.currency());
    }

    @Test
    void cannotExceedMaxSpeed() {
        UpgradeResult result = service.upgradeSpeed(new UpgradeRequest(100f, 500));
        assertFalse(result.success());
        assertEquals(100f, result.speed());
        assertEquals(500, result.currency());
    }

    @Test
    void speedIsClampedToTheMaximum() {
        UpgradeResult result = service.upgradeSpeed(new UpgradeRequest(95f, 50));
        assertTrue(result.success());
        assertEquals(100f, result.speed());
    }
}
