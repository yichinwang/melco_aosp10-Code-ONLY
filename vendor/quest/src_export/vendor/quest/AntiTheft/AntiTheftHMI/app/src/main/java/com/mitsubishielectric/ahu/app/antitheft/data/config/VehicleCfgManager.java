/**
 * @file      VehicleCfgManager.java
 * @brief     This class connects with VehicleConfigService to get vehicle configuration
 *            parameters.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Shilpy
 */

package com.mitsubishielectric.ahu.app.antitheft.data.config;

import android.os.IBinder;

import com.mitsubishielectric.ahu.app.antitheft.common.AntiTheftLogIds;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class connects with VehicleConfigService to get vehicle configuration parameters.
 */
public class VehicleCfgManager implements IVehicleCfgManager {

    /**
     * Member variable to hold the static instance of VehicleCfgManager.
     */
    private static final VehicleCfgManager VEHICLE_CONFIG_MANAGER = new VehicleCfgManager();

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * @brief VehicleCfgManager default constructor
     */
    private VehicleCfgManager() {
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ANTI_THEFT_HMI_ID);
    }

    /**
     * @brief Method to get static instance of VehicleCfgManager.
     * @return VehicleCfgManager : Instance of VehicleCfgManager.
     */
    public static VehicleCfgManager getInstance() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return VEHICLE_CONFIG_MANAGER;
    }

    /**
     * @brief Method to set binder of VehicleConfigService.
     * @param readerBinder : VehicleConfigServiceReader binder
     */
    public void setVehicleConfigReaderBinder(IBinder readerBinder) {
        TraceLog.entryLog();
        if (readerBinder != null) {
            VehicleConfigManager.setReaderBinder(readerBinder);
        } else {
            mLogerInstance.debug(AntiTheftLogIds
                    .ANTITHEFT_VEHICLE_CONFIG_MANAGER_SET_VEHICLECONFIG_READER_BINDER_NULL_BINDER);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to set binder of VehicleConfigService.
     * @param writerBinder : VehicleConfigServiceWriter binder
     */
    public void setVehicleConfigWriterBinder(IBinder writerBinder) {
        TraceLog.entryLog();
        if (writerBinder != null) {
            VehicleConfigManager.setWriterBinder(writerBinder);
        } else {
            mLogerInstance.debug(AntiTheftLogIds
                    .ANTITHEFT_VEHICLE_CONFIG_MANAGER_SET_VEHICLECONFIG_WRITER_BINDER_NULL_BINDER);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the vehicle configuration parameter.
     * @param key : Vehicle Config Proxy Constant Parameter
     * @param value : Instance of VCByte to store the config value.
     * @return int : Error status.
     */
    @Override
    public int getByte(String key, VCByte value) {
        TraceLog.entryLog();
        int status = VehicleConfigManager.getInstance().getByte(key, value);
        TraceLog.exitLog();
        return status;
    }

}