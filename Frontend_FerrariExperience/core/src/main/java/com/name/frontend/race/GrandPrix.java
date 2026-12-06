package com.name.frontend.race;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import com.name.frontend.factory.CarFactory;
import com.name.frontend.factory.EntitySpawner;
import com.name.frontend.object.Car;
import com.name.frontend.object.Entity;
import com.name.frontend.object.Player;
import com.name.frontend.observer.PassDetector;
import com.name.frontend.observer.PositionDisplay;
import com.name.frontend.systems.CarAssetManager;
import com.name.frontend.systems.CollisionReferee;
import com.name.frontend.systems.PlayerPositionTracker;
import com.name.frontend.systems.SoundManager;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class GrandPrix extends ScreenAdapter {
    private static final float KERB_SEGMENT_HEIGHT = 40f;
    private static final float KERB_PATTERN_HEIGHT = KERB_SEGMENT_HEIGHT * 2f;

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
    private float RACE_DURATION = 15f;
    private PlayerPositionTracker playerPositionTracker = new PlayerPositionTracker();
    private PositionDisplay positionDisplay = new PositionDisplay(playerPositionTracker);
    private PassDetector passDetector = new PassDetector(playerPositionTracker);
    private EntitySpawner entitySpawner;
    private final CarAssetManager carAssetManager = CarAssetManager.getInstance();
    private final CollisionReferee collisionReferee = new CollisionReferee();
    private boolean collisionDetected;
    private SoundManager soundManager = new SoundManager();

    //Speed Logics
    private float turnPhase=0;
    private float holdTimer=0;
    private float speedPhase=0;
    private float yStart=-1f;

    //Noise Physics
    private final Random random = new Random();

    public GrandPrix(int raceNumber, Player player) {
        this.raceNumber = raceNumber;
        screenWidth = Gdx.graphics.getWidth();
        screenHeight = Gdx.graphics.getHeight();
        roadWidth = screenWidth * 0.6f;
        roadX = (screenWidth - roadWidth) / 2f;
        shapes = new ShapeRenderer();
        textBatch = new SpriteBatch();
        font = new BitmapFont();
        carAssetManager.init();

        this.player=player;

        //Reset to middle
        player.moveBy(screenWidth / 2f - player.getWidth() / 2f - player.getX(), screenHeight * 0.12f - player.getY());
        //Factory: opponents are spawned at random positions with a random interval (see update())
        CarFactory carFactory = new CarFactory(roadX, roadWidth, screenHeight+125f);
        entitySpawner = new EntitySpawner(carFactory, playerPositionTracker.getGridSize() - 1, 1f, 2f);
        soundManager.init();
    }

    public void update(float delta) {
        if(!isFinished()){
            soundManager.playMusic("ambiance");
        } else {
            soundManager.stopMusic("ambiance");
        }
        elapsedTime += delta;
        if (elapsedTime >= RACE_DURATION) {
            finished = true;
            return;
        }

        //The Controller
        float moveX = 0f;
        float moveY = 0f;

        //Noise Control
        float noise = random.nextFloat() * 0.8f - 0.4f;
        float entityNoise = random.nextFloat() * 0.8f - 0.4f;

        //
        // Turning
        //
        if(Gdx.input.isKeyPressed(Input.Keys.A) ^ Gdx.input.isKeyPressed(Input.Keys.D)) {
            if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A) && !Gdx.input.isKeyPressed(Input.Keys.D)) {
                holdTimer += 1;
                turnPhase += Math.pow(1.005f, holdTimer);
                moveX -= 1f;
            }

            if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D) && !Gdx.input.isKeyPressed(Input.Keys.A)) {
                holdTimer += 1;
                turnPhase += Math.pow(1.005f, holdTimer);
                moveX += 1f;
            }
        } else {
            holdTimer=0;
            turnPhase=0f;
        }

        //Redundant
        if (Gdx.input.isKeyPressed(Input.Keys.UP) || Gdx.input.isKeyPressed(Input.Keys.W)) {
            //moveY += 5f;
            holdTimer += 0.1f;
            speedPhase += Math.pow(1.0001f, holdTimer);
            if (speedPhase<1)
                speedPhase=1;
            yStart += speedPhase;
            if(yStart>0.1f)
                yStart=0.1f;
        } else {
            holdTimer = 0;
        }
        //if (Gdx.input.isKeyPressed(Input.Keys.DOWN) || Gdx.input.isKeyPressed(Input.Keys.S)) {
        //moveY -= 5f;
        //}


        //Clamping
        if (moveX != 0f && moveY != 0f) {
            moveX *= 0.7071f;
            moveY *= 0.7071f;
        }

        //Player Movement Update
        if (yStart < screenHeight * 0.12f - player.getY())
            player.moveBy(moveX * delta * turnPhase+noise, moveY *  delta + yStart);
        else
            player.moveBy(moveX * delta * turnPhase+noise, moveY *  delta + 0.01f);

        float minX = roadX + 8f;
        float maxX = roadX + roadWidth - player.getWidth() - 8f;
        float finishY = screenHeight - player.getHeight() - 20f;
        player.moveBy(
            Math.max(minX, Math.min(player.getX(), maxX)) - player.getX(),
            Math.max(0f, Math.min(player.getY(), finishY)) - player.getY()
        );

        //Spawn the next opponent when its interval is up (9 per race)
        entitySpawner.update(delta, entities, player.getX());

        //Entity Movement Update
        collisionDetected = false;
        for (Entity opponent : entities) {
            float dy = (opponent.getSpeed() - player.getSpeed()) * delta;
            if(!opponent.isDestroyed()) {
                opponent.moveBy(entityNoise, dy * 10);
            } else{
                opponent.moveBy(0f,-4f);
            }
            collisionDetected |= collisionReferee.areColliding(player, opponent);
            passDetector.check(opponent, player.getY(), opponent.getY());
        }
        collisionReferee.destroyCollidingEntities(entities);

        if (collisionDetected) {
            return;
        }

        float accelerationProgress = Math.max(0f, Math.min(1f, (yStart + 2f) / 5.1f));
        float kerbScrollSpeed = 600f + accelerationProgress * 1800f;
        roadMarkOffset = (roadMarkOffset + kerbScrollSpeed * delta) % KERB_PATTERN_HEIGHT;
        finished = player.getY() >= finishY;
    }

    @Override
    public void render(float delta) {
        //Road Rendering
        ScreenUtils.clear(0.12f, 0.42f, 0.16f, 1f);
        shapes.begin(ShapeRenderer.ShapeType.Filled);

        shapes.setColor(Color.DARK_GRAY);
        shapes.rect(roadX, 0f, roadWidth, screenHeight);

        //Kerb Drawing
        for (int i = -1; i < (int) (screenHeight / KERB_SEGMENT_HEIGHT) + 2; i++) {
            float kerbY = i * KERB_SEGMENT_HEIGHT - roadMarkOffset;
            shapes.setColor((i & 1) == 0 ? Color.RED : Color.WHITE);
            shapes.rect(roadX + 5f, kerbY, 12f, KERB_SEGMENT_HEIGHT);
            shapes.rect(roadX + roadWidth - 17f, kerbY, 12f, KERB_SEGMENT_HEIGHT);
        }

        float laneX = roadX + roadWidth / 2f - 2f;

        shapes.end();

        textBatch.begin();
        for (int i = 0; i < entities.size(); i++) {
            drawCar(entities.get(i), carAssetManager.getOpponentSprite(i));
        }
        drawCar(player, carAssetManager.getPlayerSprite());
        positionDisplay.draw(textBatch, roadX + 20f, screenHeight - 20f);
        if (collisionDetected) {
            font.setColor(Color.RED);
            font.draw(textBatch, "COLLISION!", roadX + 20f, screenHeight - 55f);
            font.setColor(Color.WHITE);
        }
        textBatch.end();

        //===========
        // Grand Prix finished screen
        //===========
        if (finished || collisionDetected) {
            String result;
            if (collisionDetected) {
                result = "Crashed!";
            } else {
                resultCalculator(playerPositionTracker.getPosition());
                result = "complete!";
            }
            String message = "Grand Prix " + raceNumber + " " + result
                + "\nPress SPACE to continue\nCoins: " + player.getCurrency();
            GlyphLayout layout = new GlyphLayout(font, message);
            textBatch.begin();
            font.setColor(Color.WHITE);
            font.draw(textBatch, message, (screenWidth - layout.width) / 2f,
                screenHeight / 2f + layout.height / 2f);
            textBatch.end();
        }

        Gdx.graphics.setTitle("Ferrari Experience - Grand Prix " + raceNumber + " of 5");
    }

    private void drawCar(Car car, TextureRegion sprite) {
        float x = car.getX();
        float y = car.getY();
        float width = car.getWidth();
        float height = car.getHeight();
        textBatch.draw(sprite, x, y, width, height);
    }

    public boolean isFinished() {
        return finished || collisionDetected;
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
