/**
 * @file FeatureSetServiceManager.java
 * @brief Feature set service manager is a common class that connects
 * with Vechicle power service, vehicle config service and cpucomm service.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Unnikrishnan SR
 */

package com.mitsubishielectric.ahu.appservice.featuresetservice.data;

import static com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants.DEFAULT_VALUE;
import static com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants.LOG_FEATURE_ID;
import static com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants.LOG_STATUS;
import static com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants.SERVICE_MANAGER_LOG;
import static com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants.TAG;

import android.content.Context;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants;
import com.mitsubishielectric.ahu.appservice.featuresetservice.constants.FeatureSetServiceLogIds;
import com.mitsubishielectric.ahu.appservice.featuresetservice.data.utils.FeatureExtSrvManager;
import com.mitsubishielectric.ahu.appservice.featuresetservice.data.utils.FeatureSetConfigManager;
import com.mitsubishielectric.ahu.appservice.featuresetservice.data.utils.FeatureSetPwrManager;
import com.mitsubishielectric.ahu.appservice.featuresetservice.data.utils.IConfigInitializeCallback;
import com.mitsubishielectric.ahu.appservice.featuresetservice.data.utils.IFeatureSetExtSrvCallback;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.Map;


/**
 * @brief Feature set service manager is a common class that connects
   with Vechicle power service, vehicle config service and cpucomm service.
 */
public class FeatureSetServiceManager {

    /**
     * Member variable for keeping the instance of FeatureSetServiceManager
     */
    private static FeatureSetServiceManager sInstance = null;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of Context
     */
    private Context mContext;

    /**
     * Member variable for keeping the instance of vehicle configuration
     */
    private Map<Integer, FeatureData> mVehicleConfigData = new HashMap<Integer, FeatureData>();

    /**
     * Member variable for keeping the singleton instance of FeatureSetConfigManager
     */
    private FeatureSetConfigManager mFeatureSetConfigManager;

    /**
     * Member variable for keeping the singleton instance of FeatureSetPwrManager
     */
    private FeatureSetPwrManager mFeatureSetPwrManager;

    /**
     * Member variable to keep the instance of FeatureExtSrvManager
     */
    private FeatureExtSrvManager mFeatureExtSrvManager;

    /**
     * Member variable for listening call backs from vehicle power service.
     */
    private IVehiclePowerServiceListener mVehiclePowerServiceListener;

    /**
     * Member variable to handle the extended service connected call back.
     */
    private IFeatureSetExtSrvCallback mFeatureSetExtSrvCallback = new IFeatureSetExtSrvCallback() {

        @Override
        public void onExtServiceConnected() {
            TraceLog.log(Log.INFO, TAG, "ExtendedServiceManager CONNECTED");
            mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_ON_EXTSERVICE_CONNECTED);
            bindPowerManager();
        }

