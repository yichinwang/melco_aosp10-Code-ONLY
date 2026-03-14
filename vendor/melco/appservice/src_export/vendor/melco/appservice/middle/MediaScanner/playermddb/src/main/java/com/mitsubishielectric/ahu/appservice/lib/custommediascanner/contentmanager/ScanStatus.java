/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Scan Status.
 */
@Retention(RetentionPolicy.SOURCE)
@IntDef({
        ScanStatus.UNEXECUTE,
        ScanStatus.FOLDEFFILE,
        ScanStatus.METADATA,
        ScanStatus.COVERART,
        ScanStatus.COMPLETE,
        ScanStatus.PENDING})
public @interface ScanStatus {
    int UNEXECUTE = 0;
    int FOLDEFFILE = 1;
    int METADATA = 2;
    int COVERART = 3;
    int COMPLETE = 4;
    int PENDING = 5;
}
