/**
 * @file VehicleCfgManager.java
 * @brief This class connects with VehicleConfigService to get vehicle configuration
 * parameters.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Ebin Joy
 */

package com.mitsubishielectric.ahu.appservice.rovfotaservice.data.config;

import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceConstants;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceLogId;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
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
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_SRV_FUNCTION_ID);
    }

    /**
     * @return VehicleCfgManager : Instance of VehicleCfgManager.
     * @brief Method to get static instance of VehicleCfgManager.
     */
    public static VehicleCfgManager getInstance() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return VEHICLE_CONFIG_MANAGER;
    }

    /**
     * @param readerBinder : VehicleConfigServiceReader binder
     * @brief Method to set binder of VehicleConfigService.
     */
    public void setVehicleConfigReaderBinder(IBinder readerBinder) {
        TraceLog.entryLog();
        if (readerBinder != null) {
            VehicleConfigManager.setReaderBinder(readerBinder);
        } else {
            mLogerInstance.debug(RovFotaServiceLogId
                    .ROVFOTA_SERVICE_CONFIG_MANAGER_SET_VEHICLECONFIG_READER_BINDER_NULL_BINDER);
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "Null binder received for "
                    + "VehicleConfigServiceReader");
        }
        TraceLog.exitLog();
    }

    /**
     * @param writerBinder : VehicleConfigServiceWriter binder
     * @brief Method to set binder of VehicleConfigService.
     */
    public void setVehicleConfigWriterBinder(IBinder writerBinder) {
        TraceLog.entryLog();
        if (writerBinder != null) {
            VehicleConfigManager.setWriterBinder(writerBinder);
        } else {
            mLogerInstance.debug(RovFotaServiceLogId
                    .ROVFOTA_SERVICE_CONFIG_MANAGER_SET_VEHICLECONFIG_WRITER_BINDER_NULL_BINDER);
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "Null binder received for "
                    + "VehicleConfigServiceWriter");
        }
        TraceLog.exitLog();
    }

    /**
     * @param key   : Vehicle Config Proxy Constant Parameter
     * @param value : Instance of VCByte to store the config value.
     * @return int : Error status.
     * @brief Method to get the vehicle configuration parameter.
     */
    @Override
    public int getByte(String key, VCByte value) {
        TraceLog.entryLog();
        int status = VehicleConfigManager.getInstance().getByte(key, value);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @param key   : Vehicle Config Proxy Constant Parameter
     * @param value : Instance of VCString to store the config value.
     * @return int : Error status.
     * @brief Method to get the vehicle configuration parameter.
     */
    @Override
    public int getString(String key, VCString value) {
        TraceLog.entryLog();
        int status = VehicleConfigManager.getInstance().getString(key, value);
        TraceLog.exitLog();
        return status;
    }
}