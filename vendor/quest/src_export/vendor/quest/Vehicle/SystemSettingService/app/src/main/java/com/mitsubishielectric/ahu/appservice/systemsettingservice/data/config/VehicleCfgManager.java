/**
 * @file VehicleCfgManager.java
 * @brief This class connects with VehicleConfigService to get vehicle configuration
 * parameters.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Susmita
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.config;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceLogId;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.SystemSettingManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;




/**
 * @brief This class connects with VehicleConfigService to get vehicle configuration parameters.
 */
public class VehicleCfgManager implements IVehicleCfgManager {

    /**
     * Member variable to hold the static instance of VehicleCfgManager.
     */
    private static final VehicleCfgManager VEHICLE_CONFIG_MANAGER = new VehicleCfgManager();

    /**
     * Member to hold the listeners of IVehiclePwrServiceListener.
     */
    private ArrayList<IVehicleCfgServiceListener> mVehicleCfgServiceListener = new ArrayList<>();

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of Util
     */
    private Util mUtil = new Util();

    /**
     * @brief VehicleCfgManager default constructor
     */
    private VehicleCfgManager() {

        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
    }

    /**
     * @return VehicleCfgManager : Instance of VehicleCfgManager.
     * @brief Method to get static instance of VehicleCfgManager.
     */
    public static VehicleCfgManager getInstance() {
        entryLog();
        exitLog();
        return VEHICLE_CONFIG_MANAGER;
    }

