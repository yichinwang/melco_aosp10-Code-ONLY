/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Mount Status.
 */
@Retention(RetentionPolicy.SOURCE)
@IntDef({MountStatus.MOUNT, MountStatus.UNMOUNT})
public @interface MountStatus {
    int MOUNT = 0;
    int UNMOUNT = 1;
}
