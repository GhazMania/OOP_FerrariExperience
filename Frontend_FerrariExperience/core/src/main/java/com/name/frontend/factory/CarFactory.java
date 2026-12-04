package com.name.frontend.factory;

import com.badlogic.gdx.math.Rectangle;
import com.name.frontend.object.Car;
import com.name.frontend.object.Entity;
import com.name.frontend.object.Player;

import java.util.List;
import java.util.Random;

/**
 * Factory: the only place that creates the player car and the opponent cars.
 * Opponents get a randomized position (x on the road, y in the upper part of the screen)
 * and a randomized speed.
 */
public class CarFactory {
    public static final float CAR_WIDTH = 60f;
    public static final float CAR_HEIGHT = 96f;

    /** The player starts as the slowest car on the grid. Upgrades raise this. */
    public static final float PLAYER_START_SPEED = 60f;

    /** Opponent speed range. Tune these to balance how fast the player climbs the grid. */
    public static final float MIN_ENTITY_SPEED = 50f;
    public static final float MAX_ENTITY_SPEED = 95f;

    // Opponents appear between these fractions of the screen height (above the player).
    private static final float SPAWN_Y_MIN_FRACTION = 0.40f;
    private static final float ROAD_EDGE_MARGIN = 8f;   // same margin GrandPrix uses to clamp the player
    private static final float SPAWN_X_RADIUS = 100f;
    private static final float SPACING = 150f;           // minimum gap between two spawned cars
    private static final int MAX_PLACEMENT_ATTEMPTS = 200;

    private final float roadX;
    private final float roadWidth;
    private final float screenHeight;
    private final Random random;

    public CarFactory(float roadX, float roadWidth, float screenHeight) {
        this(roadX, roadWidth, screenHeight, new Random());
    }

    /** Pass a seeded Random for reproducible results when testing. */
    public CarFactory(float roadX, float roadWidth, float screenHeight, Random random) {
        this.roadX = roadX;
        this.roadWidth = roadWidth;
        this.screenHeight = screenHeight;
        this.random = random;
    }

    /** Player car in the middle of the screen at the starting height used by GrandPrix. */
    public static Player createPlayer(float screenWidth, float screenHeight) {
        float x = screenWidth / 2f - CAR_WIDTH / 2f;
        float y = screenHeight * 0.12f;
        return new Player(x, y, CAR_WIDTH, CAR_HEIGHT, PLAYER_START_SPEED, null); // batch is replaced later
    }

    /**
     * Opponent car at a random position that doesn't overlap the cars already on the road.
     *
     * @param index    which opponent this is (used for its name)
     * @param existing cars already spawned, used to avoid overlapping
     */
    public Entity createEntity(int index, List<? extends Car> existing) {
        return createEntity(index, existing, roadX + roadWidth / 2f - CAR_WIDTH / 2f);
    }

    public Entity createEntity(int index, List<? extends Car> existing, float playerX) {
        float roadMinX = roadX + ROAD_EDGE_MARGIN;
        float roadMaxX = roadX + roadWidth - CAR_WIDTH - ROAD_EDGE_MARGIN;
        float minX = Math.max(roadMinX, playerX - SPAWN_X_RADIUS);
        float maxX = Math.min(roadMaxX, playerX + SPAWN_X_RADIUS);
        float minY = screenHeight;
        float maxY = screenHeight - 150f;

        float x = 0f;
        float y = 0f;
        for (int attempt = 0; attempt < MAX_PLACEMENT_ATTEMPTS; attempt++) {
            x = minX + random.nextFloat() * (maxX - minX);
            y = minY + random.nextFloat() * (maxY - minY);
            if (!overlapsAny(x, y, existing)) break; // after the last attempt we keep the last spot
        }

        float speed = MIN_ENTITY_SPEED + random.nextFloat() * (MAX_ENTITY_SPEED - MIN_ENTITY_SPEED);
        Entity entity = new Entity(x, y, CAR_WIDTH, CAR_HEIGHT, speed, null);
        entity.setName("Rival " + (index + 1));
        return entity;
    }

    private boolean overlapsAny(float x, float y, List<? extends Car> existing) {
        Rectangle candidate = new Rectangle(x - SPACING, y - SPACING,
                CAR_WIDTH + 2 * SPACING, CAR_HEIGHT + 2 * SPACING);
        for (Car other : existing) {
            if (candidate.overlaps(other.getCoreHitbox())) return true;
        }
        return false;
    }
}
