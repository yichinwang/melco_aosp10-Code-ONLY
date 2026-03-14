/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.SOURCE)
@IntDef({
        NarrowDownType.UNKNOWN,
        NarrowDownType.NONE,
        NarrowDownType.ALBUM,
        NarrowDownType.ALBUM_IN_ARTIST,
        NarrowDownType.ARTIST,
        NarrowDownType.GENRE,
        NarrowDownType.PLAYLIST,
        NarrowDownType.TRACK,
        NarrowDownType.TRACK_IN_ALBUM,
        NarrowDownType.TRACK_IN_ARTIST,
        NarrowDownType.TRACK_IN_GENRE,
        NarrowDownType.TRACK_IN_PLAYLIST,
        NarrowDownType.TRACK_IN_ALBUM_IN_ARTIST})
@interface NarrowDownType {
    int UNKNOWN = -1;
    int NONE = 0;
    int ALBUM = 1;
    int ALBUM_IN_ARTIST = 2;
    int ARTIST = 3;
    int GENRE = 4;
    int PLAYLIST = 5;
    int TRACK = 6;
    int TRACK_IN_ALBUM = 7;
    int TRACK_IN_ARTIST = 8;
    int TRACK_IN_GENRE = 9;
    int TRACK_IN_PLAYLIST = 10;
    int TRACK_IN_ALBUM_IN_ARTIST = 11;
}
