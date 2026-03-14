/**
 * @file       TBMFotaService.java
 * @brief      TBMFotaService contains functionality to check the TBM update
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Nidheesh S.V
 */

package com.mitsubishielectric.ahu.appservice.tbmfotaservice;

import static com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.TbmFotaServiceConstants.DEFAULT_BUNDLE_INT_VALUE;
import static com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.TbmFotaServiceConstants.TBM_UPDATE_AVAIL;
import static com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.TbmFotaServiceConstants.TBM_UPDATE_FORCED;
import static com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.TbmFotaServiceConstants.TBM_UPDATE_SILENT;
import static com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.TbmFotaServiceConstants.TBM_UPDATE_START;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;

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
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaUpdateStatus;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.arbiter.ERequestApproverState;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.arbiter.ITbmUpdateStatusChangeListener;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.arbiter.TbmFotaArbiterManager;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.TbmFotaServiceConstants;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.TbmFotaServiceLogId;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.cpucom.ITbmFotaCpuComManager;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.cpucom.ITbmFotaCpuComServiceListener;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.cpucom.TbmFotaCpuComManager;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.data.config.IVehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.ism.IIsmServiceListener;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.ism.IsmManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.lib.tbmfotaserviceinterface.ITbmFotaActualUpdateStsCallback;
import com.mitsubishielectric.ahu.lib.tbmfotaserviceinterface.ITbmFotaActualUpdateStsManager;
import com.mitsubishielectric.ahu.lib.tbmfotaserviceinterface.TbmFotaActualUpdateSts;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;


/**
 * @brief TBMFotaService.java:
 *        TBMFotaService contains functionality to update HMI Via TBM.
 */

