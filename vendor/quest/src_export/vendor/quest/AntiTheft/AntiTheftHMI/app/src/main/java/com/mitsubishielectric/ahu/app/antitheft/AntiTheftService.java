/**
 * @file      AntiTheftService.java
 * @brief     Service class of AntiTheft HMI.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praveen Dewangan & Kavya B
 */

package com.mitsubishielectric.ahu.app.antitheft;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.app.ActivityManager;
import android.app.IActivityManager;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.antitheft.common.AntiTheftLogIds;
import com.mitsubishielectric.ahu.app.antitheft.common.constant.AntiTheftConstants;
import com.mitsubishielectric.ahu.app.antitheft.data.config.IVehicleCfgManager;
import com.mitsubishielectric.ahu.app.antitheft.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.app.antitheft.data.cpucom.AntiTheftCpuComManager;
import com.mitsubishielectric.ahu.app.antitheft.data.cpucom.AntiTheftManager;
import com.mitsubishielectric.ahu.app.antitheft.data.hmisupport.HmiSupportManager;
import com.mitsubishielectric.ahu.app.antitheft.data.hmisupport.IHmiSupportManager;
import com.mitsubishielectric.ahu.app.antitheft.data.popup.PopupControlManager;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Service class of AntiTheft HMI.
 *        AntiTheftService contains functionality to check the AntiTheft authenticity.
 */
public class AntiTheftService extends Service {

    /**
     * Constant for Class log tag.
     */
    private static final String LOG_TAG = "AntiTheftService";

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLogerInstance;

    /**
     * Variable contains reference of AntiTheftBinder.
     */
    private IBinder mBinder;

    /**
     * Variable contains reference of AntiTheftManager
     */
    private AntiTheftManager mAntiTheftManager = null;

    /**
     * Variable contains reference of VehicleCfgManager
     */
    private IVehicleCfgManager mVehicleCfgManager = null;

    /**
     * Variable contains reference of AntiTheftCpuComManager
     */
    private AntiTheftCpuComManager mAntiTheftCpuComManager = null;

    /**
     * Variable contains reference of ExtSrvManager.
     */
    private ExtSrvManager mExtSrvManager = null;

    /**
     * Variable contains reference of Popup.
     */
    private PopupControlManager mPopupControlManager = null;

    /**
     * Variable contains reference of IActivityManager.
     */
    private IActivityManager mIActivityManager = null;

    /**
     * @brief BroadcastReceiver to listen framework service reboot.
     */
    private final BroadcastReceiver mFwRebootBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            Bundle bundle;
            if (intent.hasExtra(Const.CPU_COM_SERVICE)) {
                bundle = intent.getExtras();
                if (bundle.getBinder(Const.CPU_COM_SERVICE) != null) {
                    IBinder binder = bundle.getBinder(Const.CPU_COM_SERVICE);
                    initiateCpuComService(binder);
                }
            }

