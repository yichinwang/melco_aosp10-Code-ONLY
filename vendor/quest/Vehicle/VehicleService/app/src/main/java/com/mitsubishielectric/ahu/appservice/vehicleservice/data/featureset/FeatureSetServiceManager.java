/**
 * @file FeatureSetServiceManager.java
 * @brief This class helps to connect FeatureSetService to get the details about hvac features.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Nagarjuna Sudi
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.featureset;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.HvacServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.VsmServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.VsmServiceConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.TripServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.VehicleControlServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief This class helps to connect with FeatureSetService and get the availability of the features.
 */
public class FeatureSetServiceManager implements ServiceConnection, IFeatureSetServiceManager {

    /**
     * Constant to hold absent value.
     */
    public static int sAutoOnDriverComfortFeature = 0;

    /**
     * Constant to hold absent value.
     */
    public static final int ABSENT = 0;


    public static final int PRESENT = 1;

    /**
     * Member variable to hold the static instance of FeatureSetServiceManager.
     */
    private static final FeatureSetServiceManager FEATURE_SET_SERVICE_MANAGER = new
        FeatureSetServiceManager();

    /**
     * Constant for Message Feature set service interface is null
     */
    private static final String FEATURE_SET_SERVICE_INTERFACE_NULL =
        "Feature set service interface is null";

    /**
     * Constant for Message Vsm option Availability map size is 0
     */
    private static final String VSM_OPTION_AVAILABILITY_MAP_SIZE_0 =
        "Vsm option Availability map size is 0";

    /**
     * Instance of Util
     */
    private Util mUtil = new Util();

    /**
     * Member variable to hold the instance of Hvac Feature availability.
     */
    private HashMap<Integer, Boolean> mHvacSubfunctionMap = new HashMap<>();

    /**
     * Member variable to hold the instance of Comfort Feature availability.
     */
    private ConcurrentHashMap<Integer, Object> mComfortFeatureMap = new ConcurrentHashMap<>();

    /**
     * Member variable to hold the instance of Control options availability.
     */
    private HashMap<Integer, Boolean> mComfortOptionMap = new HashMap<>();

    /**
     * Member variable to hold the instance of Control options availability.
     */
    private LinkedHashMap<Integer, Boolean> mControlOptionMap = new LinkedHashMap<>();

    /**
     * Member variable to hold the instance of Shortcut Controls options availability.
     */
    private LinkedHashMap<Integer, Boolean> mShortcutControlOptionMap = new LinkedHashMap<>();

    /**
     * Member variable to hold the instance of Vsm features availability.
     */
    private HashMap<Integer, Object> mVsmFeaturesMap = new HashMap<>();

    /**
     * Member variable to hold the instance of Trip features availability.
     */
    private HashMap<Integer, Object> mTripFeaturesMap = new HashMap<>();

    /**
     * Member variable to hold the instance on IFeatureSetService.
     */
    private IFeatureSetService mIFeatureSetService = null;

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Variable to hold the application context
     */
    private Context mContext;

    /**
     * Member variable to hold the instance of Auto on driver comfort availability.
     */
    private HashMap<Integer, Object> mAutoOnDriverMap = new HashMap<>();


    /**
     * @brief Default constructor
     */
    public FeatureSetServiceManager() {
        entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        exitLog();
    }

    /**
     * @return FeatureSetServiceManager : Instance of FeatureSetServiceManager.
     * @brief Method to get static instance of FeatureSetServiceManager.
     */
    public static FeatureSetServiceManager getInstance() {
        entryLog();
        exitLog();
        return FEATURE_SET_SERVICE_MANAGER;
    }

    /**
     * @return HashMap : hvac sub function map.
     * @brief Method to get hvac sub function availability map.
     */
    public HashMap<Integer, Boolean> getHvacSubfunctionMap() {
        entryLog();
        exitLog();
        return mHvacSubfunctionMap;
    }

    /**
     * @return HashMap : comfort feature map.
     * @brief Method to get comfort feature availability map.
     */
    public ConcurrentHashMap<Integer, Object> getComfortFeatureMap() {
        entryLog();
        exitLog();
        return mComfortFeatureMap;
    }

    /**
     * @return HashMap : control availability map.
     * @brief Method to get control availability map.
     */
    public LinkedHashMap<Integer, Boolean> getControlOptionMap() {
        entryLog();
        exitLog();
        return mControlOptionMap;
    }

    /**
     * @return HashMap : control availability map.
     * @brief Method to get control availability map.
     */
    public LinkedHashMap<Integer, Boolean> getControlsShortcutOptionMap() {
        entryLog();
        exitLog();
        return mShortcutControlOptionMap;
    }

    /**
     * @return HashMap : control availability map.
     * @brief Method to get control availability map.
     */
    public HashMap<Integer, Boolean> getComfortShortcutOptionMap() {
        entryLog();
        exitLog();
        return mComfortOptionMap;
    }

    /**
     * @return HashMap : vsm availability map.
     * @brief Method to get Vsm availability map.
     */
    public HashMap<Integer, Object> getVsmFeaturesMap() {
        entryLog();
        exitLog();
        return mVsmFeaturesMap;
    }

