/**
 * @file FeatureSetService.java
 * @brief FeatureSetService receives the inquiry of availability of the function from
 * 1stPartyApps/AppServices and returns the information of availability of features
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Unnikrishnan S R
 */

package com.mitsubishielectric.ahu.appservice.featuresetservice;

import static com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants.TAG;
import static com.mitsubishielectric.ahu.appservice.featuresetservice.constants.FeatureSetServiceLogIds.BINDER_STATUS;
import static com.mitsubishielectric.ahu.appservice.featuresetservice.constants.FeatureSetServiceLogIds.ESM_REGISTERED_STATUS;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.featuresetservice.data.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.featuresetservice.data.utils.FeatureExtSrvManager;
import com.mitsubishielectric.ahu.appservice.featuresetservice.stub.FeatureSetServiceCallBack;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief Background service for saving feature set.
 *     FeatureSetService receives the inquiry of availability of
 *     the function from 1stPartyApps/AppServices and returns the information
 *     of availability.
 */
public class FeatureSetService extends Service {

    /**
     * Member variable for keeping the instance of FeatureSetServiceManager.
     */
    private final FeatureSetServiceManager mFeatureSetServiceManager =
            FeatureSetServiceManager.getFeatureSetServiceManager();

    /**
     * Member variable for keeping the instance of BroadcastReceiver.
     */
    private final BroadcastReceiver mExtSrvMgnBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            registerToExtendedServiceManager(intent);
            TraceLog.exitLog();
        }
    };

    /**
     * Member variable for keeping the instance of BroadcastReceiver.
     */
    private final BroadcastReceiver mEsmBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            fwServiceCrashReceiver(intent);
            TraceLog.exitLog();
        }
    };
    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;
    /**
     * Instance of ServiceLog
     */
    private ServiceLog mServiceLog;
    private boolean mEsmRegisteredStatus = false;

    public FeatureSetService() {
        mEsmRegisteredStatus = false;
    }

    /**
     * @param intent : The Intent supplied to obBind
     * @return IBinder : IBinder object with AIDL object.
     * @brief onBind will bind the server with client and returns the binder object
     */
    @Override
    public IBinder onBind(Intent intent) {
        TraceLog.entryLog();
        mLogUtility.info(BINDER_STATUS, "onBind called");
        registerOrBindEsm(null);
        TraceLog.exitLog();
        return new FeatureSetServiceCallBack();
    }

    /**
     * @brief Called by the system when the service is first created.Do not call this method directly.
     */
    @Override
    public void onCreate() {
        super.onCreate();
        TraceLog.log(Log.INFO, TAG, "FeatureSetService ONCREATE");
        mServiceLog = new ServiceLog(LogUtility.FEATURE_SET_SRV_FUNCTION_ID, FeatureSetService.class
                .getSimpleName());
        mServiceLog.logOnCreate();
        IntentFilter intentFilter = new IntentFilter(Const.ESM_REBOOT_ACTION_INTENT);
        registerReceiver(mExtSrvMgnBroadcastReceiver, intentFilter, Const.ACCESS_MELCO_SERVICES,
                null);
        IntentFilter intent = new IntentFilter(Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT);
        registerReceiver(mEsmBroadcastReceiver, intent, Const.ACCESS_MELCO_SERVICES,
                null);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FEATURE_SET_SRV_FUNCTION_ID);
        FeatureSetServiceManager mFeatureSetServiceManagerInit = FeatureSetServiceManager.getFeatureSetServiceManager();
        mFeatureSetServiceManagerInit.init(this);
    }

    /**
     * @param intent  : The Intent supplied to startService(Intent)
     * @param flags   : Additional data about this start request
     * @param startId : A unique integer representing this specific request to start
     * @return int : The return value indicates what semantics the system should use for the service's
     * @brief This function is called when service starts.
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        TraceLog.log(Log.INFO, TAG, "FeatureSetService ONSTARTCOMMAND");
        registerOrBindEsm(intent);
        mServiceLog.logOnStartCommand();
        return Service.START_STICKY;
    }

    /**
     * @param intent : intent
     * @brief method to receives FW app crash intent
     */
    private void fwServiceCrashReceiver(Intent intent) {
        TraceLog.entryLog();
        if (intent != null) {
            Bundle bundle = intent.getExtras();
            IBinder binder;
            if (bundle != null) {
                if (intent.hasExtra(Const.VEHICLE_CONFIG_READER_SERVICE)) {
                    TraceLog.log(Log.INFO, TAG, "intent has VEHICLE_CONFIG_READER_SERVICE");
                    binder = bundle.getBinder(Const.VEHICLE_CONFIG_READER_SERVICE);
                    VehicleConfigManager.getInstance().setReaderBinder(binder);
                }
                if (intent.hasExtra(Const.CPU_COM_SERVICE)) {
                    TraceLog.log(Log.INFO, TAG, "intent has CPU_COM_SERVICE");
                    binder = bundle.getBinder(Const.CPU_COM_SERVICE);
                    CpuComManager.getInstance().setBinder(binder);
                }
                if (intent.hasExtra(Const.ESM_SERVICE)) {
                    TraceLog.log(Log.INFO, TAG, "intent has ESM_SERVICE");
                    registerToExtendedServiceManager(intent);
                }
                if (intent.hasExtra(Const.VEHICLE_POWER_SERVICE)) {
                    TraceLog.log(Log.INFO, TAG, "intent has POWER_SERVICE");
                    registerToVehiclePowerManager(intent);
                }

            } else {
                TraceLog.log(Log.INFO, TAG, "bundle created : null");

            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Intent received: null");
        }
        TraceLog.exitLog();
    }


    /**
     * @param intent : intent
     * @brief method to register extended service manager
     */
    private void registerToExtendedServiceManager(Intent intent) {
        TraceLog.entryLog();
        FeatureExtSrvManager.getInstance().bindExtSrvMgr(intent);
        TraceLog.exitLog();
    }

    /**
     * @param intent : intent
     * @brief method to register power service manager
     */
    private void registerToVehiclePowerManager(Intent intent) {
        TraceLog.entryLog();
        IBinder powerBinder = intent.getExtras().getBinder(Const.VEHICLE_POWER_SERVICE);
        VehiclePowerServiceManager.setBinder(powerBinder);
        TraceLog.exitLog();
    }

    /**
     * @param intent : intent
     * @brief method to register or bind extended service manager
     */
    private void registerOrBindEsm(Intent intent) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "mEsmRegisteredStatus : " + mEsmRegisteredStatus);
        FeatureExtSrvManager.getInstance().bindExtSrvMgr(intent);
        if (!mEsmRegisteredStatus) {
            //register to extended service manager
            mEsmRegisteredStatus = true;
            if (intent != null && intent.getExtras() != null
                    && intent.getExtras().getBinder(Const.ESM_SERVICE) != null) {
                registerToExtendedServiceManager(intent);
                onRegisteredToPowerServiceManager();
            } else {
                TraceLog.log(Log.INFO, TAG, "Intent received is null");
                bindExtendedService();
            }
        } else {
            onRegisteredToPowerServiceManager();
            mLogUtility.info(ESM_REGISTERED_STATUS, mEsmRegisteredStatus);
            TraceLog.log(Log.INFO, TAG, "Extended Service Manager already registered");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Continue startup after registration to Extended ServiceManager
     */
    private void onRegisteredToPowerServiceManager() {
        TraceLog.entryLog();
        mFeatureSetServiceManager.bindPowerManager();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to bind ExtSrvMngService.
     */
    private void bindExtendedService() {
        TraceLog.entryLog();
        FeatureSetServiceManager.getFeatureSetServiceManager().init(getApplicationContext());
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called when the FeaturesetService destroyed.
     * @brief This method is called when the Radio service destroyed.
     */
    @Override
    public void onDestroy() {
        TraceLog.log(Log.INFO, TAG, "FeatureSetService ONDESTROY");
        super.onDestroy();
        mServiceLog.logOnDestroy();
        mLogUtility.terminate();
    }
}


