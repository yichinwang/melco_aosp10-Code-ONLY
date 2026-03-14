/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Content Kind.
 */
@Retention(RetentionPolicy.SOURCE)
@IntDef({
        ContentKind.FOLDERFILE,
        ContentKind.METADATA,
        ContentKind.COVERART})
public @interface ContentKind {
    int FOLDERFILE = 0;
    int METADATA = 1;
    int COVERART = 3;
}
