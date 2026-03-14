///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    IpodIapConst.java
/// @brief   The const of iPod.
/// @details The const of iPod.
/// @version 1.0
/// @author  haifeng-zhang
/// @date    2018-06-25
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-25                   haifeng-zhang                           Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.common;

/**
 * The type Ipod iap const.
 */
public class IpodIapConst {

    /**
     * Ipod Iap service package name.
     */
    public static final String PACKAGE_NAME = "com.mitsubishielectric.ahu.appservice.smartprojection";

    /**
     * Ipod Iap service name.
     */
    public static final String IPOD_SERVICE_NAME = "IpodIapService";

    /**
     * Ipod Iap service class name.
     */
    public static final String SERVICE_CLASS_NAME =
            "com.mitsubishielectric.ahu.appservice.smartprojection.ipod.service.IpodIapService";

    /**
     * Start Ipod Iap service action.
     */
    public static final String ACTION_IPOD_IAP = "com.mitsubishielectric.ahu.appservice.smartprojection.action.IpodIap";

    public static final int NUM_0 = 0;
    public static final int NUM_1 = 1;
    public static final int NUM_2 = 2;
    public static final int NUM_3 = 3;
    public static final int NUM_4 = 4;
    public static final int NUM_5 = 5;
    public static final int NUM_6 = 6;
    public static final int NUM_7 = 7;
    public static final int NUM_8 = 8;
    public static final int NUM_9 = 9;
    public static final int NUM_10 = 10;
    public static final int NUM_11 = 11;
    public static final int NUM_12 = 12;
    public static final int NUM_13 = 13;
    public static final int NUM_14 = 14;
    public static final int NUM_15 = 15;

    /**
     * iAp mode.
     */
    public static final int IPODMODE = 1;
    public static final int CARPLAYMODE = 2;
    public static final int CARPLAY_AUTH_SUCCESS = 3;

    /**
     * iAp data.
     */
    public static final String IAPDATA = "data";
    public static final String IAPDEVICE = "device";
    public static final String IAPDATA1 = "data1";
    public static final String IAPDATA2 = "data2";
    public static final String IAPPORT = "port";
    public static final String IAPDEVHANDLE = "iaphandle";

    /**
     * Route Guidance Data.
     */
    public static final String ROUTE_GUIDANCE_STATE = "routeGuidanceState";
    public static final String CURRENT_ROAD_NAME = "currentRoadName";
    public static final String ROUTE_GUIDANCE_MANEUVER_TOTAL_COUNT =
                                             "RouteGuidanceManeuverTotalCount";

    /**
     * Route Guidance Maneuver Data.
     */
    public static final String MANEUVERTYPE = "maneuverType";
    public static final String DISTANCE_BETWEEN_MANEUVER_DISPLAY_STRING
                                            = "DistanceBetweenManeuverDisplayString";
    public static final String DISTANCE_BETWEEN_MANEUVER_DISPLAY_UNITS
                                            = "DistanceBetweenManeuverDisplayUnits";
    public static final String DRIVING_SIDE = "DrivingSide";
    public static final String JUNCTION_ELEMENT_EXIT_ANGLE = "JunctionElementExitAngle";
    public static final String MANEUVER_DATA_ARRAY = "maneuverdataarray";
    /**
     * call state data.
     */
    public static final String CALL_DISPLAYNAME    = "displayName";
    public static final String CALL_STATUS         = "status";
    public static final String CALL_UUID           = "uuid";
    public static final String CALL_STARTTIMESTAMP = "startTimestamp";
    public static final String CALL_ISCONFERENCE   = "isConfercence";


    /**
     * Transport mode.
     */
    public static final class TransportMode {
        public static final int TRANSPORT_MODE_USB  = 0x00;
        public static final int TRANSPORT_MODE_BT   = 0x01;
        public static final int TRANSPORT_MODE_WIFI = 0x02;
        public static final int TRANSPORT_MODE_USB_CP = 0x03;
        public static final int TRANSPORT_MODE_USB_CL = 0x04;
    }

