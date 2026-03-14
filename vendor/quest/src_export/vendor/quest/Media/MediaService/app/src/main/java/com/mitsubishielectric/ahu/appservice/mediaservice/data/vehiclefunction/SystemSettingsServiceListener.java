/**
 * @file        SystemSettingsServiceListener.java
 * @brief       This class handle the callbacks from SystemSettingService
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.vehiclefunction;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.util.Log;

import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;



/**
 * @brief SystemSettingsServiceListener class used to receive callbacks from SystemSettingService
 */
public class SystemSettingsServiceListener extends ISystemSettingServiceListener.Stub {

    /**
     * Member variable to keep the system settings service callback single listener.
     */
    private ISystemSettingServiceListener mListener;

    /**
     * @brief Default constructor
     */
    public SystemSettingsServiceListener() {
        //Empty constructor
    }

    /**
     * @brief Method to register callback listener
     */
    public void registerListener(ISystemSettingServiceListener listener) {
        TraceLog.entryLog();
        mListener = listener;
        TraceLog.exitLog();
    }

    /**
     * @brief Device manager notification for audio settings
     * @param kind  : settings kind
     * @param value : settings value
     */
    @Override
    public void notifyStatus(int kind, int value) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "kind:  " + kind + ", value : " + value);
        mListener.notifyStatus(kind, value);
        TraceLog.exitLog();
    }

    /**
     * @brief This interface used to create listener for SystemSettingsService callbacks .
     */
    public interface ISystemSettingServiceListener {
        void notifyStatus(int kind, int value);
    }
}
