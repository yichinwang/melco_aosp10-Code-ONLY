/**
 * @file ROVFotaService.java
 * @brief ROVFotaService contains functionality to check the ROV update
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Ebin Joy
 */

package com.mitsubishielectric.ahu.appservice.rovfotaservice;

import static com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.CpuComServiceConstants.RovFotaUpdateStatus.INSTALLING_FOTA_UPDATE;
import static com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.CpuComServiceConstants.RovFotaUpdateStatus.WAITING_FOR_HMI_ACCEPTANCE;
import static com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceConstants.DEFAULT_BUNDLE_INT_VALUE;
import static com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceConstants.KEY_INSTALLATION_STATUS;
import static com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceConstants.KEY_SYSTEM_STATE;
import static com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceConstants.MSG_POWER_BUTTON_PRESSED;
import static com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceConstants.MSG_REGISTER_CLIENT;
import static com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceConstants.MSG_REGISTER_CLIENT_EV;
import static com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceConstants.MSG_REQUEST_INSTALLATION_FINISH;
import static com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceConstants.MSG_SYSTEM_STATE_CHANGE;
import static com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceConstants.MSG_USER_INTERACTION_TIMER_EXPIRED;
import static com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceConstants.ROV_FOTA_VEHICLE_LINE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.os.Binder;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EOtaLockState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.arbiter.ERequestApproverState;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.arbiter.RovFotaArbiterManager;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.CpuComServiceConstants;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceConstants;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceLogId;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.cpucom.IRovFotaCpuComManager;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.cpucom.IRovFotaCpuComServiceListener;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.cpucom.RovFotaCpuComManager;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.data.config.IVehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.ethernet.IRovEthernet;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.ethernet.RovEthernetManager;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.hmi.IRovHmiActionServiceListener;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.hmi.IRovHmiNotifier;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.hmi.RovHmiAdapter;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.hmi.RovHmiNotifier;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.ism.IIsmServiceListener;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.ism.IsmManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

/**
 * @brief ROVFotaService.java :
   ROVFotaService contains functionality to update HMI Via ROV.
 */
