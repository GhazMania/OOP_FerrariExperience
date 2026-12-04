package com.name.frontend.object;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Player extends Car {
    private int score;
    private int currency=100;
    private float upgrade;
    private String name = "Charles Leclerc - Ferrari";

    public Player(float x, float y, float width, float height, float speed, SpriteBatch batch){
        super(x,y,width,height,speed, batch);
        this.score=0;
    }

    public void setSpeed(float speed){
        this.speed=speed;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public void addScore(int score) {
        this.currency += score;
        this.score += score;
    }

    public int getCurrency() {
        return currency;
    }

    public void spendCurrency(int amount) {
        if(this.currency-amount>0) {
            this.currency -= amount;
        }
    }

    public void addCurrency(int amount){
        this.currency += amount;
    }

    public String getName() {
        return name;
    }

}
