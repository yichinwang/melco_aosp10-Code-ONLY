/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Media Kind.
 */
@Retention(RetentionPolicy.SOURCE)
@IntDef({MediaKind.USB, MediaKind.UNKNOWN})
public @interface MediaKind {
    int USB = 0;
    int UNKNOWN = 1;
}
