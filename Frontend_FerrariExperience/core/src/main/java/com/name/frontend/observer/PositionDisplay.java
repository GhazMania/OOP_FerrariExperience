package com.name.frontend.observer;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Disposable;
import com.name.frontend.systems.PlayerPositionTracker;

/** Concrete observer: a HUD label like "POS 4/10" that updates whenever the position changes. */
public class PositionDisplay implements PositionObserver, Disposable {
    private final PlayerPositionTracker tracker;
    private final BitmapFont font = new BitmapFont();
    private String text;

    public PositionDisplay(PlayerPositionTracker tracker) {
        this.tracker = tracker;
        this.text = format(tracker.getPosition());
        tracker.addObserver(this);
    }

    @Override
    public void onPositionChanged(int oldPosition, int newPosition) {
        text = format(newPosition);
    }

    /** Call between batch.begin() and batch.end(). */
    public void draw(SpriteBatch batch, float x, float y) {
        font.draw(batch, text, x, y);
    }

    private String format(int position) {
        return "POS " + position + "/" + tracker.getGridSize();
    }

    @Override
    public void dispose() {
        tracker.removeObserver(this);
        font.dispose();
    }
}
