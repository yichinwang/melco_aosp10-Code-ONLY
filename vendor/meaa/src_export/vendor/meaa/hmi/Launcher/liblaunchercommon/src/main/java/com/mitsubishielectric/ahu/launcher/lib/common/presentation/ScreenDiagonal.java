/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.presentation;

import android.content.Context;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.R;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 18.03.20
 */
public enum ScreenDiagonal {
    L_7,
    L_8_4,
    L_10_25,
    L_10_1,
    P_10_1;

    private static final String TAG = ScreenDiagonal.class.getSimpleName();

    //  These constants should match String resources to extract appropriate diagonal type
    //  String resource: @strings/screen_diagonal
    private static final String NAME_L_7 = "landscape_7";
    private static final String NAME_L_8_4 = "landscape_8.4";
    private static final String NAME_L_10_25 = "landscape_10.25";
    private static final String NAME_L_10_1 = "landscape_10.1";
    private static final String NAME_P_10_1 = "portrait_10.1";

    static {
        L_7.mName = NAME_L_7;
        L_8_4.mName = NAME_L_8_4;
        L_10_25.mName = NAME_L_10_25;
        L_10_1.mName = NAME_L_10_1;
        P_10_1.mName = NAME_P_10_1;
    }

    private static ScreenDiagonal sInstance = L_7;

    public static ScreenDiagonal getInstance() {
        return sInstance;
    }

    public static final void init(Context context) {
        String diagonalName = context.getApplicationContext().getResources().getString(R.string.screen_diagonal);
        GLog.d(TAG, "ScreenDiagonal init(): " + diagonalName);

        switch (diagonalName) {
            default:
            case NAME_L_7:
                sInstance = L_7;
                break;
            case NAME_L_8_4:
                sInstance = L_8_4;
                break;
            case NAME_L_10_25:
                sInstance = L_10_25;
                break;
            case NAME_L_10_1:
                sInstance = L_10_1;
                break;
            case NAME_P_10_1:
                sInstance = P_10_1;
                break;
        }
    }

    private String mName;

    private ScreenDiagonal() {
    }
}
