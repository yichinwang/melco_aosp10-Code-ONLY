/**
 * @file        VehicleCfgManager.java
 * @brief       This class connects with VehicleConfigService to get vehicle configuration
 *              parameters.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.data.config;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.os.IBinder;

import android.util.Log;

import com.mitsubishielectric.ahu.app.dealermode.common.components.Util;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeLogIds;
import com.mitsubishielectric.ahu.app.dealermode.data.DealerModeServiceManager;
import com.mitsubishielectric.ahu.app.dealermode.data.constant.DealerModeServiceConstants;
import com.mitsubishielectric.ahu.app.dealermode.data.constant.VehicleServiceConstants;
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
     * Instance of Cyclic Log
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
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.DEALER_MODE_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method to get static instance of VehicleCfgManager.
     * @return VehicleCfgManager : Instance of VehicleCfgManager.
     */
    public static VehicleCfgManager getInstance() {
        entryLog();
        exitLog();
        return VEHICLE_CONFIG_MANAGER;
    }

    /**
     * @brief Method to set binder of VehicleConfigService.
     * @param readerBinder : VehicleConfigServiceReader binder
     */
    public void setVehicleConfigBinder(IBinder readerBinder) {
        entryLog();
        if (readerBinder != null) {
            VehicleConfigManager.setReaderBinder(readerBinder);
        } else {
            mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_VEHICLE_CONFIG_I_BINDER_NULL);
        }
        notifyBinderReceived();
        exitLog();
    }

    /**
     * @brief Method to get the vehicle configuration parameter.
     * @param key : Vehicle Config Proxy Constant Parameter
     * @param value : Instance of VCString to store the config value.
     * @return int : Error status.
     */
    @Override
    public int getString(String key, VCString value) {
        entryLog();
        int  vehicleConfigErrorStatus = VehicleConfigManager.getInstance().getString(key, value);
        log(Log.INFO, VehicleServiceConstants.TAG, "VehicleConfigManager  Error Status"
                + vehicleConfigErrorStatus);
        mLogerInstance.info(DealerModeLogIds.DEALER_MODE_VEHICLE_CONFIG_ERROR_STATUS,
                vehicleConfigErrorStatus);
        exitLog();
        return vehicleConfigErrorStatus;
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
        int status = VehicleConfigManager.getInstance().getByteArray(key, value);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief This class notifies other classes that Config binder is received
     */
    private void notifyBinderReceived() {
        entryLog();
        /**
         * Member variable to hold the instance of DealerModeServiceManager.
         */
        DealerModeServiceManager dealerModeServiceManager = DealerModeServiceManager.getInstance();
        dealerModeServiceManager.onVehicleConfigServiceBinderReceived();
        exitLog();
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
        mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_VEHICLE_CONFIG_MANAGER_GET_BYTE_KEY, key);
        int status = VehicleConfigManager.getInstance().getByte(key, value);
        mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_VEHICLE_CONFIG_MANAGER_GET_BYTE_STATUS, status);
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
        int status = VehicleConfigManager.getInstance().getString(DealerModeHmiConstants.VehicleProxy.VEHICLE_MODEL,
                vcString);
        String vehicleModel = vcString.value;
        mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_VEHICLE_CONFIG_MANAGER_SDAR_PROXY,
                " status " + status + " vehicleModel :" + vehicleModel);

        if (mUtil.isPnetArchSupport(vehicleModel)) {
            keyValue = DealerModeServiceConstants.VehicleConfigProxy.PROXI_ME_SDARS_PRESENCE;
        } else {
            keyValue = DealerModeServiceConstants.VehicleConfigProxy.PROXI_SDARS_PRESENCE;
        }
        mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_VEHICLE_CONFIG_MANAGER_GET_BYTE_KEY, keyValue);
        status = VehicleConfigManager.getInstance().getByte(keyValue, value);
        mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_VEHICLE_CONFIG_MANAGER_GET_BYTE_STATUS, status);
        TraceLog.exitLog();
    }
}