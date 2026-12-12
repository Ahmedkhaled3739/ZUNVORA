package com.davidkaluta.airhockey;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;
import androidx.annotation.NonNull;
import com.zunvora.app.R;
import java.util.Timer;
import java.util.TimerTask;

/**
 * The Air Hockey table View (based on dkaluta/airhockey, MIT License)
 */
@SuppressLint("ViewConstructor")
public class HockeyTable extends View {
    public interface ScoreListener {
        void onScoreChanged(int redScore, int blueScore, boolean redWon, boolean blueWon);
    }

    final int tableWidth;
    final int tableHeight;
    private final RedPaddle rp;
    private final Puck p;
    private final BluePaddle bp;
    private final Paint paint;
    private final Bitmap bg;
    private final Bitmap line;
    private final Timer timer;
    volatile int pauseTime;
    final String difficulty;
    private volatile boolean running = true;
    private ScoreListener scoreListener;

    public HockeyTable(Context context, @NonNull String difficulty) {
        super(context);
        this.difficulty = difficulty;
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        tableWidth = Math.max(480, Resources.getSystem().getDisplayMetrics().widthPixels);
        tableHeight = Math.max(720, (int) (Resources.getSystem().getDisplayMetrics().heightPixels * 0.84f));
        pauseTime = -4;
        TimerTask timerTask = new TimeHelper();
        timer = new Timer();
        timer.schedule(timerTask, 1000, 1000);

        bg = Bitmap.createScaledBitmap(
            BitmapFactory.decodeResource(getResources(), R.drawable.ah_black_pixel),
            tableWidth,
            tableHeight,
            true
        );
        line = Bitmap.createScaledBitmap(
            BitmapFactory.decodeResource(getResources(), R.drawable.ah_white_pixel),
            tableWidth,
            8,
            true
        );

        rp = new RedPaddle(
            tableWidth / 2,
            7 * tableHeight / 8,
            new Goal(tableWidth / 4f, 0, this),
            this
        );

        switch (difficulty) {
            case "2 Players":
                bp = new BluePaddle(
                    tableWidth / 2,
                    tableHeight / 8,
                    0,
                    new Goal(tableWidth / 4f, tableHeight - 12, this),
                    this
                );
                break;
            case "Easy":
                bp = new BluePaddle(
                    tableWidth / 2,
                    tableHeight / 8,
                    1.2,
                    new Goal(tableWidth / 4f, tableHeight - 12, this),
                    this
                );
                break;
            case "Hard":
                bp = new BluePaddle(
                    tableWidth / 2,
                    tableHeight / 8,
                    3.2,
                    new Goal(tableWidth / 4f, tableHeight - 12, this),
                    this
                );
                break;
            case "Medium":
            default:
                bp = new BluePaddle(
                    tableWidth / 2,
                    tableHeight / 8,
                    2.0,
                    new Goal(tableWidth / 4f, tableHeight - 12, this),
                    this
                );
                break;
        }
        p = new Puck(tableWidth / 2f, tableHeight / 2f, this);
    }

    public void setScoreListener(ScoreListener listener) {
        this.scoreListener = listener;
    }

    public boolean isRunning() {
        return running;
    }

    public RedPaddle getRP() {
        return rp;
    }

    public Puck getP() {
        return p;
    }

    public BluePaddle getBP() {
        return bp;
    }

    void notifyScoreChanged() {
        ScoreListener listener = scoreListener;
        if (listener != null) {
            post(() -> listener.onScoreChanged(
                rp.getGoal().getScore(),
                bp.getGoal().getScore(),
                rp.isWinner(),
                bp.isWinner()
            ));
        }
    }

    public void stopGame() {
        running = false;
        timer.cancel();
        p.stopThread();
        bp.stopThread();
    }

    @Override
    protected void onDetachedFromWindow() {
        stopGame();
        super.onDetachedFromWindow();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_MOVE || action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
            int pointerCount = event.getPointerCount();
            for (int i = 0; i < pointerCount; i++) {
                float xMove = Math.max(rp.radius, Math.min(tableWidth - rp.radius, event.getX(i)));
                float yMove = event.getY(i);
                if (yMove >= tableHeight / 2f) {
                    rp.setX(xMove);
                    rp.setY(Math.max(yMove, tableHeight / 2f + rp.radius));
                } else if ("2 Players".equals(difficulty)) {
                    bp.setX(xMove);
                    bp.setY(Math.min(Math.max(yMove, bp.radius), tableHeight / 2f - bp.radius));
                }
            }
            return true;
        }
        return super.onTouchEvent(event);
    }

    @Override
    protected void onDraw(Canvas c) {
        super.onDraw(c);
        c.drawBitmap(bg, 0, 0, null);
        c.drawBitmap(line, 0, tableHeight / 2f - 4f, null);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(6f);
        paint.setColor(Color.argb(90, 56, 189, 248));
        c.drawCircle(tableWidth / 2f, tableHeight / 2f, tableWidth * 0.18f, paint);
        paint.setStyle(Paint.Style.FILL);

        rp.draw(c);
        rp.getGoal().draw(c);
        bp.getGoal().draw(c);
        bp.draw(c);
        p.draw(c);

        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(84f);
        paint.setColor(Color.WHITE);
        if (rp.isWinner()) {
            c.drawText(getContext().getString(R.string.ah_red_victory), tableWidth / 2f, tableHeight / 2f - 60f, paint);
        } else if (bp.isWinner()) {
            c.drawText(getContext().getString(R.string.ah_blue_victory), tableWidth / 2f, tableHeight / 2f - 60f, paint);
        } else if (TimeHelper.seconds - 2 < pauseTime) {
            c.drawText(getContext().getString(R.string.ah_goal), tableWidth / 2f, tableHeight / 2f - 60f, paint);
        }

        paint.setTextAlign(Paint.Align.LEFT);
        paint.setTextSize(46f);
        c.drawText(Integer.toString(rp.getGoal().getScore()), 28f, tableHeight - 36f, paint);
        paint.setTextAlign(Paint.Align.RIGHT);
        c.drawText(Integer.toString(bp.getGoal().getScore()), tableWidth - 28f, 64f, paint);

        if (running) {
            postInvalidateOnAnimation();
        }
    }
}
