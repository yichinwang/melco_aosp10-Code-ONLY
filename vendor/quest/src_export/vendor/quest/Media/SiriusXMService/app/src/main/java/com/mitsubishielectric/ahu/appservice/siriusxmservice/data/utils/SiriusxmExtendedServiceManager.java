/*
 * @file      SiriusxmExtendedServiceManager.java
 * @brief     This class is used to connect with Extended Service Manager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth TS
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import android.content.Context;
import android.content.Intent;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.driverdistraction.DriverDistractionManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.externalinputkey.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.FwInitialization;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.messagequeue.NotificationQueueManger;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.siriusxm.emma.generated.ServiceState;

/**
 * @brief This will connect to extended service for binding other services.
 */
public class SiriusxmExtendedServiceManager {

    /**
     * Constant to keep null log message for object of device info handler.
     */
    private static final String LOG_VEHICLE_MNGR_CONNECTION_FAILED = "Could not connect to VehicleConfigManager";

    /**
     * Constant to denote vehicle line configuration proxi.
     */
    private static final String PROXI_VEHICLE_LINE_CONFIGURATION = "PROXI_VEHICLE_LINE_CONFIGURATION";

    /**
     * Constant to denote vehicle model proxi
     */
    private static final String VEHICLE_MODEL = "VEHICLE_MODEL";

    /**
     * Member variable for keeping the instance of SiriusxmExtendedServiceManager.
     */
    private static SiriusxmExtendedServiceManager sSiriusxmExtendedServiceManager;

    /**
     * Variable contains reference of ExtSrvManager.
     */
    private ExtSrvManager mExtSrvManager = null;

    /**
     * Member variable for keeping the instance of Context.
     */
    private Context mContext;

    /**
     * Member variable for keeping the instance of FwInitialization class object.
     */
    private FwInitialization mFwInitialization;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of VehiclePowerServiceListener object.
     */
    private VehiclePowerServiceListener mVehiclePowerServiceListener;

    /**
     * Member variable for keeping the onAppStop received count.
     */
    private int mOnAppStopCount = 0;

    /**
     * Member variable for instance of IVehiclePowerServiceListener.
     */
    private final VehiclePowerServiceListener.IVehiclePowerServiceListener mIVehiclePowerServiceListener =
            new VehiclePowerServiceListener.IVehiclePowerServiceListener() {

        /**
         * @brief     This method gets notified when app starts.
         * @exception RemoteException : Throws when binder remote-invocation fails.
         */
        @Override
        public void onAppStart() throws RemoteException {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "IVehiclePowerServiceListener.onAppStart()");
            SiriusxmCommonInfo.getInstance().setIgnitionLockStatus(true);
            mLogUtility.info(SiriusServiceLogIds.VEHICLE_POWER_SERVICE_APP_START);
            SiriusxmCommonInfo.getInstance().setOnAppStop(false);
            // CACAQ-20351 change : reset the flag.
            SiriusxmCommonInfo.getInstance().setDlConnectionLostFlag(false);
            try {
                EmmaHelper.getInstance().sendMessages(EmmaHelper.Emma.WAKEUP);
                VehiclePowerServiceManager.getInstance()
                        .startComplete(SiriusxmConstants.SIRIUSXM_SERVICE_CLASS_NAME);
                SiriusxmCpuComManager.getInstance().initKeySenseCmd();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("RemoteException.onAppStart : ", e);
                mLogUtility.warn(SiriusServiceLogIds.VEHICLE_POWER_SERVICE_NOTIFY_START_NOT_COMPLETE,
                        "Could not send notifyStartComplete callback to VehiclePowerService");
            }
        }

