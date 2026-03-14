///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    DeviceMirrorPhoneStatusListener.java
/// @brief   this listerner for projection phone status changed
///                 to notify HMI.
/// @details  this listerner for projection phone status changed
///                    to notify HMI.
/// @version 1.0
/// @author  Ming-Lv
/// @date    2019-07-25
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                       DESCRIPTION
/// 2019-07-25                     Ming-Lv                         Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.PhoneStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.MediaMetadata;

/**
 * this listerner for projection phone status changed to notify HMI.
 *
 */
public interface DeviceMirrorPhoneStatusListener {

    /**
     * Notification callback when phone state changes.
     *
     * @param status
     *            phone status: DeviceMirrorConst.PhoneStatus;
     */
    default void onPhoneStatusChanged(int status) {
        // TODO Auto-generated method stub
    }
    /**
     * Notification callback when phone state changes.
     *
     * @param callId
     *            1: the first call   2: the second call.
     * @param status
     *            phone status: DeviceMirrorConst.PhoneStatus;
     */

    default void onPhoneStatusChanged(int callId, int status) {
        // TODO Auto-generated method stub
    }

    /**
     * Notification callback phone's name.
     *
     * @param name
     *            phone's name
     */
    default void onNotifyPhoneName(String name) {
        // TODO Auto-generated method stub
    }

    /**
     * Notification callback phone's name.
     *
     * @param callId
     *            1: the first call   2: the second call.
     * @param name
     *            phone's name
     */
    default void onNotifyPhoneName(int callId, String name) {
        // TODO Auto-generated method stub
    }

    /**
     * Notify phone's number.
     *
     * @param num
     *            Notify phone's number.
     */
    default void onNotifyPhoneNumber(String num) {
        // TODO Auto-generated method stub
    }

    /**
     * Notify phone's number.
     *
     * @param callId
     *            1: the first call   2: the second call.
     * @param num
     *            Notify phone's number.
     */
    default void onNotifyPhoneNumber(int callId, String num) {
        // TODO Auto-generated method stub
    }

    /**
     * Notify call time.
     *
     * @param seconds
     *            call time.
     */
    default void onNotifyPhoneCallTime(long seconds) {
        // TODO Auto-generated method stub
    }

    /**
     * Notify call time.
     *
     * @param callId
     *            1: the first call   2: the second call.
     * @param seconds
     *            call time.
     */
    default void onNotifyPhoneCallTime(int callId, long seconds) {
        // TODO Auto-generated method stub
    }

    /**
     * Notify mute status.
     *
     * @param status
     *            mute status.
     */
    void onNotifyPhoneMuteStatus(int status);
}