    /**
     * A2dp connect status.
     *
     */
    public static final class A2dpConnectStatus {
        public static final int CONNECTING = 0x00;
        public static final int DISCONNECT = 0x01;
        public static final int CONNECTED = 0x02;
        public static final int CONNECT_FAIL = 0x03;
    }


    /**
     * Repeat mode.
     */
    public static final class RepeatMode {
        public static final int REPEAT_OFF = 0x00;
        public static final int REPEAT_ONETRACK = 0x01;
        public static final int REPEAT_ALLTRACKS = 0x02;
        public static final int UNKNOW_REPEAT_MODE = 0xFF;
    }

    /**
     * Shuffle mode.
     */
    public static final class ShuffleMode {
        public static final int SHUFFLE_OFF = 0x00;
        public static final int SHUFFLE_TRACK = 0x01;
        public static final int SHUFFLE_ALBUM = 0x02;
        public static final int UNKNOW_SHUFFLE_MODE = 0xFF;
    }


    /**
     * Ipod connect status.
     *
     */
    public static final class IpodConnectStatus {
        public static final int CONNECTED = 0x00;
        public static final int UNINITIALISED = 0x01;
        public static final int CONNECTED_DB_EMPTY = 0x02;
        public static final int CONNECT_FAIL = 0x03;
        public static final int DISCONNECT = 0x04;
    }

    /**
     * Ipod DB categoty type.
     *
     */
    public static final class DbCategotyType {

        /**
         * Top-level database category.
         */
        public static final int DB_TYPE_TOP_LEVEL = 0x00;
        /**
         * Playlist database category.
         */
        public static final int DB_TYPE_PLAYLIST = 0x01;
        /**
         * Artist database category.
         */
        public static final int DB_TYPE_ARTIST = 0x02;
        /**
         * Album database category.
         */
        public static final int DB_TYPE_ALBUM = 0x03;
        /**
         * Genre database category.
         */
        public static final int DB_TYPE_GENRE = 0x04;
        /**
         * Track database category.
         */
        public static final int DB_TYPE_TRACK = 0x05;
        /**
         * Composer database category.
         */
        public static final int DB_TYPE_COMPOSER = 0x06;
        /**
         * Audiobook database category.
         */
        public static final int DB_TYPE_AUDIOBOOK = 0x07;
        /**
         * Podcast database category.
         */
        public static final int DB_TYPE_PODCAST = 0x08;
        /**
         * MusicRadio database category.
         */
        public static final int DB_TYPE_MUSIC_RADIO = 0x09;

    }

    /**
     * Play status.
     */
    public static final class PlayStatus {
        public static final int PB_ST_EX_STOP = 0x00;
        public static final int PB_ST_EX_PLAY = 0x01;
        public static final int PB_ST_EX_PAUSE = 0x02;
        /**
         * Fast Forward.
         */
        public static final int PB_ST_EX_FF = 0x03;
        /**
         * Fast Rewind.
         */
        public static final int PB_ST_EX_REW = 0x04;
        /**
         * End fast forward or rewind mode.
         */
        public static final int PB_ST_EX_END_FF_REW = 0x05;
        public static final int PB_ST_EX_UNKNOWN = 0xFF;
    }

    /**
     * iPod key type.
     */
    public enum IpodIapKeyTypeEnum {
        /**
         * Called when other source switches to the ipod.
         */
        IPOD_KEY_PLAY(0),
        /**
         * Called when switching from ipod to other source.
         */
        IPOD_KEY_PAUSE(1),
        /**
         * When the interface or the controller presses a song.
         */
        IPOD_KEY_FF(2),
        /**
         * When the interface or the commander presses the previous track.
         */
        IPOD_KEY_REW(3),
        /**
         * When the interface or the remote control is pressed and released.
         */
        IPOD_KEY_END_FF_REW(4),
        /**
         * When the interface or the control presses a short time.
         */
        IPOD_KEY_NEXT_TRACK(5),
        /**
         * When the interface or the control presses a short press.
         */
        IPOD_KEY_PREV_TRACK(6),
        /**
         * When the Play/Pause button is pressed on the interface.
         */
        IPOD_KEY_PLAY_PAUSE(7),
        /**
         * iAP2 only, short press when lifting.
         */
        IPOD_KEY_RELEASE(8);