        /**
         * @brief     This method gets notified when app restarts.
         * @exception RemoteException : Throws when binder remote-invocation fails.
         */
        @Override
        public void onAppRestart() throws RemoteException {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "IVehiclePowerServiceListener.onAppRestart()");
            SiriusxmCommonInfo.getInstance().setIgnitionLockStatus(true);
            mLogUtility.info(SiriusServiceLogIds.VEHICLE_POWER_SERVICE_APP_RESTART);
            SiriusxmCommonInfo.getInstance().setOnAppStop(false);
            clearMetadata();
            // CACAQ-20351 change : reset the flag.
            SiriusxmCommonInfo.getInstance().setDlConnectionLostFlag(false);
            EmmaHelper.getInstance().sendMessages(EmmaHelper.Emma.WAKEUP);
            SiriusxmCpuComManager.getInstance().initKeySenseCmd();
            try {
                VehiclePowerServiceManager.getInstance()
                        .restartCompleteApp(SiriusxmConstants.SIRIUSXM_SERVICE_CLASS_NAME);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("RemoteException.onAppRestart : ", e);
                mLogUtility.warn(SiriusServiceLogIds.VEHICLE_POWER_SERVICE_RESTART_NOT_COMPLETE,
                        "Could not send notifyRestartComplete callback to VehiclePowerService");
            }
        }

        /**
         * @brief     This method gets notified when app stops.
         * @exception RemoteException : Throws when binder remote-invocation fails.
         */
        @Override
        public void onAppStop() throws RemoteException {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "IVehiclePowerServiceListener.onAppStop()");
            mLogUtility.info(SiriusServiceLogIds.VEHICLE_POWER_SERVICE_APP_STOP);
            boolean dlConnectionLostFlag = SiriusxmCommonInfo.getInstance().getDlConnectionLostFlag();
            clearMetadata();
            mLogUtility.info(SiriusServiceLogIds.SXM_DLCONNECTION_LOST_VALUE, dlConnectionLostFlag);
            if (dlConnectionLostFlag) {
                int count = SiriusxmSharedPreference.getInstance().getSiriusXmSharedPrefInt(
                       SxmConstants.SXM_SHUTDOWN_FAILED_COUNT_KEY);
                if (count == -1) {
                    count = 0;
                }
                mLogUtility.info(SiriusServiceLogIds.SXM_SHUT_DOWN_COUNT_VALUE,
                        "Shutdown count value  : " + count);
                mOnAppStopCount = count + 1;
                mLogUtility.info(SiriusServiceLogIds.SXM_SHUT_DOWN_COUNT_VALUE, "onAppStop :" + mOnAppStopCount);
                if (mOnAppStopCount > SxmConstants.ONAPPSTOP_MAX_VALUE) {
                    try {
                        // CACAQ-20351 : Invoke stopCompleteApp and reset shoutdown flag.
                        SiriusxmCommonInfo.getInstance().setDlConnectionLostFlag(false);
                        SiriusxmSharedPreference.getInstance().setSiriusXmSharedPrefInt(
                                SxmConstants.SXM_SHUTDOWN_FAILED_COUNT_KEY, 0);
                        VehiclePowerServiceManager.getInstance().stopCompleteApp(SiriusxmConstants
                                .SIRIUSXM_SERVICE_CLASS_NAME);
                    } catch (RemoteException e) {
                        TraceLog.exceptionLog("RemoteException.onAppStop : ", e);
                        mLogUtility.info(
                                SiriusServiceLogIds.VEHICLE_POWER_SERVICE_STOP_PROCESSING_COMPLETE_NOT_SEND,
                                " callback to VehiclePowerService");
                    }

                } else {
                    mLogUtility.info(SiriusServiceLogIds.VEHICLE_POWER_SERVICE_STOP_PROCESSING_COMPLETE_NOT_SEND,
                            " set counter value to sharedpreference");
                    SiriusxmSharedPreference.getInstance().setSiriusXmSharedPrefInt(
                            SxmConstants.SXM_SHUTDOWN_FAILED_COUNT_KEY, mOnAppStopCount);
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "DlConnectionLostFlag is false");
            }

            SiriusxmCommonInfo.getInstance().setOnAppStop(true);
            SiriusxmCommonInfo.getInstance().setLastChannelTuneStatus(false);
            SiriusxmServiceManager.getInstance().cancelTimer();
            //Notify Hmi about onAppStop() for removing already visible popup.
            SiriusxmServiceManager.getInstance()
                    .getSiriusxmNotifications().notifyVehiclePowerServiceOnAppStop();
            //Dismiss All UserMessages from emma before shutdown.
            NotificationQueueManger.getInstance().dismissProcessingQueueMessages();
            EmmaHelper.getInstance().sendMessages(EmmaHelper.Emma.SHUTDOWN);
            resetStartUpStatus();
            SiriusxmAudioManager.getSiriusxmAudioManagerInstance().unregisterMuteStateChangeListener();
            SiriusxmCpuComManager.getInstance().setIsShortNotified(false);
            SiriusxmCpuComManager.getInstance().unRegisterListeners();
        }

        /**
         * @brief     This method gets notified when app resumes.
         * @exception RemoteException : Throws when binder remote-invocation fails.
         */
        @Override
        public void onAppResume() throws RemoteException {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "IVehiclePowerServiceListener.onAppResume()");
            SiriusxmCommonInfo.getInstance().setIgnitionLockStatus(true);
            mLogUtility.info(SiriusServiceLogIds.VEHICLE_POWER_SERVICE_APP_RESUME);
            SiriusxmCommonInfo.getInstance().setOnAppStop(false);
            clearMetadata();
            // CACAQ-20351 change : reset the flag.
            SiriusxmCommonInfo.getInstance().setDlConnectionLostFlag(false);
            EmmaHelper.getInstance().sendMessages(EmmaHelper.Emma.WAKEUP);
            try {
                VehiclePowerServiceManager.getInstance()
                        .resumeCompleteApp(SiriusxmConstants.SIRIUSXM_SERVICE_CLASS_NAME);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("RemoteException.onAppResume : ", e);
                mLogUtility.warn(SiriusServiceLogIds.VEHICLE_POWER_SERVICE_RESUME_NOT_COMPLETE,
                        "Could not send ResumeComplete callback to VehiclePowerService");
            }
            resetStartUpStatus();
            SiriusxmCpuComManager.getInstance().initKeySenseCmd();
        }
    };

    /**
     * @brief This is the default constructor for SiriusxmExtendedServiceManager.
     */
    public SiriusxmExtendedServiceManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to clear metadata
     */
    public void clearMetadata() {
        SiriusxmCommonInfo.getInstance().setMetadataInfo(null);
        SiriusxmCommonInfo.getInstance().setCurrentChannelInfo(null);
    }

    /**
     * @brief Method to onShutdown emma during factory reset.
     */
    public void shutDownEmma() {
        if (mFwInitialization != null) {
            mFwInitialization.shutDownEmma();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mFwInitialization object is null");
            TraceLog.log(Log.DEBUG, SiriusxmConstants.TAG, "mFwInitialization is null");
            try {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "stopProcessingComplete called in initialization null case:");
                VehiclePowerServiceManager.getInstance().stopCompleteApp(SiriusxmConstants
                        .SIRIUSXM_SERVICE_CLASS_NAME);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("RemoteException.onAppStop : ", e);
                mLogUtility.info(
                        SiriusServiceLogIds.VEHICLE_POWER_SERVICE_STOP_PROCESSING_COMPLETE_NOT_SEND,
                        "call to VPS from null case");
            }
            EmmaHelper.getInstance().sendMessages(EmmaHelper.Emma.EXECUTE_NEXT);
        }
    }

    /**
     * @brief  This method is called to get the SiriusxmExtendedServiceManager instance.
     * @return SiriusxmExtendedServiceManager : returns the SiriusxmExtendedServiceManager instance.
     */
    public static synchronized SiriusxmExtendedServiceManager getInstance() {
        TraceLog.entryLog();
        if (sSiriusxmExtendedServiceManager == null) {
            sSiriusxmExtendedServiceManager = new SiriusxmExtendedServiceManager();
        } else {
            TraceLog.log(Log.DEBUG, SiriusxmConstants.TAG, "SiriusxmExtendedServiceManager instance is not null");
        }
        TraceLog.exitLog();
        return sSiriusxmExtendedServiceManager;
    }

    /**
     * @brief Method to initialise SiriusxmExtendedServiceManager.
     * @param context : Instance of context.
     * @param intent : Instance of intent.
     */
    public void init(Context context, Intent intent) {
        TraceLog.entryLog();
        if (intent != null && intent.getExtras() != null) {
            IBinder esmBinder = intent.getExtras().getBinder(Const.ESM_SERVICE);
            init(context, esmBinder);
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "intent.getExtras() is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialise SiriusxmExtendedServiceManager.
     * @param context : Instance of context.
     * @param esmBinder : Instance of IBinder.
     */
    public void init(Context context, IBinder esmBinder) {
        TraceLog.entryLog();
        mContext = context;
        IExtendedServiceNotification extendedServiceNotifications;
        extendedServiceNotifications = ExternalInputKeyServiceManager.getInstance().getIExtendedServiceNotifications();
        ExtSrvManager.setBinder(esmBinder);
        // Getting the instance of ExtSrvManager
        mExtSrvManager = ExtSrvManager.getInstance();
        DriverDistractionManager.getInstance().init();
        SiriusxmCpuComManager.getInstance().init();
        if (mExtSrvManager != null) {
            IBinder vehicleConfigReaderService = mExtSrvManager.getService(Const.VEHICLE_CONFIG_READER_SERVICE);
            connectToVehicleConfigManager(vehicleConfigReaderService);
            if (mVehiclePowerServiceListener == null) {
                mVehiclePowerServiceListener = new VehiclePowerServiceListener();
                mVehiclePowerServiceListener.register(mIVehiclePowerServiceListener);
            }
        }
        connectToVehiclePowerService();
        if (extendedServiceNotifications != null) {
            extendedServiceNotifications.onExtendedServiceConnected(mExtSrvManager);
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "ExtendedServiceNotifications instance is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to initialize fwInitialization class.
     */
    private void emmaInitialize() {
        // Initialization with Siriusxm platform(EMMA).
        if (null != mFwInitialization) {
            mFwInitialization.initialize(mContext);
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "mFwInitialization is null");
            mFwInitialization = new FwInitialization();
            mFwInitialization.initialize(mContext);
        }
    }

    /**
     * @brief This method is called when start the application
     */
    public void startApplication() {
        TraceLog.entryLog();
        // Initialization with Siriusxm platform(EMMA).
        Thread initializeEmmaThread = new Thread(this::emmaInitialize);
        initializeEmmaThread.start();
        mLogUtility.info(SiriusServiceLogIds.SXM_AUDIO_MANAGER_WAKEUP_SEQUENCE, "startApplication: ");
        SiriusxmAudioManager.getSiriusxmAudioManagerInstance().init(mContext, mExtSrvManager);
        TraceLog.exitLog();
    }

    /**
     * @brief Connect to VehiclePowerService
     */
    private void connectToVehiclePowerService() {
        TraceLog.entryLog();
        IBinder vehiclePowerService = mExtSrvManager.getService(Const.VEHICLE_POWER_SERVICE);
        if (vehiclePowerService != null) {
            VehiclePowerServiceManager.setBinder(vehiclePowerService);
            try {
                VehiclePowerServiceManager.getInstance().subscribeApp(mVehiclePowerServiceListener,
                        SiriusxmConstants.SIRIUSXM_SERVICE_CLASS_NAME);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("REMOTE_EXCEPTION.vehiclePowerService : ", e);
                mLogUtility.info(SiriusServiceLogIds.VEHICLE_POWER_SERVICE_SUBSCRIBE_FAILED,
                        LOG_VEHICLE_MNGR_CONNECTION_FAILED);
            }
        } else {
            mLogUtility.info(SiriusServiceLogIds.VEHICLE_POWER_SERVICE_CONNECTION_FAILED,
                    LOG_VEHICLE_MNGR_CONNECTION_FAILED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Connect to VehicleConfigManager.
     * @param vehicleConfigReaderService : IBinder of vehicle config reader service.
     */
    public void connectToVehicleConfigManager(IBinder vehicleConfigReaderService) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "VehicleConfigManager Connected");
        mLogUtility.info(SiriusServiceLogIds.VEHICLE_CONFIG_MANAGER_CONNECTED);

        if (vehicleConfigReaderService == null) {
            mLogUtility.info(SiriusServiceLogIds.VEHICLE_CONFIG_MANAGER_CONNECTION_FAILED,
                    "VC Reader binder service is NULL");
            return;
        }
        mLogUtility.info(SiriusServiceLogIds.VEHICLE_CONFIG_MANAGER_CONNECTION_SUCCESS,
                "VC Reader binder service is available");
        VehicleConfigManager.setReaderBinder(vehicleConfigReaderService);
        SiriusxmCommonInfo.getInstance().setIsVehicleModelAvailable(checkVehicleModel());
        SiriusxmCommonInfo.getInstance().setVehicleModelYear(getModelYear());
        SiriusxmCommonInfo.getInstance().setAudioRepetition(getAudioRepetition());
        TraceLog.exitLog();
    }

    /**
     * @brief This method will get vehicle lockout status.
     * @param status : vehicle lockout status.
     */
    public void isVehicleLockout(boolean status) {
        TraceLog.entryLog();
        if (mFwInitialization != null) {
            mLogUtility.info(SiriusServiceLogIds.QUEUE_MANAGER,
                    "Extended:isVehicleLockout  : " + status);
            mFwInitialization.isVehicleLockout(status);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used process next message from EMMA queue
     */
    public void processNextMessage() {
        TraceLog.entryLog();
        if (mFwInitialization != null) {
            mFwInitialization.processNextMessage();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is update service manager state.
     * @param serviceId : Service ID locally saved.
     * @param state : Emma service state.
     */
    public void onServiceStateUpdate(int serviceId, ServiceState state) {
        TraceLog.entryLog();
        if (mFwInitialization != null) {
            mFwInitialization.onServiceStateUpdate(serviceId, state);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is called to get vehicle model.
     * @return int : Returns vehicle model
     */
    public int getVehicleModel() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.GET_VEHICLE_MODEL_ENTRY);
        int vehicleModel = SiriusxmConstants.INVALID_VEHICLE_CONFIGURATION;
        VCByte vcByte = new VCByte();
        VehicleConfigManager vehicleConfigManager = VehicleConfigManager.getInstance();
        if (vehicleConfigManager != null) {
            mLogUtility.info(SiriusServiceLogIds
                    .SXM_SERVICE_MANAGER_GET_VEHICLE_MODEL_VCS_STRING_VALUE_BEFORE, vcByte.value);
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "VCS Byte value (before) : " + vcByte.value);
            vehicleConfigManager.getByte(PROXI_VEHICLE_LINE_CONFIGURATION, vcByte);
            mLogUtility.info(SiriusServiceLogIds
                    .SXM_SERVICE_MANAGER_GET_VEHICLE_MODEL_VCS_STRING_VALUE_AFTER, vcByte.value);
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "VCS Byte value (after): " + vcByte.value);
            vehicleModel = vcByte.value;
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "vehicleConfigManager instance is null");
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "vehicleModel: " + vehicleModel);
        mLogUtility.info(SiriusServiceLogIds.EXTERNAL_INPUT_VEHICLE_MODEL, vehicleModel);
        TraceLog.exitLog();
        return vehicleModel;
    }

    /**
     * @brief This method is used to reset the start up status to default.
     */
    private void resetStartUpStatus() {
        SiriusxmCommonInfo.getInstance().setStartUpStatus(true);
        SiriusxmCommonInfo.getInstance().setSignalOnStartup(false);
    }

    /**
     * @brief  Method is called to get vehicle model as string.
     * @return String : Returns vehicle model string.
     */
    private String getVehicleModelString() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_EXTENDED_MGR_GET_VEHICLE_MODEL_STR_ENTRY);
        String vehicleModel = SiriusxmConstants.VehicleModelString.UNKNOWN;
        VCString vcString = new VCString();
        VehicleConfigManager vehicleConfigManager = VehicleConfigManager.getInstance();
        if (vehicleConfigManager != null) {
            String defaultVehicleModel = vcString.value;
            mLogUtility.info(SiriusServiceLogIds
                    .SXM_EXTENDED_MGR_GET_VEHICLE_MODEL_VCS_STRING_VALUE_BEFORE, defaultVehicleModel);
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "VCS String value (before) : "
                    + defaultVehicleModel);
            vehicleConfigManager.getString(VEHICLE_MODEL, vcString);
            vehicleModel = vcString.value;
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "VehicleConfigManager instance got null");
        }
        mLogUtility.info(SiriusServiceLogIds.SXM_EXTENDED_MGR_GET_VEHICLE_MODEL_STR_EXIT);
        TraceLog.exitLog();
        return vehicleModel;
    }

    /**
     * @brief  Method is called to get vehicle model Year.
     * @return int : Returns vehicle model Year.
     */
    private int getModelYear() {
        VCByte vehicleModelYear = new VCByte();
        int modelYear = SiriusxmConstants.DD_DEFAULT_VALUE;
        int modelYearReturn = VehicleConfigManager.getInstance().getByte(
                SiriusxmConstants.PROXI_MODEL_YEAR, vehicleModelYear);
        if (modelYearReturn == Error.ERR_SUCCESS) {
            modelYear = vehicleModelYear.value;
        } else {
            mLogUtility.info(SiriusServiceLogIds.IPC_SXM_VEHICLE_MODEL,
                    "getModelYear() FAILED!");
        }
        mLogUtility.info(SiriusServiceLogIds.IPC_SXM_VEHICLE_MODEL,
                modelYearReturn + "modelYear " + modelYear);
        return modelYear;
    }

    /**
     * @brief  Method to check if vehicle model is supported to pass data to IPC. (CACSS-3683, CACSS-2161)
     * @return String : Returns vehicle model.
     */
    private boolean checkVehicleModel() {
        TraceLog.entryLog();
        boolean isVehicleAvailable = SiriusxmConstants.RESULT_FAIL;
        String vehicleModel = getVehicleModelString();
        SiriusxmCommonInfo.getInstance().setVehicleModelString(vehicleModel);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "SXM IPC vehicle model: " + vehicleModel);
        mLogUtility.info(SiriusServiceLogIds.IPC_SXM_VEHICLE_MODEL, vehicleModel);
        //WL/MX/598/DT/D2/DJ/DS/RU/637
        if (vehicleModel.equals(Constants.VehicleModelString.G_CHEROKEE)
                || vehicleModel.equals(Constants.VehicleModelString.COMPASS)
                || vehicleModel.equals(Constants.VehicleModelString.DUV)
                || vehicleModel.equals(Constants.VehicleModelString.DT)
                || vehicleModel.equals(Constants.VehicleModelString.HDCC)
                || vehicleModel.equals(Constants.VehicleModelString.DS)
                || vehicleModel.equals(Constants.VehicleModelString.RU)
                || vehicleModel.equals(Constants.VehicleModelString.PROMASTER)) {
            isVehicleAvailable = SiriusxmConstants.RESULT_SUCCESS;
        }
        TraceLog.exitLog();
        return isVehicleAvailable;
    }

    /**
     * @brief  Method used for getting the audio repetition.
     * @return int: Returns audio repetition.
     */
    private int getAudioRepetition() {
        TraceLog.entryLog();
        VCByte mAudioRepetition = new VCByte();
        int audioRepetition = SiriusxmConstants.ZERO_VALUE;
        int audioRepetitionReturn = VehicleConfigManager.getInstance().getByte(
                SiriusxmConstants.PROXI_AUDIO_REPETITION, mAudioRepetition);
        mLogUtility.info(SiriusServiceLogIds.SXM_IPC_SRV_AUDIO_REPETITION_RETURN, audioRepetitionReturn);
        if (audioRepetitionReturn == Error.ERR_SUCCESS) {
            audioRepetition = mAudioRepetition.value;
            TraceLog.log(Log.INFO,  SiriusxmConstants.TAG, "Proxi audioRepetition: " + audioRepetition);
        } else {
            TraceLog.log(Log.INFO,  SiriusxmConstants.TAG, "Fail audioRepetitionReturn: " + audioRepetitionReturn);
        }
        mLogUtility.info(SiriusServiceLogIds.SXM_IPC_SRV_AUDIO_REPETITION, audioRepetition);
        TraceLog.exitLog();
        return audioRepetition;
    }
}
