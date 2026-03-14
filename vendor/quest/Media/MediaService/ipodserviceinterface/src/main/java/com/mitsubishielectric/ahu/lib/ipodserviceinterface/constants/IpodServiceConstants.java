/**
 * @file        IpodConstants.java
 * @brief       This class is for saving constants of Ipod service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Kiran
 */

package com.mitsubishielectric.ahu.lib.ipodserviceinterface.constants;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @brief This class is for saving constants of Ipod Service.
 */
public final class IpodServiceConstants {
    public static final int AIDL_IPOD_NOTIFY_TRACK_CHANGE = 1;
    public static final int AIDL_IPOD_NOTIFY_SOURCE_CHANGE = 2;
    public static final int AIDL_IPOD_NOTIFY_PROGRESS_UPDATE = 3;
    public static final int AIDL_IPOD_NOTIFY_PLAY_STATUS = 4;
    public static final int AIDL_IPOD_NOTIFY_CONNECTION_STATUS = 5;
    public static final int AIDL_IPOD_NOTIFY_SOURCE_STATE_INFO = 6;
    public static final int AIDL_IPOD_NOTIFY_ERROR_STATUS = 7;
    public static final int AIDL_IPOD_NOTIFY_REPEAT_STATUS = 8;
    public static final int AIDL_IPOD_NOTIFY_SHUFFLE_STATUS = 9;
    public static final int AIDL_IPOD_NOTIFY_INDEXING_STATUS = 10;
    public static final int AIDL_IPOD_NOTIFY_CATEGORY_LIST_ITEMS = 11;
    public static final int AIDL_IPOD_NOTIFY_SEARCH_CATEGORY_LIST_ITEMS = 12;
    public static final int AIDL_IPOD_NOTIFY_COVER_ART_PATH = 13;
    public static final int AIDL_IPOD_NOTIFY_INIT_SUCCESS = 14;
    public static final int AIDL_IPOD_NOTIFY_A2DP_CONNECTION_STATUS = 15;
    public static final int AIDL_IPOD_NOTIFY_CURRENT_TRACKLIST_ITEMS = 16;
    public static final int AIDL_NOTIFY_CURRENT_PLAYLIST_CHANGED = 17;

    public static final int MEDIA_PROGRESS_START = 1;
    public static final int MEDIA_PROGRESS_COMPLETE = 100;
    public static final int DEFAULT_VALUE_ZERO = 0;
    public static final int IPOD_BROWSE_DEFAULT_LEVEL = -1;
    public static final int IPOD_BROWSE_DEFAULT_INDEX = -1;
    public static final int IPOD_BROWSE_DECREMENT_VALUE = 1;
    public static final int IPOD_SEARCH_ERROR = -1;
    public static final int STOP_NOTIFY_TRACKMS_TIMEOUT = 1000;
    public static final int IPOD_ABC_JUMP_NORMALIZER = 1;
    public static final String IPOD_NUMERIC_JUMP_KEY = "123";
    public static final int IPOD_TRACK_NUM_CHANGED_STATUS = 1;
    public static final int IPOD_TRACK_COUNT_INCREMENT_VALUE = 1;

    /**
     * Member variable to hold iPod Package name
     */
    public static final String TAG_IPOD_SERVICE_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.appservice.ipodservice";

    /**
     * Member variable to hold iPod class name
     */
    public static final String TAG_IPOD_SERVICE_CLASS_NAME =
            "com.mitsubishielectric.ahu.appservice.ipodservice.IpodService";

    /**
     * Member constant for IPOD_STREAM_TYPE
     */
    public static final int IPOD_STREAM_TYPE = 129;

    /**
     * @brief private constructor for restricting other classes from creating object of this class
     */
    private IpodServiceConstants() {
    }

