package com.davidkaluta.airhockey;

import android.graphics.Bitmap;

/**
 * A round entity subclass
 *
 * @author David Kaluta (MIT License - adapted for ZUNVORA native Android hub)
 */
public abstract class RoundEntity extends Entity {
    float centerPointX;
    float centerPointY;
    float radius;
    float mass;

    RoundEntity(float x, float y, float mass, Bitmap bmp) {
        super(x - (float) bmp.getWidth() / 2f, y - (float) bmp.getHeight() / 2f, bmp);
        this.mass = mass;
        radius = bmp.getWidth() / 2f;
        centerPointX = x;
        centerPointY = y;
    }

    public float getCenterPointX() {
        return centerPointX;
    }

    public float getCenterPointY() {
        return centerPointY;
    }

    public float getRadius() {
        return radius;
    }

    public float getMass() {
        return mass;
    }

    @Override
    public void setX(float x) {
        super.setX(x - radius);
        centerPointX = x;
    }

    @Override
    public void setY(float y) {
        super.setY(y - radius);
        centerPointY = y;
    }

    float distanceFrom(RoundEntity other) {
        float dx = centerPointX - other.centerPointX;
        float dy = centerPointY - other.centerPointY;
        return (float) Math.sqrt(dx * dx + dy * dy);
    }
}
