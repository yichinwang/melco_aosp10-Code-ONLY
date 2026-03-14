/**
 * @file        AlexaAdapterService.java
 * Implementation of alexa adapter service.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.alexaadapterservice.audio.AlexaAudioMicManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.audio.AlexaAudioModeManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.audio.AlexaAudioSignalProcessManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.stub.AlexaAdapterServiceInterface;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaAdapterLog;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaAdapterServiceLogId;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaVehicleConfigManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.ExternalKeyManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.PermissionManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;

/**
 * Implementation of alexa adapter service.
 */

public class AlexaAdapterService extends Service {

    /**
     * Variable to store the instance of LogUtility.
     */
    private final AlexaAdapterLog mLogUtility;

    /**
     * Member variable to keep ESM registered status.
     */
    private boolean mEsmRegisteredStatus = false;

    /**
     * Member variable for keeping the instance of BroadcastReceiver.
     */
    private BroadcastReceiver mExtSrvMgnBroadcastReceiver;

    /**
     * Member variable for keeping the instance of BroadcastReceiver.
     */
    private BroadcastReceiver mEsmBroadcastReceiver;

    /**
     * Variable to store the locate change receiver.
     */
    private BroadcastReceiver mLocaleObserver;

    /**
     *  Member variable for the instance of external input key service connection.
     */
    private final ServiceConnection mExtSrvMgrConnection = new ServiceConnection() {
        /**
         *  This method is called when the the external input key service is connected.
         * @param name : component name.
         * @param service : binder service.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_EXT_SRV_MGR_CONNECTION);
            ExtSrvManager.setBinder(service);
            onRegisteredToExtendedServiceManager();
        }

        /**
         *  This method is called when the external input key service is disconnected.
         * @param name : component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_EXT_SRV_MGR_DISCONNECTION);
        }
    };

    public AlexaAdapterService() {
        mLogUtility = AlexaAdapterLog
                .getLogInstance();
    }

    /**
     * Called by the system when the service is first created.
     *        Do not call this method directly. Logger Utility instance is initialized in this
     *        method
     */
    @Override
    public void onCreate() {
        super.onCreate();
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_ON_CREATE);
        PermissionManager.getInstance().init(this);
        if (mExtSrvMgnBroadcastReceiver == null) {
            IntentFilter intentFilter = new IntentFilter(Const.ESM_REBOOT_ACTION_INTENT);
            mExtSrvMgnBroadcastReceiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    mLogUtility.info(AlexaAdapterServiceLogId.AAS_FW_SRV_EXT_SRV_MGN_BROADCAST_RECEIVER);
                    registerToExtendedServiceManager(intent);
                }
            };
            registerReceiver(mExtSrvMgnBroadcastReceiver, intentFilter, Const.ACCESS_MELCO_SERVICES,
                    null);
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "onCreate: mExtSrvMgnBroadcastReceiver not null");
        }
        if (mEsmBroadcastReceiver == null) {
            IntentFilter intent = new IntentFilter(Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT);
            mEsmBroadcastReceiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    if (intent != null) {
                        fwServiceCrashReceiver(intent);
                    } else {
                        mLogUtility.info(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                                "mEsmBroadcastReceiver onReceive intent");
                    }
                }
            };
            registerReceiver(mEsmBroadcastReceiver, intent, Const.ACCESS_MELCO_SERVICES,
                    null);
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "onCreate: mEsmBroadcastReceiver not null");
        }
        registerForLocaleChange();
    }


    /**
     * This function is called when service starts.
     * @param intent : The Intent supplied to startService(Intent)
     * @param flags : Additional data about this start request
     * @param startId : A unique integer representing this specific request to start
     * @return int : The return value indicates what semantics the system should use for the
     *         service's
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_START_COMMAND);
        registerOrBindEsm(intent);
        return START_STICKY;
    }

    /**
     * onBind will bind the server with client and returns the binder object
     * @param intent : The Intent supplied to obBind
     * @return IBinder : IBinder object with AIDL object.
     */
    @Override
    public IBinder onBind(Intent intent) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_ON_BIND);
        registerOrBindEsm(null);
        return new AlexaAdapterServiceInterface();
    }

    /**
     *  method to register or bind extended service manager
     * @param intent : intent
     */
    private void registerOrBindEsm(Intent intent) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_REG_OR_BIND_ESM,
                "mEsmRegisteredStatus : " + mEsmRegisteredStatus);
        if (!mEsmRegisteredStatus) {
            //register to extended service manager
            mEsmRegisteredStatus = true;
            if (intent != null && intent.getExtras() != null
                    && intent.getExtras().getBinder(Const.ESM_SERVICE) != null) {
                registerToExtendedServiceManager(intent);
                onRegisteredToExtendedServiceManager();
            } else {
                mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                        "registerOrBindEsm Intent received is null");
                bindExtendedService();
            }
        } else {
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_REG_OR_BIND_ESM_STATUS_FALSE);
        }
    }

    /**
     *  method to register extended service manager
     * @param intent : intent
     */
    private void registerToExtendedServiceManager(Intent intent) {
        if (intent != null && intent.getExtras() != null
                && intent.getExtras().getBinder(Const.ESM_SERVICE) != null) {
            IBinder esmBinder = intent.getExtras().getBinder(Const.ESM_SERVICE);
            ExtSrvManager.setBinder(esmBinder);
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_REG_EXTENDED_SRV_MGR);
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "registerToExtendedServiceManager intent null");
        }
    }

    /**
     *  Continue startup after registration to Extended ServiceManager
     */
    private void onRegisteredToExtendedServiceManager() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_REGISTERED_EXTENDED_SRV_MGR);
        AlexaAdapterServiceManager.getInstance().init(getApplicationContext());
    }

    /**
     *   Method to bind ExtSrvMngService.
     */
    private void bindExtendedService() {
        Intent intentExtService = new Intent(Const.ESM_PACKAGE);
        intentExtService.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
        if (getApplicationContext().bindService(intentExtService, mExtSrvMgrConnection,
                Context.BIND_AUTO_CREATE)) {
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_REG_ESM_SUCCESS);
        } else {
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_REG_ESM_FAILED);
        }
    }

    /**
     *  method to receives FW app crash intent
     * @param intent : intent
     */
    private void fwServiceCrashReceiver(Intent intent) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_FW_SRV_CRASH_RECEIVER);
        Bundle bundle = intent.getExtras();
        IBinder binder;
        if (bundle != null) {
            if (intent.hasExtra(Const.AUDIO_MODE_SERVICE)) {
                mLogUtility.info(AlexaAdapterServiceLogId
                        .AAS_FW_SRV_CRASH_AUDIO_MODE_SRV);
                binder = bundle.getBinder(Const.AUDIO_MODE_SERVICE);
                AlexaAudioModeManager.getInstance().setBinder(binder);
            }
            if (intent.hasExtra(Const.ESM_SERVICE)) {
                mLogUtility.info(AlexaAdapterServiceLogId
                        .AAS_FW_SRV_CRASH_ESM_SRV);
                registerToExtendedServiceManager(intent);
            }
            if (intent.hasExtra(Const.EXTERNAL_INPUT_KEY_SERVICE)) {
                mLogUtility.info(AlexaAdapterServiceLogId
                        .AAS_FW_SRV_CRASH_EXTERNAL_INPUT_KEY_SRV);
                binder = bundle.getBinder(Const.EXTERNAL_INPUT_KEY_SERVICE);
                ExternalKeyManager.getInstance().setBinder(binder);
            }
            if (intent.hasExtra(Const.VEHICLE_CONFIG_READER_SERVICE)) {
                mLogUtility.info(AlexaAdapterServiceLogId
                        .AAS_FW_SRV_CRASH_VEHICLE_CONFIG_READER_SRV);
                binder = bundle.getBinder(Const.VEHICLE_CONFIG_READER_SERVICE);
                AlexaVehicleConfigManager.getInstance().setBinder(binder);
            }
            if (intent.hasExtra(Const.AUDIO_SIGNAL_PROCESSING_SERVICE)) {
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_FW_SRV_CRASH_ASP_SERVICE,
                        Const.AUDIO_SIGNAL_PROCESSING_SERVICE);
                binder = bundle.getBinder(Const.AUDIO_SIGNAL_PROCESSING_SERVICE);
                AlexaAudioSignalProcessManager.getInstance().setBinder(binder);
            }
            if (intent.hasExtra(Const.AUDIO_MIC_SERVICE)) {
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_FW_SRV_CRASH_ASP_SERVICE,
                        Const.AUDIO_MIC_SERVICE);
                binder = bundle.getBinder(Const.AUDIO_MIC_SERVICE);
                AlexaAudioMicManager.getInstance().setBinder(binder);
            }
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "fwServiceCrashReceiver bundle created : null");
        }
    }

    /**
     * Method to register Locale changes.
     */
    private void registerForLocaleChange() {
        if (mLocaleObserver == null) {
            mLocaleObserver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    mLogUtility.info(AlexaAdapterServiceLogId.AAS_REG_FOR_LOC_CHANGE, intent.toString());
                    final BroadcastReceiver.PendingResult result = goAsync();
                    Thread thread = new Thread(() -> {
                        synchronized (this) {
                            AlexaAdapterServiceManager.getInstance().deviceLanguageChange();
                            result.finish();
                        }
                    });
                    thread.start();
                }
            };
            IntentFilter intentFilter = new IntentFilter(Intent.ACTION_LOCALE_CHANGED);
            registerReceiver(mLocaleObserver, intentFilter);
        }
    }

    /**
     * Service life cycle method onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mExtSrvMgnBroadcastReceiver != null && mEsmBroadcastReceiver != null) {
            unregisterReceiver(mEsmBroadcastReceiver);
            unregisterReceiver(mExtSrvMgnBroadcastReceiver);
            mEsmBroadcastReceiver = null;
            mExtSrvMgnBroadcastReceiver = null;
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_ON_DESTROY);
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "onDestroy: mExtSrvMgnBroadcastReceiver null");
        }
        if (mLocaleObserver != null) {
            unregisterReceiver(mLocaleObserver);
        }
    }
}