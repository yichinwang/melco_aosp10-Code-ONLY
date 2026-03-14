/**
 * @file        AlexaVehicleConfigManager.java
 * Class used to manage vehicle information related activity.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCInt;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;

import java.util.Arrays;

/**
 * Class used to manage vehicle information related activity.
 */
public class AlexaVehicleConfigManager {

    /**
     * Variable to store the singleton instance of {@link AlexaVehicleConfigManager}.
     */
    private static AlexaVehicleConfigManager sAlexaVehicleConfigManager;

    /**
     * Member variable to keep the object of VehicleConfigManager
     */
    private VehicleConfigManager mVehicleConfigManager;

    /**
     * Instance of Handler
     */
    private final Handler mHandler;

    /**
     * Variable to store the instance of LogDog
     */
    private AlexaAdapterLog mLogUtility;

    /**
     * Member variable to keep the object of current VehicleConfig
     */
    @Nullable
    private VehicleConfig mVehicleConfig = null;

    /**
     * Variable to store vehicle config manager binder runnable.
     */
    private final Runnable mCheckVehicleConfigManagerBinderAction = () -> {
        ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
        if (extSrvManager != null) {
            IBinder vehicleConfigReaderService
                    = extSrvManager.getService(Const.VEHICLE_CONFIG_READER_SERVICE);
            setBinder(vehicleConfigReaderService);
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "VehicleConfigManager extSrvManager object is null");
        }
    };


    /**
     * Constructor of alexa vehicle config manager.
     */
    private AlexaVehicleConfigManager() {
        mHandler = new Handler(Looper.getMainLooper());
        mLogUtility = AlexaAdapterLog.getLogInstance();
    }

    /**
     * Method used to get the singleton instance of {@link AlexaVehicleConfigManager}
     * @return single ton instance of {@link AlexaVehicleConfigManager}
     */
    public static synchronized AlexaVehicleConfigManager getInstance() {
        if (sAlexaVehicleConfigManager == null) {
            sAlexaVehicleConfigManager = new AlexaVehicleConfigManager();
        }
        return sAlexaVehicleConfigManager;
    }

    /**
     * Method to initialize Media Config Manager
     */
    public void init() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_VEH_CONFIG_INIT);
        ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
        if (extSrvManager != null) {
            IBinder vehicleConfigReaderService
                    = extSrvManager.getService(Const.VEHICLE_CONFIG_READER_SERVICE);
            setBinder(vehicleConfigReaderService);
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaVehicleConfigManager extSrvManager object is null");
        }
    }

    /**
     * Method to setBinder after fw reboot broadcast is received.
     * @param binder : binder object
     */
    public void setBinder(IBinder binder) {
        if (binder == null) {
            mLogUtility.info(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaVehicleConfigManager setBinder is null");
            if (mHandler != null) {
                mHandler.postDelayed(mCheckVehicleConfigManagerBinderAction,
                        Constants.EXTERNAL_SERVICE_BINDER_HANDLER_DELAY);
            } else {
                mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                        "AlexaVehicleConfigManager setBinder mHandler is null");
            }
        } else {
            mHandler.removeCallbacks(mCheckVehicleConfigManagerBinderAction);
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_VEH_CONFIG_SET_BINDER,
                    "AlexaVehicleConfigManager service binder is not null");
            VehicleConfigManager.setReaderBinder(binder);
            mVehicleConfigManager = VehicleConfigManager.getInstance();
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_VEH_CONFIG_SET_BINDER,
                    "AlexaVehicleConfigManager initialized...");
            mVehicleConfig = getVehicleConfig();
        }
    }

    /**
     * Method to get the vehicle config string.
     * @param key : key for the config.
     * @return value of the config.
     */
    public String getString(String key) {
        VCString vcString = new VCString();
        if (mVehicleConfigManager != null) {
            mVehicleConfigManager.getString(key, vcString);
        }
        return vcString.value;
    }

    /**
     * Method to get int value from vehicle config.
     * @param key : key for the config.
     * @return value of the config.
     */
    public int getInt(String key) {
        VCInt vcInt = new VCInt();
        if (mVehicleConfigManager != null) {
            mVehicleConfigManager.getInt(key, vcInt);
        }
        return vcInt.value;
    }

    /**
     * Function to check vehicle model is valid or not
     * @param vehicleModelArray : vehicle model string Array
     * @return boolean : vehicle model status
     */
    public boolean validateVehicleModel(String[] vehicleModelArray) {
        VehicleConfig vehicleConfig = getVehicleConfiguration();
        String vehicleModel;
        boolean vehicleModelStatus = false;
        if (vehicleConfig != null) {
            vehicleModel = vehicleConfig.getVehicleModel();
            if (vehicleModel != null) {
                mLogUtility.info(AlexaAdapterServiceLogId
                                .AAS_MEDIA_VEHICLE_CONFIG_MNGR_VEHICLE_MODEL_WL_MX,
                        "validateVehicleModel : " + vehicleModel);
                if (Arrays.asList(vehicleModelArray).contains(vehicleModel)) {
                    vehicleModelStatus = true;
                }
            } else {
                mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                        "AlexaConfigManager validateVehicleModel vehicleModel is null");
            }
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaConfigManager validateVehicleModel vehicleConfig is null");
        }
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MEDIA_VEHICLE_CONFIG_MNGR_VEHICLE_MODEL_WL_MX,
                "validateVehicleModel value " + vehicleModelStatus);
        return vehicleModelStatus;
    }

    /**
     * Method to get current vehicleConfig Object
     * @return VehicleConfig : VehicleConfig object
     */
    @Nullable
    public VehicleConfig getVehicleConfiguration() {
        if (mVehicleConfigManager == null) {
            mLogUtility.info(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaVehicleConfigManager vehicle config is null");
        }
        return mVehicleConfig;
    }

    /**
     * Method to get vehicle configurations
     */
    public VehicleConfig getVehicleConfig() {
        VehicleConfig vehicleConfig = new VehicleConfig();

        VCByte projectionMode = new VCByte();
        mVehicleConfigManager.getByte(Constants.VehicleProxy.PROJECTION_MODE, projectionMode);
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_CONFIG_MGR_GET_VCONFIG_PROJECTION_MODE,
                projectionMode.value);
        vehicleConfig.setProjectionMode(projectionMode.value);

        VCString vehicleModel = new VCString();
        mVehicleConfigManager.getString(Constants.VehicleProxy.VEHICLE_MODEL, vehicleModel);
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_CONFIG_MGR_GET_VCONFIG_VEHICLE_MODEL,
                vehicleModel.value);
        vehicleConfig.setVehicleModel(vehicleModel.value);

        VCByte canArchitectureByte = new VCByte();
        mVehicleConfigManager.getByte(Constants.VehicleProxy.PROXI_CAN_ARCHITECTURE, canArchitectureByte);
        VCByte vehicleYear = new VCByte();
        if (canArchitectureByte.value == Constants.ICanArchitecture.P_NET) {
            mVehicleConfigManager.getByte(Constants.VehicleProxy.PNET_PROXI_MODEL_YEAR, vehicleYear);
        } else {
            mVehicleConfigManager.getByte(Constants.VehicleProxy.MODEL_YEAR, vehicleYear);
        }
        vehicleConfig.setModelYear(vehicleYear.value);
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_CONFIG_MGR_GET_VCONFIG_VEHICLE_YEAR,
                vehicleYear.value);
        FeatureSetManager featureSetManager = FeatureSetManager.getInstance();
        int featureId = FeatureSet.FEATURE_UNIQUE_CORE_STEERING_WHEEL.getFeatureId();
        int uniqueSteeringFeatureValue = featureSetManager.getIntFeature(featureId);
        boolean featureAvailable = false;
        if (uniqueSteeringFeatureValue != Constants.INVALID_VALUE) {
            featureAvailable = uniqueSteeringFeatureValue == Constants.DIGIT_ONE;
        }

        VCByte audioRepetition = new VCByte();
        mVehicleConfigManager.getByte(Constants.VehicleProxy.AUDIO_REPETITION, audioRepetition);
        vehicleConfig.setAudioRepetition((int) audioRepetition.value);

        vehicleConfig.setIsUniqueCoreSteeringWheel(featureAvailable);
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_CONFIG_MGR_GET_CORE_UNIQUIE_STEERING_WHEEL,
                uniqueSteeringFeatureValue);
        return vehicleConfig;
    }
}
