package com.name.frontend.gui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.name.frontend.Main;
import com.name.frontend.object.Player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class LeaderboardShow extends ScreenAdapter {
    private final Main game;
    private final int playerScore;
    private final List<LeaderboardEntry> entries = new ArrayList<>();
    private SpriteBatch batch;
    private BitmapFont font;
    private Player player;

    public LeaderboardShow(Main game, Player player) {
        this.player=player;
        this.game = game;
        this.playerScore = player.getScore();
        createLeaderboard();
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
        font = new BitmapFont();
        font.setColor(Color.WHITE);
        font.getData().setScale(1.5f);
    }

    private void createLeaderboard() {
        entries.add(new LeaderboardEntry("Lewis Hamilton - Ferrari", 65));
        entries.add(new LeaderboardEntry("Max Verstappen - Red Bull Racing", 57));
        entries.add(new LeaderboardEntry("Raiya Bintang Mahawira - Goyim Racing", 46));
        entries.add(new LeaderboardEntry("Affan Nur Ihsan - Goyim Racing", 1));
        entries.add(new LeaderboardEntry(player.getName(), playerScore));
        entries.sort(Comparator.comparingInt((LeaderboardEntry entry) -> entry.score).reversed());
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            game.setScreen(new StartMenu(game));
            dispose();
            return;
        }

        ScreenUtils.clear(0.12f, 0.12f, 0.12f, 1f);
        batch.begin();
        drawCentered("Final Leaderboard", Gdx.graphics.getHeight() * 0.82f);

        for (int i = 0; i < entries.size(); i++) {
            LeaderboardEntry entry = entries.get(i);
            String row = (i + 1) + ". " + entry.name + " - " + entry.score + " points";
            drawCentered(row, Gdx.graphics.getHeight() * 0.70f - i * 42f);
        }

        drawCentered("Press SPACE to return to the menu", Gdx.graphics.getHeight() * 0.12f);
        batch.end();
    }

    private void drawCentered(String text, float y) {
        GlyphLayout layout = new GlyphLayout(font, text);
        font.draw(batch, text, (Gdx.graphics.getWidth() - layout.width) / 2f, y);
    }

    @Override
    public void dispose() {
        if (batch != null) {
            batch.dispose();
            batch = null;
        }
        if (font != null) {
            font.dispose();
            font = null;
        }
    }

    private static class LeaderboardEntry {
        private final String name;
        private final int score;

        private LeaderboardEntry(String name, int score) {
            this.name = name;
            this.score = score;
        }
    }
}
