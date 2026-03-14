/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * FolderFileリストのKeywordSearch方法の指定.
 */
@Retention(RetentionPolicy.SOURCE)
@IntDef({
        FolderFileKeywordSearchType.FOLDERFILE,
        FolderFileKeywordSearchType.ALLSONG})
@interface FolderFileKeywordSearchType {
    int FOLDERFILE = 0;
    int ALLSONG = 1;
}