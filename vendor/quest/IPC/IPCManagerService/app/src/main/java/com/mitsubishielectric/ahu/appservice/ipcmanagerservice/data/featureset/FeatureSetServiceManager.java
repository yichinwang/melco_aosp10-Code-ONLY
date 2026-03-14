/**
 * @file        FeatureSetServiceManager.java
 * @brief       FeatureSetServiceManager This class creates a connection with Feature Set service class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Senthilvadivu S
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.featureset;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief FeatureSetServiceManager class creates a connection with Feature Set service class.
 */
public class FeatureSetServiceManager implements ServiceConnection {

    /**
     * Constant defining package for FeatureSetService.
     */
    public static final String FEATURE_SET_SERVICE_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.appservice.featuresetservice";

    /**
     * Constant defining class name for FeatureSetService.
     */
    public static final String FEATURE_SET_SERVICE_CLASS_NAME = ".FeatureSetService";

    /**
     * Instance variable for FeatureSetServiceManager.
     */
    private static FeatureSetServiceManager sInstance = new FeatureSetServiceManager();

    /**
     * Instance of mFeatureSetServiceInterface.
     */
    private IFeatureSetService mFeatureSetServiceInterface = null;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * @brief Constructor of FeatureSetServiceManager class.
     */
    private FeatureSetServiceManager() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.IPC_MGR_SRV_FUNCTION_ID);
    }

    /**
     * @brief To get the Instance of FeatureSetServiceManager.
     * @return Instance of FeatureSetServiceManager.
     */
    public static FeatureSetServiceManager getInstance() {
        return sInstance;
    }

    /**
     * @brief Method invokes when service is connected.
     * @param name    : Component name.
     * @param service : Service object.
     */
    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        mFeatureSetServiceInterface = IFeatureSetService.Stub.asInterface(service);
    }

    /**
     * @brief Method to Bind with vehicle service through intent.
     * @param context : Context type.
     */
    public void bindService(Context context) {

        mContext = context;
        if (mFeatureSetServiceInterface == null) {
            Intent featureSetServiceIntent = new Intent();
            featureSetServiceIntent.setClassName(FEATURE_SET_SERVICE_PACKAGE_NAME,
                    FEATURE_SET_SERVICE_PACKAGE_NAME
                            + FEATURE_SET_SERVICE_CLASS_NAME);

            mLoggerInstance.info(IpcServiceManagerConstants.IPC_MANAGER_FEATURE_SET_SERVICE_PACKAGE_NAME,
                    FEATURE_SET_SERVICE_CLASS_NAME);

            if (context.bindService(featureSetServiceIntent, this, Context
                    .BIND_AUTO_CREATE)) {
                mLoggerInstance.info(IpcServiceManagerConstants.IPC_MANAGER_FEATURE_SET_SERVICE_BIND_SUCCESS);
            } else {
                mLoggerInstance.warn(IpcServiceManagerConstants.IPC_MANAGER_FEATURE_SET_SERVICE_BIND_FAILED);
            }
        }
    }

    /**
     * @brief Method invokes when service is disconnected.
     * @param name : Component Name.
     */
    @Override
    public void onServiceDisconnected(ComponentName name) {
        mFeatureSetServiceInterface = null;
        if (mContext != null) {
            bindService(mContext);
        }
    }

    /**
     * @brief API Method used to fetch data from FSS service.
     * @param featureId : feature id to be sent to FSS service
     * @return boolean : Return true if feature is available else return false.
     */
    public boolean isFeatureAvailable(int featureId) {
        boolean isFeatureAvailable = false;
        try {
            if (mFeatureSetServiceInterface != null) {
                isFeatureAvailable = mFeatureSetServiceInterface.isAvailable(featureId);
                mLoggerInstance.info(IpcServiceManagerConstants.IPC_MANAGER_FEATURE_SET_SERVICE_FEATURE_ID,
                        "isFeatureAvailable() Feature ID: " + featureId);
                mLoggerInstance.info(IpcServiceManagerConstants.IPC_MANAGER_FEATURE_SET_SERVICE_FEATURE_VALUE,
                        "isFeatureAvailable() value: " + isFeatureAvailable);
            } else {
                mLoggerInstance.info(IpcServiceManagerConstants.IPC_MANAGER_FEATURE_SET_SERVICE_NULL_CALLBACK,
                        "isFeatureAvailable() null listener");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("isFeatureAvailable() Service interface not found", e);
            mLoggerInstance.info(IpcServiceManagerConstants.IPC_MANAGER_FEATURE_SET_SERVICE_EXCEPTION,
                    e.getMessage());
        }
        return isFeatureAvailable;
    }

    /**
     * @brief API Method used to fetch data from FSS service.
     * @param featureId : feature id to be sent to FSS service
     * @return boolean : Return 0,1,2 if feature is available.
     */
    public int isSettingsApplicable(int featureId) {
        int settingValue = 0;
        try {
            if (mFeatureSetServiceInterface != null) {
                settingValue = mFeatureSetServiceInterface.getIntFeature(featureId);
                mLoggerInstance.info(IpcServiceManagerConstants.IPC_MANAGER_FEATURE_SET_SERVICE_FEATURE_VALUE,
                        "isSettingsApplicable() value: " + settingValue);
            } else {
                mLoggerInstance.info(IpcServiceManagerConstants.IPC_MANAGER_FEATURE_SET_SERVICE_NULL_CALLBACK,
                        "isSettingsApplicable() null listener");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("isSettingsApplicable() Service interface not found", e);
            mLoggerInstance.info(IpcServiceManagerConstants.IPC_MANAGER_FEATURE_SET_SERVICE_EXCEPTION,
                    e.getMessage());
        }
        return settingValue;
    }
}
