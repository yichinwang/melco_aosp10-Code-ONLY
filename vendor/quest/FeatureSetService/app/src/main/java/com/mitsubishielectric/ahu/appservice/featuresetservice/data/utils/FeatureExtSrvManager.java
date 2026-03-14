/**
 * @file       FeatureExtSrvManager.java
 * @brief      FeatureExtSrvManager class interacts with ExternalService Manager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Unnikrishnan SR
 */

package com.mitsubishielectric.ahu.appservice.featuresetservice.data.utils;

import static com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants.TAG;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;

import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.featuresetservice.constants.FeatureSetServiceLogIds;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This will connect to extended service for binding other services.
 */
public class FeatureExtSrvManager {

    /**
     * Member variable for keeping the instance of FeatureExtSrvManager
     */
    private static FeatureExtSrvManager sExtSrvInstance;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Variable contains reference of Extended Service Callbacks.
     */
    private IFeatureSetExtSrvCallback mFeatureSetExtSrvCallback;

    /**
     * Variable contains reference of ExtSrvManager.
     */
    private ExtSrvManager mExtSrvManager = null;

    /**
     * Variable for ExtSrv bind  status.
     */
    private boolean mIsExtSrvBindComplete;

    /**
     * @brief Member variable for the instance of external input key service connection.
     */
    private ServiceConnection mServiceConnection = new ServiceConnection() {

        /**
         * @brief This method is called when the the external input key service is connected.
         * @param name : component name.
         * @param service : binder service.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            extSrvMngConnected(service);
            TraceLog.exitLog();
        }

        /**
         * @brief This method is called when the external input key service is disconnected.
         * @param name : component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.log(Log.INFO, TAG, "Extended Service Manager ON_SERVICE_DISCONNECTED");
            if (mFeatureSetExtSrvCallback != null) {
                mLogUtility.info(FeatureSetServiceLogIds.FSS_EXT_SRV_MANAGER_SERVICE_DIS_CONNECTED);
                mFeatureSetExtSrvCallback.onExtServiceDisconnected();
            } else {
                mLogUtility.error(LogUtility.OBJECT_REFERENCE_IS_NULL, "mFeatureSetExtSrvCallback");
            }
            mExtSrvManager = null;
        }
    };

    /**
     * @brief BroadcastReceiver to listen extended service reboot.
     */
    private final BroadcastReceiver mEsmBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            FeatureExtSrvManager.getInstance().bindExtSrvMgr(intent);
        }
    };

    /**
     * @brief Default constructor
     */
    private FeatureExtSrvManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FEATURE_SET_SRV_FUNCTION_ID);
        mIsExtSrvBindComplete = false;
    }

    /**
     * @brief This method is called when Extended Service Manager is connected.
     * @param service : instance of IBinder
     */
    public void extSrvMngConnected(IBinder service) {
        ExtSrvManager.setBinder(service);
        mExtSrvManager = ExtSrvManager.getInstance();
        if (mExtSrvManager != null) {
            if (mFeatureSetExtSrvCallback != null) {
                mLogUtility.info(FeatureSetServiceLogIds.FSS_EXT_SRV_MANAGER_SERVICE_CONNECTED);
                mFeatureSetExtSrvCallback.onExtServiceConnected();
            } else {
                mLogUtility.error(LogUtility.OBJECT_REFERENCE_IS_NULL, "mFeatureSetExtSrvCallback");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "ExtSrvManager object is NULL");
        }
        mIsExtSrvBindComplete = true;
    }

    /**
     * @brief This method is called when Extended Service need to set binder.
     * @param intent : instance of IBinder
     */
    public void bindExtSrvMgr(Intent intent) {
        if (!mIsExtSrvBindComplete) {
            if (intent != null && intent.getExtras() != null
                    && intent.getExtras().getBinder(Const.ESM_SERVICE) != null) {
                Bundle bundle = intent.getExtras();
                if (bundle.getBinder(Const.ESM_SERVICE) != null) {
                    IBinder binder = bundle.getBinder(Const.ESM_SERVICE);
                    FeatureExtSrvManager.getInstance().extSrvMngConnected(binder);
                }
            }
        }
    }

    /**
     * @brief Method to return object for singleton class
     * @return Class object
     */
    public static synchronized FeatureExtSrvManager getInstance() {
        TraceLog.entryLog();
        if (sExtSrvInstance == null) {
            sExtSrvInstance = new FeatureExtSrvManager();
        }
        TraceLog.exitLog();
        return sExtSrvInstance;
    }

    /**
     * @brief Method to bind ExtSrvMngService.
     * @param context : passing the radio service context.
     * @param mediaExtSrvNotifications : callback object for IFeatureSetExtSrvCallback
     */
    public void init(Context context,
                     IFeatureSetExtSrvCallback mediaExtSrvNotifications) {
        //Register intent to  listen broadcast of framework service reboot of extended service
        IntentFilter extendedSrvIntent = new IntentFilter(Const.ESM_REBOOT_ACTION_INTENT);
        context.registerReceiver(mEsmBroadcastReceiver, extendedSrvIntent, Const.ACCESS_MELCO_SERVICES, null);
        TraceLog.entryLog();
        mFeatureSetExtSrvCallback = mediaExtSrvNotifications;
        Intent intentExtService = new Intent(Const.ESM_PACKAGE);
        intentExtService.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);

        if (context.bindService(intentExtService, mServiceConnection, Context.BIND_AUTO_CREATE)) {
            mLogUtility.info(FeatureSetServiceLogIds.FSS_EXT_SRV_MANAGER_BIND_SUCCESS);
        } else {
            mLogUtility.error(FeatureSetServiceLogIds.FSS_EXT_SRV_MANAGER_BIND_FAILED);
        }
        TraceLog.exitLog();
    }
}
