/**
 * @file        MediaService.java
 * @brief       Media Service Base class. HMI apps can bind to
 *              this class with AIDL interfaces and make communication.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Zubair KK
 */

package com.mitsubishielectric.ahu.appservice.mediaservice;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.driverdistraction.DriverDistractionManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.stub.MediaServiceCallback;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaAudioManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaConfigManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaConnectionManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaCpuComManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaExternalKeyManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Media Service Base cl`ass. HMI apps can bind to
 *        this class with AIDL interfaces and make communication.
 */
public class MediaService extends Service {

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
            ExtSrvManager.setBinder(service);
            onRegisteredToExtendedServiceManager();
            TraceLog.exitLog();

        }

        /**
         * @brief This method is called when the external input key service is disconnected.
         * @param name : component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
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
     * Variable to store the locate change receiver.
     */
    private BroadcastReceiver mLocaleObserver;

    /**
     * Variable to store the app drawer receiver.
     */
    private BroadcastReceiver mAppDrawerObserver;

    /**
     * @brief Default constructor
     */
    public MediaService() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        mEsmRegisteredStatus = false;
    }

    /**
     * @brief Called by the system when the service is first created.
     *        Do not call this method directly. Logger Utility instance is initialized in this
     *        method
     */
    @Override
    public void onCreate() {
        super.onCreate();
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ON_CREATE);
        IntentFilter intentFilter = new IntentFilter(Const.ESM_REBOOT_ACTION_INTENT);
        registerReceiver(mExtSrvMgnBroadcastReceiver, intentFilter, Const.ACCESS_MELCO_SERVICES,
                null);
        IntentFilter intent = new IntentFilter(Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT);
        registerReceiver(mEsmBroadcastReceiver, intent, Const.ACCESS_MELCO_SERVICES,
                null);
        registerForLocaleChange();
        registerAppDrawerChange();
        TraceLog.exitLog();
    }

    /**
     * @brief This function is called when service starts.
     * @param intent : The Intent supplied to startService(Intent)
     * @param flags : Additional data about this start request
     * @param startId : A unique integer representing this specific request to start
     * @return int : The return value indicates what semantics the system should use for the
     *         service's
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        //Service is restarted if it gets terminated.
        TraceLog.log(Log.INFO, TAG, "onStartCommand()");
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ON_START_COMMAND);
        registerOrBindEsm(intent);
        return START_STICKY;
    }

    /**
     * @brief onBind will bind the server with client and returns the binder object
     * @param intent : The Intent supplied to obBind
     * @return IBinder : IBinder object with AIDL object.
     */
    @Override
    public IBinder onBind(Intent intent) {
        TraceLog.entryLog();
        registerOrBindEsm(null);
        TraceLog.exitLog();
        return new MediaServiceCallback();
    }

    /**
     * @brief Method Called by the system when the service is destroyed.
     *        Logger Utility instance is destroyed.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        TraceLog.entryLog();
        if (mLocaleObserver != null) {
            getApplicationContext().unregisterReceiver(mLocaleObserver);
        }
        if (mAppDrawerObserver != null) {
            getApplicationContext().unregisterReceiver(mAppDrawerObserver);
        }
        MediaServiceManager.getMediaServiceManager().destroy();
        mLogUtility.terminate();
        TraceLog.exitLog();
    }

    /**
     * @brief method to register or bind extended service manager
     * @param intent : intent
     */
    private void registerOrBindEsm(Intent intent) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_REG_OR_BIND_ESM);
        TraceLog.log(Log.INFO, TAG, "mEsmRegisteredStatus : " + mEsmRegisteredStatus);
        if (!mEsmRegisteredStatus) {
            //register to extended service manager
            mEsmRegisteredStatus = true;
            if (intent != null && intent.getExtras() != null
                    && intent.getExtras().getBinder(Const.ESM_SERVICE) != null) {
                registerToExtendedServiceManager(intent);
                onRegisteredToExtendedServiceManager();
            } else {
                TraceLog.log(Log.WARN, TAG, "Intent received is null");
                bindExtendedService();
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Extended Service Manager already registered");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_REG_OR_BIND_ESM_REG_STATUS, mEsmRegisteredStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to register extended service manager
     * @param intent : intent
     */
    private void registerToExtendedServiceManager(Intent intent) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_REG_ESM_SRV_MNGR);
        IBinder esmBinder = intent.getExtras().getBinder(Const.ESM_SERVICE);
        ExtSrvManager.setBinder(esmBinder);
        TraceLog.exitLog();
    }

    /**
     * @brief method to receives FW app crash intent
     * @param intent : intent
     */
    private void fwServiceCrashReceiver(Intent intent) {
        TraceLog.entryLog();
        if (intent != null) {
            Bundle bundle = intent.getExtras();
            IBinder binder;
            if (bundle != null) {
                if (intent.hasExtra(Const.AUDIO_MODE_SERVICE)) {
                    TraceLog.log(Log.INFO, TAG, "intent has AUDIO_MODE_MANAGER");
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_FW_SRV_CRASH_RCVD_INTENT_EXTRA,
                            Const.AUDIO_MODE_SERVICE);
                    binder = bundle.getBinder(Const.AUDIO_MODE_SERVICE);
                    MediaAudioManager.getInstance().setBinder(binder);
                }
                if (intent.hasExtra(Const.CPU_COM_SERVICE)) {
                    TraceLog.log(Log.INFO, TAG, "intent has CPU_COM_SERVICE");
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_FW_SRV_CRASH_RCVD_INTENT_EXTRA,
                            Const.CPU_COM_SERVICE);
                    binder = bundle.getBinder(Const.CPU_COM_SERVICE);
                    MediaCpuComManager.getInstance().setBinder(binder);
                }
                if (intent.hasExtra(Const.ESM_SERVICE)) {
                    TraceLog.log(Log.INFO, TAG, "intent has ESM_SERVICE");
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_FW_SRV_CRASH_RCVD_INTENT_EXTRA,
                            Const.ESM_SERVICE);
                    registerToExtendedServiceManager(intent);
                }
                if (intent.hasExtra(Const.DRIVER_DISTRACTION_CONTROL_SERVICE)) {
                    TraceLog.log(Log.INFO, TAG, "intent has DRIVER_DISTRACTION_CONTROL_SERVICE");
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_FW_SRV_CRASH_RCVD_INTENT_EXTRA,
                            Const.DRIVER_DISTRACTION_CONTROL_SERVICE);
                    binder = bundle.getBinder(Const.DRIVER_DISTRACTION_CONTROL_SERVICE);
                    DriverDistractionManager.getInstance().setBinder(binder);
                }
                if (intent.hasExtra(Const.EXTERNAL_INPUT_KEY_SERVICE)) {
                    TraceLog.log(Log.INFO, TAG, "intent has EXTERNAL_INPUT_KEY_SERVICE");
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_FW_SRV_CRASH_RCVD_INTENT_EXTRA,
                            Const.EXTERNAL_INPUT_KEY_SERVICE);
                    binder = bundle.getBinder(Const.EXTERNAL_INPUT_KEY_SERVICE);
                    MediaExternalKeyManager.getInstance().setBinder(binder);
                }
                if (intent.hasExtra(Const.VEHICLE_CONFIG_READER_SERVICE)) {
                    TraceLog.log(Log.INFO, TAG, "intent has VEHICLE_CONFIG_READER_SERVICE");
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_FW_SRV_CRASH_RCVD_INTENT_EXTRA,
                            Const.VEHICLE_CONFIG_READER_SERVICE);
                    binder = bundle.getBinder(Const.VEHICLE_CONFIG_READER_SERVICE);
                    MediaConfigManager.getInstance().setBinder(binder);
                }
                if (intent.hasExtra(Const.CMS_SERVICE)) {
                    TraceLog.log(Log.INFO, TAG, "intent has CMS_SERVICE");
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_FW_SRV_CRASH_RCVD_INTENT_EXTRA,
                            Const.CMS_SERVICE);
                    binder = bundle.getBinder(Const.CMS_SERVICE);
                    MediaConnectionManager.getInstance().setBinder(binder);
                }
            } else {
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_FW_SRV_CRASH_RCVD_BUNDLE_NULL);
            }
        } else {
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_FW_SRV_CRASH_RCVD_INTENT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Continue startup after registration to Extended ServiceManager
     */
    private void onRegisteredToExtendedServiceManager() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ON_REG_ESM_SRV_MNGR);
        MediaServiceManager.getMediaServiceManager().init(getApplicationContext());
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to bind ExtSrvMngService.
     */
    private void bindExtendedService() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BIND_ESM_SRV_MNGR);
        Intent intentExtService = new Intent(Const.ESM_PACKAGE);
        intentExtService.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
        if (getApplicationContext().bindService(intentExtService, mExtSrvMgrConnection,
                Context.BIND_AUTO_CREATE)) {
            TraceLog.log(Log.INFO, TAG, "Extended service binding success");
        } else {
            TraceLog.log(Log.ERROR, TAG, "Extended service binding failed");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to register Locale changes.
     */
    private void registerForLocaleChange() {
        TraceLog.entryLog();
        if (mLocaleObserver == null) {
            mLocaleObserver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_REGISTER_FOR_LOCALE_CHANGE, intent.toString());
                    TraceLog.log(TAG, "registerForLocaleChange" + intent.toString());
                    final BroadcastReceiver.PendingResult result = goAsync();
                    Thread thread = new Thread(() -> {
                        synchronized (this) {
                            MediaServiceManager.getMediaServiceManager().deviceLanguageChange();
                            result.finish();
                        }
                    });
                    thread.start();
                }
            };
            IntentFilter intentFilter = new IntentFilter(Intent.ACTION_LOCALE_CHANGED);
            getApplicationContext().registerReceiver(mLocaleObserver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to register app drawable changes.
     */
    private void registerAppDrawerChange() {
        TraceLog.entryLog();
        if (mAppDrawerObserver == null) {
            mAppDrawerObserver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    if (intent != null) {
                        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_APP_DRAWER_SRC_SWITCH,
                                "registerAppDrawerChange" + intent.getAction());
                        final BroadcastReceiver.PendingResult result = goAsync();
                        Thread thread = new Thread(() -> {
                            synchronized (this) {
                                if (intent.getAction().equals(Constants.APP_DRAWER_ACTION_SWITCH_SOURCE)) {
                                    Bundle bundle = intent.getExtras();
                                    if (bundle != null && intent.hasExtra(Constants.SOURCE_SWITCH_BUNDLE_KEY)) {
                                        int sourceType = bundle.getInt(Constants.SOURCE_SWITCH_BUNDLE_KEY);
                                        MediaServiceManager.getMediaServiceManager().showCpProjection(sourceType);
                                    } else {
                                        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_APP_DRAWER_SRC_SWITCH,
                                                "bundle is null");
                                    }
                                }
                                result.finish();
                            }
                        });
                        thread.start();
                    }
                }
            };
            IntentFilter intentFilter = new IntentFilter(Constants.APP_DRAWER_ACTION_SWITCH_SOURCE);
            getApplicationContext().registerReceiver(mAppDrawerObserver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This is used to listen theme changes.
     * @param newConfig : New system configuration.
     */
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        TraceLog.entryLog();
        TraceLog.log(TAG, "onConfigurationChanged");
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_ON_CONFIG_CHANGE, "onConfigurationChanged");
        MediaServiceManager.getMediaServiceManager().onConfigurationUpdated(newConfig);
        TraceLog.exitLog();
    }

}
