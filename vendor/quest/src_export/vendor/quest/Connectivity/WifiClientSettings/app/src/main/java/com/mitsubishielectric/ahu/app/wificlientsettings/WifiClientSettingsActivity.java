/**
 * @file WifiClientSettingsActivity.java
 * @brief Wifi client settings main activity class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Binet B
 */

package com.mitsubishielectric.ahu.app.wificlientsettings;

import static com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants.CAMPAIGN_STATUS_CODE;
import static com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants.NO_TBM;
import static com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants.VEHICLE_MODEL_STATUS;
import static com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants.VEHICLE_PACKAGE_NAME;
import static com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants.WC_AP_DISABLED;
import static com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants.WC_AP_ENABLED;
import static com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants.WC_PACKAGE_EXTRA;
import static com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants.WC_STA_DISABLED;
import static com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants.WC_STA_ENABLED;
import static com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants.WIFI_CANCELED_INTENT;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ACCESS_MELCO_SERVICES;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.CMS_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_PACKAGE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_REBOOT_ACTION_INTENT;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.preference.PreferenceManager;
import android.text.TextUtils;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsAudioModeManager;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsLogIds;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsStringConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsUtilities;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata.ExternalInputKeyInterfaceServiceManager;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata.IIsmServiceListener;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata.IsmManager;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.model.WifiClientData;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.view.ICloseListener;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.view.PasswordEntryFragment;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.view.WiFiClientSettingsReceiver;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.view.WiFiDetailsFragment;
import com.mitsubishielectric.ahu.appservice.ota.common.Const;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.IWifiModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.WifiModeInfo;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Wifi client settings activity class loads the initial fragment.
 */
