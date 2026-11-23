package com.name.frontend.race;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import com.name.frontend.object.Car;
import com.name.frontend.object.Entity;
import com.name.frontend.object.Player;

import java.util.ArrayList;
import java.util.List;

public class GrandPrix extends ScreenAdapter {

    private int raceNumber;
    private float screenWidth;
    private float screenHeight;
    private float roadX;
    private float roadWidth;
    private ShapeRenderer shapes;
    private SpriteBatch textBatch;
    private BitmapFont font;
    private List<Entity> entities = new ArrayList<Entity>();
    private float roadMarkOffset;
    private boolean finished;
    private Player player;
    private float elapsedTime;
    private float RACE_DURATION = 5f;

    public GrandPrix(int raceNumber, Player player) {
        this.raceNumber = raceNumber;
        screenWidth = Gdx.graphics.getWidth();
        screenHeight = Gdx.graphics.getHeight();
        roadWidth = screenWidth * 0.6f;
        roadX = (screenWidth - roadWidth) / 2f;
        shapes = new ShapeRenderer();
        textBatch = new SpriteBatch();
        font = new BitmapFont();

        this.player=player;

        //Reset to middle
        player.moveBy(screenWidth / 2f - player.getWidth() / 2f - player.getX(), screenHeight * 0.12f - player.getY());
        //TODO:Factory Implementation Declaring Player and Entity position and adding it to the entities list
    }

    public void update(float delta) {
        elapsedTime += delta;
        if (elapsedTime >= RACE_DURATION) {
            finished = true;
            return;
        }

        //The Controller
        float moveX = 0f;
        float moveY = 0f;
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A)) {
            moveX -= 5f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D)) {
            moveX += 5f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.UP) || Gdx.input.isKeyPressed(Input.Keys.W)) {
            moveY += 5f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN) || Gdx.input.isKeyPressed(Input.Keys.S)) {
            moveY -= 5f;
        }


        //Clamping
        if (moveX != 0f && moveY != 0f) {
            moveX *= 0.7071f;
            moveY *= 0.7071f;
        }

        player.moveBy(moveX * player.getSpeed() * delta, moveY * player.getSpeed() * delta);

        float minX = roadX + 8f;
        float maxX = roadX + roadWidth - player.getWidth() - 8f;
        float finishY = screenHeight - player.getHeight() - 20f;
        player.moveBy(
            Math.max(minX, Math.min(player.getX(), maxX)) - player.getX(),
            Math.max(0f, Math.min(player.getY(), finishY)) - player.getY()
        );

        for (Entity opponent : entities) {
            opponent.moveBy(0f, -opponent.getSpeed() * delta);
            if (opponent.getY() + opponent.getHeight() < 0f) {
                opponent.moveBy(0f, screenHeight + opponent.getHeight());
            }
        }

        roadMarkOffset = (roadMarkOffset + 220f * delta) % 80f;
        finished = player.getY() >= finishY;
    }

    @Override
    public void render(float delta) {
        //Road Rendering
        ScreenUtils.clear(0.12f, 0.42f, 0.16f, 1f);
        shapes.begin(ShapeRenderer.ShapeType.Filled);

        shapes.setColor(Color.DARK_GRAY);
        shapes.rect(roadX, 0f, roadWidth, screenHeight);
        shapes.setColor(Color.WHITE);
        shapes.rect(roadX + 5f, 0f, 4f, screenHeight);
        shapes.rect(roadX + roadWidth - 9f, 0f, 4f, screenHeight);

        float laneX = roadX + roadWidth / 2f - 2f;

        //Render Cars
        Color[] opponentColors = {Color.BLUE, Color.ORANGE, Color.YELLOW};
        for (int i = 0; i < entities.size(); i++) {
            drawCar(entities.get(i), opponentColors[i]);
        }
        drawCar(player, Color.RED);
        shapes.end();

        //===========
        // Grand Prix finished screen
        //===========
        if (finished) {
            String message = "Grand Prix " + raceNumber + " complete!\nPress SPACE to continue";
            GlyphLayout layout = new GlyphLayout(font, message);
            textBatch.begin();
            font.setColor(Color.WHITE);
            font.draw(textBatch, message, (screenWidth - layout.width) / 2f,
                screenHeight / 2f + layout.height / 2f);
            textBatch.end();
        }

        Gdx.graphics.setTitle("Ferrari Experience - Grand Prix " + raceNumber + " of 5");
    }

    private void drawCar(Car car, Color color) {
        float x = car.getX();
        float y = car.getY();
        float width = car.getWidth();
        float height = car.getHeight();
        shapes.setColor(color);
        shapes.rect(x, y, width, height);
        shapes.setColor(Color.LIGHT_GRAY);
        shapes.rect(x + width * 0.2f, y + height * 0.3f, width * 0.6f, height * 0.4f);
    }

    public boolean isFinished() {
        return finished;
    }

    @Override
    public void dispose() {
        shapes.dispose();
        textBatch.dispose();
        font.dispose();
    }
}
