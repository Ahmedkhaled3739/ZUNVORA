package com.davidkaluta.airhockey;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import com.zunvora.app.R;

/**
 * An AI or second-player-controlled blue paddle
 *
 * @author David Kaluta (MIT License - adapted for ZUNVORA)
 */
public class BluePaddle extends RoundEntity implements Runnable {
    private final HockeyTable ht;
    private final Goal goal;
    private volatile boolean isWinner;
    private final double v;
    public volatile int delay;
    private final float starterY;
    private boolean hitting;
    private final Thread thread;

    BluePaddle(int x, int y, double v, Goal goal, HockeyTable ht) {
        super(
            x,
            y,
            2.5f,
            Bitmap.createScaledBitmap(
                BitmapFactory.decodeResource(ht.getResources(), R.drawable.ah_blue_paddle),
                Math.max(48, (int) (ht.tableWidth * 128.0 / 1080.0)),
                Math.max(48, (int) (ht.tableWidth * 128.0 / 1080.0)),
                true
            )
        );
        this.v = v;
        starterY = y;
        this.ht = ht;
        this.goal = goal;
        isWinner = false;
        hitting = false;
        delay = 0;
        thread = new Thread(this, "AirHockeyAiThread");
        if (v != 0) {
            thread.start();
        }
    }

    Goal getGoal() {
        return goal;
    }

    @Override
    public void run() {
        while (ht.isRunning() && !ht.getRP().isWinner() && !isWinner) {
            Puck puck = ht.getP();
            if (puck != null && !puck.isGoal()) {
                int tableW = ht.tableWidth;
                int tableH = ht.tableHeight;
                if (v != 123) {
                    if (delay == 0) {
                        if (centerPointY < puck.getCenterPointY()) {
                            if (puck.getCenterPointX() > centerPointX && centerPointX + radius < tableW) {
                                x += v;
                                centerPointX += v;
                            } else if (centerPointX - radius > 0) {
                                x -= v;
                                centerPointX -= v;
                            }
                            if (starterY > centerPointY) {
                                y += v;
                                centerPointY += v;
                            }
                        } else if (centerPointY > radius) {
                            y -= v;
                            centerPointY -= v;
                        }
                        float denom = (goal.getX() - centerPointX);
                        if (Math.abs(denom) > 0.01f) {
                            float m = (goal.getY() - centerPointY) / denom;
                            double distance = Math.abs(
                                (m * puck.centerPointX - puck.centerPointY + centerPointY - m * centerPointX)
                                    / Math.sqrt(m * m + 1)
                            );
                            hitting = distance > 128 && puck.centerPointY < tableH / 2f;
                            float oldCPX = centerPointX;
                            if (hitting) {
                                if (m > 0) {
                                    x += v;
                                    centerPointX += v;
                                } else {
                                    x -= v;
                                    centerPointX -= v;
                                }
                                float nextY = m * centerPointX - m * oldCPX + centerPointY;
                                if (nextY > radius && nextY < tableH / 2f - radius) {
                                    centerPointY = nextY;
                                    y = centerPointY - radius;
                                }
                            }
                        }
                    }
                } else {
                    centerPointX = Math.max(radius, Math.min(tableW - radius, puck.centerPointX));
                    x = centerPointX - radius;
                }
            }
            try {
                Thread.sleep(4);
            } catch (InterruptedException e) {
                break;
            }
        }
    }

    boolean isWinner() {
        return isWinner;
    }

    double getV() {
        return v;
    }

    void win() {
        isWinner = true;
    }

    void stopThread() {
        thread.interrupt();
    }
}
