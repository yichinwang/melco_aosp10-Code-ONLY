/**
 * @file       FeatureSetManager.java
 * @brief      This class helps to connect FeatureSetService to get the details about current sources.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Abhinand P
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.externalinputkey.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class helps to connect with FeatureSetService and get the availability of the features.
 */
public class FeatureSetManager implements ServiceConnection {

    /**
     * Member variable to hold the static instance of FeatureSetServiceManager.
     */
    private static final FeatureSetManager FEATURE_SET_SERVICE_MANAGER = new
            FeatureSetManager();

    /**
     * Member variable to hold the instance on IFeatureSetService.
     */
    private IFeatureSetService mIFeatureSetService = null;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Instance of LogUtility
     */
    private Context mContext;

    /**
     * Instance of LogUtility
     */
    private Intent mIntent;

    /**
     * @brief Member variable for the instance of external input key service connection.
     */
    private ServiceConnection mExtSrvMgrConnection = new ServiceConnection() {
        /**
         * @brief This method is called when the the external input key service is connected.
         * @param name : component name.
         * @param service : binder service.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "onServiceConnected() Extended service binding success");
            SiriusxmExtendedServiceManager.getInstance().init(mContext.getApplicationContext(), service);

            TraceLog.exitLog();
        }

        /**
         * @brief This method is called when the external input key service is disconnected.
         * @param name : component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "onServiceConnected() Extended service binding failed, Rebind Started");
            mLogUtility.info(SiriusServiceLogIds.SXM_FEATURE_SET_SERVICE_REBIND);

            //rebind service
            bindExtendedService();

            TraceLog.exitLog();
        }
    };


    /**
     * @brief Default constructor
     */
    private FeatureSetManager() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get static instance of FeatureSetServiceManager.
     * @return FeatureSetServiceManager : Instance of FeatureSetServiceManager.
     */
    public static FeatureSetManager getInstance() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return FEATURE_SET_SERVICE_MANAGER;
    }

    /**
     * @brief  Method to bind FeatureSetService.
     * @param  context : instance of Context
     */
    public boolean bindFeatureSetService(Context context, Intent intent) {
        TraceLog.entryLog();
        mIntent = intent;
        mContext = context;
        boolean status;
        Intent featureSetServiceIntent = new Intent(SiriusxmConstants.FEATURE_SET_SERVICE_PACKAGE_NAME);
        featureSetServiceIntent.setClassName(
                SiriusxmConstants.FEATURE_SET_SERVICE_PACKAGE_NAME, SiriusxmConstants.FEATURE_SET_SERVICE_CLASS_NAME);
        if (context.bindService(featureSetServiceIntent, this, Context.BIND_AUTO_CREATE)) {
            TraceLog.log(SiriusxmConstants.TAG, "Featureset service bind success");
            mLogUtility.info(SiriusServiceLogIds.SXM_FEATURE_SET_SERVICE_BIND_STATUS,
                    "Featureset service bind success");
            status = true;
        } else {
            TraceLog.log(SiriusxmConstants.TAG, "Featureset service bind failed");
            mLogUtility.info(SiriusServiceLogIds.SXM_FEATURE_SET_SERVICE_BIND_STATUS,
                    "Featureset service bind failed");
            status = false;
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief This method is called when the the FeatureSet service is connected.
     * @param componentName : component name.
     * @param iBinder : binder service.
     */
    @Override
    public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
        TraceLog.entryLog();
        mIFeatureSetService = IFeatureSetService.Stub.asInterface(iBinder);
        checkFeaturesAvailability();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called when the FeatureSet service is disconnected.
     * @param componentName : component name.
     */
    @Override
    public void onServiceDisconnected(ComponentName componentName) {
        TraceLog.entryLog();
        mIFeatureSetService = null;
        bindFeatureSetService(mContext, mIntent);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to check siriusxm feature availability in FeatureSetService .
     */
    private void checkFeaturesAvailability() {
        TraceLog.entryLog();
        if (requestFeaturesAvailability(
                FeatureSet.FEATURE_MEDIA_SIRIUSXM.getFeatureId())) {
            mLogUtility.info(SiriusServiceLogIds.SXM_FEATURE_AVAILABILITY,
                    "Siriusxm feature is available");
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Siriusxm feature is available");
            initSiriusxmServiceStartup(mIntent);
        } else {
            mLogUtility.info(SiriusServiceLogIds.SXM_FEATURE_AVAILABILITY,
                    "Siriusxm feature is not available");
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Siriusxm feature is not available");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to make check individual feature is available or not.
     */
    private boolean requestFeaturesAvailability(int featureId) {
        TraceLog.entryLog();
        boolean status = false;
        if (mIFeatureSetService != null) {
            try {
                status = mIFeatureSetService.isAvailable(featureId);
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Status" + status);
                mLogUtility.info(SiriusServiceLogIds.SXM_FEATURE_AVAILABILITY_STATUS,
                        "requestFeaturesAvailability" + status);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("RemoteException", e);
                mLogUtility.info(SiriusServiceLogIds.SXM_FEATURE_AVAILABILITY_STATUS,
                        "Status : RemoteException");
            }
        } else {
            TraceLog.log(SiriusxmConstants.TAG, "Featureset service interface is null");
            mLogUtility.info(SiriusServiceLogIds.SXM_FEATURE_AVAILABILITY_STATUS,
                    "Featureset service interface is null");
        }
        SiriusxmCommonInfo.getInstance().setSiriusXmPresence(status);
        TraceLog.exitLog();
        return status;
    }


    /**
     * @brief  This method is called during startup initialization.
     * @param  intent  : Intent passed while calling service.
     */
    private void initSiriusxmServiceStartup(Intent intent) {
        TraceLog.entryLog();
        ExternalInputKeyServiceManager.getInstance().setContext(mContext.getApplicationContext());
        EmmaHelper.getInstance().init();
        // Creating the extended service connection.
        if (intent != null && intent.getExtras() != null) {
            SiriusxmExtendedServiceManager.getInstance().init(mContext.getApplicationContext(), intent);
        } else {
            bindExtendedService();
        }
        // Getting the instance of SiriusxmServiceManager and  init() method is called for loading
        // siriusxm.
        SiriusxmServiceManager.getInstance().init(mContext.getApplicationContext());
        // Creating the IPC service connection.
        IpcSiriusxmServiceManager.getInstance().registerIpcService(mContext.getApplicationContext());
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to bind ExtSrvMngService.
     */
    private void bindExtendedService() {
        TraceLog.entryLog();
        String logMessage;
        Intent intentExtService = new Intent(Const.ESM_PACKAGE);
        intentExtService.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
        if (mContext.getApplicationContext().bindService(
                intentExtService, mExtSrvMgrConnection,
                Context.BIND_AUTO_CREATE)) {
            logMessage = "Extended service binding success";
        } else {
            logMessage = "Extended service binding failed";
        }
        mLogUtility.info(SiriusServiceLogIds.SXM_FEATURE_SET_SERVICE_BIND_STATUS, logMessage);
        TraceLog.exitLog();
    }
}