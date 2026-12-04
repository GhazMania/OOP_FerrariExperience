package com.name.frontend.object;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;

public class Car {
    protected float x;
    protected float y;
    protected float width;
    protected float height;
    protected float speed;
    protected TextureRegion sprite;
    protected boolean active = true;

    public Car(float x, float y, float width, float height, float speed, SpriteBatch batch){
        this.x=x;
        this.y=y;
        this.width=width;
        this.height=height;
        this.speed=speed;
    }
    public Rectangle getCoreHitbox() {
        // TODO: return a new Rectangle matching this object's x, y, width, height
        return new Rectangle(x,y,width,height);
    }

    public Rectangle getCollisionHitbox() {
        // TODO: return a new Rectangle matching this object's x, y, width, height
        return new Rectangle(x,y,width-15,height-20);
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }

    public float getSpeed() {
        return speed;
    }

    public void setSpeed(float speed) {
        this.speed = speed;
    }

    //Car Basic Movement
    public void moveBy(float deltaX, float deltaY) {
        x += deltaX;
        y += deltaY;
    }

    //Renderer
    public void render(SpriteBatch batch) {
        if (batch != null && active) {
            if (sprite != null) {
                batch.draw(sprite, x, y, width, height);
            }
        }
    }


}
