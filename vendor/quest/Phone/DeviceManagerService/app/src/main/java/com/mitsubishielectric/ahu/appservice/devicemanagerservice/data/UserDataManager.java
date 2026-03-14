/**
 * @file        UserDataManager.java
 * @brief       This file handles DB updations.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Keerthy. S
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief This class is the gateway to DB access.
 * @author Keerthy. S
 * @version 1.0
 */
class UserDataManager {

    /**
     * Member to access DB.
     */
    private final UserDb mUserDb;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief Constructor creates the DB.
     *
     * @param context Context
     */
    public UserDataManager(Context context) {
        TraceLog.entryLog();
        mUserDb = UserDb.getInstance(context);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief Adds paired device name to the DB.
     *
     * @param deviceName device name to be added.
     */
    public void addDevice(String deviceName) {
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceName : " + deviceName);
        mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_DEVICE_ADD_DEVICE_NAME, deviceName,
                "deviceName : " + deviceName);
        mUserDb.insertDeviceName(deviceName);
    }

    /**
     * @brief Closes the DB when no longer required.
     *
     */
    public void closeDb() {
        mUserDb.close();
    }
}
