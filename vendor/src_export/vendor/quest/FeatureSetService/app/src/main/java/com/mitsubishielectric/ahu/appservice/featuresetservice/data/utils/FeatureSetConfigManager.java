/**
 * @file FeatureSetConfigManager.java
 * @brief FeatureSetConfigManager class interacts with VehicleConfigManager Service.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Unnikrishnan SR
 */

package com.mitsubishielectric.ahu.appservice.featuresetservice.data.utils;

import static com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants.DEFAULT_VALUE;
import static com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants.DEFAULT_VALUE_EIGHT;
import static com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants.DEFAULT_VALUE_FIVE;
import static com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants.DEFAULT_VALUE_FOUR;
import static com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants.DEFAULT_VALUE_NINE;
import static com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants.DEFAULT_VALUE_ONE;
import static com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants.DEFAULT_VALUE_SEVEN;
import static com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants.DEFAULT_VALUE_SIX;
import static com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants.DEFAULT_VALUE_THREE;
import static com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants.DEFAULT_VALUE_TWO;
import static com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants.MODEL_YEAR_VALUE_25;
import static com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants.TAG;
import static com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants.UsbAvailability;

import android.os.IBinder;
import android.os.SystemProperties;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants;
import com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants.BrandConfiguration;
import com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants.FeatureAvailability;
import com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants.ForwardCollisionMitigation;
import com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants.VehicleProxy;
import com.mitsubishielectric.ahu.appservice.featuresetservice.constants.DataType;
import com.mitsubishielectric.ahu.appservice.featuresetservice.constants.FeatureProvider;
import com.mitsubishielectric.ahu.appservice.featuresetservice.constants.FeatureSetServiceLogIds;
import com.mitsubishielectric.ahu.appservice.featuresetservice.data.FeatureData;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSetServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * @brief FeatureSetConfigManager class interacts with VehicleConfigManager Service.
 */
public class FeatureSetConfigManager {

    /**
     * Member variable to hold the static instance of FeatureSetConfigManager.
     */
    private static FeatureSetConfigManager sInstance;

    /**
     * Member variable for keeping the values of lofc
     */
    private Map<String, Integer> mLofcMap = new HashMap<>();
    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;
    /**
     * Member variable to keep the object of VehicleConfigManager
     */
    private VehicleConfigManager mVehicleConfigManager;
    /**
     * Instance of Feature set utils
     */
    private FeatureSetUtils mFeatureSetUtils;

    /**
     * Member variable for keeping the values of VCByte
     */
    private VCByte mVcByte;

    /**
     * Member variable for keeping the vehicleModelYear
     */
    private int mVehicleModelYear;

    /**
     * Member variable for keeping the binder status
     */
    private boolean mServiceBindStatus = false;

