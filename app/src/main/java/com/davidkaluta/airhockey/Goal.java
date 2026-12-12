package com.davidkaluta.airhockey;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import com.zunvora.app.R;

/**
 * A Goal on the air hockey table
 *
 * @author David Kaluta (MIT License - adapted for ZUNVORA)
 */
class Goal extends Entity {
    private int score;

    Goal(float x, float y, HockeyTable ht) {
        super(
            x,
            y,
            Bitmap.createScaledBitmap(
                BitmapFactory.decodeResource(ht.getResources(), R.drawable.ah_white_pixel),
                Math.max(40, ht.tableWidth / 2),
                12,
                true
            )
        );
        score = 0;
    }

    int getScore() {
        return score;
    }

    void incScore() {
        score++;
    }
}