    /**
     * @param context : instance of Context
     * @brief Method to bind FeatureSetService.
     */
    public void bindFeatureSetService(Context context) {
        entryLog();
        mContext = context;
        if (mIFeatureSetService == null) {
            Intent featureSetServiceIntent = new Intent();
            featureSetServiceIntent.setClassName(
                HvacServiceConstants.FEATURE_SET_SERVICE_PACKAGE_NAME,
                HvacServiceConstants.FEATURE_SET_SERVICE_PACKAGE_NAME
                    + HvacServiceConstants.FEATURE_SET_SERVICE_CLASS_NAME);
            if (context.bindService(featureSetServiceIntent, this, Context.BIND_AUTO_CREATE)) {
                log(Log.INFO, HvacServiceConstants.TAG, "Featureset service bind success");
                mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_FEATURE_SET_SERVICE_BIND_SUCCESS);
            } else {
                log(Log.WARN, HvacServiceConstants.TAG, "Featureset service bind failed");
                mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_FEATURE_SET_SERVICE_BIND_FAILED);
            }
        } else {
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_FEATURE_SET_SERVICE_ALREADY_CONNECTED);
        }
        exitLog();
    }

    /**
     * @param componentName : component name.
     * @param iBinder       : binder service.
     * @brief This method is called when the the FeatureSet service is connected.
     */
    @Override
    public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
        entryLog();
        mIFeatureSetService = IFeatureSetService.Stub.asInterface(iBinder);
        log(Log.WARN, HvacServiceConstants.TAG, "Featureset service Service Connected mIFeatureSetService : "
            + mIFeatureSetService);
        mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_FEATURE_SET_SERVICE_ON_SERVICE_CONNECTED);
        if (isCameraTabFunctionalityAvailable(FeatureSet.FEATURE_CAMERA_CAM_APP.getFeatureId())) {
            requestCameraListFunctionAvailability();
        }
        requestControlFunctionAvailability();
        requestShortcutControlFunctionAvailability();
        requestShortcutComfortFunctionAvailability();
        requestVsmFeaturesAvailability();
        requestTripFeatureAvailability();
        requestFeaturesAvailability();
        requestComfortFeatureAvailability();
        exitLog();
    }

    /**
     * @param componentName : component name.
     * @brief This method is called when the FeatureSet service is disconnected.
     */
    @Override
    public void onServiceDisconnected(ComponentName componentName) {
        entryLog();
        mIFeatureSetService = null;
        log(Log.WARN, HvacServiceConstants.TAG, "Featureset service Service disconnected: ");
        mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_FEATURE_SET_SERVICE_ON_SERVICE_DISCONNECTED);
        if (mContext != null) {
            bindFeatureSetService(mContext);
        }
        exitLog();
    }

    /**
     * @brief Method to make check individual feature is available or not.
     */
    public void requestFeaturesAvailability() {
        entryLog();
        try {
            if (mIFeatureSetService != null) {
                mHvacSubfunctionMap.put(HvacServiceInterfaceConstants.FeatureKind.COMFORT,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_VEHICLE_COMFORT.getFeatureId()));
                mHvacSubfunctionMap.put(HvacServiceInterfaceConstants.FeatureKind.AIR_CONDITION,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_VEHICLE_AIRCONDITIONING.getFeatureId()));
                mHvacSubfunctionMap.put(HvacServiceInterfaceConstants.FeatureKind.MAX_AIR_CONDITION,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_VEHICLE_MAX_AC.getFeatureId()));
                mHvacSubfunctionMap.put(HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_VEHICLE_AUTO_TEMPERATURE.getFeatureId()));
                mHvacSubfunctionMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE,
                    mIFeatureSetService.isAvailable(FeatureSet
                        .FEATURE_VEHICLE_REAR_AUTO_TEMPERATURE.getFeatureId()));
                int vehicleModel = mUtil.getVehicleModel();
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_REQ_FEATURE_AVAILABILITY_VEHICLE_MODEL,
                        vehicleModel);
                if (vehicleModel == VsmServiceInterfaceConstants.VehicleModel.BEV) {
                    mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SRV_REQ_FEATURE_AVAILABILITY_VEHICLE_MODEL_BEV);
                    // For Bev Vehicle Models, availability of Max Defrost needs to be determined
                    // from Front Defrost availability.
                    mHvacSubfunctionMap.put(HvacServiceInterfaceConstants.FeatureKind.FRONT_DEFROST, false);
                    mHvacSubfunctionMap.put(HvacServiceInterfaceConstants.FeatureKind.MAX_DEFROST,
                        mIFeatureSetService.isAvailable(FeatureSet.FEATURE_VEHICLE_FRONT_DEFROST.getFeatureId()));
                } else {
                    mHvacSubfunctionMap.put(HvacServiceInterfaceConstants.FeatureKind.FRONT_DEFROST,
                        mIFeatureSetService.isAvailable(FeatureSet.FEATURE_VEHICLE_FRONT_DEFROST.getFeatureId()));
                    mHvacSubfunctionMap.put(HvacServiceInterfaceConstants.FeatureKind.MAX_DEFROST,
                        mIFeatureSetService.isAvailable(FeatureSet.FEATURE_VEHICLE_MAX_DEFROST.getFeatureId()));
                }

                mHvacSubfunctionMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_DEFROST,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_VEHICLE_REAR_DEFROST.getFeatureId()));
                mHvacSubfunctionMap.put(HvacServiceInterfaceConstants.FeatureKind.RECIRCULATION,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_VEHICLE_RECIRCULATION.getFeatureId()));
                mHvacSubfunctionMap.put(HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_CONTROL,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_VEHICLE_FRONT_BLOWER.getFeatureId()));
                mHvacSubfunctionMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_CONTROL,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_VEHICLE_REAR_BLOWER.getFeatureId()));
                mHvacSubfunctionMap.put(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_VEHICLE_AIRFLOW_MODE.getFeatureId()));
                mHvacSubfunctionMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_MODE,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_VEHICLE_REAR_MODE.getFeatureId()));
                mHvacSubfunctionMap.put(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_VEHICLE_TRI_MODE.getFeatureId()));
                mHvacSubfunctionMap.put(HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_VEHICLE_HVAC_FRONT_POWER.getFeatureId()));
                mHvacSubfunctionMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_VEHICLE_HVAC_REAR_POWER.getFeatureId()));
                mHvacSubfunctionMap.put(HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_VEHICLE_DRIVER_TEMPERATURE.getFeatureId()));
                mHvacSubfunctionMap.put(HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_PASSENGER_TEMPERATURE.getFeatureId()));
                mHvacSubfunctionMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_LEFT_TEMP_CTRL,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_VEHICLE_REAR_LEFT_TEMP.getFeatureId()));
                mHvacSubfunctionMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_RIGHT_TEMP_CTRL,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_VEHICLE_REAR_RIGHT_TEMP.getFeatureId()));
                mHvacSubfunctionMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_ZONE_TEMPERATURE,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_REAR_ZONE_TEMPERATURE.getFeatureId()));
                mHvacSubfunctionMap.put(HvacServiceInterfaceConstants.FeatureKind.SYNC,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_VEHICLE_SYNC.getFeatureId()));
                mHvacSubfunctionMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_SYNC,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_VEHICLE_REAR_SYNC.getFeatureId()));
                mHvacSubfunctionMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_LOCK,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_VEHICLE_REAR_LOCK.getFeatureId()));
                mHvacSubfunctionMap.put(HvacServiceInterfaceConstants.FeatureKind.TEMP_UNIT, true);
                int isAlternateRearBlowerAvailable = mIFeatureSetService.getIntFeature(
                        FeatureSet.FEATURE_VEHICLE_ALTERNATE_REARBLOWER.getFeatureId());
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_REQ_ALT_REAR_BLOWER_AVAILABILITY,
                         isAlternateRearBlowerAvailable);

                if (isAlternateRearBlowerAvailable == VehicleServiceConstants.INITIAL_VALUE_ONE) {
                    mHvacSubfunctionMap.put(HvacServiceInterfaceConstants
                        .FeatureKind.ALTERNATE_REAR_BLOWER_STATUS, true);
                    mHvacSubfunctionMap.put(HvacServiceInterfaceConstants
                        .FeatureKind.ALTERNATIVE_HVAC_POWER_STATUS, true);
                    mHvacSubfunctionMap.put(HvacServiceInterfaceConstants
                        .FeatureKind.REAR_BLOWER_CONTROL, true);
                    mHvacSubfunctionMap.put(HvacServiceInterfaceConstants
                        .FeatureKind.REAR_LOCK, true);
                }

                int alterTriModeSts = mIFeatureSetService
                    .getIntFeature(FeatureSet.FEATURE_ALTERNATE_TRI_MODE.getFeatureId());
                final boolean isAlternateMode = alterTriModeSts == PRESENT;
                boolean rearZoneTempSts = mIFeatureSetService
                        .isAvailable(FeatureSet.FEATURE_REAR_ZONE_TEMPERATURE.getFeatureId());
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_FEATURE_REAR_ZONE_TEMPERATURE, rearZoneTempSts);


                TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG,
                    "Alternate Tri mode : " + isAlternateMode);
                mLoggerInstance.info(HvacServiceLogId.COMFORT_ALTERNATE_TRI_MODE_DETAILS, isAlternateMode);
                if (isAlternateMode) {
                    mHvacSubfunctionMap.put(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE,
                        isAlternateMode);
                }

                mHvacSubfunctionMap.put(HvacServiceInterfaceConstants
                    .FeatureKind.FEATURE_ALTERNATE_TRI_MODE, isAlternateMode);

                /*
                 * Epb Feature*/
                mHvacSubfunctionMap.put(HvacServiceInterfaceConstants.FeatureKind
                    .MAINTENANCE_MODE_WORKING_CONDITION, mIFeatureSetService
                    .isAvailable(FeatureSet.FEATURE_VEHICLE_EPB_MAINTENANCE_MENU.getFeatureId()));

                HvacServiceManager.getInstance().notifyHvacAvailabilityComplete();
                HvacServiceManager.getInstance()
                    .notifyAlternateRearBlowerAvailability(isAlternateRearBlowerAvailable == 1);

            } else {
                log(Log.WARN, HvacServiceConstants.TAG, "Check1 : " + FEATURE_SET_SERVICE_INTERFACE_NULL);
                mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_FEATURE_SET_SERVICE_INTERFACE_NULL);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog(HvacServiceConstants.TAG, exception);
        }
        exitLog();
    }

    /**
     * @brief Method to get individual camera option availability.
     */

    public void requestCameraListFunctionAvailability() {
        entryLog();
        try {
            mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.CAMERA_FAVORITE, true);
            mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.CAMERA_VEHICLE, true);
            if (mIFeatureSetService != null) {
                mLoggerInstance.info(VehicleServiceLogId
                    .VEHICLE_SRV_FEATURE_CAMERA_TRAILER_SVC_CAM_AVAILABILITY,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_CAMERA_TRAILER_SVC_CAMERA.getFeatureId()));
                mLoggerInstance.info(VehicleServiceLogId
                    .VEHICLE_SRV_FEATURE_CAMERA_TRG_CAMERA_AVAILABILITY, mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_CAMERA_TRG_CAMERA.getFeatureId()));
                mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.CAMERA_TRAILER,
                    (mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_CAMERA_TRG_CAMERA.getFeatureId())
                        || mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_CAMERA_TRAILER_SVC_CAMERA.getFeatureId())));

                if (mIFeatureSetService.isAvailable(
                    FeatureSet.FEATURE_CAMERA_AUX_CAMERA_1.getFeatureId())
                    || mIFeatureSetService.isAvailable(
                    FeatureSet.FEATURE_CAMERA_AUX_CAMERA_2.getFeatureId())) {
                    mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.CAMERA_AUX, true);
                }
                mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.PROXI_TRAILER_REVERSE_GUIDANCE, true);

                mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId()));

                mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId()));

                mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId()));

                mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId()));

                mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId()));

                mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId()));

                mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_CHMSL_CAMERE.getFeatureId()));

                mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_FORWARD_FACING.getFeatureId()));

                mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_MIRROR_VIEW.getFeatureId()));

                mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_MIRROR_VIEW.getFeatureId()));

                mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_TRAILER_SVC_CAMERA.getFeatureId()));

                if (mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_TRAILER_SVC_CAMERA.getFeatureId())) {
                    mControlOptionMap.put(VsmServiceInterfaceConstants
                            .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW,
                        true);
                    mControlOptionMap.put(VsmServiceInterfaceConstants
                            .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW,
                        true);
                    mControlOptionMap.put(VsmServiceInterfaceConstants
                            .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW,
                        true);
                    mControlOptionMap.put(VsmServiceInterfaceConstants
                            .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW,
                        true);
                }

                mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_TRG_CAMERA.getFeatureId()));

                mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_AUX_CAMERA_1.getFeatureId()));

                mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_AUX_CAMERA_2.getFeatureId()));
            } else {
                log(Log.WARN, HvacServiceConstants.TAG, FEATURE_SET_SERVICE_INTERFACE_NULL);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog(HvacServiceConstants.TAG, exception);
        }
        exitLog();
    }

    /**
     * @brief Method to get individual control option availability.
     */

    public HashMap<Integer, Boolean> requestControlTabAvailabilityCheck() {
        entryLog();
        mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SRV_REQ_CNTRL_FUNC_AVAILABILITY);
        HashMap<Integer, Boolean> tmpControlOptionMap = new HashMap<>();
        try {
            if (mIFeatureSetService != null) {
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_CNTRL_TAB_SCREEN_OFF,
                     mIFeatureSetService.isAvailable(FeatureSet.FEATURE_SYSTEM_SCREEN_OFF.getFeatureId()));
                tmpControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_SCREEN_OFF,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_SYSTEM_SCREEN_OFF.getFeatureId()));

                if (new Util().isPNetArchitecture()) {
                    mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_EC_MIRROR_STATUS,
                            "EC_MIRROR_STATUS:"
                                    + (mIFeatureSetService.getIntFeature(FeatureSet.FEATURE_EC_MIRROR_AUTO_DIM
                                    .getFeatureId())
                                    == 1 ? true : false));
                    tmpControlOptionMap.put(VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS,
                        mIFeatureSetService.getIntFeature(FeatureSet.FEATURE_EC_MIRROR_AUTO_DIM
                            .getFeatureId())
                            == 1 ? true : false);
                } else {
                    tmpControlOptionMap.put(VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS,
                        mIFeatureSetService.isAvailable(FeatureSet.FEATURE_VEHICLE_MIRROR_DIMMER.getFeatureId()));
                }
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_REQ_CNTRL_TAB_RVC_AVAILABILITY,
                        mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId()));
                tmpControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId()));

                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_SVC_AVAILABILITY,
                        mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId()));
                tmpControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId()));

                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_FWD_FACING_CAMERA_AVAILABILITY,
                        mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_FORWARD_FACING.getFeatureId()));
                tmpControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_FORWARD_FACING.getFeatureId()));

                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_AUX_CAMERA_1_AVAILABILITY,
                        mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_AUX_CAMERA_1.getFeatureId()));
                tmpControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_AUX_CAMERA_1.getFeatureId()));
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_AUX_CAMERA_2_AVAILABILITY,
                        mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_AUX_CAMERA_2.getFeatureId()));
                tmpControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_AUX_CAMERA_2.getFeatureId()));
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_TRG_CAMERA_AVAILABILITY,
                         mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_TRG_CAMERA.getFeatureId()));
                tmpControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_TRG_CAMERA.getFeatureId()));
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_FEATURE_CHMSL_CAMERE_AVAILABILITY,
                        mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_CHMSL_CAMERE.getFeatureId()));
                tmpControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_CHMSL_CAMERE.getFeatureId()));
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_FEATURE_TRAILER_SVC_CAMERA_AVAILABILITY,
                        mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_TRAILER_SVC_CAMERA.getFeatureId()));
                tmpControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_TRAILER_SVC_CAMERA.getFeatureId()));


                if (mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_TRAILER_SVC_CAMERA.getFeatureId())) {
                    tmpControlOptionMap.put(VsmServiceInterfaceConstants.Kind
                            .VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW,
                        true);
                    tmpControlOptionMap.put(VsmServiceInterfaceConstants.Kind
                            .VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW,
                        true);
                    tmpControlOptionMap.put(VsmServiceInterfaceConstants.Kind
                            .VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW,
                        true);
                    tmpControlOptionMap.put(VsmServiceInterfaceConstants.Kind
                            .VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW,
                        true);
                }

                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_CONTROLS_POWER_SIDE_STEP,
                        "VEHICLE_CONTROLS_POWER_SIDE_STEP:"
                                + (mIFeatureSetService.getIntFeature(
                                FeatureSet.FEATURE_AUTOMATIC_SIDE_STEP.getFeatureId())
                                == 1 ? true : false));
                tmpControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP,
                    (mIFeatureSetService.getIntFeature(
                        FeatureSet.FEATURE_AUTOMATIC_SIDE_STEP.getFeatureId())
                        == 1 ? true : false));
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_CONTROLS_THIRD_ROW_HEADREST,
                        "VEHICLE_CONTROLS_THIRD_ROW_HEADREST:"
                                + (mIFeatureSetService.getIntFeature(
                                FeatureSet.FEATURE_3RD_ROW_HEADREST_DUMP.getFeatureId())
                                == 1 ? true : false));
                tmpControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST,
                    (mIFeatureSetService.getIntFeature(
                        FeatureSet.FEATURE_3RD_ROW_HEADREST_DUMP.getFeatureId())
                        == 1 ? true : false));

                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_BED_LOWERING_MODE,
                        "VEHICLE_CONTROLS_BED_LOWERING_MODE:"
                                + mIFeatureSetService.isAvailable(
                                FeatureSet.FEATURE_VEHICLE_BED_LOWERING_MODE.getFeatureId()));
                tmpControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_BED_LOWERING_MODE.getFeatureId()));

                //CACSS11006

                tmpControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId()));
                tmpControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId()));
                tmpControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId()));
                tmpControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId()));

            } else {
                log(Log.WARN, HvacServiceConstants.TAG, FEATURE_SET_SERVICE_INTERFACE_NULL);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog(HvacServiceConstants.TAG, exception);
        }
        exitLog();
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_CONTROL_OPTION_MAP_SIZE,
                "size:" + tmpControlOptionMap.size());
        return tmpControlOptionMap;
    }

    /**
     * @brief Method to get individual control option availability.
     */

    public void requestControlFunctionAvailability() {
        entryLog();
        try {
            if (mIFeatureSetService != null) {
                mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_SCREEN_OFF,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_SYSTEM_SCREEN_OFF.getFeatureId()));

                mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_CHMSL_CAMERE.getFeatureId()));

                mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId()));

                mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId()));

                mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_FORWARD_FACING.getFeatureId()));

                if (new Util().isPNetArchitecture()) {
                    mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS,
                        mIFeatureSetService.getIntFeature(FeatureSet
                            .FEATURE_EC_MIRROR_AUTO_DIM.getFeatureId()) == 1 ? true : false);
                } else {
                    mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS,
                        mIFeatureSetService.isAvailable(FeatureSet.FEATURE_VEHICLE_MIRROR_DIMMER.getFeatureId()));
                }

                mControlOptionMap.put(VsmServiceInterfaceConstants
                        .Kind.VEHICLE_CONTROLS_THIRD_ROW_HEAD_REST,
                    (mIFeatureSetService.getIntFeature(FeatureSet
                        .FEATURE_VEHICLE_3RD_ROW_HEADREST_DUMP.getFeatureId())
                        == 1 ? true : false));

                mControlOptionMap.put(VsmServiceInterfaceConstants
                        .Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST,
                    (mIFeatureSetService.getIntFeature(FeatureSet.FEATURE_3RD_ROW_HEADREST_DUMP.getFeatureId())
                        == 1 ? true : false));

                mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_AUX_CAMERA_1.getFeatureId()));

                mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_AUX_CAMERA_2.getFeatureId()));

                mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP,
                    (mIFeatureSetService.getIntFeature(FeatureSet.FEATURE_AUTOMATIC_SIDE_STEP.getFeatureId())
                        == 1 ? true : false));

                mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_VEHICLE_BED_LOWERING_MODE.getFeatureId()));

                mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId()));

                mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId()));

                mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId()));

                mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId()));

                mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_MIRROR_VIEW.getFeatureId()));

                mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_MIRROR_VIEW.getFeatureId()));

                mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_TRAILER_SVC_CAMERA.getFeatureId()));

                if (mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_TRAILER_SVC_CAMERA.getFeatureId())) {
                    mControlOptionMap.put(VsmServiceInterfaceConstants
                            .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW,
                        true);
                    mControlOptionMap.put(VsmServiceInterfaceConstants
                            .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW,
                        true);
                    mControlOptionMap.put(VsmServiceInterfaceConstants
                            .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW,
                        true);
                    mControlOptionMap.put(VsmServiceInterfaceConstants
                            .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW,
                        true);
                }

                mControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_TRG_CAMERA.getFeatureId()));
            } else {
                log(Log.WARN, HvacServiceConstants.TAG, FEATURE_SET_SERVICE_INTERFACE_NULL);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog(HvacServiceConstants.TAG, exception);
        }
        exitLog();
    }


    /**
     * @brief Method to get individual control options availability in shortcut.
     */
    public LinkedHashMap<Integer, Boolean> requestShortcutControlFunctionAvailability() {
        entryLog();
        try {
            if (mIFeatureSetService != null) {

                mShortcutControlOptionMap.put(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_CAMERA_TAB,
                    isCameraTabFunctionalityAvailable(FeatureSet.FEATURE_CAMERA_CAM_APP.getFeatureId()));

                mShortcutControlOptionMap.put(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_SCREEN_OFF,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_SYSTEM_SCREEN_OFF.getFeatureId()));

                mShortcutControlOptionMap.put(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_CHMSL_CAMERE.getFeatureId()));

                mShortcutControlOptionMap.put(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId()));

                mShortcutControlOptionMap.put(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId()));

                mShortcutControlOptionMap.put(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_FORWARD_FACING.getFeatureId()));

                if (new Util().isPNetArchitecture()) {
                    mShortcutControlOptionMap.put(
                        VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS_SHORTCUT,
                        mIFeatureSetService.getIntFeature(FeatureSet
                            .FEATURE_EC_MIRROR_AUTO_DIM.getFeatureId()) == 1 ? true : false);
                } else {
                    mShortcutControlOptionMap.put(
                        VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS_SHORTCUT,
                        mIFeatureSetService.isAvailable(FeatureSet.FEATURE_VEHICLE_MIRROR_DIMMER.getFeatureId()));
                }

                mShortcutControlOptionMap.put(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_SHORTCUT,
                    (mIFeatureSetService.getIntFeature(FeatureSet
                        .FEATURE_3RD_ROW_HEADREST_DUMP.getFeatureId())
                        == 1 ? true : false));

                mShortcutControlOptionMap.put(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_AUX_CAMERA_1.getFeatureId()));

                mShortcutControlOptionMap.put(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_AUX_CAMERA_2.getFeatureId()));

                mShortcutControlOptionMap.put(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_SHORTCUT,
                    (mIFeatureSetService.getIntFeature(FeatureSet.FEATURE_AUTOMATIC_SIDE_STEP.getFeatureId())
                        == 1 ? true : false));

                mShortcutControlOptionMap.put(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE_SHORTCUT,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_VEHICLE_BED_LOWERING_MODE.getFeatureId()));

                mShortcutControlOptionMap.put(
                    VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_MIRROR_VIEW.getFeatureId()));

                mShortcutControlOptionMap.put(
                    VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_MIRROR_VIEW.getFeatureId()));

                mShortcutControlOptionMap.put(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId()));

                mShortcutControlOptionMap.put(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId()));

                mShortcutControlOptionMap.put(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId()));

                mShortcutControlOptionMap.put(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId()));


                mShortcutControlOptionMap.put(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_TRAILER_SVC_CAMERA.getFeatureId()));

                if (mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_TRAILER_SVC_CAMERA.getFeatureId())) {
                    mShortcutControlOptionMap.put(VsmServiceInterfaceConstants
                            .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW,
                        true);
                    mShortcutControlOptionMap.put(VsmServiceInterfaceConstants
                            .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW,
                        true);
                    mShortcutControlOptionMap.put(VsmServiceInterfaceConstants
                            .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW,
                        true);
                    mShortcutControlOptionMap.put(VsmServiceInterfaceConstants
                            .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW,
                        true);
                }

                mShortcutControlOptionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_TRG_CAMERA.getFeatureId()));

            } else {
                log(Log.WARN, HvacServiceConstants.TAG, "Feature set service interface is null");
            }
        } catch (RemoteException exception) {
            log(Log.WARN, HvacServiceConstants.TAG, exception.getMessage());
            TraceLog.exceptionLog(HvacServiceConstants.TAG, exception);
        }
        exitLog();
        return mShortcutControlOptionMap;
    }

    /**
     * @brief Method to get individual comfort features availability.
     */
    public void requestComfortFeatureAvailability() {
        entryLog();
        boolean mHeatedSeat = false;
        boolean mVentedSeat = false;
        boolean mSteeringWheel = false;
        try {
            if (mIFeatureSetService != null) {
                //Collecting integer values.
                TraceLog.log(Log.WARN, "requestComfortFeatureAvailability", "Not null");
                mComfortFeatureMap.put(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.DRIVER_HEATED_SEAT_LEVELS,
                    mIFeatureSetService.getIntFeature(FeatureSet.FEATURE_VEHICLE_DRIVER_HEATED_SEAT_WITH_LEVEL
                        .getFeatureId()));
                mComfortFeatureMap.put(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.DRIVER_VENTED_SEAT_LEVELS,
                    mIFeatureSetService.getIntFeature(FeatureSet.FEATURE_VEHICLE_DRIVER_VENTED_SEAT_WITH_LEVEL
                        .getFeatureId()));
                mComfortFeatureMap.put(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.PASS_HEATED_SEAT_LEVELS,
                    mIFeatureSetService.getIntFeature(FeatureSet.FEATURE_VEHICLE_PASS_HEATED_SEAT_WITH_LEVEL
                        .getFeatureId()));
                mComfortFeatureMap.put(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.PASS_VENTED_SEAT_LEVELS,
                    mIFeatureSetService.getIntFeature(FeatureSet.FEATURE_VEHICLE_PASS_VENTED_SEAT_WITH_LEVEL
                        .getFeatureId()));
                mComfortFeatureMap.put(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.HEATED_STEERING_WHEEL_LEVELS,
                    mIFeatureSetService.getIntFeature(FeatureSet.FEATURE_VEHICLE_HEATED_STEERING_WHEEL_WITH_LEVEL
                        .getFeatureId()));

                int status = mIFeatureSetService.getIntFeature(FeatureSet
                    .FEATURE_VEHICLE_DRIVER_HEATED_SEAT_WITH_LEVEL.getFeatureId());
                if (status > ABSENT) {
                    mHeatedSeat = true;
                    mComfortFeatureMap.put(ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                        .FRONT_LEFT_HEATED_SEAT, true);
                } else {
                    mComfortFeatureMap.put(ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                        .FRONT_LEFT_HEATED_SEAT, false);

                }
                status = mIFeatureSetService.getIntFeature(FeatureSet
                    .FEATURE_VEHICLE_PASS_HEATED_SEAT_WITH_LEVEL.getFeatureId());
                if (status > ABSENT) {
                    mHeatedSeat = true;
                    mComfortFeatureMap.put(ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                        .FRONT_RIGHT_HEATED_SEAT, true);
                } else {
                    mComfortFeatureMap.put(ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                        .FRONT_RIGHT_HEATED_SEAT, false);
                }

                status = mIFeatureSetService.getIntFeature(FeatureSet
                    .FEATURE_VEHICLE_DRIVER_VENTED_SEAT_WITH_LEVEL.getFeatureId());
                if (status > ABSENT) {
                    mVentedSeat = true;
                    mComfortFeatureMap.put(ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                        .FRONT_LEFT_VENTED_SEAT, true);
                } else {
                    mComfortFeatureMap.put(ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                        .FRONT_LEFT_VENTED_SEAT, false);
                }

                status = mIFeatureSetService.getIntFeature(FeatureSet
                    .FEATURE_VEHICLE_PASS_VENTED_SEAT_WITH_LEVEL.getFeatureId());
                if (status > ABSENT) {
                    mVentedSeat = true;
                    mComfortFeatureMap.put(ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                        .FRONT_RIGHT_VENTED_SEAT, true);
                } else {
                    mComfortFeatureMap.put(ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                        .FRONT_RIGHT_VENTED_SEAT, false);
                }

                status = mIFeatureSetService.getIntFeature(FeatureSet
                    .FEATURE_VEHICLE_HEATED_STEERING_WHEEL_WITH_LEVEL.getFeatureId());
                if (status > ABSENT) {
                    mSteeringWheel = true;
                    mComfortFeatureMap.put(ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                        .HEATED_STEERING_WHEEL, true);
                } else {
                    mComfortFeatureMap.put(ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                        .HEATED_STEERING_WHEEL, false);
                }
                if (mHeatedSeat && mVentedSeat && mSteeringWheel) {
                    sAutoOnDriverComfortFeature = VsmServiceInterfaceConstants
                        .AutoOnDriver.HEATED_SEAT_VENTED_SEAT_STEERING_WHEEL;

                } else if (mHeatedSeat && mSteeringWheel) {
                    sAutoOnDriverComfortFeature = VsmServiceInterfaceConstants
                        .AutoOnDriver.HEATED_SEAT_STEERING_WHEEL;

                } else if (mHeatedSeat && mVentedSeat) {
                    sAutoOnDriverComfortFeature = VsmServiceInterfaceConstants
                        .AutoOnDriver.HEATED_SEAT_VENTED_SEAT;

                } else if (mHeatedSeat) {
                    sAutoOnDriverComfortFeature = VsmServiceInterfaceConstants.AutoOnDriver.HEATED_SEAT;

                }
                mComfortFeatureMap.put(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT_FEATURE,
                    sAutoOnDriverComfortFeature);

                ComfortSeatServiceManager.getInstance().notifyComfortAvailabilityComplete();
            } else {
                log(Log.WARN, HvacServiceConstants.TAG, FEATURE_SET_SERVICE_INTERFACE_NULL);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog(HvacServiceConstants.TAG, exception);
        }
        exitLog();
    }

    /**
     * @brief Method to get individual control options availability in shortcut.
     */
    public void requestShortcutComfortFunctionAvailability() {
        entryLog();
        try {
            if (mIFeatureSetService != null) {
                mComfortFeatureMap.put(ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_HEATED_SEAT,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_VEHICLE_DRIVER_HEATED_SEATS.getFeatureId()));
                mComfortFeatureMap.put(ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_VENTED_SEAT,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_VEHICLE_DRIVER_VENTED_SEATS.getFeatureId()));
                mComfortFeatureMap.put(ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_HEATED_SEAT,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_VEHICLE_PASS_HEATED_SEATS.getFeatureId()));
                mComfortFeatureMap.put(ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_VENTED_SEAT,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_VEHICLE_PASS_VENTED_SEATS.getFeatureId()));
                mComfortFeatureMap.put(ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.HEATED_STEERING_WHEEL,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_VEHICLE_HEATED_STEERING_WHEEL
                        .getFeatureId()));

            } else {
                log(Log.WARN, HvacServiceConstants.TAG, "Feature set service interface is null");
            }
        } catch (RemoteException exception) {
            log(Log.WARN, HvacServiceConstants.TAG, exception.getMessage());
            TraceLog.exceptionLog(HvacServiceConstants.TAG, exception);
        }
        exitLog();
    }

    /**
     * @brief Method to get individual vsm features availability.
     */
    private void requestVsmFeaturesAvailability() {
        entryLog();
        int maximumSpeed = 0;
        try {
            if (mIFeatureSetService != null) {

                Util.setDefaultYear(mIFeatureSetService.getIntFeature(
                    FeatureSet.FEATURE_SYSTEM_INTIAL_YEAR.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.LIGHT_CORNERING_LIGHTS,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_CORNERING_LIGHTS.getFeatureId()));
                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_GREETING_LIGHTS.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                    mIFeatureSetService.getIntFeature(
                        FeatureSet.FEATURE_VEHICLE_LANE_SENSE_WARNING.getFeatureId()));
                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                    mIFeatureSetService.getIntFeature(
                        FeatureSet.FEATURE_VEHICLE_LANE_SENSE_STRENGTH.getFeatureId()));
                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD,
                    mIFeatureSetService.getIntFeature(
                        FeatureSet.FEATURE_VEHICLE_AUTOSHOW_OFF_ROAD_FEATURES.getFeatureId()));
                if (mUtil.isDT25()) {
                    mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
                            mIFeatureSetService.getIntFeature(
                                    FeatureSet.FEATURE_BLINDSPOT_TRAILER_DETECTION.getFeatureId()));
                } else {
                    mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
                            mIFeatureSetService.getIntFeature(
                                    FeatureSet.FEATURE_VEHICLE_TRAILER_LENGTH_BLIND_SPOT_ALERT.getFeatureId()));
                }

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.SAFETY_POWER_SIDE_STEP,
                    (mIFeatureSetService.getIntFeature(
                        FeatureSet.FEATURE_POWER_SIDE_STEP.getFeatureId()) == 1 ? true : false));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.SAFETY_SIDE_DISTANCE_WARNING,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_SIDE_DISTANCE_WARNING.getFeatureId()));
                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_RAIN_SENSOR.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.DOORS_AUTO_DOOR_LOCKS,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_AUTO_CLOSE_MENU.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.UNIT_SET,
                    (mIFeatureSetService.getIntFeature(
                        FeatureSet.FEATURE_VEHICLE_UNIT_SET.getFeatureId()) == 1 ? true : false));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_DISTANCE_ODO_UNITS_CHANGE.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_EXTERNAL_TEMPERATURE_SENSOR.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.HP_UNITS,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_POWER_UNIT.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_FUEL_TYPE.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_TYRE_PRESSURE_UNIT_MENU.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.UNITS_SPEED,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_SPEED_ODO_UNITS_CHANGE.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_DAYTIME_RUNNING_LIGHTS.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_HEADLIGHT_SENSITIVITY.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_HEADLIGHTS_OFF_DELAY.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_BLIND_SPOT_ALERT,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_BLIND_SPOT_ALERT.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_BLIND_SPOT_ALERT.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_PASSIVE_ENTRY_MENU.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_REMOTE_DOOR_UNLOCK_MENU.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_SOUND_HORN_REMOTE_START_MENU.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_HORN_CHIRP_MENU.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_SOUND_HORN_WITH_LOCK_UNLOCK.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_AUTO_UNLOCK_ON_EXIT.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.DOORS_FLASH_LIGHTS_WITH_LOCK,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_FLASH_LIGHT_WITH_LOCK_MENU.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_FLASH_LIGHT_WITH_LOCK_MENU.getFeatureId()));
                if (mUtil.isPNetArchitecture()) {
                    mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS,
                            (mIFeatureSetService.getIntFeature(
                                    FeatureSet.FEATURE_REAR_CARGO_GUIDANCE_LIGHTS.getFeatureId())
                                    == 1 ? true : false));
                } else {
                    if (mUtil.isDT25()) {
                        mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS,
                                (mIFeatureSetService.getIntFeature(
                                        FeatureSet.FEATURE_REAR_GUIDANCE_LIGHTS_WITH_CARGO_LIGHTS.getFeatureId())
                                        == 1 ? true : false));
                    }
                }
                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_AUTO_HIGH_BEAM.getFeatureId()));


                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.LIGHT_ADAPTIVE_FRONT_LIGHTS,
                    (mIFeatureSetService.getIntFeature(
                        FeatureSet.FEATURE_ADAPTIVE_FRONT_LIGHTING_SYSTEM.getFeatureId()) == 1 ? true : false));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.LIGHT_SIGNATURE_LIGHTING,
                        (mIFeatureSetService.getIntFeature(
                                FeatureSet.FEATURE_SIGNATURE_LIGHTING.getFeatureId()) == 1 ? true : false));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_INTERIOR_AMBIENT_LIGHTS.getFeatureId()));

                if (new Util().isPNetArchitecture()) {
                    TraceLog.log("Gen3_VF_FSS", "FORWARD_COLLISION_WARNING:" + mIFeatureSetService.getIntFeature(
                        FeatureSet.FEATURE_FORWARD_COLLISION_WARNING_SINGLE_SETTING.getFeatureId()));
                    mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                        (mIFeatureSetService.getIntFeature(
                            FeatureSet.FEATURE_FORWARD_COLLISION_WARNING_SINGLE_SETTING.getFeatureId()) == 1
                            ? true : false));
                } else {
                    mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                        mIFeatureSetService.isAvailable(
                            FeatureSet.FEATURE_VEHICLE_FORWARD_COLLISION_WARNING.getFeatureId()));
                }

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_AUTO_PARK_BRAKE_MENU.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                    mIFeatureSetService.getIntFeature(
                        FeatureSet.FEATURE_VEHICLE_AUTO_ON_DRIVER_COMFORT.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.AUTO_ON_COMFORT,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_AUTO_ON_COMFORT_MENU.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.THIRD_ROW_POWER_LKT,
                    (mIFeatureSetService.getIntFeature(
                        FeatureSet.FEATURE_3RD_ROW_POWER_SEAT_LOCKOUT.getFeatureId()) == 1
                        ? true : false));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_TRAFFIC_SIGN_RECOGNITION.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_TRAFFIC_SIGN_INFORMATION.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_TRAFFIC_SIGN_ASSIST_WARNING.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.DROWSY_DRIVER_ALERT,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_DRIVER_DROWSY_ALERT.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.TORQUE_UNIT,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_TORQUE_UNIT.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.MIRROR_AUTO_FOLD,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_AUTO_FOLD_MIRRORS.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.EASY_EXIT_D,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_DRIVER_EASY_EXIT_SEAT.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.POWER_LEVEL,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_POWER_LEVEL.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_EV_COMSUMPTION_UNIT.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.READY_TO_DRIVE_POP_UP,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_READY_TO_DRIVE_POPUP.getFeatureId()));
                if (mUtil.isDT25()) {
                    mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_SOUND_HORN_WITH_LOWER,
                            (mIFeatureSetService.getIntFeature(
                                    FeatureSet.FEATURE_SUSPENSION_SOUNDHORN_WITH_LOWER
                                            .getFeatureId()) == 1 ? true : false));
                } else {
                    mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_SOUND_HORN_WITH_LOWER,
                            mIFeatureSetService.getIntFeature(
                            FeatureSet.FEATURE_SOUND_HORN_WITH_REMOTE_LOWER.getFeatureId())
                            == 1 ? true : false);
                }

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR,
                    (mIFeatureSetService.getIntFeature(
                        FeatureSet.FEATURE_FLASH_LIGHTS_WITH_SLIDING_DOOR.getFeatureId()) == 1 ? true : false));

                if (mUtil.isDT25()) {
                    mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER,
                            (mIFeatureSetService.getIntFeature(
                                    FeatureSet.FEATURE_SUSPENSION_FLASHLIGHT_WITH_LOWER
                                            .getFeatureId()) == 1 ? true : false));
                } else  {
                    mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER,
                            (mIFeatureSetService.getIntFeature(
                                    FeatureSet.FEATURE_FLASH_LIGHTS_WITH_REMOTE_LOWER
                                            .getFeatureId()) == 1 ? true : false));
                }

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_SUSPENSION_DISPLAY_MESSAGES.getFeatureId()));


                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_AERO_MODE,
                    (mIFeatureSetService.getIntFeature(
                        FeatureSet.FEATURE_AUTOMATIC_AERO_MODE.getFeatureId()) == 1 ? true : false));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_SUSPENSION_AUTO_ENTRY_EXIT.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_AUXILIARY_MODE,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_SUSPENSION_AUXILLARY_MODES.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_TIRE_JACK_MODE,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_SUSPENSION_TIRE_JACK_MODE.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_TRANSPORT_MODE,
                    (mIFeatureSetService.getIntFeature(
                        FeatureSet.FEATURE_TRANSPORT_MODE.getFeatureId()) == 1 ? true : false));


                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_WHEEL_ALIGNMENT,
                    (mIFeatureSetService.getIntFeature(
                        FeatureSet.FEATURE_WHEEL_ALIGNMENT_MODE.getFeatureId()) == 1 ? true : false));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_DEFAULT_RIDE_HEIGHT,
                        mIFeatureSetService.getIntFeature(
                                FeatureSet.FEATURE_VEHICLE_SUSPENSION_DEFAULT_RIDE_HEIGH.getFeatureId())
                                == 1 ? true : false);

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.NIGHT_VISION,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_NIGHT_VISION.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_ACTIVE_LANE_MANAGEMENT.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_ACTIVE_LANE_MANAGEMENT_STRENGTH.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_ACTIVE_LANE_MANAGEMENT_STRENGTH.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants
                        .Kind.SAFETY_INTELLIGENT_SPEED_LIMITER_W_OUT_CONFIRMATION,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_INTELLIGENT_SPEED_LMTR_W_OUT_CONFIRMATION.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_INTELLIGENT_SPEED_LMTR_WITH_CONFIRMATION.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_PEDESTRIAN_EMERGENCY_BRAKING.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_RKE_LINKED_TO_MEMORY.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.SAFETY_HILL_START_ASSIST,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_HILL_START_ASSIST.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_HEADLIGHTS_WITH_WIPERS.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_ILLUMINATED_APPROCAH.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_ACCENT_LIGHTING,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_INTERIOR_ACCENT_LIGHTING.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.SAFETY_PADDLE_SHIFTERS,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_PADDLE_SHIFTER.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_POWER_LIFTGATE_ALERT.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.STEER_FEEL,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_STEERING_FEEL.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_EASY_EXIT_SEAT,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_DRIVER_EASY_EXIT_SEAT.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_ENGINE_OFF_POWER_DELAY.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_WINDOWS_WITH_KEY_FOB.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_HANDSFREE_LIFTGATE.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_SLIDING_DOOR,
                    (mIFeatureSetService.getIntFeature(
                        FeatureSet.FEATURE_HANDS_FREE_SLIDING_DOOR.getFeatureId()) == PRESENT ? true : false));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.DOORS_SLIDING_DOOR_ALERT,
                    (mIFeatureSetService.getIntFeature(
                        FeatureSet.FEATURE_SLIDING_DOOR_ALERT.getFeatureId()) == PRESENT ? true : false));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_TILT_MIRROR_IN_REVERSE.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.TIRE_FILL_ALERT,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_TIRE_FILL_ALERT.getFeatureId()));

                /* Added Rear seat alert featureSet Availability */
                TraceLog.log("Gen3_VF_FSS", "REAR_SEAT_ALERT:" + mIFeatureSetService.getIntFeature(FeatureSet
                    .FEATURE_VEHICLE_REAR_SEAT_REMIND_ALERT.getFeatureId()));
                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT,
                    (mIFeatureSetService.getIntFeature(FeatureSet.FEATURE_VEHICLE_REAR_SEAT_REMIND_ALERT
                        .getFeatureId()) == 1 ? true : false));

                TraceLog.log("Gen3_VF_FSS", "KEYSENSE START UP FUEL LEVEL MESSAGE:" + mIFeatureSetService.getIntFeature(
                    FeatureSet.FEATURE_KEYSENSE_FUEL_POPUP.getFeatureId()));
                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE,
                    (mIFeatureSetService.getIntFeature(
                        FeatureSet.FEATURE_KEYSENSE_FUEL_POPUP.getFeatureId()) == 1
                        ? true : false));

                TraceLog.log("Gen3_VF_FSS", "FEATURE KEYSENSE EARLY FUEL WARNING:" + mIFeatureSetService.getIntFeature(
                    FeatureSet.FEATURE_KEYSENSE_EARLY_FUEL_WARNING.getFeatureId()));
                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT,
                    (mIFeatureSetService.getIntFeature(
                        FeatureSet.FEATURE_KEYSENSE_EARLY_FUEL_WARNING.getFeatureId()) == 1
                        ? true : false));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.SAFETY_ACTIVE_LANE_MANAGEMENT,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_ACTIVE_LANE_MANAGEMENT.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.E_CHARGE_SOC_RANGE,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_TARGET_BATTERY_LEVEL.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.BRAKES_HOLD_N_GO,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_AUTO_VEH_HOLD_MENU.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.BRAKES_BRAKE_SERVICE,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_EPB_MAINTENANCE_MENU.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.STEERING_WHEEL_VIBRATION,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_AUTONOMY_LEVEL.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.TRAILER_SURROUND_CAMERA,
                    mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_TRAILER_SVC_CAMERA.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING,
                    (mIFeatureSetService.getIntFeature(
                        FeatureSet.FEATURE_TRAILER_BRAKE_TYPE.getFeatureId()) == 1 ? true : false));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME,
                    (mIFeatureSetService.getIntFeature(
                        FeatureSet.FEATURE_TRAILER_NAME.getFeatureId()) == 1 ? true : false));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER,
                    (mIFeatureSetService.getIntFeature(
                        FeatureSet.FEATURE_TRAILER_SELECTED.getFeatureId()) == 1 ? true : false));

                TraceLog.log("Gen3_VF_FSS", "FORWARD_COLLISION_SENSITIVITY:" + mIFeatureSetService.getIntFeature(
                    FeatureSet.FEATURE_FORWARD_COLLISION_WARNING_SENSITIVITY.getFeatureId()));
                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                    (mIFeatureSetService.getIntFeature(
                        FeatureSet.FEATURE_FORWARD_COLLISION_WARNING_SENSITIVITY.getFeatureId()) == 1
                        ? true : false));


                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_FUEL_TYPE.getFeatureId()));


                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.UNITS_POWER,
                    mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_POWER_UNIT.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER,
                    (mIFeatureSetService.getIntFeature(
                        FeatureSet.FEATURE_FUEL_SAVER_DISPLAY.getFeatureId()) == 1 ? true : false));

                TraceLog.log(Log.WARN, "FeatureSetServiceManager:", "Keysense frwd collision sensitivity availability"
                    + (mIFeatureSetService.getIntFeature(
                    FeatureSet.FEATURE_KEYSENSE_FORWARD_COLLISION_WARNING_SENSITIVITY
                        .getFeatureId()) == 1
                    ? true : false));
                TraceLog.log(Log.WARN, "FeatureSetServiceManager:", "Keysense frwd collision warning availability"
                    + (mIFeatureSetService.getIntFeature(
                    FeatureSet.FEATURE_KEYSENSE_FORWARD_COLLISION_WARNING_SETTING.getFeatureId()) == 1
                    ? true : false));
                TraceLog.log(Log.WARN, "FeatureSetServiceManager:", "Keysense Blind Spot availability"
                    + (mIFeatureSetService.getIntFeature(
                    FeatureSet.FEATURE_KEYSENSE_BLINDSPORT_ALERT.getFeatureId())
                    == 1 ? true : false));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY,
                    (mIFeatureSetService.getIntFeature(
                        FeatureSet.FEATURE_KEYSENSE_FORWARD_COLLISION_WARNING_SENSITIVITY.getFeatureId())
                        == 1 ? true : false));

                TraceLog.log(Log.WARN, "FeatureSetServiceManager:", "FEATURE_KEYSENSE_SPEED_LIMITER"
                    + mIFeatureSetService.getIntFeature(
                    FeatureSet.FEATURE_KEYSENSE_SPEED_LIMITER.getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_WARNING,
                    (mIFeatureSetService.getIntFeature(
                        FeatureSet.FEATURE_KEYSENSE_FORWARD_COLLISION_WARNING_SETTING.getFeatureId())
                        == 1 ? true : false));


                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_BLIND_SPOT_ALERT,
                    (mIFeatureSetService.getIntFeature(FeatureSet.FEATURE_KEYSENSE_BLINDSPORT_ALERT
                        .getFeatureId()) == 1 ? true : false));


                TraceLog.log(Log.WARN, "FeatureSetServiceManager:", "maximumSpeed"
                    + mIFeatureSetService.getIntFeature(FeatureSet.FEATURE_KEYSENSE_SPEED_LIMITER
                        .getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED,
                        mIFeatureSetService.getIntFeature(FeatureSet.FEATURE_KEYSENSE_SPEED_LIMITER
                                .getFeatureId()));

                mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE,
                    (mIFeatureSetService.getIntFeature(FeatureSet
                        .FEATURE_TRAILER_TIRE_PRESSURE_MONITORING_SYSTEM.getFeatureId()) == 1 ? true : false));
                TraceLog.log(Log.WARN, "FeatureSetServiceManager:Tire pressure availability-", ""
                    + mIFeatureSetService.getIntFeature(
                    FeatureSet.FEATURE_TRAILER_TIRE_PRESSURE_MONITORING_SYSTEM.getFeatureId()));

                /* Added Rear seat alert featureSet Availability */
                if (mUtil.isWL23()) {
                    mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT_WL23,
                            (mIFeatureSetService.getIntFeature(FeatureSet.FEATURE_REAR_SEAT_REMINDER_ALERT
                                    .getFeatureId()) == 1 ? true : false));
                    int trafficSignOffset = mIFeatureSetService.getIntFeature(FeatureSet
                            .FEATURE_TRAFFIC_SIGN_ASSIST_OFFSET.getFeatureId());
                    if (trafficSignOffset == VehicleServiceConstants.INITIAL_VALUE_ONE
                            || trafficSignOffset == VehicleServiceConstants.INITIAL_VALUE_TWO) {
                        mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_WL23,
                                trafficSignOffset);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "trafficSignOffset value is 0 : " + trafficSignOffset);
                    }
                }

                if (mUtil.isDT25()) {
                    mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT_WL23,
                            (mIFeatureSetService.getIntFeature(FeatureSet.FEATURE_VEHICLE_REAR_SEAT_REMIND_ALERT
                                    .getFeatureId()) == 1 ? true : false));
                    int trafficSignOffset = mIFeatureSetService.getIntFeature(FeatureSet
                            .TRAFFIC_SIGN_ASSIGN_OFFSET.getFeatureId());
                    if (trafficSignOffset == VehicleServiceConstants.INITIAL_VALUE_ONE
                            || trafficSignOffset == VehicleServiceConstants.INITIAL_VALUE_TWO) {
                        mVsmFeaturesMap.put(VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_WL23,
                                trafficSignOffset);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "trafficSignOffset value is 0 : " + trafficSignOffset);
                    }
                }
            } else {
                log(Log.WARN, HvacServiceConstants.TAG, FEATURE_SET_SERVICE_INTERFACE_NULL);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog(HvacServiceConstants.TAG, exception);
        }
        exitLog();
    }

    /**
     * @brief Method to get individual Trip option availability.
     */
    public void requestTripFeatureAvailability() {
        entryLog();
        try {
            if (mIFeatureSetService != null) {
                mTripFeaturesMap.put(TripServiceInterfaceConstants.Kind.TRIP_AVAILABILITY,
                    mIFeatureSetService.getIntFeature(
                        FeatureSet.FEATURE_VEHICLE_TRIP_COMPUTER.getFeatureId()));

                VsmServiceManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind.TRIP_AVAILABILITY,
                    (int) mTripFeaturesMap.get(TripServiceInterfaceConstants.Kind.TRIP_AVAILABILITY));
                TraceLog.log(Log.INFO, "FeatureSetServiceManager", "Trip Availability "
                    + mTripFeaturesMap.get(TripServiceInterfaceConstants.Kind.TRIP_AVAILABILITY));
            } else {
                log(Log.WARN, HvacServiceConstants.TAG, FEATURE_SET_SERVICE_INTERFACE_NULL);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog(HvacServiceConstants.TAG, exception);
        }
        exitLog();
    }

    /**
     * @param featureId : feature id
     * @return boolean : true if feature available else false
     * @brief Method to get the status of feature available or not.
     */
    @Override
    public boolean isHvacFeatureAvailable(int featureId) {
        boolean featureStatus = false;
        if (mHvacSubfunctionMap.size() > HvacServiceInterfaceConstants.INDEX_ZERO
            && mHvacSubfunctionMap.containsKey(featureId)) {
            featureStatus = mHvacSubfunctionMap.get(featureId);
        } else {
            log(Log.WARN, HvacServiceConstants.TAG, "Hvac Feature Availability map size is 0");
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_FEATURE_SET_MAP_ZERO);
        }
        return featureStatus;
    }

    /**
     * @param featureId : feature id
     * @return boolean : true if feature available else false
     * @brief Boolean method to verify the availability of feature based on
     *     feature Id
     */
    @Override
    public boolean isFeatureAvailable(int featureId) {
        TraceLog.entryLog();
        boolean isAvailable = false;
        try {
            if (mIFeatureSetService != null) {
                isAvailable = mIFeatureSetService.isAvailable(featureId);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
        }
        TraceLog.log(Log.WARN, HvacServiceConstants.TAG, "featureId "
            + featureId + " isAvailable " + isAvailable);

        TraceLog.exitLog();
        return isAvailable;
    }

    /**
     * @param controlId : control option id
     * @return boolean : true if feature available else false
     * @brief Boolean method to verify the availability of control option based on
     *     option Id
     */
    @Override
    public boolean isControlFunctionAvailable(int controlId) {
        boolean controlStatus = false;
        if (mControlOptionMap.size() > VehicleControlServiceInterfaceConstants.INDEX_ZERO
            && mControlOptionMap.containsKey(controlId)) {
            controlStatus = mControlOptionMap.get(controlId);
        } else {
            log(Log.WARN, HvacServiceConstants.TAG, "Controls option Availability map size is 0");
        }
        return controlStatus;
    }

    /**
     * @param controlId : control option id
     * @return boolean : true if feature available else false
     * @brief Boolean method to verify the availability of Vsm feature based on
     *     option Id
     */
    @Override
    public boolean isVsmFeatureAvailable(int controlId) {
        boolean controlStatus = false;
        if (mVsmFeaturesMap.size() > VehicleControlServiceInterfaceConstants.INDEX_ZERO) {
            if (mVsmFeaturesMap.get(controlId) instanceof Boolean) {
                controlStatus = (boolean) mVsmFeaturesMap.get(controlId);
            }
        } else {
            log(Log.WARN, HvacServiceConstants.TAG, VSM_OPTION_AVAILABILITY_MAP_SIZE_0);
        }
        return controlStatus;
    }

    /**
     * @param featureId : control option id
     * @return boolean : true if feature available else false
     * @brief Boolean method to verify the availability of Trip feature based on
     *     option Id
     */
    @Override
    public int getTripIntFeature(int featureId) {
        int featureValue = ComfortSeatInterfaceConstants.INVALID_VALUE;
        if (mTripFeaturesMap.size() > VehicleControlServiceInterfaceConstants.INDEX_ZERO
            && mTripFeaturesMap.containsKey(featureId)) {
            if (mTripFeaturesMap.get(featureId) instanceof Integer) {
                featureValue = (int) mTripFeaturesMap.get(featureId);
            }
        } else {
            log(Log.WARN, HvacServiceConstants.TAG, "Trip option Availability map size is 0");
        }
        return featureValue;
    }

    /**
     * @brief Method to verify the availability of AuxSwitch settings.
     * @return int : feature value.

     */
    @Override
    public int getAuxFeatureValue() {
        int featureValue = VsmServiceInterfaceConstants.INVALID_VALUE;
        try {
            featureValue =  mIFeatureSetService.getIntFeature(
                    FeatureSet.FEATURE_AUX_SWITCH_TYPE.getFeatureId());
        } catch (RemoteException exception) {
            TraceLog.log(Log.INFO, VsmServiceConstants.TAG, "Aux FeatureValue Exception "
                    + exception);
        }
        return featureValue;
    }

    /**
     * @param featureId : feature id
     * @return int : feature value.
     * @brief Method to get the value of Comfort feature.
     */
    @Override
    public int getComfortIntFeature(int featureId) {
        int featureValue = ComfortSeatInterfaceConstants.INVALID_VALUE;
        if (mComfortFeatureMap.size() > VehicleControlServiceInterfaceConstants.INDEX_ZERO
            && mComfortFeatureMap.containsKey(featureId)) {
            if (mComfortFeatureMap.get(featureId) instanceof Integer) {
                featureValue = (int) mComfortFeatureMap.get(featureId);
            }
        } else {
            log(Log.WARN, HvacServiceConstants.TAG, VSM_OPTION_AVAILABILITY_MAP_SIZE_0);
        }
        return featureValue;
    }

    /**
     * @param featureId : feature id
     * @return int : feature value.
     * @brief Method to get the value of Vsm feature.
     */
    @Override
    public int getVsmIntFeature(int featureId) {
        int featureValue = VsmServiceInterfaceConstants.INVALID_VALUE;
        if (mVsmFeaturesMap.size() > VehicleControlServiceInterfaceConstants.INDEX_ZERO
            && mVsmFeaturesMap.containsKey(featureId)) {
            if (mVsmFeaturesMap.get(featureId) instanceof Integer) {
                featureValue = (int) mVsmFeaturesMap.get(featureId);
            }
        } else {
            log(Log.WARN, HvacServiceConstants.TAG, VSM_OPTION_AVAILABILITY_MAP_SIZE_0);
        }
        return featureValue;
    }

    /**
     * This method is to identify whether camera tab is available or not.
     *
     * @param featureId : feature id.
     * @return boolean : true if camera tab is available.
     */
    @Override
    public boolean isCameraTabFunctionalityAvailable(int featureId) {
        return isFeatureAvailable(featureId);
    }

    /**
     * This method is to identify whether camera tab is available or not.
     *
     * @return boolean : true if camera tab is available.
     */
    public int isControlTabAvailable() {
        int retValue = 0;
        HashMap<Integer, Boolean> tmpControlOptionMap = requestControlTabAvailabilityCheck();
        boolean isCameraTabAvailable =
            isCameraTabFunctionalityAvailable(FeatureSet.FEATURE_CAMERA_CAM_APP.getFeatureId());
        if (null != tmpControlOptionMap && tmpControlOptionMap.size() > 0) {
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_CAMERA_TAB_AVAILABILITY,
                    "Camera tab available?:" + isCameraTabAvailable);
            for (Map.Entry<Integer, Boolean> entry : tmpControlOptionMap.entrySet()) {
                if (entry.getValue()) {
                    if (isCameraTabAvailable) {
                        int key = entry.getKey();
                        if (key != VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA
                            && key != VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA
                            && key != VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA
                            && key != VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA
                            && key != VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA
                            && key != VsmServiceInterfaceConstants.Kind
                            .VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA
                            && key != VsmServiceInterfaceConstants.Kind
                            .VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW
                            && key != VsmServiceInterfaceConstants.Kind
                            .VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW
                            && key != VsmServiceInterfaceConstants.Kind
                            .VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW
                            && key != VsmServiceInterfaceConstants.Kind
                            .VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW
                            && key != VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1
                            && key != VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2
                            && key != VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW
                            && key != VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW
                            && key != VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA
                            && key != VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA
                            && key != VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA
                            && key != VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA) {
                            retValue = 1;
                        }
                    } else {
                        retValue = 1;
                    }
                }
            }
        } else {
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_CONTROL_TAB_NOT_PRESENT,
                    "control tab not present");
            retValue = 0;
        }
        TraceLog.log(Log.WARN, "Control_tab", "ret value:" + retValue);
        return retValue;
    }
}