        private int mVal = -1;

        private IpodIapKeyTypeEnum(int val) {
            mVal = val;
        }

        /**
         * get int Value.
         *
         * @return mVal enum number.
         */
        public int getVal() {
            return mVal;
        }

    }

    /**
     * ipod return type def.
     */
    public enum IpodIapReturnTypeEnum {
        IAP_RET_OK(0),
        IAP_RET_FAILED(1),
        IAP_RET_FAILED_NODEV(2),
        IAP_RET_INVALID_PARA(3),
        IAP_RET_OS_FAILED(4),
        IAP_RET_AUTH_FAILED(5),
        IAP_RET_HID_FAILED(6),
        IAP_RET_IIC_FAILED(7),
        IAP_RET_READ_IIC_ERROR(8),
        IAP_RET_WRITE_IIC_ERROR(9),
        IAP_RET_CONNECTION_FAILED(10),
        IAP_RET_PLAY_FAILED(11),
        IAP_RET_GET_TRACK_INFO_ERROR(12),
        IAP_RET_GET_TRACK_INFO_TIMEOUT(13),
        IAP_RET_NO_ARTWORK_DATA(14),
        IAP_RET_GET_ARTWORK_TIMEOUT(15),
        IAP_RET_SENDPACKET_FAILED(16),
        IAP_RET_TIMEOUT(17),
        IAP_RET_NO_MEM(18);

        private int mVal;

        private IpodIapReturnTypeEnum(int val) {
            mVal = val;
        }

        public int getVal() {
            return mVal;
        }
    }

    /**
     * Shuffle mode.
     */
    public enum IPodIapPlayModeShuffleEnum {

        /**
         * close shuffle.
         */
        IPOD_PLAY_MODE_SHUFFLE_OFF(0),
        /**
         * shuffle tracks and songs.
         */
        IPOD_PLAY_MODE_SHUFFLE_TRACKS(1),
        /**
         * shuffle albums.
         */
        IPOD_PLAY_MODE_SHUFFLE_ALBUMS(2);


        private int mVal;

        private IPodIapPlayModeShuffleEnum(int val) {
            mVal = val;
        }

        public int getVal() {
            return mVal;
        }
    }

    /**
     * Repeat mode.
     */
    public enum IpodIapPlayModeRepeatEnum {
        /**
         * repeat off.
         */
        IPOD_PLAY_MODE_REPEAT_OFF(0),
        /**
         * one track or song.
         */
        IPOD_PLAY_MODE_REPEAT_ONE_TRACK(1),
        /**
         * all tracks.
         */
        IPOD_PLAY_MODE_REPEAT_ALL_TRACKS(2);

        private int mVal;

        private IpodIapPlayModeRepeatEnum(int val) {
            mVal = val;
        }

        public int getVal() {
            return mVal;
        }
    }

    /**
     * Ipod db select direction.
     */
    public enum IpodIapDbSelectDirectionEnum {
        /**
         * go to the top level.
         */
        IPOD_DBSELECT_TOP(0),
        /**
         * go to parent. mostly triggered by "back" button
         */
        IPOD_DBSELECT_PARENT(1),
        /**
         * go to next folder. If selected item is track, then play.
         */
        IPOD_DBSELECT_DIRECT(2);

        private int mVal;

        private IpodIapDbSelectDirectionEnum(int val) {
            mVal = val;
        }

        public int getVal() {
            return mVal;
        }
    }

