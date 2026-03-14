/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Diff Scan Status.
 */
@Retention(RetentionPolicy.SOURCE)
@IntDef({
        DiffScanStatus.SAME,
        DiffScanStatus.NEW,
        DiffScanStatus.UPDATE,
        DiffScanStatus.DELETE})
public @interface DiffScanStatus {
    int SAME = 0;
    int NEW = 1;
    int UPDATE = 2;
    int DELETE = 3;
}
