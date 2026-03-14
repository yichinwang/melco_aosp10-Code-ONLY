/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import android.support.annotation.NonNull;
import java.util.Arrays;

public enum MediaHubType {
    UNKNOWN(-1),
    APTIVE(0x2996),
    MICRON(0x0424);

    MediaHubType(int vid) {
        mVid = vid;
    }

    private final int mVid;

    @NonNull
    public static MediaHubType getHubType(int vid) {
        return Arrays.stream(MediaHubType.values())
                .filter(type -> vid == type.mVid)
                .findFirst()
                .orElse(UNKNOWN);
    }
}