    /**
     * All Ipod browse Category type constants will be added here
     */
    @IntDef({BrowseIpodCategory.BROWSE_IPOD_DEFAULT, BrowseIpodCategory.BROWSE_IPOD_PLAYLIST,
            BrowseIpodCategory.BROWSE_IPOD_ARTIST, BrowseIpodCategory.BROWSE_IPOD_ALBUM,
            BrowseIpodCategory.BROWSE_IPOD_GENRE, BrowseIpodCategory.BROWSE_IPOD_TRACK,
            BrowseIpodCategory.BROWSE_IPOD_COMPOSER,  BrowseIpodCategory.BROWSE_IPOD_AUDIOBOOK,
            BrowseIpodCategory.BROWSE_IPOD_PODCAST, BrowseIpodCategory.BROWSE_IPOD_MUSIC_RADIO})
    @Retention(RetentionPolicy.SOURCE)
    public @interface BrowseIpodCategory {
        int BROWSE_IPOD_DEFAULT = 0;
        int BROWSE_IPOD_PLAYLIST = 1;
        int BROWSE_IPOD_ARTIST = 2;
        int BROWSE_IPOD_ALBUM = 3;
        int BROWSE_IPOD_GENRE = 4;
        int BROWSE_IPOD_TRACK = 5;
        int BROWSE_IPOD_COMPOSER = 6;
        int BROWSE_IPOD_AUDIOBOOK = 7;
        int BROWSE_IPOD_PODCAST = 8;
        int BROWSE_IPOD_MUSIC_RADIO = 9;
    }

    /**
     * All connection status constants will be added here
     */
    @IntDef({IpodServiceConstants.IpodConnectionStatus.CONNECTED,
            IpodServiceConstants.IpodConnectionStatus.UNINITIALISED,
            IpodServiceConstants.IpodConnectionStatus.CONNECTED_DB_EMPTY,
            IpodServiceConstants.IpodConnectionStatus.CONNECT_FAIL,
            IpodServiceConstants.IpodConnectionStatus.DISCONNECT})
    @Retention(RetentionPolicy.SOURCE)
    public @interface IpodConnectionStatus {
        int CONNECTED = 0;
        int UNINITIALISED = 1;
        int CONNECTED_DB_EMPTY = 2;
        int CONNECT_FAIL = 3;
        int DISCONNECT = 4;
    }

    /**
     * All play status constants will be added here
     */
    @IntDef({IpodServiceConstants.IpodPlayStatus.STOP,
            IpodServiceConstants.IpodPlayStatus.PLAY,
            IpodServiceConstants.IpodPlayStatus.PAUSE,
            IpodServiceConstants.IpodPlayStatus.FAST_FORWARD,
            IpodServiceConstants.IpodPlayStatus.REWIND,
            IpodServiceConstants.IpodPlayStatus.END_FF_RW,
            IpodServiceConstants.IpodPlayStatus.UNKNOWN})
    @Retention(RetentionPolicy.SOURCE)
    public @interface IpodPlayStatus {
        int STOP = 0;
        int PLAY = 1;
        int PAUSE = 2;
        int FAST_FORWARD = 3;
        int REWIND = 4;
        int END_FF_RW = 5;
        int UNKNOWN = 6;
    }

    /**
     * All error type constants will be added here
     */
    @IntDef({IpodErrorStatus.NO_ERROR,
            IpodErrorStatus.INVALID,
            IpodErrorStatus.STOP_STATE,
            IpodErrorStatus.CONNECT_ERROR,
            IpodErrorStatus.UNKNOWN_ERROR})
    @Retention(RetentionPolicy.SOURCE)
    public @interface IpodErrorStatus {
        int NO_ERROR = -1;
        int INVALID = 0;
        int STOP_STATE = 1;
        int CONNECT_ERROR = 2;
        int UNKNOWN_ERROR = 3;
    }

    /**
     * All error type constants will be added here
     */
    @IntDef({IpodDeviceError.INVALID,
            IpodDeviceError.IPOD_DEVICE_UNKNOWN_ERROR,
            IpodDeviceError.IPOD_DEVICE_CONNECT_ERROR})
    @Retention(RetentionPolicy.SOURCE)
    public @interface IpodDeviceError {
        int INVALID = -1;
        int IPOD_DEVICE_UNKNOWN_ERROR = 0;
        int IPOD_DEVICE_CONNECT_ERROR = 1;
    }

    /**
     * Port number constants are defined here.
     */
    @IntDef({IpodPortNumber.FRONT_PORT,
            IpodPortNumber.REAR_PORT})
    @Retention(RetentionPolicy.SOURCE)
    public @interface IpodPortNumber {
        int FRONT_PORT = 0;
        int REAR_PORT = 1;
    }

    /**
     * Elapsed time availability constants are here
     */
    @IntDef({ElapsedTimeAvailbilityStatus.AVAILABLE,
            ElapsedTimeAvailbilityStatus.NOT_AVAILBLE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ElapsedTimeAvailbilityStatus {
        int AVAILABLE = 1;
        int NOT_AVAILBLE = 0;
    }
}