    /**
     * Mobile phone playback status.
     */
    public enum IpodIapPlayStateEnum {
        /**
         * Phone stopped playing.
         */
        IPOD_PLAY_STATUS_STOPPED(0),
        /**
         * The mobile phone starts playing.
         */
        IPOD_PLAY_STATUS_PLAYING(1),
        /**
         * Mobile phone paused.
         */
        IPOD_PLAY_STATUS_PAUSED(2),
        /**
         * Mobile fast forward.
         */
        IPOD_PLAY_STATUS_FF(3),
        /**
         * Mobile phone rewind.
         */
        IPOD_PLAY_STATUS_REW(4),
        /**
         * The mobile phone stops fast forward.
         */
        IPOD_PLAY_STATUS_END_FF_REW(5),
        /**
         * unknown.
         */
        IPOD_PLAY_STATUS_UNKNOWN(0xFF);


        private IpodIapPlayStateEnum(int val) {
            mVal = val;
        }

        private int mVal;

        public int getVal() {
            return mVal;
        }
    }

    /**
     * The type Ipod notify info type.
     */
    public static class IpodIapNotifyInfoType {

        /**
         * The constant IAP_INFO_TYPE_MEDIA_UPDATEPROGRESS.
         */
        public static final int IAP_INFO_TYPE_MEDIA_UPDATEPROGRESS = 0x1000;
        /**
         * The constant IAP_INFO_TYPE_DEVICE_ACTIVE_STATE
         */
        public static final int IAP_INFO_TYPE_DEVICE_ACTIVE_STATE = 0x2000;
        /**
         * The constant IAP_INFO_TYPE_POSITION_MS.
         */
        public static final int IAP_INFO_TYPE_POSITION_MS = 0x00;
        /**
         * The constant IAP_INFO_TYPE_TRACK_INDEX.
         */
        public static final int IAP_INFO_TYPE_TRACK_INDEX = 0x01;
        /**
         * The constant IAP_INFO_TYPE_TRACK_NUM.
         */
        public static final int IAP_INFO_TYPE_TRACK_NUM = 0x02;
        /**
         * user set shuffle on iPod.
         */
        public static final int IAP_INFO_TYPE_SHUFFLE = 0x03;
        /**
         * user set repeat on iPod.
         */
        public static final int IAP_INFO_TYPE_REPEAT = 0x04;
        /**
         * track sample rate changed.
         */
        public static final int IAP_INFO_TYPE_SAMPLERATE = 0x05;
        /**
         * The constant IAP_INFO_TYPE_PLAY_STATUS.
         */
        public static final int IAP_INFO_TYPE_PLAY_STATUS = 0x06;
        /**
         * initialization status.
         */
        public static final int IAP_INFO_TYPE_INIT_STATUS = 0x07;
        /**
         * notify artwork acquisition completion. (only Notify)
         */
        public static final int IAP_INFO_TYPE_ARTWORK_COMPLETE = 0x08;
        /**
         * notify what iAP version is used now.
         */
        public static final int IAP_INFO_TYPE_IAP_VERSION = 0x09;
        /**
         * The constant IAP_INFO_TYPE_PB_UPDATE.
         */
        public static final int IAP_INFO_TYPE_PB_UPDATE = 0x0a;
        /**
         * The constant IAP_INFO_TYPE_IAP_NAME.
         */
        public static final int IAP_INFO_TYPE_IAP_NAME = 0x0b;
        /**
         * The constant IAP_INFO_TYPE_TRACK_DURATION.
         */
        public static final int IAP_INFO_TYPE_TRACK_DURATION = 0x0c;
        /**
         * The constant IAP_INFO_TYPE_CONNECTED_FOR_CARPLAY.
         */
        public static final int IAP_INFO_TYPE_CONNECTED_FOR_CARPLAY = 0x0d;
        /**
         * rejected:0; accepted: 1.
         */
        public static final int IAP_INFO_TYPE_DISCONNECTED_FOR_CARPLAY = 0x0e;
        /**
         * The constant IAP_INFO_TYPE_START_LOCATION_INFO.
         */
        public static final int IAP_INFO_TYPE_START_LOCATION_INFO = 0x0f;
        /**
         * Apple LinkDevice starts to need location info.
         */
        public static final int IAP_INFO_TYPE_STOP_LOCATION_INFO = 0x10;
        /**
         * Apple LinkDevice stop needing location info.
         */
        public static final int IAP_INFO_TYPE_DEINIT_STATUS = 0x11;
        /**
         * Apple LinkDevice stop needing location info.
         */
        public static final int IAP_INFO_TYPE_SET_ELAPSED_TIME_AVAIL = 0x15;