public class WifiClientSettingsActivity extends AppCompatActivity
        implements ICloseListener {

    /**
     * Flag used in displayApkVersion method.
     * used as a parameter for getPackageInfo() method.
     */
    private static final int PACKAGE_INFO_DEFAULT_FLAG = 0;

    /**
     * Boolean value to denote intent status.
     */
    private static boolean sOutsideTouchIntentStatus = false;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Boolean value to denote bind status.
     */
    private boolean mBindStatus = false;

    /**
     * Variable to store shared preference
     */
    private SharedPreferences mPreferences;

    /**
     * Boolean value to denote ISM bind status.
     */
    private boolean mIsmBindStatus = false;

    /**
     * String value to the package name of calling activity.
     */
    private String mCallingPackageName = null;

    /**
     * Instance of CMSServiceConnection
     */
    private Cmsserviceconnection mCmsserviceconnection = null;

    /**
     * Member variable for listening call backs from WifiMode Call.
     */
    private IWifiModeCallback mWifiModeCallback = new IWifiModeCallback.Stub() {


        @Override
        public void onApStateChanged(int status) throws RemoteException {
            mLogUtility.info(WifiClientSettingsLogIds.WC_WIFICLIENTSETTINGSACTIVITY_ONAPSTATECHANGED,
                    "onApStateChanged",
                    WifiClientSettingsHmiConstants.TAG + "onApStateChanged:" + status);
            switch (status) {
                case WC_AP_DISABLED:
                    mLogUtility.info(WifiClientSettingsLogIds.WC_WIFICLIENTSETTINGSACTIVITY_ONAPSTATECHANGED,
                            "onApStateChanged",
                            WifiClientSettingsHmiConstants.TAG
                                    + "WifiClientSettingsActivity onApStateChanged WIFI AP DISABLED");
                    break;
                case WC_AP_ENABLED:
                    mLogUtility.info(WifiClientSettingsLogIds.WC_WIFICLIENTSETTINGSACTIVITY_MODETOHOST_SUCCESSFULL);
                    break;
                default:
                    break;

            }
        }

        @Override
        public void onStaStateChanged(int status) throws RemoteException {
            mLogUtility.info(WifiClientSettingsLogIds.WC_WIFICLIENTSETTINGSACTIVITY_ONSTASTATECHANGED,
                    "onStaStateChanged",
                    WifiClientSettingsHmiConstants.TAG + "onStaStateChanged:" + status);
            switch (status) {
                case WC_STA_ENABLED:
                    mLogUtility.info(WifiClientSettingsLogIds.WC_WIFI_CLNT_STNGS_ACTVTY_ONSTASTATECHANGED_STA_ENBLD);
                    break;
                case WC_STA_DISABLED:
                    mLogUtility.info(WifiClientSettingsLogIds.WC_WIFI_CLNT_STNGS_ACTVTY_ONSTASTATECHANGED_STA_DSBLD,
                            "onStaStateChanged",
                            WifiClientSettingsHmiConstants.TAG
                                    + "WifiClientSettingsActivity onStaStateChanged WIFI DISABLED ");
                    break;
                default:
                    break;
            }
        }
    };

    /**
     * Instance of ConnectionManagementServiceManager
     */
    private ConnectionManagementServiceManager mCmsmanager = null;

    /**
     * Instance of WiFiClientSettingsReceiver.
     */
    private WiFiClientSettingsReceiver mWiFiClientSettingsReceiver;

    /**
     * Instance of IBinder.
     */
    private IBinder mEsmBinder;

    /**
     * Instance of IIsmServiceListener.
     */
    private IIsmServiceListener mIIsmServiceListener;

    /**
     * Variable contains reference of IsmManager.
     */
    private IsmManager mIsmManager = null;

    /**
     * Instance of ExternalInputKeyServiceInterfaceManager
     */
    private ExternalInputKeyInterfaceServiceManager mExternalInputKeyInterfaceServiceManager
            = ExternalInputKeyInterfaceServiceManager.getInstance();

    /**
     * Member variable for listening call backs from vehicle power service.
     */
    private IVehiclePowerServiceListener mVehiclePowerServiceListener = new IVehiclePowerServiceListener.Stub() {
        /**
         * @brief Application start
         */
        @Override
        public void onAppStart() {
            TraceLog.entryLog();
            if (mIsmManager != null) {
                mIsmManager.startTimerToUserInteraction();
            }
            try {
                VehiclePowerServiceManager.getInstance()
                        .startComplete(WifiClientSettingsHmiConstants.WIFICLIENTSETTINGS_CLASS_NAME);
                mLogUtility.info(WifiClientSettingsLogIds.WC_NOTIFY_START_COMPLETE_APP);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(WifiClientSettingsStringConstants.TAG, e);
            }
            mLogUtility.info(WifiClientSettingsLogIds.WC_VEHICLE_PWR_ONAPP_START_CALLED,
                    WifiClientSettingsHmiConstants.TAG + "onAppStart called from VPS"
                            + "UserInteraction_WifiClientSettingsActivity onAppStart reschedule");
            TraceLog.exitLog();
        }

        /**
         * @brief Application restart
         */
        @Override
        public void onAppRestart() {
            TraceLog.entryLog();
            try {
                VehiclePowerServiceManager.getInstance()
                        .restartCompleteApp(WifiClientSettingsHmiConstants.WIFICLIENTSETTINGS_CLASS_NAME);
                mLogUtility.info(WifiClientSettingsLogIds.WC_NOTIFY_RESTART_COMPLETE_APP);
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog(WifiClientSettingsHmiConstants.TAG, remoteException);
            }
            if (mIsmManager != null) {
                mIsmManager.startSubscribingToIsmSystemState();
            }
            mLogUtility.info(WifiClientSettingsLogIds.WC_VEHICLE_PWR_ONAPP_RESTART_CALLED,
                    WifiClientSettingsHmiConstants.TAG + "onAppRestart called");
            TraceLog.exitLog();
        }

        /**
         * @brief Application stop
         */
        @Override
        public void onAppStop() {
            TraceLog.entryLog();
            try {
                VehiclePowerServiceManager.getInstance()
                        .stopCompleteApp(WifiClientSettingsHmiConstants.WIFICLIENTSETTINGS_CLASS_NAME);
                mLogUtility.info(WifiClientSettingsLogIds.WC_NOTIFY_STOP_COMPLETE_APP);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(WifiClientSettingsStringConstants.TAG, e);
            }
            mLogUtility.info(WifiClientSettingsLogIds.WC_VEHICLE_PWR_ONAPP_STOP_CALLED,
                    WifiClientSettingsHmiConstants.TAG + "onAppStop called");
            commitCampaignStatusToPref();
            PasswordEntryFragment passwordEntryFragment = (PasswordEntryFragment) getSupportFragmentManager()
                    .findFragmentByTag("PasswordEntryFragment");
            if (passwordEntryFragment != null) {
                mLogUtility.info(WifiClientSettingsLogIds.WC_VEHICLE_PWR_ONAPP_NOT_NULL,
                        "onAppStop PasswordEntryFragment is not null"
                                + "onAppStop PasswordEntryFragment hideKeyboard");
                passwordEntryFragment.hideKeyboard();
            } else {
                mLogUtility.info(WifiClientSettingsLogIds.WC_VEHICLE_PWR_ONAPP_NULL,
                        "onAppStop PasswordEntryFragment is null");
            }
            finish();
            TraceLog.exitLog();
        }

        /**
         * @brief Application resume
         */
        @Override
        public void onAppResume() {
            TraceLog.entryLog();
            try {
                VehiclePowerServiceManager.getInstance()
                        .resumeCompleteApp(WifiClientSettingsHmiConstants.WIFICLIENTSETTINGS_CLASS_NAME);
                mLogUtility.info(WifiClientSettingsLogIds.WC_NOTIFY_RESUME_COMPLETE_APP);
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog(WifiClientSettingsHmiConstants.TAG, remoteException);
            }
            if (mIsmManager != null) {
                mIsmManager.startSubscribingToIsmSystemState();
            }
            mLogUtility.info(WifiClientSettingsLogIds.WC_VEHICLE_PWR_ONAPP_RESUME_CALLED,
                    WifiClientSettingsHmiConstants.TAG + "onAppResume called");
            TraceLog.exitLog();
        }
    };

    /**
     * Member variable for keeping the instance of BroadcastReceiver.
     */
    private final BroadcastReceiver mExtSrvMgnBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            mLogUtility.info(WifiClientSettingsLogIds.WC_ESM_REBOOT_BROADCAST_RECEIVER_CALLED);
            if (intent != null && intent.getExtras() != null) {
                mLogUtility.info(WifiClientSettingsLogIds.WC_ESM_REBOOT_BROADCAST_RECEIVER_INTENT_NOT_NULL);
                mEsmBinder = intent.getExtras().getBinder(ESM_SERVICE);
                if (mEsmBinder != null) {
                    mLogUtility.info(WifiClientSettingsLogIds.WC_ESM_REBOOT_BROADCAST_RECEIVER_ESM_BINDER_NOT_NULL);
                    ExtSrvManager.setBinder(mEsmBinder);
                    IBinder vehiclePowerServiceBinder = ExtSrvManager.getInstance()
                            .getService(com.mitsubishielectric.ahu.efw.lib.common.Const.VEHICLE_POWER_SERVICE);
                    if (vehiclePowerServiceBinder != null) {
                        mLogUtility.info(WifiClientSettingsLogIds.WC_VEHICLE_PWR_SRV_MNGR_NOT_NULL,
                                "vehiclePowerServiceManager not null after ESM Service binding SUCCESS");
                        try {
                            VehiclePowerServiceManager.setBinder(vehiclePowerServiceBinder);
                            VehiclePowerServiceManager.getInstance().subscribeApp(mVehiclePowerServiceListener,
                                            WifiClientSettingsHmiConstants.WIFICLIENTSETTINGS_CLASS_NAME);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog(WifiClientSettingsStringConstants.TAG, e);
                        }
                    } else {
                        mLogUtility.info(WifiClientSettingsLogIds.WC_VEHICLE_PWR_SRV_MNGR_NULL,
                                "vehiclePowerServiceManager null after ESM Service binding SUCCESS");
                    }
                    IBinder cmsManager = ExtSrvManager.getInstance().getService(CMS_SERVICE);
                    if (cmsManager != null) {
                        ConnectionManagementServiceManager.setBinder(cmsManager);
                        mLogUtility.info(WifiClientSettingsLogIds.WC_CMS_CONNECTION_SUCCESS,
                                "Cmsserviceconnection instance is not null",
                                WifiClientSettingsHmiConstants.TAG
                                        + "Cmsserviceconnection instance is not null");
                    } else {
                        mLogUtility.info(WifiClientSettingsLogIds.WC_CMS_CONNECTION_FAILED,
                                "Cmsserviceconnection instance is null",
                                WifiClientSettingsHmiConstants.TAG
                                        + "Cmsserviceconnection instance is null");
                    }
                } else {
                    mLogUtility.info(WifiClientSettingsLogIds.WC_ESM_REBOOT_BROADCAST_RECEIVER_ESM_BINDER_NULL);
                }
            } else {
                mLogUtility.info(WifiClientSettingsLogIds.WC_ESM_REBOOT_BROADCAST_RECEIVER_INTENT_NULL);
            }
            TraceLog.exitLog();
        }
    };

    /**
     * Method to return boolean value of mBindStatus
     * @return mBindStatus
     */
    public boolean getBindStatus() {
        return mBindStatus;
    }

    /**
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @brief This Overridden function is called to have the activity instantiate its user interface
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        TraceLog.entryLog();
        super.onCreate(savedInstanceState);
        getApplicationContext().enforceCallingOrSelfPermission(android
                        .Manifest.permission.READ_WIFI_CREDENTIAL,
                "WifiService");
        setContentView(R.layout.activity_main);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID);

        mPreferences = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());
        SharedPreferences.Editor editor = mPreferences.edit();
        editor.putString("ISMSTATE", "NOT_FULL");
        editor.apply();

        displayApkVersion();
        setIsmStateInPreference();
        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(this);
        boolean campaign = preferences.getBoolean(CAMPAIGN_STATUS_CODE, false);
        mLogUtility.info(WifiClientSettingsLogIds.WC_CAMPAIGN_STATUS,
                "Campaign Status in onCreate is " + campaign);

        mIIsmServiceListener = new IIsmServiceListener() {
            @Override
            public void onIsmSystemStateFull(int wificlientsettingsStatus) {
                mLogUtility.info(WifiClientSettingsLogIds.WIFICLIENTSETTINGS_ISM_SYSTEM_STATEFULL,
                        "WifiClientSettingsActivity mIIsmServiceListener onIsmSystemStateFull"
                                + wificlientsettingsStatus);
            }

            @Override
            public void onIsmServiceConnected() {
                mLogUtility.warn(WifiClientSettingsLogIds.WIFICLIENTSETTINGS_ISM_SYSTEM_CONNECTED,
                        WifiClientSettingsHmiConstants.TAG,
                        "WifiClientSettingsActivity mIIsmServiceListener onIsmServiceConnected");
            }

            @Override
            public void onIsmSystemStateChangedtoTimed(boolean status) {
                if (status) {
                    mLogUtility.warn(WifiClientSettingsLogIds.WIFICLIENTSETTINGS_ISM_SYSTEM_STATE_CHANGED,
                            "WifiClientSettingsActivity onIsmSystemStateChangedtoTimed" + status);
                    if (mIsmManager != null) {
                        mIsmManager.startTimerToUserInteraction();
                    }
                }
            }
        };


        mIsmManager = IsmManager.getInstance(mIIsmServiceListener, this);
        if (!mIsmBindStatus) {
            mIsmManager.bindService();
        } else {
            // Do Nothing
        }

        if (getIntent() != null) {
            mLogUtility.info(WifiClientSettingsLogIds.WC_CAMPAIGNSTATUS_RECEIVED_ONCREATE_NOT_NULL,
                    " getIntent is not null");
            String statusValue = getIntent().getStringExtra(CAMPAIGN_STATUS_CODE);
            mLogUtility.info(WifiClientSettingsLogIds.WC_CALLING_PACKAGE_NAME,
                    "PackageName in onCreate(): " + getCallingPackageName());
            mCallingPackageName = getIntent().getStringExtra(WC_PACKAGE_EXTRA);
            mLogUtility.info(WifiClientSettingsLogIds.WC_CALLING_PACKAGE_NAME,
                    "PackageName in onCreate() after assign: " + getCallingPackageName());
            mLogUtility.info(WifiClientSettingsLogIds.WC_CAMPAIGNSTATUS_RECEIVED_ONCREATE_CAMPAIGN_STATUS,
                    "Campaign Status:" + statusValue,
                    "Campaign Status:" + statusValue);
            if (statusValue != null) {
                if (statusValue.equals(NO_TBM)) {
                    setStatusValue(true);
                    mIsmManager.rescheduleTimerToUserInteraction();
                    mLogUtility.warn(WifiClientSettingsLogIds.WC_CAMPAIGNSTATUS_RECEIVED_ONCREATE_RSHLD,
                            "UserInteraction_WifiClientSettingsActivity onCreate reschedule");
                }
            } else {
                mLogUtility.warn(WifiClientSettingsLogIds.WC_CAMPAIGNSTATUS_RECEIVED_ONCREATE_STAT_VALUE_NULL,
                        " statusValue is null ");
            }
        } else {
            mLogUtility.warn(WifiClientSettingsLogIds.WC_CAMPAIGNSTATUS_RECEIVED_ONCREATE_GET_INTNT_NULL,
                    " getIntent is null ");
        }
        mLogUtility.info(WifiClientSettingsLogIds.WC_ACTIVITY_OUTSIDE_TOUCH_STATUS,
                "onCreate -> sOutsideTouchIntentStatus: " + sOutsideTouchIntentStatus);

        TraceLog.exitLog();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        TraceLog.entryLog();
        if (mIsmManager != null) {
            mIsmManager.rescheduleTimerToUserInteraction();
        }
        mLogUtility.info(WifiClientSettingsLogIds.WC_CAMPAIGNSTATUS_RECEIVED_ONNEWINTENT,
                "UserInteraction_WifiClientSettingsActivity onNewIntent reschedule");
        if (intent != null) {
            mLogUtility.info(WifiClientSettingsLogIds.WC_ACTIVITY_NEWINTENT_RECEIVED);
            String statusValue = intent.getStringExtra(CAMPAIGN_STATUS_CODE);
            mLogUtility.info(WifiClientSettingsLogIds.WC_CALLING_PACKAGE_NAME,
                    "PackageName in onNewIntent(): " + getCallingPackageName());
            mCallingPackageName = intent.getStringExtra(WC_PACKAGE_EXTRA);
            mLogUtility.info(WifiClientSettingsLogIds.WC_CALLING_PACKAGE_NAME,
                    "PackageName in onNewIntent() after assign: " + getCallingPackageName());
            mLogUtility.info(WifiClientSettingsLogIds.WC_CAMPAIGNSTATUS_RECEIVED_ONNEWINTENT,
                    "Campaign Status: " + statusValue,
                    "Campaign Status: " + statusValue);
            if (statusValue != null) {
                mLogUtility.info(WifiClientSettingsLogIds.WC_ACTIVITY_NEWINTENT_RECEIVED_STAT_VALUE_NOT_NULL,
                        "onNewIntent statusValue is not null ");
                if (statusValue.equals(NO_TBM)) {
                    setStatusValue(true);
                }
            } else {
                mLogUtility.info(WifiClientSettingsLogIds.WC_ACTIVITY_NEWINTENT_RECEIVED_STAT_VALUE_NULL,
                        "onNewIntent statusValue is null ");
            }
        } else {
            mLogUtility.info(WifiClientSettingsLogIds.WC_ACTIVITY_NEWINTENT_RECEIVED_INTNT_NULL,
                    "onNewIntent intent is null ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is invoked when the close button is pressed
     */
    @Override
    public void onClose() {
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WC_ACTIVITY_ONCLOSE,
                WifiClientSettingsHmiConstants.TAG + "onClose called");
        // Do Nothing till an alternative method is found
        sOutsideTouchIntentStatus = true;
        // send intent to vehicle hmi if campaign is not enabled
        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(this);
        boolean campaign = preferences.getBoolean(CAMPAIGN_STATUS_CODE, false);
        mLogUtility.info(WifiClientSettingsLogIds.WC_CAMPAIGN_STATUS,
                "Campaign Status in onClose is " + campaign);
        mLogUtility.info(WifiClientSettingsLogIds.WC_CALLING_PACKAGE_NAME,
                "PackageName in onClose(): " + getCallingPackageName());
        if (campaign) {
            mLogUtility.info(WifiClientSettingsLogIds.WC_CAMPAIGN_STATUS_RECEIVED_TRUE,
                    "Campaign Status in onClose is true",
                    "Campaign Status in onClose is true");
        } else {
            if (!TextUtils.isEmpty(getCallingPackageName()) &&
                    getCallingPackageName().contentEquals(VEHICLE_PACKAGE_NAME)) {
                Intent backIntent = getPackageManager().getLaunchIntentForPackage(
                        VEHICLE_PACKAGE_NAME);
                backIntent.putExtra(WifiClientSettingsHmiConstants.INTENT_WC_BACKBUTTON_PRESSED,
                        "WC_BACKBUTTON_PRESSED");
                if (backIntent != null) {
                    startActivity(backIntent);
                }
            }
        }
        setCallingPackageName(null);
        mLogUtility.info(WifiClientSettingsLogIds.WC_CALLING_PACKAGE_NAME,
                "PackageName in onClose() after: " + getCallingPackageName());
        finish();
        TraceLog.exitLog();
    }


    /**
     * @brief Function used to switch to host mode and update the service.
     */
    public void switchToHostMode() {
        TraceLog.entryLog();
        WifiModeInfo enableHostPermission = new WifiModeInfo(
                WifiModeInfo.FLAG_WIFI_AP | WifiModeInfo.FLAG_WIFI_STA,
                WifiModeInfo.FLAG_WIFI_AP,
                WifiModeInfo.FLAG_WIFI_AP | WifiModeInfo.FLAG_WIFI_STA,
                WifiModeInfo.FLAG_WIFI_AP);
        if (mCmsmanager != null) {
            mCmsmanager.requestSwitchWifiAdapters(enableHostPermission, mWifiModeCallback);
            mLogUtility.info(WifiClientSettingsLogIds.WC_SWITCH_TO_HOST_MODE_ON_OUTSIDE_TOUCH,
                    "requestSwitchWifiAdapters called in switchToHostMode");
        } else {
            mLogUtility.info(WifiClientSettingsLogIds.WC_SWITCH_TO_HOST_MODE_ON_ELSE,
                    "mCmsmanager null in switchToHostMode");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add wifi client Fragment to the view.
     */
    private void addBasefragment() {
        TraceLog.entryLog();
        if (mIsmManager != null) {
            mIsmManager.rescheduleTimerToUserInteraction();
        }
        mLogUtility.info(WifiClientSettingsLogIds.WC_ACTIVITY_ADDBASEFRAGMENT);
        WiFiDetailsFragment wiFiDetailsFragment = new WiFiDetailsFragment();
        wiFiDetailsFragment.setOnCloseListener(this);
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout_base_container, wiFiDetailsFragment)
                .commitAllowingStateLoss();
        TraceLog.exitLog();
    }

    /**
     * @brief This is a method reads the apk version name and writes it to Logcat.
     */
    private void displayApkVersion() {
        TraceLog.entryLog();
        try {
            PackageInfo packageInfo = this.getPackageManager().getPackageInfo(getPackageName(),
                    PACKAGE_INFO_DEFAULT_FLAG);
            if (packageInfo != null) {
                String versionName = packageInfo.versionName;
                String packageName = packageInfo.packageName;
                mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFICLIENTSETTINGACTIVITY_VERSION,
                        " Version - " + packageName + " : " + versionName,
                        WifiClientSettingsHmiConstants.TAG + " Version - " + packageName + " : " + versionName);
            } else {
                mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_WIFICLIENTSETTINGACTIVITY_FAILEDMESSAGE,
                        "Failed to read Package name and Version",
                        WifiClientSettingsHmiConstants.TAG + " Failed to read Package name and Version");
            }
        } catch (PackageManager.NameNotFoundException e) {
            TraceLog.exceptionLog(WifiClientSettingsStringConstants.TAG, e);
            mLogUtility.error(WifiClientSettingsLogIds.WCMANAGER_WIFICLIENTSETTINGACTIVITY_EXCEPTION,
                    " Exception in displayApkVersion " + e.getMessage(),
                    WifiClientSettingsHmiConstants.TAG
                            + " Exception in displayApkVersion " + e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief: Method used to reset ISM State to NOT_FULL in sharedPreference.
     */
    private void setIsmStateInPreference() {
        TraceLog.entryLog();
        String mIsmStateValue = WifiClientSettingsHmiConstants.ISM_SYSTEM_STATE_DEFAULT;
        mLogUtility.info(WifiClientSettingsLogIds.WC_ISM_SAVE_CURRENT_STATE, mIsmStateValue);
        SharedPreferences mPreferences = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());
        SharedPreferences.Editor editor = mPreferences.edit();
        editor.putString("ISMSTATE", mIsmStateValue);
        editor.apply();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to bind popup service.
     */
    private void bindCmsService() {
        TraceLog.entryLog();
        try {
            Intent intentExtService = new Intent(ESM_PACKAGE);
            intentExtService.setClassName(ESM_PACKAGE, ESM_SERVICE);
            if (bindService(intentExtService, mCmsserviceconnection, Context.BIND_AUTO_CREATE)) {
                mBindStatus = true;
                mLogUtility.info(WifiClientSettingsLogIds.WC_CMS_BIND_CMS_SERVICE,
                        "bindCmsservice BIND_AUTO_CREATE",
                        WifiClientSettingsHmiConstants.TAG
                                + "bindCmsservice BIND_AUTO_CREATE");
                mExternalInputKeyInterfaceServiceManager.onExtServiceConnected(getApplicationContext());
            } else {
                //Do Nothing
            }
        } catch (SecurityException exception) {
            TraceLog.exceptionLog(WifiClientSettingsStringConstants.TAG, exception);
            mLogUtility.error(WifiClientSettingsLogIds.WC_CMS_BIND_CMS_SERVICE_EXCEPTION,
                    " SecurityException in bindCmsservice " + exception.getMessage(),
                    WifiClientSettingsHmiConstants.TAG
                            + " Exception in bindCmsservice " + exception.getMessage());
        }
        TraceLog.entryLog();
    }

    /**
     * @brief Cmsserviceconnection class used to handle service connection events.
     */
    class Cmsserviceconnection implements ServiceConnection {

        /**
         * @param name    : Instance of Component name.
         * @param service : Instance of IBinder.
         * @brief Method used to handle when the service has been connected.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            mLogUtility.info(WifiClientSettingsLogIds.WC_ESM_SRV_CONNECTED);
            try {
                ExtSrvManager.setBinder(service);
                //Binding to ExternalKeyInputService
                IBinder externalKeyInputServiceBinder = ExtSrvManager.getInstance()
                        .getService(com.mitsubishielectric.ahu.efw.lib.common.Const.EXTERNAL_INPUT_KEY_SERVICE);
                if (externalKeyInputServiceBinder != null) {
                    mLogUtility.info(WifiClientSettingsLogIds.WC_EXTERNAL_KEY_SERVICE_BINDER_NOT_NULL);
                    ExternalInputKeyManager.setBinder(externalKeyInputServiceBinder);

                } else {
                    mLogUtility.warn(WifiClientSettingsLogIds.WC_EXTERNAL_KEY_SERVICE_BINDER_NULL);
                }
                //Binding to VehicleConfigReaderService
                if (getVehicleValue().equals("")) {
                    IBinder vehicleConfigReaderService = ExtSrvManager.getInstance().getService(
                            WifiClientSettingsHmiConstants.VEHICLE_CONFIG_READER_SERVICE);
                    if (vehicleConfigReaderService != null) {
                        VehicleConfigManager.setReaderBinder(vehicleConfigReaderService);
                        WifiClientData.setVehicleModel(WifiClientSettingsUtilities.getVehicleModel());
                        setVehicleValue(WifiClientData.getVehicleModel());
                        mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                                " vehicleConfigReaderService != null",
                                WifiClientSettingsHmiConstants.TAG + "vehicleConfigReaderService != null");
                    }
                    WifiClientSettingsAudioModeManager.getInstance().init();

                } else {
                    mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                            " getVehicleValue() not empty",
                            WifiClientSettingsHmiConstants.TAG + " getVehicleValue() not empty");
                }

                IBinder vehiclePowerServiceBinder
                        = ExtSrvManager.getInstance()
                        .getService(com.mitsubishielectric.ahu.efw.lib.common.Const.VEHICLE_POWER_SERVICE);
                if (vehiclePowerServiceBinder != null) {
                    mLogUtility.info(WifiClientSettingsLogIds.WC_VEHICLE_PWR_SRV_MNGR_NOT_NULL,
                            "vehiclePowerServiceManager not null after ESM Service binding SUCCESS");
                    try {
                        VehiclePowerServiceManager.setBinder(vehiclePowerServiceBinder);
                        VehiclePowerServiceManager.getInstance().subscribeApp(mVehiclePowerServiceListener,
                                        WifiClientSettingsHmiConstants.WIFICLIENTSETTINGS_CLASS_NAME);
                    } catch (RemoteException e) {
                        TraceLog.exceptionLog(WifiClientSettingsStringConstants.TAG, e);
                    }
                } else {
                    mLogUtility.info(WifiClientSettingsLogIds.WC_VEHICLE_PWR_SRV_MNGR_NULL,
                            "vehiclePowerServiceManager null after ESM Service binding SUCCESS");
                }

                IBinder cmsManager = ExtSrvManager.getInstance().getService(CMS_SERVICE);
                if (cmsManager != null) {
                    ConnectionManagementServiceManager.setBinder(cmsManager);
                    mLogUtility.info(WifiClientSettingsLogIds.WC_CMS_CONNECTION_SUCCESS,
                            "Cmsserviceconnection Bind Success",
                            WifiClientSettingsHmiConstants.TAG
                                    + "Cmsserviceconnection onServiceConnected Bind Success");
                } else {
                    mLogUtility.info(WifiClientSettingsLogIds.WC_CMS_CONNECTION_FAILED,
                            "Cmsserviceconnection Bind Failed",
                            WifiClientSettingsHmiConstants.TAG
                                    + "Cmsserviceconnection onServiceConnected Bind Failed");
                }
                addBasefragment();
            } catch (NullPointerException exception) {
                TraceLog.exceptionLog(WifiClientSettingsStringConstants.TAG, exception);
                mLogUtility.error(WifiClientSettingsLogIds.WC_CMS_CONNECTION_SERVICE_CONNECTED_EXCEPTION,
                        " Exception in onServiceConnected " + exception.getMessage(),
                        WifiClientSettingsHmiConstants.TAG
                                + " Exception in onServiceConnected " + exception.getMessage());
            }
            TraceLog.exitLog();
        }

        /**
         * @param name : Instance of Component name.
         * @brief Method used to handle when the service has been disconnected.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            mBindStatus = false;
            mLogUtility.info(WifiClientSettingsLogIds.WC_CMS_CONNECTION_FAILED,
                    "CmsServiceConnection onServiceDisconnected");
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Register to CMS again due to process killing
     */
    private void registerToCms() {
        TraceLog.entryLog();
        ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
        if (extSrvManager != null) {
            IBinder cmsBinder = extSrvManager.getService(CMS_SERVICE);
            if (cmsBinder != null) {
                ConnectionManagementServiceManager.setBinder(cmsBinder);
                mCmsmanager = ConnectionManagementServiceManager.getInstance();
                if (mCmsmanager != null) {
                    mCmsmanager.registerService(
                            Constants.InteractionServiceIdentificator.DEVICE_MANAGER,
                            cmsBinder);
                    mLogUtility.info(WifiClientSettingsLogIds.WC_CMS_CONNECTION_FAILED,
                            "Cms registerToCms",
                            WifiClientSettingsHmiConstants.TAG + "Cmsserviceconnection registerToCms");
                } else {
                    mLogUtility.info(WifiClientSettingsLogIds.WC_CMS_MANAGER_NULL,
                            "mCmsmanager : null",
                            WifiClientSettingsHmiConstants.TAG + "mCmsmanager is null");
                }
            } else {
                mLogUtility.info(WifiClientSettingsLogIds.WC_CMS_BINDER_NULL,
                        "mCmsmanager : null",
                        WifiClientSettingsHmiConstants.TAG + "cmsBinder is null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Registers WiFi Exit Broadcast Receiver intent filters.
     */
    private void registerWifiExitFilters() {
        TraceLog.entryLog();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(Const.ACTION_OTA_UPDATE_HAS_INTERRUPTED);
        intentFilter.addAction(WifiClientSettingsHmiConstants.WIFI_CLIENT_EXIT_INTENT);
        intentFilter.addCategory(Const.CATEGORY_WIFI_UPDATE);
        registerReceiver(mWiFiClientSettingsReceiver, intentFilter);
        mLogUtility.info(WifiClientSettingsLogIds.WC_EXIT_FILTER_REGISTERED,
                "registered WifiExitFilters",
                WifiClientSettingsHmiConstants.TAG
                        + "registered WifiExitFilters");
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to unregister CMSServiceConnection
     */
    public void unregisterCmsServiceConnection() {
        if (mBindStatus) {
            try {
                unbindService(mCmsserviceconnection);
                mBindStatus = false;
            } catch (SecurityException | IllegalArgumentException e) {
                mLogUtility.error(WifiClientSettingsLogIds.WC_UNREGISTER_CMS_SERVICE_EXCEPTION,
                        "Exception " + e.getMessage());
            }
        } else {
            mLogUtility.info(WifiClientSettingsLogIds.WC_UNBIND_CMS_SERVICE_UNSUCCESSFUL,
                    " mBindStatus is false, unbindService unsuccessful");
        }
    }

    /**
     * @brief Function used to unregister WiFiClientSettingsReceiver
     */
    public void unregisterWifiExitReceivers() {
        TraceLog.entryLog();
        if (mWiFiClientSettingsReceiver != null) {
            unregisterReceiver(mWiFiClientSettingsReceiver);
            mWiFiClientSettingsReceiver = null;
            mLogUtility.info(WifiClientSettingsLogIds.WC_EXIT_FILTER_UNREGISTERED,
                    "unregistered WifiExitFilters",
                    WifiClientSettingsHmiConstants.TAG + "unregistered WifiExitFilters");
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Activity method onDestroy
     */
    @Override
    public void onDestroy() {
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WC_ON_DESTROY_CALLED, "onDestroy");
        setStatusValue(false);
        if (mIsmManager != null) {
            mIsmManager.clearInstance();
            mIsmManager = null;
        }
        super.onDestroy();
        TraceLog.exitLog();
    }

    /**
     * @param status : Instance of status
     * @brief Function used to save status code for exit condition
     */
    private void setStatusValue(boolean status) {
        mLogUtility.info(WifiClientSettingsLogIds.WC_SET_CAMPAIGN_STATUS,
                "setCampaignStatusValue: " + status);
        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(this);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putBoolean(CAMPAIGN_STATUS_CODE, status);
        editor.apply();
    }

    /**
     * @brief Activity method onPause
     */
    @Override
    public void onPause() {
        super.onPause();
        mLogUtility.info(WifiClientSettingsLogIds.WC_ACTIVITY_ONPAUSE,
                WifiClientSettingsHmiConstants.TAG + "onPause called");
        TraceLog.exitLog();
    }

    @Override
    public void onStop() {
        TraceLog.entryLog();
        super.onStop();
        mLogUtility.info(WifiClientSettingsLogIds.WC_ACTIVITY_ON_STOP);
        mLogUtility.info(WifiClientSettingsLogIds.WC_CAMPAIGNSTATUS_RECEIVED_ON_ONSTOP,
                "value of sOutsideTouchIntentStatus: " + sOutsideTouchIntentStatus,
                "value of sOutsideTouchIntentStatus: " + sOutsideTouchIntentStatus);
        if (mIsmManager != null) {
            mIsmManager.cancelTimerToUserInteraction();
        }
        mLogUtility.info(WifiClientSettingsLogIds.WC_ACTIVITY_OUTSIDE_TOUCH_STATUS,
                "onStop -> sOutsideTouchIntentStatus: " + sOutsideTouchIntentStatus);

        if (!sOutsideTouchIntentStatus) {
            SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(this);
            boolean campaign = preferences.getBoolean(CAMPAIGN_STATUS_CODE, false);
            mLogUtility.info(WifiClientSettingsLogIds.WC_CAMPAIGNSTATUS_RECEIVED_ONSTOP,
                    "Campaign Status OnStop" + campaign);
            if (campaign) {
                mLogUtility.info(WifiClientSettingsLogIds.WC_CAMPAIGN_STATUS_RECEIVED_TRUE,
                        "Campaign Status OnStop true");
            } else {
                switchToHostMode();
                mWifiModeCallback = null;
            }
            commitCampaignStatusToPref();
            Intent cancelIntent = new Intent();
            cancelIntent.setAction(WIFI_CANCELED_INTENT);
            cancelIntent.addCategory(Const.CATEGORY_WIFI_UPDATE);
            sendBroadcast(cancelIntent);
            mLogUtility.info(WifiClientSettingsLogIds.WC_CANCELED_ON_OUTSIDE_TOUCH,
                    "WifiClient Cancel ",
                    WifiClientSettingsHmiConstants.TAG + " Cancel on Outsidetouch");
        } else {
            mLogUtility.info(WifiClientSettingsLogIds.WC_ACTIVITY_OUTSIDE_TOUCH_TRUE);
            sOutsideTouchIntentStatus = false;
        }
        setCallingPackageName(null);
        mLogUtility.info(WifiClientSettingsLogIds.WC_CALLING_PACKAGE_NAME,
                "PackageName in onStop() after: " + getCallingPackageName());
        unregisterCmsServiceConnection();
        unregisterWifiExitReceivers();
        unregisterReceiver(mExtSrvMgnBroadcastReceiver);
        TraceLog.exitLog();
    }

    /**
     * Method used to commit campaign status to preference
     */
    private void commitCampaignStatusToPref() {
        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(this);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putBoolean(CAMPAIGN_STATUS_CODE, false);
        if (editor.commit()) {
            mLogUtility.info(WifiClientSettingsLogIds.WC_COMMIT_CAMPAIGN_STATUS_IN_PREF,
                    "Campaign Status commit as false is successful");
        } else {
            mLogUtility.info(WifiClientSettingsLogIds.WC_COMMIT_CAMPAIGN_STATUS_IN_PREF,
                    "Campaign Status commit as false got failed");
        }
    }

    /**
     * @brief Activity method onResume
     */
    @Override
    protected void onResume() {
        super.onResume();
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WC_ACTIVITY_OUTSIDE_TOUCH_STATUS,
                "onResume -> sOutsideTouchIntentStatus: " + sOutsideTouchIntentStatus);
        TraceLog.exitLog();
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (mIsmManager != null) {
            mIsmManager.startTimerToUserInteraction();
        }
        mLogUtility.info(WifiClientSettingsLogIds.WC_ON_START_CALLED, "onStart");
        mLogUtility.info(WifiClientSettingsLogIds.WC_ACTIVITY_OUTSIDE_TOUCH_STATUS,
                "onStart -> sOutsideTouchIntentStatus: " + sOutsideTouchIntentStatus);

        mWiFiClientSettingsReceiver = new WiFiClientSettingsReceiver(this);
        registerWifiExitFilters();
        mCmsmanager = ConnectionManagementServiceManager.getInstance();
        mCmsserviceconnection = new Cmsserviceconnection();
        if (!mBindStatus) {
            bindCmsService();
        } else {
            registerToCms();
        }
        // Broadcast receiver for triggering reboot of ExtService.
        IntentFilter intentFilterExt = new IntentFilter(ESM_REBOOT_ACTION_INTENT);
        registerReceiver(mExtSrvMgnBroadcastReceiver, intentFilterExt, ACCESS_MELCO_SERVICES, null);
    }

    /**
     * @param model : VehicleValue
     * @brief Function used to save setVehicleValue
     */
    public void setVehicleValue(String model) {
        SharedPreferences preferences = getSharedPreferences("VMSharedPref", MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(VEHICLE_MODEL_STATUS, model);
        editor.apply();
        mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                "setVehicleValue" + model,
                WifiClientSettingsHmiConstants.TAG + "setVehicleValue" + model);
    }

    /**
     * @brief Function used to save getVehicleValue
     */
    public String getVehicleValue() {
        SharedPreferences preferences = getSharedPreferences("VMSharedPref", MODE_PRIVATE);
        String vehicleModel = preferences.getString(VEHICLE_MODEL_STATUS, "");
        if (!vehicleModel.equals("")) {
            WifiClientData.setVehicleModel(vehicleModel);
        }
        mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                "getVehicleValue" + vehicleModel,
                WifiClientSettingsHmiConstants.TAG + "getVehicleValue" + vehicleModel);
        return vehicleModel;
    }

    /**
     * @brief Function used to get calling package name.
     * @return String: value of mCallingPackageName
     */
    public String getCallingPackageName() {
        return mCallingPackageName;
    }

    /**
     * @brief Function used to set calling package name.
     * @param packageName: String value of package name.
     */
    public void setCallingPackageName(String packageName) {
        TraceLog.entryLog();
        mCallingPackageName = packageName;
        TraceLog.exitLog();
    }
}
