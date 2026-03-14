/**
 * @file    VehicleCfgManager.java
 * @brief   This class connects with VehicleConfigService to get vehicle configuration
 *          parameters.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author   Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.data.config;

import android.os.IBinder;

import com.mitsubishielectric.ahu.app.engmode.common.components.Util;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.app.engmode.data.EngModeServiceManager;
import com.mitsubishielectric.ahu.app.engmode.data.constant.EngModeServiceConstants;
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
     * Instance of IUtil class.
     */
    private Util mUtil = new Util();

    /**
     * @brief VehicleCfgManager default constructor
     */
    private VehicleCfgManager() {
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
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
            mLogerInstance.debug(EngModeLogIds
                            .ENG_MODE_VEHICLE_CONFIG_MANAGER_SET_VEHICLECONFIG_READER_BINDER_NULL_BINDER);
        }
        notifyBinderReceived();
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
            mLogerInstance.debug(EngModeLogIds
                    .ENG_MODE_VEHICLE_CONFIG_MANAGER_SET_VEHICLECONFIG_WRITER_BINDER_NULL_BINDER);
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
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_VEHICLE_CONFIG_MANAGER_GET_BYTE_KEY, key);
        int status = VehicleConfigManager.getInstance().getByte(key, value);
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_VEHICLE_CONFIG_MANAGER_GET_BYTE_STATUS, status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to get the SDAR proxi value passed on Vehicle line .
     * @param value : Instance of VCByte to store the config value.
     */
    public void getSdarProxiValue(VCByte value) {
        TraceLog.entryLog();
        VCString vcString = new VCString();
        String keyValue;
        int status = VehicleConfigManager.getInstance().getString(EngModeHmiConstants.VehicleProxy.VEHICLE_MODEL,
                vcString);
        String vehicleModel = vcString.value;
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_VEHICLE_CONFIG_MANAGER_SDAR_PROXY,
                " status " + status + " vehicleModel :" + vehicleModel);

        if (mUtil.isPnetArchSupport(vehicleModel)) {
            keyValue = EngModeServiceConstants.VehicleConfigProxy.PROXI_ME_SDARS_PRESENCE;
        } else {
            keyValue = EngModeServiceConstants.VehicleConfigProxy.PROXI_SDARS_PRESENCE;
        }
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_VEHICLE_CONFIG_MANAGER_GET_BYTE_KEY, keyValue);
        status = VehicleConfigManager.getInstance().getByte(keyValue, value);
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_VEHICLE_CONFIG_MANAGER_GET_BYTE_STATUS, status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the vehicle configuration parameter.
     * @param key : Vehicle Config Proxy Constant Parameter
     * @param value : Instance of VCByte to store the config value.
     * @return int : Error status.
     */
    @Override
    public int getString(String key, VCString value) {
        TraceLog.entryLog();
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_VEHICLE_CONFIG_MANAGER_GET_STRING_KEY, key);
        int status = VehicleConfigManager.getInstance().getString(key, value);
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_VEHICLE_CONFIG_MANAGER_GET_STRING_STATUS, status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to get the vehicle proxy data.
     * @param key : Vehicle Config Proxy Constant Parameter
     * @param value : Instance of VCByte to store the proxy value.
     * @return int : Error status.
     */
    @Override
    public int getByteArray(String key, byte[] value) {
        TraceLog.entryLog();
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_VEHICLE_CONFIG_MANAGER_GET_BYTE_ARRAY_KEY, key);
        int status = VehicleConfigManager.getInstance().getByteArray(key, value);
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_VEHICLE_CONFIG_MANAGER_GET_BYTE_ARRAY_STATUS, status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to set the vehicle proxy data.
     * @param key : Vehicle Config Proxy Constant Parameter
     * @param value : Instance of VCByte to set the config value.
     */
    @Override
    public void setByteArray(String key, byte[] value) {
        TraceLog.entryLog();
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_VEHICLE_CONFIG_MANAGER_SET_BYTE_ARRAY_KEY, key);
        int status = VehicleConfigManager.getInstance().setByteArray(key, value);
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_VEHICLE_CONFIG_MANAGER_SET_BYTE_ARRAY_STATUS, status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the vehicle configuration parameter.
     * @param key : Vehicle Config Proxy Constant Parameter
     * @param value : Instance of VCByte to store the config value.
     */
    @Override
    public void setByte(String key, byte value) {
        TraceLog.entryLog();
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_VEHICLE_CONFIG_MANAGER_SET_BYTE_KEY, key);
        int status = VehicleConfigManager.getInstance().setByte(key, value);
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_VEHICLE_CONFIG_MANAGER_SET_BYTE_STATUS, status);
        TraceLog.exitLog();
    }

    /**
     * @brief This class notifies other classes that Config binder is received
     */
    private void notifyBinderReceived() {
        TraceLog.entryLog();
        EngModeServiceManager.getInstance().onVehicleConfigServiceBinderReceived();
        TraceLog.exitLog();
    }

}