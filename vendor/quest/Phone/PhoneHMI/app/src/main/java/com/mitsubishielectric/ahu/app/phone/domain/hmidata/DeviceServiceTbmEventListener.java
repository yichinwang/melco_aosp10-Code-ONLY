/**
 * @file        DeviceServiceTbmEventListener.java
 * @brief       This file contains the device manager tbm call event listener implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Ajithkumar A V
 */

package com.mitsubishielectric.ahu.app.phone.domain.hmidata;

import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.ITbmDeviceManagerCallBacks;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;

/**
 * @brief  This class is used to handle TBM call status via Device manager service.
 */
public class DeviceServiceTbmEventListener extends ITbmDeviceManagerCallBacks.Stub {

    /**
     * Variable to store object of DeviceServiceEventHandler
     */
    private final DeviceServiceEventHandler mDeviceServiceEventHandler;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogUtility;

    /**
     * @brief DeviceServiceTbmEventListener constructor
     * @param deviceServiceEventHandler : object of DeviceServiceEventHandler
     */
    DeviceServiceTbmEventListener(DeviceServiceEventHandler deviceServiceEventHandler) {
        mDeviceServiceEventHandler = deviceServiceEventHandler;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method used for notifying tbm call state change.
     * @param eCallStatus : Represents the E call status.
     * @throws RemoteException : throws RemoteException
     */
    @Override
    public void notifyTbmCallStateChanged(int eCallStatus) throws RemoteException {
        mLogUtility.info(PhoneHmiLogIds
                        .DEVICE_SERVICE_TBM_CALL_STATUS_CHANGED, eCallStatus);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "notifyTbmCallStateChanged :: "
                + eCallStatus);
        HashMap<String, Integer> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_E_CALL_DATA, eCallStatus);
        mDeviceServiceEventHandler.sendMessage(mDeviceServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_DEVICE_MANAGER_TBM_CALL_STATUS, hashMap));
    }
}