public class ROVFotaService extends Service implements IRovFotaCpuComServiceListener,
        IRovFotaCpuComManager, IIsmServiceListener, IRovHmiActionServiceListener {
    /**
     * Variable contains class name
     */
    private static String sTAG = ROVFotaService.class.getSimpleName();

    /**
     * Target we publish for clients to send messages to IncomingHandler.
     */
    final Messenger mRovFotaServiceMessenger = new Messenger(new IncomingHandler());
    /**
     * Variable contains reference of RovFotaCpuComManager
     */
    private IRovFotaCpuComManager mFotaCpuComManager = null;
    /**
     * Variable contains reference of ExtSrvManager.
     */
    private ExtSrvManager mExtSrvManager = null;
    /**
     * Variable to hold the instance of RovFotaServiceBinder.
     */
    private IBinder mRovFotaServiceBinder = new RovFotaServiceBinder();

    /**
     * Variable contains reference of VehicleCfgManager
     */
    private IVehicleCfgManager mVehicleCfgManager = null;
    /**
     * Variable contains reference of RovFotaArbiterManager.
     */
    private RovFotaArbiterManager mRovFotaArbiterManager = null;
    /**
     * Variable contains reference of IsmManager.
     */
    private IsmManager mIsmManager = null;
    /**
     * Member variable to store {@link VehiclePowerManager} object
     */
    private VehiclePowerManager mVehiclePowerManager;
    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_SRV_FUNCTION_ID);
    private final BroadcastReceiver mExtSrvMgnBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null && intent.getExtras() != null) {
                IBinder esmBinder = intent.getExtras().getBinder(Const.ESM_SERVICE);
                if (esmBinder != null) {
                    mLoggerInstance.info(RovFotaServiceLogId.ESM_BINDER_SUCCESSFUL);
                    TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "esmBinder is not null");
                    ExtSrvManager.setBinder(esmBinder);
                } else {
                    mLoggerInstance.info(RovFotaServiceLogId.ESM_BINDER_NOT_SUCCESSFUL);
                    TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "esmBinder is null");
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
            TraceLog.log(Log.INFO, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " mFwRebootBroadcastReceiver onReceive() : " + intent.toString());
            mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_FW_REBOOT_ONRECEIVE);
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
     * Boolean value to denote bind status.
     */
    private boolean mBindStatus = false;
    /**
     * Boolean value to denote ExtSrvManager bind by Service connection method.
     */
    private boolean mIsBindByServiceConnection = false;
    /**
     * String instance to store ROV FOTA state
     */
    private String mRovFotaState = RovFotaServiceConstants.RovFotaState.STATE_IDLE;
    /**
     * byte instance to store ROV FOTA value
     */
    private byte mUpdateStatusOfRov = CpuComServiceConstants.RovFotaUpdateStatus.NO_FOTA_EVENT;
    /**
     * Variable to hold the instance of IRovHmiNotifier.
     */
    private IRovHmiNotifier mIRovHmiNotifier;
    /**
     * Variable to save the SharedPreferences instance
     */
    private SharedPreferences mSharedPreferences;
    /**
     * Instance of RovEthernetManager
     */
    private IRovEthernet mRovEthernetManager;
    /**
     * Messenger for sending messages from ROVFotaService to ROVFotaHmi.
     */
    private Messenger mRovFotaHmiMessenger = null;
    /**
     * Flag indicating whether ROVFotaHMI service bound
     */
    private boolean mIsRovHmiBound;
    /**
     * Installation progress value for updating in UI
     **/
    private int mProgress = RovFotaServiceConstants.DEFAULT_BUNDLE_INT_VALUE;
    /**
     * Installation estimated time value for updating in UI
     **/
    private int mEstimatedTime = RovFotaServiceConstants.DEFAULT_REMAINING_TIME_VALUE;
    /**
     * Installation remaining time value for updating in UI
     **/
    private int mRemainingTime = RovFotaServiceConstants.DEFAULT_ESTIMATED_TIME_VALUE;
    /**
     * @brief Callback method of RovFotaHmi bind service,
     */
    private ServiceConnection mRovFotaHmiServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            ((RovFotaCpuComManager) mFotaCpuComManager).sendTbmAndDoorStatusRequest();
            int vehicleModelConfigValue = getVehicleBrandConfigValue();
            if (mIRovHmiNotifier != null) {
                mIRovHmiNotifier.updateVehicleModelValueToHmi(vehicleModelConfigValue);
            } else {
                mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_HMI_NOTIFIER_NULL);
            }

            // Messenger for sending messages from ROVFotaService to ROVFotaHMI
            mRovFotaHmiMessenger = new Messenger(service);
            mIsRovHmiBound = true;
            sendMessengerToRovFotaHmi();
            sendHybridTypetoHmi();
            TraceLog.exitLog();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " onHMIServiceDisconnected");
            mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_HMI_SERVICE_DISCONNECTED,
                    "onHMIServiceDisconnected");
            mRovFotaHmiMessenger = null;
            mIsRovHmiBound = false;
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
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "onAppStart ");
            mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_NOTIFY_APPSTART, "onAppStart");
            if (mVehiclePowerManager != null) {
                if (mFotaCpuComManager != null) {
                    ((RovFotaCpuComManager) mFotaCpuComManager).initialRequest();
                } else {
                    mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_CPUCOM_MANAGER_NULL);
                }
                mVehiclePowerManager.notifyStartComplete();
            } else {
                mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_VEHICLE_POWER_MANAGER_NULL);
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
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "onAppRestart ");
            mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_NOTIFY_APPRESTART, "onAppRestart");
            if (mVehiclePowerManager != null) {
                if (mFotaCpuComManager != null) {
                    ((RovFotaCpuComManager) mFotaCpuComManager).initialRequest();
                } else {
                    mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_CPUCOM_MANAGER_NULL);
                }
                mVehiclePowerManager.notifyRestartComplete();
            } else {
                mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_VEHICLE_POWER_MANAGER_NULL);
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
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "onAppStop ");
            mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_NOTIFY_APPSTOP, "onAppStop");
            if (mVehiclePowerManager != null) {
                mVehiclePowerManager.stopProcessingComplete();
            } else {
                mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_VEHICLE_POWER_MANAGER_NULL);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Application resume
         */
        @Override
        public void onAppResume() {
            TraceLog.entryLog();
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "onAppResume ");
            mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_NOTIFY_APPRESUME, "onAppResume");
            if (mVehiclePowerManager != null) {
                if (mFotaCpuComManager != null) {
                    ((RovFotaCpuComManager) mFotaCpuComManager).initialRequest();
                } else {
                    mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_CPUCOM_MANAGER_NULL);
                }
                mVehiclePowerManager.notifyResumeComplete();
            } else {
                mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_VEHICLE_POWER_MANAGER_NULL);
            }
            if (mIsmManager != null) {
                mIsmManager.startSubscribingToIsmSystemState();
            }
            TraceLog.exitLog();
        }
    };
    /**
     * @brief Interface implementation for registerCallback,
       unRegisterCallback and registerSyncConnection
     */
    private ServiceConnection mSyncConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "onServiceConnected ");
            mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_ONSERVICE_CONNECTED);
            registerToExtendedServiceManager(service);
            mIsBindByServiceConnection = RovFotaServiceConstants.TRUE;
            mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_ONSERVICE_CONNECTED_ISBIND_BY_SERVICE_CONNECTION,
                    "mIsBindByServiceConnection: " + mIsBindByServiceConnection);
            TraceLog.exitLog();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "onServiceDisconnected ");
            mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_ONSERVICE_DISCONNECTED);
            mExtSrvManager = null;
            TraceLog.exitLog();
        }
    };

    /**
     * Method for sending messenger instance to ROVFotaHMI indicating EV
     */
    private void sendHybridTypetoHmi() {
        TraceLog.entryLog();
        try {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE_EV,
                    " sending EV Messenger To Rov FOTA HMI");
            mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_EV_SEND_MESSENGER_INSTANCE_TO_ROVFOTAHMI,
                    "sending EV Messenger To Rov FOTA HMI");
            Message msg = Message.obtain(null, MSG_REGISTER_CLIENT_EV);
            Bundle bundle = new Bundle();
            bundle.putBoolean(ROV_FOTA_VEHICLE_LINE, checkVehicleLineIsEv());
            msg.setData(bundle);
            mRovFotaHmiMessenger.send(msg);
        } catch (RemoteException e) {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE_EV,
                    " RemoteException " + e);
            mLoggerInstance.info(RovFotaServiceLogId
                            .ROVFOTA_SERVICE_EV_SEND_MESSENGER_INSTANCE_TO_ROVFOTAHMI_FAILED,
                    "RemoteException ");
        }
        TraceLog.exitLog();
    }

    /**
     * Method for sending messenger instance to ROVFotaHMI
     */
    private void sendMessengerToRovFotaHmi() {
        TraceLog.entryLog();
        try {
            if (mRovFotaHmiMessenger != null && mIsRovHmiBound) {
                Message msg = Message.obtain(null, MSG_REGISTER_CLIENT);
                // Sending Messenger instance running in ROVFotaService.
                msg.replyTo = mRovFotaServiceMessenger;
                mRovFotaHmiMessenger.send(msg);
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        " sent Messenger To Rov FOTA HMI");
                mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_SEND_MESSENGER_INSTANCE_TO_ROVFOTAHMI,
                        "sent Messenger To Rov FOTA HMI");
            }
        } catch (RemoteException e) {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " RemoteException " + e);
            mLoggerInstance.info(RovFotaServiceLogId
                            .ROVFOTA_SERVICE_SEND_MESSENGER_INSTANCE_TO_ROVFOTAHMI_FAILED,
                    "RemoteException ");
        }
        TraceLog.exitLog();
    }

    /**
     * @param intent : Intent passed while calling bind service.
     * @return IBinder : Return the binder object.
     * @brief This method is called when other application bind with the RovFota service.
     */
    @Override
    public IBinder onBind(Intent intent) {
        TraceLog.entryLog();
        mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_NOTIFY_ONBIND, "onBind CAlled");
        if (!mBindStatus) {
            bindExtendedService(intent);
        }
        TraceLog.exitLog();
        return mRovFotaServiceBinder;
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
        TraceLog.entryLog();
        mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_ONSTARTCOMMNAD);
        if (!mBindStatus) {
            bindExtendedService(intent);
        }
        TraceLog.exitLog();
        return Service.START_STICKY;
    }

    /**
     * @brief Initializing RovFotaService managers to update HMI
     */
    @Override
    public void onCreate() {
        TraceLog.entryLog();
        mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_ONCREATE);
        super.onCreate();
        mVehicleCfgManager = VehicleCfgManager.getInstance();
        TraceLog.exitLog();
    }

    /**
     * This method will trigger when ROVFotaService initialisation needed.
     */
    private void init() {
        TraceLog.entryLog();
        mVehiclePowerManager = new VehiclePowerManager();
        mFotaCpuComManager = RovFotaCpuComManager.getInstance(this);
        mRovFotaArbiterManager = RovFotaArbiterManager.getInstance(this);
        mIsmManager = IsmManager.getInstance(this);
        mSharedPreferences = getSharedPreferences(RovFotaServiceConstants
                .ROV_FOTA_SERVICE_PREF, 0); // 0 - for private mode
        mRovEthernetManager = RovEthernetManager.getInstance(this);
        mIRovHmiNotifier = new RovHmiNotifier(new RovHmiAdapter(this), this);

        //Bind RovFotaHmi Service
        Intent intentBindRovFotaHmi = new Intent(RovFotaServiceConstants.ROV_FOTA_HMI_PACKAGE_NAME);
        intentBindRovFotaHmi.setClassName(RovFotaServiceConstants.ROV_FOTA_HMI_PACKAGE_NAME,
                RovFotaServiceConstants.ROV_FOTA_HMI_SERVICE_NAME);
        bindService(intentBindRovFotaHmi, mRovFotaHmiServiceConnection, BIND_AUTO_CREATE);

        // Broadcast receiver for triggering reboot of ExtService.
        IntentFilter intentFilterExt = new IntentFilter(Const.ESM_REBOOT_ACTION_INTENT);
        registerReceiver(mExtSrvMgnBroadcastReceiver, intentFilterExt, Const.ACCESS_MELCO_SERVICES,
                null);

        //Register intent to listen broadcast of framework service reboot
        IntentFilter intent = new IntentFilter(Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT);
        registerReceiver(mFwRebootBroadcastReceiver, intent, Const.ACCESS_MELCO_SERVICES, null);
        TraceLog.entryLog();
    }

    /**
     * This method will trigger when ROV_UpdateStatus notification is received.
     *
     * @param delayProhibited   - Delay prohibited value for ROV update.
     * @param updateStatusOfRov - ROV notification status
     */
    @Override
    public void notifyRovUpdateStatusData(byte delayProhibited, byte updateStatusOfRov) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                " RovUpdateService notifyRovUpdateStatusData delayProhibited " + delayProhibited);
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                " RovUpdateService notifyRovUpdateStatusData updateStatusOfRov " + updateStatusOfRov);
        mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_DELAY_PROHIBITED_VALUE,
                "delayProhibited " + delayProhibited);
        mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_DELAY_UPDATE_STATUS_ROV_VALUE,
                "updateStatusOfRov " + updateStatusOfRov);
        mUpdateStatusOfRov = updateStatusOfRov;
        switch (updateStatusOfRov) {
            case CpuComServiceConstants.RovFotaUpdateStatus.WAITING_FOR_HMI_ACCEPTANCE:
                resetUpdateValues();
                if (mRovEthernetManager != null) {
                    // As part of CACDF-149063, saved preferences will be cleared when
                    // WAITING_FOR_HMI_ACCEPTANCE received.
                    mRovEthernetManager.clearSharedPreference();

                    //As part of CACAQ-21059, UDP and TCP ports will be opened in case of WAITING_FOR_HMI_ACCEPTANCE.
                    mRovEthernetManager.registerToSgwNetwork();
                }

                if (mIsmManager != null) {
                    if (mIsmManager.getESystemState() == ESystemState.TIMED
                            || mIsmManager.getESystemState() == ESystemState.STANDBY) {
                        requestInstallationAndUpdateHmi(delayProhibited);
                    } else {
                        mLoggerInstance.info(RovFotaServiceLogId
                                .ROVFOTA_SERVICE_WAITING_HMI_ACCEPT_NOT_TIMED_OR_STANDBY);
                    }
                } else {
                    TraceLog.log(Log.INFO, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                            "notifyRovUpdateStatusData mIsmManager null");
                    mLoggerInstance.warn(Log.WARN, RovFotaServiceLogId.ROVFOTA_SERVICE_ISM_MANAGER_IS_NULL);
                }
                break;
            case INSTALLING_FOTA_UPDATE:

                if (mRovEthernetManager != null) {
                    if (mRovEthernetManager.isSocketThreadNotAlive()) {
                        mRovEthernetManager.registerToSgwNetwork();
                    } else {
                        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                                "Socket thread is already alive");
                        mLoggerInstance.warn(Log.WARN, RovFotaServiceLogId.ROVFOTA_SERVICE_SOCKET_THREAD_IS_ALIVE);
                    }
                }
                mRovFotaState = RovFotaServiceConstants.RovFotaState.STATE_INSTALLATION_PROGRESS;
                if (mIsmManager.getESystemState() == ESystemState.TIMED
                        || mIsmManager.getESystemState() == ESystemState.STANDBY) {

                    TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                            " Installing fota update received in timed state " + updateStatusOfRov);
                    mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_INSTALLING_FOTA_UPDATE_IN_TIMED_STATE,
                            "updateStatusOfRov " + updateStatusOfRov);
                    if (mIRovHmiNotifier != null) {
                        mIRovHmiNotifier.progressMessageToHmi(mProgress, mRemainingTime, mEstimatedTime);
                    } else {
                        mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_HMI_NOTIFIER_NULL);
                    }

                } else {
                    TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                            " Installing fota update received not in timed state " + updateStatusOfRov);
                    mLoggerInstance.info(RovFotaServiceLogId
                                    .ROVFOTA_SERVICE_INSTALLING_FOTA_UPDATE_IN_NON_TIMED_STATE,
                            "updateStatusOfRov " + updateStatusOfRov);
                }
                break;
            case CpuComServiceConstants.RovFotaUpdateStatus.SUCCESSFUL_FOTA_UPDATE:
                closeEthernetConnections();
                if (mIRovHmiNotifier != null) {
                    mIRovHmiNotifier.updateRebootToHmi();
                } else {
                    mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_HMI_NOTIFIER_NULL);
                }

                if (mIsmManager.getESystemState() == ESystemState.TIMED
                        || mIsmManager.getESystemState() == ESystemState.STANDBY) {
                    mRovFotaState = RovFotaServiceConstants.RovFotaState.STATE_POST_INSTALLATION;
                    if (mRovEthernetManager != null) {
                        mRovEthernetManager.saveUpdateStatusInPreference();
                    }
                } else {
                    mRovFotaState = RovFotaServiceConstants.RovFotaState.STATE_IDLE;
                    if (mRovEthernetManager != null && mIRovHmiNotifier != null) {
                        mIRovHmiNotifier.updateCompleteToHmi(mRovEthernetManager.getWhatsNewMessageFromPreference());
                    }
                }
                onRovStatusChangeNotifyArbiter();
                break;
            case CpuComServiceConstants.RovFotaUpdateStatus.SUCCESSFUL_FOTA_FAILURE_ROLLBACK:
            case CpuComServiceConstants.RovFotaUpdateStatus.FOTA_FAILURE_COMPLETE:
                if (mIRovHmiNotifier != null) {
                    if (mIsmManager.getUserOnOffState()) {
                        mIRovHmiNotifier.errorMessageToHmi(updateStatusOfRov);
                    } else {
                        mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_HMI_NOTIFIER_RADIO_OFF);
                        if (mSharedPreferences != null) {
                            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                                    "mSharedPreferences is not null");
                            mLoggerInstance.info(RovFotaServiceLogId
                                    .ROVFOTA_SERVICE_HMI_NOTIFIER_SHARED_PREFERENCE_IS_NOT_NULL_WHILE_SAVING);
                            saveIntValueToSharedPreference(RovFotaServiceConstants
                                            .ROV_FOTA_SERVICE_UPDATE_STATUS_ERROR_POPUP,
                                    updateStatusOfRov);
                        } else {
                            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                                    "mSharedPreferences is null");
                            mLoggerInstance.info(RovFotaServiceLogId
                                    .ROVFOTA_SERVICE_HMI_NOTIFIER_SHARED_PREFERENCE_IS_NULL_WHILE_SAVING);
                        }
                    }
                } else {
                    mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_HMI_NOTIFIER_NULL);
                }
                mRovFotaState = RovFotaServiceConstants.RovFotaState.STATE_IDLE;
                closeEthernetConnections();
                break;
            case CpuComServiceConstants.RovFotaUpdateStatus.NO_FOTA_EVENT:
                mRovFotaState = RovFotaServiceConstants.RovFotaState.STATE_IDLE;
                closeEthernetAndSendStatusToHmi();
                break;
            default:
                if (mRovFotaArbiterManager != null) {
                    mRovFotaArbiterManager.requestInstallationFinished();
                }
                break;
        }

        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                " RovUpdateService notifyRovUpdateStatusData mRovFotaState " + mRovFotaState);
        mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_NOTIFY_ROV_UPDATE_STATUS,
                "mRovFotaState " + mRovFotaState);
        sendUpdateStatusToArbiter();
        TraceLog.exitLog();
    }

    private void closeEthernetAndSendStatusToHmi() {
        TraceLog.entryLog();
        closeEthernetConnections();
        if (mIRovHmiNotifier != null) {
            mIRovHmiNotifier.sendCloseStatusToHmi();
        } else {
            mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_HMI_NOTIFIER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * Method used to trigger installation request
     * @param delayProhibited - Delay prohibited value for ROV update.
     */
    private void requestInstallationAndUpdateHmi(byte delayProhibited) {
        TraceLog.entryLog();
        if (mRovFotaArbiterManager != null) {
            mRovFotaArbiterManager.requestInstallation();

            boolean mIsRequestInstallationSucceed = mRovFotaArbiterManager.getRequestInstallationStatus();
            ERequestApproverState mERequestApproverState = mRovFotaArbiterManager.getERequestApproverState();
            mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_ON_ISM_SYSTEM_STATE_TIMED,
                    " onIsmSystemStateTimed Called: isRequestInstallationSucceed "
                            + mIsRequestInstallationSucceed + " , Approver State "
                            + mERequestApproverState + " , Rov state "
                            + mRovFotaState);
            if ((!mIsRequestInstallationSucceed && mERequestApproverState
                    == ERequestApproverState.ON_REQUEST_GRANTED)
                    || (mIsRequestInstallationSucceed && mERequestApproverState
                    != ERequestApproverState.ON_REQUEST_DENIED)) {
                int vehicleLineConfigValue = getVehicleBrandConfigValue();
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        " vehicleLineConfigValue" + vehicleLineConfigValue);
                mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_VEHICLE_LINE_CONFIGURATION_VALUE,
                        " vehicleLineConfigValue" + vehicleLineConfigValue);
                if (mIRovHmiNotifier != null) {
                    mRovFotaState = RovFotaServiceConstants.RovFotaState.STATE_PRE_INSTALLATION;
                    if (delayProhibited == CpuComServiceConstants.RovFotaDelayProhibited.DELAY_PROHIBITED) {
                        mLoggerInstance.info(RovFotaServiceLogId
                                .ROVFOTA_SERVICE_WAITING_HMI_ACCEPT_DELAY_PROHIBITED);
                        mIRovHmiNotifier.updateRequestToHmi(RovFotaServiceConstants.DELAY_PROHIBITED_TRUE,
                                vehicleLineConfigValue);
                    } else {
                        mLoggerInstance.info(RovFotaServiceLogId
                                .ROVFOTA_SERVICE_WAITING_HMI_ACCEPT_DELAY_NOT_PROHIBITED);
                        mIRovHmiNotifier.updateRequestToHmi(RovFotaServiceConstants.DELAY_PROHIBITED_FALSE,
                                vehicleLineConfigValue);
                    }
                } else {
                    mLoggerInstance.warn(RovFotaServiceLogId
                            .ROVFOTA_SERVICE_NOTIFY_ROV_UPDATE_STATUS_DATA_HMI_NOTIFIER_NULL);
                }
            } else {
                TraceLog.log(Log.WARN, sTAG, " onIsmSystemStateTimed arbiter condition not matched");
                mLoggerInstance.info(RovFotaServiceLogId
                        .ROVFOTA_SERVICE_ON_ISM_SYSTEM_STATE_ARBITER_CONDITION_NOT_MATCHED);
            }
        } else {
            mLoggerInstance.info(RovFotaServiceLogId
                    .ROVFOTA_SERVICE_ARBITER_SERVICE_MANAGER_IS_NULL_IN_NOTIFY_ROV_UPDATE_STATUS_DATA);
            TraceLog.log(Log.INFO, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " mRovFotaArbiterManager is null in notifyRovUpdateStatusData ");
        }
        TraceLog.exitLog();
    }

    /**
     * Method used to close all the opened ethernet sockets
     */
    private void closeEthernetConnections() {
        TraceLog.entryLog();
        if (mRovEthernetManager != null) {
            mRovEthernetManager.unRegisterFromSgwNetwork();
        }
        TraceLog.exitLog();
    }

    /**
     * @param driverDoorStatus    - value for driver door status
     * @param passengerDoorStatus - value fro passenger door status
     * @brief Interface to notify door status.
     */
    @Override
    public void notifyDoorStatusData(byte driverDoorStatus, byte passengerDoorStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                " RovUpdateService notifyDoorStatusData driverDoorStatus "
                        + driverDoorStatus
                        + " passengerDoorStatus "
                        + passengerDoorStatus);
        mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_NOTIFY_DOOR_STATUS_ROV_VALUE,
                " driverDoorStatus "
                        + driverDoorStatus
                        + " passengerDoorStatus "
                        + passengerDoorStatus);
        if (driverDoorStatus == CpuComServiceConstants.RovDoorStatus.OPEN
                || passengerDoorStatus == CpuComServiceConstants.RovDoorStatus.OPEN) {
            if (mRovFotaState.equalsIgnoreCase(RovFotaServiceConstants.RovFotaState.STATE_PRE_INSTALLATION)) {
                mRovFotaState = RovFotaServiceConstants.RovFotaState.STATE_IDLE;
                closeEthernetAndSendStatusToHmi();
            } else {
                mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_DOOR_STATUS_NOT_PRE_INSTALL);
            }
        } else {
            mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_DOOR_STATUS_NOT_OPEN);
        }
        TraceLog.exitLog();
    }

    /**
     * @param connectionStatus - value for TBM connection status.
     * @brief Interface to notify connection status.
     */
    @Override
    public void notifyConnectionStatusData(boolean connectionStatus) {
        TraceLog.entryLog();
        if (mIRovHmiNotifier != null) {
            mIRovHmiNotifier.sendConnectionStatusToHmi(connectionStatus);
        } else {
            mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_HMI_NOTIFIER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * This method will trigger ArbiterManager communication.
     */
    private void sendUpdateStatusToArbiter() {
        TraceLog.entryLog();
        if (mRovFotaArbiterManager != null) {
            mLoggerInstance.info(RovFotaServiceLogId
                    .ROVFOTA_SERVICE_ARBITER_SERVICE_MANAGER_IS_NOT_NULL_IN_SEND_UPDATESTATUS_TO_ARBITER);
            mLoggerInstance.info(RovFotaServiceLogId
                    .ROVFOTA_SERVICE_SEND_UPDATESTATUS_TO_ARBITER_STATE, " mRovFotaState:"
                    + mRovFotaState);
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " mRovFotaArbiterManager is not null in sendUpdateStatusToArbiter ");
            if (mRovFotaState.equalsIgnoreCase(RovFotaServiceConstants.RovFotaState.STATE_IDLE)
                    && ((mUpdateStatusOfRov == CpuComServiceConstants.RovFotaUpdateStatus.NO_FOTA_EVENT)
                    || mUpdateStatusOfRov > CpuComServiceConstants.RovFotaUpdateStatus.FOTA_FAILURE_COMPLETE)) {
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        " Update Ongoing, Update Complete, Update Failed ");
                mRovFotaArbiterManager.requestInstallationFinished();
                mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_SEND_INSTALLATION_FINISHED_TO_ROVFOTAARBITER);
            }
        } else {
            mLoggerInstance.info(RovFotaServiceLogId
                    .ROVFOTA_SERVICE_ARBITER_SERVICE_MANAGER_IS_NULL_IN_SEND_UPDATESTATUS_TO_ARBITER);
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " mRovFotaArbiterManager is null in sendUpdateStatusToArbiter ");
        }
        TraceLog.exitLog();
    }

    @Override
    public void onHmiActionSendCommand(AbstractCommand command) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                "onHmiActionSendCommand called for sending command to RovFotaCpuComManager");
        mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_HMI_ACTION_SEND_COMMAND);
        if (mFotaCpuComManager != null) {
            mFotaCpuComManager.sendCommand(command);
        } else {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "onHmiActionSendCommand mFotaCpuComManager null");
            mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_HMI_ACTION_SEND_CPUCOM_MANAGER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method triggers when button action for fail received from FotaHMI
     */
    @Override
    public void onRovStatusChangeNotifyArbiter() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                " onRovUpdateStatusChanged called for sending no update available to Arbiter ");
        if (mRovFotaArbiterManager != null) {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " onRovUpdateStatusChanged Called ");
            mLoggerInstance.info(RovFotaServiceLogId.ON_ROV_ACTION_STATE_CHANGED,
                    " OK, CLOSE or UpdateLater Pressed ");
            mRovFotaArbiterManager.requestInstallationFinished();
        } else {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " onRovStatusChanged called, mRovFotaArbiterManager is null ");
        }
        TraceLog.exitLog();
    }

    /**
     * This method will trigger when ISM System State Changed
     */
    @Override
    public void onIsmSystemStateTimedOrExitFromTimed() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                " onIsmSystemStateChanged Called" + mUpdateStatusOfRov);
        mLoggerInstance.info(RovFotaServiceLogId.ON_ISM_SYSTEM_STATE_CHANGED,
                " onIsmSystemStateChanged Called" + mUpdateStatusOfRov);
        sendSystemStateToRovFotaHmi();
        TraceLog.exitLog();
    }

    /**
     * Method triggered from {@link IsmManager} when ISM service
     * connection is successful.
     */
    @Override
    public void onIsmServiceConnected() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                " onIsmServiceConnected called in ROVFotaService ");
        mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_ISM_SERVICE_CONNECTION_STATUS_CONNECTED);
        sendUpdateStatusToArbiter();
        TraceLog.exitLog();
    }

    @Override
    public void onUserOnOffSateChanged(boolean isUserOn) {
        if (isUserOn) {
            int rovUpdateStatusErrorCode = mSharedPreferences
                    .getInt(RovFotaServiceConstants.ROV_FOTA_SERVICE_UPDATE_STATUS_ERROR_POPUP,
                            DEFAULT_BUNDLE_INT_VALUE);
            mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_USER_ONOFF_STATUS_CHANGE,
                    "rovUpdateStatusErrorCode-" + rovUpdateStatusErrorCode);
            TraceLog.log(sTAG, "onUserOnOffSateChanged :"
                    + "rovUpdateStatusErrorCode-" + rovUpdateStatusErrorCode);
            if (rovUpdateStatusErrorCode != DEFAULT_BUNDLE_INT_VALUE) {
                switch (rovUpdateStatusErrorCode) {
                    case CpuComServiceConstants.RovFotaUpdateStatus.SUCCESSFUL_FOTA_FAILURE_ROLLBACK:
                    case CpuComServiceConstants.RovFotaUpdateStatus.FOTA_FAILURE_COMPLETE:
                        if (mIRovHmiNotifier != null) {
                            mIRovHmiNotifier.errorMessageToHmi(rovUpdateStatusErrorCode);
                        } else {
                            mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_HMI_NOTIFIER_NULL);
                        }
                        break;
                    default:
                        break;
                }
                saveIntValueToSharedPreference(RovFotaServiceConstants.ROV_FOTA_SERVICE_UPDATE_STATUS_ERROR_POPUP,
                        DEFAULT_BUNDLE_INT_VALUE);
            }
        } else {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " onUserOnOffSateChanged called in ROVFotaService - isUserOn: " + false);
            mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_ISM_SERVICE_CONNECTION_UDER_ON_OFF_FALSE);
        }
    }

    /**
     * @param key   - key value for the data
     * @param value - value of the data
     * @brief sending value to shared preference
     */
    private void saveIntValueToSharedPreference(String key, int value) {
        TraceLog.entryLog();
        SharedPreferences.Editor editor = mSharedPreferences.edit();
        editor.putInt(key, value);
        editor.apply();
        mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_SAVE_INT_IN_PREF,
                "key-" + key + " value-" + value);
        TraceLog.log(sTAG, "saveIntValueToSharedPreference :"
                + "key-" + key + " value-" + value);
        TraceLog.exitLog();
    }

    /**
     * This method will return  vehicle brand config value.
     *
     * @return vehicle brand config value
     */
    private int getVehicleBrandConfigValue() {
        TraceLog.entryLog();
        VCByte vehicleBrandConfigValue = new VCByte();
        VehicleCfgManager.getInstance().getByte(RovFotaServiceConstants.VehicleConfigProxy
                .VEHICLE_BRAND_CONFIGURATION, vehicleBrandConfigValue);
        TraceLog.exitLog();
        return vehicleBrandConfigValue.value;
    }

    /**
     * @return Boolean : Is current vehicle line is WL.
     * @brief This function is called for check vehicle line.
     */
    private Boolean checkVehicleLineIsWl() {
        TraceLog.entryLog();
        VCByte vehicleBrandConfigValue = new VCByte();
        VehicleCfgManager.getInstance().getByte(RovFotaServiceConstants.VehicleConfigProxy
                .VEHICLE_LINE_CONFIGURATION, vehicleBrandConfigValue);
        int vehicleLineConfiguration = vehicleBrandConfigValue.value;
        mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_VEHICLE_LINE_VALUE_ONSTART_COMMAND,
                "vehicleLineConfiguration-" + vehicleLineConfiguration);
        TraceLog.exitLog();
        return vehicleLineConfiguration == VsmServiceInterfaceConstants.VehicleLineConfiguration.WL;
    }

    /**
     * @return Boolean : Is current vehicle line is EV.
     * @brief This function is called for check vehicle line.
     */
    private Boolean checkVehicleLineIsEv() {
        TraceLog.entryLog();
        VCByte vehicleEvConfigValue = new VCByte();
        VehicleCfgManager.getInstance().getByte(RovFotaServiceConstants.VehicleConfigProxy
                .VEHICLE_HYBRID_TYPE, vehicleEvConfigValue);
        int vehicleEvLineConfiguration = vehicleEvConfigValue.value;
        mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_VEHICLE_LINE_VALUE_ONSTART_COMMAND_FOR_EV,
                "vehicleEvLineConfiguration-" + vehicleEvLineConfiguration);
        TraceLog.exitLog();
        return vehicleEvLineConfiguration != 0;
    }

    /**
     * @return boolean : Is current vehicle line is DT25.
     * @brief This function is called for checking vehicle line is DT25.
     */
    public boolean checkVehicleLineIsDttwentyFive() {
        TraceLog.entryLog();
        VCString vehicleModelValue = new VCString();
        VehicleCfgManager.getInstance().getString(RovFotaServiceConstants.VehicleConfigProxy.PROXY_VEHICLE_MODEL,
                vehicleModelValue);
        String vehicleModel = vehicleModelValue.value;

        VCByte vehicleYearValue = new VCByte();
        VehicleCfgManager.getInstance().getByte(RovFotaServiceConstants.VehicleConfigProxy.PROXI_MODEL_YEAR,
                vehicleYearValue);
        int vehicleYear = vehicleYearValue.value;
        mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_ON_START_VEHICLE_LINE_PRI_CONFIG,
                "vehicleModel: " + vehicleModel + " vehicleYear: " + vehicleYear);
        TraceLog.exitLog();
        return vehicleModel.equals(VsmServiceInterfaceConstants.VehicleModelString.DT)
                && vehicleYear >= VsmServiceInterfaceConstants.ModelYear.TWENTYFIVE;
    }

    /**
     * @param vehicleConfigReaderBinder IBinder service
     * @brief Method to initiate VehicleConfig Reader service.
     */
    private void initiateVehicleConfigReaderService(IBinder vehicleConfigReaderBinder) {
        mVehicleCfgManager.setVehicleConfigReaderBinder(vehicleConfigReaderBinder);
        String vehicleConfigBinder = "vehicleConfigReader" + vehicleConfigReaderBinder;
        mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_SERVICE_VEHICLECONFIG_READER_BINDER,
                vehicleConfigBinder);
        TraceLog.log(Log.INFO, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                "vehicle Config Reader Binder" + vehicleConfigBinder);
    }

    /**
     * @brief sending command to {@link RovFotaCpuComManager}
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
     * @brief set cpucom binder
     */
    @Override
    public void setCpuComBinder(IBinder service) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method call on destroy.
     */
    @Override
    public void onDestroy() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_ON_DESTROY_CALLED);
        super.onDestroy();
        TraceLog.entryLog();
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
            extSrvMngIntent.putExtra(RovFotaServiceConstants.ROVFOTA_BINDER_TYPE,
                    DEFAULT_BUNDLE_INT_VALUE);
            if (getApplicationContext().bindService(extSrvMngIntent, mSyncConnection, Context
                    .BIND_AUTO_CREATE)) {
                mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_BIND_EXTENDED_SERVICE_SUCCESS);
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "Service binding successful");
                TraceLog.log(sTAG, "Service binding successful");
            } else {
                mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_BIND_EXTENDED_SERVICE_FAILED);
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "Service binding failed");
                TraceLog.log(sTAG, "Service binding failed");
            }
        } catch (SecurityException exception) {
            mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_EXCEPTION_WHILE_BINDING_ESM_SERVICE,
                    "Exception " + exception.getMessage());
        }
        TraceLog.entryLog();
    }

    /**
     * Binding services of ExtSrvMngService for communicating to VCPU.
     */
    private void bindExtendedService(Intent intent) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_HMI, "bindExtendedService ");
        mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_BIND_EXTENDED_SERVICE);
        if (intent != null && intent.getExtras() != null
                && intent.getExtras().getBinder(ESM_SERVICE) != null) {
            mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_STARTED_FROM_ESM_SERVICE);
            IBinder service = intent.getExtras().getBinder(ESM_SERVICE);
            if (service != null) {
                registerToExtendedServiceManager(service);
            } else {
                mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_STARTED_FROM_ESM_SERVICE_BINDER_NUL);
            }
        } else {
            mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_STARTED_FROM_NOT_FROM_ESM_SERVICE);
            bindEsmService();
        }
        if (mIsmManager != null) {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "onStartCommand mIsmManager not null");
            mIsmManager.bindService(getApplicationContext());
            mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_ONSTARTCOMMNAD_ISM_MANAGER_NOT_NULL);
        } else {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "onStartCommand mIsmManager null");
        }
        TraceLog.exitLog();
    }

    /**
     * @param esmBinder IBinder of ExtendedServiceManager service.
     * @brief method to register extended service manager
     */
    private void registerToExtendedServiceManager(IBinder esmBinder) {
        TraceLog.entryLog();
        mLoggerInstance.warn(Log.WARN, RovFotaServiceLogId.ROVFOTA_SERVICE_REGISTER_TO_EXTENDED_SERVICE);
        if (esmBinder != null) {
            mBindStatus = true;
            mLoggerInstance.warn(Log.WARN, RovFotaServiceLogId.ROVFOTA_SERVICE_REGISTER_TO_EXTENDED_SERVICE_NOT_NULL);
            ExtSrvManager.setBinder(esmBinder);
            mExtSrvManager = ExtSrvManager.getInstance();
            IBinder vehicleConfigReaderBinder = mExtSrvManager.getService(Const
                    .VEHICLE_CONFIG_READER_SERVICE);
            initiateVehicleConfigReaderService(vehicleConfigReaderBinder);
            if (checkVehicleLineIsWl() || checkVehicleLineIsDttwentyFive()) {
                mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_VEHICLE_LINE_ENABLING_SERVICE);
                init();
                subscribeVcpuAndVehiclePower();
            } else {
                mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_VEHICLE_LINE_DISABLING_SERVICE);
                if (mIsBindByServiceConnection) {
                    unbindService(mSyncConnection);
                    mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_TO_EXTSERVICE_UNBIND);
                }
            }
        } else {
            mLoggerInstance.warn(Log.WARN, RovFotaServiceLogId.ROVFOTA_SERVICE_REGISTER_TO_EXTENDED_SERVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to subscribe VehiclePower and VCPU signal
     */
    private void subscribeVcpuAndVehiclePower() {
        TraceLog.entryLog();
        IBinder cpuComServiceBinder = mExtSrvManager.getService(Const.CPU_COM_SERVICE);
        if (cpuComServiceBinder != null) {
            mFotaCpuComManager.setCpuComBinder(cpuComServiceBinder);
        } else {
            TraceLog.log(Log.WARN, sTAG,
                    "cpuComServiceBinder is null ");
        }
        if (mVehiclePowerManager != null) {
            mVehiclePowerManager.init();
            mVehiclePowerManager.subscribe(mVehiclePowerServiceListener);
            mLoggerInstance.warn(Log.WARN, RovFotaServiceLogId.ROVFOTA_SERVICE_VEHICLE_POWER_MANAGER_SUBSCRIBED);
        } else {
            TraceLog.log(sTAG,
                    "mVehiclePowerManager is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @param per     -> value of percentage.
     * @param remTime -> value of remaining time.
     * @param estTime -> value of estimated time.
     * @brief Callback method invoked from {@link RovEthernetManager}
     */
    @Override
    public void notifyUdpSocketDataReceived(int per, int remTime, int estTime) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                "notifyUdpSocketDataReceived called in Service class");
        mLoggerInstance.warn(Log.WARN, RovFotaServiceLogId.ROVFOTA_SERVICE_NOTIFIED_UDP_SOCKET_DATA_IN_ROVFOTASERVICE);

        if (mUpdateStatusOfRov == WAITING_FOR_HMI_ACCEPTANCE) {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "Current update status is " + mUpdateStatusOfRov + " So send estimated time to HMI");
            mLoggerInstance.warn(Log.WARN,
                    RovFotaServiceLogId.ROVFOTA_SERVICE_SEND_ESTIMATED_TIME_IN_FORCED_AND_WAITING_STATUS);
            if (mIRovHmiNotifier != null) {
                mIRovHmiNotifier.estimatedTimeToHmi(estTime);
            }
            return;
        }

        if (mIRovHmiNotifier != null) {
            mProgress = per;
            mRemainingTime = remTime;
            mEstimatedTime = estTime;
            mIRovHmiNotifier.progressMessageToHmi(mProgress, mRemainingTime, mEstimatedTime);
        }

        TraceLog.exitLog();
    }

    /**
     * @param message               - value of message
     * @param shouldCombineMessage : should add whats new message with the previous received message.
     * @brief Callback method invoked when message received from TCP socket.
     */
    @Override
    public void notifyTcpSocketDataReceived(String message, boolean shouldCombineMessage) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                "notifyTcpSocketDataReceived called in Server class " + message);
        mLoggerInstance.warn(Log.WARN, RovFotaServiceLogId.ROVFOTA_SERVICE_NOTIFIED_TCP_SOCKET_DATA_IN_SERVER,
                "message " + message);
        if (mRovEthernetManager != null) {
            mRovEthernetManager.saveWhatsNewMessageInPreference(message, shouldCombineMessage);
        }
        TraceLog.exitLog();
    }

    /**
     * Method triggered send even on complete message from HMI.
     */
    @Override
    public void onUpdateCompleteReceivedFromHmiAction() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                "onUpdateCompleteFromHmiReceived in RovService");
        mLoggerInstance.warn(Log.WARN, RovFotaServiceLogId.ROVFOTA_SERVICE_UPDATE_COMPLETE_RECEIVED_IN_SERVICE);

        if (mRovEthernetManager != null) {
            // When What's New popup is closed all saved values will be cleared.
            mRovEthernetManager.clearSharedPreference();
        } else {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "mRovEthernetManager is null while clearing saved value from preference");
            mLoggerInstance.warn(Log.WARN, RovFotaServiceLogId.ROVFOTA_SERVICE_ROVETHERNET_MANAGER_IS_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * Method triggered when forced update is scheduled to unlock.
     */
    @Override
    public void onHmiScheduleActionOtaLockStateUnlockRequest() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                "onHmiScheduleActionOtaLockStateUnlockRequest in RovService");
        mLoggerInstance.warn(Log.WARN, RovFotaServiceLogId.ROVFOTA_SERVICE_HMI_ACTION_OTA_UNLOCK);
        if (mIsmManager != null) {
            mIsmManager.sendLockStatusChangeNotification(EOtaLockState.OFF);
        } else {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "onHmiScheduleActionOtaLockStateUnlockRequest mIsmManager null");
            mLoggerInstance.warn(Log.WARN, RovFotaServiceLogId.ROVFOTA_SERVICE_ISM_MANAGER_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * Method called when Power button trigger received from {@link IsmManager}
     */
    @Override
    public void onPowerButtonPressed() {
        TraceLog.entryLog();
        if (mRovFotaState.equalsIgnoreCase(RovFotaServiceConstants
                .RovFotaState.STATE_INSTALLATION_PROGRESS)) {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "current state is progress" + mRovFotaState);
            mLoggerInstance.warn(Log.WARN, RovFotaServiceLogId.ROVFOTA_SERVICE_CURRENT_STATE_PROGRESS,
                    "mRovFotaState" + mRovFotaState);
            mIsmManager.sendMainStatusChangeNotificationUserOff();
        } else {
            try {
                Message msg = Message.obtain(null, MSG_POWER_BUTTON_PRESSED);
                mRovFotaHmiMessenger.send(msg);
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        "Power pressed event sent status to HMI");
                mLoggerInstance.warn(Log.WARN, RovFotaServiceLogId.ROVFOTA_SERVICE_SENT_POWER_BTN_STATUS_TO_HMI);
            } catch (RemoteException e) {
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        " RemoteException " + e);
                mLoggerInstance.info(RovFotaServiceLogId
                                .ROVFOTA_SERVICE_SEND_MESSENGER_INSTANCE_TO_ROVFOTAHMI_FAILED,
                        "RemoteException ");
            }
        }
    }

    /**
     * @brief This method triggers when 30 minute timer for TIMED state expires
     */
    @Override
    public void onTimeOutTimerExpired() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                "onTimeOutTimerExpired");
        mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_ON_TIME_OUT_TIMER_EXPIRED,
                "onTimeOutTimerExpired");
        if (mRovFotaArbiterManager != null) {
            mRovFotaArbiterManager.requestInstallationFinished();
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " onTimeOutTimerExpired, requestInstallationFinished sent to Arbiter ");
            mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_REQUEST_INSTALLATION_SENT_TO_ARBITER);
        } else {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " onTbmStatusChanged called, mTbmFotaArbiterManager is null ");
        }
        TraceLog.exitLog();
    }

    /**
     * Method for sending system state to ROVFotaHMI
     */
    private void sendSystemStateToRovFotaHmi() {
        TraceLog.entryLog();
        try {
            if (mRovFotaHmiMessenger != null && mIsRovHmiBound) {
                boolean systemState = IsmManager.getInstance(this).isTimedState();
                Message msg = Message.obtain(null, MSG_SYSTEM_STATE_CHANGE);
                Bundle bundle = new Bundle();
                bundle.putBoolean(KEY_SYSTEM_STATE, systemState);
                msg.setData(bundle);
                mRovFotaHmiMessenger.send(msg);
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        " sent system state To Rov FOTA HMI" + systemState);
                mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_SEND_SYSTEM_STATE_TO_ROVFOTAHMI,
                        "sent system state To Rov FOTA HMI" + systemState);
            } else {
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        "Sending system state to HMI failed" + mIsRovHmiBound);
                mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_SENDING_SYSTEM_STATE_TO_ROVFOTAHMI_FAILED,
                        "sending system state To Rov FOTA HMI failed" + mIsRovHmiBound);
            }
        } catch (RemoteException e) {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " RemoteException " + e);
            mLoggerInstance.info(RovFotaServiceLogId
                            .ROVFOTA_SERVICE_SEND_SYSTEM_STATE_TO_ROVFOTAHMI_FAILED,
                    "RemoteException ");
        }
        TraceLog.exitLog();
    }

    /**
     * Method is invoked after 1 minute user interaction timer expired in ROVFotaHMI
     *
     * @param msg instance of {@link Message}
     */
    private void updateIsmAfterUserInteractionExpired(Message msg) {
        TraceLog.entryLog();
        if (msg != null) {
            Bundle bundle = msg.getData();
            if (bundle != null) {
                boolean installationOngoing = bundle.getBoolean(KEY_INSTALLATION_STATUS);
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        " installationStatus received " + installationOngoing);
                mLoggerInstance.info(RovFotaServiceLogId
                                .ROVFOTA_SERVICE_INSTALLATION_STATUS_RECEIVED,
                        "Bundle received is not null " + installationOngoing);
                if (mIsmManager == null || !mIsmManager.isTimedState()) {
                    return;
                }
                if (installationOngoing) {
                    mIsmManager.sendMainStatusChangeNotificationUserOff();
                } else {
                    if (mRovFotaArbiterManager != null) {
                        mRovFotaArbiterManager.requestInstallationFinished();
                    } else {
                        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                                " mRovFotaArbiterManager is null ");
                        mLoggerInstance.info(RovFotaServiceLogId
                                        .ROVFOTA_SERVICE_ARBITER_INSTANCE_IS_NULL,
                                "Bundle received is null ");
                    }
                }
            } else {
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        " Bundle received is null ");
                mLoggerInstance.info(RovFotaServiceLogId
                                .ROVFOTA_SERVICE_BUNDLE_RECEIVED_IS_NULL,
                        "Bundle received is null ");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * Method is invoked when system state FULL received from ISM
     */
    @Override
    public void onIsmSystemStateFull() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "onIsmSystemStateFull");
        mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_SYSTEM_STATE_FULL_RECEIVED);
        if (mIsmManager != null) {
            mIsmManager.cancelThirtyMinuteTimer();
        } else {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "ISM Manager is NULL");
            mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_ISM_MANAGER_IS_NULL);
        }
        if (mRovFotaState.equalsIgnoreCase(RovFotaServiceConstants.RovFotaState.STATE_PRE_INSTALLATION)
                || mRovFotaState.equalsIgnoreCase(RovFotaServiceConstants.RovFotaState.STATE_POST_INSTALLATION)) {
            closeEthernetAndSendStatusToHmi();
        } else {
            mLoggerInstance.info(RovFotaServiceLogId
                    .ROVFOTA_SERVICE_ON_ISM_EXIT_SYSTEM_STATE_FULL_NOT_POST_PRE_INSTALL);
        }
        // Fixed as part of CACDF-148952
        sendWhatsNewPopup();
        TraceLog.exitLog();
    }

    /**
     * Method is invoked when system state other than FULL received from ISM
     */
    @Override
    public void onIsmSystemStateNonFull() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                "onIsmSystemStateNonFull");
        mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_SYSTEM_STATE_NON_FULL_RECEIVED);
        if (mIsmManager != null) {
            mIsmManager.startThirtyMinuteTimer();
        } else {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "ISM Manager is NULL");
            mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_ISM_MANAGER_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * This method is used to show Whats New popup after a successful update.
     */
    private void sendWhatsNewPopup() {
        TraceLog.entryLog();
        if (mRovEthernetManager != null) {
            boolean updateStatus = mRovEthernetManager.getUpdateStatusFromPreference();
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " onHMIServiceConnected, mRovEthernetManager is not null " + updateStatus);
            mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_HMI_SERVICE_CONNECTED,
                    "onHMIServiceConnected, mRovEthernetManager is not null" + updateStatus);
            if (updateStatus && mIRovHmiNotifier != null) {
                // Show Whats New Popup
                mIRovHmiNotifier.updateCompleteToHmi(mRovEthernetManager.getWhatsNewMessageFromPreference());
            }
        } else {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " onHMIServiceConnected, mRovEthernetManager is null ");
            mLoggerInstance.info(RovFotaServiceLogId
                            .ROVFOTA_SERVICE_HMI_SERVICE_CONNECTED_BUT_ROV_ETHERNET_MNAGER_IS_NULL,
                    "onHMIServiceConnected, mRovEthernetManager is null");
        }
        TraceLog.exitLog();
    }

    /**
     * This method is called when new Fota_Status = 03 received.
     */
    private void resetUpdateValues() {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                " reset Update Values to default ");
        mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_RESET_ALL_VALUES_TO_DEFAULT,
                "reset Update Values to default");
        mProgress = RovFotaServiceConstants.DEFAULT_BUNDLE_INT_VALUE;
        mRemainingTime = RovFotaServiceConstants.DEFAULT_REMAINING_TIME_VALUE;
        mEstimatedTime = RovFotaServiceConstants.DEFAULT_ESTIMATED_TIME_VALUE;
        TraceLog.exitLog();
    }

    /**
     * @brief Binder class of ROVFotaService.
     */
    private class RovFotaServiceBinder extends Binder {
        ROVFotaService getService() {
            return ROVFotaService.this;
        }
    }

    /**
     * Handler of incoming messages from ROVFotaHMI.
     */
    private class IncomingHandler extends Handler {
        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case MSG_REQUEST_INSTALLATION_FINISH:
                    TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                            "Request installation finish received ");
                    mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_REQUEST_INSTALLATION_FINISHED_RECEIVED);
                    if (mRovFotaArbiterManager != null) {
                        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                                "Sending request installation finished to Arbiter");
                        mLoggerInstance.info(RovFotaServiceLogId
                                .ROVFOTA_SERVICE_SEND_REQUEST_INSTALLATION_FINISHED_TO_ARBITER);
                        mRovFotaArbiterManager.requestInstallationFinished();
                    } else {
                        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                                "mRovFotaArbiterManager is null ");
                        mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_ARBITER_INSTANCE_IS_NULL);
                    }
                    break;
                case MSG_USER_INTERACTION_TIMER_EXPIRED:
                    TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                            "User interaction timer expired event received ");
                    mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_USER_INTERACTION_TIMER_EXPIRED_RECEIVED);
                    updateIsmAfterUserInteractionExpired(msg);
                    break;
                default:
                    super.handleMessage(msg);
            }
        }
    }
}