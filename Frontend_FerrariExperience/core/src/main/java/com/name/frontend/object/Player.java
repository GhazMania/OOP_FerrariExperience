package com.name.frontend.object;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Player extends Car {
    private int score;
    private int currency;
    private float speed;
    private float upgrade;

    public Player(float x, float y, float width, float height, float speed, SpriteBatch batch){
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

    public void setSpeed(float speed) {
        this.speed = speed;
    }

    public float getSpeed() {
        return speed;
    }
}
