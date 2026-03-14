/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appdrawer.togglebutton;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.Locale;

/**
 * Created by dmytro.s.morozov@globallogic.com on 14.07.20.
 */
public enum FeatureLevel {

    OFF(0),
    ONE(1),
    TWO(2),
    THREE(3),
    INACTIVE(100);

    private static final String TAG = FeatureLevel.class.getSimpleName();
    private static final int CONTROL_STATUS_INACTIVE = -1;

    FeatureLevel(final int anInt) {
        mInt = anInt;
    }

    static FeatureLevel create(int level) {
        String logString = String.format(Locale.US, "create(%d)", level);
        GLog.d(TAG, logString);

        if (level == CONTROL_STATUS_INACTIVE) {
            level = INACTIVE.getInt();
        }

        switch (level) {
            case 0: return OFF;
            case 1: return ONE;
            case 2: return TWO;
            case 3: return THREE;
            case 100:
            default: return INACTIVE;
        }
    }

    private int mInt;

    public int getInt() {
        return mInt;
    }

    @Override
    public String toString() {
        return "FeatureLevel{" +
                "mInt=" + mInt +
                '}';
    }
}
