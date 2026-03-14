/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.manageshortcuts;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.Locale;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 03.07.20
 */
enum HorizontalDropLocation {
    OUTSIDE,
    LEFT,
    CENTER,
    RIGHT;

    private static final String TAG = HorizontalDropLocation.class.getSimpleName();
    private static final double DELTA = 0.17;

    static HorizontalDropLocation create(double relativeX, double maximumX) {
        if (relativeX < 0 || relativeX > maximumX) {
            return OUTSIDE;
        }

        double center = maximumX / 2;
        double dropDistanceFromCenterX = (relativeX - center) / maximumX;

        HorizontalDropLocation result;
        if (dropDistanceFromCenterX < (-1 * DELTA)) {
            result = LEFT;
        } else if (dropDistanceFromCenterX > DELTA) {
            result = RIGHT;
        } else {
            result = CENTER;
        }

        GLog.d(TAG, "create(); dropDistanceFromCenterX = " + dropDistanceFromCenterX);
        String logString = String.format(Locale.US, "create(%s, %s) => %s",
                relativeX, maximumX, result);
        GLog.d(TAG, logString);
        return result;
    }
}
