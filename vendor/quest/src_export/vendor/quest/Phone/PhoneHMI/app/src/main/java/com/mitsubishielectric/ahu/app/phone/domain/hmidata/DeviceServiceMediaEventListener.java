/**
 * @file        DeviceServiceMediaEventListener.java
 * @brief       This file contains the device Media service event listener implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sandhya V K
 */

package com.mitsubishielectric.ahu.app.phone.domain.hmidata;

import android.util.Log;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerMediaCallbacks;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;


/**
 * @brief Implementation for DeviceServiceMediaEventListener class.DeviceServiceEventHandler contains
 *          the implementations for listening the events from Service.
 */
public class DeviceServiceMediaEventListener extends IDeviceManagerMediaCallbacks.Stub  {

    /**
     * Variable to store object of DeviceServiceEventHandler
     */
    private final DeviceServiceEventHandler mDeviceServiceEventHandler;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogUtility;

    /**
     * @brief DeviceServiceMediaEventListener constructor
     * @param deviceServiceEventHandler : object of DeviceServiceEventHandler
     */
    DeviceServiceMediaEventListener(DeviceServiceEventHandler deviceServiceEventHandler) {
        mDeviceServiceEventHandler = deviceServiceEventHandler;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
    }

    /**
     * @brief Overridden method received when profile status changed.
     * @param deviceId : Contains the device id of the changed device
     * @param profileType : Contains the profile type.
     * @param profileStatus : Contains the profile status
     */
    @Override
    public void notifyProfileStatusChanged(String deviceId, int profileType, int profileStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " profileType : " + profileType
                + " deviceId : " + deviceId + "profileStatus : " + profileStatus);
        mLogUtility.info(PhoneHmiLogIds
                .DEVICE_SERVICE_MEDIA_EVENT_LISTENER_NOTIFY_PROFILE_STATUS_CHANGED_DEVICE_ID,
                  deviceId);
        mLogUtility.info(PhoneHmiLogIds
                .DEVICE_SERVICE_MEDIA_EVENT_LISTENER_NOTIFY_PROFILE_STATUS_CHANGED_PROFIL_TYPE,
                new Integer[] {profileType, profileStatus});
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        PhoneData phoneData = new PhoneData();
        phoneData.setProfileStatus(deviceId, profileType, profileStatus);
        hashMap.put(PhoneHmiConstants.KEY_PROFILE_CONNECTION_STATUS_CHANGED, phoneData);
        mDeviceServiceEventHandler.sendMessage(mDeviceServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_PROFILE_CONNECTION_STATUS_CHANGE, hashMap));
        TraceLog.exitLog();
    }
}