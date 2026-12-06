package com.name.frontend.race;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.ScreenAdapter;
import com.name.frontend.Main;
import com.name.frontend.factory.CarFactory;
import com.name.frontend.gui.LeaderboardShow;
import com.name.frontend.object.Player;
import com.name.frontend.systems.SoundManager;

public class MainGame extends ScreenAdapter {

    private final Main game;
    private float screenWidth = Gdx.graphics.getWidth();
    private float screenHeight = Gdx.graphics.getHeight();
    private int totalRaces = 5;
    private float speedUpgradeStep = 10f;

    private Sound engine;
    private long engineId = -1;
    private float revs;

    private int racesCompleted;
    private GrandPrix currentRace;
    private Player player;

    public MainGame(Main game) {
        this.game = game;
        player = CarFactory.createPlayer(screenWidth, screenHeight);
        player.setSpeed(game.getPlayerSpeed());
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
        if (currentRace.isFinished()) {
            stopEngine();
        } else {
            updateEngine(delta);
        }
        currentRace.render(delta);

        if (currentRace.isFinished()) {
            if (!Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
                if (Gdx.input.isKeyJustPressed(Input.Keys.U)) {
                    upgradePlayerSpeed();
                }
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
            game.setScreen(new LeaderboardShow(game,player));
            return;
        }

        currentRace = new GrandPrix(racesCompleted + 1, player);
        currentRace.show();
        if (engine == null && Gdx.audio != null) {
            engine = Gdx.audio.newSound(Gdx.files.internal("f1-engine.wav"));
        }
        revs = 0f;
        startEngine();
    }

    private void startEngine() {
        if (engine != null && engineId == -1) {
            engineId = engine.loop(0.1f + 0.17f * revs, 0.65f + 1.25f * revs, 0f);
        }
    }

    private void updateEngine(float delta) {
        if (engineId == -1) return;
        boolean throttle = Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP);
        revs = throttle ? Math.min(1f, revs + delta * 0.8f) : Math.max(0f, revs - delta * 1.1f);
        engine.setPitch(engineId, 0.65f + 1.25f * revs);
        engine.setVolume(engineId, 0.1f + 0.17f * revs);
    }

    private void stopEngine() {
        if (engineId != -1) {
            engine.stop(engineId);
            engineId = -1;
        }
    }

    @Override
    public void pause() {
        stopEngine();
    }

    @Override
    public void resume() {
        if (currentRace != null && !currentRace.isFinished()) startEngine();
    }

    @Override
    public void hide() {
        releaseEngine();
    }

    private void releaseEngine() {
        stopEngine();
        if (engine != null) {
            engine.dispose();
            engine = null;
        }
    }

    private void upgradePlayerSpeed() {
        if (player == null) {
            return; // Prevents NullPointerException if player wasn't passed in yet
        }
        // Option A: If Player has getSpeed() / setSpeed()
        if(player.getCurrency()>=8&&player.getSpeed()<100f) {
            player.spendCurrency(8);
            player.setSpeed(player.getSpeed() + speedUpgradeStep);
            game.setPlayerSpeed(player.getSpeed());
            // Option B: If Player has its own helper method, call that instead:
            // player.increaseSpeed(speedUpgradeStep);
            System.out.println("Upgrade successful!: " + player.getSpeed());
        } else{
            if(player.getCurrency()<8) {
                System.out.println("Insufficient Points");
            }
            if(player.getSpeed()>=100f){
                System.out.println("Maximum Speed Reached");
            }
        }
    }

    @Override
    public void dispose() {
        if (currentRace != null) {
            currentRace.dispose();
        }
    }
}
