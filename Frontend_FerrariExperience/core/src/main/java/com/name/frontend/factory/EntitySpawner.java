package com.name.frontend.factory;

import com.name.frontend.object.Entity;

import java.util.List;
import java.util.Random;

/**
 * Creates the opponents one at a time, waiting a random interval between each,
 * until the grid is full. Uses {@link CarFactory} to build each car.
 *
 * GrandPrix calls {@link #update(float, List)} every frame; new cars are added to its list.
 */
public class EntitySpawner {
    private final CarFactory factory;
    private final int totalEntities;
    private final float minInterval;
    private final float maxInterval;
    private final Random random;

    private float timer;
    private float nextInterval;
    private int spawned;

    /**
     * @param totalEntities number of opponents per race (grid size minus the player)
     * @param minInterval   shortest wait between two spawns, in seconds
     * @param maxInterval   longest wait between two spawns, in seconds
     */
    public EntitySpawner(CarFactory factory, int totalEntities, float minInterval, float maxInterval) {
        this(factory, totalEntities, minInterval, maxInterval, new Random());
    }

    public EntitySpawner(CarFactory factory, int totalEntities, float minInterval, float maxInterval, Random random) {
        if (minInterval < 0f || minInterval > maxInterval) {
            throw new IllegalArgumentException("minInterval must be between 0 and maxInterval");
        }
        this.factory = factory;
        this.totalEntities = totalEntities;
        this.minInterval = minInterval;
        this.maxInterval = maxInterval;
        this.random = random;
        this.nextInterval = randomInterval();
    }

    /** Spawns at most one opponent per call and adds it to {@code entities}. */
    public void update(float delta, List<Entity> entities) {
        if (allSpawned()) return;
        timer += delta;
        if (timer < nextInterval) return;
        timer = 0f;
        nextInterval = randomInterval();
        entities.add(factory.createEntity(spawned, entities));
        spawned++;
    }

    public boolean allSpawned() {
        return spawned >= totalEntities;
    }

    public int getSpawnedCount() {
        return spawned;
    }

    private float randomInterval() {
        return minInterval + random.nextFloat() * (maxInterval - minInterval);
    }
}
