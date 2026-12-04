package com.name.frontend.race;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.name.frontend.Main;
import com.name.frontend.factory.CarFactory;
import com.name.frontend.gui.LeaderboardShow;
import com.name.frontend.object.Player;

public class MainGame extends ScreenAdapter {

    private final Main game;
    private float screenWidth = Gdx.graphics.getWidth();
    private float screenHeight = Gdx.graphics.getHeight();
    private int totalRaces = 5;
    private float speedUpgradeStep = 10f;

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
