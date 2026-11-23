package com.name.frontend.race;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.name.frontend.Main;
import com.name.frontend.object.Player;

public class MainGame extends ScreenAdapter {

    private final Main game;
    private float screenWidth = Gdx.graphics.getWidth();
    private float screenHeight = Gdx.graphics.getHeight();
    private int totalRaces = 5;

    private int racesCompleted;
    private GrandPrix currentRace;
    //TODO:Replace this to a factory
    private Player player = new Player(screenWidth/2,screenHeight/2,40,64,10,null); //Batch soon replaced

    public MainGame(Main game) {
        this.game = game;
    }

    @Override
    public void show() {
        startNextRace();
    }

    @Override
    public void render(float delta) {
        if (currentRace == null) {
            return;
        }

        if (!currentRace.isFinished()) {
            currentRace.update(delta);
        }
        currentRace.render(delta);

        if (currentRace.isFinished()) {
            if (!Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
                return;
            }

            currentRace.dispose();
            currentRace = null;
            racesCompleted++;
            startNextRace();
        }
    }

    private void startNextRace() {
        if (racesCompleted >= totalRaces) {
            game.setScreen(new com.name.frontend.gui.StartMenu(game));
            return;
        }

        currentRace = new GrandPrix(racesCompleted + 1, player);
        currentRace.show();
    }

    @Override
    public void dispose() {
        if (currentRace != null) {
            currentRace.dispose();
        }
    }
}
