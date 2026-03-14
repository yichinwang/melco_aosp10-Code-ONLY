/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.featureset;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
final class FeatureConstants {

    private FeatureConstants() {
    }

    /**
     * HeatedSeat Level
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface HeatedSeatLevel {
        int NOT_USED = 0;
        int LEVEL_1 = 1;
        int LEVEL_2 = 2;
        int LEVEL_3 = 3;
    }


    /**
     * Status for Compass feature
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface CompassStatus {
        int ABSENT = 0;
        int PRESENT_ON_VP = 1;
        int PRESENT_ON_IPC = 2;
        int PRESENT_ON_IPC_VP = 3;
    }
}
