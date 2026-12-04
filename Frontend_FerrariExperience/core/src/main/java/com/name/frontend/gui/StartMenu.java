package com.name.frontend.gui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.name.frontend.Main;
import com.name.frontend.object.Player;
import com.name.frontend.race.MainGame;

public class StartMenu extends ScreenAdapter {

    private Main game;
    private Player player;
    private SpriteBatch batch;
    private Texture logo;
    private BitmapFont font;
    private GlyphLayout layout;
    private String titleText = "Ferrari Experience";
    private float speedUpgradeStep = 10f;

    public StartMenu(Main game) {
        this.game = game;
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
        font = new BitmapFont();
        logo = new Texture(Gdx.files.internal("FerrariLogo.png"));
        font.setColor(Color.WHITE);
        font.getData().setScale(2.0f);

        layout = new GlyphLayout(font, titleText);
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(Color.FIREBRICK);

        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            game.setScreen(new MainGame(game));
            dispose();
            return;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.U)) {
            upgradePlayerSpeed();
        }

        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();

        float textX = (screenWidth - layout.width) / 2f;
        float logoX = (screenWidth - logo.getWidth()) / 2f;
        float logoY = screenHeight / 2f;
        float textY = logoY - 30f;

        batch.begin();
        batch.draw(logo, logoX, logoY);
        font.draw(batch, titleText, textX, textY);
        batch.end();
    }

    private void upgradePlayerSpeed() {
        if (player == null) {
            return; // Prevents NullPointerException if player wasn't passed in yet
        }
        // Option A: If Player has getSpeed() / setSpeed()
        player.setSpeed(player.getSpeed() + speedUpgradeStep);
        // Option B: If Player has its own helper method, call that instead:
        // player.increaseSpeed(speedUpgradeStep);
        System.out.println("Upgrade successful!: "+ player.getSpeed());
    }

    @Override
    public void dispose() {
        if (batch != null) {
            batch.dispose();
        }
        if (logo != null) {
            logo.dispose();
        }
        if (font != null) {
            font.dispose();
        }
    }
}
