///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    LinkConst.java
/// @brief   The  common const class
/// @details The  common const class for LinkMode,LinkStatus,LinkDeviceEvent.
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-07
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-07                  bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.common;

/**
 * Device link status definition.
 */
public class DeviceMirrorConst {

    public static final String SMART_PROJECTION_SERVICE_NAME =
            "com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.LinkService";
    public static final String IPOD_SERVICE_NAME =
            "com.mitsubishielectric.ahu.appservice.smartprojection.ipod.service.IpodIapService";

    /**
     * These constants for starting 'ShowProjection' application.
     */
    public static final String APPLICATION_PACKAGE_NAME = "com.mitsubishielectric.ahu.appservice.showprojection";
    public static final String APPLICATION_CLASS_NAME =
            "com.mitsubishielectric.ahu.appservice.showprojection.DisplayActivity";
    // public static final String APPLICATION_CL_CLASS_NAME =
    //         "com.mitsubishielectric.ahu.appservice.showprojection.CarLifeDisplayActivity";
    public static final String SCREEN_KEY_NAME = "type";
    public static final String DEFAULT_SCREEN_NAME = "";
    public static final int DEFAULT_LINK_MODE = -1;
    public static final int DEFAULT_LINK_STATUS = -1;
    /**
     * Send the broadcast when Smartprojection restarts, let other people re-register.
     */
    public static final String SMART_PROJECTION_RESTART_ACTION = "com.mitsubishielectric.ahu.appservice.smartprojection."
            + "SMART_PROJECTION_RESTART_ACTION";
    /**
     * Send the broadcast when ipod service restarts, let other people re-register.
     */
    public static final String IPOD_SERVICE_RESTART_ACTION = "com.mitsubishielectric.ahu.appservice.smartprojection."
            + "IPOD_SERVICE_RESTART_ACTION";
    /**
     * Service name.
     */
    public static final String SERVICE_NAME = "SmartProjectionService";

    public static final String DEBUG_CONNECT_TYPE = "debug.connect.type";
    public static final String INVALID_MODE = "Invalid";
    public static final String CARPLAY_MODE = "CarPlay";
    public static final String ANDROIDAUTO_MODE = "AndroidAuto";
    public static final String CARLIFE_MODE = "Carlife";

    //  add for mark if need show launch page screen CACAQ-14227
    public static final String DEBUG_LAUNCH_PAGE_STATUS = "debug.carlife.launchpage.display";
    public static final String LAUNCH_PAGE_SHOW = "Show";
    public static final String LAUNCH_PAGE_HIDE = "Hide";

    /**
     * other failed case.
     */
    public static final int RESULT_OTHER_FAILED = -1;

    /**
     * Smart projction is connected, request focus success.
     */
    public static final int RESULT_PROJECTION_CONNECTED_REQUEST_FOCUS_SUCCESS = 0;

    /**
     * Smart projction is connected, request focus failed.
     */
    public static final int RESULT_PROJECTION_CONNECTED_REQUEST_FOCUS_FAILED = 1;

    /**
     * Smart projction is not connected, request focus success.
     */
    public static final int RESULT_PROJECTION_NOT_CONNECTED_REQUEST_FOCUS_SUCCESS = 2;

    /**
     * Smart projction is not connected, request focus failed.
     */
    public static final int RESULT_PROJECTION_NOT_CONNECTED_REQUEST_FOCUS_FAILED = 3;

    /**
     * HU reqeust start connect wireless AA
     */
    public static final int HU_REQUEST_CONNECT_WIRELESSAA = 0;

    /**
     * MD reqeust start connect wireless AA.
     */
    public static final int MD_REQUEST_CONNECT_WIRELESSAA = 1;

    /**
     * Mode of Device usb mode.
     */
    public enum DeviceUsbMode {
        /**
         * Device is not connected.
         */
        DEVICE_USB_MODE_NULL(0),
        /**
         * host general mode.
         */
        HOST_GENERAL(1),
        /**
         * aoap switch mode.
         */
        AOAP_SWITCH(2),
        /**
         * vbus reset mode.
         */
        VBUS_RESET(3),
        /**
         * peripheral mode.
         */
        PERIPHERAL(4),
        /**
         * peripheral CarPlay mode.
         */
        PERIPHERAL_CARPLAY(5),
        /**
         * peripheral CarLife mode.
         */
        PERIPHERAL_CARLIFE(6),
        /**
         * aoap CarLife mode.
         */
        AOAP_CARLIFE(7);

