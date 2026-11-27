package com.name.frontend.systems;

import com.name.frontend.observer.PositionObserver;
import com.name.frontend.observer.PositionSubject;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Concrete subject. Holds the player's current race position and notifies observers on change.
 *
 * The player starts at the back of the grid (10th of 10). The position only ever DECREASES
 * (gets better) and only when {@link #onCarPassed()} is called, once per car passed.
 */
public class PlayerPositionTracker implements PositionSubject {
    public static final int DEFAULT_GRID_SIZE = 10;

    private final int gridSize;
    private int position;
    // CopyOnWriteArrayList so an observer can safely remove itself while being notified.
    private final List<PositionObserver> observers = new CopyOnWriteArrayList<>();

    public PlayerPositionTracker() {
        this(DEFAULT_GRID_SIZE);
    }

    public PlayerPositionTracker(int gridSize) {
        this.gridSize = gridSize;
        this.position = gridSize;
    }

    /** Player passed one car: move up one place (never goes above 1st). */
    public void onCarPassed() {
        if (position <= 1) return;
        int old = position;
        position--;
        notifyObservers(old, position);
    }

    /** Call at the start of each race to put the player back on the grid (10th). */
    public void reset() {
        if (position == gridSize) return;
        int old = position;
        position = gridSize;
        notifyObservers(old, position);
    }

    public int getPosition() {
        return position;
    }

    public int getGridSize() {
        return gridSize;
    }

    @Override
    public void addObserver(PositionObserver observer) {
        if (observer != null && !observers.contains(observer)) observers.add(observer);
    }

    @Override
    public void removeObserver(PositionObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(int oldPosition, int newPosition) {
        for (PositionObserver o : observers) o.onPositionChanged(oldPosition, newPosition);
    }
}
