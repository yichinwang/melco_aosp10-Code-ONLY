/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appdrawer.dragandrop;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.Locale;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 13.07.20
 */
public enum HorizontalDropLocation {
    OUTSIDE,
    LEFT,
    CENTER,
    RIGHT;

    private static final String TAG = HorizontalDropLocation.class.getSimpleName();
    private static final double DELTA = 0.17;

    /**
     * Factory method
     *
     * @param relativeX - x-coordinate relatively in the View. 0 - is the leftmost position
     * @param maximumX  - maximum x-coordinate inside the View. It is the rightmost relative value
     * @return
     */
    public static HorizontalDropLocation create(double relativeX, double maximumX) {
        return create(relativeX, maximumX, DELTA);
    }

    /**
     * Factory method
     *
     * @param relativeX - x-coordinate relatively in the View. 0 - is the leftmost position
     * @param maximumX  - maximum x-coordinate inside the View. It is the rightmost relative value
     * @param delta - delta to measure central part of view starting from center;
     *              equals to relative size of CENTER drop location / 2 (value from 0 to 0.5)
     * @return
     */
    public static HorizontalDropLocation create(double relativeX, double maximumX, double delta) {
        double center = maximumX / 2;
        return create(relativeX, maximumX, delta, center);
    }

    /**
     * Factory method
     *
     * @param relativeX - x-coordinate relatively in the View. 0 - is the leftmost position
     * @param maximumX  - maximum x-coordinate inside the View. It is the rightmost relative value
     * @param delta - delta to measure central part of view starting from center;
     *              equals to relative size of CENTER drop location / 2 (value from 0 to 0.5)
     * @param center - x-coordinate of the view center relatively in the View.
     * @return
     */
    public static HorizontalDropLocation create(double relativeX, double maximumX,
            double delta, double center) {
        if (delta < 0.0 || delta > 0.5 || center < 0 || center > maximumX) {
            throw new IllegalArgumentException("create(); wrong value: delta = " + delta +
                    "; center = " + center);
        }

        if (relativeX < 0 || relativeX > maximumX) {
            return OUTSIDE;
        }

        double dropDistanceFromCenterX = (relativeX - center) / maximumX;

        HorizontalDropLocation result;
        if (dropDistanceFromCenterX < (-1 * delta)) {
            result = LEFT;
        } else if (dropDistanceFromCenterX > delta) {
            result = RIGHT;
        } else {
            result = CENTER;
        }

        GLog.d(TAG, "create(); dropDistanceFromCenterX = " + dropDistanceFromCenterX);
        String logString = String.format(Locale.US, "create(%f, %f) => %s",
                relativeX, maximumX, result);
        GLog.d(TAG, logString);
        return result;
    }
}
