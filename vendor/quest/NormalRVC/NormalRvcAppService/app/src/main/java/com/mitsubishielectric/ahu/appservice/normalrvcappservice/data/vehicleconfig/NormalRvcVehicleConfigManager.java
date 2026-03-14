/**
 * @file        NormalRvcVehicleConfigManager.java
 * @brief       This class interacts with vehicle configuration reader service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Revathy.
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.vehicleconfig;

import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.TAG;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_RUNTIME_EXCEPTION;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_CONNECT_TO_VEHICLE_CONFIG_BINDING_SUCCESS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_SERVICE_VEHICLE_CONFIG_MNGR_ILLEGAL_EXCEPTION;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_SERVICE_VEHICLE_CONFIG_MNGR_NOT_NULL;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_SERVICE_VEHICLE_CONFIG_MNGR_NULL;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_VEHICLE_CONFIG_MANAGER_GET_PNET_VEHICLE_MODEL;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_VEHICLE_CONFIG_MANAGER_GET_PNET_VEHICLE_MODEL_VCS_STRING_VALUE;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL_VCS_STRING_VALUE_AFTER;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL_VCS_STRING_VALUE_BEFORE;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL_YEAR;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL_YEAR_VCS_STRING_VALUE_AFTER;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL_YEAR_VCS_STRING_VALUE_BEFORE;

import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief This class interacts with vehicle configuration reader service.
 */
public class NormalRvcVehicleConfigManager {

