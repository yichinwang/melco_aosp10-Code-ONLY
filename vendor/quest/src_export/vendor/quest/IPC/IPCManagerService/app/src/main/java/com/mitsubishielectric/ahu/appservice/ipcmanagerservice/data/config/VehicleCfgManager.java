/**
 * @file VehicleCfgManager.java
 * @brief This class connects with VehicleConfigService to get vehicle configuration
 *        parameters.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.config;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation.NavigationManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.TelematicInfoMessageManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief This class connects with VehicleConfigService to get vehicle configuration parameters.
 */
public class VehicleCfgManager {

    /**
     * Member variable to hold the static instance of VehicleCfgManager.
     */
    private static VehicleCfgManager sVehicleCfgManager;

    /**
     * Instance of logdog initialization.
     */
    private LogUtility mLogUtility;

    /**
     * @brief VehicleCfgManager default constructor
     */
    private VehicleCfgManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.IPC_MGR_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to get static instance of VehicleCfgManager.
     * @return VehicleCfgManager : Instance of VehicleCfgManager.
     */
    public static VehicleCfgManager getInstance() {
        synchronized (VehicleCfgManager.class) {
            if (sVehicleCfgManager == null) {
                sVehicleCfgManager = new VehicleCfgManager();
            }
        }
        return sVehicleCfgManager;
    }

    /**
     * @brief Method to set binder of VehicleConfigService.
     * @param readerBinder : VehicleConfigServiceReader binder
     */
    public void setVehicleConfigBinder(IBinder readerBinder) {
        entryLog();
        if (readerBinder != null) {
            VehicleConfigManager.setReaderBinder(readerBinder);
            notifyBinderReceived();
        } else {
            mLogUtility.warn(IpcServiceManagerConstants.CONFIG_SERVICE_CONNECTION_FAILED,
                    "Null binder received for VehicleConfigServiceReader");
        }
        exitLog();
    }

    /**
     * @brief Method to get the vehicle configuration parameter.
     * @param key : Vehicle Config Proxy Constant Parameter
     * @param value : Instance of VCByte to store the config value.
     * @return int : Error status.
     */
    public int getByte(String key, VCByte value) {
        entryLog();
        int status = VehicleConfigManager.getInstance().getByte(key, value);
        mLogUtility.debug(IpcServiceManagerConstants.CONFIG_SERVICE_RESPONSE_DATA, status);
        exitLog();
        return status;
    }

    /**
     * @brief Method to get the vehicle configuration parameter.
     * @param key : Vehicle Config Proxy Constant Parameter
     * @param value : Instance of VCByte to store the config value.
     * @return int : Error status.
     */
    public int getString(String key, VCString value) {
        entryLog();
        int status = VehicleConfigManager.getInstance().getString(key, value);
        exitLog();
        return status;
    }


    /**
     * @brief This class notifies other classes that Config binder is received
     */
    private void notifyBinderReceived() {
        entryLog();
        Util.getInstance().vehicleConfigServiceBinderReceived();
        NavigationManager.getInstance().vehicleConfigServiceBinderReceived();
        TelematicInfoMessageManager.getInstance().vehicleConfigServiceBinderReceived();
        exitLog();
    }

}