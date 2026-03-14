/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Category Kind.
 */
@Retention(RetentionPolicy.SOURCE)
@IntDef({
        CategoryKind.UNKNOWN,
        CategoryKind.ARTIST,
        CategoryKind.ALBUM,
        CategoryKind.COMPOSER,
        CategoryKind.GENRE,
        CategoryKind.PLAYLIST,
        CategoryKind.SONG})
public @interface CategoryKind {
    int UNKNOWN = 0;
    int ARTIST = 1;
    int ALBUM = 2;
    int COMPOSER = 3;
    int GENRE = 4;
    int PLAYLIST = 5;
    int SONG = 6;
}
