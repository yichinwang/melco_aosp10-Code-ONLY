/**
 * @file        ProjectionListener.java
 * @brief       This file contains the implementation of Projection events Listener.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sangeetha
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.projection;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IProjectionDeviceManagerCallbacks;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

public class ProjectionListener {

    /**
     * Member variable for keeping instance of ProjectionManager.
     */
    private ProjectionManager mProjectionManager;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable to store object of IProjectionDeviceManagerCallbacks stub
     */
    private IProjectionDeviceManagerCallbacks mProjectionListener
            = new IProjectionDeviceManagerCallbacks.Stub() {

                /**
                 * @brief Device manager notification for projection device status changed
                 * @param deviceData : projection device data
                 * @param connectionStatus : projection connection status
                 */
                @Override
                public void onProjectionDeviceStatusChanged(
                        DeviceData deviceData, int connectionStatus) throws RemoteException {
                    TraceLog.entryLog();
                    TraceLog.log(Log.INFO, TAG, "onProjectionDeviceUpdate status"
                            + connectionStatus);
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_LISTNR_DEV_STATUS, connectionStatus);
                    mProjectionManager.onProjectionDeviceUpdate(deviceData, connectionStatus);

                    TraceLog.exitLog();
                }

                /**
                 * @brief Device manager notification for projection device status changed
                 * @param addedDeviceData : added projection device data
                 * @param removedDeviceData : removed projection device data
                 */
                @Override
                public void onProjectionDeviceChanged(DeviceData addedDeviceData, DeviceData removedDeviceData) {
                    TraceLog.entryLog();
                    mProjectionManager.onProjectionDeviceChanged(addedDeviceData, removedDeviceData);
                    TraceLog.exitLog();

                }

            };

    /**
     * Constructor of ProjectionListener
     * @param  projectionManager : projectionManager instance
     */
    public ProjectionListener(ProjectionManager projectionManager) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        mProjectionManager = projectionManager;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get IProjectionDeviceManagerCallbacks object.
     * @return IProjectionDeviceManagerCallbacks : IProjectionDeviceManagerCallbacks object.
     */
    public IProjectionDeviceManagerCallbacks getProjectionListener() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mProjectionListener;
    }
}