        @Override
        public void onExtServiceDisconnected() {
            mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_ON_EXTSERVICE_DIS_CONNECTED);
            TraceLog.log(Log.INFO, TAG, "ExtendedServiceManager DISCONNECTED");
            mFeatureExtSrvManager = null;
        }
    };

    /**
     * @brief Private constructor to make class singleton
     */
    private FeatureSetServiceManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FEATURE_SET_SRV_FUNCTION_ID);

        mFeatureSetConfigManager = FeatureSetConfigManager.getInstance();
        mFeatureSetPwrManager = FeatureSetPwrManager.getInstance();
        mFeatureExtSrvManager = FeatureExtSrvManager.getInstance();
        // Disable below method for unit test.
        initVehicleServiceStub();

    }

    /**
     * @return MediaServiceManager : MediaServiceManager object
     * @brief Method to return object for singleton class
     */
    public static synchronized FeatureSetServiceManager getFeatureSetServiceManager() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new FeatureSetServiceManager();
        }

        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @return mVehiclePowerServiceListener : instance of IVehiclePowerServiceListener
     * @brief Method to call Power Listener
     */
    public IVehiclePowerServiceListener getPwrListener() {
        return mVehiclePowerServiceListener;
    }

    /**
     * Method to initialize Vehicle Service Stub
     */
    private void initVehicleServiceStub() {
        mVehiclePowerServiceListener = new IVehiclePowerServiceListener.Stub() {
            @Override
            public void onAppStart() throws RemoteException {
                mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_ON_APP_START);
                TraceLog.log(Log.INFO, TAG, "VehiclePowerService onAppStart");
                mFeatureSetPwrManager.notifyStartComplete();
                IConfigInitializeCallback mConfigInitializeCallback;
                mFeatureSetConfigManager.init(mConfigInitializeCallback = new IConfigInitializeCallback() {
                    @Override
                    public void onConfigInitialized() {
                        if (mVehicleConfigData.size() == 0) {
                            FeatureData featureData = mFeatureSetConfigManager
                                    .getVehicleConfiguration(FeatureSet.FEATURE_SYSTEM_GDPR.getFeatureId());
                            FeatureData featureDataPdeEmergencyBrake = mFeatureSetConfigManager
                                    .getVehicleConfiguration(FeatureSet.FEATURE_VEHICLE_PEDESTRIAN_EMERGENCY_BRAKING
                                            .getFeatureId());
                            if (featureData != null && featureDataPdeEmergencyBrake != null) {
                                mVehicleConfigData.put(FeatureSet.FEATURE_SYSTEM_GDPR.getFeatureId(), featureData);
                                mVehicleConfigData.put(FeatureSet.FEATURE_VEHICLE_PEDESTRIAN_EMERGENCY_BRAKING
                                        .getFeatureId(), featureDataPdeEmergencyBrake);
                            }
                        }
                        mFeatureSetPwrManager.notifyStartComplete();
                        TraceLog.log(Log.INFO, TAG, "IConfigInitializeCallback DONE");
                    }

                    @Override
                    public void onConfigfailed() {
                        TraceLog.log(Log.INFO, TAG, "IConfigInitializeCallback FAILED");
                        mFeatureSetPwrManager.stopProcessingComplete();
                    }
                });

            }

            @Override
            public void onAppRestart() throws RemoteException {
                mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_ON_APP_RESTART);
                mFeatureSetPwrManager.notifyAppRestartComplete();
                TraceLog.log(Log.INFO, TAG, "VehiclePowerService onAppRestart");
            }

            @Override
            public void onAppStop() throws RemoteException {
                mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_ON_APP_STOP);
                TraceLog.log(Log.INFO, TAG, "VehiclePowerService onAppStop");
                mFeatureSetPwrManager.stopProcessingComplete();
            }

            @Override
            public void onAppResume() throws RemoteException {
                mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_ON_APP_RESUME);
                mFeatureSetPwrManager.notifyAppResumeComplete();
                TraceLog.log(Log.INFO, TAG, "VehiclePowerService onAppResume");
            }
        };
    }

    /**
     * @param context : application context
     * @brief This method does initialisation logic for {@link FeatureSetServiceManager}
     */
    public void init(Context context) {
        TraceLog.entryLog();
        mContext = context;
        mFeatureExtSrvManager.init(mContext, mFeatureSetExtSrvCallback);
        TraceLog.exitLog();
    }

    /**
     * @param featureId : Feature Id
     * @brief Boolean function to verify feature availability.
     * @returns boolean : true/false based on feature availability.
     */
    public boolean isAvailable(int featureId) {
        TraceLog.entryLog();
        TraceLog.log(TAG, "Is Available FeatureId" + featureId);
        TraceLog.log(TAG, SERVICE_MANAGER_LOG + featureId);
        mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_IS_AVAILABLE_FEATURE_ID, featureId);
        boolean status = false;
        String mProxy = mFeatureSetConfigManager.getProxy(featureId);
        mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS_PROXI, mProxy);
        if (mProxy.equalsIgnoreCase(Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE)) {
            status = true;
        } else if (mProxy.equalsIgnoreCase(Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE)) {
            status = false;
        } else if (mVehicleConfigData != null) {
            TraceLog.log(TAG, "mVehicleConfigData != null");
            if (mVehicleConfigData.containsKey(featureId)) {
                TraceLog.log(TAG, "mVehicleConfigData contains feature id " + featureId);
                FeatureData featureData = mVehicleConfigData.get(featureId);
                status = featureData != null && featureData.getStatus();
                TraceLog.log(TAG, "featureData is " + (featureData != null ? " not null" : " null"));
                TraceLog.log(TAG, "status " + status);
                mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS,
                        "value from map " + status);
            } else {
                TraceLog.log(TAG, "mVehicleConfigData doesn't contain feature id " + featureId);
                FeatureData featureData = mFeatureSetConfigManager
                        .getVehicleConfiguration(featureId);
                if (featureData != null) {
                    mVehicleConfigData.put(featureId, featureData);
                    if (featureData != null) {
                        status = featureData.getStatus();
                    }
                    // status = featureData != null ? featureData.getStatus() : false;
                    TraceLog.log(TAG, "status " + status);
                    mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS,
                            "value from getVehicleConfiguration " + status);
                }
            }
        } else {
            mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, featureId);
        }
        mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_IS_AVAILABLE, status);
        TraceLog.log(TAG, LOG_FEATURE_ID + featureId + LOG_STATUS + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @param featureId : Feature Id
     * @brief Integer function to verify feature availability.
     * @returns int : integer value based on feature.
     */
    public int getIntFeature(int featureId) {
        TraceLog.entryLog();
        TraceLog.log(TAG, "getIntFeature FeatureId" + featureId);
        TraceLog.log(TAG, SERVICE_MANAGER_LOG + featureId);
        mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_IS_AVAILABLE_FEATURE_ID, featureId);
        int returnValue = DEFAULT_VALUE;
        if (mVehicleConfigData != null) {
            TraceLog.log(TAG, "mVehicleConfigData != null");
            if (mVehicleConfigData.containsKey(featureId)) {
                TraceLog.log(TAG, "mVehicleConfigData contains feature id " + featureId);
                FeatureData featureData = mVehicleConfigData.get(featureId);
                returnValue = featureData != null ? featureData.getIntegerReturnValue() : DEFAULT_VALUE;
                TraceLog.log(TAG, "featureData is " + (featureData != null ? " not null" : " null"));
                TraceLog.log(TAG, "returnvalue " + returnValue);
                mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS,
                        "value from map " + returnValue);
            } else {
                TraceLog.log(TAG, "mVehicleConfigData doesn't contain feature id " + featureId);
                FeatureData featureData = mFeatureSetConfigManager
                        .getVehicleConfiguration(featureId);
                if (featureData != null) {
                    mVehicleConfigData.put(featureId, featureData);
                    TraceLog.log(TAG, "featureData is  not null");
                    if (featureData != null) {
                        returnValue = featureData.getIntegerReturnValue();
                    }
                    //returnValue = featureData != null ? featureData.getIntegerReturnValue() : DEFAULT_VALUE;
                    TraceLog.log(TAG, "returnvalue " + returnValue);
                    mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS,
                            "value from map " + returnValue);
                }
            }

        }
        mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_IS_AVAILABLE, returnValue);
        TraceLog.log(TAG, LOG_FEATURE_ID + featureId + LOG_STATUS + returnValue);
        TraceLog.exitLog();
        return returnValue;
    }


    /**
     * @param featureId : Feature Id
     * @brief Float function to verify feature availability.
     * @returns float : float value based on feature.
     */
    public float getFloatFeature(int featureId) {
        TraceLog.entryLog();
        mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_IS_AVAILABLE_FEATURE_ID, featureId);
        float returnValue = DEFAULT_VALUE;
        if (mVehicleConfigData != null) {
            if (mVehicleConfigData.containsKey(featureId)) {
                returnValue = mVehicleConfigData.get(featureId).getFloatReturnValue();
            } else {
                if (mFeatureSetConfigManager != null) {
                    FeatureData featureData = mFeatureSetConfigManager
                            .getVehicleConfiguration(featureId);
                    if (featureData != null) {
                        mVehicleConfigData.put(featureId, featureData);
                        returnValue = featureData.getFloatReturnValue();
                    }
                }
            }
        }
        mLogUtility.info(FeatureSetServiceLogIds.FSS_MANAGER_IS_AVAILABLE, "" + returnValue);
        TraceLog.log(TAG, LOG_FEATURE_ID + featureId + LOG_STATUS + returnValue);
        TraceLog.exitLog();
        return returnValue;
    }

    /**
     * @brief method to bind power Manager
     */
    public void bindPowerManager() {
        mFeatureSetPwrManager.init();
        mFeatureSetPwrManager.subscribe(mVehiclePowerServiceListener);
    }

}
