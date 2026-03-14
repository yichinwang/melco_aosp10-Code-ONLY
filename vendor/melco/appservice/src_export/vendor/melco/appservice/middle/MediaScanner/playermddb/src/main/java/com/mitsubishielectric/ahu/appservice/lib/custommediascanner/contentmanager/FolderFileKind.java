/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Type to be used for identifying whether {@link FolderFileListItem} is a folder or a file.
 */
@Retention(RetentionPolicy.SOURCE)
@IntDef({FolderFileKind.FOLDER, FolderFileKind.FILE, FolderFileKind.UNKNOWN})
public @interface FolderFileKind {
    int FOLDER = 0;
    int FILE = 1;
    int UNKNOWN = 2;
}
