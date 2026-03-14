/*
 * @file      FwInitialization.java
 * @brief     This class is used to categorize the apis used for FwInitialization.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface;

import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.GOLDEN_PACKAGE_DESTINATION;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.GOLDEN_PAKAGE_SOURCE;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.GOLDEN_PAKCAGE_PATH;

import android.content.Context;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;
import android.text.TextUtils;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.listener.AudioPlayerServiceListener;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.listener.SatSystemServiceListener;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.listener.SmcuListener;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.listener.SportsServiceListener;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.listener.UserDataServiceListener;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.profile.ProfileManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.EmmaHelper;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.FileUtils;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.IpcSiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SatelliteServicesUtil;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceManagerWatcher;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceUtil;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmAudioManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfo;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCpuComManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmSharedPreference;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.siriusxm.emma.EmmaInitialization;
import com.siriusxm.emma.PalInitialization;
import com.siriusxm.emma.generated.FaultEventCore;
import com.siriusxm.emma.generated.FaultEventInfo;
import com.siriusxm.emma.generated.FaultEventPlayer;
import com.siriusxm.emma.generated.FaultEventResumeFailed;
import com.siriusxm.emma.generated.FaultEventTuneFailed;
import com.siriusxm.emma.generated.FaultEventTypes;
import com.siriusxm.emma.generated.IServiceManagerListener;
import com.siriusxm.emma.generated.IVehicleInfo;
import com.siriusxm.emma.generated.ServiceId;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.ServiceManagerState;
import com.siriusxm.emma.generated.ServiceState;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.platform.clientinfo.IClientInfo;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

/**
 * @brief his class is used to categorize the apis used for FwInitialization.
 */
public class FwInitialization implements ServiceManagerWatcher.ServiceEventListener {

    /**
     * Member variable for keeping the instance of ServiceManager.
     */
    private static ServiceManager sServiceManager;

    /**
     * Constant for keeping the PA sub retry count.
     */
    private static final int PA_RETRY_COUNT = 5;

    /**
     * @brief Static data service value object.
     */
    private static IClientInfo.LogConfigDataService[] sDataServiceValues =
            new IClientInfo.LogConfigDataService[]{
                IClientInfo.LogConfigDataService.SATFWUMANAGER,
                IClientInfo.LogConfigDataService.WBMDAUDIO,
                IClientInfo.LogConfigDataService.IVSM,
                IClientInfo.LogConfigDataService.PHONETICS,
                IClientInfo.LogConfigDataService.DL,
            };

    /**
     * Member variable for keeping the string file directory path.
     */
    private String mFileDirPath;

    /**
     * CountDownTimer for svc restart.
     */
    private CountDownTimer mSvcRestartTimer;

    /**
     * Variable to identify svc restart timer is running.
     */
    private boolean mRestartTimerIsRunning = false;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the value of IServiceManagerListener.
     */
    private IServiceManagerListener mServiceManagerListener;

    /**
     * Member variable for keeping the instance of AudioPlayerListener.
     */
    private AudioPlayerServiceListener mAudioPlayerListener;

    /**
     * Member variable for keeping the instance of UserDataListener.
     */
    private UserDataServiceListener mUserDataListener;

    /**
     * Member variable for keeping the watcher object.
     */
    private ServiceManagerWatcher mServiceManagerWatcher;

    /**
     * Member variable for keeping context.
     */
    private Context mContext;

    /**
     * Member variable for keeping the instance of SportsServiceListener.
     */
    private SportsServiceListener mSportsServiceListener;

    /**
     * Member variable for keeping the instance of SMCUListener.
     */
    private SmcuListener mSmcuListener;

    /**
     * Member variable for keeping the instance of SatSystemServiceListener.
     */
    private SatSystemServiceListener mSatSystemServiceListener;

    /**
     * Member variable for keeping the instance of Handler
     */
    private Handler mKeyHandler;

