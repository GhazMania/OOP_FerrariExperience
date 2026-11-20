package com.name.frontend.race;

import com.badlogic.gdx.ScreenAdapter;
import com.name.frontend.Main;

public class MainGame extends ScreenAdapter {
    private final Main game;
    private int totalRaces=5;

    private int racesCompleted;
    private GrandPrix currentRace;

    public MainGame(Main game) {
        this.game = game;
    }

    @Override
    public void show() {
        startNextRace();
    }

    @Override
    public void render(float delta) {
        if (currentRace.isFinished()) {
            currentRace.dispose();
            racesCompleted++;
            startNextRace();
            return;
        }

        currentRace.update(delta);
        currentRace.render(delta);
    }

    private void startNextRace() {
        if (racesCompleted >= totalRaces) {
            // Show championship results or return to the menu.
            currentRace = null;
            return;
        }

        currentRace = new GrandPrix(racesCompleted + 1);
    }
}
