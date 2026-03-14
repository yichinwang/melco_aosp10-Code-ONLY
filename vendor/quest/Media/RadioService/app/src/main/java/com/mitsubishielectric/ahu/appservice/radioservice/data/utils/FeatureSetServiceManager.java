/**
 * @file      FeatureSetServiceManager.java
 * @brief     Class for communicating with the FeatureSet Service service.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Vivek Mampilly
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceLogIds;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class will bind with FeatureSetService to get hardware information..
 */
public class FeatureSetServiceManager {

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility;
    /**
     * Member variable for keeping the instance of FeatureSetServiceManager.
     */
    private static FeatureSetServiceManager sFeatureSetServiceManager;

    /**
     * Variable to store object of IFeatureSetService.
     */
    private IFeatureSetService mFeatureSetService;

    /**
     * Member variable for storing IFeatureSetServiceListener object.
     */
    private FeatureSetServiceManager.IFeatureSetServiceListener mFeatureSetServiceListener;

    /**
     * @brief Member variable for the instance of FeatureSet service connection.
     */
    private ServiceConnection mServiceConnection = new ServiceConnection() {

        /**
         * @brief This method is called when the the FeatureSet service is connected.
         * @param name : The concrete component name of the service that has been connected.
         * @param service : The IBinder of the Service's communication channel.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, RadioConstants.TAG, "FeatureSet service connected");
            sLogUtility.info(RadioServiceLogIds.FEATURE_SET_CONNECTED);
            mFeatureSetService = IFeatureSetService.Stub.asInterface(service);
            if (mFeatureSetServiceListener != null) {
                sLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "TEST_FSS FeatureSet notifyServiceConnected");
                mFeatureSetServiceListener.notifyFsServiceConnected();
            }
            TraceLog.exitLog();
        }

        /**
         * @brief This method is called when the FeatureSet service is disconnected.
         * @param name : component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            mFeatureSetService = null;
            TraceLog.log(Log.DEBUG, RadioConstants.TAG, "FeatureSet service disconnected");
            sLogUtility.debug(RadioServiceLogIds.FEATURE_SET_DISCONNECTED);
            TraceLog.exitLog();
        }
    };

    /**
     * @brief This is the default constructor for FeatureSetServiceManager.
     */
    public FeatureSetServiceManager() {
        sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
    }

    /**
     * @brief  This method is called to get the FeatureSetServiceManager instance.
     * @return FeatureSetServiceManager : returns the FeatureSetServiceManager instance.
     */
    public static synchronized FeatureSetServiceManager getInstance() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "getInstance");

        if (sFeatureSetServiceManager == null) {
            sFeatureSetServiceManager = new FeatureSetServiceManager();
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "FeatureSetServiceManager instance is not null");
        }
        sLogUtility.info(RadioServiceLogIds.RADIO_SERVICE_GET_INSTANCE_FEATURE_SET);
        TraceLog.exitLog();
        return sFeatureSetServiceManager;
    }

    /**
     * @brief Method to bind FeatureSetService.
     * @param context : passing the radio service context.
     * @param fsListener : FeatureSet service callback listener
     */
    public void initService(Context context, FeatureSetServiceManager.IFeatureSetServiceListener fsListener) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "initService");
        sLogUtility.info(RadioServiceLogIds.RADIO_SERVICE_INIT_SERVICE_FEATURE_SET);
        sLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "TEST_FSS FeatureSet init");
        mFeatureSetServiceListener = fsListener;
        if (mFeatureSetService == null) {
            Intent featureSetServiceIntent = new Intent(Constants.FEATURE_SET_SERVICE_PACKAGE_NAME);
            featureSetServiceIntent.setClassName(
                    Constants.FEATURE_SET_SERVICE_PACKAGE_NAME, Constants.FEATURE_SET_SERVICE_CLASS_NAME);
            if (context.bindService(featureSetServiceIntent, mServiceConnection, Context.BIND_AUTO_CREATE)) {
                TraceLog.log(Constants.TAG, "Featureset service bind success");
            } else {
                TraceLog.log(Constants.TAG, "Featureset service bind failed");
            }
        } else {
            if (mFeatureSetServiceListener != null) {
                sLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "TEST_FSS FeatureSet notifyServiceConnected");
                mFeatureSetServiceListener.notifyFsServiceConnected();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to check whether feature is available.
     * @param  featureId : Id of feature(AM/FM/DAB).
     * @return boolean : Returns availability of feature.
     */
    public boolean isFeatureAvailable(int featureId) {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.FEATURE_SET_FEATURE_ID, featureId);
        boolean isAvailable = false;
        try {
            isAvailable = mFeatureSetService.isAvailable(featureId);
        } catch (RemoteException e) {
            sLogUtility.info(RadioServiceLogIds.FEATURE_SET_FEATURE_AVAILABLE_ERROR);
            sLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "Error occurred: " + e.getMessage());
            TraceLog.exceptionLog("Exception occurred : ", e);
        }
        TraceLog.log(Log.INFO, RadioConstants.TAG, "isAvailable: " + isAvailable);
        sLogUtility.info(RadioServiceLogIds.FEATURE_SET_FEATURE_AVAILABLE, isAvailable);
        TraceLog.exitLog();
        return isAvailable;
    }

    /**
     * @brief Method to get feature return as int.
     */
    public int requestGetIntFeature(int featureId) {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.FEATURE_SET_FEATURE_ID, featureId);
        int value = RadioConstants.INVALID_VALUE;
        if (mFeatureSetService != null) {
            try {
                value = mFeatureSetService.getIntFeature(featureId);
                sLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "TEST_FSS requestGetIntFeature "
                        + " featureId : " + featureId + " value: " + value);
                TraceLog.log(Log.INFO, TAG, "value" + value);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("RemoteException", e);
            }
        } else {
            TraceLog.log(Constants.TAG, "Featureset service interface is null");
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "FeatureSetManager requestGetIntFeature serviceInterface");
        }
        TraceLog.exitLog();
        return value;
    }

    /**
     * Listener interface to be implemented for Featureset service connection callbacks
     */
    public interface IFeatureSetServiceListener {
        /**
         * @brief Function which will be invoked when service is connected
         */
        void notifyFsServiceConnected();
    }
}