        private int mVal = -1;

        DeviceUsbMode(int val) {
            mVal = val;
        }

        public int toNumber() {
            return mVal;
        }
    }

    /**
     * Mode of Device link.
     */
    public enum DeviceMirrorMode {
        /**
         * Device is not connected.
         */
        DEVICE_MIRROR_MODE_NULL(0),
        /**
         * Link in ipod mode.
         */
        DEVICE_MIRROR_MODE_IPOD(1),
        /**
         * Link in carplay mode.
         */
        DEVICE_MIRROR_MODE_CARPLAY(2),
        /**
         * Link in android-auto mode.
         */
        DEVICE_MIRROR_MODE_ANDROIDAUTO(4),
        /**
         * Link in CarLife mode.
         */
        DEVICE_MIRROR_MODE_CARLIFE(8);

        private int mVal = -1;

        DeviceMirrorMode(int val) {
            mVal = val;
        }

        public int toNumber() {
            return mVal;
        }
    }

    /**
     * device link status.
     */
    public enum DeviceMirrorStatus {
        /**
         * device initialization.
         */
        LINK_STATUS_INIT,
        /**
         * device available.
         */
        LINK_STATUS_AVAILABLE,
        /**
         * device activating.
         */
        LINK_STATUS_ACTIVATING,
        /**
         * device activated.
         */
        LINK_STATUS_ACTIVATED,
        /**
         * device deactivating.
         */
        LINK_STATUS_DEACTIVATING,
        /**
         * device deactivated.
         */
        LINK_STATUS_DEACTIVATED,
        /**
         * device failed.
         */
        LINK_STATUS_CONNECT_FAILED,
        /**
         * device has video data.
         */
        LINK_STATUS_SHOW_VIDEO,
        /**
         * for aap.
         */
        LINK_STATUS_AAP_FRX,
        /**
         * for aap.
         */
        LINK_STATUS_AAP_USERSWITCH,
        /**
         * device error.
         */
        LINK_STATUS_CONNECT_ERROR,
    }

    /**
     * Link Failed id.
     */
    public enum LinkErrorCode {
        /**
         * No error code.
         */
        NO_ERROR_CODE,
        /**
         * Aap onUnrecoverableError.
         */
        ERROR_UNRECOVERABLE_ERROR,
        /**
         * Aap Video data timeout.
         */
        ERROR_VIDEO_DATA_TIMEOUT,
        /**
         * Aap md user select disconnect.
         */
        ERROR_USER_SELECT_DISCONNECT,
        /**
         * Aap check clock time.
         */
        ERROR_AUTHENTICATION_FAILURE_CERT_NOT_YET_VALID,
        /**
         * Aap wifi start error.
         */
        ERROR_WIFI_START_FAILED,
        /**
         * Aap wifi connect status error.
         */
        ERROR_WIFI_CONNECT_STATUS,
        /**
         * Aap wifi disconnect.
         */
        ERROR_WIFI_DISCONNECT,
        /**
         * Aap Ping time out .
         */
        ERROR_PING_TIMEOUT,
        /**
         * Aap Tcp Connection Failure.
         */
        ERROR_TCP_CONNECTION_FAILURE,
        /**
         * Cp bt IapAuth Failure.
         */
        ERROR_BT_IAP2_AUTH,
        /**
         * Cp wifi IapAuth Failure.
         */
        ERROR_WIFI_IAP2_AUTH,
        /**
         * Cp usb IapAuth Failure.
         */
        ERROR_USB_IAP2_AUTH,
        /**
         * Cp Session Failure.
         */
        ERROR_SESSION_FAILURE,
        /**
         * Cl error
         * No CarLife app install or No permission run CarLife app on MD Failure.
         */
        ERROR_LAUNCH_CARLIFE_APP_FAILURE,
        /**
         * Cl error
         * Android version lower than 5.
         */
        PROTOCOL_NEGOTIATION_LOWER_THAN_ANDROID_5,
    }

