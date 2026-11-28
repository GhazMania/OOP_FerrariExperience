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
import com.name.frontend.factory.CarFactory;
import com.name.frontend.factory.EntitySpawner;
import com.name.frontend.object.Car;
import com.name.frontend.object.Entity;
import com.name.frontend.object.Player;
import com.name.frontend.observer.PassDetector;
import com.name.frontend.observer.PositionDisplay;
import com.name.frontend.systems.PlayerPositionTracker;

import java.util.ArrayList;
import java.util.List;

public class GrandPrix extends ScreenAdapter {

    //Render Stuff
    private float screenWidth;
    private float screenHeight;
    private float roadX;
    private float roadWidth;
    private ShapeRenderer shapes;
    private SpriteBatch textBatch;
    private BitmapFont font;
    private float roadMarkOffset;

    //Logics and races
    private int raceNumber;
    private List<Entity> entities = new ArrayList<Entity>();
    private boolean finished;
    private boolean resultCalculated;
    private Player player;
    private float elapsedTime;
    private float RACE_DURATION = 5f;
    private PlayerPositionTracker playerPositionTracker = new PlayerPositionTracker();
    private PositionDisplay positionDisplay = new PositionDisplay(playerPositionTracker);
    private PassDetector passDetector = new PassDetector(playerPositionTracker);
    private EntitySpawner entitySpawner;

    //Speed Logics
    private float turnPhase=0;
    private float holdTimer=0;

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
        //Factory: opponents are spawned at random positions with a random interval (see update())
        CarFactory carFactory = new CarFactory(roadX, roadWidth, screenHeight);
        entitySpawner = new EntitySpawner(carFactory, playerPositionTracker.getGridSize() - 1, 0.2f, 0.5f);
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
        //
        // Turning
        //
        if(Gdx.input.isKeyPressed(Input.Keys.A) ^ Gdx.input.isKeyPressed(Input.Keys.D)) {
            if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A) && !Gdx.input.isKeyPressed(Input.Keys.D)) {
                holdTimer += 1;
                turnPhase += Math.pow(1.0001f, holdTimer);
                moveX -= 1f;
            }

            if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D) && !Gdx.input.isKeyPressed(Input.Keys.A)) {
                holdTimer += 1;
                turnPhase += Math.pow(1.0001f, holdTimer);
                moveX += 1f;
            }
        } else {
            holdTimer=0;
            turnPhase=0f;
        }

        //Redundant
        //if (Gdx.input.isKeyPressed(Input.Keys.UP) || Gdx.input.isKeyPressed(Input.Keys.W)) {
            //moveY += 5f;
        //}
        //if (Gdx.input.isKeyPressed(Input.Keys.DOWN) || Gdx.input.isKeyPressed(Input.Keys.S)) {
            //moveY -= 5f;
        //}


        //Clamping
        if (moveX != 0f && moveY != 0f) {
            moveX *= 0.7071f;
            moveY *= 0.7071f;
        }

        //Player Movement Update
        player.moveBy(moveX * delta * turnPhase, moveY *  delta);

        float minX = roadX + 8f;
        float maxX = roadX + roadWidth - player.getWidth() - 8f;
        float finishY = screenHeight - player.getHeight() - 20f;
        player.moveBy(
            Math.max(minX, Math.min(player.getX(), maxX)) - player.getX(),
            Math.max(0f, Math.min(player.getY(), finishY)) - player.getY()
        );

        //Spawn the next opponent when its interval is up (9 per race)
        entitySpawner.update(delta, entities);

        //Entity Movement Update
        for (Entity opponent : entities) {
            float dy = (opponent.getSpeed() - player.getSpeed()) * delta;
            opponent.moveBy(0f, dy);
            passDetector.check(opponent, player.getY(), opponent.getY());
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
        Color[] opponentColors = {Color.BLUE, Color.ORANGE, Color.YELLOW, Color.CYAN, Color.MAGENTA,
            Color.PINK, Color.LIME, Color.PURPLE, Color.TEAL};
        for (int i = 0; i < entities.size(); i++) {
            drawCar(entities.get(i), opponentColors[i % opponentColors.length]);
        }
        drawCar(player, Color.RED);
        shapes.end();

        textBatch.begin();
        positionDisplay.draw(textBatch, roadX + 20f, screenHeight - 20f);
        textBatch.end();

        //===========
        // Grand Prix finished screen
        //===========
        if (finished) {
            resultCalculator(playerPositionTracker.getPosition()); //Checking Result
            String message = "Grand Prix " + raceNumber + " complete!\nPress SPACE to continue\nCoins: "+player.getCurrency();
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

    public void resultCalculator(int position){
        if (resultCalculated) {
            return;
        }
        resultCalculated = true;

        if(position==1){
            player.addScore(25);
        }
        if(position==2){
            player.addScore(18);
        }
        if(position==3){
            player.addScore(15);
        }
        if(position==4){
            player.addScore(12);
        }
        if(position==5){
            player.addScore(10);
        }
        if(position==6){
            player.addScore(8);
        }
        if(position==7){
            player.addScore(6);
        }
        if(position==8){
            player.addScore(4);
        }
        if(position==9){
            player.addScore(2);
        }
        if(position==10){
            player.addScore(1);
        }
    }

    @Override
    public void dispose() {
        shapes.dispose();
        textBatch.dispose();
        font.dispose();
        positionDisplay.dispose();
    }
}
