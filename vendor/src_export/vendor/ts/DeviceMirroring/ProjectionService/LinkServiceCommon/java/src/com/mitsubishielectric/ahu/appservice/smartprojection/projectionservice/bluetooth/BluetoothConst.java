///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    BluethConst.java
/// @brief   BluethConst.
/// @details The const of phone and profile status.
/// @version 1.0
/// @author  zhangshuo
/// @date    2018-06-13
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-13                  zhangshuo                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth;

public class BluetoothConst {
    public static String BT_HFP_PROFILE_STR = "hfp";
    public static String BT_A2DP_PROFILE_STR = "a2dp";

    /**
     * BT Phone Status.
     */
    public enum BtPhoneStatus {
        /**
         * BT Phone Active.
         */
        PHONE_STATUS_ACTIVE,
        /**
         * BT Phone idle.
         */
        PHONE_STATUS_IDLE,
    }

    /**
     * BT Profile Status.
     */
    public enum ProfileStatus {
        /**
         * BT Profile Connectes.
         */
        PROFILE_STATUS_CONNECTED,
        /**
         * BT Profile Disconnected.
         */
        PROFILE_STATUS_DISCONNECTED,
    }

}