    /**
     * link device event.
     */
    public enum LinkDeviceEvent {
        /**
         * device available.
         */
        PROJECTION_EVENT_DEVICE_AVAILABLE,

        /**
         * device lost.
         */
        PROJECTION_EVENT_DEVICE_LOST,
    }

    /**
     * The type of connection ,wire and wireless.
     */
    public enum DeviceMirrorType {

        /**
         * Device is not connected.
         */
        DEVICE_MIRROR_TYPE_NULL,
        /**
         * The type of wire link.
         */
        DEVICE_MIRROR_TYPE_WIRE,
        /**
         * The type of wireless link.
         */
        DEVICE_MIRROR_TYPE_WIRELESS,
    }

    /**
     * The way of show video of CarPlay.
     */
    public enum ShowMode {
        /**
         * Home.
         */
        SHOW_MODE_HOME,
        /**
         * Media.
         */
        SHOW_MODE_MEDIA,
        /**
         * Phone.
         */
        SHOW_MODE_PHONE,
        /**
         * VR.
         */
        SHOW_MODE_VR,

    }

    /**
     * Video focus Request.
     */
    public enum VideoFocusRequest {
        /**
         * Request showing projection video.
         */
        VIDEOFOCUS_REQUEST_PROJECTED,
        /**
         * Request hiding native video.
         */
        VIDEOFOCUS_REQUEST_NATIVE,
        /**
         * Request to show AA in 480P.
         */
        VIDEOFOCUS_REQUEST_AA_480P,
        /**
         * Request to show AA in 720P.
         */
        VIDEOFOCUS_REQUEST_AA_720P,
        /**
         * Request hiding native video for cp.
         */
        VIDEOFOCUS_REQUEST_NATIVE_FOR_CP,
        /**
         * On HU received video data from phone.
         */
        VIDEOFOCUS_REQUEST_VIDEO_DATA,
        /**
         * Request to show AA in 1080P.
         */
        VIDEOFOCUS_REQUEST_AA_1080P,
    }

    /**
     * Show Hmi request mode.
     */
    public enum HmiLastMode {
        /**
         * mode type : default.
         */
        MIRROR_DEFAULT,
        /**
         * mode type : home.
         */
        MIRROR_HOME,
        /**
         * mode type : navi.
         */
        MIRROR_NAVI,
        /**
         * mode type : media.
         */
        MIRROR_MEDIA,
        /**
         * mode type : phone.
         */
        MIRROR_PHONE
    }

    /**
     * Connection mode.
     */
    public enum ConnMode {
        /**
         * Connection mode of default.
         */
        MODE_DEFAULT_CONN,
        /**
         * Connection mode of auto connect.
         */
        MODE_AUTO_CONN
    }

    /**
     * SmartProjeciton Music mode status.
     */
    public enum MusicStatus {
        /**
         * Music mode not start.
         */
        MUSIC_STATUS_NOT_START,
        /**
         * Music mode is playing.
         */
        MUSIC_STATUS_PLAYING,
        /**
         * Music mode is paused.
         */
        MUSIC_STATUS_PAUSED
    }

    /**
     * Phone status.
     */
    public enum PhoneStatus {
        /**
         * Phone status ready.
         */
        PHONE_READY(18),
        /**
         * Phone status disconnected.
         */
        PHONE_DISCONNECTED(19),
        /**
         * Phone status incoming call.
         */
        INCOMING_CALL(20),
        /**
         * Phone status outgoing call.
         */
        OUTGOING_CALL(21),
        /**
         * Phone status actived.
         */
        CALL_ACTIVED(22),
        /**
         * Phone status call held.
         */
        CALL_HELD(23),
        /**
         * Phone status call end.
         */
        CALL_ENDED(24);

        private int mVal = -1;

        PhoneStatus(int val) {
            mVal = val;
        }

        public int toNumber() {
            return mVal;
        }
    }

}