    /**
     * Parameterized constructor for the class.
     */
    public FwInitialization() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        mServiceManagerWatcher = new ServiceManagerWatcher(this);
        mKeyHandler = new Handler(Looper.getMainLooper());
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "FwInitialization constructor.");
        mLogUtility.info(SiriusServiceLogIds.FW_INITIALIZATION_CONSTRUCTOR);
    }

    /**
     * @brief This method is called to set the service manager.
     * @param serviceManager : Emma service manager object.
     */
    public static void setServiceManager(ServiceManager serviceManager) {
        sServiceManager = serviceManager;
    }

    /**
     * @brief This method is invoked on the service mServiceManagerWatcher(IServiceListener) is ready.
     */
    @Override
    public void onListenersReady() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.FW_INITIALIZATION_LISTENER_STATE, "onListenersReady");
        if (SiriusxmCommonInfo.getInstance().getCurrentState() != SiriusxmConstants.ServiceState.READY) {
            updateAndNotifyState(SiriusxmConstants.ServiceState.READY);
            SiriusxmServiceManager.getInstance().onEmmaReady();
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "onListenersReady already notified listeners.");
            mLogUtility.info(SiriusServiceLogIds.FW_INITIALIZATION_LISTENER_STATE, "onListenersReady already notified");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is invoked on the service listeners(IServiceListener) is stopped.
     */
    @Override
    public void onListenersStopped() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.FW_INITIALIZATION_LISTENER_STATE, "onListenersStopped");
        if (SiriusxmCommonInfo.getInstance().getCurrentState() != SiriusxmConstants.ServiceState.STOPPED) {
            updateAndNotifyState(SiriusxmConstants.ServiceState.STOPPED);
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "onListenersStopped already notified listeners.");
            mLogUtility.info(SiriusServiceLogIds.FW_INITIALIZATION_LISTENER_STATE,
                    "onListenersStopped already notified");
        }
        checkAndSendUartOff();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to check and notify uart connection off state.
     */
    private void checkAndSendUartOff() {
        mLogUtility.info(SiriusServiceLogIds.FW_INITIALIZATION_SEND_UART_STATUS, "checkAndSendUartOff");
        SiriusxmCommonInfo.getInstance().setUartConnectionStatus(false);
        if (SiriusxmCommonInfo.getInstance().shouldNotifyUartOff()) {
            SiriusxmCommonInfo.getInstance().setShouldNotifyUartOff(false);
            mLogUtility.info(SiriusServiceLogIds.FW_INITIALIZATION_SEND_UART_STATUS,
                    "powerOnSxmTuner");
            SiriusxmCpuComManager.getInstance().powerOnSxmTuner();
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "should notify UartConnectOff false");
            mLogUtility.info(SiriusServiceLogIds.FW_INITIALIZATION_SEND_UART_STATUS,
                    "should notify UartConnectOff false");
        }
    }

    /**
     * @brief This method is called to start the sxeDl service and to load emma library.
     * @param context : The context of the application.
     */
    public void initialize(Context context) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "initialize: ");
        mLogUtility.info(SiriusServiceLogIds.FW_INITIALIZATION_INITIALIZE);
        //To reset the service state.
        if (mServiceManagerWatcher != null) {
            mServiceManagerWatcher.resetServiceState();
        }
        checkGoldenPackage();
        mContext = context;
        mFileDirPath = context.getFilesDir().getPath();
        checkPaIsReady();
        if (sServiceManager != null) {
            mLogUtility.info(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_CONVERT_TO_CHANNEL_INFO_EMMA_DISPLAY_VERSION,
                    sServiceManager.getVersionInfo().getDisplayableVersion());
            mLogUtility.info(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_CONVERT_TO_CHANNEL_INFO_EMMA_MAJOR_VERSION,
                    String.valueOf(sServiceManager.getVersionInfo().getMajorVersion()));
            mLogUtility.info(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_CONVERT_TO_CHANNEL_INFO_EMMA_MINOR_VERSION,
                    String.valueOf(sServiceManager.getVersionInfo().getMinorVersion()));
            mLogUtility.info(SiriusServiceLogIds.SXM_OBJECT_CONVERTER_CONVERT_TO_CHANNEL_INFO_EMMA_BUILD_NUMBER,
                    String.valueOf(sServiceManager.getVersionInfo().getBuildNumber()));
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Emma Displayable Version: "
                    + sServiceManager.getVersionInfo().getDisplayableVersion());
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Emma Major Version: "
                    + sServiceManager.getVersionInfo().getMajorVersion());
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Emma Minor Version: "
                    + sServiceManager.getVersionInfo().getMinorVersion());
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Emma Build Number: "
                    + sServiceManager.getVersionInfo().getBuildNumber());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check and copy GoldenPackage.
     */
    private void checkGoldenPackage() {
        TraceLog.entryLog();
        boolean fileExist;
        File file;
        String goldenPackagePath = GOLDEN_PAKCAGE_PATH;
        String source = GOLDEN_PAKAGE_SOURCE;
        String destination = GOLDEN_PACKAGE_DESTINATION;
        file = new File(goldenPackagePath);
        fileExist = file.exists();
        if (!fileExist) {
            String message1 = "Golden package is not present" + goldenPackagePath;
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, message1);
            mLogUtility.info(SiriusServiceLogIds.FW_INIT_CHECK_GOLDEN_PACKAGE, message1);
            try {
                String params = "Copy GoldenPackage [" + source + "->" + destination + "]";
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, params);
                FileUtils.copyFileOrDirectory(source, destination);
                mLogUtility.info(SiriusServiceLogIds.FW_INIT_CHECK_GOLDEN_PACKAGE, params);
            } catch (IOException e) {
                TraceLog.exceptionLog("IOException", e);
                String message = "Golden package IOException " + e.getMessage();
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, message);
                mLogUtility.info(SiriusServiceLogIds.FW_INIT_CHECK_GOLDEN_PACKAGE, message);
            }
        } else {
            String exists = "Golden package already exists";
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, exists);
            mLogUtility.info(SiriusServiceLogIds.FW_INIT_CHECK_GOLDEN_PACKAGE, exists);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to get the files directory path.
     * @return mFileDirPath : The saved files directory path.
     */
    public String getFileDirPath() {
        return mFileDirPath;
    }

    /**
     * @brief This method is called to load Emma.
     * @param applicationContext : The context of the application.
     */
    private void loadEmma(Context applicationContext) {
        TraceLog.entryLog();
        final int[] apiStatus = {SiriusxmConstants.ApiResult.RESULT_FAIL};
        final int[] emmaStatus = {SiriusxmConstants.ApiResult.RESULT_FAIL};
        String oemId = SiriusxmServiceManager.getInstance().getProfileManager().getOemId();
        mLogUtility.info(SiriusServiceLogIds.OEM_ID_LOGS, oemId);
        if (TextUtils.isEmpty(oemId) || oemId == null) {
            oemId = SxmConstants.SXM_DEMO_OEMID;
        }
        PalProvider.INSTANCE.init(applicationContext, oemId);

        // Load native libs (core -> pal)
        EmmaInitialization.INSTANCE.load(true);
        PalInitialization.INSTANCE.load();
        PalInitialization.INSTANCE.initialize(applicationContext,
                new PalInitialization.PalInitializationCallback() {

                    @Override
                    public void loadSuccessful() {
                        apiStatus[0] = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
                        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                                "PalInitialization.INSTANCE.initialize "
                                        + "loadSuccessful");
                        mLogUtility.info(SiriusServiceLogIds.FW_INITIALIZATION_PAL_INITIALIZE,
                                "loadSuccessful()" + apiStatus[0]);
                        EmmaInitialization.INSTANCE.initialize(serviceManager -> {
                                // Build our controllers (manager)
                                mServiceManagerListener = getServiceManagerListener();
                                setServiceManager(serviceManager);
                                sServiceManager.addServiceManagerListener(mServiceManagerListener);
                                SiriusxmServiceManager.getInstance().setServiceManager(sServiceManager);
                                ServiceUtil.listServices(sServiceManager);
                                registerServiceListeners();
                                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Service manager saved");
                            }, new EmmaInitialization.EmmaInitializationCallback() {

                                @Override
                                public void loadSuccessful(ServiceManager serviceManager) {
                                    emmaStatus[0] = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
                                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "loadSuccessful to initialize EMMA");
                                    mLogUtility.info(SiriusServiceLogIds.FW_INITIALIZATION_EMMA_INITIALIZE,
                                            "loadSuccessful to initialize EMMA" + emmaStatus[0]);
                                }

                                @Override
                                public void loadFailed() {
                                        mLogUtility.info(SiriusServiceLogIds.FW_INITIALIZATION_EMMA_INITIALIZE,
                                                "loadFailed" + emmaStatus[0]);
                                    EmmaHelper.getInstance().sendMessages(EmmaHelper.Emma.EXECUTE_NEXT);
                                    }
                                }
                        );
                    }

                    @Override
                    public void loadFailed() {
                        mLogUtility.info(SiriusServiceLogIds.FW_INITIALIZATION_PAL_INITIALIZE,
                                "loadFailed()" + apiStatus[0]);
                        EmmaHelper.getInstance().sendMessages(EmmaHelper.Emma.EXECUTE_NEXT);
                    }
                });
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used  to register service listener classes.
     */
    private void registerServiceListeners() {
        String message = "register";
        if (mAudioPlayerListener == null) {
            mAudioPlayerListener = new AudioPlayerServiceListener(sServiceManager);
            mAudioPlayerListener.registerListener();
            message += " mAudioPlayerListener";
        }
        if (mUserDataListener == null) {
            mUserDataListener = new UserDataServiceListener(sServiceManager);
            mUserDataListener.registerListener();
            message += " mUserDataListener";
        }
        if (mSportsServiceListener == null) {
            mSportsServiceListener = new SportsServiceListener(sServiceManager);
            mSportsServiceListener.registerListener();
            message += " mSportsServiceListener";
        }
        if (mSmcuListener == null) {
            mSmcuListener = new SmcuListener(sServiceManager);
            mSmcuListener.registerListener();
            message += " mSMCUListener";
        }
        if (mSatSystemServiceListener == null) {
            mSatSystemServiceListener = new SatSystemServiceListener(sServiceManager);
            mSatSystemServiceListener.registerListener();
            message += " mSatSystemServiceListener";
        }
        mLogUtility.info(SiriusServiceLogIds.FW_INITIALIZATION_LISTENERS, message);
    }

    /**
     * @brief This method is used to get value of configs.
     * @param input : String input.
     * @return configs : Object for configs.
     */
    public static IClientInfo.SatServiceLogConfig[] valueToConfigs(String input) {
        IClientInfo.SatServiceLogConfig[] configs;
        String[] parts = android.text.TextUtils.split(input, ",");
        if (parts.length != 2 * sDataServiceValues.length) {
            configs = new IClientInfo.SatServiceLogConfig[]{};
        } else {
            configs = new IClientInfo.SatServiceLogConfig[sDataServiceValues.length];
            for (int i = 0; i < sDataServiceValues.length; i++) {
                IClientInfo.SatServiceLogConfig cfg = new IClientInfo.SatServiceLogConfig();
                cfg.serviceName = sDataServiceValues[i];
                cfg.logDebugArea = parseIntOrDefault(parts[2 * i], 0);
                cfg.logDebugType = parseIntOrDefault(parts[2 * i + 1], 0);
                configs[i] = cfg;
            }
        }
        return configs;
    }

    /**
     * @brief  This method is used to parse int.
     * @param  str          : String to parse.
     * @param  defaultValue : Default value.
     * @return value        : Converted value.
     */
    private static int parseIntOrDefault(String str, int defaultValue) {
        int ret;
        try {
            ret = Integer.parseInt(str);
        } catch (NumberFormatException ex) {
            ret = defaultValue;
        }
        return ret;
    }

    /**
     * @brief  This method is called to get the IServiceManagerListener instance.
     * @return IServiceManagerListener : The mServiceManagerWatcher object.
     */
    private IServiceManagerListener getServiceManagerListener() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return new IServiceManagerListener() {
            @Override
            public void onServiceManagerStateUpdate(ServiceManagerState svcMgrState) {
                String message = "null";
                if (svcMgrState != null) {
                    message = svcMgrState.toString();
                    boolean isOnAppStop = SiriusxmCommonInfo.getInstance().isOnAppStop();
                    message += "onAppStop " + isOnAppStop;
                    if (ServiceManagerState.STOPPED.toString().equals(svcMgrState.toString())) {
                        mServiceManagerWatcher.onServiceManagerStateUpdate(svcMgrState);
                        message += "STOPPED";
                    } else if (ServiceManagerState.UNINITIALIZED.toString().equals(svcMgrState.toString())
                            && isOnAppStop) {
                        try {
                            // CACAQ-20351 change : reset the flag.
                            SiriusxmCommonInfo.getInstance().setDlConnectionLostFlag(false);
                            SiriusxmSharedPreference.getInstance().setSiriusXmSharedPrefInt(
                                    SxmConstants.SXM_SHUTDOWN_FAILED_COUNT_KEY, 0);
                            message += " stopProcessingComplete called in UNINITIALIZED:";
                            VehiclePowerServiceManager.getInstance().stopCompleteApp(SiriusxmConstants
                                    .SIRIUSXM_SERVICE_CLASS_NAME);
                        } catch (RemoteException e) {
                            mLogUtility.info(
                                    SiriusServiceLogIds.VEHICLE_POWER_SERVICE_STOP_PROCESSING_COMPLETE_NOT_SEND,
                                    "Could not send stopProcessingComplete to VPS");
                        }
                    } else {
                        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "unhandled ServiceManagerState");
                    }
                    if (ServiceManagerState.UNINITIALIZED.toString().equals(svcMgrState.toString())) {
                        mLogUtility.info(SiriusServiceLogIds.FW_INITIALIZATION_SERVICE_MANAGER_UPDATE,
                                "UNINITIALIZED state");
                        if (mRestartTimerIsRunning) {
                            mLogUtility.info(SiriusServiceLogIds.FW_INITIALIZATION_SERVICE_MANAGER_UPDATE,
                                    "restartTimer not null");
                            mSvcRestartTimer.onFinish();
                        } else {
                            mLogUtility.info(SiriusServiceLogIds.FW_INITIALIZATION_SERVICE_MANAGER_UPDATE,
                                    "restartTimer already executed");
                        }
                        message += "UNINITIALIZED";
                    }
                }
                mLogUtility.info(SiriusServiceLogIds.FW_INITIALIZATION_SERVICE_MANAGER_UPDATE, message);
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, message);
            }

            @Override
            public void onServiceStateUpdate(ServiceId serviceId, ServiceState state) {
                String message = "null";
                if (state != null && serviceId != null) {
                    message = serviceId.toString() + ":" + state.toString();
                }
                mLogUtility.info(SiriusServiceLogIds.FW_INITIALIZATION_SERVICE_STATE_UPDATE, message);
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "onServiceStateUpdate: " + message);
            }

            @Override
            public void onFaultEvent(ServiceId serviceId, FaultEventInfo faultEvent) {
                String messageType = "null";
                String messageService = "null";
                if (faultEvent != null) {
                    messageType = faultEvent.type().get().toString();
                    messageService = serviceId.toString() + "-" + serviceId.swigValue();
                    messageService = handleAllFaultEvents(faultEvent, messageService);
                }
                mLogUtility.warn(SiriusServiceLogIds.FW_INITIALIZATION_FAULT_EVENT_TYPE, messageType);
                mLogUtility.warn(SiriusServiceLogIds.FW_INITIALIZATION_FAULT_EVENT_SERVICE, messageService);
            }
        };
    }

    /**
     * @brief This method used to handle all emma fault events.
     * @param faultEvent : FaultEventInfo object.
     * @param messageService : Log message string.
     */
    private String handleAllFaultEvents(FaultEventInfo faultEvent, String messageService) {
        if (faultEvent.type().get() == FaultEventInfo.EventInfo.TuneFailed) {
            FaultEventTuneFailed faultEventTuneFailed = new FaultEventTuneFailed();
            faultEvent.getFaultEventTuneFailed(faultEventTuneFailed);
            messageService += "-faultEventTuneFailed name: " + faultEventTuneFailed.name();
        } else if (faultEvent.type().get() == FaultEventInfo.EventInfo.ResumeFailed) {
            notifyChannelNotAvailable(faultEvent);
            messageService += "-notifyChannelNotAvailable";
        } else if (faultEvent.type().get() == FaultEventInfo.EventInfo.Player) {
            messageService = handleFaultEventPlayer(faultEvent, messageService);
        } else if (faultEvent.type().get() == FaultEventInfo.EventInfo.Core) {
            messageService = handleFaultEventCore(faultEvent, messageService);
        } else {
            messageService += "-Unhandled fault event";
        }
        return messageService;
    }

    /**
     * @brief This method used to handle emma FaultEventCore errors.
     * @param faultEvent : FaultEventInfo object.
     * @param messageService : Log message string.
     */
    private String handleFaultEventCore(FaultEventInfo faultEvent, String messageService) {
        FaultEventCore faultEventCore = new FaultEventCore();
        if (faultEvent.getFaultEventCore(faultEventCore) == Status.OK) {
            FaultEventTypes.Core.Failure fcode = faultEventCore.failure().get();
            messageService += "getFaultEventCore: " + fcode.toString();
            if (fcode == FaultEventTypes.Core.Failure.SatModuleError) {
                // EMMA has received a module error (file system / communication error).
                // CACAQ-20351 change : sat error flag true.
                SiriusxmCommonInfo.getInstance().setDlConnectionLostFlag(true);
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "FaultEventTypes.Core.Failure.SatModuleError");
                messageService += " SAT error";
                mLogUtility.info(SiriusServiceLogIds.FW_INITIALIZATION_FAULT_EVENT_SERVICE, messageService);
                SiriusxmCommonInfo.getInstance().setFaultEvent(SiriusxmConstants.FaultEvent.SAT_MODULE_ERROR);
                SiriusxmCommonInfo.getInstance().setMetadataInfo(null);
                SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                        .onNotifyFaultEvent(SiriusxmConstants.FaultEvent.SAT_MODULE_ERROR);
                SiriusxmAudioManager.getSiriusxmAudioManagerInstance().disableVolumeChange();
            } else if (fcode == FaultEventTypes.Core.Failure.DlConnectionLost) {
                // CACAQ-20351 change : setDlConnection lost flag true.
                SiriusxmCommonInfo.getInstance().setDlConnectionLostFlag(true);
                SiriusxmServiceManager.getInstance().cancelTimer();
                messageService += " SXeDL Restarting";
                mLogUtility.info(SiriusServiceLogIds.FW_INITIALIZATION_FAULT_EVENT_SERVICE, messageService);
                EmmaHelper.getInstance().clearQueue();
                EmmaHelper.getInstance().sendMessages(EmmaHelper.Emma.EXECUTE_NEXT);
                // Executing EMMA shutdown sequence
                EmmaHelper.getInstance().sendMessages(EmmaHelper.Emma.SHUTDOWN);
                // Executing SXeDL Restarting sequence
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "executeRestart");
                mLogUtility.info(SiriusServiceLogIds.SXM_EMMA_HELPER, "executeRestart timer");
                svcRestartTimer();
            } else {
                mLogUtility.info(SiriusServiceLogIds.FW_INITIALIZATION_FAULT_EVENT_SERVICE,
                        "handleFaultEventCore() : fault event not handled");
            }
        } else {
            messageService += "getFaultEventCore: Status: Error";
        }
        return messageService;
    }

    /**
     * @brief This method used to handle restart svc_csxe while dlconnectionlost.
     */
    private void svcRestartTimer() {
        mLogUtility.info(SiriusServiceLogIds.SXM_EMMA_HELPER, "executeRestart started");
        mRestartTimerIsRunning = true;
        new Handler(Looper.getMainLooper()).post(() -> mSvcRestartTimer = new CountDownTimer(
                SxmConstants.DLCONNECTION_LOST_EXECUTE_RESTART_DELAY,
                SxmConstants.DLCONNECTION_LOST_EXECUTE_COUNT_DOWN_DELAY) {
            /**
             * @brief This method used count the timer.
             * @param millisUntilFinished : The amount of time until finished.
             */
            public void onTick(long millisUntilFinished) {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "onTick svcRestartTimer" +  millisUntilFinished);
            }

            /**
             * @brief  Callback fired when the time is up.
             */
            public void onFinish() {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "executeRestart executed");
                mLogUtility.info(SiriusServiceLogIds.SXM_EMMA_HELPER, "executeRestart executed");
                cancel();
                mRestartTimerIsRunning = false;
                SatelliteServicesUtil.setAndroidProperty(SxmConstants.SET_PROP_SVC_RESTART);
                EmmaHelper.getInstance().clearQueue();
                EmmaHelper.getInstance().sendMessages(EmmaHelper.Emma.EXECUTE_NEXT);
                // Executing Emma Startup sequence
                emmaWakeUpTimer();
            }
        }.start());
    }

    /**
     * @brief This method used to handle wakeup in dlconnectionlost.
     */
    private void emmaWakeUpTimer() {
        new Handler(Looper.getMainLooper()).post(() -> new CountDownTimer(
                SxmConstants.DLCONNECTION_LOST_EXECUTE_WAKEUP_DELAY,
                SxmConstants.DLCONNECTION_LOST_EXECUTE_COUNT_DOWN_DELAY) {
            /**
             * @brief This method used count the timer.
             * @param millisUntilFinished : The amount of time until finished.
             */
            public void onTick(long millisUntilFinished) {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "onTick emmaWakeUpTimer" + millisUntilFinished);
            }

            /**
             * @brief  Callback fired when the time is up.
             */
            public void onFinish() {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "WAKEUP executed.");
                mLogUtility.info(SiriusServiceLogIds.FW_INITIALIZATION_SERVICE_MANAGER_UPDATE, "WAKEUP executed.");
                EmmaHelper.getInstance().sendMessages(EmmaHelper.Emma.WAKEUP);
                cancel();
            }
        }.start());
    }

    /**
     * @brief This method used to handle emma FaultEventPlayer errors.
     * @param faultEvent : FaultEventInfo object.
     * @param messageService : Log message string.
     */
    private String handleFaultEventPlayer(FaultEventInfo faultEvent, String messageService) {
        FaultEventPlayer faultEventPlayer = new FaultEventPlayer();
        if (faultEvent.getFaultEventPlayer(faultEventPlayer) == Status.OK) {
            FaultEventTypes.Player.Failure fcode = faultEventPlayer.failure().get();
            messageService += "onFaultEventPlayer: " + fcode.toString();
            if (fcode == FaultEventTypes.Player.Failure.SatTuneChannelUnavailable) {
                // Channel Not Available.
                SiriusxmCommonInfo.getInstance().setCurrentChannelInfo(null);
                SiriusxmCommonInfo.getInstance().setChannelInfoForDirectTune(null);
                SiriusxmCommonInfo.getInstance().setMetadataInfo(null);
                SiriusxmAudioManager.getSiriusxmAudioManagerInstance().disableVolumeChange();
                SiriusxmServiceManager.getInstance()
                        .getSiriusxmNotifications()
                        .onNotifyChannelNotAvailable();
                messageService += "--notifyChannelNotAvailable";
            }
        } else {
            messageService += "getFaultEventPlayer: Status: Error";
        }
        return messageService;
    }

    /**
     * @brief This method used to notify channel not available.
     * @param faultEvent : FaultEventInfo object.
     */
    private void notifyChannelNotAvailable(FaultEventInfo faultEvent) {
        FaultEventResumeFailed faultEventResumeFailed = new FaultEventResumeFailed();
        if (faultEvent.getFaultEventResumeFailed(faultEventResumeFailed) == Status.OK) {
            FaultEventTypes.Resume.Failure fcode = faultEventResumeFailed.code().get();
            if (fcode == FaultEventTypes.Resume.Failure.UnavailableContent
                    || fcode == FaultEventTypes.Resume.Failure.UnavailableContentFromLocalCache) {
                SiriusxmCommonInfo.getInstance().setCurrentChannelAvailability(false);
                SiriusxmAudioManager.getSiriusxmAudioManagerInstance().disableVolumeChange();
                SiriusxmServiceManager.getInstance()
                        .getSiriusxmNotifications().onNotifyChannelNotAvailable();
                IpcSiriusxmServiceManager.getInstance().notifyChannelInfoErrorStatus();
                mLogUtility.info(SiriusServiceLogIds.FW_INITIALIZATION_SERVICE_MANAGER_UPDATE,
                        "notifyChannelNotAvailable");
            }
        }
    }

    /**
     * @brief  This method will return the context saved.
     * @return context : Context instance.
     */
    public Context getContext() {
        return mContext;
    }

    /**
     * @brief This method is called to stop the service manager.
     */
    public void shutDownEmma() {
        SiriusxmServiceManager.getInstance().onShutdown();
        removeListeners();
        mLogUtility.info(SiriusServiceLogIds.FW_INITIALIZATION_SHUT_DOWN_EMMA, "Starting");
        Thread shutdownWaitThread = new Thread(() -> {
            Future<Boolean> future = EmmaInitialization.INSTANCE.uninitialize();
            try {
                while (!future.get()) {
                    mLogUtility.info(SiriusServiceLogIds.FW_INITIALIZATION_SHUT_DOWN_EMMA, "future() false");
                    Thread.sleep(SiriusxmConstants.SXM_BASELINE_EMMA_SHUTDOWN_SLEEP_DELAY);
                }
            } catch (InterruptedException | ExecutionException e) {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "EXCEPTION : " + e);
                //Sonar cube bug fix.
                Thread.currentThread().interrupt();
            }
            // Un initialize PAL after emma onShutdown
            PalInitialization.INSTANCE.uninitialize();
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                if (SiriusxmCommonInfo.getInstance().getBaselineInitiated()) {
                    SiriusxmServiceManager.getInstance().baselineResetFileExchange();
                    SiriusxmCommonInfo.getInstance().setIsBaselineInitiated(false);
                }
            }, SiriusxmConstants.SXM_BASELINE_EMMA_SHUTDOWN_DELAY);
            String message = "PalInitialization.uninitialize() shutdown success";
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, message);
            mLogUtility.info(SiriusServiceLogIds.FW_INITIALIZATION_SHUT_DOWN_EMMA, message);
            SiriusxmCommonInfo.getInstance().setChannelListReady(false);
            EmmaHelper.getInstance().sendMessages(EmmaHelper.Emma.EXECUTE_NEXT);
        });
        shutdownWaitThread.start();
        String message = "EmmaInitialization.uninitialize() shutdown start";
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, message);
        mLogUtility.info(SiriusServiceLogIds.FW_INITIALIZATION_SHUT_DOWN_EMMA, message);
    }

    /**
     * @brief This method is called remove the listeners and un-initialize service manager.
     */
    private void removeListeners() {
        TraceLog.entryLog();
        String removeListenersMessage = "removeListeners";
        if (mAudioPlayerListener != null) {
            mAudioPlayerListener.removeListener();
            removeListenersMessage += " Audio";
        }
        if (mUserDataListener != null) {
            mUserDataListener.removeListener();
            removeListenersMessage += " UserData";
        }
        if (mSportsServiceListener != null) {
            mSportsServiceListener.removeListener();
            removeListenersMessage += " Sports";
        }
        if (mSmcuListener != null) {
            mSmcuListener.removeListener();
            removeListenersMessage += " Smcu";
        }
        if (mSatSystemServiceListener != null) {
            mSatSystemServiceListener.removeListener();
            removeListenersMessage += " SatSystem";
        }
        mAudioPlayerListener = null;
        mUserDataListener = null;
        mSportsServiceListener = null;
        mSmcuListener = null;
        mSatSystemServiceListener = null;
        mLogUtility.info(SiriusServiceLogIds.FW_INITIALIZATION_LISTENERS, removeListenersMessage);
        TraceLog.exitLog();
    }

    /**
     * @brief This method will set current service state and notify the service state.
     * @param currentState : Current service state.
     */
    private void updateAndNotifyState(int currentState) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.FW_INITIALIZATION_UPDATE_NOTIFY_STATE_ENTRY, currentState);
        SiriusxmCommonInfo.getInstance().setCurrentState(currentState);
        SiriusxmServiceManager.getInstance()
                .getSiriusxmNotifications()
                .notifyServiceState(currentState);
        TraceLog.exitLog();
    }

    /**
     * @brief This method will get vehicle lockout status.
     * @param parked : vehicle lockout status.
     */
    public void isVehicleLockout(boolean parked) {
        TraceLog.entryLog();
        IVehicleInfo.VehicleLockoutState state;
        if (parked) {
            state = IVehicleInfo.VehicleLockoutState.NotLockedOut;
        } else {
            state = IVehicleInfo.VehicleLockoutState.LockedOut;
        }
        mLogUtility.info(SiriusServiceLogIds.VEHICLE_LOCKOUT_STATE,
                "parked: " + parked + ", VehicleLockoutState: " + state.toString());
        PalProvider.INSTANCE.getVehicleInfo().setVehicleLockoutState(state);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used process next message from EMMA queue
     */
    public void processNextMessage() {
        if (mUserDataListener != null) {
            mUserDataListener.handleUserMessageEvent(null);
        }
    }

    /**
     * @brief This method is update service manager state.
     * @param serviceId : Service ID locally saved.
     * @param state : Emma service state.
     */
    public void onServiceStateUpdate(int serviceId, ServiceState state) {
        TraceLog.entryLog();
        if (mServiceManagerWatcher != null) {
            mServiceManagerWatcher.onServiceStateUpdate(serviceId, state);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check whether PA is ready
     */
    public void checkPaIsReady() {
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "checkPsIsReady");
        mLogUtility.info(SiriusServiceLogIds.PROFILE_MANAGER_PERSONAL_ACCOUNT, "Inside checkPaIsReady");
        mKeyHandler.post(new PaRetryAction());
    }

    /**
     * @brief Class for handling runnable method.
     */
    class PaRetryAction implements Runnable {

        /**
         * Member variable for keeping the retry count.
         */
        private int mRetryCount;

        /**
         * Member variable for keeping the delay time.
         */
        private int mDelay = 300;

        /**
         * @brief This is the default constructor for PaRetryAction.
         */
        public PaRetryAction() {
            mRetryCount = SiriusxmConstants.ZERO_VALUE;
        }

        /**
         * @brief This method is called when the handler is started.
         */
        @Override
        public void run() {
            TraceLog.entryLog();
            ProfileManager profileManager = SiriusxmServiceManager.getInstance()
                    .getProfileManager();
            String logMessage;
            if (profileManager != null && !profileManager.isPaInitialised() && mRetryCount < PA_RETRY_COUNT) {
                logMessage = "PA not initialised";
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "PA not ready, retry " + mRetryCount);
                mKeyHandler.postDelayed(this, mDelay);
                mRetryCount++;
            } else {
                if (profileManager != null && mRetryCount == PA_RETRY_COUNT && !profileManager.isPaInitialised()) {
                    mLogUtility.error(SiriusServiceLogIds.PROFILE_MANAGER_PERSONAL_ACCOUNT, "Retry count insufficient");
                }
                if (mKeyHandler != null) {
                    mKeyHandler.removeCallbacksAndMessages(null);
                }
                logMessage = "PA initialised loadEmma";
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Emma intitialisation started");
                loadEmma(mContext);
            }
            mLogUtility.info(SiriusServiceLogIds.PROFILE_MANAGER_PERSONAL_ACCOUNT, logMessage);
            TraceLog.exitLog();
        }
    }
}