public class TBMFotaService extends Service implements ITbmFotaCpuComServiceListener, ITbmFotaCpuComManager,
        IIsmServiceListener, ITbmUpdateStatusChangeListener {

    /**
     * Variable contains class name
     */
    private static String sTAG = TBMFotaService.class.getSimpleName();

    /**
     * Variable contains reference of TbmFotaCpuComManager
     */
    private ITbmFotaCpuComManager mFotaCpuComManager = null;

    /**
     * Variable contains reference of ExtSrvManager.
     */
    private ExtSrvManager mExtSrvManager = null;

    /**
     * Variable to hold the instance of TbmFotaUpdateActionReceiver.
     */
    private TbmFotaUpdateActionReceiver mTbmFotaUpdateActionReceiver;

    /**
     * Variable contains reference of TbmFotaArbiterManager.
     */
    private TbmFotaArbiterManager mTbmFotaArbiterManager = null;

    /**
     * Variable contains reference of IsmManager.
     */
    private IsmManager mIsmManager = null;

    /**
     *  Member variable to store {@link VehiclePowerManager} object
     */
    private VehiclePowerManager mVehiclePowerManager;

    /**
     * Variable contains reference of VehicleCfgManager
     */
    private IVehicleCfgManager mVehicleCfgManager = null;

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.FOTA_TBM_SRV_FUNCTION_ID);

    /**
     * Boolean value to denote bind status.
     */
    private boolean mBindStatus = false;

    /**
     * Variable contains status of tbm update.
     */
    private int mTbmUpdateStatus = 0;

    /**
     * Boolean value to hold ESM service is binded succesful or not
     */
    private boolean mIsExtendedServConnected = false;

    /**
     * Callback interface for notifying TBM update status via IPC
     */
    private ITbmFotaActualUpdateStsCallback mTbmFotaActualUpdateStsCallback;

    /**
     * Instance of messenger object
     */
    private Messenger mService = null;

    /**
     * Variable to hold bind status of TbmHmi
     */
    private boolean mIsBoundToTbmHmi = false;

    /**
     * Variable to UserOnOff status from ISM
     */
    private boolean mIsUserOnOff = true;

    /**
     * Variable contains status of EcallButtonValue.
     */
    private int mEcallButtonValue;



    /**
     * @brief Callback method of TbmFotaHmi bind service,
     */
    private ServiceConnection mTbmFotaHmiServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_BIND_TO_TBMFOTAHMI_CONNECTED);
            mIsBoundToTbmHmi = true;
            mService = new Messenger(service);
            TraceLog.exitLog();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            mIsBoundToTbmHmi = false;
            mService = null;
            mTbmFotaHmiServiceConnection = null;
            mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_BIND_TO_TBMFOTAHMI_DICONNECTED);
            TraceLog.exitLog();
        }
    };

    /**
     * IBinder instance for TBMFotaService, which is send to other binding components.
     */
    private ITbmFotaActualUpdateStsManager.Stub mTbmFotaServiceBinder =
            new ITbmFotaActualUpdateStsManager.Stub() {

        /**
         * Interface method called from Other processes.
         * @param tbmFotaCallback : instance of ITbmFotaActualUpdateStsCallback
         * @throws RemoteException : throws remote exception
         */
        @Override
        public void registerAsyncConnection(ITbmFotaActualUpdateStsCallback tbmFotaCallback) {
            TraceLog.entryLog();
            mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_REGISTER_ASYNC_CONNECTION_CALLED,
                                " callback" + tbmFotaCallback);
            if (tbmFotaCallback != null) {
                mTbmFotaActualUpdateStsCallback = tbmFotaCallback;
                checkTbmStatusForChangingAppDrawerIcons(mTbmUpdateStatus);
            } else {
                mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_REGISTER_ASYNC_CONNECTION_CALLBACK_NULL);
            }
            TraceLog.exitLog();
        }

        /**
         * Interface method called from Other processes.
         * @param tbmFotaCallback : instance of ITbmFotaActualUpdateStsCallback
         * @throws RemoteException : throws remote exception
         */
        @Override
        public void unRegisterAsyncConnection(ITbmFotaActualUpdateStsCallback tbmFotaCallback) {
            TraceLog.entryLog();
            mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_UNREGISTER_ASYNC_CONNECTION_CALLED);
            mTbmFotaActualUpdateStsCallback = null;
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
            if (intent != null && intent.getExtras() != null) {
                IBinder esmBinder = intent.getExtras().getBinder(Const.ESM_SERVICE);
                if (esmBinder != null) {
                    mLoggerInstance.info(TbmFotaServiceLogId.ESM_BINDER_SUCCESSFUL);
                    ExtSrvManager.setBinder(esmBinder);
                } else {
                    mLoggerInstance.info(TbmFotaServiceLogId.ESM_BINDER_NOT_SUCCESSFUL);
                }
            }
            TraceLog.exitLog();
        }
    };

    /**
     * @brief BroadcastReceiver to listen framework service reboot.
     */
    private final BroadcastReceiver mFwRebootBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_RECEIVES_FW_BROADCAST);
            Bundle bundle;
            if (intent.hasExtra(Const.VEHICLE_CONFIG_READER_SERVICE)) {
                bundle = intent.getExtras();
                if (bundle.getBinder(Const.VEHICLE_CONFIG_READER_SERVICE) != null) {
                    IBinder readerbinder = bundle.getBinder(Const.VEHICLE_CONFIG_READER_SERVICE);
                    initiateVehicleConfigReaderService(readerbinder);
                }
            }
            TraceLog.exitLog();
        }
    };

    /**
     * @brief Interface implementation for registerCallback,
     *        unRegisterCallback and registerSyncConnection
     */
    private ServiceConnection mSyncConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_ONSERVICE_CONNECTED);
            mIsExtendedServConnected = true;
            registerToExtendedServiceManager(service);
            TraceLog.exitLog();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_ONSERVICE_DISCONNECTED);
            mExtSrvManager = null;
            mSyncConnection = null;
            mIsExtendedServConnected = false;
            TraceLog.exitLog();
        }
    };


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
            if (mVehiclePowerManager != null) {
                if (mFotaCpuComManager != null) {
                    ((TbmFotaCpuComManager) mFotaCpuComManager).initialRequest();
                }
                mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_NOTIFY_APPSTART, " onAppStart ");
                mVehiclePowerManager.notifyStartComplete();
            }

            if (mIsmManager != null) {
                mIsmManager.startSubscribingToIsmSystemState();
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Application restart
         */
        @Override
        public void onAppRestart() {
            TraceLog.entryLog();
            if (mVehiclePowerManager != null) {
                if (mFotaCpuComManager != null) {
                    ((TbmFotaCpuComManager) mFotaCpuComManager).initialRequest();
                }
                mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_NOTIFY_APPRESTART, " onAppRestart ");
                mVehiclePowerManager.notifyRestartComplete();
            }
            if (mIsmManager != null) {
                mIsmManager.startSubscribingToIsmSystemState();
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Application stop
         */
        @Override
        public void onAppStop() {
            TraceLog.entryLog();
            if (mVehiclePowerManager != null) {
                mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_NOTIFY_APPSTOP, " onAppStop ");
                mVehiclePowerManager.stopProcessingComplete();
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Application resume
         */
        @Override
        public void onAppResume() {
            TraceLog.entryLog();
            mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_NOTIFY_APPRESUME, " onAppResume ");
            if (mVehiclePowerManager != null) {
                if (mFotaCpuComManager != null) {
                    ((TbmFotaCpuComManager) mFotaCpuComManager).initialRequest();
                }
                mVehiclePowerManager.notifyResumeComplete();
            }
            if (mIsmManager != null) {
                mIsmManager.startSubscribingToIsmSystemState();
            }
            TraceLog.exitLog();
        }
    };

    /**
     * @brief  This method is called when other application bind with the TBMFota service.
     * @param  intent : Intent passed while calling bind service.
     * @return IBinder : Return the binder object.
     */
    @Override
    public IBinder onBind(Intent intent) {
        TraceLog.entryLog();
        mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_NOTIFY_ONBIND, " onBind CAlled ");
        if (!mBindStatus) {
            bindExtendedService(intent);
        }
        TraceLog.exitLog();
        return mTbmFotaServiceBinder;
    }

    /**
     * @brief Method checks whether Tbm service successfully binds Tbm Hmi
     */
    public boolean isBoundToTbmHmi() {
        return mIsBoundToTbmHmi;
    }

    /**
     * @brief This function is called when service starts.
     * @param intent : The Intent supplied to startService(Intent)
     * @param flags : Additional data about this start request
     * @param startId : A unique integer representing this specific request to start
     * @return int : The return value indicates what semantics the system should use for the
     *              service's
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        TraceLog.entryLog();
        mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_ONSTARTCOMMNAD);
        if (!mBindStatus) {
            bindExtendedService(intent);
        }
        TraceLog.exitLog();
        return Service.START_STICKY;
    }

    /**
     * @brief  Initializing TBMFotaService managers to update TbmScreens
     */
    @Override
    public void onCreate() {
        TraceLog.entryLog();
        mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_ONCREATE);
        super.onCreate();
        mVehicleCfgManager = VehicleCfgManager.getInstance();
        TraceLog.exitLog();
    }


    /**
     * This method initialize object
     */
    private void init() {
        TraceLog.entryLog();
        mVehiclePowerManager = new VehiclePowerManager();
        mFotaCpuComManager = TbmFotaCpuComManager.getInstance(this);
        mTbmFotaArbiterManager = TbmFotaArbiterManager.getInstance(this);
        mIsmManager = IsmManager.getInstance(this);

        //Bind TbmFotaHmi Service
        mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_ABOUT_TO_BIND_TBMFOTAHMI);

        Intent intentBindTbmFotaHmi = new Intent(TbmFotaServiceConstants.TBM_FOTA_HMI_PACKAGE_NAME);
        intentBindTbmFotaHmi.setClassName(TbmFotaServiceConstants.TBM_FOTA_HMI_PACKAGE_NAME,
                TbmFotaServiceConstants.TBM_FOTA_HMI_SERVICE_NAME);
        bindService(intentBindTbmFotaHmi, mTbmFotaHmiServiceConnection, BIND_AUTO_CREATE);

        mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_BINDING_TBMFOTAHMI);

        // Broadcast receiver for triggering reboot of ExtService.
        IntentFilter intentFilterExt = new IntentFilter(Const.ESM_REBOOT_ACTION_INTENT);
        registerReceiver(mExtSrvMgnBroadcastReceiver, intentFilterExt, Const.ACCESS_MELCO_SERVICES,
                null);

        //Register intent to listen broadcast of framework service reboot
        IntentFilter intent = new IntentFilter(Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT);
        registerReceiver(mFwRebootBroadcastReceiver, intent, Const.ACCESS_MELCO_SERVICES, null);

        // Broadcast for receiving update actions from HMI
        IntentFilter intentFilterAction = new IntentFilter();
        intentFilterAction.addCategory(TbmFotaServiceConstants.CATEGORY_TBM_UPDATE_ACTION_NOTIFICATION);
        intentFilterAction.addAction(TbmFotaServiceConstants.ACTION_TBM_UPDATE);
        intentFilterAction.addAction(TbmFotaServiceConstants.ACTION_TBM_UPDATE_NOT_AVAILABLE);
        intentFilterAction.addAction(TbmFotaServiceConstants.ACTION_TBM_UPDATE_ONGOING);
        intentFilterAction.addAction(TbmFotaServiceConstants.ACTION_TBM_UPDATE_SILENT);
        intentFilterAction.addAction(TbmFotaServiceConstants.ACTION_TBM_UPDATE_TIMEOUT);
        mTbmFotaUpdateActionReceiver = new TbmFotaUpdateActionReceiver(this);
        registerReceiver(mTbmFotaUpdateActionReceiver, intentFilterAction);
        TraceLog.exitLog();
    }

    /**
     * This method will trigger when TBM_UpdateStatus notification is received.
     * @param tbmUpdateStausCode - UpdateSts received from TBM_UpdateStatus notification signal.
     */
    @Override
    public void notifyTbmData(int tbmUpdateStausCode) {
        TraceLog.entryLog();
        if (mIsmManager != null) {
            mIsmManager.setTbmStatusCode(tbmUpdateStausCode);
        }
        mTbmUpdateStatus = tbmUpdateStausCode;
        mLoggerInstance.info(TbmFotaServiceLogId.NOTIFY_TBM_DATA, tbmUpdateStausCode);
        checkTbmStatusForChangingAppDrawerIcons(tbmUpdateStausCode);
        sendUpdateStatusToArbiter(tbmUpdateStausCode);
        TraceLog.exitLog();
    }


    /**
     * This method will trigger to instantiate request installation
     * @param tbmUpdateStausCode - UpdateStatus received from TBM_UpdateStatus notification signal
     */
    private void sendUpdateStatusToArbiter(int tbmUpdateStausCode) {
        TraceLog.entryLog();
        mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_SEND_STATUS_TO_TBMFOTAARBITER, "STATUS "
                + tbmUpdateStausCode);
        if (mTbmFotaArbiterManager != null) {
            mLoggerInstance.info(TbmFotaServiceLogId
                    .TBMFOTA_SERVICE_TBMFOTA_ARBITER_MANAGER_IS_NOT_NULL_IN_SEND_UPDATESTATUS_TO_ARBITER);
            if (tbmUpdateStausCode == TbmFotaServiceConstants.TBM_UPDATE_AVAIL
                    || tbmUpdateStausCode == TbmFotaServiceConstants.TBM_UPDATE_FORCED) {
                mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_SEND_INSTALLATION_REQUEST_TO_TBMFOTAARBITER);
                mTbmFotaArbiterManager.requestInstallation();
            } else if (tbmUpdateStausCode == TbmFotaServiceConstants.TBM_UPDATE_SILENT) {
                mLoggerInstance.info(TbmFotaServiceLogId
                        .TBMFOTA_SERVICE_SEND_REQUEST_INSTALLATION_FINISHED_TO_TBMFOTAARBITER);
                mTbmFotaArbiterManager.requestInstallationFinished();
            } else {
                mLoggerInstance.info(TbmFotaServiceLogId.TBM_FOTA_SERVICE_SENDBROADCAST_TO_TBMFOTAHMI);
                sendBroadcastToTbmFotaHmi(tbmUpdateStausCode);
            }
        } else {
            mLoggerInstance.info(TbmFotaServiceLogId
                    .TBMFOTA_SERVICE_TBMFOTA_ARBITER_MANAGER_IS_NULL_IN_SEND_UPDATESTATUS_TO_ARBITER);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method sends broadcast to TbmFotaHmi
     * @param tbmUpdateStausCode - UpdateStatus result received from VCPU
     */
    public void sendBroadcastToTbmFotaHmi(int tbmUpdateStausCode) {
        TraceLog.entryLog();
        Intent tbmIntent = new Intent();
        tbmIntent.setPackage(TbmFotaServiceConstants.TBM_FOTA_HMI_PACKAGE_NAME);
        tbmIntent.addCategory(TbmFotaServiceConstants.CATEGORY_TBM_UPDATE_NOTIFICATION);
        tbmIntent.setAction(TbmFotaServiceConstants.ACTION_TBM_UPDATE_NOTIFICATION);
        tbmIntent.putExtra(TbmFotaServiceConstants.TBM_UPDATE_STATUS_CODE, tbmUpdateStausCode);
        tbmIntent.putExtra(TbmFotaServiceConstants.TBM_ECALL_BUTTON_VALUE, getECallButtonValue());
        mIsUserOnOff = getUserOnOffStateInTbmFotaService(tbmIntent);
        if (tbmUpdateStausCode == TbmFotaServiceConstants.TBM_UPDATE_NOT_AVAIL) {
            this.onTbmUpdateStatusChanged();
        } else if (!mIsUserOnOff && tbmUpdateStausCode == TbmFotaServiceConstants.TBM_UPDATE_END) {
            this.onTbmUpdateStatusChanged();
            if (mIsmManager != null) {
                mLoggerInstance.info(TbmFotaServiceLogId
                        .TBMFOTA_SERVICE_SENDBROADCAST_TBMHMI_RECEIVES_UPATE_END_IN_POWEROFF);
                mIsmManager.setTbmFotaDisplayStatus(ETbmFotaPopupStatus.HIDE);
            }
        }
        sendBroadcast(tbmIntent);
        TraceLog.exitLog();
    }

    /**
     * @brief This method used to get User On/Off State
     * @param mIntent - intents for sending UserOn/Off boolean value to TbmFotaHmi
     */
    private boolean getUserOnOffStateInTbmFotaService(Intent mIntent) {
        TraceLog.entryLog();
        boolean isUserOnOff = true;
        if (mIsmManager != null) {
            mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_ISM_MANAGER_NOT_NULL_IN_GET_USER_ON_OFF_STATE);
            isUserOnOff = mIsmManager.getUserOnOffState();
            mIntent.putExtra(TbmFotaServiceConstants.TBM_UPDATE_USER_ON_OFF_STATE, isUserOnOff);
            if (!isUserOnOff && mTbmUpdateStatus != TbmFotaServiceConstants.TBM_UPDATE_NOT_AVAIL) {
               //setBackLight(true);
            }
        } else {
            mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_ISM_MANAGER_NULL_IN_GET_USER_ON_OFF_STATE);
        }
        TraceLog.exitLog();
        return isUserOnOff;
    }

    /**
     * @brief This method used to set BackLight On/Off Status
     * @param isBackLightOn - boolean value to set back light on/off
     */
    private void setBackLight(boolean isBackLightOn) {
        TraceLog.entryLog();
        if (mIsmManager != null && (mTbmUpdateStatus == TbmFotaServiceConstants.TBM_UPDATE_START
                || mTbmUpdateStatus == TbmFotaServiceConstants.TBM_UPDATE_FAIL
                || mTbmUpdateStatus == TbmFotaServiceConstants.TBM_UPDATE_NOT_AVAIL)) {
            mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_ISM_MANAGER_NOT_NULL_IN_SETBACKLIGHT,
                    " tbmStatus & backLightStatus: " + mTbmUpdateStatus + " " + isBackLightOn);
            if (isBackLightOn) {
                mIsmManager.setTbmFotaDisplayStatus(ETbmFotaPopupStatus.SHOW);
            } else {
                mIsmManager.setTbmFotaDisplayStatus(ETbmFotaPopupStatus.HIDE);
            }
        } else {
            mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_ISM_MANAGER_NULL_IN_SETBACKLIGHT,
                    " tbmStatus & backLightStatus: " + mTbmUpdateStatus + " " + isBackLightOn);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initiate VehicleConfig Reader service.
     * @param vehicleConfigReaderBinder IBinder service
     */
    private void initiateVehicleConfigReaderService(IBinder vehicleConfigReaderBinder) {
        mVehicleCfgManager.setVehicleConfigReaderBinder(vehicleConfigReaderBinder);
        String vehicleConfigBinder = "vehicleConfigReader" + vehicleConfigReaderBinder;
        mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_VEHICLECONFIG_READER_BINDER,
                vehicleConfigBinder);
        TraceLog.log(Log.INFO, TbmFotaServiceConstants.TAG_TBM_FOTA_SERVICE,
                "vehicle Config Reader Binder" + vehicleConfigBinder);
    }


    /**
     * @brief This method used to get ECALL Button Value
     * @return eCallButtonValue.
     */
    private int getECallButtonValue() {
        TraceLog.entryLog();
        mEcallButtonValue = TbmFotaServiceConstants.ECALL_BUTTON_VALUE_ZERO;
        if (mTbmUpdateStatus == TBM_UPDATE_AVAIL || mTbmUpdateStatus == TBM_UPDATE_START
                        || mTbmUpdateStatus == TBM_UPDATE_FORCED) {
            VehicleCfgManager mVehicleConfigManager = VehicleCfgManager.getInstance();
            if (mVehicleConfigManager != null) {
                VCByte eCallButtonValue = new VCByte();
                mVehicleConfigManager.getByte(TbmFotaServiceConstants.ECALL_BUTTON_VARIANT, eCallButtonValue);
                mEcallButtonValue = eCallButtonValue.value;
                mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_VEHICLE_CONFIG_MANAGER_NOT_NULL,
                        " tbmStatus : " + mTbmUpdateStatus + " mEcallButtonValue : " + mEcallButtonValue);
                mEcallButtonValue = mEcallButtonValue == TbmFotaServiceConstants.ECALL_BUTTON_VALUE_ONE
                        ? TbmFotaServiceConstants.ECALL_BUTTON_VALUE_ONE
                        : TbmFotaServiceConstants.ECALL_BUTTON_VALUE_ZERO;
            } else {
                mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_VEHICLE_CONFIG_MANAGER_NULL,
                        " tbmStatus : " + mTbmUpdateStatus);
            }
        }
        TraceLog.exitLog();
        return mEcallButtonValue;
    }

    /**
     * @brief This method used to check whether vehicle config is applicable for TBM
     * @return boolean : true if config is applicable for TBM.
     */
    private boolean checkVehicleLineConfigIsApplicableForTbm() {
        boolean status = false;
        TraceLog.entryLog();
        VehicleCfgManager mVehicleConfigManager = VehicleCfgManager.getInstance();
        if (mVehicleConfigManager != null) {
            VCByte vcByte = new VCByte();
            mVehicleConfigManager.getByte(TbmFotaServiceConstants.PROXI_VEHICLE_LINE_CONFIG, vcByte);

            VCString vehicleModelValue = new VCString();
            mVehicleConfigManager.getString(TbmFotaServiceConstants.PROXY_VEHICLE_MODEL, vehicleModelValue);
            String vehicleModel = vehicleModelValue.value;
            int mVehicleLine = vcByte.value;

            vcByte = new VCByte();
            mVehicleConfigManager.getByte(TbmFotaServiceConstants.PROXY_MODEL_YEAR, vcByte);
            int vehicleYear = vcByte.value;

            mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_VEHICLE_CONFIG_MANAGER_NOT_NULL_IN_VEHICLE_LINE,
                    " mVehicleLineConfigValue -> mVehicleLine : " + mVehicleLine + " vehicleModel : "
                            + vehicleModel + " vehicleYear : " + vehicleYear);

            status = (mVehicleLine != VsmServiceInterfaceConstants.VehicleLineConfiguration.WL
                    && !(vehicleModel.equals(VsmServiceInterfaceConstants.VehicleModelString.DT)
                            && vehicleYear >= VsmServiceInterfaceConstants.ModelYear.TWENTYFIVE));
        } else {
            mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_VEHICLE_CONFIG_MANAGER_NULL_IN_VEHICLE_LINE,
                    " tbmStatus : " + mTbmUpdateStatus);
        }
        TraceLog.exitLog();
        return status;
    }


    /**
     * This method will trigger when ISM System State Timed
     * @param tbmUpdateStatus - UpdateStatus received from TBM_UpdateStatus notification signal
     */
    @Override
    public void onIsmSystemStateTimed(int tbmUpdateStatus) {
        TraceLog.entryLog();
        mLoggerInstance.info(TbmFotaServiceLogId.TBM_FOTA_SERVICE_ON_ISM_SYSTEM_STATE_TIMED);
        if (tbmUpdateStatus == TBM_UPDATE_SILENT) {
            statusSilentReceivedInTimedState();
        } else {
            boolean mIsRequestInstallationSucceed = mTbmFotaArbiterManager.getRequestInstallationStatus();
            ERequestApproverState mERequestApproverState = mTbmFotaArbiterManager.getERequestApproverState();
            mLoggerInstance.info(TbmFotaServiceLogId.ON_ISM_SYSTEM_STATE_TIMED,
                    " onIsmSystemStateTimed Called: TbmUpdateStatus " + tbmUpdateStatus
                            + " ,isRequestInstallationSucceed "
                            + mIsRequestInstallationSucceed + " ,Approver State "
                            + mERequestApproverState);
            if ((!mIsRequestInstallationSucceed && mERequestApproverState
                    == ERequestApproverState.ON_REQUEST_GRANTED)
                    || (mIsRequestInstallationSucceed && mERequestApproverState
                    != ERequestApproverState.ON_REQUEST_DENIED)) {
                sendBroadcastToTbmFotaHmi(tbmUpdateStatus);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * This method handle TbmUpdateStatus Silent in TimedState
     */
    private void statusSilentReceivedInTimedState() {
        TraceLog.entryLog();
        if (!mIsmManager.getUserOnOffState()) {
            mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_SILENT_UPDATE_IN_USER_OFF_STATE,
                    " tbmStatus : " + TBM_UPDATE_SILENT);
            mTbmFotaArbiterManager.requestInstallationFinished();
        } else {
            mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_SILENT_UPDATE_IN_USER_ON_STATE,
                    " tbmStatus : " + TBM_UPDATE_SILENT);
            sendBroadcastToTbmFotaHmi(TBM_UPDATE_SILENT);
        }
        TraceLog.exitLog();
    }

    /**
     * Method triggered from {@link IsmManager} when ISM service
     * connection is successful.
     */
    @Override
    public void onIsmServiceConnected() {
        TraceLog.entryLog();
        mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_ISM_SERVICE_CONNECTION_STATUS_CONNECTED);
        if (mTbmFotaArbiterManager != null) {
            mLoggerInstance.info(TbmFotaServiceLogId
                            .TBMFOTA_SERVICE_ARBITER_MANAGER_NOT_NULL_IN_ON_ISM_SERVICE_CONNECTED);
            mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_TBM_UPDATE_STATUS,
                    " status " + mTbmUpdateStatus);
            if (mTbmUpdateStatus == TBM_UPDATE_AVAIL || mTbmUpdateStatus == TBM_UPDATE_FORCED
                    || mTbmUpdateStatus == TBM_UPDATE_SILENT) {
                mTbmFotaArbiterManager.requestInstallation();
            }
        } else {
            mLoggerInstance
                    .info(TbmFotaServiceLogId.TBMFOTA_SERVICE_ARBITER_MANAGER_NULL_IN_ON_ISM_SERVICE_CONNECTED);
        }
        TraceLog.exitLog();
    }

    /**
     * Method triggered from {@link IsmManager} when UserOnOff Status is true in
     * start and fail.
     */
    @Override
    public void onIsmDismissPopup() {
        TraceLog.entryLog();
        mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_ON_ISM_DISMISS_POPUP_TRIGERRED,
                        " updateStatus " + mTbmUpdateStatus);
        Intent tbmIntent = new Intent();
        tbmIntent.setPackage(TbmFotaServiceConstants.TBM_FOTA_HMI_PACKAGE_NAME);
        tbmIntent.addCategory(TbmFotaServiceConstants.CATEGORY_TBM_UPDATE_NOTIFICATION);
        tbmIntent.setAction(TbmFotaServiceConstants.ACTION_TBM_UPDATE_NOTIFICATION);
        tbmIntent.putExtra(TbmFotaServiceConstants.TBM_UPDATE_STATUS_CODE, mTbmUpdateStatus);
        tbmIntent.putExtra(TbmFotaServiceConstants.TBM_ECALL_BUTTON_VALUE, getECallButtonValue());
        sendBroadcast(tbmIntent);
        TraceLog.exitLog();
    }

    /**
     * @brief This method triggers when button action in available or fail or complete received from TbmFotaHmi
     */
    @Override
    public void onTbmUpdateStatusChanged() {
        TraceLog.entryLog();
        if (mTbmFotaArbiterManager != null) {
            mLoggerInstance.info(TbmFotaServiceLogId.ON_TBM_ACTION_STATE_CHANGED,
                    " OK, CLOSE or UpdateLater Pressed ");
            boolean isUserOnOff = mIsmManager.getUserOnOffState();
            if (!isUserOnOff) {
                mLoggerInstance.info(TbmFotaServiceLogId
                                .TBMFOTA_SERVICE_USER_ON_OFF_STATUS_IN_ON_TBM_ACTION_STATE_CHANGED,
                        " UserOnOff State : False ");
                //setBackLight(false);
            }
            mTbmFotaArbiterManager.requestInstallationFinished();
            mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_SEND_INSTALLATION_FINISHED_TO_TBMFOTAARBITER);
        } else {
            mLoggerInstance.info(TbmFotaServiceLogId
                    .TBM_FOTA_SERVICE_ON_TBM_UPDATE_STATUS_CHANGED_ARBITER_MANAGER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method triggers when button action received from ongoing update
     */
    @Override
    public void onTbmUpdateStatusStart() {
        TraceLog.entryLog();
        boolean isUserOnOff = mIsmManager.getUserOnOffState();
        if (!isUserOnOff) {
            mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_ON_TBM_ACTION_STATE_CHANGED_FOR_ONGOING,
                    " OK or CLOSE Pressed for Ongoing popup ");
            setBackLight(false);
        }
        TraceLog.exitLog();
    }

    /**
     * This method will trigger when one minute expired in TBM popups
     * @param mETbmFotaUpdateStatus - instance of ETbmFotaUpdateStatus
     */
    @Override
    public void onIsmOneMinuteExpiredInTbmUpdate(ETbmFotaUpdateStatus mETbmFotaUpdateStatus) {
        TraceLog.entryLog();
        if (mIsmManager != null) {
            mLoggerInstance.info(TbmFotaServiceLogId
                            .TBMFOTA_SERVICE_ISM_MANAGER_NOT_NULL_IN_USERINTERACTION_MANAGER_ONE_MIN_TIMEOUT,
                    " ETbmFotaUpdateStatus: " + mETbmFotaUpdateStatus);
            mIsmManager.onIsmOneMinuteExpired(mETbmFotaUpdateStatus);
        } else {
            mLoggerInstance.info(TbmFotaServiceLogId
                            .TBMFOTA_SERVICE_ISM_MANAGER_NULL_IN_USERINTERACTION_MANAGER_ONE_MIN_TIMEOUT,
                    " ETbmFotaUpdateStatus: " + mETbmFotaUpdateStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method triggers when 30 minute timer for TIMED state expires
     */
    @Override
    public void onTimeOutTimerExpired() {
        TraceLog.entryLog();
        mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_TIMEOUT_THREAD_EXPIRED,
                "onTimeOutTimerExpired");
        if (mTbmFotaArbiterManager != null) {
            mTbmFotaArbiterManager.requestInstallationFinished();
            mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_REQUEST_INSTALLATION_FINISHED_SENT);
        } else {
            mLoggerInstance.info(TbmFotaServiceLogId.TBM_FOTA_SERVICE_ON_TIMEOUT_TIMER_EXPIRED_ARBITER_MANAGER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method notifies to TBM HMI the current System State
     * @param eSystemState : instance of ESystemState
     */
    @Override
    public void onEsystemStateChanged(ESystemState eSystemState) {
        TraceLog.entryLog();
        if (mIsmManager == null) {
            return;
        }
        mLoggerInstance.info(TbmFotaServiceLogId.TBM_FOTA_ESYSTEM_STATE_CHANGE_CALLED);
        if (eSystemState == ESystemState.FULL) {
            mIsmManager.cancelTimeoutThread();
        } else {
            mIsmManager.startThirtyMinuteTimer();
        }

        if (isBoundToTbmHmi()) {
            int value = getValueOfESystemState(eSystemState);
            Bundle mBundle = new Bundle();
            mBundle.putInt(TbmFotaServiceConstants.TBM_STATUS, mTbmUpdateStatus);
            mBundle.putInt(TbmFotaServiceConstants.ECALL_VALUE, mEcallButtonValue);
            Message mMessage = Message.obtain(null, TbmFotaServiceConstants.SYSTEM_STATE, value, 0);
            mMessage.obj = mBundle;
            mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_SEND_ESYSTEMSTATE_TO_TBMHMI,
                    " Send ESystemState to TbmHmi " + eSystemState + ", TbmStatus:" + mTbmUpdateStatus
                            + ", IsUserOnOff:" + mIsUserOnOff + ", EcallButtonValue:" + mEcallButtonValue);
            try {
                mService.send(mMessage);
            } catch (RemoteException e) {
                mLoggerInstance.error(TbmFotaServiceLogId.TBMFOTA_SERVICE_EXCEPTION_IN_ESYSTEM_STATE_CHANGED,
                        " Exception: " + e.getMessage());
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief This method triggers when user presses power button on hardware
     */
    @Override
    public void onPowerButtonPressed() {
        TraceLog.entryLog();
        if (isBoundToTbmHmi()) {
            mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_NOTIFIES_POWER_BUTTON_PRESSED_TO_TBMHMI);
            Message mMessage = Message.obtain(null, TbmFotaServiceConstants.POWER_BUTTON_PRESSED);
            try {
                mService.send(mMessage);
            } catch (RemoteException e) {
                mLoggerInstance.error(TbmFotaServiceLogId.TBMFOTA_SERVICE_EXCEPTION_IN_POWER_BUTTON_PRESSED,
                        " Exception: " + e.getMessage());
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method triggers when UerOnOff status changed.
     * @params isUserOnOff : status of userOnOff
     */
    @Override
    public void onUserOnOffStatusChanged(boolean isUserOnOff) {
        TraceLog.entryLog();
        if (isBoundToTbmHmi()) {
            int mUserOnOff;
            if (isUserOnOff) {
                mUserOnOff = TbmFotaServiceConstants.USER_ON;
            } else {
                mUserOnOff = TbmFotaServiceConstants.USER_OFF;
            }
            Message mMessage = Message.obtain(null, TbmFotaServiceConstants.USER_ON_OFF_CHANGED, mUserOnOff, 0);
            mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_NOTIFIES_USERONOFF_STATUS_CHANGED_TO_TBMHMI,
                    " mUserOnOff: " + mUserOnOff);
            try {
                mService.send(mMessage);
            } catch (RemoteException e) {
                mLoggerInstance.error(TbmFotaServiceLogId.TBMFOTA_SERVICE_EXCEPTION_IN_USER_ON_OFF_STATUS_CHANGED,
                        " Exception: " + e.getMessage());
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get the value of System State.
     * @param eSystemState : instance of ESystemState
     */
    private int getValueOfESystemState(ESystemState eSystemState) {
        TraceLog.entryLog();
        int stateValue;
        if (ESystemState.TIMED == eSystemState) {
            stateValue = TbmFotaServiceConstants.SYSTEM_STATE_TIMED;
        } else if (ESystemState.FULL == eSystemState) {
            stateValue = TbmFotaServiceConstants.SYSTEM_STATE_FULL;
        } else {
            stateValue = TbmFotaServiceConstants.SYSTEM_STATE_NOT_TIMED;
        }
        mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_ESYSTEMSTATE_VALUE,
                " ESystemState Value: " + stateValue);
        TraceLog.exitLog();
        return stateValue;
    }

    /**
     * @brief Binder class of TBMFotaService.
     */
    private class TbmFotaServiceBinder extends Binder {
        TBMFotaService getService() {
            return TBMFotaService.this;
        }
    }

    /**
     * @brief  sending command to {@link TbmFotaCpuComManager}
     */
    @Override
    public void sendCommand(CpuCommand cmd) {
        TraceLog.entryLog();
        if (mFotaCpuComManager != null) {
            mFotaCpuComManager.sendCommand(cmd);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  set cpucom binder
     */
    @Override
    public void setCpuComBinder(IBinder service) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        unbindService(mTbmFotaHmiServiceConnection);
        unbindService(mSyncConnection);
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initiate all framework service.
     * @param service IBinder of ExtendedServiceManager service.
     */
    private void initiateExtSrv(IBinder service) {
        TraceLog.entryLog();
        if (service != null) {
            registerToExtendedServiceManager(service);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to bind popup service.
     */
    private void bindEsmService() {
        TraceLog.entryLog();
        try {
            Intent extSrvMngIntent = new Intent();
            extSrvMngIntent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
            extSrvMngIntent.putExtra(TbmFotaServiceConstants.TBMFOTA_BINDER_TYPE,
                    DEFAULT_BUNDLE_INT_VALUE);
            if (getApplicationContext().bindService(extSrvMngIntent, mSyncConnection, Context
                    .BIND_AUTO_CREATE)) {
                mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_BIND_EXTENDED_SERVICE_SUCCESS);
            } else {
                mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_BIND_EXTENDED_SERVICE_FAILED);
            }
        } catch (SecurityException exception) {
            mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_EXCEPTION_WHILE_BINDING_ESM_SERVICE,
                    "Exception " + exception.getMessage());
        }
        TraceLog.entryLog();
    }

    /**
     * Binding services of ExtSrvMngService for communicating to VCPU.
     */
    private void bindExtendedService(Intent intent) {
        TraceLog.entryLog();
        mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_BIND_EXTENDED_SERVICE);
        if (intent != null && intent.getExtras() != null
                && intent.getExtras().getBinder(ESM_SERVICE) != null) {
            mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_STARTED_FROM_ESM_SERVICE);
            initiateExtSrv(intent.getExtras().getBinder(ESM_SERVICE));
        } else {
            mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_STARTED_FROM_NOT_FROM_ESM_SERVICE);
            bindEsmService();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to register extended service manager
     * @param esmBinder IBinder of ExtendedServiceManager service.
     */
    private void registerToExtendedServiceManager(IBinder esmBinder) {
        TraceLog.entryLog();
        mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_REGISTER_TO_EXTENDED_SERVICE);
        if (esmBinder != null) {
            mBindStatus = true;
            mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_REGISTER_TO_EXTENDED_SERVICE_NOT_NULL);
            ExtSrvManager.setBinder(esmBinder);
            mExtSrvManager = ExtSrvManager.getInstance();
            IBinder vehicleConfigReaderBinder = mExtSrvManager.getService(Const
                    .VEHICLE_CONFIG_READER_SERVICE);
            initiateVehicleConfigReaderService(vehicleConfigReaderBinder);
            if (checkVehicleLineConfigIsApplicableForTbm()) {
                mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_VEHICLE_CONFIG_LINE_NOT_WL);
                init();
                bindToIsm();
                subscribeToVps();
            } else {
                mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_VEHICLE_CONFIG_LINE_WL);
                if (mSyncConnection != null && mIsExtendedServConnected) {
                    getApplicationContext().unbindService(mSyncConnection);
                }
            }
        } else {
            mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_REGISTER_TO_EXTENDED_SERVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * This method binds to ISM Service
     */
    private void bindToIsm() {
        TraceLog.entryLog();
        if (mIsmManager != null) {
            mIsmManager.bindService(getApplicationContext());
            mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_ONSTARTCOMMNAD_ISM_MANAGER_NOT_NULL);
        } else {
            mLoggerInstance.warn(TbmFotaServiceLogId.TBM_FOTA_SERVICE_BIND_TO_ISM_ISM_MANAGER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * Subscribe to Vehicle Power Service
     */
    private void subscribeToVps() {
        TraceLog.entryLog();
        IBinder cpuComServiceBinder  = mExtSrvManager.getService(Const.CPU_COM_SERVICE);
        if (cpuComServiceBinder != null) {
            mFotaCpuComManager.setCpuComBinder(cpuComServiceBinder);
        } else {
            mLoggerInstance.warn(TbmFotaServiceLogId.TBM_FOTA_SERVICE_SUBSCRIBE_TO_VPS_CPU_COM_SERVICE_BINDER_NULL);
        }
        if (mVehiclePowerManager != null) {
            mVehiclePowerManager.init();
            mVehiclePowerManager.subscribe(mVehiclePowerServiceListener);
            mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_VEHICLE_POWER_MANAGER_SUBSCRIBED);
        } else {
            mLoggerInstance.warn(TbmFotaServiceLogId.TBM_FOTA_SERVICE_SUBSCRIBE_TO_VPS_VEHICLE_POWER_MANAGER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * Checking TBM update status before sending to AppDrawer.
     *
     * @param tbmUpdateStausCode -> TBM update received from VCPU
     */
    private void checkTbmStatusForChangingAppDrawerIcons(int tbmUpdateStausCode) {
        TraceLog.entryLog();
        mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_CHECK_TBM_STATUS,
                "tbm status code " + tbmUpdateStausCode);
        if (tbmUpdateStausCode == TbmFotaServiceConstants.TBM_UPDATE_START) {
            mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_TBM_UPDATE_STARTED,
                    "TBM update started " + tbmUpdateStausCode);
            notifyTbmUpdateStsToAppDrawer(true);
        } else if (tbmUpdateStausCode == TbmFotaServiceConstants.TBM_UPDATE_END
                || tbmUpdateStausCode == TbmFotaServiceConstants.TBM_UPDATE_FAIL
                || tbmUpdateStausCode == TbmFotaServiceConstants.TBM_UPDATE_NOT_AVAIL) {
            mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_TBM_UPDATE_END_OR_FAILED,
                    " status " + tbmUpdateStausCode);
            notifyTbmUpdateStsToAppDrawer(false);
        } else {
            mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_TBM_UPDATE_OTHER_THAN_START_END_FAILED,
                    " status " + tbmUpdateStausCode);
        }
        TraceLog.exitLog();
    }

    /**
     * Notifies TBM update status to AppDrawer for changing App icons
     *
     * @param sts  -> TRUE if status is Ongoing OR FALSE
     */
    private void notifyTbmUpdateStsToAppDrawer(boolean sts) {
        TraceLog.entryLog();
        if (mTbmFotaActualUpdateStsCallback != null) {
            mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_TBM_UPDATE_STATUS_CALLBACK_NOT_NULL,
                    " tbm status " + sts);
            try {
                mTbmFotaActualUpdateStsCallback.onTbmFotaActualUpdateStsChange(new TbmFotaActualUpdateSts(sts));
            } catch (RemoteException e) {
                mLoggerInstance.error(TbmFotaServiceLogId.TBMFOTA_SERVICE_REMOTE_EXCEPTION,
                        "Remote Exception " + e.getMessage());
            }
        } else {
            mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_TBM_UPDATE_STATUS_CALLBACK_IS_NULL);
        }
        TraceLog.exitLog();
    }
}
