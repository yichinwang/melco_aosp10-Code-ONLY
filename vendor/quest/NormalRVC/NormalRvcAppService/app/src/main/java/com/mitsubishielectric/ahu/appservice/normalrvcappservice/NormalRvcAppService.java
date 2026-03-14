/**
 * @file        NormalRvcAppService.java
 * @brief       Normal Rvc app service class which will do basic service functionality's.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Zubair KK
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice;

import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.CAMERA_TYPE_BUNDLE_KEY;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.TAG;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_DRAWER_CAMERA_BUNDLE_NULL;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_DRAWER_CAMERA_INTENT_NULL;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_ON_CONFIG_CHANGE;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_SRV_APP_DRAWER_BROADCAST_REGSTR;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_SRV_APP_DRAWER_CAMERA_SELECT;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_SRV_FW_SRV_CRASH_RCVD_BUNDLE_NULL;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_SRV_FW_SRV_CRASH_RCVD_INTENT_EXTRA;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_SRV_FW_SRV_CRASH_RCVD_INTENT_NULL;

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

import com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.stubs.RvcAppServiceBaseInterface;
import com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.vehicleconfig.NormalRvcVehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief Normal Rvc app service class which will do basic service functionality's.
 */
public class NormalRvcAppService extends Service {

    /**
     * Flag to check service already bounded/started or not Instance.
     */
    private boolean mAlreadyBind = false;
    /**
     * Variable to store the app drawer change receiver.
     */
    private BroadcastReceiver mAppDrawerObserver;
    /**
     * Logger instance for logging logdog
     */
    private LogUtility mLogUtility;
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
            TraceLog.log(Log.INFO, TAG, "ESM onServiceConnected ");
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
            TraceLog.log(Log.WARN, TAG, "ESM onServiceDisconnected ");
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
     * @brief Default constructor
     */
    public NormalRvcAppService() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RVC_SRV_FUNCTION_ID);
    }

    /**
     * @brief Lifecycle method called by the system when the service is first created.
     */
    @Override
    public void onCreate() {
        super.onCreate();
        TraceLog.entryLog();
        IntentFilter intentFilter = new IntentFilter(Const.ESM_REBOOT_ACTION_INTENT);
        registerReceiver(mExtSrvMgnBroadcastReceiver, intentFilter, Const.ACCESS_MELCO_SERVICES,
                null);
        registerReceiver(mEsmBroadcastReceiver, intentFilter, Const.ACCESS_MELCO_SERVICES,
                null);
        registerAppDrawerChange();
        TraceLog.exitLog();
    }

    /**
     * @brief Lifecycle method called by the system when other app bind to this service
     * @param intent : An abstract description of an operation to be performed.
     * @return IBinder : IRvcAppServiceBaseAidl object
     */
    @Override
    public IBinder onBind(Intent intent) {
        TraceLog.entryLog();
        if (!mAlreadyBind) {
            initNormalRvcServiceStartup(intent);
        }
        TraceLog.exitLog();
        return new RvcAppServiceBaseInterface();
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
        TraceLog.entryLog();
        if (!mAlreadyBind) {
            initNormalRvcServiceStartup(intent);
        }
        TraceLog.exitLog();
        return Service.START_STICKY;
    }

    /**
     * @brief method to register extended service manager
     * @param intent : intent
     */
    public void registerToExtendedServiceManager(Intent intent) {
        TraceLog.entryLog();
        IBinder esmBinder = intent.getExtras().getBinder(Const.ESM_SERVICE);
        if (esmBinder != null) {
            ExtSrvManager.setBinder(esmBinder);
        } else {
            TraceLog.log(Log.WARN, TAG, "esmBinder is null");
        }
        TraceLog.exitLog();
    }

    /**
     * Continue startup after registration to Extended ServiceManager
     */
    public void onRegisteredToExtendedServiceManager() {
        TraceLog.entryLog();
        NormalRvcAppServiceManager.getNormalRvcAppServiceManager().init(getApplicationContext());
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called during startup initialization.
     * @param  intent  : Intent passed while calling service.
     */
    private void initNormalRvcServiceStartup(Intent intent) {
        TraceLog.entryLog();
        if (intent != null && intent.getExtras() != null && intent.getExtras().getBinder(Const.ESM_SERVICE) != null) {
            // Add our IBinder instance to Extended Service Manager
            registerToExtendedServiceManager(intent);
            onRegisteredToExtendedServiceManager();
        } else {
            bindEsmService();
            TraceLog.log(Log.WARN, TAG, "Service not have IBinder"
                    + "instance of Extended Service Manager in intent");
        }
        mAlreadyBind = true;
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to bind extended service.
     */
    private void bindEsmService() {
        TraceLog.entryLog();
        try {
            Intent extSrvMngIntent = new Intent();
            extSrvMngIntent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
            if (getApplicationContext().bindService(extSrvMngIntent, mExtSrvMgrConnection, Context
                    .BIND_AUTO_CREATE)) {
                TraceLog.log(Log.INFO, TAG, "ESM Service binding successful");
            } else {
                TraceLog.log(Log.WARN, TAG, "ESM Service binding failed");
            }
        } catch (SecurityException exception) {
            TraceLog.log(Log.WARN, TAG, "SecurityException: " + exception);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to receives FW app crash intent
     * @param intent : intent
     */
    public void fwServiceCrashReceiver(Intent intent) {
        TraceLog.entryLog();
        if (intent != null) {
            Bundle bundle = intent.getExtras();
            if (bundle != null) {
                if (intent.hasExtra(Const.ESM_SERVICE)) {
                    TraceLog.log(Log.INFO, TAG, "intent has ESM_SERVICE");
                    mLogUtility.info(NORMAL_SRV_FW_SRV_CRASH_RCVD_INTENT_EXTRA, Const.ESM_SERVICE);
                    registerToExtendedServiceManager(intent);
                }
                if (intent.hasExtra(Const.VEHICLE_CONFIG_READER_SERVICE)) {
                    TraceLog.log(Log.INFO, TAG, "intent has VEHICLE_CONFIG_READER_SERVICE");
                    mLogUtility.info(NORMAL_SRV_FW_SRV_CRASH_RCVD_INTENT_EXTRA,
                            Const.VEHICLE_CONFIG_READER_SERVICE);
                    NormalRvcVehicleConfigManager.getInstance().connectToVehicleConfigManager();
                }
            } else {
                mLogUtility.warn(NORMAL_SRV_FW_SRV_CRASH_RCVD_BUNDLE_NULL);
            }
        } else {
            mLogUtility.warn(NORMAL_SRV_FW_SRV_CRASH_RCVD_INTENT_NULL);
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
                        mLogUtility.info(NORMAL_SRV_APP_DRAWER_CAMERA_SELECT,
                                "action:" + intent.getAction());
                        final BroadcastReceiver.PendingResult result = goAsync();
                        Thread appDrawerThread = new Thread(() -> {
                            synchronized (this) {
                                if (intent.getAction()
                                        .equals(NormalRvcAppServiceConstants.ACTION_APP_DRAWER_CAMERA_SELECT)) {
                                    Bundle bundle = intent.getExtras();
                                    if (bundle != null && intent.hasExtra(CAMERA_TYPE_BUNDLE_KEY)) {
                                        int cameraType = bundle.getInt(CAMERA_TYPE_BUNDLE_KEY);
                                        NormalRvcAppServiceManager.getNormalRvcAppServiceManager()
                                                .showTrailerSettingOrSvcPopup(cameraType);
                                    } else {
                                        mLogUtility.warn(NORMAL_RVC_APP_SERVICE_DRAWER_CAMERA_BUNDLE_NULL);
                                    }
                                }
                                result.finish();
                            }
                        });
                        appDrawerThread.start();
                    } else {
                        mLogUtility.warn(NORMAL_RVC_APP_SERVICE_DRAWER_CAMERA_INTENT_NULL);
                    }
                }
            };
            IntentFilter intentFilter = new IntentFilter(NormalRvcAppServiceConstants.ACTION_APP_DRAWER_CAMERA_SELECT);
            getApplicationContext().registerReceiver(mAppDrawerObserver, intentFilter);
            mLogUtility.info(NORMAL_SRV_APP_DRAWER_BROADCAST_REGSTR);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This is used to listen system configuration changes changes.
     * @param newConfig : New system configuration.
     */
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        TraceLog.entryLog();
        mLogUtility.warn(NORMAL_RVC_APP_SERVICE_ON_CONFIG_CHANGE);
        NormalRvcAppServiceManager.getNormalRvcAppServiceManager().handleConfigurationChangedNotification();
        TraceLog.exitLog();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        unregisterReceiver(mExtSrvMgnBroadcastReceiver);
        NormalRvcAppServiceManager.getNormalRvcAppServiceManager().removeEventListeners();
        NormalRvcAppServiceManager.getNormalRvcAppServiceManager()
                .getCameraSettingsManager().removeEventListeners();
        if (mAppDrawerObserver != null) {
            getApplicationContext().unregisterReceiver(mAppDrawerObserver);
        }
    }

}
