package com.davidkaluta.airhockey;

import java.util.TimerTask;

/**
 * A time helper for counting seconds between goals
 *
 * @author David Kaluta (MIT License)
 */
public class TimeHelper extends TimerTask {
    static volatile int seconds;

    TimeHelper() {
        TimeHelper.seconds = 0;
    }

    @Override
    public void run() {
        TimeHelper.seconds++;
    }
}