        /**
         * StartTimestamp(UTC, secs64) of Call, eventData: high 32 bits, eventData1: low 32 bits.
         */
        public static final int IAP_INFO_TYPE_CALL_STARTTIMESTAMP = 0x21;
        /**
         * Remote phone number or email, data is RemoteID length.
         * (on Notify, call iPod_Call_GetRemoteID).
         */
        public static final int IAP_INFO_TYPE_CALL_REMOTEID = 0x22;
        /**
         * Caller's name on phone, data is DisplayName length.
         * (on Notify, call iPod_Call_GetDisplayName).
         */
        public static final int IAP_INFO_TYPE_CALL_DISPLAYNAME = 0x23;
        /**
         * Call satus, data is CALL_STATUS.
         */
        public static final int IAP_INFO_TYPE_CALL_STATUS = 0x24;
        /**
         * Call direction, data is CALL_DIRECTION.
         */
        public static final int IAP_INFO_TYPE_CALL_DIRECTION = 0x25;
        /**
         * CallUUID, data is Call UUID length. (on Notify, call iPod_Call_GetCallUUID).
         */
        public static final int IAP_INFO_TYPE_CALL_CALLUUID = 0x26;
        /**
         * Caller's label, data is Label length. (on Notify,call iPod_Call_GetLabel).
         */
        public static final int IAP_INFO_TYPE_CALL_LABEL = 0x27;
        /**
         * Service, such as telephony, facetimeAudio/Video, data is CALL_SERVICE.
         */
        public static final int IAP_INFO_TYPE_CALL_SERVICE = 0x28;
        /**
         * call of conference or not, data is TRUE or FALSE.
         */
        public static final int IAP_INFO_TYPE_CALL_ISCONFERENCED = 0x29;
        /**
         * Conference group number. data is uint8.
         */
        public static final int IAP_INFO_TYPE_CALL_CONFERENCEGROUP = 0x2A;
        /**
         * Disconnect reason, data is CALL_DISCONREASON.
         */
        public static final int IAP_INFO_TYPE_CALL_DISCONREASON = 0x2B;
        /**
         * Signal Strength, data is TELE_SIGNAL_STRENGTH.
         */
        public static final int IAP_INFO_TYPE_TELE_SIGNALSTRENGTH = 0x2C;


