/**
 * @file        AlexaAdapterServiceManager.java
 * File used to manager all AlexaAdapter events and sends data to Media,App and Phone.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice;

import static com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.Constants.AlexaStatus;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState.REAR_CAMERA_DISPLAYED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.AsyncTask;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.SharedMemory;
import android.system.ErrnoException;
import android.system.OsConstants;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.AlexaAdapterManager;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.CarPlayConnectionState;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.Controller;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaAdapterScreenListener;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaAppListener;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaMediaListener;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaPhoneListener;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.alexaapp.AlexaAppManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.audio.AlexaAudioMicManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.audio.AlexaAudioModeManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.audio.AlexaAudioSignalProcessManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.media.AlexaMediaManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.phone.AlexaPhoneManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaAdapterLog;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaAdapterServiceLogId;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaInfotainmentStateManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaSamManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaScreenInterface;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaUtils;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaVehicleConfigManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AppRestoreManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AudioBufferManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.Constants;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.ExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.ExternalKeyManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.FeatureSetManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.IpcServiceManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.ScreenManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.VehiclePowerManager;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioMicManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AlexaAdapterManager class used to send event listener.
 */
public class AlexaAdapterServiceManager {

    /**
     * Static variable of alexaAdapter value.
     */
    private static AlexaAdapterServiceManager sInstance;

    /**
     * Member variable for keeping source switch delay
     */
    private static final String POWER_SERVICE_HANDLER_THREAD_NAME = "PowerServiceHandlerThread";

    /**
     * Member variable for keeping source switch delay
     */
    private static final String MEDIA_INIT_HANDLER_THREAD_NAME = "MediaInitHandlerThread";

    /**
     * Instance of alexa media manager class.
     */
    private final ArrayList<AlexaMediaManager> mAlexaMediaManagers = new ArrayList<>();

    /**
     * Instance of Vehicle power manager.
     */
    private final VehiclePowerManager mVehiclePowerManager = VehiclePowerManager.getInstance();

    /**
     * Instance of Audio mode manager.
     */
    private final AlexaAudioModeManager mAlexaAudioModeManager = AlexaAudioModeManager.getInstance();

    /**
     * Instance of alexa phone manager class.
     */
    private final AlexaPhoneManager mAlexaPhoneManager;

    /**
     * Instance od alexa app manager class.
     */
    private final AlexaAppManager mAlexaAlexaAppManager;

    /**
     * Variable to store the instance of feature set service.
     */
    private final FeatureSetManager mFeatureSetManager = FeatureSetManager.getInstance();

    /**
     * Variable to store the value of audio mic manager.
     */
    private final AlexaAudioMicManager mAlexaAudioMicManager = AlexaAudioMicManager.getInstance();

    /**
     * Variable to store the value of audio signal process manager.
     */
    private final AlexaAudioSignalProcessManager mAlexaAudioSignalProcessManager
            = AlexaAudioSignalProcessManager.getInstance();

    /**
     * Variable to store the instance of vehicle config manager service.
     */
    private final AlexaVehicleConfigManager mAlexaVehicleConfigManager
            = AlexaVehicleConfigManager.getInstance();

    /**
     * External input key manager class.
     */
    private final ExternalKeyManager mExternalInputKeyManager
            = ExternalKeyManager.getInstance();

    /**
     * Variable to store the context value.
     */
    private Context mContext;

    /**
     * Variable to store the instance of audio buffer.
     */
    @Nullable
    private SharedMemory mAudioBuffer;

    /**
     * Variable to store the instance of CoverArt.
     */
    @Nullable
    private SharedMemory mCoverArt;

    /**
     * Variable to store the instance of mspLogoDay.
     */
    @Nullable
    private SharedMemory mMspLogoDay;

    /**
     * Variable to store the instance of mspLogoNight.
     */
    @Nullable
    private SharedMemory mMspLogoNight;

    /**
     * Instance of IAlexaAdapterScreenListener.
     */
    private final AlexaScreenInterface mAlexaScreenListener;

    /**
     * Member variable to keep vehicle power stop/stop status.
     */
    private boolean mIsVehiclePwrReady = false;

    /**
     * Member variable to app restore status.
     */
    private boolean mIsAlexaAppInstalled = false;

    /**
     * Member variable to store service ready status.
     */
    private boolean mIsServiceReady = false;

    /**
     * Member variable to store the alexa status.
     */
    private int mAlexaStatus = Constants.AlexaStatus.NONE;

    /**
     * Member variable to store the instance of log utility.
     */
    private AlexaAdapterLog mLogUtility;

    /**
     * Member variable for keeping the instance of Handler Thread for search.
     */
    private HandlerThread mPowerServiceHandlerThread = new HandlerThread(POWER_SERVICE_HANDLER_THREAD_NAME);

    /**
     * Handler to control application start / Stop.
     */
    private Handler mPowerServiceHandler;

    /**
     * Member variable for keeping the instance of Handler Thread for switch last source.
     */
    private HandlerThread mMediaInitHandlerThread = new HandlerThread(MEDIA_INIT_HANDLER_THREAD_NAME);

    /**
     * Handler for switching to last active source.
     */
    private Handler mMediaInitHandler;

    /**
     *  Member variable for synchronizing the vehicle power service callbacks.
     */
    private final Object mVehiclePowerSyncObject = new Object();

    /**
     * Variable to store the object of mic interrupt lock object.
     */
    private final Object mAlexaMicInterruptLock = new Object();

    /**
     * Member variable to store the list of media alexa listeners.
     */
    private final HashMap<String, IAlexaMediaListener> mAlexaMediaListeners = new HashMap<>();

    /**
     * Member variable to store the value of current audio mic source.
     */
    private int mAudioMicSource = Constants.INVALID_VALUE;

    /**
     * Variable to store the object of IVehiclePowerServiceListener.
     */
    private final VehiclePowerManager.IVehiclePowerServiceListener mVehiclePowerListener
            = new VehiclePowerManager.IVehiclePowerServiceListener() {
                /**
                 * Application start
                 */
                @Override
                public void onAppStart() {
                    mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_VPS_START);
                    mVehiclePowerManager.setVpsEventStatus(Constants.VehiclePowerStatus.START);
                    startApplication();
                }

