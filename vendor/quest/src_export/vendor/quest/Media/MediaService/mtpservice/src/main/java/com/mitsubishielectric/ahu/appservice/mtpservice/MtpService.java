/**
 * @file        MtpService.java
 * @brief       MTP Service Base class. HMI apps can bind to
 *              this class with AIDL interfaces and make communication.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praveen P G
 */

package com.mitsubishielectric.ahu.appservice.mtpservice;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief MTP Service Base class. HMI apps can bind to
 *        this class with AIDL interfaces and make communication.
 */
public class MtpService extends Service {

    /**
     * Member variable for keeping the instance of MtpServiceManager.
     */
    private final MtpServiceManager mMtpServiceManager = MtpServiceManager.getMtpServiceManager();

    /**
     * Member variable for keeping the instance of BroadcastReceiver.
     */
    private final BroadcastReceiver mExtSrvMgnBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "MtpService: mExtSrvMgnBroadcastReceiver");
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
            TraceLog.log(Log.INFO, TAG, "MtpService: mEsmBroadcastReceiver");
            fwServiceCrashReceiver(intent);
            TraceLog.exitLog();
        }
    };

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable to keep ESM registered status.
     */
    private boolean mEsmRegisteredStatus = false;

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
            TraceLog.log(Log.INFO, TAG, "MtpService: IBinder onServiceConnected");
            if (service != null) {
                ExtSrvManager.setBinder(service);
                onRegisteredToExtendedServiceManager();
            } else {
                TraceLog.log(Log.ERROR, TAG, "ExtSrvMgrConnection: onServiceConnected service is null");
            }
            TraceLog.exitLog();

        }

        /**
         * @brief This method is called when the external input key service is disconnected.
         * @param name : component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            TraceLog.log(Log.ERROR, TAG, "ExtSrvMgrConnection: onServiceDisConnected");
            TraceLog.exitLog();
        }
    };

    /**
     * @brief Called by the system when the service is first created.
     *        Do not call this method directly.
     */
    @Override
    public void onCreate() {
        super.onCreate();
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        TraceLog.log(Log.INFO, TAG, "MtpService onCreate");
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_ON_CREATE);
        mMtpServiceManager.init(getApplicationContext());
        registerToExtServiceBroadcasts();
        TraceLog.exitLog();
    }

    /**
     * @brief This function is called when service starts.
     * @param intent : The Intent supplied to startService(Intent)
     * @param flags : Additional data about this start request
     * @param startId : A unique integer representing this specific request to start
     * @return int : The return value indicates what semantics the system should use for the
     *               service's
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "MtpService onStartCommand");
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_ON_START_CMD);
        TraceLog.exitLog();
        return Service.START_STICKY;
    }

    /**
     * @brief onBind will bind the server with client and returns the binder object
     * @param intent : The Intent supplied to obBind
     * @return : IBinder object with AIDL object.
     */
    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        TraceLog.entryLog();
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_ON_BIND);
        registerOrBindEsm(intent);
        TraceLog.exitLog();
        return new MtpServiceCallBack();
    }

    /**
     * @brief This method will invoked when the service is being stopped or killed.
     */
    public void onDestroy() {
        TraceLog.entryLog();
        mMtpServiceManager.onDestroy();
        TraceLog.exitLog();
    }

    /**
     * @brief method to register extended service manager
     * @param intent : intent
     */
    private void registerToExtendedServiceManager(Intent intent) {
        TraceLog.entryLog();
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_REG_ESM_SRV_MNGR);
        TraceLog.log(Log.INFO, TAG, "MtpService: registerToExtendedServiceManager");
        if (intent != null && intent.getExtras() != null
                && intent.getExtras().getBinder(Const.ESM_SERVICE) != null) {
            IBinder esmBinder = intent.getExtras().getBinder(Const.ESM_SERVICE);
            ExtSrvManager.setBinder(esmBinder);
        } else {
            TraceLog.log(Log.WARN, TAG, "Intent received is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to register or bind extended service manager
     * @param intent : intent
     */
    private void registerOrBindEsm(Intent intent) {
        TraceLog.entryLog();
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_REG_OR_BIND_ESM);
        TraceLog.log(Log.INFO, TAG, "MtpService: mEsmRegisteredStatus : " + mEsmRegisteredStatus);
        if (!mEsmRegisteredStatus) {
            //register to extended service manager
            mEsmRegisteredStatus = true;
            if (intent != null && intent.getExtras() != null
                    && intent.getExtras().getBinder(Const.ESM_SERVICE) != null) {
                TraceLog.log(Log.INFO, TAG, "Esm binder exists");
                registerToExtendedServiceManager(intent);
                onRegisteredToExtendedServiceManager();
            } else {
                TraceLog.log(Log.WARN, TAG, "Esm binder not exists for MtpService");
                bindExtendedService();
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Extended Service Manager already registered");
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_REG_OR_BIND_ESM_REG_STATUS, mEsmRegisteredStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to receives FW app crash intent
     * @param intent : intent
     */
    private void fwServiceCrashReceiver(Intent intent) {
        TraceLog.entryLog();
        if (intent != null) {
            TraceLog.log(Log.INFO, TAG, "MtpService: fwServiceCrashReceiver");
            Bundle bundle = intent.getExtras();
            if (bundle != null) {
                if (intent.hasExtra(Const.ESM_SERVICE)) {
                    TraceLog.log(Log.INFO, TAG, "intent has ESM_SERVICE");
                    mLogUtility.info(MtpServiceLogIds.MTP_SRV_FW_SRV_CRASH_RCVD_INTENT_EXTRA,
                            Const.ESM_SERVICE);
                    registerToExtendedServiceManager(intent);
                }
                if (intent.hasExtra(Const.CMS_SERVICE)) {
                    TraceLog.log(Log.INFO, TAG, "intent has CSM_SERVICE");
                    mLogUtility.info(MtpServiceLogIds.MTP_SRV_FW_SRV_CRASH_RCVD_FOR_CMS,
                            Const.CMS_SERVICE);
                    registerToExtendedServiceManager(intent);
                    onRegisteredToExtendedServiceManager();
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "bundle created : null");
                mLogUtility.warn(MtpServiceLogIds.MTP_SRV_FW_SRV_CRASH_RCVD_BUNDLE_NULL);
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "Intent received: null");
            mLogUtility.warn(MtpServiceLogIds.MTP_SRV_FW_SRV_CRASH_RCVD_INTENT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Continue startup after registration to Extended ServiceManager
     */
    private void onRegisteredToExtendedServiceManager() {
        TraceLog.entryLog();
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_ON_REG_ESM_SRV_MNGR);
        mMtpServiceManager.initMediaCmsConnectionManager();
        TraceLog.exitLog();
    }

    /**
     * Method to register to Extended service broadcasts.
     */
    private void registerToExtServiceBroadcasts() {
        TraceLog.entryLog();
        IntentFilter intentFilter = new IntentFilter(Const.ESM_REBOOT_ACTION_INTENT);
        registerReceiver(mExtSrvMgnBroadcastReceiver, intentFilter, Const.ACCESS_MELCO_SERVICES,
                null);
        IntentFilter intent = new IntentFilter(Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT);
        registerReceiver(mEsmBroadcastReceiver, intent, Const.ACCESS_MELCO_SERVICES,
                null);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to bind ExtSrvMngService.
     */
    private void bindExtendedService() {
        TraceLog.entryLog();
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_BIND_ESM_SRV_MNGR);
        TraceLog.log(Log.INFO, TAG, "MtpService: bindExtendedService");
        Intent intentExtService = new Intent(Const.ESM_PACKAGE);
        intentExtService.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
        if (getApplicationContext().bindService(intentExtService, mExtSrvMgrConnection,
                Context.BIND_AUTO_CREATE)) {
            TraceLog.log(Log.INFO, TAG, "Extended service binding success for Mtp Service");
        } else {
            TraceLog.log(Log.ERROR, TAG, "Extended service binding failed for Mtp Service");
        }
        TraceLog.exitLog();
    }
}
