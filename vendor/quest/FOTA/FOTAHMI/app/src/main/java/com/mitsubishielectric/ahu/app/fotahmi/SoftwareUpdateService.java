/**
 * @file SoftwareUpdateService.java
 * @brief Service class for software update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Binet B
 */

package com.mitsubishielectric.ahu.app.fotahmi;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.ACCESS_MELCO_SERVICES;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_PACKAGE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_REBOOT_ACTION_INTENT;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;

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

import com.mitsubishielectric.ahu.app.fotahmi.common.FotaAudioModeManager;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiConstants;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiLogIds;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaUtilities;
import com.mitsubishielectric.ahu.app.fotahmi.domain.model.SoftwareUpdateData;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.presenter.SoftwareUpdatePopupPresenter;
import com.mitsubishielectric.ahu.appservice.ota.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief SoftwareUpdateService is a background service responsible for getting intents from other apps.
 */
public class SoftwareUpdateService extends Service {

    /**
     * Instance of LogUtility
     */
    private final LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID);

    /**
     * Instance of SoftwareUpdateReceiver.
     */
    private SoftwareUpdateReceiver mSoftwareUpdateReceiver;

    /**
     * Boolean value to denote bind status.
     */
    private boolean mBindStatus = false;

    /**
     * Instance of PopupServiceConnection.
     */
    private EsmServiceConnection mEsmServiceConnection;

    /**
     /**
     * Member variable for keeping the instance of BroadcastReceiver.
     */
    private final BroadcastReceiver mExtSrvMgnBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            Bundle bundle;
            IBinder binder;
            mLogUtility.info(FotaHmiLogIds.SW_SERVICE_ESM_REBOOT_RECEIVER_CALLED);
            if (intent != null && intent.hasExtra(ESM_SERVICE)) {
                bundle = intent.getExtras();
                if (bundle != null && bundle.getBinder(ESM_SERVICE) != null) {
                    binder = bundle.getBinder(ESM_SERVICE);
                    mLogUtility.info(FotaHmiLogIds.SW_SERVICE_ESM_REBOOT_RECEIVER_BINDER);
                    registerToExtendedServiceManager(binder);
                }
            }
            TraceLog.exitLog();
        }
    };

    /**
     *  Member variable to store {@link VehiclePowerManager} object
     */
    private VehiclePowerManager mVehiclePowerManager;

    /**
     * Member variable for listening call backs from vehicle power service.
     */
    private final IVehiclePowerServiceListener mVehiclePowerServiceListener = new IVehiclePowerServiceListener.Stub() {

        /**
         * @brief Application start
         */
        @Override
        public void onAppStart() {
            TraceLog.entryLog();
            mVehiclePowerManager.notifyStartComplete();
            TraceLog.exitLog();
        }

        /**
         * @brief Application restart
         */
        @Override
        public void onAppRestart() {
            TraceLog.entryLog();
            mVehiclePowerManager.restartComplete();
            TraceLog.exitLog();
        }

        /**
         * @brief Application stop
         */
        @Override
        public void onAppStop() {
            TraceLog.entryLog();
            mVehiclePowerManager.stopProcessingComplete();
            TraceLog.exitLog();
        }

        /**
         * @brief Application resume
         */
        @Override
        public void onAppResume() {
            TraceLog.entryLog();
            mVehiclePowerManager.resumeComplete();
            TraceLog.exitLog();
        }
    };

    /**
     * Return the communication channel to the service.  May return null if
     * clients can not bind to the service.  The returned
     * {@link IBinder} is usually for a complex interface
     * that has been <a href="{@docRoot}guide/components/aidl.html">described using
     * aidl</a>.
     * <p><em>Note that unlike other application components, calls on to the
     * IBinder interface returned here may not happen on the main thread
     * of the process</em>.  More information about the main thread can be found in
     * <a href="{@docRoot}guide/topics/fundamentals/processes-and-threads.html">Processes and
     * Threads</a>.</p>
     *
     * @param intent The Intent that was used to bind to this service,
     *               as given to {@link Context#bindService
     *               Context.bindService}.  Note that any extras that were included with
     *               the Intent at that point will <em>not</em> be seen here.
     * @return Return an IBinder through which clients can call on to the service.
     */
    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        TraceLog.entryLog();
        if (!mBindStatus) {
            initFotaHmiServiceStartup(intent);
        }
        TraceLog.exitLog();
        return null;
    }

    /**
     * @brief This function is called when service starts.
     * @param intent : The Intent supplied to startService(Intent),
     * @param flags : Additional data about this start request.
     * @param startId : A unique integer representing this specific request to start
     * @return int : The return value indicates what semantics the system should use for the
     *         service's current started state. It may be one of the constants associated with the
     *         START_CONTINUATION_MASK bits.
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        TraceLog.entryLog();
        mLogUtility.info(FotaHmiLogIds.SW_SERVICE_ONSTARTCOMMAND_CALLED);
        if (!mBindStatus) {
            initFotaHmiServiceStartup(intent);
        }
        TraceLog.exitLog();
        return Service.START_STICKY;
    }

    /**
     * This method is responsible for initialization of ESM Service.
     * @param intent Intent
     */
    private void initFotaHmiServiceStartup(Intent intent) {
        TraceLog.entryLog();
        if (intent != null && intent.getExtras() != null
                && intent.getExtras().getBinder(ESM_SERVICE) != null) {
            // Add our IBinder instance to Extended Service Manager
            mLogUtility.info(FotaHmiLogIds.SW_SERVICE_ONSTARTCOMMAND_CALLED_WITH_ESM_SERVICE_BINDER);
            initiateExtSrv(intent.getExtras().getBinder(ESM_SERVICE));
        } else {
            mLogUtility.info(FotaHmiLogIds.SW_SERVICE_ONSTARTCOMMAND_CALLED_WITHOUT_ESM_SERVICE_BINDER);
            bindEsmService(getApplicationContext());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method initialises ConnectionPolicyManager object
     */
    @Override
    public void onCreate() {
        super.onCreate();
        TraceLog.entryLog();
        mLogUtility.info(FotaHmiLogIds.SW_SERVICE_ONCREATE_CALLED);
        mEsmServiceConnection = new EsmServiceConnection();
        SoftwareUpdatePopupPresenter.getInstance().initialize(getApplicationContext());
        DriverDistractionPresenter.getInstance().initialize(getApplicationContext());
        MenuBarSupport.getInstance(getApplicationContext());
        IntentFilter extendedSrvIntent = new IntentFilter(ESM_REBOOT_ACTION_INTENT);
        registerReceiver(mExtSrvMgnBroadcastReceiver, extendedSrvIntent, ACCESS_MELCO_SERVICES,
                null);
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(Const.ACTION_OTA_UPDATE_REQUEST);
        intentFilter.addAction(Const.ACTION_OTA_FORCED_UPDATE_REQUEST);
        intentFilter.addAction(Const.ACTION_OTA_PROGRESS_MSG);
        intentFilter.addAction(Const.ACTION_OTA_REBOOT_REQUEST);
        intentFilter.addAction(Const.ACTION_OTA_UPDATE_COMPLETE);
        intentFilter.addAction(Const.ACTION_OTA_ERROR_MSG);
        intentFilter.addAction(Const.ACTION_OTA_DM_START_DOWNLOAD_REQUEST);
        intentFilter.addCategory(Const.CATEGORY_WIFI_UPDATE);
        intentFilter.addCategory(Const.CATEGORY_USB_UPDATE);
        intentFilter.addCategory(FotaHmiConstants.CATEGORY_CONFIRMATION_POPUP);
        intentFilter.addAction(Const.ACTION_OTA_UPDATE_HAS_INTERRUPTED);
        intentFilter.addAction(FotaHmiConstants.ACTION_TYPE_CONFIRMATION_POPUP);
        intentFilter.addAction(Const.ACTION_OTA_UPDATE_REMINDER);
        intentFilter.addAction(Const.ACTION_OTA_UPDATE_CONFIG);
        intentFilter.addAction(Const.ACTION_OTA_UPDATE_REMINDER_UPDATE_AVAIL);
        intentFilter.addAction(Const.ACTION_OTA_UPDATE_REMINDER_UPDATE_NOT_AVAIL);
        intentFilter.addAction(FotaHmiConstants.WIFI_CLIENT_SETTINGS_WIFI_DISABLE);
        intentFilter.addAction(FotaHmiConstants.WIFI_CLIENT_SETTINGS_WIFI_ENABLE);
        intentFilter.addAction(FotaHmiConstants.WIFI_CLIENT_SETTINGS_WIFI_CANCELED);
        intentFilter.addAction(FotaHmiConstants.WIFI_CLIENT_TIMER_INTENT);
        intentFilter.addAction(Const.ACTION_OTA_ROLLBACK_ATTEMPT);
        intentFilter.addAction(FotaHmiConstants.HU_FOTA_ACTION);
        intentFilter.addAction(FotaHmiConstants.ACTION_USER_INTERACTION_FROM_POPUP);
        mSoftwareUpdateReceiver = new SoftwareUpdateReceiver();
        registerReceiver(mSoftwareUpdateReceiver, intentFilter);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initiate all framework service.
     * @param service IBinder of ExtendedServiceManager service.
     */
    private void initiateExtSrv(IBinder service) {
        TraceLog.entryLog();
        if (service != null) {
            mLogUtility.info(FotaHmiLogIds.SW_SERVICE_INITIATE_EXT_SERVICE_WITH_ESM_SERVICE_BINDER);
            registerToExtendedServiceManager(service);
            SoftwareUpdatePopupPresenter.getInstance().setPopUpBinder(service);
            DriverDistractionPresenter.getInstance().setBinder(service);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to register extended service manager
     * @param esmBinder IBinder of ExtendedServiceManager service.
     */
    private void registerToExtendedServiceManager(IBinder esmBinder) {
        TraceLog.entryLog();
        mLogUtility.info(FotaHmiLogIds.SW_SERVICE_REGISTER_TO_EXTENDED_SERVICE_METHOD);
        if (esmBinder != null) {
            mLogUtility.info(FotaHmiLogIds.SW_SERVICE_REGISTER_TO_EXTENDED_SERVICE_BINDER_NOT_NULL);
            ExtSrvManager.setBinder(esmBinder);
            ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
            mVehiclePowerManager = new VehiclePowerManager();
            final IBinder vehicleConfigReaderService = extSrvManager
                    .getService(FotaHmiConstants.VEHICLE_CONFIG_READER_SERVICE);
            FotaAudioModeManager.getInstance().init();
            mVehiclePowerManager = new VehiclePowerManager();
            mVehiclePowerManager.init();
            mVehiclePowerManager.subscribe(mVehiclePowerServiceListener);
            connectToVehicleConfigManager(vehicleConfigReaderService);
        } else {
            TraceLog.log(Log.WARN, FotaHmiConstants.TAG, "esmBinder is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Connect to VehicleConfigManager
     */
    private void connectToVehicleConfigManager(IBinder vehicleConfigReaderService) {
        TraceLog.entryLog();
        if (vehicleConfigReaderService == null) {
            TraceLog.log(Log.WARN, FotaHmiConstants.TAG, "VehicleConfigManager connection failed");
            return;
        }
        VehicleConfigManager.setReaderBinder(vehicleConfigReaderService);
        //SoftwareUpdateData.setCountryCode(mVehiclePowerManager.getCountryCode());

        int canArchValue = FotaUtilities.getCanArchitecture();
        mLogUtility.info(FotaHmiLogIds.FOTA_CAN_ARCHI,
                "canArchValue: " + canArchValue,
                FotaHmiConstants.TAG + " canArchValue: " + canArchValue);
        if (canArchValue == FotaHmiConstants.CanArchitecture.ATL_MI) {
            TraceLog.log(Log.INFO, FotaHmiConstants.TAG, "Getting country code for ATL");
            SoftwareUpdateData.setCountryCode(mVehiclePowerManager.getCountryCode());
        } else if (canArchValue == FotaHmiConstants.CanArchitecture.PNET) {
            TraceLog.log(Log.INFO, FotaHmiConstants.TAG, "Getting country code for PNet");
            SoftwareUpdateData.setCountryCode(FotaUtilities.getCountryCodeForPNetArch());
        } else {
            TraceLog.log(Log.WARN, FotaHmiConstants.TAG,
                    "Invalid Architecture value received");
        }
        SoftwareUpdateData.setEcallValue(mVehiclePowerManager.getECallButtonValue());
    }

    /**
     * Called by the system to notify a Service that it is no longer used and is being removed.  The
     * service should clean up any resources it holds (threads, registered
     * receivers, etc) at this point.  Upon return, there will be no more calls
     * in to this Service object and it is effectively dead.  Do not call this method directly.
     */
    @Override
    public void onDestroy() {
        TraceLog.entryLog();
        super.onDestroy();
        if (mExtSrvMgnBroadcastReceiver != null) {
            unregisterReceiver(mExtSrvMgnBroadcastReceiver);
        }
        if (mSoftwareUpdateReceiver != null) {
            unregisterReceiver(mSoftwareUpdateReceiver);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method used to bind popup service.
     * @param context : Instance of Context.
     */
    private void bindEsmService(Context context) {
        TraceLog.entryLog();
        try {
            mLogUtility.info(FotaHmiLogIds.SW_SERVICE_BIND_ESM_SERVICE);
            Intent intentExtService = new Intent(com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_PACKAGE);
            intentExtService.setClassName(ESM_PACKAGE, ESM_SERVICE);
            if (context.bindService(intentExtService, mEsmServiceConnection, Context
                    .BIND_AUTO_CREATE)) {
                mLogUtility.info(FotaHmiLogIds.SWPOPUPMODEL_BINDPOPUP_SUCCESS,
                        "Extended service binding success",
                        FotaHmiConstants.TAG + " Extended service binding success");
            } else {
                mLogUtility.info(FotaHmiLogIds.SWPOPUPMODEL_BINDPOPUP_FAILED,
                        "Extended service binding failed",
                        FotaHmiConstants.TAG + " Extended service binding failed");
            }
        } catch (SecurityException exception) {
            mLogUtility.warn(FotaHmiLogIds.SWPOPUPMODEL_BINDPOPUP_EXCEPTION,
                    "Exception " + exception.getMessage(),
                    FotaHmiConstants.TAG + exception.getMessage());
        }
        TraceLog.entryLog();
    }

    /**
     * @brief ESMServiceConnection class used to handle service connection events.
     */
    class EsmServiceConnection implements ServiceConnection {

        /**
         * @brief Method used to handle when the service has been connected.
         * @param name : Instance of Component name.
         * @param service : Instance of IBinder.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            try {
                mBindStatus = true;
                mLogUtility.info(FotaHmiLogIds.SW_SERVICE_BIND_ESM_SERVICE_ONSERVICE_CONNECTED);
                registerToExtendedServiceManager(service);
                SoftwareUpdatePopupPresenter.getInstance().setPopUpBinder(service);
                DriverDistractionPresenter.getInstance().setBinder(service);
            } catch (NullPointerException exception) {
                mLogUtility.warn(FotaHmiLogIds.SWPOPUPMODEL_SERVICECONNECTED_EXCEPTION,
                        exception.getMessage(),
                        FotaHmiConstants.TAG + " Exception: " + exception.getMessage());
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to handle when the service has been disconnected.
         * @param name : Instance of Component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            mBindStatus = false;
            mLogUtility.info(FotaHmiLogIds.SWPOPUPMODEL_SERVICEDISCONNECTED_EXCEPTION,
                    " Extended service is disconnected",
                    FotaHmiConstants.TAG + " Extended service is disconnected");
            DriverDistractionPresenter.getInstance().onServiceDisconnected();

            TraceLog.exitLog();
        }
    }
}