    /**
     * @param readerBinder : VehicleConfigServiceReader binder
     * @brief Method to set binder of VehicleConfigService.
     */
    public void setVehicleConfigBinder(IBinder readerBinder) {
        entryLog();
        if (readerBinder != null) {
            VehicleConfigManager.setReaderBinder(readerBinder);
            getConfigValue();
        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId.VEHICLE_CONFIG_SERVICE_BINDER_READER_NULL);

        }
        notifyBinderReceived();
        exitLog();
    }

    /**
     * @param key   : Vehicle Config Proxy Constant Parameter
     * @param value : Instance of VCByte to store the config value.
     * @return int : Error status.
     * @brief Method to get the vehicle configuration parameter.
     */
    @Override
    public int getByte(String key, VCByte value) {
        entryLog();
        int status = VehicleConfigManager.getInstance().getByte(key, value);
        log("VehicleConfigManager  Error Status" + status);
        mLoggerInstance.info(SystemSettingServiceLogId.VEHICLE_CONFIG_MANAGER_ERROR_STATUS, status);
        exitLog();
        return status;
    }

    @Override
    public void subscribeCfgListener(IVehicleCfgServiceListener vehicleCfgServiceListener) {
        entryLog();
        if (vehicleCfgServiceListener != null) {
            mVehicleCfgServiceListener.add(vehicleCfgServiceListener);
        } else {
            log("Null vehicleCfgServiceListener is received");

            mLoggerInstance.debug(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_NULL);
        }
        exitLog();
    }

    /**
     * @brief This class notifies other classes that Config binder is received
     */
    private void notifyBinderReceived() {
        entryLog();

        SystemSettingManager sysManager = SystemSettingManager.getInstance();
        sysManager.onVehicleConfigServiceBinderReceived();
        exitLog();
    }

    /**
     * @brief Method to get all config values
     */
    private void getConfigValue() {
        entryLog();
        int canArchitecture = getCanArchitecture();

        VCString vehicleModelValue = new VCString();
        getString(SystemSettingServiceConstant.VehicleProxy.VEHICLE_MODEL,
                vehicleModelValue);

        notifyValue(SystemSettingServiceConstant.VehicleProxy.VEHICLE_MODEL,
                vehicleModelValue.value);

        switch (vehicleModelValue.value) {
            case VsmServiceInterfaceConstants.VehicleModelString.TORO:
                notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL,
                        VsmServiceInterfaceConstants.VehicleModel.TORO);
                break;
            case VsmServiceInterfaceConstants.VehicleModelString.STRADA:
                notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL,
                        VsmServiceInterfaceConstants.VehicleModel.STRADA);
                break;
            case VsmServiceInterfaceConstants.VehicleModelString.BEV:
                notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL,
                        VsmServiceInterfaceConstants.VehicleModel.BEV);
                break;
            case VsmServiceInterfaceConstants.VehicleModelString.G_CHEROKEE:
                notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL,
                        VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE);
                break;
            case VsmServiceInterfaceConstants.VehicleModelString.COMPASS:
                notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL,
                        VsmServiceInterfaceConstants.VehicleModel.COMPASS);
                break;
            case VsmServiceInterfaceConstants.VehicleModelString.TORO_MCA:
                notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL,
                        VsmServiceInterfaceConstants.VehicleModel.TORO_MCA);
                break;
            case VsmServiceInterfaceConstants.VehicleModelString.RENEGADE:
                notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL,
                        VsmServiceInterfaceConstants.VehicleModel.RENEGADE);
                break;
            case VsmServiceInterfaceConstants.VehicleModelString.DUCATO:
                notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL,
                        VsmServiceInterfaceConstants.VehicleModel.DUCATO);
                break;
            case VsmServiceInterfaceConstants.VehicleModelString.TIPO:
                notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL,
                        VsmServiceInterfaceConstants.VehicleModel.TIPO);
                break;
            case VsmServiceInterfaceConstants.VehicleModelString.B_UV:
                notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL,
                        VsmServiceInterfaceConstants.VehicleModel.B_UV);
                break;
            case VsmServiceInterfaceConstants.VehicleModelString.FASTBACK:
                notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL,
                        VsmServiceInterfaceConstants.VehicleModel.FASTBACK);
                break;
            case VsmServiceInterfaceConstants.VehicleModelString.D_UV:
                notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL,
                        VsmServiceInterfaceConstants.VehicleModel.D_UV);
                break;
            case VsmServiceInterfaceConstants.VehicleModelString.PROMASTER:
                notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL,
                        VsmServiceInterfaceConstants.VehicleModel.PROMASTER);
                break;

            case VsmServiceInterfaceConstants.VehicleModelString.DT:
                notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL,
                        VsmServiceInterfaceConstants.VehicleModel.DT);
                break;
            case VsmServiceInterfaceConstants.VehicleModelString.DS:
                notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL,
                        VsmServiceInterfaceConstants.VehicleModel.DS);
                break;
            case VsmServiceInterfaceConstants.VehicleModelString.HDCC:
                notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL,
                        VsmServiceInterfaceConstants.VehicleModel.HDCC);
                break;
            case VsmServiceInterfaceConstants.VehicleModelString.RU:
                notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL,
                        VsmServiceInterfaceConstants.VehicleModel.RU);
                break;
            default:
                mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_INVALID_VEHICLE_MODEL,
                        vehicleModelValue.value);
        }
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_PROXI_VEHICLE_MODEL,
                vehicleModelValue.value);

        VCByte modelYear = new VCByte();
        if (new Util().isPNetArchitecture()) {
            getByte(SystemSettingServiceConstant.Proxy
                    .PNET_PROXI_MODEL_YEAR, modelYear);
        } else {
            getByte(SystemSettingServiceConstant.Proxy
                    .MODEL_YEAR, modelYear);
        }
        notifyValue(VsmServiceInterfaceConstants.Kind
                .PROXI_MODEL_YEAR, (int) modelYear.value);
        Util.setDefaultYear((modelYear.value & 0xFF) + SystemSettingServiceConstant.DATE_RANGE);

        VCByte rearViewCameraValue = new VCByte();
        getByte(SystemSettingServiceConstant.VehicleProxy
                .REAR_VIEW_CAMERA, rearViewCameraValue);
        mLoggerInstance.info(SystemSettingServiceLogId.VEHICLE_SERVICE_REARVIEWCAMERA,
                (int) rearViewCameraValue.value);
        log("rearViewCameraValue", "" + rearViewCameraValue.value);

        if ((int) rearViewCameraValue.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_REAR_VIEW_CAMERA,
                    VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_REAR_VIEW_CAMERA,
                    VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        VCByte geoLocationValue = new VCByte();
        getByte(SystemSettingServiceConstant.VehicleProxy
                .PROXI_GEOLOCATION, geoLocationValue);
        mLoggerInstance.info(SystemSettingServiceLogId
                .VEHICLE_SERVICE_GEO_LOCATION_VALUE, (int) geoLocationValue.value);
        log("geoLocationValue", "" + geoLocationValue.value);
        if ((int) geoLocationValue.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_GEOLOCATION,
                    VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_GEOLOCATION,
                    VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        VCByte canNode35Value = new VCByte();
        getByte(SystemSettingServiceConstant.VehicleProxy
                .PROXI_CAN_NODE_35, canNode35Value);
        mLoggerInstance.info(SystemSettingServiceLogId
                .VEHICLE_SERVICE_PROXI_CAN_NODE_35_VALUE, (int) canNode35Value.value);
        log("canNode35Value", "" + canNode35Value.value);

        if ((int) canNode35Value.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_CAN_NODE_35,
                    VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_CAN_NODE_35,
                    VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        VCByte welcomeOnboardSound = new VCByte();
        getByte(SystemSettingServiceConstant.VehicleProxy
                .PROXI_THEMED_SOUNDS, welcomeOnboardSound);
        if ((int) welcomeOnboardSound.value == SystemSettingServiceConstant.VALUE_FIVE) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_THEMED_SOUNDS,
                    VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_THEMED_SOUNDS,
                    VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        VCByte autoOffRoad = new VCByte();
        getByte(SystemSettingServiceConstant.VehicleProxy
                .AUTO_OFF_ROAD_PAGE, autoOffRoad);
        if ((int) autoOffRoad.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_OFF_ROAD,
                    VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_OFF_ROAD,
                    VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }


        VCByte autoForwadFacingCamera = new VCByte();
        getByte(SystemSettingServiceConstant.VehicleProxy
                .AUTO_FWD_FACING_CAMERA, autoForwadFacingCamera);
        if ((int) autoForwadFacingCamera.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_FWD_FACING_CAMERA,
                    VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_FWD_FACING_CAMERA,
                    VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        VCString accessoryId = new VCString();
        getString(SystemSettingServiceConstant.VehicleProxy.ACCESSORY_MODEL_NUMBER, accessoryId);

        notifyValue(SystemSettingServiceConstant.VehicleProxy.ACCESSORY_MODEL_NUMBER,
                accessoryId.value);
        mLoggerInstance.info(SystemSettingServiceLogId
                .SYSTEM_SETTING_PROX_ACCESSORY_ID, accessoryId.value);


        VCByte surroundViewCamera = new VCByte();
        getByte(SystemSettingServiceConstant.VehicleProxy.PROXI_SURROUND_VIEW_CAMERA, surroundViewCamera);

        if ((int) surroundViewCamera.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_SURROUND_VIEW_CAMERA,
                    VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_SURROUND_VIEW_CAMERA,
                    VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }
        mLoggerInstance.info(SystemSettingServiceLogId
                .SYSTEM_SETTING_SURROUND_VIEW_CAMERA, surroundViewCamera.value);
        VCByte cvpamPresence = new VCByte();
        getByte(SystemSettingServiceConstant.VehicleProxy.PROXI_CVPAM_PRESENCE, cvpamPresence);

        if ((int) cvpamPresence.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_CVPAM_PRESENCE,
                    VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_CVPAM_PRESENCE,
                    VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        mLoggerInstance.info(SystemSettingServiceLogId
                .SYSTEM_SETTING_CVPAM_PRESENCE, cvpamPresence.value);

        VCByte canNode81 = new VCByte();
        getByte(SystemSettingServiceConstant.VehicleProxy.PROXI_CAN_NODE_81, canNode81);

        if ((int) canNode81.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_CAN_NODE_81,
                    VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_CAN_NODE_81,
                    VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }
        mLoggerInstance.info(SystemSettingServiceLogId
                .SYSTEM_SETTING_CVPAM_CAN_NODE_81, canNode81.value);

        VCByte disableDisplayRadioClock = new VCByte();
        getByte(SystemSettingServiceConstant.VehicleProxy
                .DISABLE_DISPLAY_RADIO_CLOCK, disableDisplayRadioClock);

        if ((int) disableDisplayRadioClock.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(SysInterfaceConstant.Kind.PROXI_DISABLE_DISPLAY_RADIO_CLOCK,
                    VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(SysInterfaceConstant.Kind.PROXI_DISABLE_DISPLAY_RADIO_CLOCK,
                    VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        if (mUtil.isDT25()) {
            mUtil.setDefaultValue();
            mUtil.setDefaultValueDisplayBrightnessOnOff();
            mUtil.setDefaultValueFuelSaver();
        }

        TraceLog.log(Log.INFO, "TIMEFORMAT",
                "Clock Proxi : " + (int) disableDisplayRadioClock.value);
        exitLog();
    }


    /**
     * @param kind  : Config constant.
     * @param value : Config value.
     * @brief Method to notify config values
     */
    private void notifyValue(int kind, int value) {
        entryLog();
        if (mVehicleCfgServiceListener != null) {
            for (int i = SystemSettingServiceConstant.DEFAULT_INT_VALUE;
                 i < mVehicleCfgServiceListener.size(); i++) {
                mVehicleCfgServiceListener.get(i).onConfigValueReceived(kind, value);
            }
        } else {
            mLoggerInstance.debug(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_CONFIG_LISTENER_NULL);
            log("VehicleCfgServiceListener is null");

        }
        exitLog();
    }

    /**
     * @param kind  : Config constant.
     * @param value : Config value.
     * @brief Method to notify config values
     */
    private void notifyValue(String kind, String value) {
        entryLog();
        if (mVehicleCfgServiceListener != null) {
            for (int i = SystemSettingServiceConstant.DEFAULT_INT_VALUE;
                 i < mVehicleCfgServiceListener.size(); i++) {
                mVehicleCfgServiceListener.get(i).onConfigValueReceived(kind, value);
            }
        } else {
            mLoggerInstance.debug(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_NULL_CONFIG_SERVICE);

        }
        exitLog();
    }

    /**
     * @param key   : Vehicle Config Proxy Constant Parameter
     * @param value : Instance of VCByte to store the config value.
     * @return int : Error status.
     * @brief Method to get the vehicle configuration parameter.
     */
    private int getString(String key, VCString value) {
        entryLog();
        int status = VehicleConfigManager.getInstance().getString(key, value);
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_CONFIG_MANAGER_STRING_ERROR_STATUS, status);
        exitLog();
        return status;
    }

    /**
     * @brief Method to get Can Architecture
     */
    private int getCanArchitecture() {
        entryLog();
        //VCString canArchitecture = new VCString();
        VCByte canArchitecture = new VCByte();
        VCString vehicleModelValues = new VCString();
        getString(SystemSettingServiceConstant.VehicleProxy.VEHICLE_MODEL,
                vehicleModelValues);

        getByte(SystemSettingServiceConstant.VehicleProxy.CAN_ARCHITECTURE,
                canArchitecture);
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_VC_BYTE_VEHICLE_MODEL_VALUE,
                vehicleModelValues.value);
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_VC_BYTE_CAN_ARCHITECTURE,
                canArchitecture.value);
        switch (canArchitecture.value) {
            case VsmServiceInterfaceConstants.CanArchitecture.ATL_LO:
                notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_CAN_ARCHITECTURE,
                        VsmServiceInterfaceConstants.CanArchitecture.ATL_LO);
                break;
            case VsmServiceInterfaceConstants.CanArchitecture.ATL_MID:
                notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_CAN_ARCHITECTURE,
                        VsmServiceInterfaceConstants.CanArchitecture.ATL_MID);
                break;
            case VsmServiceInterfaceConstants.CanArchitecture.ATL_HI:
                notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_CAN_ARCHITECTURE,
                        VsmServiceInterfaceConstants.CanArchitecture.ATL_HI);
                break;
            case VsmServiceInterfaceConstants.CanArchitecture.P_NET:
                notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_CAN_ARCHITECTURE,
                        VsmServiceInterfaceConstants.CanArchitecture.P_NET);
                break;
            default:
                if (vehicleModelValues.value.equals(VsmServiceInterfaceConstants.VehicleModelString.PROMASTER)) {
                    notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_CAN_ARCHITECTURE,
                            VsmServiceInterfaceConstants.CanArchitecture.ATL_MID);
                } else {
                    notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_CAN_ARCHITECTURE,
                            VsmServiceInterfaceConstants.CanArchitecture.P_NET);
                }
                break;
        }
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_CAN_ARCHI_RETURN, canArchitecture.value);
        exitLog();
        return canArchitecture.value;
    }
}