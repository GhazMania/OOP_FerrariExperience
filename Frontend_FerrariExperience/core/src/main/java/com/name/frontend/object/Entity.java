package com.name.frontend.object;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class Entity extends Car {
    private SpriteBatch batch;
    private float speed;
    private int score;
    private String name;
    private boolean destroyed;

    public Entity(float x, float y, float width, float height, float speed, SpriteBatch batch){
        super(x,y,width,height,speed, batch);
        this.score=0;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public void addScore(int score) {
        this.score += score;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public boolean isDestroyed() {
        return destroyed;
    }

    public void destroy() {
        destroyed = true;
    }

}
