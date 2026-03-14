/**
 * @file        DeviceServiceVehicleEventListener.java
 * @brief       This file contains the device Vehicle service event listener implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sandhya V K
 */

package com.mitsubishielectric.ahu.app.phone.domain.hmidata;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerVehicleCallbacks;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;

/**
 * @brief Implementation for DeviceServiceVehicleEventListener class.DeviceServiceEventHandler contains
 *          the implementations for listening the events from Service.
 */
public class DeviceServiceVehicleEventListener extends IDeviceManagerVehicleCallbacks.Stub {

    /**
     * Variable to store object of DeviceServiceEventHandler
     */
    private final DeviceServiceEventHandler mDeviceServiceEventHandler;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogUtility;

    /**
     * @brief DeviceServiceVehicleEventListener constructor
     * @param deviceServiceEventHandler : object of DeviceServiceEventHandler
     */
    DeviceServiceVehicleEventListener(DeviceServiceEventHandler deviceServiceEventHandler) {
        mDeviceServiceEventHandler = deviceServiceEventHandler;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
    }

    /**
     * @param status : Contains the global DND status
     * @brief Overridden function called when global DND status is changed
     */
    @Override
    public void notifyGlobalDndStatusChanged(boolean status) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.DEVICE_SERVICE_EVENT_LSNR_NOTIFY_GLOBAL_DND_STATUS,
                "notifyGlobalDndStatusChanged : " + status);
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        PhoneData phoneData = new PhoneData();
        phoneData.setGlobalDndStatus(status);
        hashMap.put(PhoneHmiConstants.KEY_GLOBAL_DND_STATUS, phoneData);
        mDeviceServiceEventHandler.sendMessage(
                mDeviceServiceEventHandler.obtainMessage(PhoneHmiConstants.TYPE_GLOBAL_DND_STATUS,
                        hashMap));
        TraceLog.exitLog();
    }


    /**
     * @param status : DND status
     * @brief Method for notify ActivePhone DND status change
     */
    @Override
    public void notifyActivePhoneDndStatusChanged(boolean status) throws RemoteException {
        // Need to implement
    }


    /**
     * @brief Method for notifying MultiPhone support change
     * @param status : True if MultiPhone support enable otherwise false
     */
    @Override
    public void notifyMultiPhoneSupportChanged(boolean status) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.DEVICE_SERVICE_EVENT_LSNR_NOTIFY_MULTI_PHONE_STATUS,
                "notifyMultiPhoneSupportChanged : " + status);
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        PhoneData phoneData = new PhoneData();
        phoneData.setMultiPhoneSupportStatus(status);
        hashMap.put(PhoneHmiConstants.KEY_MULTI_PHONE_SUPPORT_STATUS, phoneData);
        mDeviceServiceEventHandler.sendMessage(
                mDeviceServiceEventHandler.obtainMessage(PhoneHmiConstants
                        .TYPE_MULTI_PHONE_SUPPORT_STATUS, hashMap));
        TraceLog.exitLog();
    }
}