    /**
     * Member variable to store static instance of NormalRvcVehicleConfigManager.
     */
    private static NormalRvcVehicleConfigManager sVehicleConfigManager = null;
    /**
     * Constant to denote vehicle line configuration proxi
     */
    private static final String PROXI_VEHICLE_LINE_CONFIGURATION = "PROXI_VEHICLE_LINE_CONFIGURATION";
    /**
     * Constant to denote vehicle model year configuration proxi
     */
    private static final String PROXI_MODEL_YEAR = "PROXI_MODEL_YEAR";
    /**
     * Constant to denote pnet vehicle line configuration proxi
     */
    private static final String PNET_PROXI_VEHICLE_LINE = "PNET_PROXI_VEHICLE_LINE";
    /**
     * Instance of LogUtility.
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RVC_SRV_FUNCTION_ID);

    /**
     * @brief Default constructor
     */
    private NormalRvcVehicleConfigManager() {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get instance of NormalRvcVehicleConfigManager class.
     * @return NormalRvcVehicleConfigManager : Instance of NormalRvcVehicleConfigManager class.
     */
    public static NormalRvcVehicleConfigManager getInstance() {
        TraceLog.entryLog();
        if (sVehicleConfigManager == null) {
            sVehicleConfigManager = new NormalRvcVehicleConfigManager();
        } else {
            TraceLog.log(Log.INFO, TAG, "sVehicleConfigManager is not null");
        }
        TraceLog.exitLog();
        return sVehicleConfigManager;
    }

    /**
     * @brief Connect to vehicle config manager
     */
    public void connectToVehicleConfigManager() {
        TraceLog.entryLog();
        IBinder vehicleConfigBinder = ExtSrvManager.getInstance().getService(Const.VEHICLE_CONFIG_READER_SERVICE);
        if (vehicleConfigBinder != null) {
            mLogUtility.info(NORMAL_RVC_SERVICE_VEHICLE_CONFIG_MNGR_NOT_NULL);
            try {
                com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager
                        .setReaderBinder(vehicleConfigBinder);
                mLogUtility.info(NORMAL_RVC_CONNECT_TO_VEHICLE_CONFIG_BINDING_SUCCESS);
                TraceLog.log(Log.INFO, TAG, "Connected to vehicleConfigManager");
            } catch (IllegalStateException exception) {
                mLogUtility.warn(NORMAL_RVC_SERVICE_VEHICLE_CONFIG_MNGR_ILLEGAL_EXCEPTION);
                TraceLog.exceptionLog("connectToVehicleConfigManager IllegalStateException", exception);
            } catch (RuntimeException exception) {
                mLogUtility.warn(NORMAL_RVC_APP_SERVICE_RUNTIME_EXCEPTION);
                TraceLog.exceptionLog("connectToVehicleConfigManager RuntimeException", exception);
            }
        } else {
            mLogUtility.info(NORMAL_RVC_SERVICE_VEHICLE_CONFIG_MNGR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is called to get vehicle model.
     * @return int : Returns vehicle model
     */
    public int getVehicleModel() {
        TraceLog.entryLog();
        int vehicleModel = NormalRvcAppServiceConstants.INVALID_VEHICLE_CONFIGURATION;
        VCByte vcByte = new VCByte();
        VehicleConfigManager vehicleConfigManager = VehicleConfigManager.getInstance();
        if (vehicleConfigManager != null) {
            mLogUtility.info(NORMAL_RVC_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL_VCS_STRING_VALUE_BEFORE, vcByte.value);
            TraceLog.log(Log.INFO, TAG, "VCS Byte value (before) : " + vcByte.value);
            vehicleConfigManager.getByte(PROXI_VEHICLE_LINE_CONFIGURATION, vcByte);
            mLogUtility.info(NORMAL_RVC_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL_VCS_STRING_VALUE_AFTER, vcByte.value);
            TraceLog.log(Log.INFO, TAG, "VCS Byte value (after): " + vcByte.value);
            vehicleModel = vcByte.value;
        } else {
            TraceLog.log(Log.INFO, TAG, "vehicleConfigManager is null");
        }
        mLogUtility.info(NORMAL_RVC_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL, vehicleModel);
        TraceLog.log(Log.INFO, TAG, "vehicleModel: " + vehicleModel);
        TraceLog.exitLog();
        return vehicleModel;
    }

    /**
     * @brief Method is called to get vehicle model year.
     * @return int : Returns vehicle model year
     */
    public int getVehicleModelYear() {
        TraceLog.entryLog();
        int vehicleModelYear = NormalRvcAppServiceConstants.INVALID_VEHICLE_MODEL_YEAR;
        VCByte vcByte = new VCByte();
        VehicleConfigManager vehicleConfigManager = VehicleConfigManager.getInstance();
        if (vehicleConfigManager != null) {
            mLogUtility.info(NORMAL_RVC_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL_YEAR_VCS_STRING_VALUE_BEFORE,
                    vcByte.value);
            TraceLog.log(Log.INFO, TAG, "VCS Byte value (before) : " + vcByte.value);
            vehicleConfigManager.getByte(PROXI_MODEL_YEAR, vcByte);
            mLogUtility.info(NORMAL_RVC_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL_YEAR_VCS_STRING_VALUE_AFTER,
                    vcByte.value);
            TraceLog.log(Log.INFO, TAG, "VCS Byte value (after): " + vcByte.value);
            vehicleModelYear = vcByte.value;
        } else {
            TraceLog.log(Log.INFO, TAG, "vehicleConfigManager is null");
        }
        mLogUtility.info(NORMAL_RVC_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL_YEAR, vehicleModelYear);
        TraceLog.log(Log.INFO, TAG, "vehicleModelYear: " + vehicleModelYear);
        TraceLog.exitLog();
        return vehicleModelYear;
    }

    /**
     * @brief Method is called to get pNet vehicle mode for Gen3 vehicle line configuration
     * @return int : Returns pNet vehicle model
     */
    public int getPnetVehicleModel() {
        TraceLog.entryLog();
        int pNetVehicleModel = NormalRvcAppServiceConstants.INVALID_VEHICLE_CONFIGURATION;
        VCByte vcByte = new VCByte();
        VehicleConfigManager vehicleConfigManager = VehicleConfigManager.getInstance();
        if (vehicleConfigManager != null) {
            mLogUtility.info(NORMAL_RVC_VEHICLE_CONFIG_MANAGER_GET_PNET_VEHICLE_MODEL_VCS_STRING_VALUE,
                    "before" + vcByte.value);
            TraceLog.log(Log.INFO, TAG, "VCS Byte value (before) : " + vcByte.value);
            vehicleConfigManager.getByte(PNET_PROXI_VEHICLE_LINE, vcByte);
            mLogUtility.info(NORMAL_RVC_VEHICLE_CONFIG_MANAGER_GET_PNET_VEHICLE_MODEL_VCS_STRING_VALUE,
                    "after" + vcByte.value);
            TraceLog.log(Log.INFO, TAG, "VCS Byte value (after): " + vcByte.value);
            pNetVehicleModel = vcByte.value;
        } else {
            TraceLog.log(Log.INFO, TAG, "vehicleConfigManager is null");
        }
        mLogUtility.info(NORMAL_RVC_VEHICLE_CONFIG_MANAGER_GET_PNET_VEHICLE_MODEL, pNetVehicleModel);
        TraceLog.log(Log.INFO, TAG, "pNetVehicleModel: " + pNetVehicleModel);
        TraceLog.exitLog();
        return pNetVehicleModel;
    }
}