        /**
         * Apple BT connection update.
         */
        public static final int IPOD_INFO_TYPE_BT_CONNECTIONUPDATE      = 0x30;
        /**
         * Mute status, data is TRUE or FALSE
         */
        public static final int IAP_INFO_TYPE_TELE_MUTE_STATUS = 0x31;
        /**
         * Power Update, data is BatteryChargeLevel(0~100).
         */
        public static final int IPOD_INFO_TYPE_CHARGE_LEVEL = 0x44;
        /**
         * Apple want to start oob pairing.
         */
        public static final int IAP_INFO_TYPE_START_OOB_PAIRING = 0xE5;
        /**
         * Apple want to update oob pairing link key.
         */
        public static final int IAP_INFO_TYPE_UPDATE_OOB_PAIRING_LINKKEY = 0xE6;
        /**
         * Apple want to stop oob pairing.
         */
        public static final int IAP_INFO_TYPE_STOP_OOB_PAIRING = 0xE7;
        /**
         * Apple request wifi info of HeadUnit.
         */
        public static final int IAP_IPOD_INFO_TYPE_REQ_ACCWIFICONFIGINFO = 0xE8;
        /**
         * DeviceWirelessCarPlayStatus.
         */
        public static final int IAP_INFO_TYPE_DEVICE_WIRELESSCARPLAYSTATUS = 0xEA;
        /**
         * USB DeviceTransportIdentifierNotification.
         */
        public static final int IAP_INFO_TYPE_USB_DEVICE_TRANSPORTIDENTIFIER = 0xEB;
        /**
         * Bluetooth DeviceTransportIdentifierNotification.
         */
        public static final int IAP_INFO_TYPE_BLUETOOTH_DEVICE_TRANSPORTIDENTIFIER = 0xEC;
        /**
         * DeviceTimeUpdate notification.
         */
        public static final int IAP_INFO_TYPE_DEVICE_TIME_UPDATE = 0xED;

        /**
         * notify artwork acquisition completion. (only carplay)
         */
        public static final int IAP_INFO_TYPE_CARPLAY_ARTWORK_COMPLETE = 0xEE;

        /**
         * notify carplay call state updated. (only carplay)
         */
        public static final int IAP_INFO_TYPE_CARPLAY_CALL_STATE_UPDATED = 0xF1;

        /**
         * notify carplay recent list updated. (only carplay)
         */
        public static final int IAP_INFO_TYPE_CARPLAY_RECENT_LIST_UPDATED = 0xF2;

        /**
         * notify carplay favorite list updated. (only carplay)
         */
        public static final int IAP_INFO_TYPE_CARPLAY_FAVORITE_LIST_UPDATED = 0xF3;

        /**
         * notify wired carplay diconnect transport poll error. (only carplay)
         */
        public static final int IAP_INFO_TYPE_CARPLAY_TRANSPORT_POLL_ERROR = 0xF4;

        /**
         * notify carplay route guidance information. (only carplay)
         */
        public static final int IAP_INFO_TYPE_CARPLAY_ROUTE_GUIDANCE_INFO = 0xF5;
        /**
         * notify carplay route guidance maneuver information. (only carplay)
         */
        public static final int IAP_INFO_TYPE_CARPLAY_ROUTE_GUIDANCE_MANEUVER_INFO = 0xF6;
        /**
         * notify iap deinit block. (only carplay)
         */
        public static final int IAP_INFO_TYPE_CARPLAY_THREAD_EXIT_BLOCK = 0xF7;
        // ipod Authenticate notify
        public static final int IAP_INFO_TYPE_CONNECTED_FOR_IPOD = 0xF8;
        public static final int IAP_INFO_TYPE_NOWPLAY_PLAYBACK_LIST_UPDATE = 0xF9;
        /* notify CarPlay availability for wired CarPlay. (only carplay)*/
        public static final int IAP_INFO_TYPE_CARPLAY_AVAILABILITY_WIRED = 0x110;
        /* notify get UsbTransportIdentifier for wired CarPlay. (only carplay)*/
        public static final int IAP_INFO_TYPE_USB_TRANSPORT_IDENTIFIER = 0x111;
        /* notify CarPlay availability for wireless CarPlay. (only carplay)*/
        public static final int IAP_INFO_TYPE_CARPLAY_AVAILABILITY_WIRELESS = 0x112;
        /* notify get BTTransportIdentifier for wired CarPlay. (only carplay)*/
        public static final int IAP_INFO_TYPE_BT_TRANSPORT_IDENTIFIER = 0x113;
        /**
         * notify start vehicle data.
         */
        public static final int IAP_INFO_TYPE_START_VEHICLE_STATUS = 0xFB;
        /**
         * notify stop vehicle data.
         */
        public static final int IAP_INFO_TYPE_STOP_VEHICLE_STATUS = 0xFA;
    }

