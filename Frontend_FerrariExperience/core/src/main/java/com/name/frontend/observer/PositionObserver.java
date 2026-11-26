package com.name.frontend.observer;

/**
 * Observer: anything that wants to react when the player's race position changes
 * (HUD, sound effects, points system, standings screen, ...).
 */
public interface PositionObserver {
    /**
     * Called every time the player's position changes.
     *
     * @param oldPosition position before the change (1 = first place)
     * @param newPosition position after the change
     */
    void onPositionChanged(int oldPosition, int newPosition);
}
