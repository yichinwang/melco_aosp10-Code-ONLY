package com.mitsubishielectric.ahu.appservice.tbmfotaservice.data.config;

import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.TbmFotaServiceLogId;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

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
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.FOTA_TBM_SRV_FUNCTION_ID);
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
            mLogerInstance.debug(TbmFotaServiceLogId
                    .TBMFOTA_SERVICE_VEHICLE_CONFIG_MANAGER_READER_NULL);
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
            mLogerInstance.debug(TbmFotaServiceLogId
                    .TBMFOTA_SERVICE_VEHICLE_CONFIG_MANAGER_WRITER_NULL);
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
