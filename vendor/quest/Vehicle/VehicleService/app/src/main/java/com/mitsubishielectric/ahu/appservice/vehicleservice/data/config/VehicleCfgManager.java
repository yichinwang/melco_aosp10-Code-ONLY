/**
 * @file VehicleCfgManager.java
 * @brief This class connects with VehicleConfigService to get vehicle configuration
 *     parameters.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Susmita
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.config;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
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
     * Instance of Util
     */
    private Util mUtil = new Util();

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Member to hold the listeners of IVehiclePwrServiceListener.
     */
    private ArrayList<IVehicleCfgServiceListener> mVehicleCfgServiceListener = new ArrayList<>();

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
            mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_CONFIG_SERVICE_BINDER_READER_NULL);
        }
        exitLog();
    }

    /**
     * @param key   : Vehicle Config Proxy Constant Parameter
     * @param value : Instance of VCByte to store the config value.
     * @return int : Error status.
     * @brief Method to get the vehicle configuration parameter.
     */
    private int getByte(String key, VCByte value) {
        entryLog();
        int status = VehicleConfigManager.getInstance().getByte(key, value);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONFIG_MANAGER_ERROR_STATUS, status);
        exitLog();
        return status;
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
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONFIG_MANAGER_STRING_ERROR_STATUS, status);
        exitLog();
        return status;
    }

    /**
     * @param vehicleCfgServiceListener : Instance of IVehicleCfgServiceListener.
     * @brief This Method is used to subscribe for the Config value received.
     */
    @Override
    public void subscribeCfgListener(IVehicleCfgServiceListener vehicleCfgServiceListener) {
        entryLog();
        if (vehicleCfgServiceListener != null) {
            mVehicleCfgServiceListener.add(vehicleCfgServiceListener);
        } else {
            mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_NULL_CONFIG_SERVICE);
        }
        exitLog();
    }

    /**
     * @brief Method to get all config values
     */
    private void getConfigValue() {
        entryLog();


        getVehicleConfig();

        VCByte extTempValue = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy.EXTERNAL_TEMPERATURE_SENSOR,
            extTempValue);
        notifyValue(VehicleServiceConstants.VehicleProxy.EXTERNAL_TEMPERATURE_SENSOR,
            (int) extTempValue.value);
        if ((int) extTempValue.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_EXTERNAL_TEMPERATURE_SENSOR,
                VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_EXTERNAL_TEMPERATURE_SENSOR,
                VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_EXTERNALTEMPERATURESENSORVALUE,
            (int) extTempValue.value);


        VCByte bcmFd10ExtTempValue = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy.TEMPERATURE_DISPLAY,
            bcmFd10ExtTempValue);
        notifyValue(VehicleServiceConstants.VehicleProxy.TEMPERATURE_DISPLAY,
            1);
        if ((int) bcmFd10ExtTempValue.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_TEMPERATURE_DISPLAY,
                VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_TEMPERATURE_DISPLAY,
                VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        }
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_PROXI_TEMPERATURE_DISPLAY,
            (int) bcmFd10ExtTempValue.value);

        int canArchitecture = getCanArchitecture();

        VCByte countryCodeValue = new VCByte();
        //This is exclusively for Keysense_maximum speed.Please dont use for ither settings
        VCByte countryCodeValueForPnet = new VCByte();
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_CFG_MNGR_CAN, canArchitecture);

        if (canArchitecture == VsmServiceInterfaceConstants.CanArchitecture.P_NET) {
            getByte(VehicleServiceConstants.VehicleProxy.COUNTRY_CODE_PNET,
                countryCodeValue);
            getByte(VehicleServiceConstants.VehicleProxy.PNET_COUNTRY_CODE,
                    countryCodeValueForPnet);
            //This is exclusively for Keysense_maximum vehicle speed.Please don't use for ither settings
            notifyValue(VsmServiceInterfaceConstants.Kind.COUNTRY_CODE_PNET_VEHICLE,
                    countryCodeValueForPnet.value & 0xFF);
        } else {
            getByte(VehicleServiceConstants.VehicleProxy.COUNTRY_CODE,
                countryCodeValue);
        }
        notifyValue(VehicleServiceConstants.VehicleProxy.COUNTRY_CODE,
            countryCodeValue.value & 0xFF);
        notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE,
            countryCodeValue.value & 0xFF);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_COUNTRYCODEVALUE,
            countryCodeValue.value & 0xFF);

        VCByte buildConfigValue = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy.BUILD_CONFIGURATION_2,
            buildConfigValue);
        notifyValue(VehicleServiceConstants.VehicleProxy.BUILD_CONFIGURATION_2,
            (int) buildConfigValue.value);
        notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_BRAND_CONFIGURATION_2,
            (int) buildConfigValue.value);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_TRIP_BUILD_CONFIGURATION_2,
            (int) buildConfigValue.value);

        VCByte clusterDisplayValue = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy.CLUSTER_DISPLAY_TYPE,
            clusterDisplayValue);
        notifyValue(VehicleServiceConstants.VehicleProxy.CLUSTER_DISPLAY_TYPE,
            (int) clusterDisplayValue.value);
        notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_CLUSTER_DISPLAY_TYPE,
            (int) clusterDisplayValue.value);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_TRIP_CLUSTER_DISPLAY_TYPE,
            (int) clusterDisplayValue.value);

        VCByte fuelTypeValue = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy.FUEL_TYPE,
            fuelTypeValue);
        notifyValue(VehicleServiceConstants.VehicleProxy.FUEL_TYPE,
            (int) fuelTypeValue.value);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_TRIP_FUEL_TYPE,
            (int) fuelTypeValue.value);

        VCByte vehicleLineConfigValue = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy.VEHICLE_LINE_CONFIGURATION,
            vehicleLineConfigValue);
        notifyValue(VehicleServiceConstants.VehicleProxy.VEHICLE_LINE_CONFIGURATION,
            (int) vehicleLineConfigValue.value);
        notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_LINE_CONFIGURATION,
            (int) vehicleLineConfigValue.value);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_TRIP_VEHICLE_LINE_CONFIGURATION_VALUE,
            (int) vehicleLineConfigValue.value);

        VCByte corneringLightValue = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy.CORNERING_LIGHT, corneringLightValue);
        mLoggerInstance.info(VehicleServiceLogId
            .VEHICLE_SERVICE_CORNERINGLIGHTVALUE, (int) corneringLightValue.value);
        if ((int) corneringLightValue.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_CORNERING_LIGHT,
                VsmServiceInterfaceConstants.CommonProxy
                    .PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_CORNERING_LIGHT,
                VsmServiceInterfaceConstants.CommonProxy
                    .ABSENT);
        }

        VCByte greetingLightValue = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy.GREETING_LIGHTS_MENU, greetingLightValue);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_GREETINGLIGHTVALUE,
            (int) greetingLightValue.value);
        if ((int) greetingLightValue.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_GREETING_LIGHTS_MENU,
                VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_GREETING_LIGHTS_MENU,
                VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        VCByte halfTorqueSensibility = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .HALF_TORQUE_SENSIBILITY, halfTorqueSensibility);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_HALFTORQUESENSIBILITY,
            (int) halfTorqueSensibility.value);
        if ((int) halfTorqueSensibility.value == VsmServiceInterfaceConstants
            .HalfTorqueSensibility.LEVEL_ONE) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_HALF_TORQUE_SENSIBILITY,
                VsmServiceInterfaceConstants.HalfTorqueSensibility.LEVEL_ONE);
        } else if ((int) halfTorqueSensibility.value == VsmServiceInterfaceConstants
            .HalfTorqueSensibility.LEVEL_TWO) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_HALF_TORQUE_SENSIBILITY,
                VsmServiceInterfaceConstants.HalfTorqueSensibility.LEVEL_TWO);
        } else if ((int) halfTorqueSensibility.value == VsmServiceInterfaceConstants
            .HalfTorqueSensibility.LEVEL_THREE) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_HALF_TORQUE_SENSIBILITY,
                VsmServiceInterfaceConstants.HalfTorqueSensibility.LEVEL_THREE);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_HALF_TORQUE_SENSIBILITY,
                VsmServiceInterfaceConstants.HalfTorqueSensibility.LEVEL_FOUR);
        }

        VCByte sideDistanceWarning = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .SIDE_DISTANCE_WARNING, sideDistanceWarning);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_SIDEDISTANCEWARNING,
            (int) sideDistanceWarning.value);
        if ((int) sideDistanceWarning.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_SIDE_DISTANCE_WARNING,
                VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_SIDE_DISTANCE_WARNING,
                VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        VCByte rainSensor = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .RAIN_SENSOR, rainSensor);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_RAINSENSOR,
            (int) rainSensor.value);
        if ((int) rainSensor.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_RAIN_SENSOR,
                VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_RAIN_SENSOR,
                VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        VCByte odoUnitChange = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .ODO_UNITS_CHANGE, odoUnitChange);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_ODOUNITCHANGE,
            (int) odoUnitChange.value);
        if ((int) odoUnitChange.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_ODO_UNITS_CHANGE,
                VsmServiceInterfaceConstants.CommonProxy.PRESENT);
            mUtil.setOdoUnitChanges(VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_ODO_UNITS_CHANGE,
                VsmServiceInterfaceConstants.CommonProxy.ABSENT);
            mUtil.setOdoUnitChanges(VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        VCByte tyrePresssureMenu = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .TYRE_PRESSURE_UNIT_MENU, tyrePresssureMenu);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_TYREPRESSSUREMENU,
            (int) tyrePresssureMenu.value);
        if ((int) tyrePresssureMenu.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_TYRE_PRESSURE_UNIT_MENU,
                VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_TYRE_PRESSURE_UNIT_MENU,
                VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        VCByte fuelType = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .FUEL_TYPE, fuelType);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_FUELTYPE,
            (int) fuelType.value);
        notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_FUEL_TYPE,
            (int) fuelType.value);


        VCByte drlMenuEnable = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .DRL_MENU_ENABLE, drlMenuEnable);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_DRLMENUENABLE,
            (int) drlMenuEnable.value);
        if ((int) drlMenuEnable.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_DRL_MENU_ENABLE,
                VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_DRL_MENU_ENABLE,
                VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        VCByte twilightSensor = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .TWILIGHT_SENSOR, twilightSensor);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_TWILIGHTSENSOR,
            (int) twilightSensor.value);
        if ((int) twilightSensor.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_TWILIGHT_SENSOR,
                VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_TWILIGHT_SENSOR,
                VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        VCByte canCode51 = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .CAN_NODE_51, canCode51);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_CANCODE51,
            (int) canCode51.value);
        if ((int) canCode51.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_CAN_NODE_51,
                VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_CAN_NODE_51,
                VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        VCByte canCode52 = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .CAN_NODE_52, canCode52);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_CANCODE52,
            (int) canCode52.value);
        if ((int) canCode52.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_CAN_NODE_52,
                VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_CAN_NODE_52,
                VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        VCByte blindSpotMonitoring = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .BLIND_SPOT_MONITORING, blindSpotMonitoring);
        if ((int) blindSpotMonitoring.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_BLIND_SPOT_MONITORING,
                VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_BLIND_SPOT_MONITORING,
                VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        VCByte passiveEntryMenu = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .PASSIVE_ENTRY_MENU, passiveEntryMenu);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_PASSIVEENTRYMENU,
            (int) passiveEntryMenu.value);
        if ((int) passiveEntryMenu.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_PASSIVE_ENTRY_MENU,
                VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_PASSIVE_ENTRY_MENU,
                VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        VCByte passiveEntryTypes = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .PASSIVE_ENTRY_TYPES, passiveEntryTypes);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_PROXI_PET_VALUE, (int) passiveEntryTypes.value);

        if ((int) passiveEntryTypes.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_PASSIVE_ENTRY_TYPES,
                VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_PASSIVE_ENTRY_TYPES,
                VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        VCByte remoteDoorUnlockMenu = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .REMOTE_DOOR_UNLOCK_MENU, remoteDoorUnlockMenu);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_REMOTEDOORUNLOCKMENU,
            (int) remoteDoorUnlockMenu.value);
        if ((int) remoteDoorUnlockMenu.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_REMOTE_DOOR_UNLOCK_MENU,
                VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_REMOTE_DOOR_UNLOCK_MENU,
                VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        VCByte soundHornRemoteStartMenu = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .SOUND_HORN_REMOTE_START_MENU, soundHornRemoteStartMenu);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_SOUNDHORNREMOTESTARTMENU,
            (int) soundHornRemoteStartMenu.value);
        if ((int) soundHornRemoteStartMenu.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_SOUND_HORN_REMOTE_START_MENU,
                VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_SOUND_HORN_REMOTE_START_MENU,
                VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        VCByte autoDoorUnlockMenu = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .AUTO_DOOR_UNLOCK_MENU, autoDoorUnlockMenu);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_AUTODOORUNLOCKMENU,
            (int) autoDoorUnlockMenu.value);
        if ((int) autoDoorUnlockMenu.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_AUTO_DOOR_UNLOCK_MENU,
                VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_AUTO_DOOR_UNLOCK_MENU,
                VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        VCByte hornChirpMenu = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .HORN_CHIRP_MENU, hornChirpMenu);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_HORNCHIRPMENU,
            (int) hornChirpMenu.value);
        if ((int) hornChirpMenu.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_HORN_CHIRP_MENU,
                VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_HORN_CHIRP_MENU,
                VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        VCByte autoCloseMenu = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .AUTO_CLOSE_MENU, autoCloseMenu);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_AUTOCLOSEMENU,
            (int) autoCloseMenu.value);
        if ((int) autoCloseMenu.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_AUTO_CLOSE_MENU,
                VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_AUTO_CLOSE_MENU,
                VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        VCByte flashLightWithLockMenu = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .FLASH_LIGHT_WITH_LOCK_MENU, flashLightWithLockMenu);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_FLASHLIGHTWITHLOCKMENU,
            (int) flashLightWithLockMenu.value);
        if ((int) flashLightWithLockMenu.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_FLASH_LIGHT_WITH_LOCK_MENU,
                VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_FLASH_LIGHT_WITH_LOCK_MENU,
                VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        VCByte ahbmFeatureMenu = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .AHBM_FEATURE_MENU, ahbmFeatureMenu);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_AHBMFEATUREMENU,
            (int) ahbmFeatureMenu.value);
        if ((int) ahbmFeatureMenu.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_AHBM_FEATURE_MENU,
                VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_AHBM_FEATURE_MENU,
                VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        VCByte ambientLightingFunction = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .AMBIENT_LIGHTING_FUNCTION, ambientLightingFunction);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_AMBIENTLIGHTINGFUNCTION,
            (int) ambientLightingFunction.value);
        if ((int) ambientLightingFunction.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_AMBIENT_LIGHTING_FUNCTION,
                VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_AMBIENT_LIGHTING_FUNCTION,
                VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        VCByte ambientDimmerSwitch = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .AMBIENT_DIMMER_SWITCH, ambientDimmerSwitch);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_AMBIENTDIMMERSWITCH,
            (int) ambientDimmerSwitch.value);
        if ((int) ambientDimmerSwitch.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_AMBIENT_DIMMER_SWITCH,
                VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_AMBIENT_DIMMER_SWITCH,
                VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        VCByte selecTrackTheme = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .SELEC_TRACK_THEME, selecTrackTheme);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_SELECTRACKTHEME,
            (int) selecTrackTheme.value);
        if ((int) selecTrackTheme.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_SELEC_TRACK_THEME,
                VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_SELEC_TRACK_THEME,
                VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        VCByte selecTerrianTheme = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .SELEC_TERRAIN_THEME, selecTerrianTheme);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_SELECTERRIANTHEME,
            (int) selecTerrianTheme.value);
        if ((int) selecTerrianTheme.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_SELEC_TERRAIN_THEME,
                VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_SELEC_TERRAIN_THEME,
                VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        VCByte halfHmiSetting = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .HALF_HMI_SETTING, halfHmiSetting);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_HALFHMISETTING,
            (int) halfHmiSetting.value);
        if ((int) halfHmiSetting.value == VsmServiceInterfaceConstants
            .HalfHmiSensibility.LEVEL_ONE) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_HALF_HMI_SETTING,
                VsmServiceInterfaceConstants.HalfHmiSensibility.LEVEL_ONE);
        } else if ((int) halfHmiSetting.value == VsmServiceInterfaceConstants
            .HalfHmiSensibility.LEVEL_TWO) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_HALF_HMI_SETTING,
                VsmServiceInterfaceConstants.HalfHmiSensibility.LEVEL_TWO);
        } else if ((int) halfHmiSetting.value == VsmServiceInterfaceConstants
            .HalfHmiSensibility.LEVEL_THREE) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_HALF_HMI_SETTING,
                VsmServiceInterfaceConstants.HalfHmiSensibility.LEVEL_THREE);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_HALF_HMI_SETTING,
                VsmServiceInterfaceConstants.HalfHmiSensibility.LEVEL_FOUR);
        }

        VCByte canCode24 = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .CAN_NODE_24, canCode24);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_CANCODE24,
            (int) canCode24.value);
        if ((int) canCode24.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_CAN_NODE_24,
                VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_CAN_NODE_24,
                VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        VCByte drowsyDriverAlert = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .DROWSY_DRIVER_ALERT, drowsyDriverAlert);
        if ((int) drowsyDriverAlert.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_DROWSY_DRIVER_ALERT,
                VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_DROWSY_DRIVER_ALERT,
                VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        VCByte autoHold = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .AUTO_VEH_HOLD_MENU, autoHold);
        if ((int) autoHold.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_BRAKES_HOLD_N_GO,
                VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_BRAKES_HOLD_N_GO,
                VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        VCByte trafficSignWarn = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .TRAFFIC_SIGN_RECOGNITION_MENU, trafficSignWarn);
        if ((int) trafficSignWarn.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_TRAFFIC_SIGN_RECOGNITION_MENU,
                VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_TRAFFIC_SIGN_RECOGNITION_MENU,
                VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        VCByte intelligentSpeed = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .INTELLIGENT_SPEED_FUNCTION_MENU, intelligentSpeed);
        if ((int) intelligentSpeed.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_INTELLIGENT_SPEED_FUNCTION_MENU,
                VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_INTELLIGENT_SPEED_FUNCTION_MENU,
                VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        VCByte pamConfiguration = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .PAM_CONFIGURATION, pamConfiguration);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_PAM_CONFIGURATION,
            (int) pamConfiguration.value);
        if ((int) pamConfiguration.value == VsmServiceInterfaceConstants.PamConfiguration.REAR) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_PAM_CONFIGURATION,
                VsmServiceInterfaceConstants.PamConfiguration
                    .REAR);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_PAM_CONFIGURATION,
                VsmServiceInterfaceConstants.PamConfiguration
                    .FRONT_AND_REAR);
        }

        VCByte additionalLanguage = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .ADDITIONAL_LANGUAGES, additionalLanguage);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_ADDITIONALLANGUAGE,
            (int) additionalLanguage.value);
        notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_ADDITIONAL_LANGUAGES,
            (int) additionalLanguage.value);

        VCByte switchOffTimeValue = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .SWITCH_OFF_TIME, switchOffTimeValue);
        mLoggerInstance.info(VehicleServiceLogId
            .VEHICLE_SERVICE_SWITCH_OFF_TIME_VALUE, (int) switchOffTimeValue.value);
        if ((int) switchOffTimeValue.value == VehicleServiceConstants.ProxiSwitchOffTime
            .TWENTY_MIN) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_SWITCH_OFF_TIME,
                VsmServiceInterfaceConstants.SwitchOffTimeProxi.TWENTY_MIN);
        } else if ((int) switchOffTimeValue.value == VehicleServiceConstants.ProxiSwitchOffTime
            .SIXTY_MIN) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_SWITCH_OFF_TIME,
                VsmServiceInterfaceConstants.SwitchOffTimeProxi.SIXTY_MIN);
        } else if ((int) switchOffTimeValue.value == VehicleServiceConstants.ProxiSwitchOffTime
            .ONE_EIGHTY_MIN) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_SWITCH_OFF_TIME,
                VsmServiceInterfaceConstants.SwitchOffTimeProxi.ONE_EIGHTY_MIN);
        } else {
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_SWITCH_OFF_VALUE, (int) switchOffTimeValue.value);
        }

        VCByte modelYear = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .MODEL_YEAR, modelYear);
        mLoggerInstance.info(VehicleServiceLogId
            .VEHICLE_SERVICE_MODEL_YEAR_VALUE, (int) modelYear.value);
        notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_MODEL_YEAR,
            (int) modelYear.value);

        VCByte autoParkBrake = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .AUTO_PARK_BRAKE, autoParkBrake);
        if ((int) autoParkBrake.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_AUTO_PARK_BRAKE,
                VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_AUTO_PARK_BRAKE,
                VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }

        VCByte remoteStart = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .REMOTE_START, remoteStart);
        notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_REMOTE_START,
            (int) remoteStart.value);

        VCByte proximityWakeup = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .PROXIMITY_WAKEUP, proximityWakeup);
        notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_PROXIMITY_WAKEUP,
            (int) proximityWakeup.value);

        VCByte dualRearWheel = new VCByte();
        if (canArchitecture == VsmServiceInterfaceConstants.CanArchitecture.P_NET) {
            getByte(VehicleServiceConstants.VehicleProxy
                    .DUAL_REAR_WHEEL_PNET, dualRearWheel);
        } else {
            getByte(VehicleServiceConstants.VehicleProxy
                    .DUAL_REAR_WHEEL, dualRearWheel);
        }
        notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_DUAL_REAR_WHEEL,
                (int) dualRearWheel.value);

        VCByte maxLdPressFtTr = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .MAX_LOAD_PRESSURE_FRONT_TIRE, maxLdPressFtTr);
        notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_MAX_LOAD_PRESSURE_FRONT_TIRE,
            (int) maxLdPressFtTr.value);

        VCByte maxLdPressRrTr = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .MAX_LOAD_PRESSURE_REAR_TIRE, maxLdPressRrTr);
        notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_MAX_LOAD_PRESSURE_REAR_TIRE,
            (int) maxLdPressRrTr.value);

        VCByte temperatureDisplay = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy.PNET_PROXI_TEMPERATURE_DISPLAY, temperatureDisplay);
        notifyValue(VehicleServiceConstants.VehicleProxy.TEMPERATURE_DISPLAY,
            1);
        notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_TEMPERATURE_DISPLAY,
            1);

        VCByte autoOnDriverMenu = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .PNET_AUTO_ON_DRIVER_COMFORT, autoOnDriverMenu);
        notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_AUTO_ON_DRIVER_COMFORT_MENU,
            (int) autoOnDriverMenu.value);

        VCByte trailerTpm = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .PNET_PROXI_TRAILER_TPM, trailerTpm);
        notifyValue(VsmServiceInterfaceConstants.Kind.PNET_PROXI_TRAILER_TPM,
            (int) trailerTpm.value);

        VCByte trailerItbm = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .PNET_PROXI_ITBM, trailerItbm);
        notifyValue(VsmServiceInterfaceConstants.Kind.PNET_PROXI_ITBM,
            (int) trailerItbm.value);

        VCByte cameraTrailerRevGuid = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .PROXI_TRAILER_REVERSE_GUIDANCE, cameraTrailerRevGuid);
        notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_TRAILER_REVERSE_GUIDANCE,
            (int) cameraTrailerRevGuid.value);

        mUtil.setMarketAreaProxiBasedOnCountryCode(countryCodeValue.value & 0xFF);
        mUtil.setDefaultUnitValue();
        mUtil.setDefaultTimeFormatValue();
        mUtil.setDefaultValue();
        if (canArchitecture == VsmServiceInterfaceConstants.CanArchitecture.P_NET) {
            mUtil.setDefaultCountryCodeForKeysenseMaxVehicleSpeed(countryCodeValueForPnet.value & 0xFF);
        }

        exitLog();
    }

    /**
     * @brief Method to get all Vehicle config values
     */
    public void getVehicleConfig() {
        entryLog();
        VCString vehicleModelValue = new VCString();
        getString(VehicleServiceConstants.VehicleProxy.VEHICLE_MODEL,
            vehicleModelValue);
        notifyValue(VehicleServiceConstants.VehicleProxy.VEHICLE_MODEL,
            vehicleModelValue.value);
        String vehicleModelString = vehicleModelValue.value.trim();
        switch (vehicleModelString) {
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
            case VsmServiceInterfaceConstants.VehicleModelString.RU:
                notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL,
                    VsmServiceInterfaceConstants.VehicleModel.RU);
                break;
            case VsmServiceInterfaceConstants.VehicleModelString.PROMASTER:
                notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL,
                    VsmServiceInterfaceConstants.VehicleModel.PROMASTER);
                break;
            case VsmServiceInterfaceConstants.VehicleModelString.HDCC:
                notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL,
                    VsmServiceInterfaceConstants.VehicleModel.HDCC);
                break;
            case VsmServiceInterfaceConstants.VehicleModelString.DT:
                notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL,
                    VsmServiceInterfaceConstants.VehicleModel.DT);
                break;
            case VsmServiceInterfaceConstants.VehicleModelString.DS:
                notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL,
                    VsmServiceInterfaceConstants.VehicleModel.DS);
                break;
            default:
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_INVALID_VEHICLE_MODEL,
                    vehicleModelString);

        }

        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_PROXI_VEHICLE_MODEL,
            vehicleModelString);

        VCByte stopAndStart = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .STOP_AND_START, stopAndStart);
        notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_STOP_AND_START_CFG,
            (int) stopAndStart.value);

        VCByte driverSide = new VCByte();
        if (mUtil.isPNetArchitecture()) {
            getByte(VehicleServiceConstants.VehicleProxy
                .VC_LHD_RHD, driverSide);
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_PNET_DRIVER_SIDE_VALUE,
                (int) driverSide.value);
            if ((int) driverSide.value == ComfortSeatServiceConstants.DriverSidePnet.LEFT_SIDE_PNET) {
                notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_DRIVER_SIDE,
                    ComfortSeatServiceConstants.DriverSide.LEFT_SIDE);

            } else if ((int) driverSide.value == ComfortSeatServiceConstants.DriverSidePnet.RIGHT_SIDE_PNET) {
                notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_DRIVER_SIDE,
                    ComfortSeatServiceConstants.DriverSide.RIGHT_SIDE);
            } else {
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_PNET_DRIVER_SIDE_VALUE,
                    (int) driverSide.value);
            }
        } else {
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_NO_PNET_DRIVER_SIDE_VALUE,
                (int) driverSide.value);

            getByte(VehicleServiceConstants.VehicleProxy
                .DRIVER_SDIE, driverSide);
            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_DRIVER_SIDE,
                (int) driverSide.value);
        }

        VCByte hydridType = new VCByte();
        if (mUtil.isPNetArchitecture()) {
            getByte(VehicleServiceConstants.VehicleProxy
                .VC_HYBRIDTYPE, hydridType);
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_PNET_HYBRID_VALUE,
                (int) hydridType.value);

            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_HYBRID_TYPE,
                (int) hydridType.value);
        } else {
            getByte(VehicleServiceConstants.VehicleProxy
                .HYBRID_TYPE, hydridType);
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_NO_PNET_HYBRID_VALUE,
                (int) hydridType.value);

            notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_HYBRID_TYPE,
                (int) hydridType.value);
        }

        VCByte heatedSeatLevel = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .HEATED_SEAT_LEVEL, heatedSeatLevel);
        notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_HEATED_SEAT_LEVELS,
            (int) heatedSeatLevel.value);

        VCByte steeringWheelLevel = new VCByte();
        getByte(VehicleServiceConstants.VehicleProxy
            .STEERING_WHEEL_LEVEL, steeringWheelLevel);
        notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_HEATED_STEERING_LEVELS,
            (int) steeringWheelLevel.value);

        exitLog();
    }

    /**
     * @brief Method to get Can Architecture
     */
    private int getCanArchitecture() {
        entryLog();
        VCByte canArchitecture = new VCByte();
        VCString vehicleModelValues = new VCString();
        String vehicleModelString = "";
        getString(VehicleServiceConstants.VehicleProxy.VEHICLE_MODEL,
            vehicleModelValues);
        getByte(VehicleServiceConstants.VehicleProxy.CAN_ARCHITECTURE,
            canArchitecture);
        if (vehicleModelValues.value != null) {
            vehicleModelString = vehicleModelValues.value.trim();
        }
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_GET_CAN_VSM_VMODEL_VALUE,
            vehicleModelString);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_GET_CAN_VSM_CAN_VALUE,
            (int) canArchitecture.value);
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

                if (vehicleModelString.equals(VsmServiceInterfaceConstants.VehicleModelString.PROMASTER)) {
                    notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_CAN_ARCHITECTURE,
                        VsmServiceInterfaceConstants.CanArchitecture.ATL_MID);
                } else {
                    notifyValue(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_CAN_ARCHITECTURE,
                        VsmServiceInterfaceConstants.CanArchitecture.P_NET);
                }
        }
        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
            "getCanArchitecture _return" + canArchitecture.value);
        exitLog();
        return canArchitecture.value;
    }

    /**
     * @param configConstant : Config constant.
     * @param value          : Config value.
     * @brief Method to notify config values
     */
    private void notifyValue(String configConstant, int value) {
        entryLog();
        if (mVehicleCfgServiceListener != null) {
            for (int i = VehicleServiceConstants.DEFAULT_INT_VALUE;
                 i < mVehicleCfgServiceListener.size(); i++) {
                mVehicleCfgServiceListener.get(i).onConfigValueReceived(configConstant, value);
            }
        } else {
            mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_NULL_CONFIG_LISTENER);
        }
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
            for (int i = VehicleServiceConstants.DEFAULT_INT_VALUE;
                 i < mVehicleCfgServiceListener.size(); i++) {
                mVehicleCfgServiceListener.get(i).onConfigValueReceived(kind, value);
            }
        } else {
            mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_CONFIG_LISTENER_NULL);
            TraceLog.log("VehicleCfgServiceListener is null");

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
            for (int i = VehicleServiceConstants.DEFAULT_INT_VALUE;
                 i < mVehicleCfgServiceListener.size(); i++) {
                mVehicleCfgServiceListener.get(i).onConfigValueReceived(kind, value);
            }
        } else {
            mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_CONFIG_LISTENER_NULL);
            TraceLog.log("VehicleCfgServiceListener is null");

        }
        exitLog();
    }
}