    /**
     * The type Ipod init status.
     */
    public static class IapInitStatus {
        /**
         * Iap init success.
         */
        public static final int IAP_INIT_OK = 0;
        /**
         * Iap init success.
         */
        public static final int IAP_INIT_UNINITIALISED = 1;
        /**
         * Iap init success.
         */
        public static final int IAP_INIT_DB_EMPTY = 2;
        /**
         * Iap init success.
         */
        public static final int IAP_INIT_FAILED = 3;
        /**
         * Iap init success.
         */
        public static final int IAP_INIT_UNSUPPORTED = 4;
    }

    /**
     * retrieveSelectDBRecords.
     *
     */
    public static class RetrieveSelectDbRecords {
        /**
         * Database record category index.
         */
        public int mRecIdx;

        /**
         * Database record as a UTF-8 charactor array.
         */
        public byte[] mSzRecInfo;

        /**
         * Database record persistentidentifier.
         */
        public long mPersistId;

        /**
         * Database record Album Track Index/Number.
         */
        public short mAlbumTrackIndex;

        /**
         * Set this object's fields, mainly used by jni.
         */
        protected void set(int arg1, byte[] arg2, long arg3, short arg4) {
            mRecIdx = arg1;
            mSzRecInfo = arg2;
            mPersistId = arg3;
            mAlbumTrackIndex = arg4;
        }
    }

    /**
     * Artwork type.
     */
    public enum IpodIapArtworkEnum {
        TYPE_UNKNOWN(0),
        TYPE_BITMAP(1),
        TYPE_JPEG(2);

        IpodIapArtworkEnum(int val) {
            mVal = val;
        }

        protected static IpodIapArtworkEnum valueOf(int value) {
            switch (value) {
                case NUM_1:
                    return TYPE_BITMAP;
                case NUM_2:
                    return TYPE_JPEG;
                default:
                    return TYPE_UNKNOWN;
            }
        }

        int mVal;
    }

    /**
     * IPod runtime exception class.
     */
    public static class IPodIapException extends Exception {
        /**
         * Identify the unknown ipod driver error.
         */
        protected static final int INTR_ER = 0x100;

        /**
         * Identify load ipod module error.
         */
        protected static final int LOAD_ER = 0x101;

        /**
         * Identify init ipod module error.
         */
        protected static final int INIT_ER = 0x102;

        private int mErrcode = INTR_ER;
        private static final String ERRCODE_TAG = "@ERRCODE=";
        private static final int ERRCODE_TAG_LEN = ERRCODE_TAG.length();
        private static final String ERRCODE_END_TAG = "@";

        public IPodIapException() {
            super();
        }

        public IPodIapException(String message) {
            super(message);
            mErrcode = parseErrCode(message);
        }

        public IPodIapException(String message, Throwable cause) {
            super(message, cause);
            mErrcode = parseErrCode(message);
        }

        public IPodIapException(Throwable cause) {
            super(cause);
            mErrcode = parseErrCode(cause.getMessage());
        }

        /**
         * Get the error code, include ipod driver error,
         * load ipod module error and init ipod module error.
         * Unknown ipod driver error is its initail value.
         * It could help for debug, when errors occur.
         */
        protected int getErrCode() {
            return mErrcode;
        }

        /**
         * Parse error code from string message which send from jni.
         */
        private static int parseErrCode(String message) {
            if (message == null) {
                return INTR_ER;
            }
            int idx = message.indexOf(ERRCODE_TAG);
            if (idx == -1) {
                return INTR_ER;
            }
            idx += ERRCODE_TAG_LEN;
            int idxe = message.indexOf(ERRCODE_END_TAG, idx);
            if (idxe == -1 || idxe == idx) {
                return INTR_ER;
            }
            String errCode = message.substring(idx, idxe);
            return Integer.parseInt(errCode);
        }
    }


}