            if (intent.hasExtra(Const.VEHICLE_CONFIG_READER_SERVICE)) {
                bundle = intent.getExtras();
                if (bundle.getBinder(Const.VEHICLE_CONFIG_READER_SERVICE) != null) {
                    IBinder readerbinder = bundle.getBinder(Const.VEHICLE_CONFIG_READER_SERVICE);
                    initiateVehicleConfigReaderService(readerbinder);
                }
            }
            if (intent.hasExtra(Const.VEHICLE_CONFIG_WRITER_SERVICE)) {
                bundle = intent.getExtras();
                if (bundle.getBinder(Const.VEHICLE_CONFIG_WRITER_SERVICE) != null) {
                    IBinder writerbinder = bundle.getBinder(Const.VEHICLE_CONFIG_WRITER_SERVICE);
                    initiateVehicleConfigWriterService(writerbinder);
                }
            }
            if (intent.hasExtra(Const.POPUP_SERVICE)) {
                bundle = intent.getExtras();
                if (bundle.getBinder(Const.POPUP_SERVICE) != null) {
                    IBinder popupbinder = bundle.getBinder(Const.POPUP_SERVICE);
                    initiatePopupService(popupbinder);
                }
            }
            TraceLog.exitLog();
        }
    };

    private ServiceConnection mSyncConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            entryLog();
            if (service != null) {
                mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_SERVICE_EXTSRVMNGSERVICE_CONNECTED,
                        "ExtSrvMngService Connected");
                ExtSrvManager.setBinder(service);

                if (mExtSrvManager == null) {
                    String componentName = "component name" + name;
                    mLogerInstance.info(AntiTheftLogIds.ANTITHEFT_SERVICE_COMPONENTNAME,
                            componentName);
                    initiateExtendedService(service);
                    mExtSrvManager = ExtSrvManager.getInstance();
                    IBinder cpuComServiceBinder = mExtSrvManager.getService(Const.CPU_COM_SERVICE);
                    initiateCpuComService(cpuComServiceBinder);

                    IBinder vehicleConfigReaderBinder = mExtSrvManager.getService(Const
                            .VEHICLE_CONFIG_READER_SERVICE);
                    initiateVehicleConfigReaderService(vehicleConfigReaderBinder);
                    IBinder vehicleConfigWriterBinder = mExtSrvManager.getService(Const
                            .VEHICLE_CONFIG_WRITER_SERVICE);
                    initiateVehicleConfigWriterService(vehicleConfigWriterBinder);

                    IBinder popupServiceBinder = mExtSrvManager.getService(Const.POPUP_SERVICE);
                    initiatePopupService(popupServiceBinder);
                } else {
                    mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_SERVICE_CPUCOMSERVICE_FAILED,
                            "Invalid Extended Service binder received");
                }

            } else {
                mLogerInstance.info(AntiTheftLogIds.ANTITHEFT_SERVICE_BINDER_RECEIVED,
                        "Invalid Extended Service binder received");
            }
            exitLog();
        }

        /**
         * @brief Method invokes when service gets disconnected
         * @param name : name of the component called
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            entryLog();
            mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_SERVICE_EXTSRVMNGSERVICE_DISCONNECTED,
                    "ExtSrvMngService Disconnected");
            mExtSrvManager = null;
            exitLog();
        }
    };

    /**
     * @brief Implementation of android.app.ITaskStackListener to listen task stack changes from
     *        ActivityManagerService.
     */
    private android.app.TaskStackListener mTaskStackListener = new android.app.TaskStackListener() {

        @Override
        public void onTaskStackChanged() throws RemoteException {
            mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_SERVICE_ONSTACKCHANGE,
                    "onTaskStackChanged() is called");
            List<ActivityManager.StackInfo> mAllStackInfo = mIActivityManager.getAllStackInfos();
            String mPackageName = mAllStackInfo.get(AntiTheftConstants.RUNNING_TASK_BASE_INDEX)
                    .topActivity.getPackageName();

            checkActivityStackChange(mPackageName);
        }

    };

    /**
     * @brief Invokes when service is binded.
     * @return IBinder : object of Ibinder class
     */
    @Override
    public IBinder onBind(Intent intent) {
        mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_SERVICE_ONBIND,
                "in onBind");
        if (mBinder == null) {
            mBinder = new AntiTheftBinder();
        }
        return mBinder;
    }

    /**
     * @brief Invokes when service is unbinded.
     * @return boolean : returns true on Unbind
     */
    @Override
    public boolean onUnbind(Intent intent) {
        mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_SERVICE_ONUNBIND, "in onUnbind");
        return true;
    }

    /**
     * @brief Method to initiate Extended service.
     * @param service IBinder service
     */
    private void initiateExtendedService(IBinder service) {
        ExtSrvManager.setBinder(service);
        mLogerInstance.info(AntiTheftLogIds.ANTITHEFT_SERVICE_EXTSRVMNGSERVICE_CONNECTED);
    }

    /**
     * @brief Method to initiate VehicleConfig Reader service.
     * @param vehicleConfigReaderBinder IBinder service
     */
    private void initiateVehicleConfigReaderService(IBinder vehicleConfigReaderBinder) {
        mVehicleCfgManager.setVehicleConfigReaderBinder(vehicleConfigReaderBinder);
        String vehicleConfigBinder = "vehicleConfigReader" + vehicleConfigReaderBinder;
        mLogerInstance.info(AntiTheftLogIds.ANTITHEFT_SERVICE_VEHICLECONFIG_READER_BINDER, vehicleConfigBinder);
    }

    /**
     * @brief Method to initiate VehicleConfig Writer service.
     * @param vehicleConfigWriterBinder IBinder service
     */
    private void initiateVehicleConfigWriterService(IBinder vehicleConfigWriterBinder) {
        mVehicleCfgManager.setVehicleConfigWriterBinder(vehicleConfigWriterBinder);
        String vehicleConfigBinder = "vehicleConfigWriter" + vehicleConfigWriterBinder;
        mLogerInstance.info(AntiTheftLogIds.ANTITHEFT_SERVICE_VEHICLECONFIG_WRITER_BINDER, vehicleConfigBinder);
    }

    /**
     * @brief Method to initiate CpuCom service.
     * @param cpuComServiceBinder IBinder service
     */
    private void initiateCpuComService(IBinder cpuComServiceBinder) {
        mAntiTheftCpuComManager.setCpuComBinder(cpuComServiceBinder);
        mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_SERVICE_CPU_COM_SERVICE_BINDER,
                "CpuComService connected Binder:" + cpuComServiceBinder);
    }

    /**
     * @brief Method to initiate Popup service.
     * @param popupServiceBinder IBinder service
     */
    private void initiatePopupService(IBinder popupServiceBinder) {
        mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_SERVICE_POPUPSERVICEBINDER,
                "popupServiceBinder Binder");
        mPopupControlManager.setPopupBinder(popupServiceBinder);
    }

    /**
     *@brief Invokes when service is created.
     */
    @Override
    public void onCreate() {
        entryLog();
        super.onCreate();
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ANTI_THEFT_HMI_ID);

        //Register intent to listen broadcast of framework service reboot
        IntentFilter intent = new IntentFilter(Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT);
        registerReceiver(mFwRebootBroadcastReceiver, intent, Const.ACCESS_MELCO_SERVICES, null);

        mAntiTheftManager = AntiTheftManager.getInstance();
        mVehicleCfgManager = VehicleCfgManager.getInstance();
        mAntiTheftCpuComManager = AntiTheftCpuComManager.getInstance();
        mPopupControlManager = PopupControlManager.getInstance();
        mAntiTheftManager.setContext(getApplicationContext());
        IHmiSupportManager hmiSupportManager = HmiSupportManager.getInstance();
        hmiSupportManager.setContext(getApplicationContext());

        mIActivityManager = ActivityManager.getService();
        try {
            mIActivityManager.registerTaskStackListener(mTaskStackListener);
        } catch (RemoteException e) {
            mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_ANTITHEFTSERVICE_ONCREATE,
                    "registerTaskStackListener FAILED : RemoteException");
        }

        mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_ANTITHEFTSERVICE_ONCREATE,
                "AntiTheftService is created");
        bindExtendedService();
        mAntiTheftManager.startIsmService();
        exitLog();

    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        entryLog();
        exitLog();
        mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_SERVICE_ON_START_CMD,
                "AntiTheftService onStartCommand is called");
        if (intent != null && intent.getExtras() != null) {
            boolean isAntiTheftModeStartInitiated = intent.getExtras()
                    .getBoolean(AntiTheftConstants.ANTI_THEFT_MODE_CALLED_KEY, false);
            startAntiTheftModeInitiated(isAntiTheftModeStartInitiated);
        }
        return super.onStartCommand(intent, flags, startId);
    }

    @Override
    public void onDestroy() {
        entryLog();
        super.onDestroy();
        mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_ANTITHEFTSERVICE_ONDESTROY,
                "AntiTheftService is destroyed");
        mAntiTheftManager.stopIsmService();
        unregisterReceiver(mFwRebootBroadcastReceiver);
        mLogerInstance.terminate();
        exitLog();
    }

    /**
     * @brief  Method to bind ExtSrvMngService.
     */
    private void bindExtendedService() {
        entryLog();
        if (mExtSrvManager == null) {
            Intent extSrvMngIntent = new Intent();
            extSrvMngIntent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
            extSrvMngIntent.putExtra(AntiTheftConstants.ANTITHEFT_BINDER_TYPE,
                    AntiTheftConstants.DEFAULT_BUNDLE_INT_VALUE);

            if (getApplicationContext().bindService(extSrvMngIntent, mSyncConnection, Context
                    .BIND_AUTO_CREATE)) {
                mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_SERVICE_BINDING_SUCCESSFUL,
                        "Extended Service binding successful");
            } else {
                mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_SERVICE_BINDING_FAILED,
                         "Extended Service binding failed");
            }
        } else {
            mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_SERVICE_MEXTSRVMANAGER_ALREADY_INITIALIZED,
                    "bindExtendedService mExtSrvManager already initialized");
        }
        exitLog();
    }

    /**
     * @brief Method to check if entered anti-theft code is correct or not.
     * @param id : result id passed
     * @param enteredCode : entered antitheft code
     */
    public void checkEnteredCode(int id, String enteredCode) {
        entryLog();
        final int asciiDifference = 48;
        int [] ints = new int[4];
        if (enteredCode != null) {
            for (int i = 0; i < enteredCode.length(); i++) {
                ints[i] = Integer.valueOf(enteredCode.charAt(i)) - asciiDifference;
            }
            mAntiTheftManager.setManualInput(ints, id);
            mAntiTheftManager.startTimer();
        } else {
            mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_SERVICE_ENTERED_ANTITHEFT_CODE_IS_NULL,
                    "Entered anti theft code is null");
        }
        exitLog();
    }

    /**
     * @brief AntiTheftBinder Class for binding the AntiTheftService to Activity.
     */
    public class AntiTheftBinder extends Binder {

        /**
         * @brief Method to get the binder instance
         * @return AntitheftService : Object of AntitheftService
         */
        public AntiTheftService getService() {
            return AntiTheftService.this;
        }
    }

    /**
     * @brief Method to check if any blocked app is displaying when anti-theft state is ON
     */
    public void checkActivityStackChange(String mPackageName) {
        if (mPackageName != null && mAntiTheftManager != null
                && mAntiTheftManager.getSmsState() == EISState.AntiTheft) {
            mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_SERVICE_STACKCHANGE_TOP_ACTIVITY_NAME,
                    "Top Activity Name : " + mPackageName);

            if (mPackageName.equalsIgnoreCase(AntiTheftConstants.ANTITHEFT_PACKAGE_NAME)) {
                mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_SERVICE_STACKCHANGE_TOP_ACTIVITY_NAME,
                        "Inside if Top Activity is AntiTheft itself: " + mPackageName);
            } else if (mPackageName.equalsIgnoreCase(AntiTheftConstants.VEHICLE_PACKAGE_NAME)
                    || mPackageName.equalsIgnoreCase(AntiTheftConstants.CLIMATE_PACKAGE_NAME)
                    || mPackageName.equalsIgnoreCase(AntiTheftConstants.APP_DRAWER_PACKAGE_NAME)
                    || mPackageName.equalsIgnoreCase(AntiTheftConstants.NORMAL_RVC_PACKAGE_NAME)
                    || mPackageName.equalsIgnoreCase(AntiTheftConstants.BEV_PAGES_PACKAGE_NAME)
                    || mPackageName.equalsIgnoreCase(AntiTheftConstants.HYBRID_PAGES_PACKAGE_NAME)) {

                mAntiTheftManager.cancelRestrictedPopup();
                mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_SERVICE_STACKCHANGE_TOP_ACTIVITY_NAME,
                        "Inside else if Top Activity Name is allowed App: " + mPackageName);
            } else {
                mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_SERVICE_STACKCHANGE_TOP_ACTIVITY_NAME,
                        "Inside else Top Activity Name blocked App: " + mPackageName);
                startAntiTheftInitiated();
            }
        } else {
            mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_SERVICE_CHECKSTACKCHANGE_STATE_OFF,
                    "AntiTheft State is OFF or package name is null : " + mPackageName);
        }
    }

    /**
     * @brief Method to start antitheft if already not started.
     */
    private void startAntiTheftInitiated() {
        entryLog();
        if ((PopupControlManager.getInstance().getReceiptNumber()
                == AntiTheftConstants.INVALID_RECEIPT_NUMBER)
                && !(mAntiTheftManager.isProceesingVcpuCommand())) {
            mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_SERVICE_STACKCHANGE_TOP_ACTIVITY_NAME,
                    "Inside if no popup and no command is processing"
                            + " and calling setAntiTheft()");
            mAntiTheftManager.setAntiTheft();
        }
        mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_SERVICE_START_ANTITHEFT_INITIATED,
                "startAntiTheftInitiated popup receipt : "
                        + PopupControlManager.getInstance().getReceiptNumber()
                        + mAntiTheftManager.isProceesingVcpuCommand());
        exitLog();
    }

    /**
     * @brief Method when any App service initiated start service.
     * @param isAntiTheftModeStartInitiated boolean value if AntiTheft is initiated.
     */
    private void startAntiTheftModeInitiated(boolean isAntiTheftModeStartInitiated) {
        entryLog();
        mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_SERVICE_START_ANTITHEFT_INITIATED,
                "startAntiTheftModeInitiated :" + isAntiTheftModeStartInitiated);
        if (isAntiTheftModeStartInitiated) {
            startAntiTheftInitiated();
        }
        exitLog();
    }
}