                /**
                 * Application restart
                 */
                @Override
                public void onAppRestart() {
                    mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_VPS_RESTART);
                    synchronized (mVehiclePowerSyncObject) {
                        mVehiclePowerManager.setVpsEventStatus(Constants.VehiclePowerStatus.RESTART);
                        reStartApplication();
                    }
                }

                /**
                 * Application resume
                 */
                @Override
                public void onAppResume() {
                    mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_VPS_RESUME);
                    synchronized (mVehiclePowerSyncObject) {
                        mVehiclePowerManager.setVpsEventStatus(Constants.VehiclePowerStatus.RESUME);
                        reStartApplication();
                    }
                }

                /**
                 * Application stop
                 */
                @Override
                public void onAppStop() {
                    stopApplication();
                    mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_VPS_STOP);
                }

                /**
                 * Method to start the media application.
                 */
                private void startApplication() {
                    synchronized (mVehiclePowerSyncObject) {
                        mIsVehiclePwrReady = true;
                        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MNGR_START_APP);
                        if (mPowerServiceHandlerThread == null) {
                            mPowerServiceHandlerThread = new HandlerThread(POWER_SERVICE_HANDLER_THREAD_NAME);
                            mPowerServiceHandlerThread.start();
                            mPowerServiceHandler = new Handler(mPowerServiceHandlerThread.getLooper());
                            mLogUtility.info(AlexaAdapterServiceLogId.AAS_MNGR_START_APP,
                                    "Creating Thread");
                        } else if (mPowerServiceHandlerThread.getState() == Thread.State.NEW) {
                            mPowerServiceHandlerThread.start();
                            mPowerServiceHandler = new Handler(mPowerServiceHandlerThread.getLooper());
                            mLogUtility.info(AlexaAdapterServiceLogId.AAS_MNGR_START_APP,
                                    "Thread.State.NEW");
                        } else if (mPowerServiceHandlerThread.getState() == Thread.State.WAITING) {
                            mPowerServiceHandler = new Handler(mPowerServiceHandlerThread.getLooper());
                            mLogUtility.info(AlexaAdapterServiceLogId.AAS_MNGR_START_APP,
                                    "Thread.State.WAITING");
                        } else if (mPowerServiceHandlerThread.getState() == Thread.State.TERMINATED) {
                            mPowerServiceHandlerThread = null;
                            mPowerServiceHandlerThread = new HandlerThread(POWER_SERVICE_HANDLER_THREAD_NAME);
                            mPowerServiceHandlerThread.start();
                            mPowerServiceHandler = new Handler(mPowerServiceHandlerThread.getLooper());
                            mLogUtility.info(AlexaAdapterServiceLogId.AAS_MNGR_START_APP,
                                    "Thread.State.TERMINATED");
                        } else {
                            mLogUtility.info(AlexaAdapterServiceLogId.AAS_MNGR_START_APP,
                                    "Invalid handler thread state");
                        }

                        if (mPowerServiceHandler != null) {
                            mPowerServiceHandler.post(this::registerAppRestoreCallback);
                        } else {
                            mLogUtility.info(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                                            "mPowerServiceHandler is null!");
                        }
                        setAlexaStatus(AlexaStatus.INITIALIZING, false);
                    }
                }

                /**
                 * Method used to stop the alexa application thread.
                 */
                private void stopApplication() {
                    synchronized (mVehiclePowerSyncObject) {
                        handleAppStopEvent();
                        mVehiclePowerManager.stopProcessingComplete();
                    }
                }

                /**
                 * Method to restart application.
                 */
                private void reStartApplication() {
                    AlexaSamManager.getInstance().registerSamListener();
                    mAlexaAudioModeManager.registerAudioSourceStateListener();
                    mAlexaVehicleConfigManager.init();
                    mExternalInputKeyManager.subscribePhoneAndVoice();
                    setAlexaStatus(AlexaStatus.INITIALIZING, true);
                    reRegisterApplication();
                    mVehiclePowerManager.notifyStartComplete();
                    mIsVehiclePwrReady = true;
                }

                /**
                 * Method to register app manager callback.
                 */
                private void registerAppRestoreCallback() {
                    mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_REGISTER_APP_RESTORE_CALLBACK);
                    AppRestoreManager.getInstance().init(mContext, mRestoreCallback);
                    AlexaSamManager.getInstance().registerSamListener();
                    mVehiclePowerManager.notifyStartComplete();
                }
            };

    /**
     * Member variable to handle the FeatureSet service call back.
     */
    private final FeatureSetManager.IFeatureSetServiceListener mFeatureSetServiceListener = () -> {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_FSS_SERVICE_CONNECTED,
                "mIsAppRestored :" + mIsAlexaAppInstalled + "mIsVehiclePwrReady :" + mIsVehiclePwrReady);
        if (mIsVehiclePwrReady && mIsAlexaAppInstalled) {
            startAlexaApplication();
        }
    };

    /**
     * Variable to store the instance of IRestoreCallback.
     */
    private final AppRestoreManager.IRestoreCallback mRestoreCallback = status -> {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_APP_RESTORE,
                "status :" + status + "mIsVehiclePwrReady :" + mIsVehiclePwrReady);
        if (status) {
            boolean installedStatus = isAlexaAppInstalled();
            mIsAlexaAppInstalled = installedStatus;
            if (installedStatus) {
                if (mIsVehiclePwrReady) {
                    mFeatureSetManager.init(mContext, mFeatureSetServiceListener);
                }
            }  else {
                stopService();
            }
        }
    };

    /**
     * Instance of external input key manager.
     */
    private final ExternalInputKeyServiceListener.IExternalInputKeyServiceListener mInputKeyServiceListener
            = new ExternalInputKeyServiceListener.IExternalInputKeyServiceListener() {

                /**
                 * Listener method for getting external input key press notifications.
                 * @param key      : Pressed key name.
                 * @param action    : Pressed key action.
                 * @param priority : pressed key priority.
                 */
                @Override
                public void onKeyEvent(int key, int action, int priority) {
                    mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_ON_KEY_EVENT,
                            "key :" + key + "action :" + action + " priority :" + priority);
                    switch (key) {
                        case EKey.PHONE_ANSWER:
                        case EKey.VOICE_RECOGNITION:
                            handleHybridKeyAction(action);
                            break;
                        case EKey.BACK:
                        case EKey.TUNE_SCROLL :
                        case EKey.BROWSE_ENTER :
                        case EKey.PRESET :
                        case EKey.MODE_ADVANCE :
                        case EKey.SEEK_DOWN :
                        case EKey.SEEK_UP:
                        case EKey.LEFT:
                        case EKey.RIGHT:
                            handleBrowseButton(key, action);
                            break;
                        default:
                            break;

                    }
                }

                /**
                 * Method to handle perform close alexa session.
                 * @param key : key.
                 * @param action : action.
                 */
                private void handleBrowseButton(int key, int action) {
                    if (mAlexaAudioModeManager.isAlexaVrActive()) {
                        if (!(key == EKey.SEEK_DOWN || key == EKey.SEEK_UP)) {
                            if ((key == EKey.TUNE_SCROLL || action == EKeyAction.LONG_PRESS
                                    || action == EKeyAction.SHORT_PRESS)
                                    && mAlexaAudioModeManager.isAlexaVrActive()) {
                                closeAlexaSession();
                            } else {
                                AlexaAdapterLog.log(Constants.TAG,
                                        "AlexaAdapterServiceManager handleBrowseButton not handled isAlexaVrActive");
                            }
                        }
                    } else if (mAlexaAudioModeManager.isAlexaSourceActive()) {
                        if ((key == EKey.SEEK_UP || key == EKey.RIGHT)
                                && (action == EKeyAction.SHORT_PRESS
                                || action == EKeyAction.LONG_PRESS)) {
                            playNext();
                        } else if ((key == EKey.SEEK_DOWN || key == EKey.LEFT)
                                && (action == EKeyAction.SHORT_PRESS
                                || action == EKeyAction.LONG_PRESS)) {
                            playPrevious();
                        } else if (key == EKey.TUNE_SCROLL) {
                            skip(action);
                        } else {
                            AlexaAdapterLog.log(Constants.TAG,
                                    "AlexaAdapterServiceManager handleBrowseButton not handled isAlexaSourceActive");
                        }
                    } else {
                        AlexaAdapterLog.log(Constants.TAG,
                                "AlexaAdapterServiceManager handleBrowseButton not handled");
                    }
                }

                /**
                 * Method to skip the current song.
                 * @param skipCount : skip count.
                 */
                private void skip(int skipCount) {
                    AsyncTask.execute(() -> {
                        boolean isForward = skipCount > 0;
                        int count = Math.abs(skipCount);
                        for (int i = 0; i < count; i++) {
                            if (isForward) {
                                playNext();
                            } else {
                                playPrevious();
                            }
                            try {
                                Thread.sleep(50);
                            } catch (InterruptedException e) {
                                mLogUtility.warn(AlexaAdapterServiceLogId.AAS_MGR_HANDLE_BROWSE_BUTTONS,
                                        "AlexaAdapterServiceManager handleBrowseButton not handled",
                                        e);
                                Thread.currentThread().interrupt();
                            }
                        }
                    });
                }

                /**
                 * Listener method for getting external input long key press notifications.
                 * @param key : Pressed key name.
                 */
                @Override
                public void onKeyLongPressEvent(int key) {
                    mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_ON_KEY_LONG_PRESS_EVENT,
                            "key :" + key);
                }

                /**
                 * Method to handle phone and voice button.
                 * @param action : action.
                 */
                private void handleHybridKeyAction(int action) {
                    if (action == EKeyAction.LONG_PRESS
                            || action == EKeyAction.SHORT_PRESS) {
                        int topActivity = ScreenManager.getInstance().getTopActivity();
                        if (mAlexaAudioModeManager.isAlexaVrActive()) {
                            mAlexaAlexaAppManager.interruptAlexaSession();
                        } else if (isHardKeyActionForNavigation(action)) {
                            AlexaUtils.sendCloseAlexaSessionToNavi(mContext,
                                    Constants.ACTION_TOM_KEY_PRESSED);
                        } else if (!mAlexaAudioModeManager.isAlexaVrActive()
                                && topActivity != Constants.ScreenName.NAV
                                && action == EKeyAction.SHORT_PRESS
                                && !mAlexaAudioModeManager.isCallActive()) {
                            mAlexaAlexaAppManager.onOpenAlexaSession();
                        } else {
                            AlexaAdapterLog.log(Constants.TAG,
                                    "AlexaAdapterServiceManager handleHybridKeyAction event not handled");
                        }
                    } else {
                        AlexaAdapterLog.log(Constants.TAG,
                                "AlexaAdapterServiceManager handleHybridKeyAction event not handled");
                    }
                }

                /**
                 * Method to check hard key action event for navigation.
                 * @param action : action status.
                 * @return true of HK is handled for navigation.
                 */
                private boolean isHardKeyActionForNavigation(int action) {
                    boolean isNavHardKeyEvent = false;
                    if (mAlexaAudioModeManager.isTomTomVrActive()) {
                        if (action == EKeyAction.SHORT_PRESS || mAlexaPhoneManager.isBtDeviceConnected()) {
                            isNavHardKeyEvent = true;
                        } else {
                            AlexaAdapterLog.log(Constants.TAG,
                                    "AlexaAdapterServiceManager isTomTomVrActive event not handled");
                        }
                    } else {
                        AlexaAdapterLog.log(Constants.TAG,
                                "AlexaAdapterServiceManager navScreen event not handled");
                    }
                    return isNavHardKeyEvent;
                }
            };

    /**
     * Instance of infotainment state listener.
     */
    private final  AlexaInfotainmentStateManager.InfotainmentStateListener mInfotainmentStateListener
            = new AlexaInfotainmentStateManager.InfotainmentStateListener() {

                /**
                 * Function which will be invoked when service is connected
                 */
                @Override
                public void notifyServiceConnected() {
                    mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_ISM_NOTIFY_SERVICE_CONNECTED);
                }

                /**
                * Function to notify audio mode change
                * @param eAudioMode : audio mode
                */
                @Override
                public void onAudioModeChange(EAudioMode eAudioMode) {
                    mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_ISM_ON_AUDIO_MODE_CHANGE);
                    for (AlexaMediaManager mediaManager : mAlexaMediaManagers) {
                        if (mediaManager != null) {
                            mediaManager.onAudioModeChange(eAudioMode);
                        }
                    }
                }

                /**
                * Function to notify system state
                * @param eSystemState : system state
                */
                @Override
                public void onSystemStateChange(ESystemState eSystemState) {
                    mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_ISM_ON_SYSTEM_STATE_CHANGE);
                    for (AlexaMediaManager mediaManager : mAlexaMediaManagers) {
                        if (mediaManager != null) {
                            mediaManager.onSystemStateChange(eSystemState);
                        }
                    }
                }

                /**
                * Function to notify IS State Change
                * @param eisState : EIS state
                */
                @Override
                public void onEisStateChange(EISState eisState) {
                    mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_ISM_ON_EIS_STATE_CHANGE);
                    for (AlexaMediaManager mediaManager : mAlexaMediaManagers) {
                        if (mediaManager != null) {
                            mediaManager.onEisStateChange(eisState);
                        }
                    }
                }

                /**
                 * Function to notify the display state.
                 * @param cameraDisplayState : display state.
                 */
                @Override
                public void onRearCameraDisplayStateChanged(ERearCameraDisplayState cameraDisplayState) {
                    synchronized (mAlexaMicInterruptLock) {
                        if (cameraDisplayState == REAR_CAMERA_DISPLAYED) {
                            handleRearCameraDisplayed();
                        } else if (cameraDisplayState == REAR_CAMERA_NOT_DISPLAYED) {
                            handleRearCameraNotDisplayed();
                        } else {
                            AlexaAdapterLog.log("onRearCameraDisplayStateChanged", " status" + cameraDisplayState);
                        }

                    }
                }
            };

    /**
     * Variable to store the object of audio focus change events.
     */
    private final AlexaAudioModeManager.IAlexaAudioListener mAudioListener
            =  new AlexaAudioModeManager.IAlexaAudioListener() {

                    /**
                     * Call back event to handle audio focus change
                     * @param audioSourceIdReceived : received audio source Id
                     * @param action : action
                     * @param activeEntertainment : active entertainment source
                     * @param reason : active entertainment source
                     */
                    @Override
                    public void onAudioFocusChange(int audioSourceIdReceived, int action,
                                                   int activeEntertainment, int reason) {
                        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_AUDIO_FOCUS_CHANGE,
                                new Integer[] {audioSourceIdReceived, action, activeEntertainment, reason});
                        synchronized (mAlexaMicInterruptLock) {
                            if (audioSourceIdReceived != AlexaAdapterManager.VOICE) {
                                onAlexaSourceAction(audioSourceIdReceived, action);
                            } else {
                                AlexaAdapterLog.log(Constants.TAG,
                                        "AlexaAdapterServiceManager onAudioFocusChange event not handled");
                            }
                        }
                    }

                    /**
                     * Method to handle mute state change events.
                     * @param muteState : mute state.
                     */
                    @Override
                    public void onMuteStateChange(int muteState) {
                        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_MUTE_STATE_CHANGE,
                                muteState);
                        if (mAlexaAudioModeManager.isAlexaSourceActive()) {
                            if (muteState == AudioModeManager.MUTE_OFF) {
                                play();
                            } else if (muteState == AudioModeManager.MUTE_ON) {
                                pause();
                            } else {
                                AlexaAdapterLog.log(Constants.TAG,
                                        "AlexaAdapterServiceManager mIMuteStateListener event not handled");
                            }
                        }
                    }

                    /**
                     * Method to handle audio source change action.
                     * @param audioSourceId : audio source id.
                     * @param action : action.
                     */
                    @Override
                    public void onRequestInformationAction(int audioSourceId, int action) {
                        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_REQUEST_INFORMATION_ACTION,
                                new Integer[]{audioSourceId, action});
                        synchronized (mAlexaMicInterruptLock) {
                            int lastAction = mAlexaAlexaAppManager.getPreviousSourceAction(AlexaAdapterManager.VOICE);
                            if (audioSourceId != AlexaAdapterManager.VOICE) {
                                onAlexaSourceAction(audioSourceId, action);
                            } else if (action == AlexaAdapterManager.ACTION_START
                                    && mAudioMicSource == AlexaAdapterManager.VOICE) {
                                vrMicEventWithPermissionGranted();
                            } else if (action == AlexaAdapterManager.ACTION_STOP && lastAction != action) {
                                sendVoiceStopAction();
                            } else if (action != AlexaAdapterManager.ACTION_START
                                    && action != AlexaAdapterManager.ACTION_STOP) {
                                onAlexaSourceAction(audioSourceId, action);
                            } else {
                                AlexaAdapterLog.log(Constants.TAG,
                                        "onRequestInformationAction onAlexaSourceAction not handled");
                            }
                        }
                    }
                };

    /**
     * Instance of ipc service listener.
     */
    private final IpcServiceManager.IpcServiceListener mIpcServiceListener = () -> {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_IPC_SERVICE_CONNECTED);
        AlexaInfotainmentStateManager.getInstance().init(mContext, mInfotainmentStateListener);
    };

    /**
     * Listener for audio mic manager.
     */
    private final AlexaAudioMicManager.IMicEventListener mIMicEventListener
            = new AlexaAudioMicManager.IMicEventListener() {

                /**
                 * Method to handle mic change events.
                 * @param permissionStatus : permission status.
                 */
                @Override
                public void onMicEvent(int permissionStatus, int audioSourceId) {
                    mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_MIC_EVENT,
                            new Integer[]{audioSourceId, permissionStatus});
                    synchronized (mAlexaMicInterruptLock) {
                        switch (audioSourceId) {
                            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD:
                                handleWuwMicEvent(permissionStatus, audioSourceId);
                                break;
                            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR:
                                handleVrMicEvent(permissionStatus);
                                break;
                            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_CALL:
                                handleCallMicEvent(permissionStatus);
                                break;
                            default:
                                releaseOtherSource(permissionStatus);
                                AlexaAdapterLog.log(Constants.TAG, "onMicEvent event not handled: " + permissionStatus
                                        + " sourceId : " + audioSourceId);
                                break;
                        }
                    }
                }

                /**
                 * Method to remove already set mic manager events.
                 * @param permissionStatus : permission status.
                 */
                private void releaseOtherSource(int permissionStatus) {
                    if (mAudioMicSource != Constants.INVALID_VALUE) {
                        if (permissionStatus == AudioMicManager.EVENT_RELEASE_NOTIFICATION) {
                            int source = mAlexaAudioModeManager.convertAudioSourceId(mAudioMicSource);
                            mAlexaAudioSignalProcessManager.stopSignalProcessing();
                            mAlexaAudioMicManager.releaseMic(source);
                            AudioBufferManager.getInstance().stopRecording();
                            int action = AlexaAdapterManager.ACTION_STOP;
                            if (mAudioMicSource == AlexaAdapterManager.WUW) {
                                handleAlexaStatusValueWuwInterrupt();
                                action = AlexaAdapterManager.ACTION_PAUSE;
                                if (!mAlexaAudioModeManager.isIsWuWEnabled()
                                        || !mAlexaAlexaAppManager.isIsBufferReady()) {
                                    action = Constants.INVALID_VALUE;
                                }
                            } else {
                                if (mAudioMicSource == AlexaAdapterManager.VOICE) {
                                    setAlexaStatus(AlexaStatus.IDLE, false);
                                    if (!mAlexaAudioModeManager.isAlexaVrActive()) {
                                        mAlexaAlexaAppManager.onAlexaSourceAction(mAudioMicSource, action);
                                    }
                                } else {
                                    mAlexaAlexaAppManager.onAlexaSourceAction(mAudioMicSource, action);
                                }
                            }
                            if (action != Constants.INVALID_VALUE) {
                                onAlexaSourceAction(mAudioMicSource, action);
                            }
                            mAudioMicSource = Constants.INVALID_VALUE;
                        } else if (permissionStatus == AudioMicManager.EVENT_NOT_GRANTED) {
                            onAlexaSourceAction(mAudioMicSource,
                                    AlexaAdapterManager.ACTION_DENY);
                        } else {
                            AlexaAdapterLog.log(Constants.TAG,
                                    "releaseOtherSource event not handled: " + permissionStatus);
                        }
                    }
                }

                /**
                 * Method to handle call mic permission event.
                 * @param permissionStatus : permission status.
                 */
                private void handleCallMicEvent(int permissionStatus) {
                        if (permissionStatus == AudioMicManager.EVENT_NOT_GRANTED) {
                            onAlexaSourceAction(AlexaAdapterManager.CALL,
                                    AlexaAdapterManager.ACTION_DENY);
                        } else if (permissionStatus == AudioMicManager.EVENT_GRANTED) {
                            mAudioMicSource = AlexaAdapterManager.CALL;
                        } else if (permissionStatus == AudioMicManager.EVENT_RELEASE_NOTIFICATION) {
                            AudioBufferManager.getInstance().stopRecording();
                            mAlexaAudioSignalProcessManager.stopSignalProcessing();
                            int source = mAlexaAudioModeManager.convertAudioSourceId(AlexaAdapterManager.CALL);
                            mAlexaAudioMicManager.releaseMic(source);
                            onAlexaSourceAction(AlexaAdapterManager.CALL,
                                    AlexaAdapterManager.ACTION_STOP);
                            if (mAudioMicSource == AlexaAdapterManager.VOICE) {
                                mAudioMicSource = Constants.INVALID_VALUE;
                            }
                        } else {
                            AlexaAdapterLog.log(Constants.TAG,
                                    "handleCallMicEvent event not handled: " + permissionStatus);
                        }
                }

                /**
                 * Method to handle vr mic change events.
                 * @param permissionStatus : permission status.
                 */
                private void handleVrMicEvent(int permissionStatus) {
                    if (permissionStatus == AudioMicManager.EVENT_NOT_GRANTED) {
                        vrMicEventWithPermissionNotGranted();
                    } else if (permissionStatus == AudioMicManager.EVENT_GRANTED) {
                        mAudioMicSource = AlexaAdapterManager.VOICE;
                        if (mAlexaAudioModeManager.isAlexaVrActive()) {
                            vrMicEventWithPermissionGranted();
                        }
                    } else if (permissionStatus == AudioMicManager.EVENT_RELEASE_NOTIFICATION) {
                        int micSource = AlexaAdapterManager.VOICE;
                        if (mAudioMicSource == AlexaAdapterManager.WUW) {
                            micSource = AlexaAdapterManager.WUW;
                        } else {
                            AudioBufferManager.getInstance().stopRecording();
                            mAlexaAudioSignalProcessManager.stopSignalProcessing();
                            setAlexaStatus(AlexaStatus.IDLE, false);
                        }
                        int source = mAlexaAudioModeManager.convertAudioSourceId(micSource);
                        mAlexaAudioMicManager.releaseMic(source);
                        int lastSourceAction = mAlexaAlexaAppManager.getPreviousSourceAction(AlexaAdapterManager.VOICE);
                        if (mAudioMicSource == AlexaAdapterManager.VOICE
                                && lastSourceAction != AlexaAdapterManager.ACTION_STOP) {
                            sendVoiceStopAction();
                        }
                        mAudioMicSource = Constants.INVALID_VALUE;
                    } else {
                        AlexaAdapterLog.log(Constants.TAG,
                                "handleVrMicEvent event not handled: " + permissionStatus);
                    }
                }

                /**
                 * Method to handle audio mic change events.
                 * @param permissionStatus : permission status.
                 * @param audioSourceId : audio source id.
                 */
                private void handleWuwMicEvent(int permissionStatus, int audioSourceId) {
                    if (permissionStatus == AudioMicManager.EVENT_RELEASE_NOTIFICATION) {
                        mAlexaAudioSignalProcessManager.stopSignalProcessing();
                        mAlexaAudioMicManager.releaseMic(audioSourceId);
                        AudioBufferManager.getInstance().stopRecording();
                        if (mAudioMicSource == AlexaAdapterManager.WUW) {
                            handleAlexaStatusValueWuwInterrupt();
                        }
                    } else if (permissionStatus == AudioMicManager.EVENT_GRANTED) {
                        mAlexaAudioSignalProcessManager.startSignalProcessing();
                        handleAlexaStatusValueWuwInterruptEnd();
                        mAudioMicSource = AlexaAdapterManager.WUW;
                    } else if (permissionStatus == AudioMicManager.EVENT_NOT_GRANTED) {
                        onAlexaSourceAction(AlexaAdapterManager.WUW,
                                AlexaAdapterManager.ACTION_DENY);
                    } else {
                        AlexaAdapterLog.log(Constants.TAG, "onMicEvent event not handled: "
                                + permissionStatus + " audioSourceId : " + audioSourceId);
                    }
                }
            };

    /**
     * Constructor for AlexaAdapterServiceManager.
     */
    private AlexaAdapterServiceManager() {
        mLogUtility = AlexaAdapterLog.getLogInstance();
        mAlexaPhoneManager = new AlexaPhoneManager();
        mAlexaAlexaAppManager = new AlexaAppManager();
        mAlexaScreenListener = new AlexaScreenInterface();
        try {
            mAudioBuffer = SharedMemory.create("mAudioBuffer", Constants.SHM_TOTAL_BUFFER_SIZE);
            mAudioBuffer.setProtect(OsConstants.PROT_READ | OsConstants.PROT_WRITE);
            mCoverArt = SharedMemory.create("AlbumArt", Constants.ALBUM_ART_SIZE);
            mCoverArt.setProtect(OsConstants.PROT_READ | OsConstants.PROT_WRITE);
            mMspLogoDay = SharedMemory.create("mspLogoNight", Constants.ALBUM_ART_SIZE);
            mMspLogoDay.setProtect(OsConstants.PROT_READ | OsConstants.PROT_WRITE);
            mMspLogoNight = SharedMemory.create("mspLogoDay", Constants.ALBUM_ART_SIZE);
            mMspLogoNight.setProtect(OsConstants.PROT_READ | OsConstants.PROT_WRITE);
        } catch (ErrnoException e) {
            e.printStackTrace();
        }
    }

    /**
     * Static method to get the alexa adapter service manager.
     * @return single ton instance of {@link AlexaAdapterServiceManager}
     */
    public static synchronized AlexaAdapterServiceManager getInstance() {
        if (sInstance == null) {
            sInstance = new AlexaAdapterServiceManager();
        }
        return  sInstance;
    }

    /**
     * Method to register callback from AlexaAdapter to AlexaTestApp.
     * @param listener : alexaAdapter event to AlexaApp.
     * @param packageName : package name of forward caller.
     * @param mediaBrowserServiceClassName : class name of MediaBrowserService which is used to establish
     *                                     media session.
     */
    public void registerAlexaAppListener(String packageName, String mediaBrowserServiceClassName,
                                         IAlexaAppListener listener) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_REGISTER_ALEXA_APP_LISTENER,
                "packageName :" + packageName
                        + " mediaBrowserServiceClassName:" + mediaBrowserServiceClassName);
        mAlexaAlexaAppManager.setBufferReady(false);
        mAlexaAlexaAppManager.registerAlexaAppListener(listener);
        initMediaManager(packageName, mediaBrowserServiceClassName);
    }

    /**
     * Method to un-register callback from AlexaAdapter to AlexaApp.
     * @param listener : alexaAdapter event to AlexaApp.
     */
    public void unRegisterAlexaAppListener(IAlexaAppListener listener) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_UN_REGISTER_ALEXA_APP_LISTENER);
        mAlexaAlexaAppManager.unRegisterAlexaAppListener(listener);
    }

    /**
     * Method to register callback from AlexaAdapter to MediaTestApp.
     * @param packageName : package name of forward caller.
     * @param listener : alexaAdapter event to AlexaApp.
     */
    public void registerAlexaMediaListener(String packageName, IAlexaMediaListener listener) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_REGISTER_ALEXA_MEDIA_LISTENER, packageName);
        String managerType = getMediaManagerType(packageName);
        for (AlexaMediaManager mediaManager : mAlexaMediaManagers) {
            if (mediaManager != null
                    && managerType.equals(mediaManager.getMediaMgrType())) {
                mediaManager.registerAlexaMediaListener(listener);
            }
        }
        mAlexaMediaListeners.put(managerType, listener);
    }

    /**
     * Method to un-register callback from AlexaAdapter to MediaApp.
     * @param listener : alexaAdapter event to MediaApp.
     */
    public void unRegisterAlexaMediaListener(IAlexaMediaListener listener) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_UN_REGISTER_ALEXA_MEDIA_LISTENER);
        removeMediaListeners(listener);
        for (AlexaMediaManager mediaManager : mAlexaMediaManagers) {
            if (mediaManager != null) {
                mediaManager.unRegisterAlexaMediaListener(listener);
            }
        }
    }

    /**
     * Method to register callback from AlexaAdapter to PhoneApp.
     * @param listener : alexaAdapter event to PhoneApp.
     */
    public void registerAlexaPhoneListener(IAlexaPhoneListener listener) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_REGISTER_ALEXA_PHONE_LISTENER);
        mAlexaPhoneManager.registerAlexaPhoneListener(listener);
    }

    /**
     * Method to un-register callback from AlexaAdapter to PhoneApp.
     * @param listener : alexaAdapter event to PhoneApp.
     */
    public void unRegisterAlexaPhoneListener(IAlexaPhoneListener listener) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_UNREGISTER_ALEXA_PHONE_LISTENER);
        mAlexaPhoneManager.unRegisterAlexaPhoneListener(listener);
    }

    /**
     * Interface for changing audio source.
     */
    public void changeAudioSource() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_CHANGE_AUDIO_SOURCE);
        for (AlexaMediaManager mediaManager : mAlexaMediaManagers) {
            if (mediaManager != null) {
                mediaManager.changeAudioSource();
            }
        }
    }

    /**
     * Interface for changing audio source at startup(IGN ON).
     */
    public void forceChangeAudioSource() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_FORCE_CHANGE_AUDIO_SOURCE);
        for (AlexaMediaManager mediaManager : mAlexaMediaManagers) {
            if (mediaManager != null) {
                mediaManager.forceChangeAudioSource();
            }
        }
        mAlexaAudioModeManager.setAtStartUp(true);
    }

    /**
     * Interface for changing the shuffle mode state.
     * @param shuffleMode : thumps up state.
     */
    public void changeShuffleMode(boolean shuffleMode) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_CHANGE_SHUFFLE_MODE, shuffleMode);
        for (AlexaMediaManager mediaManager : mAlexaMediaManagers) {
            if (mediaManager != null) {
                mediaManager.changeShuffleMode(shuffleMode);
            }
        }
    }

    /**
     * Interface for changing the loop mode state.
     * @param loopMode : thumps up state.
     */
    public void changeLoopMode(boolean loopMode) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_CHANGE_LOOP_MODE, loopMode);
        for (AlexaMediaManager mediaManager :mAlexaMediaManagers) {
            if (mediaManager != null) {
                mediaManager.changeLoopMode(loopMode);
            }
        }
    }

    /**
     * Interface for changing the ThumpsUp state.
     * @param state : thumps up state.
     */
    public void changeThumbUpState(boolean state) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_CHANGE_THUMB_UP_STATE, state);
        for (AlexaMediaManager mediaManager :mAlexaMediaManagers) {
            if (mediaManager != null) {
                mediaManager.changeThumbUpState(state);
            }
        }
    }

    /**
     * Interface for changing the ThumpsDown state.
     * @param state : thumps up state.
     */
    public void changeThumbDownState(boolean state) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_CHANGE_THUMB_DOWN_STATE, state);
        for (AlexaMediaManager mediaManager :mAlexaMediaManagers) {
            if (mediaManager != null) {
                mediaManager.changeThumbDownState(state);
            }
        }
    }

    /**
     * Interface for play next song.
     */
    public void playNext() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_PLAY_NEXT);
        for (AlexaMediaManager mediaManager :mAlexaMediaManagers) {
            if (mediaManager != null) {
                mediaManager.playNext();
            }
        }
    }

    /**
     * Interface for play previous song.
     */
    public void playPrevious() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_PLAY_PREVIOUS);
        for (AlexaMediaManager mediaManager :mAlexaMediaManagers) {
            if (mediaManager != null) {
                mediaManager.playPrevious();
            }
        }
    }

    /**
     * Interface for play the song.
     */
    public void play() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_PLAY);
        for (AlexaMediaManager mediaManager :mAlexaMediaManagers) {
            if (mediaManager != null) {
                mediaManager.play();
            }
        }
    }

    /**
     * Interface for pause the song.
     */
    public void pause() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_PAUSE);
        for (AlexaMediaManager mediaManager :mAlexaMediaManagers) {
            if (mediaManager != null) {
                mediaManager.pause();
            }
        }
    }

    /**
     * Method to update playback controller.
     * @param controllers : playback controller.
     */
    public void updatePlaybackController(List<Controller> controllers) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_UPDATE_PLAYBACK_CONTROLLER);
        for (AlexaMediaManager mediaManager :mAlexaMediaManagers) {
            if (mediaManager != null) {
                mediaManager.updatePlaybackController(controllers, false);
            }
        }
    }

    /**
     * Method to request alexa authentication state.
     */
    public void requestAuthState() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_REQUEST_AUTH_STATE);
        for (AlexaMediaManager mediaManager :mAlexaMediaManagers) {
            if (mediaManager != null) {
                mediaManager.requestAuthState();
            }
        }
    }

    /**
     * Method to request audio source change request.
     * @param audioSource : audio source.
     */
    public void requestAudioSource(@AlexaAdapterManager.AudioSourceId int audioSource) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_REQUEST_AUDIO_SOURCE, audioSource);
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_CAMERA_ALEXA_STATUS,
                "requestAudioSource=" + mAlexaStatus);
        synchronized (mAlexaMicInterruptLock) {
            if (audioSource == AlexaAdapterManager.VOICE) {
                requestAudioSourceWithVoice(audioSource);
            } else if (audioSource == AlexaAdapterManager.WUW) {
                requestAudioSourceWithWuw(audioSource);
            } else {
                mAlexaAudioModeManager.requestAudioSource(audioSource);
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_REQUEST_AUDIO_SOURCE,
                        "abandonAudioSource" + audioSource);
            }
        }
    }

    /**
     * Method to abandon the audio source change action.
     * @param source : source.
     */
    public void abandonAudioSource(int source) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_ABANDON_ALEXA_SESSION, source);
        synchronized (mAlexaMicInterruptLock) {
            if (source == AlexaAdapterManager.VOICE) {
                mExternalInputKeyManager.unSubscribeHardKeyForAlexaVr(true);
                mAlexaAlexaAppManager.resetPreviousSourceValue(source);
                if (mAlexaAudioModeManager.isAlexaVrActive()
                        || mAudioMicSource == AlexaAdapterManager.VOICE) {
                    setAlexaStatus(AlexaStatus.IDLE, false);
                }
            } else if (source == AlexaAdapterManager.WUW) {
                mAlexaAlexaAppManager.resetPreviousSourceValue(source);
            } else {
                AlexaAdapterLog.log(Constants.TAG, "abandonAudioSource:" + source);
            }
            mAlexaAudioModeManager.abandonAudioSource(source);
        }
    }

    /**
     * Method to set the context of current application.
     * @param context : context.
     */
    public void init(Context context) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_INIT);
        mContext = context;
        mAlexaAudioModeManager.init(mAudioListener);
        mAlexaAudioSignalProcessManager.init();
        mAlexaAudioMicManager.init(mIMicEventListener);
        mExternalInputKeyManager.init(mInputKeyServiceListener);
        mVehiclePowerManager.init(mVehiclePowerListener);
        mVehiclePowerManager.subscribe();
        AudioBufferManager.getInstance().init(mAudioBuffer);
    }

    /**
     * Call back event to handle audio focus change
     * @param audioSourceIdReceived : received audio source Id
     * @param action : action
     */
    public void onAlexaSourceAction(int audioSourceIdReceived, int action) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_ON_ALEXA_SOURCE_ACTION,
                new Integer[] {audioSourceIdReceived, action});
        if (audioSourceIdReceived != Constants.INVALID_VALUE) {
            if (audioSourceIdReceived == AlexaAdapterManager.MEDIA) {
                mAlexaAlexaAppManager.onAlexaSourceAction(audioSourceIdReceived, action);
                handleMediaSourceActions(action);
            } else if (audioSourceIdReceived == AlexaAdapterManager.VOICE) {
                handleVrActions(action);
            } else {
                mAlexaAlexaAppManager.onAlexaSourceAction(audioSourceIdReceived, action);
                AlexaAdapterLog.log(Constants.TAG + " AlexaAdapterServiceManager ",
                        " onAlexaSourceAction event not handled");
            }
        }
    }

    /**
     * This interface is called when requesting Alexa session interrupt.
     */
    public void interruptAlexaSession() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_INTERRUPT_ALEXA_SESSION);
        mAlexaAlexaAppManager.interruptAlexaSession();
    }

    /**
     * This interface is called when requesting Alexa session close.
     */
    public void closeAlexaSession() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_CLOSE_ALEXA_SESSION);
        mAlexaAlexaAppManager.closeAlexaSession();
    }

    /**
     *  This interface is called from phone app for close Alexa session.
     */
    public void closeAlexaSessionFromPhone() {
        if (mAlexaAudioModeManager.isAlexaVrActive()) {
            closeAlexaSession();
        }
    }

    /**
     * Method to get the shared memory instance of cover art.
     * @return cover art.
     */
    @Nullable
    public SharedMemory getCoverArt() {
        return mCoverArt;
    }

    /**
     * Method to get the shared memory instance of msp Logo Day.
     * @return msp logo day.
     */
    @Nullable
    public SharedMemory getMspLogoDay() {
        return mMspLogoDay;
    }

    /**
     * Method to get the shared memory instance of msp Logo Night.
     * @return msp logo night.
     */
    @Nullable
    public SharedMemory getMspLogoNight() {
        return mMspLogoNight;
    }

    /**
     * Method to get the shared memory instance of AudioBuffer.
     * @return AudioBuffer.
     */
    @Nullable
    public SharedMemory getAudioBuffer() {
        return mAudioBuffer;
    }

    /**
     * This api is used to request metadata from alexa app.
     */
    public void requestMetadata() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_REQUEST_METADATA);
        for (AlexaMediaManager manager : mAlexaMediaManagers) {
            if (manager != null) {
                manager.requestMetadata();
            }
        }
    }

    /**
     * This api is used to request source playback state of from alexa source.
     */
    public void requestPlaybackState() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_REQUEST_PLAYBACK_STATE);
        for (AlexaMediaManager manager : mAlexaMediaManagers) {
            if (manager != null) {
                manager.requestPlaybackState();
            }
        }
    }

    /**
     * This api is used to request get started button action.
     */
    public void getStartedButtonActivated() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_GET_STARTED_BUTTON_ACTIVATED);
        for (AlexaMediaManager manager : mAlexaMediaManagers) {
            if (manager != null) {
                manager.getStartedButtonActivated();
            }
        }
    }

    /**
     * This api is used to request alexa button action.
     */
    public void alexaButtonActivated() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_ALEXA_BUTTON_ACTIVATED);
        mAlexaAlexaAppManager.onOpenAlexaSession();
    }

    /**
     * Method for handling primary device change event.
     * @param deviceId : device id.
     */
    public void onPrimaryPhoneChanged(String deviceId) {
        mAlexaAlexaAppManager.onPrimaryPhoneChanged(deviceId);
    }

    /**
     * This interface is called when connection-state of CarPlay has changed.
     *
     * @param deviceId the Phone ID of the phone that correspond to this connection-state change.
     * @param connectionState connection-state
     */
    public void onCarPlayConnectionStateChanged(String deviceId, CarPlayConnectionState connectionState) {
        mAlexaAlexaAppManager.onCarPlayConnectionStateChanged(deviceId, connectionState);
    }

    /**
     * Method to check if service is ready.
     * @return true if service is ready.
     */
    public boolean isServiceReady() {
        return mIsServiceReady;
    }

    /**
     * Method to update device language change event.
     */
    public void deviceLanguageChange() {
        for (AlexaMediaManager mediaManager : mAlexaMediaManagers) {
            if (mediaManager != null) {
                mediaManager.deviceLanguageChanged();
            }
        }
    }

    /**
     * Method to get the active mic source.
     * @return mic source.
     */
    public int getMicSource() {
        return mAudioMicSource;
    }

    /**
     * Method to change current audio source.
     */
    public void changeAudioSourceOnStartup() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_CHANGE_AUDIO_SOURCE_ON_STARTUP);
        mAlexaAudioModeManager.switchSourceOnStartup();
    }

    /**
     * Method to send last media source action.
     */
    public void sendMediaAction() {
        int media = AlexaAdapterManager.MEDIA;
        int action = mAlexaAlexaAppManager.getPreviousSourceAction(media);
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_LAST_MEDIA_SOURCE_INFO, action);
        mAlexaAlexaAppManager.sendSourceAction(media, action);
    }

    /**
     * Method to reset the active mic source.
     */
    public void resetMicSource() {
        mAudioMicSource = Constants.INVALID_VALUE;
    }

    /**
     * Method to reset previous resource.
     *
     * @param source : source
     */
    public void resetPreviousSavedSource(int source) {
        mAlexaAlexaAppManager.resetPreviousSourceValue(source);
    }

    /**
     * Method to check buffer is ready.
     */
    public boolean isBufferReady() {
        return mAlexaAlexaAppManager.isIsBufferReady();
    }

    /**
     * This api is used to set carplay projection screen hidden status.
     * And Save status value
     * @param status : status
     */
    public void setDisplayCardStatus(boolean status) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_DISPLAY_CARD_STATUS,
                "AlexaAdapterServiceManager => setDisplayCardStatus" + status);
        mAlexaScreenListener.setDisplayCardStatus(status);
    }

    /**
     * After calling this method, the latest status at the moment is notified.
     * @param listener : listener
     */
    public void subscribeAlexaAdapterScreenListener(IAlexaAdapterScreenListener listener) {
        mAlexaScreenListener.addScreenListener(listener);
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_DISPLAY_CARD_STATUS,
                "AlexaAdapterServiceManager => " + "subscribeAlexaAdapterScreenListener");
    }

    /**
     * Method to initialize media manager class.
     * @param packageName : package name of forward caller.
     * @param mediaBrowserServiceClassName : class name of MediaBrowserService which is used to establish
     *                                     media session.
     */
    private void initMediaManager(String packageName, String mediaBrowserServiceClassName) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_INIT_MEDIA_MANAGER);
        if (isValidApp(packageName)) {
            String managerType = getMediaManagerType(packageName);
            AlexaMediaManager manager = getMediaManager(managerType, mediaBrowserServiceClassName,
                    packageName);
            if (!mAlexaMediaManagers.contains(manager)) {
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_INIT_MEDIA_MANAGER,
                        "initMediaManager doesn't exist: " + manager);
                mAlexaMediaManagers.add(manager);
                registerMediaManagerListener(manager);
                tryStart(manager);
            } else {
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_INIT_MEDIA_MANAGER,
                        "already initialized for MediaMgrType :" + managerType);
            }
        } else {
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_INIT_MEDIA_MANAGER,
                    "invalid package name :" + packageName);
        }
    }

    /**
     * Method to get the media manager type from the given package name.
     * @param packageName : package name.
     * @return MediaManager type string constant.
     */
    @NonNull
    private String getMediaManagerType(String packageName) {
        String managerType = Constants.MediaManagerType.MEDIA_MANAGER;
        if (AlexaAdapterManager.TEST_APP_PACKAGE_NAME.equals(packageName)) {
            managerType = Constants.MediaManagerType.MEDIA_MANAGER_TEST;
        }
        return managerType;
    }

    /**
     * Method to check if the passed package is valid.
     * @param packageName : package name.
     * @return true if package name is valid.
     */
    private boolean isValidApp(String packageName) {
        return AlexaAdapterManager.ALEXA_APP_PACKAGE_NAME.equals(packageName)
                || AlexaAdapterManager.TEST_APP_PACKAGE_NAME.equals(packageName);
    }

    /**
     * Method used to register application callback.
     */
    private void startAlexaApplication() {
        mAlexaAudioModeManager.registerAudioSourceStateListener();
        mAlexaVehicleConfigManager.init();
        IpcServiceManager.getInstance().init(mContext, mIpcServiceListener);
        mExternalInputKeyManager.subscribePhoneAndVoice();
        ScreenManager.getInstance().init(mContext);
    }

    /**
     * Method used to stop the service.
     */
    private void stopService() {
        synchronized (mVehiclePowerSyncObject) {
            mVehiclePowerManager.unsubscribeApp();
            killHandlerThread();
            handleAppStopEvent();
        }
    }

    /**
     * Method to get the media manager type.
     * @param managerType :MediaManager type string constant.
     * @param packageName : package name of forward caller.
     * @param mediaBrowserServiceClassName : class name of MediaBrowserService which is used to establish
     *                                     media session.
     * @return instance of media manager.
     */
    private AlexaMediaManager getMediaManager(String managerType,
                                              String mediaBrowserServiceClassName,
                                              String packageName) {
        for (int i = 0; i < mAlexaMediaManagers.size(); i++) {
            AlexaMediaManager manager = mAlexaMediaManagers.get(i);
            if (manager != null && managerType.equals(manager.getMediaMgrType())) {
                manager.deInit();
                mAlexaMediaManagers.remove(i);
                break;
            } else {
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_GET_MEDIA_MANAGER,
                        "getMediaManager Media mgr null.");
            }
        }
        return new AlexaMediaManager(mediaBrowserServiceClassName,
                packageName, managerType);
    }

    /**
     * Method to check if service is ready.
     * @return true if service is ready.
     */
    private boolean isVpsCompleteAndAppInstalled() {
        String message = " mIsVehiclePwrReady :" + mIsVehiclePwrReady
                + " mIsAlexaAppInstalled :" + mIsAlexaAppInstalled;
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_IS_VPS_COMPLETE_STATUS, message);
        return mIsVehiclePwrReady && mIsAlexaAppInstalled;
    }

    /**
     * Method to retry media manager init sequence.
     * @param mediaManager : manager.
     */
    private void tryStart(AlexaMediaManager mediaManager) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_TRY_START);
        if (isVpsCompleteAndAppInstalled()) {
            mediaManager.init(mContext);
            boolean isVrActive = mAlexaAudioModeManager.isAlexaVrActive();
            mAlexaAlexaAppManager.init();
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_AMM_IS_ALEXA_SSESSION_ACTIVE,
                    isVrActive);
            reRegisterApplication();
        } else {
            handleServiceNotReady(mediaManager);
        }
    }

    /**
     * Method to handle if service is not ready
     * @param mediaManager represents AlexaMediaManager
     */
    private void handleServiceNotReady(AlexaMediaManager mediaManager) {
        if (mMediaInitHandlerThread == null) {
            mMediaInitHandlerThread = new HandlerThread(MEDIA_INIT_HANDLER_THREAD_NAME);
            mMediaInitHandlerThread.start();
            mMediaInitHandler = new Handler(mMediaInitHandlerThread.getLooper());
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_TRY_START_THREAD_STATE,
                    "Creating Thread!");
        } else if (mMediaInitHandlerThread.getState() == Thread.State.NEW) {
            mMediaInitHandlerThread.start();
            mMediaInitHandler = new Handler(mMediaInitHandlerThread.getLooper());
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_TRY_START_THREAD_STATE,
                    "Thread State = NEW");
        } else if (mMediaInitHandlerThread.getState() == Thread.State.WAITING) {
            mMediaInitHandler = new Handler(mMediaInitHandlerThread.getLooper());
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_TRY_START_THREAD_STATE,
                    "Thread State = WAITING");
        } else if (mMediaInitHandlerThread.getState() == Thread.State.TERMINATED) {
            mMediaInitHandlerThread = null;
            mMediaInitHandlerThread = new HandlerThread(MEDIA_INIT_HANDLER_THREAD_NAME);
            mMediaInitHandlerThread.start();
            mMediaInitHandler = new Handler(mMediaInitHandlerThread.getLooper());
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_TRY_START_THREAD_STATE,
                    "Thread State = TERMINATED");
        } else {
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_TRY_START_THREAD_STATE,
                    "Invalid handler thread state");
        }

        if (mMediaInitHandler != null) {
            mMediaInitHandler.postDelayed(() -> tryStart(mediaManager),
                    1000);
        } else {
            mLogUtility.info(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "mSwitchSourceHandler is null!");
        }
    }

    /**
     * Method to check if alexa application is installed.
     * @return true if alexa application is installed.
     */
    private boolean isAlexaAppInstalled() {
        boolean isAlexaAppInstalled;
        isAlexaAppInstalled = isAppInstalled(AlexaAdapterManager.ALEXA_APP_PACKAGE_NAME)
                || isAppInstalled(AlexaAdapterManager.TEST_APP_PACKAGE_NAME);
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_IS_ALEXA_APP_INSTALLED,
                "isAlexaAppInstalled : " + isAlexaAppInstalled);
        return isAlexaAppInstalled;
    }

    /**
     * Method to check application for the given package exists or not.
     * @param packageName : package name.
     * @return true if package name exists else false.
     */
    private boolean isAppInstalled(String packageName) {
        boolean isAlexaAppInstalled;
        try {
            PackageManager packageManager = mContext.getPackageManager();
            PackageInfo info = packageManager.getPackageInfo(packageName, 0);
            isAlexaAppInstalled = info != null;
        } catch (PackageManager.NameNotFoundException e) {
            isAlexaAppInstalled = false;
        }
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_RESTORE_MANAGER_IS_ALEXA_APP_INSTALLED,
                packageName + ":" + isAlexaAppInstalled);
        return isAlexaAppInstalled;
    }

    /**
     * Method used to cancel all VPS threads un register app-restore events.
     */
    private void handleAppStopEvent() {
        mAlexaAudioModeManager.unRegisterCallbacks();
        mAlexaPhoneManager.deInit();
        mAlexaAlexaAppManager.deInit();
        mExternalInputKeyManager.unSubscribeHardKeyForAlexaSource();
        mExternalInputKeyManager.unSubscribeHardKeyForAlexaVr(false);
        AudioBufferManager.getInstance().stopRecordingAndClearBuffer();
        if (mAudioMicSource != Constants.INVALID_VALUE && mAudioMicSource != AlexaAdapterManager.WUW) {
            mAlexaAudioModeManager.abandonAudioSource(mAudioMicSource);
        } else if (mAudioMicSource == AlexaAdapterManager.WUW) {
            int alexaWakeupWord = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD;
            mAlexaAudioMicManager.releaseMic(alexaWakeupWord);
            mAlexaAudioSignalProcessManager.stopSignalProcessing();
        } else if (mAlexaAudioModeManager.isAlexaVrActive()) {
            mAlexaAudioModeManager.abandonAudioSource(AlexaAdapterManager.VOICE);
        } else {
            AlexaAdapterLog.log("AlexaAdapterServiceManager", "stop event event not handled");
        }
        AlexaSamManager samManager = AlexaSamManager.getInstance();
        samManager.terminateSamListener();
        samManager.resetLatestSeqId();
        mIsVehiclePwrReady = false;
        mIsServiceReady = false;
    }

    /**
     * Method to kill the handler thread.
     */
    private void killHandlerThread() {
        if (mPowerServiceHandler != null) {
            mPowerServiceHandler.removeCallbacksAndMessages(null);
        }
        mPowerServiceHandler = null;
        mPowerServiceHandlerThread.quit();
        mPowerServiceHandlerThread.interrupt();
        mPowerServiceHandlerThread = null;
        if (mMediaInitHandlerThread != null) {
            mMediaInitHandlerThread.quit();
            mMediaInitHandlerThread.interrupt();
            mMediaInitHandlerThread = null;
        }
        if (mMediaInitHandler != null) {
            mMediaInitHandler.removeCallbacksAndMessages(null);
            mMediaInitHandler = null;
        }
    }

    /**
     * Method to add media manager listener.
     * @param mediaManager : media manager.
     */
    private void registerMediaManagerListener(AlexaMediaManager mediaManager) {
        IAlexaMediaListener alexaMediaListener = mAlexaMediaListeners.get(mediaManager.getMediaMgrType());
        if (alexaMediaListener != null) {
            mediaManager.registerAlexaMediaListener(alexaMediaListener);
        }
    }

    /**
     * Method to un unregister media manager listener.
     * @param listener : media listener.
     */
    private void removeMediaListeners(IAlexaMediaListener listener) {
        HashMap<String, IAlexaMediaListener> listeners = new HashMap<>(mAlexaMediaListeners);
        for (Map.Entry<String, IAlexaMediaListener> listenerEntry : listeners.entrySet()) {
            if (listener != null && listener.equals(listenerEntry.getValue())) {
                mAlexaMediaListeners.remove(listenerEntry.getKey());
            }
        }
    }

    /**
     * Method to handle alexa vr actions.
     * @param action : action.
     */
    private void handleVrActions(int action) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_HANDLE_VR_ACTIONS, action);
        if (action == AlexaAdapterManager.ACTION_START) {
            mExternalInputKeyManager.subscribeHardKeyForAlexaVr();
        } else if (action == AlexaAdapterManager.ACTION_STOP) {
            mExternalInputKeyManager.unSubscribeHardKeyForAlexaVr(true);
        } else {
            AlexaAdapterLog.log(Constants.TAG,
                    "AlexaAdapterServiceManager handleVrActions event not handled");
        }
        int voice = AlexaAdapterManager.VOICE;
        if ((mAudioMicSource == voice
                && (action != AlexaAdapterManager.ACTION_STOP || mAlexaAudioModeManager.isAlexaVrActive()))) {
            mAlexaAlexaAppManager.onAlexaSourceAction(voice,
                    action);
        } else if (action == AlexaAdapterManager.ACTION_DENY || action == AlexaAdapterManager.ACTION_WAIT) {
            int lastAction = mAlexaAlexaAppManager.getPreviousSourceAction(voice);
            if (lastAction != action) {
                mAlexaAlexaAppManager.onAlexaSourceAction(voice, action);
            }
        } else {
            AlexaAdapterLog.log(Constants.TAG,
                    "AlexaAdapterServiceManager handleVrActions event not handled");
        }
    }

    /**
     * Method to handle media source actions.
     * @param action : action.
     */
    private void handleMediaSourceActions(int action) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_HANDLE_MEDIA_SOURCE_ACTIONS, action);
        mAlexaAudioModeManager.updateAlexaSourceStatus(action);
        if (action == AlexaAdapterManager.ACTION_START) {
            mExternalInputKeyManager.subscribeHardKeyForAlexaSource();
        } else if (action == AlexaAdapterManager.ACTION_STOP) {
            mExternalInputKeyManager.unSubscribeHardKeyForAlexaSource();
        } else {
            AlexaAdapterLog.log(Constants.TAG, "Event not handled");
        }
    }

    /**
     * Method to register application.
     */
    private void reRegisterApplication() {
        mAlexaPhoneManager.init(mContext);
        mAlexaAudioModeManager.registerOnMuteStateListener();
        mIsServiceReady = true;
        if (mAudioMicSource == AlexaAdapterManager.WUW) {
            if (!mAlexaAlexaAppManager.isIsBufferReady()) {
                setAlexaStatus(AlexaStatus.INITIALIZING, true);
                mAlexaAlexaAppManager.notifyAudioBufferSharedMemory();
            }
            if (mAlexaAudioModeManager.isIsWuWEnabled() && mAlexaStatus == AlexaStatus.ALEXA_WUW) {
                AudioBufferManager.getInstance().startRecording();
            }
        }
        mAlexaAudioModeManager.startWuwProcessing();
    }

    /**
     * Method to send VR stop event to AlexaApp.
     */
    private void sendVoiceStopAction() {
        mExternalInputKeyManager.unSubscribeHardKeyForAlexaVr(true);
        if (mAlexaStatus == AlexaStatus.ALEXA_VR) {
            setAlexaStatus(AlexaStatus.IDLE, false);
        }
        AudioBufferManager.getInstance().stopRecording();
        int micSource = mAudioMicSource;
        mAudioMicSource = Constants.INVALID_VALUE;
        mAlexaAudioSignalProcessManager.stopSignalProcessing();
        int source = mAlexaAudioModeManager.convertAudioSourceId(micSource);
        if (micSource == AlexaAdapterManager.VOICE) {
            mAlexaAudioMicManager.releaseMic(source);
        }
        int sourceIdReceived = AlexaAdapterManager.VOICE;
        onAlexaSourceAction(sourceIdReceived,
                AlexaAdapterManager.ACTION_STOP);
        int action = mAlexaAlexaAppManager.getPreviousSourceAction(sourceIdReceived);
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_VOICE_LAST_STOP_ACTION, action);
        if (action != AlexaAdapterManager.ACTION_STOP) {
            mAlexaAlexaAppManager.sendSourceAction(sourceIdReceived,
                    AlexaAdapterManager.ACTION_STOP);
        }
    }

    /**
     * set alexa status value on the basis of RearCameraDisplayState
     */
    private void setAlexaStatus(int alexaStatus, boolean isChecking) {
        if (isChecking) {
            ERearCameraDisplayState cameraDisplayState = AlexaInfotainmentStateManager.getInstance().getDisplayState();
            if (cameraDisplayState == REAR_CAMERA_DISPLAYED) {
                mAlexaStatus = AlexaStatus.ALEXA_WUW_CAMERA;
            } else if (cameraDisplayState == REAR_CAMERA_NOT_DISPLAYED) {
                mAlexaStatus = AlexaStatus.ALEXA_WUW;
            } else {
                mAlexaStatus = AlexaStatus.INITIALIZING;
            }
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_SET_ALEXA_STATUS,
                    "cameraDisplayState : " + cameraDisplayState);
        } else {
            mAlexaStatus = alexaStatus;
        }
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_SET_ALEXA_STATUS,
                        "mAlexaStatus : " + mAlexaStatus);
    }

    /**
     * Handle actions with WUW request audio source
     * @param audioSource : audioSource
     */
    private void requestAudioSourceWithWuw(int audioSource) {
        mAlexaAudioModeManager.requestAudioSource(audioSource);
        if (mAudioMicSource == AlexaAdapterManager.WUW) {
            mAlexaAlexaAppManager.sendSourceAction(audioSource, AlexaAdapterManager.ACTION_START);
            if (mAlexaStatus == AlexaStatus.ALEXA_WUW_CAMERA
                    || mAlexaStatus == AlexaStatus.IDLE
                    || mAlexaStatus == AlexaStatus.IDLE_CAMERA
                    || mAlexaStatus == AlexaStatus.ALEXA_VR
                    || mAlexaStatus == AlexaStatus.ALEXA_VR_PREPARATION
                    || mAlexaStatus == AlexaStatus.ALEXA_VR_PREPARATION_CAMERA) {
                mAlexaAlexaAppManager.sendSourceAction(audioSource, AlexaAdapterManager.ACTION_PAUSE);
            } else if (mAlexaStatus == AlexaStatus.ALEXA_WUW) {
                AudioBufferManager.getInstance()
                        .startRecording();
            } else if (mAlexaStatus == AlexaStatus.INITIALIZING) {
                setAlexaStatus(AlexaStatus.ALEXA_WUW, false);
                AudioBufferManager.getInstance()
                        .startRecording();
            } else {
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_CAMERA_ALEXA_STATUS,
                        "failed mAlexaStatus condition");
            }
        }
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_CAMERA_ALEXA_STATUS,
                ",mAudioMicSource=" + mAudioMicSource
                        + ",mAlexaStatus" + mAlexaStatus);
    }

    /**
     * Handle actions with Voice request audio source
     *
     * @param audioSource : audioSource
     */
    private void requestAudioSourceWithVoice(int audioSource) {
        if (mAlexaStatus == AlexaStatus.IDLE || mAlexaStatus == AlexaStatus.ALEXA_WUW) {
            setAlexaStatus(AlexaStatus.ALEXA_VR_PREPARATION, false);
            mAlexaAudioModeManager.requestAudioSource(audioSource);
            mAlexaAlexaAppManager.resetPreviousSourceValue(audioSource);
        } else if (mAlexaStatus == AlexaStatus.IDLE_CAMERA
                || mAlexaStatus == AlexaStatus.ALEXA_WUW_CAMERA
                || mAlexaStatus == AlexaStatus.ALEXA_VR
                || mAlexaStatus == AlexaStatus.ALEXA_VR_PREPARATION
                || mAlexaStatus == AlexaStatus.ALEXA_VR_PREPARATION_CAMERA) {
            mAlexaAlexaAppManager.sendSourceAction(AlexaAdapterManager.VOICE,
                    AlexaAdapterManager.ACTION_DENY);
        } else {
            AlexaAdapterLog.log("AlexaAdapterServiceManager", "requestAudioSourceWithVoice");
        }
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_CAMERA_ALEXA_STATUS,
                "audioSource=" + audioSource
                        + ",mAlexaStatus=" + mAlexaStatus);
    }

    /**
     * code for handling if VR mic permission not granted
     */
    private void vrMicEventWithPermissionNotGranted() {
        onAlexaSourceAction(AlexaAdapterManager.VOICE,
                AlexaAdapterManager.ACTION_DENY);
        if (mAlexaStatus == AlexaStatus.ALEXA_VR_PREPARATION) {
            setAlexaStatus(AlexaStatus.IDLE, false);
        } else if (mAlexaStatus == AlexaStatus.ALEXA_VR_PREPARATION_CAMERA) {
            setAlexaStatus(AlexaStatus.IDLE_CAMERA, false);
        } else {
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_MIC_EVENT,
                    "vrMicEventWithPermissionNotGranted :mAlexaStatus : " + mAlexaStatus);
        }
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_CAMERA_ALEXA_STATUS,
                "vrMicEventWithPermissionNotGranted :mAlexaStatus=" + mAlexaStatus);
    }

    /**
     * code for handling if VR mic permission granted
     */
    private void vrMicEventWithPermissionGranted() {
        mAudioMicSource = AlexaAdapterManager.VOICE;
        if (mAlexaStatus == AlexaStatus.ALEXA_VR_PREPARATION) {
            handleSetAlexaVrAtPreparationPeriod();
        } else if (mAlexaStatus == AlexaStatus.ALEXA_VR_PREPARATION_CAMERA) {
            mAlexaAudioModeManager.releaseAudioOutput(AlexaAdapterManager.VOICE);
            setAlexaStatus(AlexaStatus.IDLE_CAMERA, false);
            onAlexaSourceAction(mAudioMicSource, AlexaAdapterManager.ACTION_DENY);
        }  else {
            AlexaAdapterLog.log("AlexaAdapterServiceManager", "vrMicEventWithPermissionGranted");
        }
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_CAMERA_ALEXA_STATUS,
                "vrMicEventWithPermissionGranted :mAlexaStatus=" + mAlexaStatus);
    }

    /**
     * update alexa status value during WUW interrupt
     * handle source action change request
     */
    private void handleAlexaStatusValueWuwInterrupt() {
        if (mAlexaStatus == AlexaStatus.ALEXA_WUW_CAMERA) {
            mAlexaStatus = AlexaStatus.IDLE_CAMERA;
        } else if (mAlexaStatus == AlexaStatus.ALEXA_WUW) {
            mAlexaStatus = AlexaStatus.IDLE;
            onAlexaSourceAction(AlexaAdapterManager.WUW,
                    AlexaAdapterManager.ACTION_PAUSE);
            mAudioMicSource = Constants.INVALID_VALUE;
        }  else {
            AlexaAdapterLog.log("AlexaAdapterServiceManager", "vrMicEventWithPermissionGranted");
        }
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_CAMERA_ALEXA_STATUS,
                "handleAlexaStatusValueWuwInterrupt :mAlexaStatus=" + mAlexaStatus);
    }

    /**
     * handle changed Rear Camera Displayed status
     */
    private void handleRearCameraDisplayed() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_CAMERA_STATUS_CHANGE,
                "handleRearCameraDisplayed :mAlexaStatus" + mAlexaStatus);
        switch (mAlexaStatus) {
            case AlexaStatus.ALEXA_WUW:
                setAlexaStatus(AlexaStatus.ALEXA_WUW_CAMERA, false);
                AudioBufferManager.getInstance().stopRecording();
                mAlexaAlexaAppManager.sendSourceAction(AlexaAdapterManager.WUW,
                        AlexaAdapterManager.ACTION_PAUSE);
                break;
            case AlexaStatus.ALEXA_VR:
                setAlexaStatus(AlexaStatus.IDLE_CAMERA, false);
                sendVoiceStopAction();
                break;
            case AlexaStatus.ALEXA_VR_PREPARATION:
                setAlexaStatus(AlexaStatus.ALEXA_VR_PREPARATION_CAMERA, false);
                break;
            case AlexaStatus.IDLE:
                setAlexaStatus(AlexaStatus.IDLE_CAMERA, false);
                break;
            default:
                break;
        }
    }

    /**
     * handle changed Rear Camera not Displayed status
     */
    private void handleRearCameraNotDisplayed() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_CAMERA_STATUS_CHANGE,
                "handleRearCameraNotDisplayed :mAlexaStatus" + mAlexaStatus
        );
        switch (mAlexaStatus) {
            case AlexaStatus.ALEXA_WUW_CAMERA:
                setAlexaStatus(AlexaStatus.ALEXA_WUW, false);
                mAlexaAlexaAppManager.sendSourceAction(AlexaAdapterManager.WUW,
                        AlexaAdapterManager.ACTION_RESUME);
                AudioBufferManager.getInstance().startRecording();
                break;
            case AlexaStatus.ALEXA_VR_PREPARATION_CAMERA:
                setAlexaStatus(AlexaStatus.ALEXA_VR_PREPARATION, false);
                break;
            case AlexaStatus.IDLE_CAMERA:
                setAlexaStatus(AlexaStatus.IDLE, false);
                break;
            case AlexaStatus.INITIALIZING:
                if (mAlexaAudioModeManager.isIsWuWEnabled()
                        && mAlexaAlexaAppManager.isIsBufferReady()) {
                    setAlexaStatus(AlexaStatus.ALEXA_WUW, false);
                    int sourceAction = mAlexaAlexaAppManager.getPreviousSourceAction(AlexaAdapterManager.WUW);
                    if (sourceAction == AlexaAdapterManager.ACTION_PAUSE) {
                        onAlexaSourceAction(sourceAction, AlexaAdapterManager.ACTION_START);
                    }
                }
                break;
            default:
                break;
        }
    }

    /**
     * handle unsubscribe hardkey, Stop writing data to buffer, Stop Signal Processing(for AlexaVR)
     * Release speech stream, Release MIC-in AlexaVR
     */
    private void handleStopVrMicEvents() {
        mExternalInputKeyManager.unSubscribeHardKeyForAlexaVr(true);
        int source = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR;
        AudioBufferManager.getInstance().stopRecording();
        mAlexaAudioSignalProcessManager.stopSignalProcessing();
        mAlexaAudioMicManager.releaseMic(source);
        int lastSourceAction = mAlexaAlexaAppManager.getPreviousSourceAction(AlexaAdapterManager.VOICE);
        if (mAudioMicSource == AlexaAdapterManager.VOICE
                && lastSourceAction != AlexaAdapterManager.ACTION_STOP) {
            sendVoiceStopAction();
        }
        mAudioMicSource = Constants.INVALID_VALUE;
        mAlexaAlexaAppManager.sendSourceAction(AlexaAdapterManager.VOICE,
                AlexaAdapterManager.ACTION_STOP);

    }

    /**
     * update alexa status value during WUW interrupt end
     * onAudioSourceActionChange, notifyAudioBufferSharedMemory(for buffer reading)
     */
    private void handleAlexaStatusValueWuwInterruptEnd() {
        if (mAlexaAudioModeManager.isIsWuWEnabled() && mAlexaAlexaAppManager.isIsBufferReady()) {
            if (mAlexaStatus == AlexaStatus.IDLE) {
                setAlexaStatus(AlexaStatus.ALEXA_WUW, false);
                onAlexaSourceAction(AlexaAdapterManager.WUW,
                        AlexaAdapterManager.ACTION_RESUME);
            } else if (mAlexaStatus == AlexaStatus.IDLE_CAMERA) {
                setAlexaStatus(AlexaStatus.ALEXA_WUW_CAMERA, false);
            } else {
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_CAMERA_ALEXA_STATUS,
                        "handleAlexaStatusValueWuwInterruptEnd :mAlexaStatus=" + mAlexaStatus);
            }
        } else if (!mAlexaAlexaAppManager.isIsBufferReady()) {
            setAlexaStatus(AlexaStatus.INITIALIZING, true);
            mAlexaAlexaAppManager.notifyAudioBufferSharedMemory();
        } else {
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_MGR_CAMERA_ALEXA_STATUS,
                    "handleAlexaStatusValueWuwInterruptEnd :initial=" + mAlexaStatus);
        }
    }

    /**
     * Method to handle the vr preparation period.
     */
    private void handleSetAlexaVrAtPreparationPeriod() {
        mAlexaAudioSignalProcessManager.startSignalProcessing();
        setAlexaStatus(AlexaStatus.ALEXA_VR, false);
        onAlexaSourceAction(mAudioMicSource, AlexaAdapterManager.ACTION_START);
    }
}
