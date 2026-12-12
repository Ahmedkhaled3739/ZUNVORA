package com.davidkaluta.airhockey;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import com.zunvora.app.R;

/**
 * A player-controlled red paddle
 *
 * @author David Kaluta (MIT License - adapted for ZUNVORA)
 */
public class RedPaddle extends RoundEntity {
    private final Goal goal;
    private volatile boolean isWinner;
    public volatile int delay;

    RedPaddle(int x, int y, Goal goal, HockeyTable ht) {
        super(
            x,
            y,
            2.5f,
            Bitmap.createScaledBitmap(
                BitmapFactory.decodeResource(ht.getResources(), R.drawable.ah_red_paddle),
                Math.max(48, (int) (ht.tableWidth * 128.0 / 1080.0)),
                Math.max(48, (int) (ht.tableWidth * 128.0 / 1080.0)),
                true
            )
        );
        isWinner = false;
        this.goal = goal;
        delay = 0;
    }

    Goal getGoal() {
        return goal;
    }

    boolean isWinner() {
        return isWinner;
    }

    void win() {
        isWinner = true;
    }
}
