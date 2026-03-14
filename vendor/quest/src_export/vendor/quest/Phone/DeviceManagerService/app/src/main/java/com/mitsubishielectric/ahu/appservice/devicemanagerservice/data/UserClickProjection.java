/**
 * @file        UserClickProjection.java
 * @brief       Model class for keeping UserClickProjection details
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Alen John Abraham
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.util.Log;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Model class for keeping UserClickProjection details
 */
public final class UserClickProjection {

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);

    /**
     * DeviceData instance
     */
    private DeviceData mDeviceData;

    /**
     * variable to store profile type
     */
    private int mProfileType;

    /**
     * String for storing request type
     */
    private String mRequestType;

    /**
     * @brief Default constructor.
     * @param deviceData : DeviceData instance
     * @param profileType : profile type as integer
     * @param requestType : Wired/Wireless
     */
    public UserClickProjection(DeviceData deviceData, int profileType, String requestType) {
        TraceLog.entryLog();
        if (deviceData != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "deviceData = [" + deviceData.getConnectionManagerDevId()
                            + "], profileType = [" + profileType + "], requestType = [" + requestType + "]");
            sLogUtility.info(DeviceManagerServiceLogIds.USER_CLICKED_PROJECTION,
                    new Integer[]{deviceData.getConnectionManagerDevId(), profileType});
            sLogUtility.info(DeviceManagerServiceLogIds.USER_CLICKED_PROJECTION_TYPE, requestType);
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "deviceData is null");
        }
        this.mDeviceData = deviceData;
        this.mProfileType = profileType;
        this.mRequestType = requestType;
        TraceLog.exitLog();
    }

    /**
     * Private constructor.
     */
    private UserClickProjection() {
    }

    /**
     * @brief getter method to get device data
     * @return mDeviceData instance will be returned
     */
    public DeviceData getDeviceData() {
        return mDeviceData;
    }

    /**
     * @brief getter method to get profile type
     * @return profile type will be returned
     */
    public int getProfileType() {
        return mProfileType;
    }

    /**
     * @brief Getter method to get mCapabilities
     * @return mCapabilities will be returned.
     */
    public String getRequestType() {
        return mRequestType;
    }
}
