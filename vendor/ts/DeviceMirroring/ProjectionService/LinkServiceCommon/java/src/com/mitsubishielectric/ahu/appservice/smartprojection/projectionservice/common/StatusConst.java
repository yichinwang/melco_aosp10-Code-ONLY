///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    StatusConst.java
/// @brief   The status common const class.
/// @details The status common const class.
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-13
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-13                  bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common;

/**
 * The status common const class.
 */
public class StatusConst {

    /**
     * The status of switch Aoa mode.
     */
    public enum AoaStatus {
        /**
         * The init status.
         */
        AOA_STATUS_INIT,
        /**
         * Switching Aoa mode.
         */
        AOA_STATUS_SWITCHING,
        /**
         * Switch Aoa mode successful.
         */
        AOA_STATUS_SUCCESS,
        /**
         * Switch Aoa mode failed.
         */
        AOA_STATUS_FAIL,
        /**
         * Timeout when switch Aoa mode.
         */
        AOA_STATUS_TIMEOUT,
    }

    /**
     * Connect error code.
     */
    public enum ConnectErrorCode {
        /**
         * Invalid code.
         */
        INVALID_CODE,
        /**
         * Switch AOA timeout and usb is connect.
         */
        AOA_TIMEOUT_WITH_USB,
        /**
         * Switch AOA timeout and usb is not connect.
         */
        AOA_TIMEOUT_WITHOUT_USB,
        /**
         * Wire connect timeout.
         */
        WIRE_CONNECT_TIMEOUT,
        /**
         * USB detach.
         */
        USB_DETACH,
        /**
         * Release app.
         */
        RELEASE_APP,
        /**
         * System state change to sleep.
         */
        SYSTEM_STATE_CHANGE_SLEEP,
        /**
         * CMS call disConnect to disconnect device.
         */
        CMS_CALL_DISCONNECT,
        /**
         * onAppStop call disconnect.
         */
        ON_APP_STOP,
    }

}
