package com.name.frontend.observer;

/** Subject side of the Observer pattern for the player's race position. */
public interface PositionSubject {
    void addObserver(PositionObserver observer);

    void removeObserver(PositionObserver observer);

    void notifyObservers(int oldPosition, int newPosition);
}
