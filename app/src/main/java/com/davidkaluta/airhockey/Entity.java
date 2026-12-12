package com.davidkaluta.airhockey;

import android.graphics.Bitmap;
import android.graphics.Canvas;

/**
 * The parent class for all entities on the Game Board
 *
 * @author David Kaluta (MIT License - adapted for ZUNVORA native Android hub)
 */
public abstract class Entity {
    float x;
    float y;
    private final Bitmap bmp;

    Entity(float x, float y, Bitmap bmp) {
        this.x = x;
        this.y = y;
        this.bmp = bmp;
    }

    public float getX() {
        return x;
    }

    public void setX(float x) {
        this.x = x;
    }

    public float getY() {
        return y;
    }

    public void setY(float y) {
        this.y = y;
    }

    void draw(Canvas c) {
        c.drawBitmap(bmp, x, y, null);
    }
}