    /**
     * @brief Default constructor
     */
    private FeatureSetConfigManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FEATURE_SET_SRV_FUNCTION_ID);
    }

    /**
     * @return FeatureSetConfigManager : Instance of FeatureSetConfigManager
     * @brief Method to get static instance of FeatureSetConfigManager.
     */
    public static synchronized FeatureSetConfigManager getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new FeatureSetConfigManager();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method to initialize Media Config Manager
     */
    public void init(IConfigInitializeCallback intialize) {
        TraceLog.entryLog();
        ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
        if (extSrvManager != null) {
            TraceLog.log(Log.INFO, TAG, "ExtSrvManager object is VALID");
            IBinder vehicleConfigReaderService
                    = extSrvManager.getService(Const.VEHICLE_CONFIG_READER_SERVICE);
            if (vehicleConfigReaderService != null) {
                if (!mServiceBindStatus) {
                    VehicleConfigManager.setReaderBinder(vehicleConfigReaderService);
                    mServiceBindStatus = true;
                } else {
                    TraceLog.log(Log.INFO, TAG, "Service binded");
                }
                if (isVehicleConfigMangerNotInitialized()) {
                    mVehicleConfigManager = VehicleConfigManager.getInstance();
                } else {
                    TraceLog.log(Log.INFO, TAG,
                            " OnAppStart mVehicleConfigManager initialized");
                }
                if (mFeatureSetUtils == null) {
                    mFeatureSetUtils = FeatureSetUtils.getInstance(mVehicleConfigManager);
                } else {
                    TraceLog.log(Log.INFO, TAG,
                            " OnAppStart mFeatureSetUtils  initialized ");
                }
                mLogUtility.info(FeatureSetServiceLogIds
                        .FSS_CONFIG_MANAGER_VEHICLE_CONFIG_MANAGER_INITIALIZED);
                mLofcMap.put(Constants.REGION_CHINA, getRegionValue());
                mLofcMap.put(Constants.EOL_RESET, getEolResetValue());
                initVehicleModelYear();
                intialize.onConfigInitialized();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "vehicleConfigReaderService");
                intialize.onConfigfailed();
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "extSrvManagerInConfigManager");
            intialize.onConfigfailed();
        }
        TraceLog.exitLog();
    }

    private void initVehicleModelYear() {
        mVehicleModelYear = mFeatureSetUtils.readConfig(VehicleProxy.MODEL_YEAR);
    }

    /**
     * @return Map : vehicle configuration map
     * @brief Method to get vehicle configurations
     */
    public Map<Integer, FeatureData> getVehicleConfiguration() {
        TraceLog.entryLog();
        ArrayList<FeatureData> featureList;
        String vehicleModel = mFeatureSetUtils.getVehicleModel();
        Map<Integer, FeatureData> dataMap = new HashMap<>();
        if (mFeatureSetUtils.isPNetArchitecture()) {
            TraceLog.log(Log.INFO, TAG, "pNetArchitecture");
            featureList = FeatureProvider.getPNetConfiguredFeatureList();
        } else {
            TraceLog.log(Log.INFO, TAG, "normal Architecture");
            featureList = FeatureProvider.getConfiguredFeatureList();
        }
        FeatureData featureData;
        int convertByteToint = DEFAULT_VALUE;
        for (int i = 0; i < featureList.size(); i++) {
            featureData = featureList.get(i);
            if (!featureData.getProxi().equalsIgnoreCase(VehicleProxy.DEFAULT_ALWAYS_TRUE)
                    || !featureData.getProxi().equalsIgnoreCase(VehicleProxy.DEFAULT_ALWAYS_FALSE)
                    || !featureData.getProxi().equalsIgnoreCase(VehicleProxy.DEFAULT_VALUE)) {
                VCByte vcbyte = new VCByte();
                TraceLog.log(Log.INFO, TAG, "VCS Byte value (before):" + vcbyte.value);
                mVehicleConfigManager.getByte(featureData.getProxi(), vcbyte);
                convertByteToint = ((vcbyte.value) & 0xFF);
                TraceLog.log(Log.INFO, TAG, "VCS Byte value (after):" + vcbyte.value);
            }
            featureData.setId(featureData.getId());
            featureData.setProxi(featureData.getProxi());
            featureData.setDefaultValue(convertByteToint);
            if (featureData.getDataType() == DataType.BOOLEAN.getDataTypeId()) {
                if (mFeatureSetUtils.isPNetArchitecture()) {
                    TraceLog.log(Log.INFO, TAG, "pNetArchitecture");
                    featureData.setStatus(getPNetVehicleModelStatus(featureData, convertByteToint, vehicleModel));
                } else {
                    TraceLog.log(Log.INFO, TAG, "normal Architecture");
                    featureData.setStatus(getStatus(featureData, convertByteToint, vehicleModel));
                }

            } else if (featureData.getDataType() == DataType.INT.getDataTypeId()) {

                if (mFeatureSetUtils.isPNetArchitecture()) {
                    TraceLog.log(Log.INFO, TAG, "pNetArchitecture");
                    featureData.setIntegerReturnValue(getPNetIntegerValue(featureData, convertByteToint, vehicleModel));
                } else {
                    TraceLog.log(Log.INFO, TAG, "normal Architecture");
                    featureData.setIntegerReturnValue(getIntegerValue(featureData, convertByteToint,
                            vehicleModel));
                }
            } else if (featureData.getDataType() == DataType.FLOAT.getDataTypeId()) {
                featureData.setFloatReturnValue(getFloatValue(featureData, convertByteToint,
                        vehicleModel));
            } else {
                TraceLog.log(Log.INFO, TAG, "Invalid Feature Data Type");

            }
            dataMap.put(featureData.getId(), featureData);
        }

        TraceLog.exitLog();
        return dataMap;
    }


    /**
     * @return Map : vehicle configuration map
     * @brief Method to get vehicle configuration
     */
    public FeatureData getVehicleConfiguration(int featureId) {
        TraceLog.entryLog();
        TraceLog.log(TAG, "getVehicleConfiguration featureId" + featureId);
        ArrayList<FeatureData> featureList;
        FeatureData featureData = null;
        String vehicleModel = "";
        initFeatureSetComponents();
        if (mFeatureSetUtils != null && mVehicleConfigManager != null) {

            vehicleModel = mFeatureSetUtils.getVehicleModel();
            if (mFeatureSetUtils.isPNetArchitecture()) {
                TraceLog.log(Log.INFO, TAG, "pNetArchitecture");
                featureList = FeatureProvider.getPNetConfiguredFeatureList();
            } else {
                TraceLog.log(Log.INFO, TAG, "normal Architecture");
                featureList = FeatureProvider.getConfiguredFeatureList();
            }

            for (int i = 0; i < featureList.size(); i++) {
                if (featureList.get(i).getId() == featureId) {
                    featureData = featureList.get(i);
                    break;
                }
            }
        }

        if (featureData != null) {
            int convertByteToInt = 0;
            if (!featureData.getProxi().equalsIgnoreCase(VehicleProxy.DEFAULT_ALWAYS_TRUE)
                    || !featureData.getProxi().equalsIgnoreCase(VehicleProxy.DEFAULT_ALWAYS_FALSE)
                    || !featureData.getProxi().equalsIgnoreCase(VehicleProxy.DEFAULT_VALUE)) {
                VCByte vcbyte = new VCByte();
                mVehicleConfigManager.getByte(featureData.getProxi(), vcbyte);
                convertByteToInt = ((vcbyte.value) & 0xFF);
                TraceLog.log(Log.INFO, TAG, "VCS value" + vcbyte.value);
                TraceLog.log(TAG, "getVehicleConfiguration convertByteToInt" + convertByteToInt);


            }

            featureData.setId(featureData.getId());
            featureData.setProxi(featureData.getProxi());
            featureData.setDefaultValue(convertByteToInt);
            if (featureData.getDataType() == DataType.BOOLEAN.getDataTypeId()) {
                if (mFeatureSetUtils.isPNetArchitecture()) {
                    TraceLog.log(Log.INFO, TAG, "pNetArchitecture");
                    featureData.setStatus(getPNetVehicleModelStatus(featureData, convertByteToInt, vehicleModel));
                } else {
                    TraceLog.log(Log.INFO, TAG, "normal Architecture");
                    featureData.setStatus(getStatus(featureData, convertByteToInt, vehicleModel));
                }
            } else if (featureData.getDataType() == DataType.INT.getDataTypeId()) {
                if (mFeatureSetUtils.isPNetArchitecture()) {
                    TraceLog.log(Log.INFO, TAG, "pNetArchitecture");
                    featureData.setIntegerReturnValue(getPNetIntegerValue(featureData, convertByteToInt, vehicleModel));
                } else {
                    TraceLog.log(Log.INFO, TAG, "normal Architecture");
                    featureData.setIntegerReturnValue(getIntegerValue(featureData, convertByteToInt,
                            vehicleModel));
                }
            } else if (featureData.getDataType() == DataType.FLOAT.getDataTypeId()) {
                featureData.setFloatReturnValue(getFloatValue(featureData, convertByteToInt, vehicleModel));
            } else {
                TraceLog.log(Log.INFO, TAG, "Invalid data type");

            }

        } else {
            TraceLog.log(Log.INFO, TAG, "featureData is null for id : " + featureId);
        }


        TraceLog.exitLog();
        return featureData;
    }

    /**
     * @brief Method to initialize Vehicle Config Manager and mFeatureSetUtils
     */
    private void initFeatureSetComponents() {
        if (isVehicleConfigMangerNotInitialized()) {
            ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
            if (extSrvManager != null) {
                IBinder vehicleConfigReaderService
                        = extSrvManager.getService(Const.VEHICLE_CONFIG_READER_SERVICE);
                if (vehicleConfigReaderService != null) {
                    if (!mServiceBindStatus) {
                        VehicleConfigManager.setReaderBinder(vehicleConfigReaderService);
                        mServiceBindStatus = true;
                    } else {
                        TraceLog.log(Log.INFO, TAG, " FeatureSetComponent   Service Binded ");
                    }
                    if (isVehicleConfigMangerNotInitialized()) {
                        mVehicleConfigManager = VehicleConfigManager.getInstance();
                    } else {
                        TraceLog.log(Log.INFO, TAG, " FeatureSetComponent   mVehicleConfigManager initialized ");
                    }

                }
            }
        }
        if (mFeatureSetUtils == null && !isVehicleConfigMangerNotInitialized()) {
            mFeatureSetUtils = FeatureSetUtils.getInstance(mVehicleConfigManager);
            TraceLog.log(Log.INFO, TAG, " FeatureSetComponent   mFeatureSetUtils initialized ");
        }
    }

    private boolean isVehicleConfigMangerNotInitialized() {
        return mVehicleConfigManager == null;
    }

    /**
     * @return integer : Eol reset value
     * @brief Method to get status of Eol Reset value
     */
    public int getEolResetValue() {
        mVcByte = new VCByte();
        int convertByteToInt;
        mVehicleConfigManager.getByte("EOL_NON_RESET_FLAG", mVcByte);
        convertByteToInt = ((mVcByte.value) & 0xFF);
        Log.i(TAG, "getEolResetValue value " + convertByteToInt);
        return convertByteToInt;
    }

    /**
     * @return integer : Eol reset value
     * @brief Method to get status of region china
     */
    public int getRegionValue() {
        String region = "";
        int regionChina = DEFAULT_VALUE;

        try {
            region = SystemProperties.get(Constants.PRODUCT_REGION);
        } catch (RuntimeException ignored) {
            TraceLog.exceptionLog(TAG, ignored);
        }
        if (region != null) {
            regionChina = region.equals("china") ? DEFAULT_VALUE_ONE : DEFAULT_VALUE;
        }
        Log.i(TAG, "getRegionValue region value" + regionChina);

        return regionChina;
    }


    /**
     * @param data         : Feature data
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @return boolean : status
     * @brief Method to get availability status of each PROXI
     */
    protected boolean getStatus(FeatureData data, int value, String vehicleModel) {
        boolean status = false;  //Default value is false in case of invalid condition
        mLogUtility.info(FeatureSetServiceLogIds.FSS_VEHICLE_MODEL, vehicleModel);
        mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS_FEATURE_ID, data
                .getId());
        mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS_PROXI, data
                .getProxi());
        mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS_VALUE, value);
        switch (data.getProxi()) {
            case VehicleProxy.BRAND_CONFIGURATION_2:
                status = getbrandConfiguration2(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.AUX_PRESENCE:
                status = getStatusValue(vehicleModel, value, Constants.AvailableFeatures.ALL);
                break;

            case VehicleProxy.USB_PRESENCE:
                status = getUsbPresence(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.REAR_CAMERA:
                status = getRearCamera(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.SDARS_PRESENCE:
                status = getStatusValue(vehicleModel, value, Constants.AvailableFeatures.ALL);
                break;

            case VehicleProxy.DAB_PRESENCE:
                status = getStatusValue(vehicleModel, value, Constants.AvailableFeatures.ALL);
                break;

            case VehicleProxy.SD_PRESENCE:
                status = false;
                break;

            case VehicleProxy.FM2_PRESENCE:
                status = getStatusValue(vehicleModel, value, Constants.AvailableFeatures.ALL);
                break;

            case VehicleProxy.HEATED_SEATS:
                status = getHeatedSeats(vehicleModel, value, data.getId());
                break;
            case VehicleProxy.COOLED_SEATS:
                status = getCooledSeats(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.HEATED_STEERING_WHEEL:
                status = getHeatedSteeringWheel(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.NAV_PRESENCE:
                status = getNavPresence(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.DEFAULT_ALWAYS_TRUE:
                status = true;
                break;

            case VehicleProxy.DEFAULT_ALWAYS_FALSE:
                status = false;
                break;

            case VehicleProxy.FUEL_TYPE:
                status = getFuelType(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.CLIMATE_TYPE:
                status = getClimateType(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.CLIMA_ZONE:
                status = getClimaType(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.DEFAULT_VALUE:
                status = getDefaultValue(vehicleModel, data.getId());
                break;

            case VehicleProxy.AUTONOMY_LEVEL:
                status = getAutonomyLevel(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.EPB_MAINTENANCE_MENU:
                status = getEpbMaintenanceMenu(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.CORNERING_LIGHT:
                if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                        && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
                    status = getCorneringLIghtsDT25(vehicleModel, value, data.getId());
                } else {
                    status = getStatusValue(vehicleModel, value, Constants.AvailableFeatures.GEN2ONLY);
                }
                break;

            case VehicleProxy.GREETING_LIGHTS_MENU:
                status = getGreetingLightsMenu(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.SIDE_DISTANCE_WARNING:
                status = getSideDistanceWarningStatus(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.RAIN_SENSOR:
                if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                        && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
                    status = getRainSensorStatusValueDt25(vehicleModel, value, data.getId());
                } else {
                    status = getStatusValue(vehicleModel, value, Constants.AvailableFeatures.GEN2ONLY);
                }
                break;

            case VehicleProxy.AUTO_CLOSE_MENU:
                if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                        && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
                    status = getAutoDoorLocksValueDt25(vehicleModel, value, data.getId());
                } else {
                    status = getStatusValue(vehicleModel, value, Constants.AvailableFeatures.GEN2ONLY);
                }
                break;

            case VehicleProxy.ODO_UNITS_CHANGE:
                status = getOdounitsChange(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.EXTERNAL_TEMPERATURE_SENSOR:
                status = getExternalTemperatureSensor(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.TYRE_PRESSURE_UNIT_MENU:
                if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                        && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
                    status = getTirePressureUnitValueDT25(vehicleModel, value, data.getId());
                } else {
                    status = getStatusValue(vehicleModel, value, Constants.AvailableFeatures.GEN2ONLY);
                }
                break;

            case VehicleProxy.SRT:
                if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                        && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
                    status = getSrtStatusValueDt25(vehicleModel, value, data.getId());
                } else {
                    status = getStatusValue(vehicleModel, value, Constants.AvailableFeatures.GEN2WLONLY);
                }
                break;

            case VehicleProxy.DRL_MENU_ENABLE:
                status = getDrlMenuEnable(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.TWILIGHT_SENSOR:
                status = getTwilightSensor(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.HEADLAMP_DELAY_FEATURE:
                status = getHeadLampDelayFeature(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.BLIND_SPOT_MONITORING:
                status = getBlindSpotMonitoring(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.PASSIVE_ENTRY_MENU:
                if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                        && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
                    status = getPassiveEntryMenuStatusDT25(vehicleModel, value, data.getId());
                } else {
                    status = getStatusValue(vehicleModel, value, Constants.AvailableFeatures.GEN2ONLY);
                }
                break;

            case VehicleProxy.REMOTE_DOOR_UNLOCK_MENU:
                status = getRemoteDoorUnlockMenu(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.SOUND_HORN_REMOTE_START_MENU:
                status = getSoundhornRemoteStartMenu(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.HORN_CHIRP_MENU:
                status = getHornChirpMenu(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.AUTO_DOOR_UNLOCK_MENU:
                if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                        && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
                    status = getAutoDoorUnlockMenuDT25(vehicleModel, value, data.getId());
                } else {
                    status = getStatusValue(vehicleModel, value, Constants.AvailableFeatures.GEN2ONLY);
                }
                break;

            case VehicleProxy.FLASH_LIGHT_WITH_LOCK_MENU:
                if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                        && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
                    status = getFlashLightWitchLockMenuDT25(vehicleModel, value, data.getId());
                } else {
                    status = getStatusValue(vehicleModel, value, Constants.AvailableFeatures.GEN2ONLY);
                }
                break;

            case VehicleProxy.AHBM_FEATURE_MENU:
                if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                        && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
                    status = getAhbmFeatureMenuDt25(vehicleModel, value, data.getId());
                } else {
                    status = getStatusValue(vehicleModel, value, Constants.AvailableFeatures.GEN2ONLY);
                }
                break;

            case VehicleProxy.AMBIENT_LIGHTING_FUNCTION:
                status = getAmbientLightingFunction(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.FORWARD_COLLISION_MITIGATION:
                status = getForwardCollisionMitigation(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.AUTO_PARK_BRAKE_MENU:
                status = getAutoParkBrakeMenu(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.TRAFFIC_SIGN_RECOGNITION_MENU:
                status = getTrafficSignRecognitionMenu(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.LANE_ASSIST:
                status = getLaneAssist(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.AUTO_ON_COMFORT_MENU:
                status = getAutoMenu(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.DRIVER_DROWSY_ALERT:
                status = getDriverDrowsyAlert(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.AUTO_VEH_HOLD_MENU:
                status = getAutoMenu(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.INTELLIGENT_SPEED_FUNCTION_MENU:
                status = getIntelligentSpeedFunctionMenu(vehicleModel, value, data.getId());
                break;
            case VehicleProxy.MEMORY_SYSTEM:
                status = getMemorySystem(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.AUTO_POWER_FOLDING_MIRRORS:
                status = getAutoPowerFoldingMirrors(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.EASY_ENTRY_MENU:
                if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                        && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
                    status = getEasyEntryMenuStatusDT25(vehicleModel, value, data.getId());
                } else {
                    status = getStatusValue(vehicleModel, value, Constants.AvailableFeatures.GEN2WLONLY);
                }
                break;

            case VehicleProxy.COUNTRY_CODE:
                status = getCountryCode(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.GLOBAL_WINDOW_DOWN:
                status = getWindowWithkeyFob(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.HFRM_MODULE:
                status = getHfrmModule(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.HILL_START_MENU_PRESENCE:
                if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                        && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
                    status = getHillStartMenuStatusDT25(vehicleModel, value, data.getId());
                } else {
                    status = getStatusValue(vehicleModel, value, Constants.AvailableFeatures.GEN2WLONLY);
                }
                break;

            case VehicleProxy.CAN_NODE_90:
                status = getStatusValue(vehicleModel, value, Constants.AvailableFeatures.GEN2WLONLY);
                break;

            case VehicleProxy.PADDLE_SHIFTER_MENU:
                if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                        && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
                    status = getPaddleShifterMenuValueDT25(vehicleModel, value, data.getId());
                } else {
                    status = getStatusValue(vehicleModel, value, Constants.AvailableFeatures.GEN2WLONLY);
                }
                break;

            case VehicleProxy.CAN_NODE_69:
                if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                        && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
                    status = getPowerLiftGateValueDT25(vehicleModel, value, data.getId());
                } else {
                    status = getStatusValue(vehicleModel, value, Constants.AvailableFeatures.GEN2WLONLY);
                }
                break;

            case VehicleProxy.STEERING_CUSTOMER_SETTINGS:
                status = getStatusValue(vehicleModel, value, Constants.AvailableFeatures.GEN2WLONLY);
                break;

            case VehicleProxy.CAN_NODE_27:
                if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                        && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
                    status = getSuspensionAutoEntryStatusDT25(vehicleModel, value, data.getId());
                } else {
                    status = getStatusValue(vehicleModel, value, Constants.AvailableFeatures.GEN2WLONLY);
                }
                break;

            case VehicleProxy.SELECTABLE_TIRE_FILL_ALERT:
                if (isDT25VehicleModel(vehicleModel)) {
                    status = getSelectableTireFillAlertDT25(vehicleModel, value, data.getId());
                } else {
                    status = getStatusValue(vehicleModel, value, Constants.AvailableFeatures.GEN2WLONLY);
                }
                break;

            case VehicleProxy.READY_TO_DRIVE_MENU:
                status = getStatusValue(vehicleModel, value, Constants.AvailableFeatures.GEN2WLONLY);
                break;

            case VehicleProxy.CAN_NODE_79:
                status = getStatusValue(vehicleModel, value, Constants.AvailableFeatures.GEN2WLONLY);
                break;

            case VehicleProxy.HYBRID_TYPE:
                status = getHybridType(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.CAN_NODE_98:
                status = getCanNode98(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.PROJECTION_MODE_SELECTION:
                status = getProjectionModeSelection(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.FORWARD_FACING_CAMERA:
                status = getForwardFacingCamera(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.SURROUND_VIEW_CAMERA:
                status = getSurroundViewCamera(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.CAN_NODE_50:
                status = getGen2ComfortStatus(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.CVPAM_PRESENCE:
                status = getCameraStatus(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.MARKET_AREA:
                status = getVirtualWallStatus(vehicleModel, value, data.getId());
                break;
            case VehicleProxy.EOLRESET:
                status = getLofcStatus();
                break;
            case VehicleProxy.CAN_NODE_35:
                status = getTbmStatus(vehicleModel, value, data.getId());
                break;
            case VehicleProxy.TILT_IN_REVERSE_MIRROR:
                status = getTiltReverseMirrorStatus(vehicleModel, value, data.getId());
                break;
            case VehicleProxy.HEADLAMP_ON_WITH_WIPER:
                status = getHeadlightWithWipresStatus(vehicleModel, value, data.getId());
                break;
            case VehicleProxy.PARKSENSE_CAMERA_VIEW:
                status = getParkSenseEventBasedCameraViewSetting(vehicleModel, value, data.getId());
                break;
            case VehicleProxy.COMPASS_DISPLAY:
                status = getCompassIconStatusDT25(vehicleModel, value, data.getId());
                break;
            case VehicleProxy.EC_MIRROR:
                status = getMirrorAutoDimDT25(vehicleModel, value, data.getId());
                break;
            case VehicleProxy.CONNECTED_SERVICES_PRESENCE:
                status = getFotaFunction(vehicleModel, value, data.getId());
                break;
            case VehicleProxy.TRAILER_HITCH_ASSIST_PRESENCE:
                status = getTrailerHitchAssist(vehicleModel, value, data.getId());
                break;
            case VehicleProxy.BODY_TYPES:
                status = getBedLoweringMode(vehicleModel, value, data.getId());
                break;
            default:
                TraceLog.log(Log.DEBUG, TAG, "Invalid condition");
                break;
        }

        TraceLog.log(TAG, "FeatureId: " + data.getId() + " Proxy: " + data.getProxi()
                + "--Value: " + value + " Status: " + status);
        mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS, status);
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param bodyTypes    :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of trailer hitch assist
     */
    protected boolean getBedLoweringMode(String vehicleModel, int bodyTypes, int featureId) {
        boolean returnValue = false;
        if (isDT25VehicleModel(vehicleModel)) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_BED_LOWERING_MODE.getFeatureId()) {
                int canNode27 = mFeatureSetUtils.readConfig(VehicleProxy.CAN_NODE_27);
                if (canNode27 == FeatureAvailability.PRESENT
                        && (bodyTypes == Constants.BodyTypes.TYPE_1
                        || bodyTypes == Constants.BodyTypes.TYPE_4)) {
                    returnValue = true;
                } else {
                    returnValue = false;
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, featureId);
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL, vehicleModel);
        }
        return returnValue;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of trailer hitch assist
     */
    protected boolean getTrailerHitchAssist(String vehicleModel, int value, int featureId) {
        boolean returnValue = false;
        if (featureId == FeatureSet.FEATURE_TRAILER_HITCH_ASSIST.getFeatureId()) {
            int trailerReverseSteeringPresence =
                    mFeatureSetUtils.readConfig(VehicleProxy.TRAILER_REVERSE_STEERING_PRESENCE);
            int surroundViewCamera = mFeatureSetUtils.readConfig(VehicleProxy.SURROUND_VIEW_CAMERA);
            int canNode24 = mFeatureSetUtils.readConfig(VehicleProxy.CAN_NODE_24);
            int rearViewCamera = mFeatureSetUtils.readConfig(VehicleProxy.REAR_VIEW_CAMERA);
            if (isDT25VehicleModel(vehicleModel)) {
                if (rearViewCamera == FeatureAvailability.PRESENT
                        && canNode24 == FeatureAvailability.PRESENT
                        && trailerReverseSteeringPresence == FeatureAvailability.PRESENT
                        && value == FeatureAvailability.PRESENT
                        && surroundViewCamera == FeatureAvailability.ABSENT) {
                    returnValue = true;
                } else {
                    returnValue = false;
                }
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return returnValue;
    }


    /**
     * @param data         : Feature data
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @return boolean : status
     * @brief Method to get availability status of each PNetPROXI
     */
    protected boolean getPNetVehicleModelStatus(FeatureData data, int value, String vehicleModel) {
        boolean status = false;  //Default value is false in case of invalid condition

        mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS_FEATURE_ID, data
                .getId());
        mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS_PROXI, data
                .getProxi());
        mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS_VALUE, value);
        switch (data.getProxi()) {

            case VehicleProxy.DEFAULT_ALWAYS_FALSE:
                status = false;
                break;

            case VehicleProxy.DEFAULT_ALWAYS_TRUE:
                status = true;
                break;
            //Camera Features//
            case Constants.PNetVehicleProxy.CHMSL_CAMERA:
                status = getChmslcamereStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.FULL_CENTRAL_VISION_PROCESSING:
                status = getTrgCameraStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.OFF_ROAD_CAMERA:
                status = getForwardFacingCameraStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.DIGITAL_CHMSL_CAMERA:
                status = getDigitalChmslCameraStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.PROXI_CAMERA_APP_PRESENT:
                status = getCameraAppStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.TRAILER_REVERSE_GUIDANCE:
                status = getTrGCameraStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.TGWM:
                status = getTgwmStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.REAR_VIEW_CAMERA:
                status = getBackupCamStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.DGTL_RVC_PRSNT:
                status = getAuxCam1Status(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.AUXILIARY_TRAILER_CAMERA:
                status = getAuxCam2Status(vehicleModel, value, data.getId());
                break;
            //Media Features//
            case Constants.PNetVehicleProxy.DAB_DMB_PRESENT:
                status = getDabStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.USB_PRESENCE:
                status = getUsbStatus(vehicleModel, value, data.getId());
                break;
            case Constants.PNetVehicleProxy.AUX_PRESENCE:
                status = getAuxCableStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.ANTENNA_TYPE:
                status = getFm2RadioStatus(vehicleModel, value, data.getId());
                break;
            //Vehicle Features//
            case Constants.PNetVehicleProxy.CSWM:
                status = getDriverHeatedSeatStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.FRONT_VENTED_SEATS_PRESENT:
                status = getDriverVentedSeatStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.SELECTABLE_TIRE_FILL_ALERT:
                status = getSelectableTireFillAlertStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.EPB_SERVICE_MODE_CUSTOMER_SETTINGS_MENU:
                status = getEpbMaintenanceMenuStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.RAIN_SENSITIVE_WIPERS_CUSTOMER_SETTINGS_MENU:
                status = getRainSensorStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.AUTO_DOOR_LOCK_CUSTOMER_SETTINGS_MENU:
                status = getAutoDoorLockStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.CONSUMPTION_UNIT_CUSTOMER_SETTINGS_MENU:
                status = getConsumptionUnitStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.DISTANCE_UNIT_CUSTOMER_SETTINGS_MENU:
                status = getDistanceUnitStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.TEMPERATURE_UNIT_CUSTOMER_SETTINGS_MENU:
                status = getTemperatureUnitStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.SPEED_UNIT_CUSTOMER_SETTINGS_MENU:
                status = getSpeedUnitStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.DAYTIME_RUNNING_LIGHTS_CUSTOMER_SETTINGS_PRESENT:
                status = getDayTimeRunningLightStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.HEADLAMP_OFF_DELAY_CUSTOMER_SETTINGS_MENU:
                status = getHeadlampOffStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.BLIND_SPOT_ALERT_CUSTOMER_SETTINGS_MENU:
                status = getBlindSpotAlertStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.PASSIVE_ENTRY_CUSTOMER_SETTINGS_MENU:
                status = getPassiveEntryStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.RKE_UNLOCK_CUSTOMER_SETTINGS_MENU:
                status = getRkeUnlockStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.SOUND_HORN_WITH_REMOTE_START_CUSTOMER_SETTINGS_MENU:
                status = getHornWithRemoteStartStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.SOUND_HORN_WITH_REMOTE_LOCK_CUSTOMER_SETTINGS_MENU:
                status = getSoundHornWithLockStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.AUTO_DOOR_UNLOCK_CUSTOMER_SETTINGS_MENU:
                status = getAutoDoorUnlockStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.FLASH_LAMPS_WITH_LOCK_CUSTOMER_SETTINGS_MENU:
                status = getFlashLampWithLockStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.AUTO_HIGH_BEAM_CUSTOMER_SETTINGS_MENU:
                status = getAutoHighBeamStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.AUTO_PARK_CUSTOMER_SETTINGS_MENU:
                status = getAutoParkBreakStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.POWER_UNIT_CUSTOMER_SETTINGS_MENU:
                status = getPowerUnitStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.TORQUE_UNIT_CUSTOMER_SETTINGS_MENU:
                status = getTorqueUnitStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.RKE_LINKED_TO_MEMORY_CUSTOMER_SETTINGS_MENU:
                status = getrkelinkedstatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.HEADLAMPS_ON_WITH_WIPER_CUSTOMER_SETTINGS_MENU:
                status = getHeadLampsOnStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.EASY_EXIT_SEAT_CUSTOMER_SETTINGS_MENU:
                status = getEasyExitSeatMenu(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.POWER_ACCESSORY_DELAY_CUSTOMER_SETTINGS_MENU:
                status = getEngineOffStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.HILL_START_ASSIST_CUSTOMER_SETTINGS_PRESENT:
                status = getHillStartAssistStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.ILLUMINATED_APPROACH_CUSTOMER_SETTINGS_MENU:
                status = getIlluminatedApproachStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.TIRE_JACK_MODE_CUSTOMER_SETTINGS_MENU:
                status = getTireJackModeStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.AIR_SUSPENSION_WARNING_CUSTOMER_SETTINGS_MENU:
                status = getAirSuspensionWarningStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.TILT_MIRROR_IN_REVERSE_CUSTOMER_SETTINGS_MENU:
                status = getTiltMirrorInReverseStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.TIRE_FILL_ALERT_CUSTOMER_SETTINGS_MENU:
                status = getTireFillAlertStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.FLASH_LIGHTS_WITH_REMOTE_LOWER_LOCK_CUSTOMER_SETTINGS_MENU:
                status = getTyrePressureUnitStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.PRESSURE_UNIT_CUSTOMER_SETTINGS_MENU:
                status = getTyrePressureUnitStatus(vehicleModel, value, data.getId());
                break;
            //Screen off Feature//
            case Constants.PNetVehicleProxy.DSP_SK_PRESENT:
                status = getScreenOffStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.HEATED_STEERING_WHEEL_PRESENT:
                status = getHeatedSteeringWheelStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.ICS_I:
                status = getComfortStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.BLM_PRSNT_BED_LOWERING_MODE_SOFTKEY_PRESENT:
                status = getBedLoweringModeStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.DEFROST_MODE_AND_HEATED_MIRRORS_PRESENT:
                status = getRearDefrostStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.HVAC_CONFIGURATION:
                status = getHvacStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.DISPLAY_COMPASS_HEADING_PRESENT:
                status = getCompassIconStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.POWER_LIFTGATE_CHIME_CUSTOMER_SETTINGS_MENU:
                status = getPowerLiftGateChime(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.HANDS_FREE_LIFTGATE_CUSTOMER_SETTINGS_MENU:
                status = getHandsFreeLiftGate(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.EOLRESET:
                status = getLofcStatusGen3();
                break;
            case Constants.PNetVehicleProxy.ME_SDARS_PRESENCE:
                status = getSiriusSxmStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.TBM_SECOND_GENERATION:
                status = gettbm(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.HVAC_R:
                status = getHvacRStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.PEDESTRIAN_EMERGENCY_BRAKING:
                status = getPedestraianEmergencyStatus(vehicleModel, value, data.getId());
                break;
            case VehicleProxy.CONNECTED_SERVICES_PRESENCE:
                status = getFotaFunction(vehicleModel, value, data.getId());
                break;
            case Constants.PNetVehicleProxy.SURROUND_VIEW_CAMERA_DELAY_CUSTOMER_SETTING_MENU:
                status = getSurroundViewCameraDelay(vehicleModel, value, data.getId());
                break;
            case Constants.PNetVehicleProxy.REAR_VIEW_CAMERA_GRIDLINES_CUSTOMER_SETTINGS_MENU:
                status = getBackupCameraDynamicGuidelines(vehicleModel, value, data.getId());
                break;
            case Constants.PNetVehicleProxy.REAR_CARGO_GUIDANCE_LIGHTS_ENABLE_DISABLE_CUSTOMER_SETTINGS_MENU:
                status = getAnalogChmslGuidelines(vehicleModel, value, data.getId());
                break;
            case Constants.PNetVehicleProxy.SURROUND_VIEW_CAMERA_GRIDLINES_CUSTOMER_SETTING_MENU:
                status = getgetSurroundViewCameraGuidelines(vehicleModel, value, data.getId());
                break;
            case Constants.PNetVehicleProxy.FORWARD_FACING_CAMERA_GRIDLINES:
                status = getForwardFacingCameraGuidelines(vehicleModel, value, data.getId());
                break;
            case Constants.PNetVehicleProxy.INTERIOR_EC_MIRROR_PRESENT:
                status = getMirrorDimStatus(vehicleModel, value, data.getId());
                break;
            case Constants.PNetVehicleProxy.CONTROLS:
                status = getControlStatus(vehicleModel, value, data.getId());
                break;
            case Constants.PNetVehicleProxy.POWER_FOLDING_MIRROR_CUSTOMER_SETTINGS_MENU:
                status = getAutoFoldmirrorFunction(vehicleModel, value, data.getId());
                break;
            case Constants.PNetVehicleProxy.PADDLE_SHIFTER_CUSTOMER_SETTINGS_MENU:
                status = getPaddleShifterMenu(vehicleModel, value, data.getId());
                break;

            case Constants.VehicleProxy.DEFAULT_VALUE:
                status = getPNetDefaultBooleanValue(vehicleModel, value, data.getId());
                break;

            default:
                TraceLog.log(Log.DEBUG, TAG, "Invalid condition");
                break;
        }
        TraceLog.log(TAG, "FeatureId: " + data.getId() + " Proxy: " + data.getProxi()
                + "--Value: " + value + " Status: " + status);
        mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS, status);
        return status;
    }

    /**
     * @param data         : Feature data
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @return int : proxi value as int
     * @brief Method to get value of each PROXI with return type as int
     */
    protected int getPNetIntegerValue(FeatureData data, int value, String vehicleModel) {
        int returnValue = DEFAULT_VALUE;  //Default value is 0 in case of invalid condition

        mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS_FEATURE_ID, data
                .getId());
        mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS_PROXI, data
                .getProxi());
        mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS_VALUE, value);

        switch (data.getProxi()) {

            case Constants.PNetVehicleProxy.DESTINATION:
                if (data.getId() == FeatureSet.FEATURE_PHONE_MARKETAREA.getFeatureId()) {
                    returnValue = getDestinationRegion(value);
                } else if (data.getId() == FeatureSet.FEATURE_VEHICLE_GEOGRAPHICAL_REGION.getFeatureId()) {
                    returnValue = getGeographicalRegion(vehicleModel, value, data.getId());
                } else if (data.getId() == FeatureSet.FEATURE_MEDIA_RADIO_TUNER_CONFIGURATION.getFeatureId()) {

                    if (value == Constants.CountryCode.BOLIVIA) {
                        returnValue = Constants.RadioTunerConfiguration.S_AMERICA;
                    } else if (value == Constants.CountryCode.UNITED_ARAB_EMIRATES) {
                        returnValue = Constants.RadioTunerConfiguration.UAE;
                    } else if (value == Constants.CountryCode.SAUDI_ARABIA) {
                        returnValue = Constants.RadioTunerConfiguration.SAUDI_ARABIA;
                    } else {
                        returnValue = getIntegerRadioTuner(value);
                    }


                } else {
                    mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, data.getId());
                }
                break;
            case Constants.PNetVehicleProxy.FORWARD_COLLISION_WARNING_AND_BRAKE_CUSTOMER_SETTINGS_MENU:
                returnValue = getFcwBrakeCustomerSettingsIntStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.FORWARD_COLLISION_WARNING_CUSTOMER_SETTINGS_MENU:
                returnValue = getFcwCustomerSettingsIntegerStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.TRAILER_TYPE_CUSTOMER_SETTINGS_MENU:
                returnValue = getTrailerTypeIntegerStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.TRAILER_NAME_CUSTOMER_SETTINGS_PRESENT:
                returnValue = getTrailerNameIntegerStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.TRAILER_SELECTED_CUSTOMER_SETTINGS_MENU:
                returnValue = getTrailerSelectedIntegerStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.WHEEL_ALIGNMENT_CUSTOMER_SETTINGS_MENU:
                returnValue = getWheelAlignmentModeIntegerStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.TRANSPORT_MODE_CUSTOMER_SETTINGS_MENU:
                returnValue = getTransportModeIntegerStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.ADAPTIVE_FRONT_LIGHTING_SYSTEM_CUSTOMER_SETTINGS_PRESENT:
                returnValue = getFrontLightingIntegerStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.POWER_SIDE_STEP_CUSTOMER_SETTINGS_MENU:
                returnValue = getPowerSideStepIntegerStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.FUEL_SAVER_CUSTOMER_SETTINGS_MENU:
                returnValue = getFuelSaverDisplayIntegerStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.AUTOMATIC_AERO_MODE_CUSTOMER_SETTINGS_MENU:
                returnValue = getAutomaticAeroModeIntegerStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.SOUND_HORN_WITH_REMOTE_LOWER_CUSTOMER_SETTINGS_MENU:
                returnValue = getSoundHornLowerLockIntegerStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.FLASH_LIGHTS_WITH_REMOTE_LOWER_LOCK_CUSTOMER_SETTINGS_MENU:
                returnValue = getFlashLightsCustomerSettingsIntegerStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.INTERIOR_EC_MIRROR_PRESENT:
                returnValue = getEcMirrorAutoDimIntegerStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.SHOW_PHONE_INFORMATION_IN_CLUSTER_ENABLED:
                returnValue = getShowPhoneInfoIntegerStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.REAR_CARGO_GUIDANCE_LIGHTS_ENABLE:
                returnValue = getRcGuidanceLightsIntegerStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.AUTOMATIC_SIDE_STEP_CSM:
                returnValue = getAutomaticSideStepIntegerStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.ITBM:
                returnValue = getTrailerTirePressureIntegerStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.LANE_DEPARTURE_WARNING_CUSTOMER_SETTINGS_MENU:
                returnValue = getLaneDepStatus(vehicleModel, value, data.getId());
                break;

            case Constants.VehicleProxy.DEFAULT_VALUE:
                returnValue = getPNetDefaultValue(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.HEADREST_PRESENT:
                returnValue = getHeadrest(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.FRONT_VENTED_SEATS_PRESENT:
                returnValue = getVentedSeatIntegerStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.HEATED_STEERING_WHEEL_PRESENT:
                returnValue = getHeatedSteeringWheelIntegerStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.AUTO_ON_DRIVER_COMFORT_CUSTOMER_SETTINGS_MENU:
                returnValue = getAutoOnDriverStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.TRAILER_LENGTH_BLIND_SPOT_CUSTOMER_SETTINGS_MENU:
                returnValue = getTrailerLengthIntegerStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.CSWM:
                returnValue = getHeatedSeatIntegerStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.LANE_DEPARTURE_TORQUE_CUSTOMER_SETTINGS_MENU:
                returnValue = getLaneSenseStrengthStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.MODEL_YEAR:
                returnValue = getIntegerIntialYear(vehicleModel, value, data.getId());
                break;

            //cacss-3815//

            case Constants.PNetVehicleProxy.HANDS_FREE_SLIDING_DOOR_CUSTOMER_SETTINGS_MENU:
                returnValue = getIntegerPnetStatus_Ru(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.SLIDING_DOOR_ALERT_CUSTOMER_SETTINGS_MENU:
                returnValue = getIntegerPnetStatus_Ru(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.FLASH_LAMPS_WITH_SLIDING_DOOR_CUSTOMER_SETTINGS_MENU:
                returnValue = getIntegerPnetStatus_Ru(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.TEEN_KEY_FCW_SENSITIVITY_CUSTOMER_SETTINGS_MENU:
                returnValue = getIntegerPnetStatus_Ru(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.TEEN_KEY_FCW_BRAKING_CUSTOMER_SETTINGS_MENU:
                returnValue = getIntegerPnetStatus_Ru(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.TEEN_KEY_BLIND_SPOT_CUSTOMER_SETTINGS_MENU:
                returnValue = getIntegerPnetStatus_Ru(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.TEEN_KEY_FUEL_POP_UP_CUSTOMER_SETTINGS_MENU:
                returnValue = getIntegerPnetStatus_Ru(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.TEEN_KEY_EARLY_FUEL_WARNING_CUSTOMER_SETTINGS_MENU:
                returnValue = getIntegerPnetStatus_Ru(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.TEEN_KEY_MAX_SPEED_CUSTOMER_SETTINGS_MENU:
                returnValue = getPnetIntegerKeySenseSpeedStatus(vehicleModel, value, data.getId());
                break;

            case Constants.PNetVehicleProxy.THIRD_ROW_LOCK_CSO:
                returnValue = getIntegerPnetStatus_Ru(vehicleModel, value, data.getId());
                break;
            case Constants.PNetVehicleProxy.FOA_PRESENCE:
                returnValue = getRearSeatReminderAlert(vehicleModel, value, data.getId());
                break;
            case Constants.PNetVehicleProxy.US_METRIC_CUSTOMER_SETTINGS_MENU:
                returnValue = getIntegerUnitSetStatus(vehicleModel, value, data.getId());
                break;
            case Constants.PNetVehicleProxy.UNIQUE_CORE_STEERING_WHEEL:
                returnValue = getUniqueCoreSteeringWheel(vehicleModel, value, data.getId());
                break;
            case Constants.PNetVehicleProxy.SIGNATURE_CSO:
                returnValue = getSignatureLighting(vehicleModel, value, data.getId());
                break;
            default:
                TraceLog.log(Log.DEBUG, TAG, "Invalid condition");
                break;
        }
        mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS, returnValue);
        return returnValue;
    }


    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param featureId    : feature id
     * @return int : returnValue
     * @brief Method to get value of each features with no proxi
     */
    protected int getPNetDefaultValue(String vehicleModel, int value, int featureId) {
        int returnValue = DEFAULT_VALUE;
        if (featureId == FeatureSet.FEATURE_IPC_TYPE.getFeatureId()) {
            returnValue = DEFAULT_VALUE_NINE;
        } else {
            TraceLog.log(Log.DEBUG, TAG, Constants.LOG_FEATURE_ID + featureId);
        }
        return returnValue;
    }


    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get the status value of comfort feature
     */
    public boolean getComfortStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        int hvacConfig = mFeatureSetUtils
                .readConfig(Constants.PNetVehicleProxy.HVAC_CONFIGURATION);
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)) {

            if (value == Constants.CameraConstants.SET
                    && hvacConfig == Constants.HvacConstants.DUAL_ZONE_ATC) {
                status = true;
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS)) {
            if (value == Constants.CameraConstants.SET
                    && (hvacConfig == Constants.HvacConstants.SINGLE_ZONE_MTC
                    || hvacConfig == Constants.HvacConstants.DUAL_ZONE_ATC)) {
                status = true;
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RU)) {
            if (value == Constants.CameraConstants.SET
                    && (hvacConfig == Constants.HvacConstants.DUAL_ZONE_MTC
                    || hvacConfig == Constants.HvacConstants.DUAL_ZONE_MTC_REAR
                    || hvacConfig == Constants.HvacConstants.DUAL_ZONE_ATC_REAR)) {
                status = true;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get the status value of Bed Lowering Mode feature
     */
    private boolean getBedLoweringModeStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS)) {
            if (value == Constants.CameraConstants.SET) {
                status = true;

            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get the status value of rear Defrost Mode feature
     */
    private boolean getRearDefrostStatus(String vehicleModel, int value, int id) {
        boolean status = true;

        if (value == Constants.RearCameraConstants.NONE) {
            status = false;
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, vehicleModel + id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get the status value of HVAC proxi
     */
    public boolean getHvacStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (id == FeatureSet.FEATURE_VEHICLE_PASSENGER_TEMPERATURE.getFeatureId()) {
            if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS)) {
                if (value == Constants.HvacConstants.DUAL_ZONE_ATC) {
                    status = true;
                }
            } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RU)) {
                status = true;
            } else if (value == Constants.HvacConstants.DUAL_ZONE_ATC
                    || value == Constants.HvacConstants.DUAL_ZONE_ATC_REAR) {
                status = true;
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, vehicleModel + id);
            }
        } else if (id == FeatureSet.FEATURE_VEHICLE_SYNC.getFeatureId()) {
            if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS)) {
                if (value == Constants.HvacConstants.DUAL_ZONE_ATC) {
                    status = true;
                }
            } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RU)) {
                status = true;
            } else if (value == Constants.HvacConstants.SINGLE_ZONE_MTC
                    || value == Constants.HvacConstants.SINGLE_ZONE_ATC
                    || value == Constants.HvacConstants.SNA) {
                status = false;
            } else {
                status = true;
            }
        } else if (id == FeatureSet.FEATURE_VEHICLE_AUTO_TEMPERATURE.getFeatureId()) {
            if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS)) {
                if (value == Constants.HvacConstants.DUAL_ZONE_ATC) {
                    status = true;
                }
            } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RU)) {
                if (value == Constants.HvacConstants.SINGLE_ZONE_ATC
                        || value == Constants.HvacConstants.DUAL_ZONE_ATC
                        || value == Constants.HvacConstants.DUAL_ZONE_ATC_REAR) {
                    status = true;
                }
            } else {
                status = true;
            }
        } else if (id == FeatureSet.FEATURE_REAR_ZONE_TEMPERATURE.getFeatureId()) {
            int hvacR = mFeatureSetUtils
                    .readConfig(Constants.PNetVehicleProxy.HVAC_R);
            if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RU)) {
                if ((value == Constants.HvacConstants.SINGLE_ZONE_MTC_REAR
                        || value == Constants.HvacConstants.DUAL_ZONE_MTC_REAR
                        || value == Constants.HvacConstants.DUAL_ZONE_ATC_REAR)
                        && hvacR == Constants.CameraConstants.SET) {
                    status = true;

                }
            }
        } else if (id == FeatureSet.FEATURE_VEHICLE_REAR_AUTO_TEMPERATURE.getFeatureId()) {
            if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RU)) {
                int hvacR = mFeatureSetUtils
                        .readConfig(Constants.PNetVehicleProxy.HVAC_R);
                if (value == Constants.HvacConstants.DUAL_ZONE_ATC_REAR
                        && hvacR == Constants.CameraConstants.SET) {
                    status = true;
                }
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get the status value of Compass icon
     */
    private boolean getCompassIconStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (value == Constants.CameraConstants.SET) {
            status = true;
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, vehicleModel + id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PNetPROXI with return type as boolean
     */
    protected boolean getChmslcamereStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        int digitalChmslCamera = mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.DIGITAL_CHMSL_CAMERA);
        int fullCentralVision = mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FULL_CENTRAL_VISION_PROCESSING);
        int trscm = mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.PROXI_TRSCM);
        int rearViewCamera = mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.REAR_VIEW_CAMERA);
        int cvpm = mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CVPM);
        if (id == FeatureSet.FEATURE_CAMERA_CHMSL_CAMERE.getFeatureId()) {
            if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)) {
                if ((digitalChmslCamera == Constants.CameraConstants.SET
                        && rearViewCamera == Constants.CameraConstants.NOT_SET
                        && fullCentralVision == Constants.CameraConstants.SET
                        && cvpm == Constants.CameraConstants.SET)
                        || (value == Constants.CameraConstants.SET
                        && trscm == Constants.CameraConstants.NOT_SET)) {
                    status = true;
                } else {
                    mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, vehicleModel + id);
                }
            }
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PNetPROXI with return type as boolean
     */
    protected boolean getTrgCameraStatus(String vehicleModel, int value, int id) {
        boolean status = false;

        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS)) {
            if (id == FeatureSet.FEATURE_CAMERA_TRG_CAMERA.getFeatureId()
                    || id == FeatureSet.FEATURE_CAMERA_FORWARD_FACING.getFeatureId()
                    || id == FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA_DELAY.getFeatureId()
                    || id == FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA_GUIDELINES.getFeatureId()
                    || id == FeatureSet.FEATURE_CAMERA_FORWARD_FACING_CAMERA_GUIDELINES.getFeatureId()) {
                if (value == Constants.CameraConstants.SET) {
                    status = true;
                }
            } else if (id == FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId()) {
                int rearViewCamera = mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.REAR_VIEW_CAMERA);
                int dgtlRvc = mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.DGTL_RVC_PRSNT);
                int cvpm = mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CVPM);
                if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)) {
                    if (value == Constants.CameraConstants.SET
                            && cvpm == Constants.CameraConstants.SET
                            && rearViewCamera == Constants.CameraConstants.NOT_SET
                            && dgtlRvc == Constants.RvcConstants.DIGITAL) {
                        status = true;
                    }
                } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)) {
                    if (value == Constants.CameraConstants.SET
                            && cvpm == Constants.CameraConstants.SET
                            && rearViewCamera == Constants.CameraConstants.NOT_SET) {
                        status = true;
                    }
                } else {
                    if (value == Constants.CameraConstants.SET
                            && rearViewCamera == Constants.CameraConstants.NOT_SET) {
                        status = true;
                    }
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, id);
            }
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PNetPROXI with return type as boolean
     */
    protected boolean getForwardFacingCameraStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (id == FeatureSet.FEATURE_CAMERA_FORWARD_FACING.getFeatureId()) {
            int fullCentralVision = mFeatureSetUtils
                    .readConfig(Constants.PNetVehicleProxy.FULL_CENTRAL_VISION_PROCESSING);
            if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS)) {
                if (value == Constants.CameraConstants.SET
                        && fullCentralVision == Constants.CameraConstants.SET) {
                    status = true;
                }
            } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                    || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)) {
                int cvpm = mFeatureSetUtils
                        .readConfig(Constants.PNetVehicleProxy.CVPM);
                int rearViewCamera = mFeatureSetUtils
                        .readConfig(Constants.PNetVehicleProxy.REAR_VIEW_CAMERA);
                if (value == Constants.CameraConstants.SET
                        && rearViewCamera == Constants.CameraConstants.NOT_SET
                        && fullCentralVision == Constants.CameraConstants.SET
                        && cvpm == Constants.CameraConstants.SET
                ) {
                    status = true;
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, id);
            }
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PNetPROXI with return type as boolean
     */
    protected boolean getDigitalChmslCameraStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        int fullCentralVision = mFeatureSetUtils
                .readConfig(Constants.PNetVehicleProxy.FULL_CENTRAL_VISION_PROCESSING);
        int chmslCamera = mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CHMSL_CAMERA);
        int trscm = mFeatureSetUtils
                .readConfig(Constants.PNetVehicleProxy.PROXI_TRSCM);
        int rearViewCamera = mFeatureSetUtils
                .readConfig(Constants.PNetVehicleProxy.REAR_VIEW_CAMERA);
        int cvpm = mFeatureSetUtils
                .readConfig(Constants.PNetVehicleProxy.CVPM);
        if (id == FeatureSet.FEATURE_CAMERA_CARGO_CAM.getFeatureId()) {
            if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)) {
                if ((rearViewCamera == Constants.CameraConstants.NOT_SET
                        && fullCentralVision == Constants.CameraConstants.SET
                        && cvpm == Constants.CameraConstants.SET
                        && value == Constants.CameraConstants.SET)
                        || (chmslCamera == Constants.CameraConstants.SET
                        && trscm == Constants.CameraConstants.NOT_SET)) {
                    status = true;
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, id);
            }

        } else if (id == FeatureSet.FEATURE_CAMERA_CHMSL_CAMERE_GUIDELINES.getFeatureId()) {
            if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)) {
                if (value == Constants.CameraConstants.SET
                        && rearViewCamera == Constants.CameraConstants.NOT_SET
                        && cvpm == Constants.CameraConstants.SET
                        && fullCentralVision == Constants.CameraConstants.SET) {
                    status = true;
                } else {
                    mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, vehicleModel + id);
                }
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_IS_AVAILABLE_FEATURE_ID, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of Mirror view camera with return type as boolean
     */
    protected boolean getCameraAppStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (id == FeatureSet.FEATURE_CAMERA_CAM_APP.getFeatureId()
                || id == FeatureSet.FEATURE_CAMERA_VEHICLE_CAMERAS.getFeatureId()) {
            if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)
                    || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)) {
                if (value == Constants.CameraConstants.SET) {
                    status = true;
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, id);
            }
        } else if (id == FeatureSet.FEATURE_CAMERA_MIRROR_VIEW.getFeatureId()) {
            if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)) {


                if (value == Constants.CameraConstants.SET) {
                    status = true;
                }

            } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)) {
                int fullCentralVision = mFeatureSetUtils
                        .readConfig(Constants.PNetVehicleProxy.FULL_CENTRAL_VISION_PROCESSING);
                int trailerReverseGuidance = mFeatureSetUtils
                        .readConfig(Constants.PNetVehicleProxy.TRAILER_REVERSE_GUIDANCE);
                int rearViewCamera = mFeatureSetUtils
                        .readConfig(Constants.PNetVehicleProxy.REAR_VIEW_CAMERA);
                int cvpm = mFeatureSetUtils
                        .readConfig(Constants.PNetVehicleProxy.CVPM);
                if (fullCentralVision == Constants.CameraConstants.SET
                        && rearViewCamera == Constants.CameraConstants.NOT_SET
                        && cvpm == Constants.CameraConstants.SET
                        && trailerReverseGuidance == Constants.CameraConstants.SET) {
                    status = true;
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, id);
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PNetPROXI with return type as boolean
     */
    protected boolean getTrGCameraStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)) {
            int fullCentralVision = mFeatureSetUtils
                    .readConfig(Constants.PNetVehicleProxy.FULL_CENTRAL_VISION_PROCESSING);
            int rearViewCamera = mFeatureSetUtils
                    .readConfig(Constants.PNetVehicleProxy.REAR_VIEW_CAMERA);
            int cvpm = mFeatureSetUtils
                    .readConfig(Constants.PNetVehicleProxy.CVPM);
            if (value == Constants.CameraConstants.SET
                    && rearViewCamera == Constants.CameraConstants.NOT_SET
                    && fullCentralVision == Constants.CameraConstants.SET
                    && cvpm == Constants.CameraConstants.SET) {
                status = true;
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, vehicleModel + id);
            }
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PNetPROXI with return type as boolean
     */
    protected boolean getTgwmStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)) {
            int rearViewCamera = mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.REAR_VIEW_CAMERA);
            if (value == Constants.CameraConstants.SET
                    && rearViewCamera == Constants.CameraConstants.NOT_SET) {
                status = true;
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
            }
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PNetPROXI with return type as boolean
     */
    protected boolean getBackupCamStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (id == FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_DELAY.getFeatureId()) {
            int rearviewCameraDelayCustomerSettingsMenu = mFeatureSetUtils
                    .readConfig(Constants.PNetVehicleProxy
                            .REAR_VIEW_CAMERA_DELAY_CUSTOMER_SETTINGS_MENU);
            if (value == Constants.CameraConstants.SET
                    && rearviewCameraDelayCustomerSettingsMenu == Constants.CameraConstants.SET) {
                status = true;
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, vehicleModel + id);
            }
        } else if (id == FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_GUIDELINES.getFeatureId()) {
            if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)
                    || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)) {
                int digitalRvcPresent = mFeatureSetUtils
                        .readConfig(Constants.PNetVehicleProxy.DGTL_RVC_PRSNT);
                if (value == Constants.CameraConstants.SET
                        && digitalRvcPresent == Constants.RvcConstants.DIGITAL) {
                    status = true;
                }
            } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RU)) {
                int cameraGridlinesCustomerSettingsMenu = mFeatureSetUtils
                        .readConfig(Constants.PNetVehicleProxy.REAR_VIEW_CAMERA_GRIDLINES_CUSTOMER_SETTINGS_MENU);
                if (value == Constants.CameraConstants.SET
                        && (cameraGridlinesCustomerSettingsMenu == Constants.CameraGridlines.DYNAMIC
                        || cameraGridlinesCustomerSettingsMenu == Constants.CameraGridlines.STATICANDDYNAMIC)) {
                    status = true;
                }
            } else {
                if (value == Constants.CameraConstants.SET) {
                    status = true;
                } else {
                    mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, vehicleModel + id);
                }
            }
        } else if (id == FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId()) {
            if (!vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RU)) {
                int fullCentralVision = mFeatureSetUtils
                        .readConfig(Constants.PNetVehicleProxy.FULL_CENTRAL_VISION_PROCESSING);
                if (value == Constants.CameraConstants.SET
                        || fullCentralVision == Constants.CameraConstants.SET) {
                    status = true;
                } else {
                    mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
                }
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, id);
        }
        return status;
    }


    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PNetPROXI with return type as boolean
     */
    protected boolean getAuxCam1Status(String vehicleModel, int value, int id) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)) {
            int rearViewCamera = mFeatureSetUtils
                    .readConfig(Constants.PNetVehicleProxy.REAR_VIEW_CAMERA);
            int fullCentralVision = mFeatureSetUtils
                    .readConfig(Constants.PNetVehicleProxy.FULL_CENTRAL_VISION_PROCESSING);
            int auxTrailerCamera = mFeatureSetUtils
                    .readConfig(Constants.PNetVehicleProxy.AUXILIARY_TRAILER_CAMERA);
            int chmslCamera = mFeatureSetUtils
                    .readConfig(Constants.PNetVehicleProxy.CHMSL_CAMERA);
            int tgwm = mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.TGWM);
            int cvpm = mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CVPM);

            if ((rearViewCamera == Constants.CameraConstants.SET
                    && value == Constants.RvcConstants.DIGITAL
                    && auxTrailerCamera == Constants.CameraConstants.SET
                    && chmslCamera == Constants.CameraConstants.NOT_SET
                    && tgwm == Constants.CameraConstants.NOT_SET)
                    || (fullCentralVision == Constants.CameraConstants.SET
                    && rearViewCamera == Constants.CameraConstants.NOT_SET
                    && cvpm == Constants.CameraConstants.SET
                    && auxTrailerCamera == Constants.CameraConstants.SET
                    && chmslCamera == Constants.CameraConstants.NOT_SET
                    && tgwm == Constants.CameraConstants.NOT_SET)
                    || (rearViewCamera == Constants.CameraConstants.SET
                    && value == Constants.RvcConstants.ANALOG
                    && auxTrailerCamera == Constants.CameraConstants.SET
                    && chmslCamera == Constants.CameraConstants.NOT_SET)) {
                status = true;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PNetPROXI with return type as boolean
     */
    protected boolean getAuxCam2Status(String vehicleModel, int value, int id) {
        boolean status = false;
        int rearViewCamera = mFeatureSetUtils
                .readConfig(Constants.PNetVehicleProxy.REAR_VIEW_CAMERA);
        int fullCentralVision = mFeatureSetUtils
                .readConfig(Constants.PNetVehicleProxy.FULL_CENTRAL_VISION_PROCESSING);
        int auxTrailerCamera = mFeatureSetUtils
                .readConfig(Constants.PNetVehicleProxy.AUXILIARY_TRAILER_CAMERA);
        int digitalRvcPresent = mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.DGTL_RVC_PRSNT);
        int cvpm = mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CVPM);

        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)) {
            if ((rearViewCamera == Constants.CameraConstants.SET
                    && auxTrailerCamera == Constants.CameraConstants.SET)
                    || (rearViewCamera == Constants.CameraConstants.NOT_SET
                    && fullCentralVision == Constants.CameraConstants.SET
                    && cvpm == Constants.CameraConstants.SET
                    && auxTrailerCamera == Constants.CameraConstants.SET)) {
                status = true;
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)) {
            if ((rearViewCamera == Constants.CameraConstants.SET
                    && digitalRvcPresent == Constants.CameraConstants.SET
                    && auxTrailerCamera == Constants.CameraConstants.SET)
                    || (rearViewCamera == Constants.CameraConstants.NOT_SET
                    && fullCentralVision == Constants.CameraConstants.SET
                    && cvpm == Constants.CameraConstants.SET
                    && auxTrailerCamera == Constants.CameraConstants.SET)) {
                status = true;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getDriverHeatedSeatStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (id == FeatureSet.FEATURE_VEHICLE_DRIVER_HEATED_SEATS.getFeatureId()
                || id == FeatureSet.FEATURE_VEHICLE_PASS_HEATED_SEATS.getFeatureId()) {
            int frontHeatedSeatPresent = mFeatureSetUtils
                    .readConfig(Constants.PNetVehicleProxy.FRONT_HEATED_SEATS_PRESENT);
            int hvacConfiguration = mFeatureSetUtils
                    .readConfig(Constants.PNetVehicleProxy.HVAC_CONFIGURATION);
            if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS)
                    || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RU)) {
                if (value == Constants.CameraConstants.SET && frontHeatedSeatPresent == Constants.CameraConstants.SET) {
                    status = true;
                }
            } else if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ))) {
                if (value == Constants.CameraConstants.SET
                        && frontHeatedSeatPresent == Constants.CameraConstants.SET
                        && hvacConfiguration != Constants.HvacConstants.SINGLE_ZONE_MTC) {
                    status = true;
                }
            } else {
                if (value == Constants.CameraConstants.SET && frontHeatedSeatPresent == Constants.CameraConstants.SET) {
                    status = true;
                }
            }


        }
        return status;

    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getDriverVentedSeatStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (id == FeatureSet.FEATURE_VEHICLE_DRIVER_VENTED_SEATS.getFeatureId()
                || id == FeatureSet.FEATURE_VEHICLE_PASS_VENTED_SEATS.getFeatureId()) {
            int cswm = mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CSWM);
            int frontVentedSeatPresent = mFeatureSetUtils
                    .readConfig(Constants.PNetVehicleProxy.FRONT_VENTED_SEATS_PRESENT);
            int hvacConfiguration = mFeatureSetUtils
                    .readConfig(Constants.PNetVehicleProxy.HVAC_CONFIGURATION);
            if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS)
                    || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RU)) {
                if (cswm == Constants.CameraConstants.SET && frontVentedSeatPresent == Constants.CameraConstants.SET) {
                    status = true;
                }
            } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                    || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)) {
                if (cswm == Constants.CameraConstants.SET && frontVentedSeatPresent == Constants.CameraConstants.SET
                        && hvacConfiguration != Constants.HvacConstants.SINGLE_ZONE_MTC) {
                    status = true;
                }
            } else {
                if (cswm == Constants.CameraConstants.SET && frontVentedSeatPresent == Constants.CameraConstants.SET) {
                    status = true;
                }
            }
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getSelectableTireFillAlertStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS)) {
            if (value == Constants.CameraConstants.SET) {
                status = true;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getEpbMaintenanceMenuStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RU)) {
            if (value == Constants.CameraConstants.SET) {
                status = true;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return int : returnValue
     * @brief Method to get value of each PROXI with return type as int
     */
    protected int getLaneDepStatus(String vehicleModel, int value, int id) {
        int returnValue = DEFAULT_VALUE;
        if (value == Constants.CameraConstants.SET) {
            returnValue = DEFAULT_VALUE_TWO;
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
        }
        return returnValue;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return int : returnValue
     * @brief Method to get value of each PROXI with return type as int
     */
    protected int getHeadrest(String vehicleModel, int value, int id) {
        int returnValue = DEFAULT_VALUE;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RU)) {
            if (value == Constants.CameraConstants.SET) {
                returnValue = DEFAULT_VALUE_ONE;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, id);
        }
        return returnValue;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return int : returnValue
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected Boolean getPowerLiftGateChime(String vehicleModel, int value, int id) {
        Boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RU)) {
            if (value == Constants.CameraConstants.SET) {
                status = true;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return int : returnValue
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected Boolean getHandsFreeLiftGate(String vehicleModel, int value, int id) {
        Boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RU)) {
            if (value == Constants.CameraConstants.SET) {
                status = true;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return int : returnValue
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected int getLaneSenseStrengthStatus(String vehicleModel, int value, int id) {
        int returnValue = DEFAULT_VALUE;
        if (value == Constants.CameraConstants.SET) {
            returnValue = DEFAULT_VALUE_TWO;

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
        }
        return returnValue;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getRainSensorStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (value == Constants.CameraConstants.SET) {
            status = true;

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getAutoDoorLockStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (value == Constants.CameraConstants.SET) {
            status = true;

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getConsumptionUnitStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (value == Constants.CameraConstants.SET) {
            status = true;

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getDistanceUnitStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (value == Constants.CameraConstants.SET) {
            status = true;

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getTemperatureUnitStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (value == Constants.CameraConstants.SET) {
            status = true;

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getTyrePressureUnitStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (value == Constants.CameraConstants.SET) {
            status = true;

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getSpeedUnitStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (value == Constants.CameraConstants.SET) {
            status = true;

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getDayTimeRunningLightStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (value == Constants.CameraConstants.SET) {
            status = true;

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
        }
        return status;
    }


    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getHeadlampOffStatus(String vehicleModel, int value, int id) {
        boolean status = false;

        if (value == FeatureAvailability.PRESENT) {
            status = true;

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getBlindSpotAlertStatus(String vehicleModel, int value, int id) {
        boolean status = false;

        if (value == Constants.CameraConstants.SET) {
            status = true;

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return returnValue : status
     * @brief Method to get value of each PROXI with return type as int
     */
    protected int getHeatedSteeringWheelIntegerStatus(String vehicleModel, int value, int id) {
        int returnValue = DEFAULT_VALUE;
        if (id == FeatureSet.FEATURE_VEHICLE_HEATED_STEERING_WHEEL_WITH_LEVEL.getFeatureId()) {
            int cswm = mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CSWM);
            int hvacConfiguration = mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.HVAC_CONFIGURATION);
            if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS)
                    || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RU)) {
                if (cswm == Constants.CameraConstants.SET
                        && value == Constants.CameraConstants.SET) {
                    returnValue = DEFAULT_VALUE_ONE;
                }
            } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                    || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)) {
                if (cswm == Constants.CameraConstants.SET
                        && value == Constants.CameraConstants.SET
                        && hvacConfiguration != Constants.HvacConstants.SINGLE_ZONE_MTC) {
                    returnValue = DEFAULT_VALUE_ONE;
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.FSS_VEHICLE_MODEL, vehicleModel);
            }
        } else {

            mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, id);

        }
        return returnValue;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return returnValue : status
     * @brief Method to get value of each PROXI with return type as int
     */
    protected boolean getHeatedSteeringWheelStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (id == FeatureSet.FEATURE_VEHICLE_HEATED_STEERING_WHEEL.getFeatureId()) {
            int cswm = mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CSWM);
            int hvacConfiguration = mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.HVAC_CONFIGURATION);
            if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS)
                    || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RU))) {

                if (cswm == Constants.CameraConstants.SET && value == Constants.CameraConstants.SET) {
                    status = true;
                }
            } else if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                    || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ))) {
                if (cswm == Constants.CameraConstants.SET
                        && value == Constants.CameraConstants.SET
                        && hvacConfiguration != Constants.HvacConstants.SINGLE_ZONE_MTC) {
                    status = true;
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.FSS_VEHICLE_MODEL, vehicleModel);
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, id);
        }

        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return returnValue : status
     * @brief Method to get value of each PROXI with return type as int
     */
    protected int getAutoOnDriverStatus(String vehicleModel, int value, int id) {
        int returnValue = DEFAULT_VALUE;
        if ((value == Constants.AutoOnDriverComfort.FEATURE_12_OPTION)) {
            returnValue = DEFAULT_VALUE_ONE;
        }
        if ((value == Constants.AutoOnDriverComfort.FEATURE_23_OPTION)) {
            returnValue = DEFAULT_VALUE_TWO;
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
        }
        return returnValue;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each USB ports
     */
    protected boolean getUsbStatus(String vehicleModel, int value, int id) {
        boolean status = false;

        if (id == FeatureSet.FEATURE_MEDIA_USB_2.getFeatureId()) {
            if ((value != UsbAvailability.ABSENT)
                    && (value != UsbAvailability.USB_1)
            ) {
                status = true;
            }
        }
        if (id == FeatureSet.FEATURE_MEDIA_USB_1.getFeatureId()) {
            if ((value != UsbAvailability.ABSENT)) {
                status = true;
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
            }
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each USB ports
     */
    protected boolean getAuxCableStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (id == FeatureSet.FEATURE_MEDIA_AUX_CABLE.getFeatureId()) {

            if ((value == Constants.CameraConstants.SET)) {
                status = true;
            }
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getDabStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (value == Constants.CameraConstants.SET) {
            status = true;
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getFm2RadioStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if ((value == Constants.AntennaType.ACTIVE_PRIMARY_AND_ACTIVE_SECONDARY_ANTENNA)
                || (value == Constants.AntennaType.PASSIVE_PRIMARY_AND_ACTIVE_SECONDARY_ANTENNA)) {
            status = true;

        }
        return status;
    }

    /**
     * @param id           : feature id
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @return int : proxi value as int
     * @brief Method to get value of each PROXI with return type as int
     */
    protected boolean getScreenOffStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)) {
            if (value == Constants.CameraConstants.SET) {
                status = true;
            }
        }
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RU)) {
            int radioDisplayOnOff = mFeatureSetUtils
                    .readConfig(Constants.PNetVehicleProxy.RADIO_DISPLAY_ON_OFF_SOFTKEY_PRESENT);
            if (radioDisplayOnOff == Constants.CameraConstants.SET) {
                status = true;
            }
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getIlluminatedApproachStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (value == Constants.CameraConstants.SET) {
            status = true;
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
        }
        return status;
    }


    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getTireJackModeStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (value == Constants.CameraConstants.SET) {
            status = true;

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getAirSuspensionWarningStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS)) {
            if (value == Constants.CameraConstants.SET) {
                status = true;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, id);
        }
        return status;
    }


    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getTiltMirrorInReverseStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (value == Constants.CameraConstants.SET) {
            status = true;

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getTireFillAlertStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS)) {
            if (value == Constants.CameraConstants.SET) {
                status = true;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getEngineOffStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (value == Constants.CameraConstants.SET) {
            status = true;

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getPassiveEntryStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (value == Constants.CameraConstants.SET) {
            status = true;

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getRkeUnlockStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (value == Constants.CameraConstants.SET) {
            status = true;

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getHornWithRemoteStartStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (value == Constants.CameraConstants.SET) {
            status = true;

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getSoundHornWithLockStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (value == Constants.AutoOnDriverComfort.FEATURE_23_OPTION) {
            status = true;

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getAutoDoorUnlockStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (value == Constants.CameraConstants.SET) {
            status = true;

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getFlashLampWithLockStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (value == Constants.CameraConstants.SET) {
            status = true;

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getAutoHighBeamStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (value == Constants.CameraConstants.SET) {
            status = true;

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getAutoParkBreakStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RU)) {
            if (value == Constants.CameraConstants.SET) {
                status = true;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, id);
        }
        return status;
    }


    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getPowerUnitStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (value == Constants.CameraConstants.SET) {
            status = true;

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getTorqueUnitStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (value == Constants.CameraConstants.SET) {
            status = true;

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getrkelinkedstatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (value == Constants.CameraConstants.SET) {
            status = true;

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
        }
        return status;
    }


    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getHeadLampsOnStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (id == FeatureSet.FEATURE_VEHICLE_HEADLIGHTS_WITH_WIPERS.getFeatureId()) {
            if (value == Constants.CameraConstants.SET) {
                status = true;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getEasyExitSeatMenu(String vehicleModel, int value, int id) {
        boolean status = false;
        if (value == Constants.CameraConstants.SET) {
            status = true;

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
        }
        return status;
    }


    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getHillStartAssistStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (value == Constants.CameraConstants.SET) {
            status = true;

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return returnValue : status
     * @brief Method to get value of each PROXI with return type as int
     */
    protected int getShowPhoneInfoIntegerStatus(String vehicleModel, int value, int id) {
        int returnValue = DEFAULT_VALUE;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS)) {
            if ((value == Constants.CameraConstants.SET)) {
                returnValue = DEFAULT_VALUE_ONE;
            }
        }
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RU)) {
            int phoneInfo = mFeatureSetUtils
                    .readConfig(Constants.PNetVehicleProxy.PHONE_INFORMATION_IN_CLUSTER_ENABLED);
            if ((phoneInfo == Constants.CameraConstants.SET)) {
                returnValue = DEFAULT_VALUE_ONE;
            }
        }
        return returnValue;
    }

    /**
     * @param value : current value from vehicle config
     * @return destinationRegion : destination region code
     * @brief Method to get value of each PROXI with return type as int
     */
    protected int getDestinationRegion(int value) {
        int destinationRegion = mFeatureSetUtils.getDestinationRegion(value);
        return destinationRegion;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return returnValue : status
     * @brief Method to get value of each PROXI with return type as int
     */
    protected int getWheelAlignmentModeIntegerStatus(String vehicleModel, int value, int id) {
        int returnValue = DEFAULT_VALUE;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS)) {
            if ((value == Constants.CameraConstants.SET)) {
                returnValue = DEFAULT_VALUE_ONE;
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
            }
        }
        return returnValue;
    }


    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return returnValue : status
     * @brief Method to get value of each PROXI with return type as int
     */
    protected int getTransportModeIntegerStatus(String vehicleModel, int value, int id) {
        int returnValue = DEFAULT_VALUE;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS)) {
            if ((value == Constants.CameraConstants.SET)) {
                returnValue = DEFAULT_VALUE_ONE;
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
            }
        }
        return returnValue;
    }


    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return returnValue : status
     * @brief Method to get value of each PROXI with return type as int
     */
    protected int getFrontLightingIntegerStatus(String vehicleModel, int value, int id) {
        int returnValue = DEFAULT_VALUE;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS)) {
            if ((value == Constants.CameraConstants.SET)) {
                returnValue = DEFAULT_VALUE_ONE;
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
            }
        }
        return returnValue;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return returnValue : status
     * @brief Method to get value of each PROXI with return type as int
     */
    protected int getPowerSideStepIntegerStatus(String vehicleModel, int value, int id) {
        int returnValue = DEFAULT_VALUE;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS)) {
            if ((value == Constants.CameraConstants.SET)) {
                returnValue = DEFAULT_VALUE_ONE;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, id);
        }
        return returnValue;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return returnValue : status
     * @brief Method to get value of each PROXI with return type as int
     */
    protected int getFuelSaverDisplayIntegerStatus(String vehicleModel, int value, int id) {
        int returnValue = DEFAULT_VALUE;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS)) {
            if ((value == Constants.CameraConstants.SET)) {
                returnValue = DEFAULT_VALUE_ONE;
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
            }
        }
        return returnValue;
    }


    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return returnValue : status
     * @brief Method to get value of each PROXI with return type as int
     */
    protected int getAutomaticAeroModeIntegerStatus(String vehicleModel, int value, int id) {
        int returnValue = DEFAULT_VALUE;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)) {
            if ((value == Constants.CameraConstants.SET)) {
                returnValue = DEFAULT_VALUE_ONE;
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
            }
        }
        return returnValue;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return returnValue : status
     * @brief Method to get value of each PROXI with return type as int
     */
    protected int getSoundHornLowerLockIntegerStatus(String vehicleModel, int value, int id) {
        int returnValue = DEFAULT_VALUE;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)) {
            if ((value == Constants.CameraConstants.SET)) {
                returnValue = DEFAULT_VALUE_ONE;
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
            }
        }
        return returnValue;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return returnValue : status
     * @brief Method to get value of each PROXI with return type as int
     */
    protected int getFlashLightsCustomerSettingsIntegerStatus(String vehicleModel, int value, int id) {
        int returnValue = DEFAULT_VALUE;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)) {
            if ((value == Constants.CameraConstants.SET)) {
                returnValue = DEFAULT_VALUE_ONE;
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
            }
        }
        return returnValue;
    }


    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return returnValue : status
     * @brief Method to get value of each PROXI with return type as int
     */
    protected int getEcMirrorAutoDimIntegerStatus(String vehicleModel, int value, int id) {
        int returnValue = DEFAULT_VALUE;
        int interiorEcMirror = mFeatureSetUtils
                .readConfig(Constants.PNetVehicleProxy.INTERIOR_EC_MIRROR_PRESENT);
        int autoDimmingMirror = mFeatureSetUtils
                .readConfig(Constants.PNetVehicleProxy.AUTO_DIMMING_MIRROR_HARD_BUTTON_PRESENT);
        if (interiorEcMirror == Constants.CameraConstants.SET
                && autoDimmingMirror == Constants.CameraConstants.NOT_SET) {
            returnValue = DEFAULT_VALUE_ONE;
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
        }

        return returnValue;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return returnValue : status
     * @brief Method to get value of each PROXI with return type as int
     */
    protected int getRcGuidanceLightsIntegerStatus(String vehicleModel, int value, int id) {
        int returnValue = DEFAULT_VALUE;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RU)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)) {
            if ((value == Constants.CameraConstants.SET)) {
                returnValue = DEFAULT_VALUE_ONE;
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
            }
        }
        return returnValue;
    }


    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return returnValue : status
     * @brief Method to get value of each PROXI with return type as int
     */
    protected int getAutomaticSideStepIntegerStatus(String vehicleModel, int value, int id) {
        int returnValue = DEFAULT_VALUE;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS)) {
            if ((value == Constants.CameraConstants.SET)) {
                returnValue = DEFAULT_VALUE_ONE;
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
            }
        }
        return returnValue;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return returnValue : status
     * @brief Method to get value of each PROXI with return type as int
     */
    protected int getTrailerTirePressureIntegerStatus(String vehicleModel, int value, int id) {
        int returnValue = DEFAULT_VALUE;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)) {
            int trailertpm = mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.TRAILER_TPM);
            if (value == Constants.CameraConstants.SET && trailertpm == Constants.CameraConstants.SET) {
                returnValue = DEFAULT_VALUE_ONE;
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
            }
        }
        return returnValue;
    }


    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return returnValue : status
     * @brief Method to get value of each PROXI with return type as int
     */
    protected int getTrailerSelectedIntegerStatus(String vehicleModel, int value, int id) {
        int returnValue = DEFAULT_VALUE;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS)) {
            if ((value == Constants.CameraConstants.SET)) {
                returnValue = DEFAULT_VALUE_ONE;
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
            }
        }
        return returnValue;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return returnValue : status
     * @brief Method to get value of each PROXI with return type as int
     */
    protected int getTrailerNameIntegerStatus(String vehicleModel, int value, int id) {
        int returnValue = DEFAULT_VALUE;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS)) {
            if ((value == Constants.CameraConstants.SET)) {
                returnValue = DEFAULT_VALUE_ONE;
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
            }
        }
        return returnValue;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return returnValue : status
     * @brief Method to get value of each PROXI with return type as int
     */
    protected int getTrailerTypeIntegerStatus(String vehicleModel, int value, int id) {
        int returnValue = DEFAULT_VALUE;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS)) {
            if ((value == Constants.CameraConstants.SET)) {
                returnValue = DEFAULT_VALUE_ONE;
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
            }
        }
        return returnValue;
    }


    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return returnValue : status
     * @brief Method to get value of each PROXI with return type as int
     */
    protected int getFcwCustomerSettingsIntegerStatus(String vehicleModel, int value, int id) {
        int returnValue = DEFAULT_VALUE;
        if ((value == Constants.ForwardCollisionWarningCustomer.FEATURE_2_3_OPTION)) {
            returnValue = DEFAULT_VALUE_ONE;
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
        }

        return returnValue;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return returnValue : status
     * @brief Method to get value of each PROXI with return type as int
     */
    protected int getTrailerLengthIntegerStatus(String vehicleModel, int value, int id) {
        int returnValue = DEFAULT_VALUE;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS)) {
            if ((value == Constants.CameraConstants.SET)) {
                returnValue = DEFAULT_VALUE_ONE;
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
            }
        }
        return returnValue;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return returnValue : status
     * @brief Method to get value of each PROXI with return type as int
     */
    protected int getVentedSeatIntegerStatus(String vehicleModel, int value, int id) {
        int returnValue = DEFAULT_VALUE;
        if (id == FeatureSet.FEATURE_VEHICLE_DRIVER_VENTED_SEAT_WITH_LEVEL.getFeatureId()
                || id == FeatureSet.FEATURE_VEHICLE_PASS_VENTED_SEAT_WITH_LEVEL.getFeatureId()) {
            int cswm = mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CSWM);
            int triStateComfortClimateSoftkey = mFeatureSetUtils
                    .readConfig(Constants.PNetVehicleProxy.TRI_STATE_COMFORT_CLIMATE_SOFTKEY_FUNCTION_PRESEN);
            int hvacConfiguration = mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.HVAC_CONFIGURATION);
            int frontVentedSeatPresent = mFeatureSetUtils
                    .readConfig(Constants.PNetVehicleProxy.FRONT_VENTED_SEATS_PRESENT);
            if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT))) {
                if (cswm == Constants.CameraConstants.SET && frontVentedSeatPresent == Constants.CameraConstants.SET
                        && hvacConfiguration != Constants.HvacConstants.SINGLE_ZONE_MTC) {
                    returnValue = DEFAULT_VALUE_THREE;
                }
            } else if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ))) {
                if (cswm == Constants.CameraConstants.NOT_SET
                        || frontVentedSeatPresent == Constants.CameraConstants.NOT_SET
                        || hvacConfiguration == Constants.HvacConstants.SINGLE_ZONE_MTC) {
                    returnValue = DEFAULT_VALUE;
                } else if (triStateComfortClimateSoftkey == Constants.CameraConstants.NOT_SET) {
                    returnValue = DEFAULT_VALUE_TWO;
                } else if (triStateComfortClimateSoftkey == Constants.CameraConstants.SET) {
                    returnValue = DEFAULT_VALUE_THREE;
                } else {
                    mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_IS_AVAILABLE_FEATURE_ID, id);
                }

            } else if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS))) {
                if (cswm == Constants.CameraConstants.NOT_SET
                        || frontVentedSeatPresent == Constants.CameraConstants.NOT_SET) {
                    returnValue = DEFAULT_VALUE;
                } else if (triStateComfortClimateSoftkey == Constants.CameraConstants.NOT_SET) {
                    returnValue = DEFAULT_VALUE_TWO;
                } else if (triStateComfortClimateSoftkey == Constants.CameraConstants.SET) {
                    returnValue = DEFAULT_VALUE_THREE;
                } else {
                    mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_IS_AVAILABLE_FEATURE_ID, id);
                }

            } else if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RU))) {
                if ((cswm == Constants.CameraConstants.SET)
                        && (frontVentedSeatPresent == Constants.CameraConstants.SET)) {
                    returnValue = DEFAULT_VALUE_TWO;
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_IS_AVAILABLE_FEATURE_ID, id);
                mLogUtility.info(FeatureSetServiceLogIds.FSS_VEHICLE_MODEL, vehicleModel);
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, id);
        }
        return returnValue;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return returnValue : status
     * @brief Method to get value of each PROXI with return type as int
     */
    protected int getHeatedSeatIntegerStatus(String vehicleModel, int value, int id) {
        int returnValue = DEFAULT_VALUE;
        if (id == FeatureSet.FEATURE_VEHICLE_DRIVER_HEATED_SEAT_WITH_LEVEL.getFeatureId()
                || id == FeatureSet.FEATURE_VEHICLE_PASS_HEATED_SEAT_WITH_LEVEL.getFeatureId()) {
            int cswm = mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CSWM);
            int triStateComfortClimateSoftkey = mFeatureSetUtils
                    .readConfig(Constants.PNetVehicleProxy.TRI_STATE_COMFORT_CLIMATE_SOFTKEY_FUNCTION_PRESEN);
            int hvacConfiguration = mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.HVAC_CONFIGURATION);
            int frontHeatedSeatPresent = mFeatureSetUtils
                    .readConfig(Constants.PNetVehicleProxy.FRONT_HEATED_SEATS_PRESENT);
            if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT))) {
                if ((cswm == Constants.CameraConstants.SET) && (frontHeatedSeatPresent == Constants.CameraConstants.SET)
                        && (hvacConfiguration != Constants.HvacConstants.SINGLE_ZONE_MTC)) {
                    returnValue = DEFAULT_VALUE_THREE;
                }
            } else if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ))) {
                if (cswm == Constants.CameraConstants.NOT_SET
                        || frontHeatedSeatPresent == Constants.CameraConstants.NOT_SET
                        || hvacConfiguration == Constants.HvacConstants.SINGLE_ZONE_MTC) {
                    returnValue = DEFAULT_VALUE;
                } else if (triStateComfortClimateSoftkey == Constants.CameraConstants.NOT_SET) {
                    returnValue = DEFAULT_VALUE_TWO;
                } else if (triStateComfortClimateSoftkey == Constants.CameraConstants.SET) {
                    returnValue = DEFAULT_VALUE_THREE;
                } else {
                    mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_IS_AVAILABLE_FEATURE_ID, id);
                }
            } else if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS))) {
                if (cswm == Constants.CameraConstants.NOT_SET
                        || frontHeatedSeatPresent == Constants.CameraConstants.NOT_SET) {
                    returnValue = DEFAULT_VALUE;
                } else if (triStateComfortClimateSoftkey == Constants.CameraConstants.NOT_SET) {
                    returnValue = DEFAULT_VALUE_TWO;
                } else if (triStateComfortClimateSoftkey == Constants.CameraConstants.SET) {
                    returnValue = DEFAULT_VALUE_THREE;
                } else {
                    mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_IS_AVAILABLE_FEATURE_ID, id);
                }
            } else if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RU))) {
                if ((cswm == Constants.CameraConstants.SET)
                        && (frontHeatedSeatPresent == Constants.CameraConstants.SET)) {
                    returnValue = DEFAULT_VALUE_TWO;
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.FSS_VEHICLE_MODEL, vehicleModel);
                mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_IS_AVAILABLE_FEATURE_ID, id);
            }

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, id);
        }
        return returnValue;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return returnValue : status
     * @brief Method to get value of each PROXI with return type as int
     */
    protected int getFcwBrakeCustomerSettingsIntStatus(String vehicleModel, int value, int id) {
        int returnValue = DEFAULT_VALUE;

        if (value == Constants.CameraConstants.SET) {
            returnValue = DEFAULT_VALUE_ONE;

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, id);
        }
        return returnValue;
    }



    /**
     * @param data         : Feature data
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @return int : proxi value as int
     * @brief Method to get value of each PROXI with return type as int
     */
    protected int getIntegerValue(FeatureData data, int value, String vehicleModel) {
        int returnValue = DEFAULT_VALUE;  //Default value is 0 in case of invalid condition
        mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS_FEATURE_ID, data
                .getId());
        mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS_PROXI, data
                .getProxi());
        mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS_VALUE, value);

        switch (data.getProxi()) {
            case VehicleProxy.HEATED_SEATS:
                returnValue = getIntegerHeatedSeat(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.COOLED_SEATS:
                returnValue = getIntegerCooledSeats(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.HEATED_STEERING_WHEEL:
                returnValue = getIntegerHeatedSteeringWheel(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.FORWARD_FACING_CAMERA:
                returnValue = getIntegerForwardFacincCamera(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.BRAND_CONFIGURATION_2:
                returnValue = getIntegerBrandConfiguration2(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.HALF_TORQUE_SENSIBILITY:
                returnValue = getIntegerHalfTorqueSensibility(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.HALF_HMI_SETTING:
                returnValue = getIntegerHalfHmiSettings(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.COUNTRY_CODE:
                if (data.getId() == FeatureSet.FEATURE_VEHICLE_GEOGRAPHICAL_REGION.getFeatureId()) {
                    returnValue = getGeographicalRegion(vehicleModel, value, data.getId());
                } else if (data.getId() == FeatureSet.FEATURE_PHONE_MARKETAREA.getFeatureId()) {
                    returnValue = getIntegerCountryCode(vehicleModel, value, data.getId());
                } else if (data.getId() == FeatureSet.FEATURE_MEDIA_RADIO_TUNER_CONFIGURATION.getFeatureId()) {
                    if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER)) {
                        if (value == Constants.CountryCode.BOLIVIA) {
                            returnValue = Constants.RadioTunerConfiguration.S_AMERICA;
                        } else if (value == Constants.CountryCode.UNITED_ARAB_EMIRATES) {
                            returnValue = Constants.RadioTunerConfiguration.UAE;
                        } else if (value == Constants.CountryCode.SAUDI_ARABIA) {
                            returnValue = Constants.RadioTunerConfiguration.SAUDI_ARABIA;
                        } else {
                            returnValue = getIntegerRadioTuner(value);
                        }
                    } else {
                        returnValue = getIntegerRadioTuner(value);
                    }
                } else {
                    mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, data.getId());
                }

                break;
            case VehicleProxy.CAN_NODE_63:
                returnValue = getIntegerCanNode63(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.MODEL_YEAR:
                returnValue = getIntegerIntialYear(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.CAN_NODE_35:
                returnValue = getCanNode35(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.DEFAULT_VALUE:
                returnValue = getDefaultValue(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.HEADREST_DUMP_PRESENT:
                returnValue = getIntegerHeadRestDump(vehicleModel, value, data.getId());
                break;

            case VehicleProxy.INDEPENDENT_REAR_FAN:
                returnValue = getAlternateRearBlower(vehicleModel, value, data.getId());
                break;
            case VehicleProxy.FOA_PRESENCE:
                returnValue = getRearSeatReminderAlert_wl(vehicleModel, value, data.getId());
                break;
            case VehicleProxy.TRAFFIC_SIGN_RECOGNITION_MENU:
                returnValue = getTrafficSignAssistOffset(vehicleModel, value, data.getId());
                break;
            case VehicleProxy.CAN_NODE_24:
                returnValue = getPamConfiguration(vehicleModel, value, data.getId());
                break;
            case VehicleProxy.CAN_NODE_82:
                returnValue = getPowerTailgate(vehicleModel, value, data.getId());
                break;
            case VehicleProxy.AUX_SWITCH_TYPE:
                returnValue = getAuxSwitchType(vehicleModel, value, data.getId());
                break;
            case VehicleProxy.TRAILER_LIGHT_CHECK:
                returnValue = getTrailerLightCheck(vehicleModel, value, data.getId());
                break;
            case VehicleProxy.CAN_NODE_27:
                returnValue = getSuspensionFeatureDT25(vehicleModel, value, data.getId());
                break;
            case VehicleProxy.UTILITY_LIGHTING:
                returnValue = getRearGuidanceLightsWithCargoLights(vehicleModel, value, data.getId());
                break;
            case VehicleProxy.BLINDSPOT_TRAILER_DETECTION:
                returnValue = getBlindspotTrailerDetectionDT25(vehicleModel, value, data.getId());
                break;
            case VehicleProxy.AUTO_PARK_BRAKE_MENU:
                returnValue = getEpbServiceModeDt25(vehicleModel, value, data.getId());
                break;
            case VehicleProxy.DEFAULT_ALWAYS_FALSE:
                returnValue = DEFAULT_VALUE;
                break;
            case VehicleProxy.CAN_NODE_95:
                returnValue = getTrailerFeaturesDT25(vehicleModel, value, data.getId());
                break;
            case VehicleProxy.TRAILER_TPMS:
                returnValue = getTrailerTpmsStatusDt25(vehicleModel, value, data.getId());
                break;
            case VehicleProxy.CAN_NODE_97:
                returnValue = getPowerSideStepDT25(vehicleModel, value, data.getId());
                break;
            case VehicleProxy.ENGINE_TYPE:
                returnValue = getFuelSaverDisplayDT25(vehicleModel, value, data.getId());
                break;
            case VehicleProxy.EC_MIRROR:
                returnValue = getEcMirrorAutoDimDt25(vehicleModel, value, data.getId());
                break;
            default:
                TraceLog.log(Log.DEBUG, TAG, "Invalid condition");
                break;
        }
        mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS, returnValue);
        return returnValue;
    }


    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : returnValue
     * @brief Method to get status of Pam_configuration proxi
     */
    protected int getPamConfiguration(String vehicleModel, int value, int featureId) {
        int returnValue = Constants.PamConfiguration.PAM_ABSENT;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TIPO)) {
            int pamConfiguration = mFeatureSetUtils.readConfig(VehicleProxy.PAM_CONFIGURATION);
            if (value == FeatureAvailability.ABSENT) {
                returnValue = Constants.PamConfiguration.PAM_ABSENT;
            } else if (value == FeatureAvailability.PRESENT
                    && pamConfiguration == Constants.PamConfigurationFeatureAvailability.REAR) {
                returnValue = Constants.PamConfiguration.REAR;
            } else if (value == FeatureAvailability.PRESENT
                    && pamConfiguration == Constants.PamConfigurationFeatureAvailability.FRONT_AND_REAR) {
                returnValue = Constants.PamConfiguration.FRONT_AND_REAR;
            } else {
                returnValue = Constants.PamConfiguration.PAM_ABSENT;
            }
        }
        return returnValue;
    }

    /**
     * @param data         : Feature data
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @return boolean : proxi value as float
     * @brief Method to get value of each PROXI with return type as float
     */
    protected float getFloatValue(FeatureData data, int value, String vehicleModel) {
        return DEFAULT_VALUE; //Default value is 0 in case of invalid condition
    }

    /**
     * @param value         : current value from vehicle config
     * @param vehicleModel  : Current vehicle configuration
     * @param optionalValue : feature category
     * @return boolean : status
     * @brief Method to get value of each PROXI with return type as boolean
     */
    protected boolean getStatusValue(String vehicleModel, int value, Constants.AvailableFeatures optionalValue) {
        boolean status = false;
        if (optionalValue == Constants.AvailableFeatures.GEN2ONLY) {
            if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV)
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUCATO))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TIPO))) {
                if (value == FeatureAvailability.PRESENT) {
                    status = true;
                } else {
                    status = false;
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL, vehicleModel);
            }
        } else if (optionalValue == Constants.AvailableFeatures.GEN2WLONLY) {
            if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)) {
                if (value == FeatureAvailability.PRESENT) {
                    status = true;
                } else {
                    status = false;
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL, vehicleModel);
            }
        } else if (optionalValue == Constants.AvailableFeatures.ALL) {
            if (value == FeatureAvailability.PRESENT) {
                status = true;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL, vehicleModel);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get value of each features with no proxi
     */
    protected boolean getDefaultValue(String vehicleModel, int featureId) {
        boolean status = false;

        if (featureId == FeatureSet.FEATURE_VEHICLE_FRONT_DEFROST.getFeatureId()) {
            if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS))) {
                status = true;
            }
        } else if (featureId == FeatureSet.FEATURE_VEHICLE_REAR_DEFROST.getFeatureId()
                || (featureId == FeatureSet.FEATURE_VEHICLE_RECIRCULATION.getFeatureId())
                || (featureId == FeatureSet.FEATURE_VEHICLE_HVAC_FRONT_POWER.getFeatureId())
                || (featureId == FeatureSet.FEATURE_VEHICLE_FRONT_BLOWER.getFeatureId())
                || (featureId == FeatureSet.FEATURE_VEHICLE_DRIVER_TEMPERATURE.getFeatureId())) {
            if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK))) {
                status = true;
            }
        } else if (featureId == FeatureSet.FEATURE_VEHICLE_AIRCONDITIONING.getFeatureId()
                || (featureId == FeatureSet.FEATURE_VEHICLE_MAX_AC.getFeatureId())) {
            if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK))) {
                status = true;
            }
        } else if (featureId == FeatureSet.FEATURE_VEHICLE_MAX_DEFROST.getFeatureId()) {
            if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK))) {
                status = true;
            }
        } else if ((featureId == FeatureSet.FEATURE_VEHICLE_HVAC_REAR_POWER.getFeatureId())
                || (featureId == FeatureSet.FEATURE_VEHICLE_REAR_MODE.getFeatureId())
                || (featureId == FeatureSet.FEATURE_VEHICLE_TRI_MODE.getFeatureId())
                || (featureId == FeatureSet.FEATURE_VEHICLE_REAR_BLOWER.getFeatureId())
                || (featureId == FeatureSet.FEATURE_VEHICLE_REAR_SYNC.getFeatureId())
                || (featureId == FeatureSet.FEATURE_VEHICLE_REAR_LOCK.getFeatureId())) {
            if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)) {
                status = true;
            }
        } else if (featureId == FeatureSet.FEATURE_VEHICLE_AIRFLOW_MODE.getFeatureId()) {
            if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK))) {
                status = true;
            }
        } else if ((featureId == FeatureSet.FEATURE_VEHICLE_MIRROR_DIMMER.getFeatureId())) {
            if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)) {
                int ecMirror = mFeatureSetUtils.readConfig(VehicleProxy.EC_MIRROR);
                int ecHardBtn = mFeatureSetUtils.readConfig(VehicleProxy.EC_MIRROR_HARD_BUTTON_PRESENT);
                if (ecMirror == Constants.FeatureAvailability.PRESENT
                        && ecHardBtn == Constants.FeatureAvailability.ABSENT) {
                    status = true;
                }
            } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)) {
                if (mVehicleModelYear >= Constants.MODEL_YEAR_VALUE_25) {
                    int ecMirror = mFeatureSetUtils.readConfig(VehicleProxy.EC_MIRROR);
                    int ecHardBtn = mFeatureSetUtils.readConfig(VehicleProxy.EC_MIRROR_HARD_BUTTON_PRESENT);
                    if (ecMirror == Constants.FeatureAvailability.PRESENT
                            && ecHardBtn == Constants.FeatureAvailability.ABSENT) {
                        status = true;
                    }
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
            }
        } else if ((featureId == FeatureSet.FEATURE_SYSTEM_APPMANAGER.getFeatureId())
                || (featureId == FeatureSet.FEATURE_VEHICLE_CONTROLS.getFeatureId())
                || (featureId == FeatureSet.FEATURE_SYSTEM_FOTA.getFeatureId())
                || (featureId == FeatureSet.FEATURE_SYSTEM_SCREEN_OFF.getFeatureId())) {
            if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUCATO))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TIPO))
                    || isDT25VehicleModel(vehicleModel)
            ) {
                status = true;
            }
        } else if ((featureId == FeatureSet.FEATURE_RPM.getFeatureId())) {
            if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TORO))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.STRADA))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUCATO))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TIPO))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER)
                    || isDT25VehicleModel(vehicleModel))
            ) {
                status = true;
            }
        } else if ((featureId == FeatureSet.FEATURE_ODO_METER.getFeatureId())) {
            if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TORO))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.STRADA))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUCATO))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TIPO))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER))
            ) {
                status = true;
            }
        } else if ((featureId == FeatureSet.FEATURE_FUEL_LEVEL_LOW.getFeatureId())) {
            if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TORO))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.STRADA))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUCATO))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TIPO))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV))
            ) {
                status = true;
            }
        } else if ((featureId == FeatureSet.FEATURE_DOOR_STATUS.getFeatureId())
                || (featureId == FeatureSet.FEATURE_ENVIRONMENT_DATA_TEMPERATURE.getFeatureId())) {
            if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUCATO))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TIPO))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER))
            ) {
                status = true;
            }
        } else if ((featureId == FeatureSet.FEATURE_TRUNK_STATUS.getFeatureId())) {
            if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUCATO))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TIPO))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER))
            ) {
                status = true;
            }
        } else if ((featureId == FeatureSet.FEATURE_HOOD_STATUS.getFeatureId())) {
            if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER)) {
                status = true;
            }
        } else if ((featureId == FeatureSet.FEATURE_TIRE_PRESSURE.getFeatureId())) {
            if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUCATO))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV))) {
                status = true;
            }
        } else if (featureId == FeatureSet.FEATURE_CURRENT_GEAR.getFeatureId()
                || featureId == FeatureSet.FEATURE_PARKING_BRAKE.getFeatureId()) {
            if (isDT25VehicleModel(vehicleModel)) {
                status = false;
            } else {
                status = true;
            }
        } else if (featureId == FeatureSet.FEATURE_PROJECTION_FUEL_TYPE.getFeatureId()) {
            if (isDT25VehicleModel(vehicleModel)) {
                status = true;
            } else {
                status = false;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status of Alternate Tri-mode Feature
     */
    protected int getDefaultValue(String vehicleModel, int value, int featureId) {
        int returnValue = DEFAULT_VALUE;
        if (featureId == FeatureSet.FEATURE_ALTERNATE_TRI_MODE.getFeatureId()) {
            if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV)) {
                returnValue = DEFAULT_VALUE_ONE;
            }
        } else if (featureId == FeatureSet.FEATURE_IPC_TYPE.getFeatureId()) {
            if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TORO))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.STRADA))) {
                returnValue = DEFAULT_VALUE_ONE;
            } else if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUCATO))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER))) {
                returnValue = DEFAULT_VALUE_EIGHT;
            } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)
                    || isDT25VehicleModel(vehicleModel)) {
                returnValue = DEFAULT_VALUE_TWO;
            } else if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS))) {
                returnValue = DEFAULT_VALUE_THREE;
            } else if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA))) {
                returnValue = DEFAULT_VALUE_FOUR;
            } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TIPO)) {
                returnValue = DEFAULT_VALUE_FIVE;
            } else if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK))) {
                returnValue = DEFAULT_VALUE_SIX;
            } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV)) {
                returnValue = DEFAULT_VALUE_SEVEN;
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_IS_AVAILABLE_FEATURE_ID, featureId);
        }
        return returnValue;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Horn_Chirp_Menu proxi
     */
    protected boolean getHornChirpMenu(String vehicleModel, int value, int featureId) {
        boolean status = false;

        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV)
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUCATO))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER))
                || isDT25VehicleModel(vehicleModel)) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_HORN_CHIRP_MENU.getFeatureId()) {
                if (value == FeatureAvailability.PRESENT) {
                    status = true;
                } else {
                    status = false;
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, featureId);
            }

        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA)) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_SOUND_HORN_WITH_LOCK_UNLOCK.getFeatureId()) {
                if (value == FeatureAvailability.PRESENT) {
                    status = true;
                } else {
                    status = false;
                }

            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, featureId);
            }

        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE)) {
            mLogUtility.info(FeatureSetServiceLogIds.FSS_VEHICLE_MODEL, vehicleModel);
            int modelYear = mFeatureSetUtils.readConfig(VehicleProxy.MODEL_YEAR);
            int canNode35 = mFeatureSetUtils.readConfig(VehicleProxy.CAN_NODE_35);
            if (featureId == FeatureSet.FEATURE_VEHICLE_SOUND_HORN_WITH_LOCK_UNLOCK.getFeatureId()) {
                mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS_FEATURE_ID, featureId);
                if ((value == FeatureAvailability.PRESENT
                        && modelYear >= Constants.MODEL_YEAR_VALUE)
                        && (modelYear < Constants.MODEL_YEAR_VALUE_23
                        || canNode35 == FeatureAvailability.ABSENT)) {
                    mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS_VALUE, value);
                    status = true;
                    mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS, status);
                } else if (value == FeatureAvailability.PRESENT
                        && modelYear >= Constants.MODEL_YEAR_VALUE_23
                        && canNode35 == FeatureAvailability.PRESENT) {
                    mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS_VALUE, value);
                    status = true;
                    mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS, status);
                } else {
                    mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS_VALUE, value);
                    status = false;
                    mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS, status);
                }

            } else if ((featureId == FeatureSet.FEATURE_VEHICLE_HORN_CHIRP_MENU.getFeatureId())) {
                if (value == FeatureAvailability.PRESENT && modelYear < Constants.MODEL_YEAR_VALUE) {
                    status = true;
                } else {
                    status = false;
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, featureId);
            }
        } else if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX))
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK)) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_SOUND_HORN_WITH_LOCK_UNLOCK.getFeatureId()) {
                if (value == FeatureAvailability.PRESENT) {
                    status = true;
                } else {
                    status = false;
                }

            }

        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV)) {
            if ((featureId == FeatureSet.FEATURE_VEHICLE_SOUND_HORN_WITH_LOCK_UNLOCK.getFeatureId())) {
                int modelYear = mFeatureSetUtils.readConfig(VehicleProxy.MODEL_YEAR);
                if (value == FeatureAvailability.PRESENT && modelYear >= Constants.MODEL_YEAR_VALUE) {
                    status = true;
                } else {
                    status = false;
                }
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Forward_Collision_Mitigation proxi
     */
    protected boolean getForwardCollisionMitigation(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUCATO))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TIPO))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER))) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_FORWARD_COLLISION_WARNING.getFeatureId()) {
                if (value == ForwardCollisionMitigation.FULL_SPEED_FORWARD_COLLISION_WARNING_WITH_MITIGATION) {
                    status = true;
                } else {
                    status = false;
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, featureId);

            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_FORWARD_COLLISION_WARNING.getFeatureId()) {
                if (value == ForwardCollisionMitigation.FULL_SPEED_FORWARD_COLLISION_WARNING_WITH_MITIGATION
                        || value == ForwardCollisionMitigation
                        .FULL_SPEED_FCW_WITH_PEDESTRIAN_EMERGENCY_BRAKING
                        || value == ForwardCollisionMitigation
                        .FULL_SPEED_FCW_WITH_PEDESTRIAN_CYCLIST_EMERGENCY_BRAKING) {
                    status = true;
                } else {
                    status = false;
                }

            } else if (featureId == FeatureSet.FEATURE_VEHICLE_PEDESTRIAN_EMERGENCY_BRAKING.getFeatureId()) {
                if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)) {
                    if (value == ForwardCollisionMitigation
                            .FULL_SPEED_FCW_WITH_PEDESTRIAN_EMERGENCY_BRAKING
                            || value == ForwardCollisionMitigation
                            .FULL_SPEED_FCW_WITH_PEDESTRIAN_CYCLIST_EMERGENCY_BRAKING) {
                        status = true;
                    }
                } else {
                    status = false;
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, featureId);
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV)) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_PEDESTRIAN_EMERGENCY_BRAKING.getFeatureId()) {
                if (value == ForwardCollisionMitigation.FULL_SPEED_FCW_WITH_PEDESTRIAN_CYCLIST_EMERGENCY_BRAKING) {
                    status = true;
                }
            } else if (featureId == FeatureSet.FEATURE_VEHICLE_FORWARD_COLLISION_WARNING.getFeatureId()) {
                if (value == ForwardCollisionMitigation.FULL_SPEED_FORWARD_COLLISION_WARNING_WITH_MITIGATION
                        || value == ForwardCollisionMitigation
                        .FULL_SPEED_FCW_WITH_PEDESTRIAN_CYCLIST_EMERGENCY_BRAKING) {
                    status = true;
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, featureId);
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS)) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_FORWARD_COLLISION_WARNING.getFeatureId()
                    || featureId == FeatureSet.FEATURE_VEHICLE_PEDESTRIAN_EMERGENCY_BRAKING.getFeatureId()) {
                if (value == ForwardCollisionMitigation.FULL_SPEED_FORWARD_COLLISION_WARNING_WITH_MITIGATION
                        || value == ForwardCollisionMitigation
                        .FULL_SPEED_FCW_WITH_PEDESTRIAN_CYCLIST_EMERGENCY_BRAKING) {
                    status = true;
                }
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_PEDESTRIAN_EMERGENCY_BRAKING.getFeatureId()) {
                if (value == ForwardCollisionMitigation.FULL_SPEED_FCW_WITH_PEDESTRIAN_EMERGENCY_BRAKING
                        || value == ForwardCollisionMitigation
                        .FULL_SPEED_FCW_WITH_PEDESTRIAN_CYCLIST_EMERGENCY_BRAKING) {
                    status = true;
                } else {
                    status = false;
                }
            } else if (featureId == FeatureSet.FEATURE_VEHICLE_FORWARD_COLLISION_WARNING.getFeatureId()) {
                if (value == ForwardCollisionMitigation.FULL_SPEED_FORWARD_COLLISION_WARNING_WITH_MITIGATION
                        || value == ForwardCollisionMitigation
                        .FULL_SPEED_FCW_WITH_PEDESTRIAN_EMERGENCY_BRAKING
                        || value == ForwardCollisionMitigation
                        .FULL_SPEED_FCW_WITH_PEDESTRIAN_CYCLIST_EMERGENCY_BRAKING) {
                    status = true;
                } else {
                    status = false;
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, featureId);
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Traffic_sign_Recognition_menu proxi
     */
    protected boolean getTrafficSignRecognitionMenu(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV)) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_TRAFFIC_SIGN_ASSIST_WARNING.getFeatureId()
                    || (featureId == FeatureSet.FEATURE_VEHICLE_TRAFFIC_SIGN_INFORMATION.getFeatureId())) {
                if (value == FeatureAvailability.PRESENT) {
                    status = true;
                } else {
                    status = false;
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, featureId);
            }

        } else if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TIPO))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER))) {
            if ((featureId == FeatureSet.FEATURE_VEHICLE_TRAFFIC_SIGN_RECOGNITION.getFeatureId())
                    || (featureId == FeatureSet.FEATURE_VEHICLE_TRAFFIC_SIGN_ASSIST_WARNING
                    .getFeatureId())) {
                if (value == FeatureAvailability.PRESENT) {
                    status = true;
                } else {
                    status = false;
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, featureId);
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS)) {
            if ((featureId == FeatureSet.FEATURE_VEHICLE_TRAFFIC_SIGN_ASSIST_WARNING.getFeatureId())
                    || (featureId == FeatureSet.FEATURE_VEHICLE_TRAFFIC_SIGN_INFORMATION.getFeatureId())
                    || (featureId == FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId())) {
                if (value == FeatureAvailability.PRESENT) {
                    status = true;
                } else {
                    status = false;
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, featureId);
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUCATO)) {
            if ((featureId == FeatureSet.FEATURE_VEHICLE_TRAFFIC_SIGN_ASSIST_WARNING.getFeatureId())
                    || (featureId == FeatureSet.FEATURE_VEHICLE_TRAFFIC_SIGN_RECOGNITION.getFeatureId())) {
                if (value == FeatureAvailability.PRESENT) {
                    status = true;
                } else {
                    status = false;
                }
            }

        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE)) {
            mLogUtility.info(FeatureSetServiceLogIds.FSS_VEHICLE_MODEL, vehicleModel);
            if ((featureId == FeatureSet.FEATURE_VEHICLE_TRAFFIC_SIGN_ASSIST_WARNING.getFeatureId())
                    || (featureId == FeatureSet.FEATURE_VEHICLE_TRAFFIC_SIGN_RECOGNITION.getFeatureId())) {
                int modelYear = mFeatureSetUtils
                        .readConfig(VehicleProxy.MODEL_YEAR);
                if (modelYear >= Constants.MODEL_YEAR_VALUE_23
                        && value == FeatureAvailability.PRESENT) {
                    status = true;
                }
            }
        } else if (isDT25VehicleModel(vehicleModel)) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_TRAFFIC_SIGN_ASSIST_WARNING.getFeatureId()
                    || featureId == FeatureSet.FEATURE_VEHICLE_TRAFFIC_SIGN_INFORMATION.getFeatureId()) {
                if (value == FeatureAvailability.PRESENT) {
                    status = true;
                } else {
                    status = false;
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, featureId);
            }

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return status;

    }


    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of BrandConfiguration2 proxi
     */
    protected boolean getbrandConfiguration2(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE)) {
            mLogUtility.info(FeatureSetServiceLogIds.FSS_VEHICLE_MODEL, vehicleModel);
            int modelYear = mFeatureSetUtils
                    .readConfig(VehicleProxy.MODEL_YEAR);
            if (featureId == FeatureSet.FEATURE_VEHICLE_TRIP.getFeatureId()
                    && value != BrandConfiguration.JEEP
                    && modelYear < Constants.MODEL_YEAR_VALUE_23) {
                mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS_FEATURE_ID, featureId);
                mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS_VALUE, value);
                status = true;
                mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS, status);
            }
        } else if (!vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV)
                && !vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)
                && !vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV)
                && !(isDT25VehicleModel(vehicleModel))) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_TRIP.getFeatureId() && value != BrandConfiguration.JEEP) {
                status = true;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of USB_Presence proxi
     */
    protected boolean getUsbPresence(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (featureId == FeatureSet.FEATURE_MEDIA_USB_1.getFeatureId() && value != UsbAvailability.ABSENT) {
            status = true;

        } else if (featureId == FeatureSet.FEATURE_MEDIA_USB_2.getFeatureId()) {
            if (value != UsbAvailability.ABSENT && value != UsbAvailability.USB_1) {
                status = true;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Heated_Seats proxi
     */
    protected boolean getHeatedSeats(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS)) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_DRIVER_HEATED_SEATS.getFeatureId()
                    || featureId == FeatureSet.FEATURE_VEHICLE_PASS_HEATED_SEATS
                    .getFeatureId()) {
                if (value == Constants.HeatedSeats.FRONT_SEATS
                        || value == Constants.HeatedSeats.FRONT_AND_REAR_SEATS) {
                    status = true;
                } else {
                    status = false;
                }
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);

        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Heated_Seats proxi
     */
    protected boolean getGreetingLightsMenu(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUCATO)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TIPO)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER)) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_GREETING_LIGHTS.getFeatureId()) {
                if (value == FeatureAvailability.PRESENT) {
                    status = true;
                } else {
                    status = false;
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, featureId);
            }

        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_GREETING_LIGHTS.getFeatureId()) {
                if (value == FeatureAvailability.PRESENT) {
                    status = true;
                } else {
                    status = false;
                }
            }

        } else if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE))) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_GREETING_LIGHTS.getFeatureId()) {
                if (value == FeatureAvailability.PRESENT) {
                    status = true;
                } else {
                    status = false;
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, featureId);
            }

        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_ILLUMINATED_APPROCAH.getFeatureId()
                    || featureId == FeatureSet.FEATURE_VEHICLE_GREETING_LIGHTS.getFeatureId()) {
                if (value == FeatureAvailability.PRESENT) {
                    status = true;
                } else {
                    status = false;
                }
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);

        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of ODO_Units_Change proxi
     */
    protected boolean getOdounitsChange(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV)) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_DISTANCE_ODO_UNITS_CHANGE.getFeatureId()
                    || featureId == FeatureSet.FEATURE_VEHICLE_SPEED_ODO_UNITS_CHANGE.getFeatureId()) {
                if (value == FeatureAvailability.PRESENT) {
                    status = true;
                } else {
                    status = false;
                }
            } else if (featureId == FeatureSet.FEATURE_VEHICLE_EV_COMSUMPTION_UNIT.getFeatureId()) {
                int hybridType = mFeatureSetUtils.readConfig(VehicleProxy.HYBRID_TYPE);
                if (value == FeatureAvailability.PRESENT && hybridType
                        == Constants.HybridType.BATTERY_ELECTRIC_VEHICLE) {
                    status = true;
                } else {
                    status = false;
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, featureId);
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)
                || isDT25VehicleModel(vehicleModel)) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_DISTANCE_ODO_UNITS_CHANGE.getFeatureId()
                    || featureId == FeatureSet.FEATURE_VEHICLE_SPEED_ODO_UNITS_CHANGE.getFeatureId()) {
                status = true;
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, featureId);
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA)
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE))) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_DISTANCE_ODO_UNITS_CHANGE.getFeatureId()) {
                if (value == FeatureAvailability.PRESENT) {
                    status = true;
                } else {
                    status = false;
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, featureId);

            }
        } else if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUCATO))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TIPO))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER))) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_DISTANCE_ODO_UNITS_CHANGE.getFeatureId()
                    || featureId == FeatureSet.FEATURE_VEHICLE_SPEED_ODO_UNITS_CHANGE.getFeatureId()) {
                if (value == FeatureAvailability.PRESENT) {
                    status = true;
                } else {
                    status = false;
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, featureId);
            }

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of DRL_Menu_Enable proxi
     */
    protected boolean getDrlMenuEnable(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV)
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TIPO))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER))) {
            if (value == Constants.FeatureEnableState.ENABLED) {
                status = true;
            } else {
                status = false;
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
            if (value == Constants.FeatureEnableState.ENABLED) {
                status = true;
            } else {
                status = false;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }

        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Remote_Door_Unlock_Menu proxi
     */
    protected boolean getRemoteDoorUnlockMenu(String vehicleModel, int value, int featureId) {
        boolean status = false;

        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV)
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TIPO))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER))) {
            if (value == FeatureAvailability.PRESENT) {
                status = true;
            } else {
                status = false;
            }

        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)) {
            if (mVehicleModelYear >= Constants.MODEL_YEAR_VALUE_25) {
                if (value == FeatureAvailability.PRESENT) {
                    status = true;
                } else {
                    status = false;
                }
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Ambient_Lighting_Function proxi
     */
    protected boolean getAmbientLightingFunction(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE))) {
            int ambientDimmerSwitch = mFeatureSetUtils.readConfig(VehicleProxy.AMBIENT_DIMMER_SWITCH);
            if (value == FeatureAvailability.PRESENT && ambientDimmerSwitch == FeatureAvailability.ABSENT) {
                status = true;
            } else {
                status = false;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);

        }

        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Auto_park_Brake_Menu proxi
     */
    protected boolean getAutoParkBrakeMenu(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV)
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUCATO))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX))) {
            if (value == FeatureAvailability.PRESENT) {
                status = true;
            } else {
                status = false;
            }

        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)) {
            if (mVehicleModelYear >= Constants.MODEL_YEAR_VALUE_25) {
                if (value == FeatureAvailability.PRESENT) {
                    status = true;
                } else {
                    status = false;
                }
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);

        }

        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Rear_Camera proxi
     */
    protected boolean getRearCamera(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS)) {
            if (featureId == FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId()) {

                int rearViewCamSoftBtn = mFeatureSetUtils.readConfig(VehicleProxy.REAR_VIEW_CAMERA_SOFT_BUTTON);
                if (rearViewCamSoftBtn == FeatureAvailability.PRESENT) {
                    status = true;
                }
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE)) {
            if (featureId == FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId()) {
                mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS_VALUE, value);
                int modelYear = mFeatureSetUtils
                        .readConfig(VehicleProxy.MODEL_YEAR);
                if ((value == FeatureAvailability.PRESENT
                        && modelYear >= Constants.MODEL_YEAR_VALUE_22)) {
                    status = true;

                }
            }
        } else if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUCATO))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV))) {
            if (featureId == FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId()) {
                if ((value == FeatureAvailability.PRESENT)) {
                    status = true;
                }
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER)) {
            mLogUtility.info(FeatureSetServiceLogIds.FSS_VEHICLE_MODEL, vehicleModel);
            if (featureId == FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId()) {
                int surroundViewCam = mFeatureSetUtils.readConfig(VehicleProxy.SURROUND_VIEW_CAMERA);
                if (value == FeatureAvailability.PRESENT
                        || surroundViewCam == FeatureAvailability.PRESENT) {
                    mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_IS_AVAILABLE_FEATURE_ID, featureId);
                    status = true;
                    mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS, status);
                }
            }
            if (featureId == FeatureSet.FEATURE_CAMERA_RVC_SWING_DOORS_CHECK.getFeatureId()) {
                if (value == FeatureAvailability.PRESENT) {
                    status = true;
                }
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
            if (featureId == FeatureSet.FEATURE_CAMERA_AUX_CAMERA_1.getFeatureId()
                    || featureId == FeatureSet.FEATURE_CAMERA_AUX_CAMERA_2.getFeatureId()) {
                int auxiliaryTrailerCamera = mFeatureSetUtils.readConfig(VehicleProxy.AUXILIARY_TRAILER_CAMERA);
                if (value == Constants.CameraConstants.SET && auxiliaryTrailerCamera == Constants.CameraConstants.SET) {
                    status = true;
                }
            } else if (featureId == FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId()
                    || featureId == FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_DYNAMIC_GUIDELINES.getFeatureId()) {
                if ((value == Constants.CameraConstants.SET)) {
                    status = true;
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, featureId);
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Cooled_seats proxi
     */
    protected boolean getCooledSeats(String vehicleModel, int value, int featureId) {
        mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS_FEATURE_ID, featureId);
        mLogUtility.info(FeatureSetServiceLogIds.FSS_VEHICLE_MODEL, vehicleModel);
        mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS_VALUE, "cooled seat " + value);

        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS))) {
            if ((featureId == FeatureSet.FEATURE_VEHICLE_DRIVER_VENTED_SEATS
                    .getFeatureId() || featureId
                    == FeatureSet.FEATURE_VEHICLE_PASS_VENTED_SEATS.getFeatureId())
                    && ((value == Constants.CooledSeats.FRONT_SEATS)
                    || (value == Constants.CooledSeats.FRONT_AND_REAR_SEATS))) {

                status = true;

            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS, "cooled seat " + status);

        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Heated_Steering_Wheel proxi
     */
    protected boolean getHeatedSteeringWheel(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS))) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_HEATED_STEERING_WHEEL.getFeatureId()
                    && value == Constants.FeatureAvailability.PRESENT) {
                status = true;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Fuel_Type proxi
     */
    protected boolean getFuelType(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)
                || isDT25VehicleModel(vehicleModel)) {
            status = true;
        } else if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUCATO))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TIPO))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER))) {
            if ((value != Constants.FuelType.CNG)
                    && (value != Constants.FuelType.GPL)) {
                status = true;
            } else {
                status = false;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);

        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Climate_Type proxi
     */
    protected boolean getClimateType(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV)
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER))) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_AUTO_TEMPERATURE.getFeatureId()) {
                if (value == Constants.ClimateType.AUTOMATIC) {
                    status = true;
                } else {
                    status = false;
                }
            }

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);

        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Autonomy_Level proxi
     */
    protected boolean getAutonomyLevel(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS))) {
            if (value == Constants.AutonomyLevel.LEVEL_2) {
                status = true;
            } else {
                status = false;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);

        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of External_Temperature_Sensor proxi
     */
    protected boolean getExternalTemperatureSensor(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV)
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUCATO))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TIPO))
                || isDT25VehicleModel(vehicleModel)) {
            if (value == FeatureAvailability.PRESENT) {
                status = true;
            } else {
                status = false;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of twilight_Sensor proxi
     */
    protected boolean getTwilightSensor(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV)
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUCATO))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TIPO))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER))) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_HEADLIGHT_SENSITIVITY.getFeatureId()) {
                if (value == FeatureAvailability.PRESENT) {
                    status = true;
                } else {
                    status = false;
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, featureId);

            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Sound_Horn_Remote_Start_Menu proxi
     */
    protected boolean getSoundhornRemoteStartMenu(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV)
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER))) {
            if (value == FeatureAvailability.PRESENT) {
                status = true;
            } else {
                status = false;
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                && mVehicleModelYear >= Constants.MODEL_YEAR_VALUE_25) {
            if (value == FeatureAvailability.PRESENT) {
                status = true;
            } else {
                status = false;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Lane_Assist proxi
     */
    protected boolean getLaneAssist(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)) {
            if (value == Constants.LaneAssistLevel.ACTIVE_LANE_MANAGEMENT) {
                status = true;
            } else {
                status = false;
            }

        } else if (isDT25VehicleModel(vehicleModel)) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_ACTIVE_LANE_MANAGEMENT.getFeatureId()
                    || featureId == FeatureSet.FEATURE_VEHICLE_ACTIVE_LANE_MANAGEMENT_STRENGTH.getFeatureId()) {
                if (value == Constants.LaneAssistLevel.ACTIVE_LANE_MANAGEMENT) {
                    status = true;
                } else {
                    status = false;
                }
            }

        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV)) {
            if (value == Constants.LaneAssistLevel.ACTIVE_LANE_MANAGEMENT) {
                status = true;
            } else {
                status = false;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);

        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Auto_On_Comfort_Menu proxi
     */
    protected boolean getAutoMenu(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV)) {
            if (value == FeatureAvailability.PRESENT) {
                status = true;
            } else {
                status = false;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);

        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Driver_Drowsy_Alert proxi
     */
    protected boolean getDriverDrowsyAlert(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUCATO))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TIPO))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER))) {
            if (value != FeatureAvailability.ABSENT) {
                status = true;
            } else {
                status = false;
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV)) {
            if (value == Constants.DriverDrowsyAlert.IPCVP) {
                status = true;
            } else {
                status = false;
            }
        } else if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL))) {
            if (value == Constants.DriverDrowsyAlert.VP || value == Constants.DriverDrowsyAlert.IPCVP) {
                status = true;
            } else {
                status = false;
            }

        } else if (isDT25VehicleModel(vehicleModel)) {
            if (value == Constants.DriverDrowsyAlert.VP
                    || value == Constants.DriverDrowsyAlert.IPCVP) {
                status = true;
            } else {
                status = false;
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE)) {
            mLogUtility.info(FeatureSetServiceLogIds.FSS_VEHICLE_MODEL, vehicleModel);
            mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS_FEATURE_ID, featureId);
            mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS_VALUE, value);
            int modelYear = mFeatureSetUtils
                    .readConfig(VehicleProxy.MODEL_YEAR);
            if (modelYear >= Constants.MODEL_YEAR_VALUE_23
                    && value == Constants.DriverDrowsyAlert.IPCVP) {
                status = true;
                mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS, status);
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);

        }
        return status;
    }


    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Intelligent_Speed_Function_Menu proxi
     */
    protected boolean getIntelligentSpeedFunctionMenu(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUCATO))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER))) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_INTELLIGENT_SPEED_LMTR_WITH_CONFIRMATION
                    .getFeatureId()
                    || featureId == FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId()) {
                if (value == FeatureAvailability.PRESENT) {
                    status = true;
                } else {
                    status = false;
                }
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS)) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE
                    .getFeatureId()) {
                int trafficSign = mFeatureSetUtils.readConfig(VehicleProxy.TRAFFIC_SIGN_RECOGNITION_MENU);
                if (trafficSign == FeatureAvailability.PRESENT) {
                    status = true;
                } else {
                    status = false;
                }
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)
                || isDT25VehicleModel(vehicleModel)) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE
                    .getFeatureId()) {
                int intelligentSpeedFunc = mFeatureSetUtils.readConfig(VehicleProxy.INTELLIGENT_SPEED_FUNCTION);
                if (intelligentSpeedFunc == FeatureAvailability.PRESENT) {
                    status = true;
                } else {
                    status = false;
                }
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TIPO)) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE
                    .getFeatureId()) {
                int intelligentSpeedFunc = mFeatureSetUtils.readConfig(VehicleProxy.INTELLIGENT_SPEED_FUNCTION_MENU);
                if (intelligentSpeedFunc == FeatureAvailability.PRESENT) {
                    status = true;
                } else {
                    status = false;
                }
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Memory_System proxi
     */
    protected boolean getMemorySystem(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)) {
            if (value == FeatureAvailability.PRESENT) {
                status = true;
            } else {
                status = false;
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS)) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_RKE_LINKED_TO_MEMORY.getFeatureId()) {
                if (value == FeatureAvailability.PRESENT) {
                    status = true;
                } else {
                    status = false;
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, featureId);
            }

        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
            if (value == FeatureAvailability.PRESENT) {
                status = true;
            } else {
                status = false;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);

        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Auto_Power_Folding_Mirrors proxi
     */
    protected boolean getAutoPowerFoldingMirrors(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV))
                || isDT25VehicleModel(vehicleModel)) {
            if (value == FeatureAvailability.PRESENT) {
                status = true;
            } else {
                status = false;
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE)) {
            mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS_FEATURE_ID, featureId);
            mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS_VALUE, value);
            mLogUtility.info(FeatureSetServiceLogIds.FSS_VEHICLE_MODEL, vehicleModel);
            int modelYear = mFeatureSetUtils
                    .readConfig(VehicleProxy.MODEL_YEAR);
            if (modelYear >= Constants.MODEL_YEAR_VALUE_23
                    && value == FeatureAvailability.PRESENT) {
                status = true;
                mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS, status);
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);

        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Country_Code proxi
     */
    protected boolean getCountryCode(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                && mVehicleModelYear >= MODEL_YEAR_VALUE_25)) {
            if (value != Constants.CountryCode.AUSTRALIA) {
                status = true;
            } else {
                status = false;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);

        }
        return status;
    }


    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Window with key FOB
     */
    protected boolean getWindowWithkeyFob(String vehicleModel, int value, int featureId) {
        boolean status = false;
        int comfortClosingopen = mFeatureSetUtils.readConfig(VehicleProxy.COMFORT_CLOSING_OPENING);
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)) {
            if (value == FeatureAvailability.PRESENT
                    || comfortClosingopen == FeatureAvailability.PRESENT) {
                status = true;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);

        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of HFRM_module proxi
     */
    protected boolean getHfrmModule(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TIPO))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV))) {
            if (value == FeatureAvailability.PRESENT) {
                status = true;
            } else {
                status = false;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);

        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        : current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status of CAN_Node_35 proxi
     */
    protected int getCanNode35(String vehicleModel, int value, int featureId) {

        int returnValue = 0;
        int geoLocationMenu = mFeatureSetUtils.readConfig(VehicleProxy.GEOLOCATION_MENU);
        int countryCode = mFeatureSetUtils.readConfig(VehicleProxy.COUNTRY_CODE);

        int eCallButtonVariant = mFeatureSetUtils.readConfig(VehicleProxy.ECALL_BUTTON_VARIANT);
        int eCallButtonConfig = mFeatureSetUtils.readConfig(VehicleProxy.ECALL_BUTTON_CONFIG);
        List<Integer> gdprList = mFeatureSetUtils.populateGdprCountries();
        boolean isGdprCountryAvailable = gdprList.contains(countryCode);

        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV)) {

            if (value == FeatureAvailability.PRESENT
                    && geoLocationMenu == FeatureAvailability.PRESENT && isGdprCountryAvailable) {

                returnValue = DEFAULT_VALUE_ONE;
            } else {
                returnValue = DEFAULT_VALUE;
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUCATO)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV)
                || isDT25VehicleModel(vehicleModel)) {
            if (value == FeatureAvailability.PRESENT
                    && geoLocationMenu == FeatureAvailability.PRESENT
                    && isGdprCountryAvailable) {
                if (eCallButtonVariant == Constants.ECallVariants.HELP
                        && eCallButtonConfig != Constants.ECallConfig.ABSENT) {
                    returnValue = DEFAULT_VALUE_THREE;
                } else if (eCallButtonVariant != Constants.ECallVariants.HELP
                        || eCallButtonConfig == Constants.ECallConfig.ABSENT) {
                    returnValue = DEFAULT_VALUE_TWO;
                } else {
                    returnValue = DEFAULT_VALUE;
                }
            } else {
                returnValue = DEFAULT_VALUE;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return returnValue;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Virtual Wall
     */
    protected boolean getVirtualWallStatus(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)) {
            if (value != Constants.MarketAreaProxy.NAFTA) {
                status = true;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Sirius SXM
     */
    protected boolean getSiriusSxmStatus(String vehicleModel, int value, int featureId) {
        boolean status = true;
        if (value == Constants.SdarsPresence.ABSENT) {
            status = false;
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of TBM Presence
     */
    protected boolean gettbm(String vehicleModel, int value, int featureId) {
        boolean status = false;


        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RU)) {
            int tbm = mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.TBM);
            if (tbm == Constants.CameraConstants.SET) {
                status = true;
            }
        } else if (value == Constants.CameraConstants.SET) {
            status = true;

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, featureId);
        }
        return status;
    }

    /**
     * @param value        : current value from vehicle config
     * @param vehicleModel : Current vehicle configuration
     * @param id           : feature id
     * @return boolean : status
     * @brief Method to get the status value of rear Defrost Mode feature
     */
    private boolean getHvacRStatus(String vehicleModel, int value, int id) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RU)) {
            if (value == Constants.CameraConstants.SET) {
                status = true;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, id);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get Pedestrian Emergency Status
     */
    protected boolean getPedestraianEmergencyStatus(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RU))) {
            if (value == Constants.CameraConstants.SET) {
                status = true;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of TBM Presence
     */
    private boolean getTbmStatus(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER)
                || isDT25VehicleModel(vehicleModel)) {
            if (value == Constants.CameraConstants.SET) {
                status = true;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Virtual Wall
     */
    protected boolean getFotaFunction(String vehicleModel, int value, int featureId) {
        boolean status = false;
        int canNode35 = mFeatureSetUtils.readConfig(VehicleProxy.CAN_NODE_35);
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TORO)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUCATO)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TIPO)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.STRADA)
                || isDT25VehicleModel(vehicleModel)) {
            if (canNode35 == FeatureAvailability.PRESENT) {
                status = true;
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS)) {
            if (canNode35 == FeatureAvailability.PRESENT && value == FeatureAvailability.PRESENT) {
                status = true;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status Surround View Camera Delay
     */
    protected boolean getSurroundViewCameraDelay(String vehicleModel, int value, int featureId) {
        boolean status = false;
        int fullCentralVisionProcessing = mFeatureSetUtils
                .readConfig(Constants.PNetVehicleProxy.FULL_CENTRAL_VISION_PROCESSING);
        int rearViewCamera = mFeatureSetUtils
                .readConfig(Constants.PNetVehicleProxy.REAR_VIEW_CAMERA);
        int cvpm = mFeatureSetUtils
                .readConfig(Constants.PNetVehicleProxy.CVPM);
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)) {
            if (value == FeatureAvailability.PRESENT
                    && cvpm == Constants.CameraConstants.SET
                    && rearViewCamera == Constants.CameraConstants.NOT_SET
                    && fullCentralVisionProcessing == FeatureAvailability.PRESENT) {
                status = true;
            }
        }

        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Tilt Mirror in Reverse
     */
    protected boolean getTiltReverseMirrorStatus(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)) {
            if (value == FeatureAvailability.PRESENT) {
                status = true;
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)) {
            if (mVehicleModelYear >= Constants.MODEL_YEAR_VALUE_25) {
                if (value == FeatureAvailability.PRESENT) {
                    status = true;
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Head light with wipers
     */
    protected boolean getHeadlightWithWipresStatus(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER)) {
            if (value == FeatureAvailability.PRESENT) {
                status = true;
            }

        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)) {
            int twilightSensorStatus = mFeatureSetUtils.readConfig(VehicleProxy.TWILIGHT_SENSOR);
            if (twilightSensorStatus == FeatureAvailability.PRESENT) {
                status = true;
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                && (mVehicleModelYear >= MODEL_YEAR_VALUE_25)) {
            int twilightSensorStatus = mFeatureSetUtils.readConfig(VehicleProxy.TWILIGHT_SENSOR);
            if (twilightSensorStatus == FeatureAvailability.PRESENT) {
                status = true;
            } else {
                status = false;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }

        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Park sense event based camera view setting
     */
    protected boolean getParkSenseEventBasedCameraViewSetting(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)) {
            if (value == FeatureAvailability.PRESENT) {
                status = true;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);


        }

        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Virtual Wall
     */
    protected int getAlternateRearBlower(String vehicleModel, int value, int featureId) {
        int returnVAlue = DEFAULT_VALUE;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV)) {
            if (value == FeatureAvailability.PRESENT) {
                returnVAlue = DEFAULT_VALUE_ONE;
            }
        }

        return returnVAlue;
    }


    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Rear Seat Reminder alert
     */
    protected int getRearSeatReminderAlert_wl(String vehicleModel, int value, int featureId) {
        int returnVAlue = DEFAULT_VALUE;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)) {
            if (value == FeatureAvailability.PRESENT) {
                returnVAlue = DEFAULT_VALUE_ONE;
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                && mVehicleModelYear >= Constants.MODEL_YEAR_VALUE_25) {
            if (value == FeatureAvailability.PRESENT) {
                returnVAlue = DEFAULT_VALUE_ONE;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return returnVAlue;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Rear Seat Reminder alert
     */
    protected int getTrafficSignAssistOffset(String vehicleModel, int value, int featureId) {
        int returnVAlue = DEFAULT_VALUE;
        int marketArea = mFeatureSetUtils.readConfig(VehicleProxy.MARKET_AREA);
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)) {
            if (value == FeatureAvailability.PRESENT
                    && marketArea == Constants.MarketAreaProxy.NAFTA) {
                returnVAlue = DEFAULT_VALUE_ONE;
            } else if (value == FeatureAvailability.PRESENT
                    && marketArea != Constants.MarketAreaProxy.NAFTA) {
                returnVAlue = DEFAULT_VALUE_TWO;
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
            }
        }

        return returnVAlue;
    }


    /**
     * @return status : get lofc status
     * @brief Method to get lofc status
     */
    public boolean getLofcStatus() {
        TraceLog.entryLog();
        boolean status = true;
        int regionChina;
        int eolResetValue;
        int countryCodeGen2 = mFeatureSetUtils.readConfig(VehicleProxy.COUNTRY_CODE);
        if (mLofcMap.containsKey(Constants.REGION_CHINA)) {
            Log.i(TAG, "getLofcStatus  regionChina map contains key");
            regionChina = mLofcMap.get(Constants.REGION_CHINA);
        } else {
            regionChina = getRegionValue();
        }
        if (mLofcMap.containsKey(Constants.EOL_RESET)) {
            TraceLog.log(Log.INFO, TAG, "getLofcStatus  eolResetValue map contains key");
            eolResetValue = mLofcMap.get(Constants.EOL_RESET);
        } else {
            eolResetValue = getEolResetValue();
        }
        Log.i(TAG, "getLofcStatus regionChina" + regionChina);
        Log.i(TAG, "getLofcStatus eolResetValue" + eolResetValue);
        String vehicleModel = mFeatureSetUtils.getVehicleModel();
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUCATO)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TIPO)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX)
                || isDT25VehicleModel(vehicleModel)) {
            if ((eolResetValue == Constants.EolStatus.EXECUTED && regionChina == DEFAULT_VALUE_ONE)
                    || (eolResetValue == Constants.EolStatus.EXECUTED
                    && (countryCodeGen2 == Constants.CountryCode.SOUTH_KOREA))) {
                status = false;
            }
        }
        TraceLog.log(Log.INFO, TAG, "getLofcStatus  staus " + status);
        return status;
    }


    /**
     * @return status : get lofc status
     * @brief Method to get lofc status
     */
    public boolean getLofcStatusGen3() {
        TraceLog.entryLog();
        Log.i(TAG, "getLofcStatusGen3");

        boolean status = true;
        int regionChina;
        int eolResetValue;
        int destination = mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.DESTINATION);
        if (mLofcMap.containsKey(Constants.REGION_CHINA)) {
            Log.i(TAG, "getLofcStatus  regionChina map contains key");
            regionChina = mLofcMap.get(Constants.REGION_CHINA);
        } else {
            regionChina = getRegionValue();
        }
        if (mLofcMap.containsKey(Constants.EOL_RESET)) {
            TraceLog.log(Log.INFO, TAG, "getLofcStatus  eolResetValue map contains key");
            Log.i(TAG, "getLofcStatus  eolResetValue map contains key");
            eolResetValue = mLofcMap.get(Constants.EOL_RESET);
        } else {
            eolResetValue = getEolResetValue();
        }
        Log.i(TAG, "getLofcStatus regionChina" + regionChina);
        Log.i(TAG, "getLofcStatus eolResetValue" + eolResetValue);
        String vehicleModel = mFeatureSetUtils.getVehicleModel();
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RU)) {
            if ((eolResetValue == Constants.EolStatus.EXECUTED && regionChina == DEFAULT_VALUE_ONE)
                    || (eolResetValue == Constants.EolStatus.EXECUTED
                    && destination == Constants.CountryCode.SOUTH_KOREA)) {
                status = false;
            }
        }
        TraceLog.log(Log.INFO, TAG, "getLofcStatus  staus " + status);
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of PNet Features.
     */
    protected boolean getPnetStatus(String vehicleModel, int value, int featureId) {
        return true;
    }


    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of PNet Features.
     */
    protected int getPnetIntegerStatus(String vehicleModel, int value, int featureId) {
        int returnValue = DEFAULT_VALUE;
        return returnValue;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Camera settings
     */
    protected boolean getCameraStatus(String vehicleModel, int value, int featureId) {
        boolean status = false;
        int rearViewCamera = mFeatureSetUtils.readConfig(VehicleProxy.REAR_CAMERA);
        int surroundViewCamera = mFeatureSetUtils.readConfig(VehicleProxy.SURROUND_VIEW_CAMERA);
        int forwardFacingCamera = mFeatureSetUtils.readConfig(VehicleProxy.FORWARD_FACING_CAMERA);
        int canNode81 = mFeatureSetUtils.readConfig(VehicleProxy.CAN_NODE_81);
        int canNode24 = mFeatureSetUtils.readConfig(VehicleProxy.CAN_NODE_24);
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)) {
            if (featureId == FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_DELAY.getFeatureId()
                    || (featureId == FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_GUIDELINES.getFeatureId())) {
                if (rearViewCamera == FeatureAvailability.PRESENT
                        || (rearViewCamera == FeatureAvailability.ABSENT
                        && surroundViewCamera == FeatureAvailability.ABSENT
                        && forwardFacingCamera == FeatureAvailability.PRESENT
                        && value == FeatureAvailability.PRESENT)) {
                    status = true;
                }
            } else if (featureId == FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA_DELAY.getFeatureId()
                    || featureId == FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA_GUIDELINES.getFeatureId()) {
                if (rearViewCamera == FeatureAvailability.ABSENT
                        && surroundViewCamera == FeatureAvailability.PRESENT
                        && value == FeatureAvailability.PRESENT) {
                    status = true;
                }

            } else if (featureId == FeatureSet.FEATURE_CAMERA_FORWARD_FACING_CAMERA_GUIDELINES.getFeatureId()) {
                if ((rearViewCamera == FeatureAvailability.ABSENT
                        && surroundViewCamera == FeatureAvailability.PRESENT
                        && value == FeatureAvailability.PRESENT)
                        || (rearViewCamera == FeatureAvailability.ABSENT
                        && surroundViewCamera == FeatureAvailability.ABSENT
                        && forwardFacingCamera == FeatureAvailability.PRESENT
                        && value == FeatureAvailability.PRESENT)) {
                    status = true;
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, featureId);
            }

        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS)) {
            if (featureId == FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_DELAY.getFeatureId()
                    || (featureId == FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_GUIDELINES.getFeatureId())) {
                if (rearViewCamera == FeatureAvailability.PRESENT) {
                    status = true;
                }
            } else if (featureId == FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA_DELAY.getFeatureId()
                    || featureId == FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA_GUIDELINES.getFeatureId()) {
                if (rearViewCamera == FeatureAvailability.ABSENT
                        && surroundViewCamera == FeatureAvailability.PRESENT
                        && canNode81 == FeatureAvailability.PRESENT) {
                    status = true;
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, featureId);
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.STRADA)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TORO)) {
            if (featureId == FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_DELAY.getFeatureId()
                    || (featureId == FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_GUIDELINES.getFeatureId())) {
                status = true;
            }

        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUCATO)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TIPO)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV)) {
            mLogUtility.info(FeatureSetServiceLogIds.FSS_VEHICLE_MODEL, vehicleModel);
            if (featureId == FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_DELAY.getFeatureId()
                    || (featureId == FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_GUIDELINES.getFeatureId())) {
                mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_IS_AVAILABLE_FEATURE_ID, featureId);
                if (rearViewCamera == FeatureAvailability.PRESENT) {
                    status = true;
                    mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS, status);
                }
            } else if (featureId == FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA_DELAY.getFeatureId()
                    || (featureId == FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA_GUIDELINES.getFeatureId())) {
                mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_IS_AVAILABLE_FEATURE_ID, featureId);
                if ((rearViewCamera == FeatureAvailability.ABSENT)
                        && surroundViewCamera == FeatureAvailability.PRESENT) {
                    status = true;
                    mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS, status);
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, featureId);
            }
        } else if (isDT25VehicleModel(vehicleModel)) {
            if (featureId == FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_DELAY.getFeatureId()) {
                if (rearViewCamera == FeatureAvailability.PRESENT) {
                    status = true;
                }
            } else if (featureId == FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_GUIDELINES.getFeatureId()) {
                if (rearViewCamera == FeatureAvailability.PRESENT) {
                    status = true;
                    int bodyTypes = mFeatureSetUtils.readConfig(VehicleProxy.BODY_TYPES);
                    if (bodyTypes != Constants.BodyTypes.TYPE_7) {
                        int rearViewCameraType =
                                mFeatureSetUtils.readConfig(VehicleProxy.REAR_VIEW_CAMERA_TYPE);
                        if (rearViewCameraType == Constants.RearViewCameraType.ANALOGIC) {
                            status = false;
                        }
                    }
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, featureId);
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.FSS_VEHICLE_MODEL, vehicleModel);
        }

        return status;
    }


    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Nav_Presence proxi
     */
    protected boolean getNavPresence(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA)
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE))) {
            if (featureId == FeatureSet.FEATURE_NAVI_NAV.getFeatureId()) {
                if (value == FeatureAvailability.PRESENT) {
                    status = true;
                } else {
                    status = false;
                }
            } else {
                status = false;
            }

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Clima_type proxi
     */
    protected boolean getClimaType(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_REAR_RIGHT_TEMP.getFeatureId()) {
                if (value == Constants.ClimaZone.ZONE_4) {
                    status = true;
                } else {
                    status = false;
                }
            } else if (featureId == FeatureSet.FEATURE_VEHICLE_REAR_AUTO_TEMPERATURE.getFeatureId()
                    || featureId == FeatureSet.FEATURE_VEHICLE_REAR_LEFT_TEMP.getFeatureId()) {
                if (value == Constants.ClimaZone.ZONE_4
                        || value == Constants.ClimaZone.ZONE_3) {
                    status = true;
                } else {
                    status = false;
                }
            } else if (featureId == FeatureSet.FEATURE_VEHICLE_PASSENGER_TEMPERATURE.getFeatureId()
                    || (featureId == FeatureSet.FEATURE_VEHICLE_SYNC.getFeatureId())) {
                if (value == Constants.ClimaZone.ZONE_3 || value == Constants.ClimaZone.ZONE_4
                        || (value == Constants.ClimaZone.ZONE_2)) {
                    status = true;
                } else {
                    status = false;
                }
            } else if (featureId == FeatureSet.FEATURE_VEHICLE_HVAC_REAR_POWER.getFeatureId()) {
                if (value == Constants.ClimaZone.ZONE_3 || value == Constants.ClimaZone.ZONE_4) {
                    status = true;
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, featureId);
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA)
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS))) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_PASSENGER_TEMPERATURE.getFeatureId()
                    || (featureId == FeatureSet.FEATURE_VEHICLE_SYNC.getFeatureId())) {
                if (value == Constants.ClimaZone.ZONE_3 || value == Constants.ClimaZone.ZONE_4
                        || (value == Constants.ClimaZone.ZONE_2)) {
                    status = true;
                } else {
                    status = false;
                }
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of EPB_Maintenance_Menu proxi
     */
    protected boolean getEpbMaintenanceMenu(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV)
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUCATO))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX))) {
            if (value == FeatureAvailability.PRESENT) {
                status = true;
            } else {
                status = false;
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)) {
            status = true;
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
            status = true;
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);

        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Headlamp_Delay_Feature proxi
     */
    protected boolean getHeadLampDelayFeature(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV)
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TIPO))) {
            if (value == FeatureAvailability.PRESENT) {
                status = true;
            } else {
                status = false;
            }
        } else if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE))) {
            status = true;
        } else if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK))) {
            int brandConfiguration = mFeatureSetUtils.readConfig(VehicleProxy.BRAND_CONFIGURATION_2);
            if (brandConfiguration == BrandConfiguration.JEEP) {
                status = true;
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)) {
            if (mVehicleModelYear >= Constants.MODEL_YEAR_VALUE_25) {
                if (value == FeatureAvailability.PRESENT) {
                    status = true;
                } else {
                    status = false;
                }
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Blind_Spot_Monitoring proxi
     */
    protected boolean getBlindSpotMonitoring(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV)
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL))) {
            if (value == FeatureAvailability.PRESENT) {
                status = true;
            } else {
                status = false;
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)) {
            if (mVehicleModelYear >= Constants.MODEL_YEAR_VALUE_25) {
                if (value == FeatureAvailability.PRESENT) {
                    status = true;
                } else {
                    status = false;
                }
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS)
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUCATO))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TIPO))) {
            int canNode51 = mFeatureSetUtils.readConfig(VehicleProxy.CAN_NODE_51_LBSS);
            int canNode52 = mFeatureSetUtils.readConfig(VehicleProxy.CAN_NODE_52_RBSS);
            if (canNode51 == FeatureAvailability.PRESENT && canNode52 == FeatureAvailability.PRESENT) {
                status = true;
            } else {
                status = false;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Hybrid_Type proxi
     */
    protected boolean getHybridType(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV)) {
            if (value == FeatureAvailability.PRESENT) {
                status = true;
            } else {
                status = false;
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS)) {
            int canNode98 = mFeatureSetUtils.readConfig(VehicleProxy.CAN_NODE_98);
            if (canNode98 == FeatureAvailability.PRESENT) {
                status = true;
            } else {
                status = false;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Can_Node_98 proxi
     */
    protected boolean getCanNode98(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS)) {
            int eSave = mFeatureSetUtils.readConfig(VehicleProxy.ESAVE_MENU);
            if (value == FeatureAvailability.PRESENT && eSave == FeatureAvailability.PRESENT) {
                status = true;
            } else {
                status = false;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Projection_mode_Selection proxi
     */
    protected boolean getProjectionModeSelection(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS)) {
            int countryCode = mFeatureSetUtils.readConfig(VehicleProxy.COUNTRY_CODE);
            if (countryCode == Constants.CountryCode.CHINA) {
                status = true;
            } else {
                status = false;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Forward_facing_Camera proxi
     */
    protected boolean getForwardFacingCamera(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)) {
            if (featureId == FeatureSet.FEATURE_CAMERA_FORWARD_FACING.getFeatureId()) {
                int surroundViewCam = mFeatureSetUtils.readConfig(VehicleProxy.SURROUND_VIEW_CAMERA);
                int cvPam = mFeatureSetUtils.readConfig(VehicleProxy.CVPAM_PRESENCE);
                if ((surroundViewCam == FeatureAvailability.PRESENT && cvPam == FeatureAvailability.PRESENT)
                        || (value == FeatureAvailability.PRESENT && cvPam == FeatureAvailability.PRESENT)) {
                    status = true;
                }
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of Surround_View_Camera proxi
     */
    protected boolean getSurroundViewCamera(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)) {
            if (featureId == FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId()) {

                int cvPam = mFeatureSetUtils.readConfig(VehicleProxy.CVPAM_PRESENCE);
                if (value == FeatureAvailability.PRESENT && cvPam == FeatureAvailability.PRESENT) {
                    status = true;
                }
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS)) {
            if (featureId == FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId()) {
                int canNode81 = mFeatureSetUtils.readConfig(VehicleProxy.CAN_NODE_81);
                if (value == FeatureAvailability.PRESENT && canNode81 == FeatureAvailability.PRESENT) {
                    status = true;
                }
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER)) {
            mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS_VALUE, value);
            if (featureId == FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId()) {
                if (value == FeatureAvailability.PRESENT) {
                    status = true;
                    mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS, status);
                }
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of SIDE_DISTANCE_WARNING proxi
     */
    protected boolean getSideDistanceWarningStatus(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV)
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUCATO))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV))) {
            if (value == FeatureAvailability.PRESENT) {
                status = true;
            } else {
                status = false;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of CAN_NOE_50 proxi
     */
    protected boolean getGen2ComfortStatus(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV)
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV))) {
            if (value == FeatureAvailability.PRESENT) {
                status = true;
            } else {
                status = false;
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE)
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA))) {
            int integratedClimateTouchScreen = mFeatureSetUtils
                    .readConfig(VehicleProxy.INTEGRATED_CLIMATE_TOUCHSCREEN);
            if (integratedClimateTouchScreen == FeatureAvailability.PRESENT) {
                status = true;
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, featureId);
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return status;
    }


    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status of Heated_Seat proxi
     */
    protected int getIntegerHeatedSeat(String vehicleModel, int value, int featureId) {
        int returnValue = DEFAULT_VALUE;
        int remoteStart = mFeatureSetUtils.readConfig(VehicleProxy.REMOTE_START);
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_AUTO_ON_DRIVER_COMFORT.getFeatureId()) {
                if (value == Constants.HeatedSeats.FRONT_SEATS
                        || value == Constants.HeatedSeats.FRONT_AND_REAR_SEATS) {

                    if (remoteStart == FeatureAvailability.ABSENT) {
                        returnValue = Constants.HeatedSeatLevel.LEVEL_2;
                    } else if (remoteStart == FeatureAvailability.PRESENT) {
                        returnValue = Constants.HeatedSeatLevel.LEVEL_3;
                    } else {
                        mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, featureId);
                    }
                } else {
                    mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, featureId);
                }
            } else if (featureId == FeatureSet.FEATURE_VEHICLE_DRIVER_HEATED_SEAT_WITH_LEVEL.getFeatureId()
                    || featureId == FeatureSet.FEATURE_VEHICLE_PASS_HEATED_SEAT_WITH_LEVEL.getFeatureId()) {
                int heatedSeatLevel = mFeatureSetUtils.readConfig(VehicleProxy.HEATED_SEAT_LEVELS);
                if (value != Constants.HeatedSeats.FRONT_SEATS
                        && value != Constants.HeatedSeats.FRONT_AND_REAR_SEATS) {
                    returnValue = FeatureSetServiceConstants.HeatedSeatLevel.ABSENT;
                } else if (heatedSeatLevel == Constants.HeatedSeatLevel.LEVEL_1) {
                    returnValue = FeatureSetServiceConstants.HeatedSeatLevel.LEVEL_1;
                } else if (heatedSeatLevel == Constants.HeatedSeatLevel.LEVEL_2) {
                    returnValue = FeatureSetServiceConstants.HeatedSeatLevel.LEVEL_2;
                } else if (heatedSeatLevel == Constants.HeatedSeatLevel.LEVEL_3) {
                    returnValue = FeatureSetServiceConstants.HeatedSeatLevel.LEVEL_3;
                } else {
                    returnValue = FeatureSetServiceConstants.HeatedSeatLevel.LEVEL_1;

                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, featureId);
            }

        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV)) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_DRIVER_HEATED_SEAT_WITH_LEVEL.getFeatureId()
                    || featureId == FeatureSet.FEATURE_VEHICLE_PASS_HEATED_SEAT_WITH_LEVEL.getFeatureId()) {

                if (value != Constants.HeatedSeats.FRONT_SEATS
                        && value != Constants.HeatedSeats.FRONT_AND_REAR_SEATS) {
                    returnValue = FeatureSetServiceConstants.HeatedSeatLevel.ABSENT;
                } else {
                    returnValue = FeatureSetServiceConstants.HeatedSeatLevel.LEVEL_1;
                }
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, featureId);
            }

        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS)) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_AUTO_ON_DRIVER_COMFORT.getFeatureId()) {
                if (value == Constants.HeatedSeats.ABSENT || value == Constants.HeatedSeats.NOT_USED) {
                    returnValue = Constants.DEFAULT_VALUE;
                } else if (value == Constants.HeatedSeats.FRONT_SEATS
                        || value == Constants.HeatedSeats.FRONT_AND_REAR_SEATS) {
                    if (remoteStart == FeatureSetServiceConstants.HeatedSeatLevel.ABSENT) {
                        returnValue = Constants.HeatedSeatLevel.LEVEL_2;
                    } else if (remoteStart == FeatureAvailability.PRESENT) {
                        returnValue = Constants.HeatedSeatLevel.LEVEL_3;
                    } else {
                        mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, featureId);
                    }

                } else {
                    mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, featureId);
                }
            } else if (featureId == FeatureSet.FEATURE_VEHICLE_DRIVER_HEATED_SEAT_WITH_LEVEL.getFeatureId()
                    || featureId == FeatureSet.FEATURE_VEHICLE_PASS_HEATED_SEAT_WITH_LEVEL.getFeatureId()) {
                if (value != Constants.HeatedSeats.FRONT_SEATS
                        && value != Constants.HeatedSeats.FRONT_AND_REAR_SEATS) {
                    returnValue = FeatureSetServiceConstants.HeatedSeatLevel.ABSENT;
                } else {
                    returnValue = FeatureSetServiceConstants.HeatedSeatLevel.LEVEL_2;
                }
            }  else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, featureId);
            }

        } else if (isDT25VehicleModel(vehicleModel)) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_AUTO_ON_DRIVER_COMFORT.getFeatureId()) {
                if (value == Constants.HeatedSeats.FRONT_SEATS
                        || value == Constants.HeatedSeats.FRONT_AND_REAR_SEATS) {
                    if (remoteStart == FeatureAvailability.ABSENT) {
                        returnValue = Constants.HeatedSeatLevel.LEVEL_2;
                    } else if (remoteStart == FeatureAvailability.PRESENT) {
                        returnValue = Constants.HeatedSeatLevel.LEVEL_3;
                    } else {
                        mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, featureId);
                    }
                } else {
                    mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, featureId);
                }
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return returnValue;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status of Cooled_Seats proxi
     */
    protected int getIntegerCooledSeats(String vehicleModel, int value, int featureId) {
        mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS_FEATURE_ID, featureId);
        mLogUtility.info(FeatureSetServiceLogIds.FSS_VEHICLE_MODEL, vehicleModel);
        mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS_VALUE, "cooled seat " + value);

        int returnValue = DEFAULT_VALUE;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)) {
            TraceLog.log(TAG, "vehicle model condition satisfied ");

            if (featureId == FeatureSet.FEATURE_VEHICLE_DRIVER_VENTED_SEAT_WITH_LEVEL.getFeatureId()
                    || featureId == FeatureSet.FEATURE_VEHICLE_PASS_VENTED_SEAT_WITH_LEVEL.getFeatureId()) {
                int heatedSeatLevel = mFeatureSetUtils.readConfig(VehicleProxy.HEATED_SEAT_LEVELS);
                mLogUtility.info(FeatureSetServiceLogIds
                        .FSS_CONFIG_MANAGER_GET_STATUS_VALUE, "heated seat level " + heatedSeatLevel);


                if (value != Constants.CooledSeats.FRONT_SEATS
                        && value != Constants.CooledSeats.FRONT_AND_REAR_SEATS) {
                    returnValue = FeatureSetServiceConstants.HeatedSeatLevel.ABSENT;

                } else if (heatedSeatLevel == Constants.HeatedSeatLevel.LEVEL_1) {
                    returnValue = FeatureSetServiceConstants.HeatedSeatLevel.LEVEL_1;
                } else if (heatedSeatLevel == Constants.HeatedSeatLevel.LEVEL_2) {
                    returnValue = FeatureSetServiceConstants.HeatedSeatLevel.LEVEL_2;
                } else if (heatedSeatLevel == Constants.HeatedSeatLevel.LEVEL_3) {
                    returnValue = FeatureSetServiceConstants.HeatedSeatLevel.LEVEL_3;
                } else {
                    returnValue = FeatureSetServiceConstants.HeatedSeatLevel.ABSENT;
                }
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS)) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_DRIVER_VENTED_SEAT_WITH_LEVEL.getFeatureId()
                    || featureId == FeatureSet.FEATURE_VEHICLE_PASS_VENTED_SEAT_WITH_LEVEL.getFeatureId()) {
                if (value != Constants.CooledSeats.FRONT_SEATS
                        && value != Constants.CooledSeats.FRONT_AND_REAR_SEATS) {
                    returnValue = FeatureSetServiceConstants.HeatedSeatLevel.ABSENT;
                } else {
                    returnValue = FeatureSetServiceConstants.HeatedSeatLevel.LEVEL_2;
                }
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS, "return value " + returnValue);

        return returnValue;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status of Heated_Steering_Wheel proxi
     */
    protected int getIntegerHeatedSteeringWheel(String vehicleModel, int value, int featureId) {
        int returnValue = DEFAULT_VALUE;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)) {
            int heatedSteeringWheelLevels = mFeatureSetUtils
                    .readConfig(VehicleProxy.HEATED_STEERING_WHEEL_LEVELS);
            if (value == FeatureAvailability.PRESENT) {
                if (heatedSteeringWheelLevels == Constants.HeatedSteeringWheelLevel.LEVEL_1) {
                    returnValue = FeatureSetServiceConstants.HeatedSteeringWheelLevel.LEVEL_1;
                } else if (heatedSteeringWheelLevels == Constants.HeatedSteeringWheelLevel.LEVEL_2) {
                    returnValue = FeatureSetServiceConstants.HeatedSteeringWheelLevel.LEVEL_1;
                } else if (heatedSteeringWheelLevels == Constants.HeatedSteeringWheelLevel.LEVEL_3) {
                    returnValue = FeatureSetServiceConstants.HeatedSteeringWheelLevel.LEVEL_3;
                } else {
                    returnValue = FeatureSetServiceConstants.HeatedSteeringWheelLevel.LEVEL_1;
                }
            } else {
                returnValue = FeatureSetServiceConstants.HeatedSteeringWheelLevel.ABSENT;
            }

        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)) {
            if (mVehicleModelYear >= Constants.MODEL_YEAR_VALUE_25) {
                int heatedSteeringWheelLevels = mFeatureSetUtils
                        .readConfig(VehicleProxy.HEATED_STEERING_WHEEL_LEVELS);
                if (value == FeatureAvailability.PRESENT) {
                    if (heatedSteeringWheelLevels == Constants.HeatedSteeringWheelLevel.LEVEL_1) {
                        returnValue = FeatureSetServiceConstants.HeatedSteeringWheelLevel.LEVEL_1;
                    } else if (heatedSteeringWheelLevels == Constants.HeatedSteeringWheelLevel.LEVEL_2) {
                        returnValue = FeatureSetServiceConstants.HeatedSteeringWheelLevel.LEVEL_1;
                    } else if (heatedSteeringWheelLevels == Constants.HeatedSteeringWheelLevel.LEVEL_3) {
                        returnValue = FeatureSetServiceConstants.HeatedSteeringWheelLevel.LEVEL_3;
                    } else {
                        returnValue = FeatureSetServiceConstants.HeatedSteeringWheelLevel.LEVEL_1;
                    }
                } else {
                    returnValue = FeatureSetServiceConstants.HeatedSteeringWheelLevel.ABSENT;
                }
            }

        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS)) {
            if (value == FeatureAvailability.ABSENT) {
                returnValue = FeatureSetServiceConstants.HeatedSteeringWheelLevel.ABSENT;
            } else {
                returnValue = FeatureSetServiceConstants.HeatedSteeringWheelLevel.LEVEL_1;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }

        return returnValue;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status of Forward_Facing_Camera proxi
     */
    protected int getIntegerForwardFacincCamera(String vehicleModel, int value, int featureId) {
        int returnValue = DEFAULT_VALUE;

        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_AUTOSHOW_OFF_ROAD_FEATURES.getFeatureId()) {
                if (value == FeatureAvailability.ABSENT) {
                    returnValue = Constants.ForwardFacingCamera.NOT_USED;
                } else if (value == FeatureAvailability.PRESENT) {
                    int offRoadPages = mFeatureSetUtils.readConfig(VehicleProxy.OFF_ROAD_PAGES);
                    if (offRoadPages == FeatureAvailability.ABSENT) {
                        returnValue = Constants.ForwardFacingCamera.LEVEL_1;
                    } else if (offRoadPages == FeatureAvailability.PRESENT) {
                        returnValue = Constants.ForwardFacingCamera.LEVEL_2;
                    } else {
                        mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, featureId);
                    }
                } else {
                    mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, featureId);
                }
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return returnValue;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status of Brand_Configuration2 proxi
     */
    protected int getIntegerBrandConfiguration2(String vehicleModel, int value, int featureId) {
        int returnValue = DEFAULT_VALUE;
        int fuelType = mFeatureSetUtils.readConfig(VehicleProxy.FUEL_TYPE);
        int clusterDisplay = mFeatureSetUtils.readConfig(VehicleProxy.CLUSTER_DISPLAY_TYPE);
        if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TIPO))) {
            if (value == BrandConfiguration.JEEP) {
                returnValue = Constants.TripAvailability.INVALID;
            } else if (fuelType == Constants.FuelType.CNG || fuelType == Constants.FuelType.GPL) {
                returnValue = Constants.TripAvailability.PARTICULAR_LAYOUT;
            } else if (clusterDisplay == Constants.ClusterDisplayType.BASE_DISPLAY) {
                returnValue = Constants.TripAvailability.BASE_DISPLAY;
            } else {
                returnValue = Constants.TripAvailability.OTHER_BASE_DISPLAY;
            }
        } else if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK))) {
            if (value == BrandConfiguration.JEEP) {
                returnValue = Constants.TripAvailability.INVALID;
            } else if (fuelType == Constants.FuelType.CNG || fuelType == Constants.FuelType.GPL) {
                returnValue = Constants.TripAvailability.PARTICULAR_LAYOUT;
            } else if (clusterDisplay == Constants.ClusterDisplayType.BASE_DISPLAY) {
                returnValue = Constants.TripAvailability.BASE_DISPLAY_ARGOX;
            } else {
                returnValue = Constants.TripAvailability.OTHER_BASE_DISPLAY_ARGOX;
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE)) {
            mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS_FEATURE_ID, featureId);
            mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS_VALUE, value);
            mLogUtility.info(FeatureSetServiceLogIds.FSS_VEHICLE_MODEL, vehicleModel);
            int modelYear = mFeatureSetUtils
                    .readConfig(VehicleProxy.MODEL_YEAR);
            if (modelYear >= Constants.MODEL_YEAR_VALUE_23
                    || value == BrandConfiguration.JEEP) {
                returnValue = Constants.TripAvailability.INVALID;
                mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS, returnValue);
            } else if (fuelType == Constants.FuelType.CNG || fuelType == Constants.FuelType.GPL) {
                returnValue = Constants.TripAvailability.PARTICULAR_LAYOUT;
                mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS, returnValue);
            } else if (clusterDisplay == Constants.ClusterDisplayType.BASE_DISPLAY) {
                returnValue = Constants.TripAvailability.BASE_DISPLAY_RENEGADE;
                mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS, returnValue);
            } else {
                returnValue = Constants.TripAvailability.OTHER_BASE_DISPLAY_RENEGADE;
                mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS, returnValue);
            }
        } else if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUCATO))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER))) {
            if (value == BrandConfiguration.JEEP) {
                returnValue = Constants.TripAvailability.INVALID;
            } else if (fuelType == Constants.FuelType.CNG || fuelType == Constants.FuelType.GPL) {
                returnValue = Constants.TripAvailability.PARTICULAR_LAYOUT;
            } else {
                returnValue = Constants.TripAvailability.OTHER_BASE_DISPLAY;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }

        return returnValue;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status of Half_Torque_Sensibility proxi
     */
    protected int getIntegerHalfTorqueSensibility(String vehicleModel, int value, int featureId) {
        int returnValue = DEFAULT_VALUE;

        if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUCATO))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TIPO))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER))) {
            if (value == Constants.HalfTorqueSensibilityLevel.LEVEL_2) {
                returnValue = DEFAULT_VALUE_TWO;
            } else if (value == Constants.HalfTorqueSensibilityLevel.LEVEL_3) {
                returnValue = DEFAULT_VALUE_ONE;
            } else {
                returnValue = DEFAULT_VALUE;
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)
                || isDT25VehicleModel(vehicleModel)) {
            int laneAssist = mFeatureSetUtils.readConfig(VehicleProxy.LANE_ASSIST);
            if (laneAssist == Constants.LaneAssistLevel.LANE_DEPARTURE_WARING_AND_KEEP_ASSIST
                    || laneAssist == Constants.LaneAssistLevel.ACTIVE_LANE_MANAGEMENT) {
                returnValue = DEFAULT_VALUE_TWO;
            } else {
                returnValue = DEFAULT_VALUE;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return returnValue;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status of Half_Hmi_settings proxi
     */
    protected int getIntegerHalfHmiSettings(String vehicleModel, int value, int featureId) {
        int returnValue = DEFAULT_VALUE;

        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV)
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUCATO))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.FASTBACK))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TIPO))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER))) {
            if (value == Constants.HalfTorqueSensibilityLevel.LEVEL_2) {
                returnValue = DEFAULT_VALUE_TWO;
            } else if (value == Constants.HalfTorqueSensibilityLevel.LEVEL_3) {
                returnValue = DEFAULT_VALUE_ONE;
            } else {
                returnValue = DEFAULT_VALUE;
            }
        } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)
                || isDT25VehicleModel(vehicleModel)) {
            int laneAssist = mFeatureSetUtils.readConfig(VehicleProxy.LANE_ASSIST);
            if (laneAssist == Constants.LaneAssistLevel.LANE_DEPARTURE_WARING_AND_KEEP_ASSIST
                    || laneAssist == Constants.LaneAssistLevel.ACTIVE_LANE_MANAGEMENT) {
                returnValue = DEFAULT_VALUE_TWO;
            } else {
                returnValue = DEFAULT_VALUE;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return returnValue;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status of Country_Code proxi
     */
    protected int getIntegerCountryCode(String vehicleModel, int value, int featureId) {
        int returnValue = DEFAULT_VALUE;

        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV)
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUCATO))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TIPO))
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER))) {

            int marketAreaCode = mFeatureSetUtils.getMarketAreaValue(value);

            if (marketAreaCode == Constants.MarketAreaProxy.NAFTA) {
                returnValue = DEFAULT_VALUE;
            } else if (marketAreaCode == Constants.MarketAreaProxy.EMEA) {
                returnValue = DEFAULT_VALUE_ONE;
            } else if (marketAreaCode == Constants.MarketAreaProxy.LATAM) {
                returnValue = DEFAULT_VALUE_TWO;
            } else if (marketAreaCode == Constants.MarketAreaProxy.APAC) {
                returnValue = DEFAULT_VALUE_THREE;
            } else {
                if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.F500BEV))
                        || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUCATO))
                        || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TIPO))) {
                    returnValue = DEFAULT_VALUE_ONE;
                } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.COMPASS)
                        || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUV)
                        || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER)) {
                    returnValue = DEFAULT_VALUE;
                } else if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RENEGADE)
                        || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.TOROMCA)
                        || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.ARGOX)) {
                    returnValue = DEFAULT_VALUE_TWO;
                } else {
                    mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL, featureId);
                }
            }
        } else {
            if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)
                    || isDT25VehicleModel(vehicleModel)) {
                int marketArea = mFeatureSetUtils.readConfig(VehicleProxy.MARKET_AREA);
                if (marketArea == Constants.MarketAreaProxy.NAFTA) {
                    returnValue = DEFAULT_VALUE;
                } else if (marketArea == Constants.MarketAreaProxy.EMEA) {
                    returnValue = DEFAULT_VALUE_ONE;
                } else if (marketArea == Constants.MarketAreaProxy.LATAM) {
                    returnValue = DEFAULT_VALUE_TWO;
                } else if (marketArea == Constants.MarketAreaProxy.APAC) {
                    returnValue = DEFAULT_VALUE_THREE;
                } else {
                    returnValue = DEFAULT_VALUE;
                }
            } else {
                returnValue = DEFAULT_VALUE;
            }
        }
        return returnValue;
    }

    /**
     * @param value :current value from vehicle config
     * @return int : status
     * @brief Method to get status of Country_Code proxi
     */
    protected int getIntegerRadioTuner(int value) {
        int returnValue = mFeatureSetUtils.getRadioTunerConfiguration(value);
        return returnValue;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status of Can_Node_63 proxi
     */
    protected int getIntegerCanNode63(String vehicleModel, int value, int featureId) {
        int returnValue = DEFAULT_VALUE;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DUCATO)
                || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER))) {
            if (value == FeatureAvailability.PRESENT) {
                returnValue = DEFAULT_VALUE_ONE;
            } else {
                returnValue = DEFAULT_VALUE;
            }
        }
        return returnValue;
    }


    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status of Alternate Tri-mode Feature
     */
    protected int getIntegerPnetStatus_Ru(String vehicleModel, int value, int featureId) {
        int returnValue = DEFAULT_VALUE;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RU)) {
            if (value == Constants.CameraConstants.SET) {
                returnValue = DEFAULT_VALUE_ONE;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_IS_AVAILABLE_FEATURE_ID, featureId);
        }
        return returnValue;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status of Unit Set Feature
     */
    protected int getIntegerUnitSetStatus(String vehicleModel, int value, int featureId) {
        int returnValue = DEFAULT_VALUE;
        int consumptionUnitCustomerSettingsMenu = mFeatureSetUtils
                .readConfig(Constants.PNetVehicleProxy.CONSUMPTION_UNIT_CUSTOMER_SETTINGS_MENU);
        int distanceUnitCustomerSettingsMenu = mFeatureSetUtils
                .readConfig(Constants.PNetVehicleProxy.DISTANCE_UNIT_CUSTOMER_SETTINGS_MENU);
        int temperatureUnitCustomerSettingsMenu = mFeatureSetUtils
                .readConfig(Constants.PNetVehicleProxy.TEMPERATURE_UNIT_CUSTOMER_SETTINGS_MENU);
        int pressureUnitCustomerSettingsMenu = mFeatureSetUtils
                .readConfig(Constants.PNetVehicleProxy.PRESSURE_UNIT_CUSTOMER_SETTINGS_MENU);
        int speedUnitCustomerSettingsMenu = mFeatureSetUtils
                .readConfig(Constants.PNetVehicleProxy.SPEED_UNIT_CUSTOMER_SETTINGS_MENU);
        int powerUnitCustomerSettingsMenu = mFeatureSetUtils
                .readConfig(Constants.PNetVehicleProxy.POWER_UNIT_CUSTOMER_SETTINGS_MENU);
        int torqueUnitCustomerSettingsMenu = mFeatureSetUtils
                .readConfig(Constants.PNetVehicleProxy.TORQUE_UNIT_CUSTOMER_SETTINGS_MENU);

        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS)) {
            if (value == Constants.CameraConstants.SET
                    && consumptionUnitCustomerSettingsMenu == Constants.CameraConstants.NOT_SET
                    && distanceUnitCustomerSettingsMenu == Constants.CameraConstants.NOT_SET
                    && temperatureUnitCustomerSettingsMenu == Constants.CameraConstants.NOT_SET
                    && pressureUnitCustomerSettingsMenu == Constants.CameraConstants.NOT_SET
                    && speedUnitCustomerSettingsMenu == Constants.CameraConstants.NOT_SET
                    && powerUnitCustomerSettingsMenu == Constants.CameraConstants.NOT_SET
                    && torqueUnitCustomerSettingsMenu == Constants.CameraConstants.NOT_SET) {
                returnValue = DEFAULT_VALUE_ONE;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_IS_AVAILABLE_FEATURE_ID, featureId);
        }
        return returnValue;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status Backup camera dynamic guidelines
     */
    protected boolean getBackupCameraDynamicGuidelines(String vehicleModel, int value, int featureId) {
        boolean status = false;
        int rearViewCamera = mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.REAR_VIEW_CAMERA);
        if (featureId == FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_DYNAMIC_GUIDELINES.getFeatureId()) {
            if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS))) {
                if (rearViewCamera == Constants.CameraConstants.SET
                        && ((value == Constants.CameraGridlines.DYNAMIC)
                        || (value == Constants.CameraGridlines.STATICANDDYNAMIC))) {
                    status = true;
                }
            }
        } else if (featureId == FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_STATIC_GUIDELINES.getFeatureId()) {
            if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ))
                    || (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS))) {
                if (rearViewCamera == Constants.CameraConstants.SET
                        && ((value == Constants.CameraGridlines.STATIC)
                        || (value == Constants.CameraGridlines.STATICANDDYNAMIC))) {
                    status = true;
                }
            }

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_IS_AVAILABLE_FEATURE_ID, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status Analog CHMSL guidelines
     */
    protected boolean getAnalogChmslGuidelines(String vehicleModel, int value, int featureId) {
        boolean status = false;
        int chmslCamera = mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.CHMSL_CAMERA);
        if (featureId == FeatureSet.FEATURE_CAMERA_ANALOG_CHMSL_GUIDELINES.getFeatureId()) {
            if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)) {
                if (chmslCamera == Constants.CameraConstants.SET
                        && value == Constants.CameraConstants.SET) {
                    status = true;
                }
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_IS_AVAILABLE_FEATURE_ID, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status surround view camera guidelines
     */
    protected boolean getgetSurroundViewCameraGuidelines(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (featureId == FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA_GUIDELINES.getFeatureId()) {
            int fullCentralVisionProcessing = mFeatureSetUtils
                    .readConfig(Constants.PNetVehicleProxy.FULL_CENTRAL_VISION_PROCESSING);
            int rearViewCamera = mFeatureSetUtils
                    .readConfig(Constants.PNetVehicleProxy.REAR_VIEW_CAMERA);
            int cvpm = mFeatureSetUtils
                    .readConfig(Constants.PNetVehicleProxy.CVPM);
            if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                    || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ))) {
                if (rearViewCamera ==  Constants.CameraConstants.NOT_SET
                        && fullCentralVisionProcessing == Constants.CameraConstants.SET
                        && cvpm == Constants.CameraConstants.SET
                        && value == Constants.CameraConstants.SET) {
                    status = true;
                }
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_IS_AVAILABLE_FEATURE_ID, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status forward facing camera guidelines
     */
    protected boolean getForwardFacingCameraGuidelines(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (featureId == FeatureSet.FEATURE_CAMERA_FORWARD_FACING_CAMERA_GUIDELINES.getFeatureId()) {
            int fullCentralVisionProcessing = mFeatureSetUtils
                    .readConfig(Constants.PNetVehicleProxy.FULL_CENTRAL_VISION_PROCESSING);
            int rearViewCamera = mFeatureSetUtils
                    .readConfig(Constants.PNetVehicleProxy.REAR_VIEW_CAMERA);
            int cvpm = mFeatureSetUtils
                    .readConfig(Constants.PNetVehicleProxy.CVPM);
            if ((vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                    || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ))) {
                if (rearViewCamera == Constants.CameraConstants.NOT_SET
                        && fullCentralVisionProcessing == Constants.CameraConstants.SET
                        && cvpm == Constants.CameraConstants.SET
                        && value == Constants.CameraConstants.SET) {
                    status = true;
                }
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_IS_AVAILABLE_FEATURE_ID, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status forward facing camera guidelines
     */
    protected boolean getMirrorDimStatus(String vehicleModel, int value, int featureId) {
        boolean status = false;
        int autoDimmingMirrorHardButton = mFeatureSetUtils
                .readConfig(Constants.PNetVehicleProxy.AUTO_DIMMING_MIRROR_HARD_BUTTON_PRESENT);
        if (autoDimmingMirrorHardButton == Constants.CameraConstants.NOT_SET
                && value == Constants.CameraConstants.SET) {
            status = true;

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_IS_AVAILABLE_FEATURE_ID, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status feature controls in App drawer
     */
    protected boolean getControlStatus(String vehicleModel, int value, int featureId) {
        boolean status = true;
        boolean auxCam1 = getVehicleConfiguration(FeatureSet.FEATURE_CAMERA_AUX_CAMERA_1.getFeatureId()).getStatus();
        boolean auxCam2 = getVehicleConfiguration(FeatureSet.FEATURE_CAMERA_AUX_CAMERA_2.getFeatureId()).getStatus();
        boolean backupCam = getVehicleConfiguration(FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId()).getStatus();
        boolean forwardFacingCamera = getVehicleConfiguration(FeatureSet.FEATURE_CAMERA_FORWARD_FACING
                .getFeatureId()).getStatus();
        boolean bedLoweringMode = getVehicleConfiguration(FeatureSet.FEATURE_VEHICLE_BED_LOWERING_MODE
                .getFeatureId()).getStatus();
        boolean screenOff = getVehicleConfiguration(FeatureSet.FEATURE_SYSTEM_SCREEN_OFF.getFeatureId()).getStatus();
        boolean surroundViewCamera = getVehicleConfiguration(FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA
                .getFeatureId()).getStatus();
        boolean chmslCamera = getVehicleConfiguration(FeatureSet.FEATURE_CAMERA_CHMSL_CAMERE
                .getFeatureId()).getStatus();
        boolean trgCamera = getVehicleConfiguration(FeatureSet.FEATURE_CAMERA_TRG_CAMERA.getFeatureId()).getStatus();
        boolean camApp = getVehicleConfiguration(FeatureSet.FEATURE_CAMERA_CAM_APP.getFeatureId()).getStatus();
        int ecMirrorAutoDim = getVehicleConfiguration(FeatureSet.FEATURE_EC_MIRROR_AUTO_DIM.getFeatureId())
                .getIntegerReturnValue();
        int automaticSideSetup = getVehicleConfiguration(FeatureSet.FEATURE_AUTOMATIC_SIDE_STEP.getFeatureId())
                .getIntegerReturnValue();
        int thirdRowHeadrestDump = getVehicleConfiguration(FeatureSet.FEATURE_3RD_ROW_HEADREST_DUMP.getFeatureId())
                .getIntegerReturnValue();
        boolean trailerSvcCam = getVehicleConfiguration(FeatureSet.FEATURE_CAMERA_TRAILER_SVC_CAMERA
                .getFeatureId()).getStatus();

        if (!auxCam1
                && !auxCam2
                && !backupCam
                && !forwardFacingCamera
                && !bedLoweringMode
                && !screenOff
                && !surroundViewCamera
                && !chmslCamera
                && !trgCamera
                && !camApp
                && ecMirrorAutoDim == DEFAULT_VALUE
                && automaticSideSetup == DEFAULT_VALUE
                && thirdRowHeadrestDump == DEFAULT_VALUE
                && !trailerSvcCam) {
            status = false;

        } else {
            mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_IS_AVAILABLE_FEATURE_ID, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status Rear Seat Reminder Alert
     */
    protected int getRearSeatReminderAlert(String vehicleModel, int value, int featureId) {
        int returnValue = DEFAULT_VALUE;
        int foaType = mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.FOA_TYPE);
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)) {
            if ((foaType == Constants.FoaTypes.TYPE_TWO
                    || foaType == Constants.FoaTypes.TYPE_THREE)
                    && value == Constants.CameraConstants.SET) {
                returnValue = DEFAULT_VALUE_ONE;

            } else {
                mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_IS_AVAILABLE_FEATURE_ID, featureId);
            }
        }

        return returnValue;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status Auto fold mirror function
     */
    protected boolean getAutoFoldmirrorFunction(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)) {
            if (value == Constants.CameraConstants.SET) {
                status = true;

            } else {
                mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_IS_AVAILABLE_FEATURE_ID, featureId);
            }
        }

        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status paddle shifter menu
     */
    protected boolean getPaddleShifterMenu(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)) {
            if (value == Constants.CameraConstants.SET) {
                status = true;

            } else {
                mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_IS_AVAILABLE_FEATURE_ID, featureId);
            }
        }

        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status Unique core sterring wheel
     */
    protected int getUniqueCoreSteeringWheel(String vehicleModel, int value, int featureId) {
        int returnValue = DEFAULT_VALUE;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.D2_DJ)
                || vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS)) {
            if (value == Constants.CameraConstants.SET) {
                returnValue = DEFAULT_VALUE_ONE;

            } else {
                mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_IS_AVAILABLE_FEATURE_ID, featureId);
            }
        }

        return returnValue;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status of Alternate Tri-mode Feature
     */
    protected int getPnetIntegerKeySenseSpeedStatus(String vehicleModel, int value, int featureId) {
        int returnValue = DEFAULT_VALUE;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RU)) {
            int countryCode = mFeatureSetUtils.readConfig(Constants.PNetVehicleProxy.COUNTRY_CODE);
            if (value == Constants.CameraConstants.SET
                    && countryCode == Constants.CountryCode.UNITED_STATES_OF_AMERICA) {
                returnValue = DEFAULT_VALUE_ONE;
            } else if (value == Constants.CameraConstants.SET
                    && countryCode != Constants.CountryCode.UNITED_STATES_OF_AMERICA) {
                returnValue = DEFAULT_VALUE_TWO;
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_IS_AVAILABLE_FEATURE_ID, featureId);
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_IS_AVAILABLE_FEATURE_ID, featureId);
        }
        return returnValue;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param id           : feature id
     * @return int : status
     * @brief Method to get status of Intial Year Feature
     */
    protected int getIntegerIntialYear(String vehicleModel, int value, int id) {
        int returnValue;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.PROMASTER)) {
            if (value < Constants.ModelYear.YEAR_2010) {
                returnValue = Constants.IntialYear.INTIALYEAR_2010;
            } else if (value > Constants.ModelYear.YEAR_2099) {
                returnValue = Constants.IntialYear.INTIALYEAR_2099;
            } else {
                returnValue = Constants.IntialYear.INTIALYEAR_2000 + value;
            }
        } else {
            returnValue = mFeatureSetUtils.getIntegerIntialYear(value);
        }
        mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS, returnValue);
        return returnValue;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status of Headrest Dump Proxi
     */
    protected int getIntegerHeadRestDump(String vehicleModel, int value, int featureId) {
        int returnValue = DEFAULT_VALUE;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.WL)) {
            if (value == FeatureAvailability.PRESENT) {
                returnValue = DEFAULT_VALUE_ONE;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return returnValue;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get value of Geographical region
     */
    protected int getGeographicalRegion(String vehicleModel, int value, int featureId) {
        return mFeatureSetUtils.getGeographicalRegion(value);
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get the status of signature lighting
     */
    protected int getSignatureLighting(String vehicleModel, int value, int featureId) {
        int returnValue = DEFAULT_VALUE;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.RU)) {
            if (value == FeatureAvailability.PRESENT) {
                returnValue = DEFAULT_VALUE_ONE;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return returnValue;
    }

    /**
     * @brief Method to get value of each features with no proxi
     * @param vehicleModel : Current vehicle configuration
     * @param value        : current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : returnValue
     */
    protected boolean getPNetDefaultBooleanValue(String vehicleModel, int value, int featureId) {
        boolean returnValue = false;
        if (featureId == FeatureSet.FEATURE_CURRENT_GEAR.getFeatureId()) {
            if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DS)) {
                returnValue = true;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, featureId);
        }
        return returnValue;
    }


    /**
     * @brief Method to get proxy of each features
     * @param featureId    : feature id
     * @return mProxy : proxy name
     */
    protected int getPowerTailgate(String vehicleModel, int value, int featureId) {
        int returnValue = DEFAULT_VALUE;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                && mVehicleModelYear >= Constants.MODEL_YEAR_VALUE_25) {
            if (value == FeatureAvailability.PRESENT) {
                returnValue = DEFAULT_VALUE_ONE;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, featureId);
        }
        return returnValue;
    }

    /**
     * @brief Method to get proxy of each features
     * @param featureId    : feature id
     * @return mProxy : proxy name
     */
    protected int getAuxSwitchType(String vehicleModel, int value, int featureId) {
        int returnValue = DEFAULT_VALUE;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                && mVehicleModelYear >= Constants.MODEL_YEAR_VALUE_25) {
            if (value == Constants.AuxSwitchType.TYPE_1) {
                returnValue = DEFAULT_VALUE_FOUR;
            } else if (value == Constants.AuxSwitchType.TYPE_2) {
                returnValue = DEFAULT_VALUE_SIX;
            } else {
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_FEATURE_DATA_FOR_FEATURE_ID, featureId);
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return returnValue;
    }

    /**
     * @param featureId : feature id
     * @return mProxy : proxy name
     * @brief Method to get proxy of each features
     */
    protected int getTrailerLightCheck(String vehicleModel, int value, int featureId) {
        int returnValue = DEFAULT_VALUE;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                && mVehicleModelYear >= Constants.MODEL_YEAR_VALUE_25) {
            if (value != Constants.TrailerLightCheck.ABSENT) {
                returnValue = DEFAULT_VALUE_ONE;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return returnValue;
    }

    /**
     * @param featureId : feature id
     * @return mProxy : proxy name
     * @brief Method to get proxy of each features
     */
    protected int getSuspensionFeatureDT25(String vehicleModel, int value, int featureId) {
        int returnValue = DEFAULT_VALUE;
        if (featureId == FeatureSet.FEATURE_SUSPENSION_SOUNDHORN_WITH_LOWER.getFeatureId()
                || featureId == FeatureSet.FEATURE_SUSPENSION_FLASHLIGHT_WITH_LOWER.getFeatureId()) {
            int marketArea = mFeatureSetUtils.readConfig(VehicleProxy.MARKET_AREA);
            if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                    && mVehicleModelYear >= Constants.MODEL_YEAR_VALUE_25) {
                if (value == FeatureAvailability.PRESENT && marketArea == Constants.MarketAreaProxy.NAFTA) {
                    returnValue = DEFAULT_VALUE_ONE;
                }
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return returnValue;
    }

    /**
     * @param featureId : feature id
     * @return mProxy : proxy name
     * @brief Method to get proxy of each features
     */
    protected int getRearGuidanceLightsWithCargoLights(String vehicleModel, int value, int featureId) {
        int returnValue = DEFAULT_VALUE;
        if (isDT25VehicleModel(vehicleModel)) {
            if (value == Constants.UtilityLighting.TYPE_1) {
                returnValue = DEFAULT_VALUE_ONE;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return returnValue;
    }

    /**
     * @param featureId : feature id
     * @return mProxy : proxy name
     * @brief Method to get proxy of each features
     */
    protected boolean getCorneringLIghtsDT25(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
            if (value == FeatureAvailability.PRESENT) {
                status = true;
            } else {
                status = false;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return status;
    }

    /**
     * @param featureId : feature id
     * @return mProxy : proxy name
     * @brief Method to get proxy of each features
     */
    protected boolean getPassiveEntryMenuStatusDT25(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
            if (value == FeatureAvailability.PRESENT) {
                status = true;
            } else {
                status = false;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return status;
    }

    /**
     * @param featureId : feature id
     * @return mProxy : proxy name
     * @brief Method to get proxy of each features
     */
    protected boolean getAutoDoorUnlockMenuDT25(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
            if (value == FeatureAvailability.PRESENT) {
                status = true;
            } else {
                status = false;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return status;
    }

    /**
     * @param featureId : feature id
     * @return mProxy : proxy name
     * @brief Method to get proxy of each features
     */
    protected boolean getFlashLightWitchLockMenuDT25(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
            if (value == FeatureAvailability.PRESENT) {
                status = true;
            } else {
                status = false;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return status;
    }

    /**
     * @param featureId : feature id
     * @return mProxy : proxy name
     * @brief Method to get proxy of each features
     */
    protected boolean getAhbmFeatureMenuDt25(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
            if (value == FeatureAvailability.PRESENT) {
                status = true;
            } else {
                status = false;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return status;
    }

    /**
     * @param featureId : feature id
     * @return mProxy : proxy name
     * @brief Method to get proxy of each features
     */
    protected boolean getSelectableTireFillAlertDT25(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (featureId == FeatureSet.FEATURE_VEHICLE_TIRE_FILL_ALERT.getFeatureId()) {
            int mTireFillAlert = mFeatureSetUtils.readConfig(VehicleProxy.TIRE_FILL_ALERT);
            if (mTireFillAlert == Constants.FeatureEnableState.ENABLED) {
                status = true;
            } else {
                status = false;
            }
        } else if (featureId == FeatureSet.FEATURE_VEHICLE_SELECTABLE_TIRE_FILL_ALERT.getFeatureId()) {
            if (value == Constants.FeatureEnableState.ENABLED) {
                status = true;
            } else {
                status = false;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, featureId);
        }
        return status;
    }

    private boolean getComfortStatusDT25(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
            if (value == FeatureAvailability.PRESENT) {
                status = true;
            } else {
                status = false;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status of Blind Spot Trailer Detection
     */
    protected int getBlindspotTrailerDetectionDT25(String vehicleModel, int value, int featureId) {
        int returnValue = DEFAULT_VALUE;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                && mVehicleModelYear >= Constants.MODEL_YEAR_VALUE_25) {
            if (value == FeatureAvailability.PRESENT) {
                returnValue = DEFAULT_VALUE_ONE;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return returnValue;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status of EPB Service mode
     */
    protected int getEpbServiceModeDt25(String vehicleModel, int value, int featureId) {
        int returnValue = DEFAULT_VALUE;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)) {
            if (mVehicleModelYear >= Constants.MODEL_YEAR_VALUE_25
                    && value == FeatureAvailability.PRESENT) {
                returnValue = DEFAULT_VALUE_ONE;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return returnValue;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status Rain Sensor value
     */
    protected boolean getRainSensorStatusValueDt25(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
            if (value == FeatureAvailability.PRESENT) {
                status = true;

            } else {
                status = false;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);

        }

        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get Auto Door Locks Value
     */
    protected boolean getAutoDoorLocksValueDt25(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
            if (value == Constants.FeatureEnableState.ENABLED) {
                status = true;
            } else {
                status = false;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);

        }

        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get Tire Pressure Unit Value.
     */
    protected boolean getTirePressureUnitValueDT25(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
            if (value == FeatureAvailability.PRESENT) {
                status = true;
            } else {
                status = false;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);

        }

        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status value for both power-unit and torque unit.
     */
    protected boolean getSrtStatusValueDt25(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_POWER_UNIT.getFeatureId()
                    || featureId == FeatureSet.FEATURE_VEHICLE_TORQUE_UNIT.getFeatureId()) {
                if (value == FeatureAvailability.PRESENT) {
                    status = true;

                } else {
                    status = false;
                }
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);

        }

        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status value for Easy Entry Menu.
     */
    protected boolean getEasyEntryMenuStatusDT25(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_DRIVER_EASY_EXIT_SEAT.getFeatureId()) {
                if (value == FeatureAvailability.PRESENT) {
                    status = true;
                } else {
                    status = false;
                }
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);

        }

        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status value for Hill Start Menu Status .
     */
    protected boolean getHillStartMenuStatusDT25(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
            if (value == FeatureAvailability.PRESENT) {
                status = true;
            } else {
                status = false;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);

        }

        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status paddle shifter menu
     */
    protected boolean getPaddleShifterMenuValueDT25(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
            if (value == FeatureAvailability.PRESENT) {
                status = true;
            } else {
                status = false;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_IS_AVAILABLE_FEATURE_ID, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status Power Lift Gate Value
     */
    protected boolean getPowerLiftGateValueDT25(String vehicleModel, int value, int featureId) {
        boolean status = false;
        int canNode82 = mFeatureSetUtils.readConfig(VehicleProxy.CAN_NODE_82);
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_POWER_LIFTGATE_ALERT.getFeatureId()) {
                if (canNode82 == FeatureAvailability.PRESENT) {
                    status = true;
                } else {
                    status = false;
                }
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_IS_AVAILABLE_FEATURE_ID, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status Suspension Auto Entry Status.
     */
    protected boolean getSuspensionAutoEntryStatusDT25(String vehicleModel, int value, int featureId) {
        boolean status = false;
        if (isDT25VehicleModel(vehicleModel)) {
            if (featureId == FeatureSet.FEATURE_VEHICLE_SUSPENSION_TIRE_JACK_MODE.getFeatureId()
                    || featureId == FeatureSet.FEATURE_VEHICLE_SUSPENSION_DISPLAY_MESSAGES.getFeatureId()) {
                if (value == FeatureAvailability.PRESENT) {
                    status = true;
                } else {
                    status = false;
                }
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_IS_AVAILABLE_FEATURE_ID, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status Trailer TPMS.
     */
    protected int getTrailerTpmsStatusDt25(String vehicleModel, int value, int featureId) {
        int returnValue = DEFAULT_VALUE;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
            if (value == FeatureAvailability.PRESENT) {
                returnValue = DEFAULT_VALUE_ONE;
            } else {
                returnValue = DEFAULT_VALUE;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return returnValue;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status of Trailer bareke type,trailer name,trailer selected.
     */
    protected int getTrailerFeaturesDT25(String vehicleModel, int value, int featureId) {
        int returnValue = DEFAULT_VALUE;
        if (featureId == FeatureSet.FEATURE_TRAILER_BRAKE_TYPE.getFeatureId()
                || featureId == FeatureSet.FEATURE_TRAILER_NAME.getFeatureId()
                || featureId == FeatureSet.FEATURE_TRAILER_SELECTED.getFeatureId()) {
            if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                    && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
                if (value == FeatureAvailability.PRESENT) {
                    returnValue = DEFAULT_VALUE_ONE;
                } else {
                    returnValue = DEFAULT_VALUE;
                }
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return returnValue;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status of power Side Step.
     */
    protected int getPowerSideStepDT25(String vehicleModel, int value, int featureId) {
        int returnValue = DEFAULT_VALUE;
        if (featureId == FeatureSet.FEATURE_POWER_SIDE_STEP.getFeatureId()) {
            if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                    && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
                if (value == FeatureAvailability.PRESENT) {
                    returnValue = DEFAULT_VALUE_ONE;
                } else {
                    returnValue = DEFAULT_VALUE;
                }
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return returnValue;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status of fuel Saver Display for DT25.
     */
    protected int getFuelSaverDisplayDT25(String vehicleModel, int value, int featureId) {
        int returnValue = DEFAULT_VALUE;
        if (featureId == FeatureSet.FEATURE_FUEL_SAVER_DISPLAY.getFeatureId()) {
            if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                    && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
                if (value == Constants.EngineType.TYPE_6
                        || value == Constants.EngineType.TYPE_10) {
                    returnValue = DEFAULT_VALUE_ONE;
                } else {
                    returnValue = DEFAULT_VALUE;
                }
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return returnValue;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return int : status
     * @brief Method to get status of EC Mirror Auto Dim for DT25.
     */
    protected int getEcMirrorAutoDimDt25(String vehicleModel, int value, int featureId) {
        int returnValue = DEFAULT_VALUE;
        if (featureId == FeatureSet.FEATURE_EC_MIRROR_AUTO_DIM.getFeatureId()) {
            int ecHardBtn = mFeatureSetUtils.readConfig(VehicleProxy.EC_MIRROR_HARD_BUTTON_PRESENT);
            if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                    && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
                if (value == FeatureAvailability.PRESENT && ecHardBtn == FeatureAvailability.ABSENT) {
                    returnValue = DEFAULT_VALUE_ONE;
                } else {
                    returnValue = DEFAULT_VALUE;
                }
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return returnValue;
    }

    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : feature id
     * @return boolean : status
     * @brief Method to get status of EC Mirror Auto Dim for DT25.
     */
    protected boolean getMirrorAutoDimDT25(String vehicleModel, int value, int featureId) {
        boolean returnValue = false;
        if (featureId == FeatureSet.FEATURE_VEHICLE_MIRROR_DIMMER.getFeatureId()) {
            int ecHardBtn = mFeatureSetUtils.readConfig(VehicleProxy.EC_MIRROR_HARD_BUTTON_PRESENT);
            if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                    && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
                if (value == FeatureAvailability.PRESENT && ecHardBtn == FeatureAvailability.ABSENT) {
                    returnValue = true;
                } else {
                    returnValue = false;
                }
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return returnValue;
    }

    /**
     * @param featureId : feature id
     * @return mProxy : proxy name
     */
    public String getProxy(int featureId) {
        initFeatureSetComponents();
        String mProxy = VehicleProxy.DEFAULT_VALUE;
        ArrayList<FeatureData> featureList;
        if (mFeatureSetUtils != null) {
            if (mFeatureSetUtils.isPNetArchitecture()) {
                TraceLog.log(Log.INFO, TAG, "pNetArchitecture");
                featureList = FeatureProvider.getPNetConfiguredFeatureList();
            } else {
                TraceLog.log(Log.INFO, TAG, "normal Architecture");
                featureList = FeatureProvider.getConfiguredFeatureList();
            }

            for (FeatureData featureData : featureList) {
                if (featureData.getId() == featureId) {
                    mProxy = featureData.getProxi();
                    break;
                }
            }
        }
        return mProxy;
    }


    /**
     * @param vehicleModel : Current vehicle configuration
     * @param value        :current value from vehicle config
     * @param featureId    : featureId
     * @return int : status
     * @brief Method to get status of Compass icon for DT25.
     */
    private boolean getCompassIconStatusDT25(String vehicleModel, int value, int featureId) {
        boolean status = true;
        if (isDT25VehicleModel(vehicleModel)) {
            if (value == Constants.DriverDrowsyAlert.VP
                    || value == Constants.DriverDrowsyAlert.IPCVP) {
                status = true;
            } else {
                status = false;
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_VEHICLE_MODEL_FOR_FEATURE, featureId);
        }
        return status;
    }

    /**
     * @param vehicleModel : vehicle model
     * @return isDT25 : isDT25 is true if the vehicle model is DT25
     */
    private boolean isDT25VehicleModel(String vehicleModel) {
        boolean isDT25 = false;
        if (vehicleModel.equalsIgnoreCase(Constants.VehicleModel.DT)
                && mVehicleModelYear >= MODEL_YEAR_VALUE_25) {
            isDT25 = true;
        }
        return isDT25;
    }

}