package com.name.frontend.observer;

import com.name.frontend.systems.PlayerPositionTracker;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/**
 * Decides when the player has passed an enemy car and tells the tracker, exactly once per car.
 * Works with any enemy class (it only needs the enemy object as an identity key and the two Y values),
 * so it doesn't depend on the Factory/Mediator code.
 *
 * Assumes a top-down scroller where the player drives toward +Y (libGDX default: Y goes up).
 * If your scroll direction is flipped, change the comparison in {@link #check}.
 */
public class PassDetector {
    private final PlayerPositionTracker tracker;
    private final Set<Object> alreadyHandled = Collections.newSetFromMap(new IdentityHashMap<>());

    public PassDetector(PlayerPositionTracker tracker) {
        this.tracker = tracker;
    }

    /**
     * Call once per enemy per frame from the game loop.
     *
     * @return true if this call counted a newly passed car
     */
    public boolean check(Object enemy, float playerY, float enemyY) {
        if (alreadyHandled.contains(enemy)) return false;
        if (playerY > enemyY) {
            alreadyHandled.add(enemy);
            tracker.onCarPassed();
            return true;
        }
        return false;
    }

    /** Use for an enemy that spawns already behind the player so it doesn't count as a pass. */
    public void markAsBehind(Object enemy) {
        alreadyHandled.add(enemy);
    }

    /** Call when an enemy is removed/despawned so the set doesn't grow forever. */
    public void forget(Object enemy) {
        alreadyHandled.remove(enemy);
    }

    /** Call at the start of a new race. */
    public void reset() {
        alreadyHandled.clear();
    }
}
