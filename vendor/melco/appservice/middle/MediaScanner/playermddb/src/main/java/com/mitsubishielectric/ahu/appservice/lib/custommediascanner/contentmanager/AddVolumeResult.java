/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * AddVolumeResult.
 */
@Retention(RetentionPolicy.SOURCE)
@IntDef({
        AddVolumeResult.UNKNOWN,
        AddVolumeResult.FAILED,
        AddVolumeResult.SUCCESS,
        AddVolumeResult.LAST_SCANNING,
        AddVolumeResult.SAME_PORT})
public @interface AddVolumeResult {
    int UNKNOWN = 0;
    int FAILED = 1;
    int SUCCESS = 2;
    int LAST_SCANNING = 3;
    int SAME_PORT = 4;
}
