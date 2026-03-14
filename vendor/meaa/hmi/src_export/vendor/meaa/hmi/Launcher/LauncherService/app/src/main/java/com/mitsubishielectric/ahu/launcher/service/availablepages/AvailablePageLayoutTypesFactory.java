/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.service.availablepages;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.ScreenDiagonal;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 30.03.20
 */
class AvailablePageLayoutTypesFactory {
    private static final String TAG = AvailablePageLayoutTypesFactory.class.getSimpleName();

    static AvailablePageLayoutTypes build() {
        ScreenDiagonal screenDiagonal = ScreenDiagonal.getInstance();
        GLog.d(TAG, "screenDiagonal = " + screenDiagonal.name());
        switch (screenDiagonal) {
            default:
            case L_7:
                return new AvailablePageLayoutTypes_7();
            case L_8_4:
                return new AvailablePageLayoutTypes_8_4();
            case L_10_1:
                return new AvailablePageLayoutTypes_10_1L();
            case P_10_1:
                return new AvailablePageLayoutTypes_10_1P();
            case L_10_25:
                return new AvailablePageLayoutTypes_10_25();
        }
    }
}
