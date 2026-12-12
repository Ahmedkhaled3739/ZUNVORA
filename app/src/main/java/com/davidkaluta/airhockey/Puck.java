package com.davidkaluta.airhockey;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import com.zunvora.app.R;

/**
 * The Puck on the air hockey board
 *
 * @author David Kaluta (MIT License - adapted for ZUNVORA)
 */
public class Puck extends RoundEntity implements Runnable {
    private float dx;
    private float dy;
    private final HockeyTable ht;
    private volatile boolean goal;
    private final Thread thread;

    Puck(float x, float y, HockeyTable ht) {
        super(
            x,
            y,
            0.5f,
            Bitmap.createScaledBitmap(
                BitmapFactory.decodeResource(ht.getResources(), R.drawable.ah_puck),
                Math.max(28, (int) (ht.tableWidth * 64.0 / 1080.0)),
                Math.max(28, (int) (ht.tableWidth * 64.0 / 1080.0)),
                true
            )
        );
        goal = false;
        this.ht = ht;
        dx = 0;
        dy = 0;
        thread = new Thread(this, "AirHockeyPuckThread");
        thread.start();
    }

    public boolean isGoal() {
        return goal;
    }

    public void setGoal(boolean goal) {
        this.goal = goal;
    }

    @Override
    public void run() {
        while (ht.isRunning() && !ht.getRP().isWinner() && !ht.getBP().isWinner()) {
            int tableW = ht.tableWidth;
            int tableH = ht.tableHeight;
            if (!goal) {
                if (x <= 0 || x >= tableW - radius * 2) {
                    dx = -dx;
                }
                if (x < 0) x = 0;
                if (x > tableW - radius * 2) x = tableW - radius * 2;
                if (y <= 0 || y >= tableH - radius * 2) {
                    dy = -dy;
                }
                if (y < 0) y = 0;
                if (y > tableH - radius * 2) y = tableH - radius * 2;

                RedPaddle rp = ht.getRP();
                if (rp != null && distanceFrom(rp) <= radius + rp.radius) {
                    int guard = 0;
                    while (distanceFrom(rp) <= radius + rp.radius && guard++ < 40) {
                        x -= dx;
                        centerPointX = x + radius;
                        y -= dy;
                        centerPointY = y + radius;
                    }
                    rp.delay = 2;
                    float m = dx == 0f ? 1f : dy / dx;
                    float[] rpCoords = {rp.getCenterPointX(), rp.getCenterPointY()};
                    if (centerPointY < m * centerPointX - m * rpCoords[0] + rpCoords[1]) {
                        if (centerPointY > rp.centerPointY) dx = -dx; else dy = -dy;
                    } else if (centerPointY > m * centerPointX - m * rpCoords[0] + rpCoords[1]) {
                        if (centerPointY > rp.centerPointY) dy = -dy; else dx = -dx;
                    } else {
                        dx = -dx;
                        dy = -dy;
                    }
                }

                BluePaddle bp = ht.getBP();
                if (bp != null) {
                    if (distanceFrom(bp) <= radius + bp.radius) {
                        int guard = 0;
                        while (distanceFrom(bp) <= radius + bp.radius && guard++ < 40) {
                            x -= dx;
                            centerPointX = x + radius;
                            y -= dy;
                            centerPointY = y + radius;
                        }
                        bp.delay = 2;
                        float m = dx == 0f ? 1f : dy / dx;
                        float[] bpCoords = {bp.getCenterPointX(), bp.getCenterPointY()};
                        if (centerPointY < m * centerPointX - m * bpCoords[0] + bpCoords[1]) {
                            if (centerPointY > bp.centerPointY) dx = -dx; else dy = -dy;
                        } else if (centerPointY > m * centerPointX - m * bpCoords[0] + bpCoords[1]) {
                            if (centerPointY > bp.centerPointY) dy = -dy; else dx = -dx;
                        } else {
                            dx = -dx;
                            dy = -dy;
                        }
                    }

                    if (rp != null && rp.getGoal() != null && bp.getGoal() != null) {
                        if (x + radius * 2 > rp.getGoal().x
                            && x < rp.getGoal().x + tableW / 2f
                            && y <= 14) {
                            rp.getGoal().incScore();
                            centerPointX = tableW / 2f;
                            x = centerPointX - radius;
                            centerPointY = tableH / 2f;
                            y = centerPointY - radius;
                            if (rp.getGoal().getScore() < 7) {
                                goal = true;
                                ht.pauseTime = TimeHelper.seconds;
                            } else {
                                rp.win();
                            }
                            ht.notifyScoreChanged();
                        } else if (x + radius * 2 > bp.getGoal().x
                            && x < bp.getGoal().x + tableW / 2f
                            && y + radius * 2 >= tableH - 14) {
                            bp.getGoal().incScore();
                            centerPointX = tableW / 2f;
                            x = centerPointX - radius;
                            centerPointY = tableH / 2f;
                            y = centerPointY - radius;
                            if (bp.getGoal().getScore() < 7) {
                                goal = true;
                                ht.pauseTime = TimeHelper.seconds;
                            } else {
                                bp.win();
                            }
                            ht.notifyScoreChanged();
                        }
                    }
                }

                if (dx == 0 && dy == 0) {
                    centerPointX = tableW / 2f;
                    x = centerPointX - radius;
                    centerPointY = tableH / 2f;
                    y = centerPointY - radius;
                    dy = 3.5f;
                    dx = 3.2f;
                }

                x += dx;
                centerPointX += dx;
                y += dy;
                centerPointY += dy;

                if (rp != null && rp.delay > 0) rp.delay--;
                if (bp != null && bp.delay > 0) bp.delay--;
            } else if (TimeHelper.seconds - 2 >= ht.pauseTime) {
                goal = false;
                dy = (Math.random() > 0.5 ? 3.5f : -3.5f);
                dx = (Math.random() > 0.5 ? 3.2f : -3.2f);
            }

            try {
                Thread.sleep(4);
            } catch (InterruptedException e) {
                break;
            }
        }
    }

    void stopThread() {
        thread.interrupt();
    }
}
