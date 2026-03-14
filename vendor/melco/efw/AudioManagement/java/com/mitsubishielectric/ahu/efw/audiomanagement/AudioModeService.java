/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.AUDIO_MODE_SERVICE;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.media.AudioAttributes;
import android.media.AudioDeviceCallback;
import android.media.AudioDeviceInfo;
import android.media.AudioFocusInfo;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.audiopolicy.AudioMix;
import android.media.audiopolicy.AudioMixingRule;
import android.media.audiopolicy.AudioPolicy;
import android.media.audiopolicy.AudioPolicy.AudioPolicyFocusListener;
import android.os.Bundle;
import android.os.Environment;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.support.annotation.IntDef;
import android.support.annotation.NonNull;
import android.support.annotation.VisibleForTesting;
import android.text.TextUtils;
import android.util.SparseArray;

import com.mitsubishielectric.ahu.efw.audiomanagement.internal.CallbackRateLimiter;
import com.mitsubishielectric.ahu.efw.audiomanagement.internal.PausableThreadPoolExecutor;
import com.mitsubishielectric.ahu.efw.audiomanagement.internal.QueuePoller;
import com.mitsubishielectric.ahu.efw.audiomanagement.internal.ResponseSynchronousQueue;
import com.mitsubishielectric.ahu.efw.audiomanagement.requests.AmpSurroundAvailableRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.requests.AudioFocusAbandonRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.requests.AudioModeStateRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.requests.AudioSettingChangeRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.requests.AudioSettingRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.requests.ChangeRingtoneMuteRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.requests.ChangeVolumeRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.requests.EntertainmentSourceChangeStartRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.requests.GenericRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.requests.IgnoringVolumeChangeRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.requests.InterruptStartRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.requests.InterruptStopRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.requests.LastAudioRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.requests.MuteStateRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.requests.TACancelRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.requests.TASourceChangeEndRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.requests.TASourceChangeStartRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.requests.VolumeRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AbstractCommand;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AmpSurroundAvailableNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AudioModeManagerControlNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AudioModeManagerControlResponse;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AudioModeStateGettingRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AudioModeStateNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AudioSettingControlRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AudioSettingGettingRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AudioSettingNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.CanMuteChangeNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.ConfirmationTonesPlayRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.ConfirmationTonesPlayResponse;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.EntertainmentAndInformationAlertsPlayRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.EntertainmentAndInformationAlertsPlayResponse;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.EqParameterResponse;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.LastAudioInformationNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.MuteStateChangeNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.MuteStateGettingRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.MuteStateGettingResponse;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.RingtoneMuteControlRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.RingtoneMuteStateChangeNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.SignalSourceChangeNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.SignalSourceStateGettingResponse;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VCpuCommands;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VolumeChangeIgnoringRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VolumeChangeIgnoringResponse;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VolumeChangeNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VolumeGettingResponse;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VrBlowerSettingRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VrBlowerSettingResponse;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

import java.io.IOException;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Implements Audio Management (Output)
 * Android PF Design 6.3.1 Output
 * On system boot VehiclePowerService starts AudioModeService as soon as CpuComService
 * has been started up. Further service has been registered with ExtendedServiceManager
 * and VehiclePowerService.
 */
public final class AudioModeService extends Service implements AmmService {

    /**
     * According to AOSP, in order to properly start and stop the output stream in AudioHal, AMM
     * should synchronize the statuses of AudioFocus requests from Android BT and source
     * AUDIOSOURCE_ID_ENT_BTA. To do this, save AFI to notify BT after state change.
     */
    private AudioFocusInfo mSavedAfi = null;

    /**
     * Lock to sync mSavedAfi changes
     */
    private final ReentrantLock mAfiChangeLock = new ReentrantLock(true);

    private IAudioModeServiceEndPointNotificationCallback mEndPointServiceNotificationCallback =
            null;

    private boolean mIsGen5FeaturesActive = false;

    /**
     * Action for intents that request to play beep sounds
     */
    private static final String ACTION_PLAY_BEEP =
            "com.mitsubishielectric.ahu.efw.audiomanagement.action.PLAY_BEEP";

    /**
     * Need for retrieve extended data from the intent. This is the name of the desired item.
     *
     * @see AudioModeServiceBroadcastReceiver#onReceive(android.content.Context,
     * android.content.Intent)
     */
    public static final String EXTRA_BEEP_TYPE = "beep_type_int";

    /**
     * Uses to determine that audio device uses socket for communication
     */
    private static final String EAVB_SOCKET_NAME = "skt_name=";

    /**
     * Object for LogDog logging
     */
    private DLog mDLog;

    /**
     * Patch to default system sounds
     */
    private static final String SOUND_EFFECTS_PATH = "/vendor/etc/media/audio/effects/";

    /** TODO should be replaced when will be ready: Lock.ogg -> SwipeEffect.mp3
     WirelessChargingStarted.ogg -> NFCInitiated.mp3
     KeypressInvalid.ogg - > Same as before in VCPU (*)
     */
    /**
     * Filenames to be played for appropriate pre-recorded confirmation tone request
     */
    private String[] mConfirmationToneIdentifiers =
            {"KeypressStandard.ogg", "Conf2.ogg", "KeypressReturn.ogg", "Lock.ogg",
                    "NFCInitiated.ogg"};

    /**
     * Filenames to be played for appropriate pre-recorded alert request
     */
    private String[] mAlertToneIdentifiers =
            {"NFCInitiated.ogg", "NFCInitiated.ogg",
                    "NFCInitiated.ogg", "NFCInitiated.ogg",
                    "NFCInitiated.ogg", "KeypressInvalid.ogg", "KeypressInvalid.ogg",
                    "KeypressInvalid.ogg", "KeypressInvalid.ogg"};

    /**
     * Patterns of routing.<p>
     * PF design 1.3, par. 6.3.1.4.2
     */
    @Retention(RetentionPolicy.SOURCE)
    @IntDef({PATTERN_ONE, PATTERN_TWO})
    public @interface PatternValue {
    }

    /**
     * The pattern for outputting all the 2ndPartyApp/3rdPartyApp/PrivilegedApp sounds to be the
     * Entertainment Route.
     */
    private static final int PATTERN_ONE = 1;

    /**
     * Pattern to decide output Route by Usage of AudioAttributes.
     */
    private static final int PATTERN_TWO = 2;

    /**
     * Maximum time to wait for a response from V-CPU
     */
    public static final int VCPU_TIMEOUT_SECONDS = 10;

    /**
     * Maximum time to wait for AudioSettingNotification from V-CPU
     */
    public static final int VCPU_TIMEOUT_FOR_AUDIO_SETTINGS = 1;

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({CONFIRMATION_PLAY_TONES_TYPE_CONF1, CONFIRMATION_PLAY_TONES_TYPE_CONF2,
            CONFIRMATION_PLAY_TONES_TYPE_CONF3, CONFIRMATION_PLAY_TONES_TYPE_CONF4,
            CONFIRMATION_PLAY_TONES_TYPE_CONF5})
    public @interface ConfirmationPlayTonesType {

    }

    /**
     * Confirmation tones type.
     * In BEEP1 case type = CONFIRMATION_PLAY_TONES_TYPE_CONF1
     * BEEP2 case type = CONFIRMATION_PLAY_TONES_TYPE_CONF3
     * BEEP3 case type = CONFIRMATION_PLAY_TONES_TYPE_CONF2
     *
     * @see AudioModeServiceBroadcastReceiver#onReceive(android.content.Context,
     * android.content.Intent)
     */
    public static final int CONFIRMATION_PLAY_TONES_TYPE_CONF1 = 0x00;
    public static final int CONFIRMATION_PLAY_TONES_TYPE_CONF2 = 0x01;
    public static final int CONFIRMATION_PLAY_TONES_TYPE_CONF3 = 0x02;
    public static final int CONFIRMATION_PLAY_TONES_TYPE_CONF4 = 0x03;
    public static final int CONFIRMATION_PLAY_TONES_TYPE_CONF5 = 0x04;

    private static final String MESSAGE_AMM_NOT_STARTED = "AMM not started";

    /**
     * According to CFTS019, chapter 7.1.6.1, Table. 7.1.6-1 System sound expansion of Android
     *
     * Start sound / Touch sound
     */
    private static final int BEEP1 = 1;

    /**
     * Stop sound / Normal end sound
     */
    private static final int BEEP2 = 2;

    /**
     * Invalid sound / Alarm sound
     */
    private static final int BEEP3 = 3;

    /**
     * Timeout for AudioSetting offer (milliseconds)
     */
    private static final int AUDIO_SETTING_OFFER_TIMEOUT = 100;

    /**
     * Timeout for VCPU responses offer (milliseconds)
     */
    private static final int VCPU_RESPONSE_OFFER_TIMEOUT = 50;

    /**
     * Local instance of CpuComManager
     */
    private CpuComManager mCpuComManager;

    /**
     * This lock is used for blocking Entertainment And InformationAlerts
     */
    private final ReentrantLock mEntertainmentAndInformationAlertsLock = new ReentrantLock();

    /**
     * This BroadcastReceiver is used for receive message from Extended Service Manager
     */
    private final BroadcastReceiver mExtSrvMgnBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent != null && intent.getExtras() != null
                    && intent.getExtras().getBinder(Const.ESM_SERVICE) != null) {
                registerToExtendedServiceManager(intent.getExtras().getBinder(Const.ESM_SERVICE));
            } else {
                mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_219F);
            }

        }
    };

    /**
     * This BroadcastReceiver is used for receive message about reboot of FW service
     */
    private final BroadcastReceiver mFwServiceRebootBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent != null && intent.getExtras() != null) {
                Bundle bundle = intent.getExtras();
                IBinder binder = bundle.getBinder(Const.CPU_COM_SERVICE);
                if (binder != null) {
                    CpuComManager.setBinder(binder);
                    subscribeToVCpuResponses();

                    mAudioModeConnector.updateConnectorAfterCpuComRestart();
                    mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_21A7);
                }
            } else {
                mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21A6);
            }
        }
    };

    /**
     * Object is used for synchronization registration of callbacks notifications
     * for Entertainment sources
     *
     * @see #registerAudioCallback(int, IAudioModeServiceEntertainmentCallback)
     */
    private final Object mAudioEntertainmentCallbackListLock = new Object();

    /**
     * List of notifications callbacks for Entertainment sources
     */
    private final SparseArray<RemoteCallbackList<IAudioModeServiceEntertainmentCallback>>
            mAudioEntertainmentCallbackList = new SparseArray<>();

    /**
     * Object is used for synchronization registration of callbacks notifications
     * for Information sources
     *
     * @see #registerAudioCallback(int, IAudioModeServiceInformationCallback)
     */
    private final Object mAudioInformationCallbackListLock = new Object();

    /**
     * List of notifications callbacks for Information sources
     */
    private final SparseArray<RemoteCallbackList<IAudioModeServiceInformationCallback>>
            mAudioInformationCallbackList = new SparseArray<>();

    /**
     * Object is used for synchronization registration of callbacks notifications
     * for Entertainment(TA) sources
     *
     * @see #registerAudioCallback(int, IAudioModeServiceTACallback)
     */
    private final Object mAudioTACallbackListLock = new Object();

    /**
     * List of notifications callbacks for Entertainment(TA) sources
     */
    private final SparseArray<RemoteCallbackList<IAudioModeServiceTACallback>>
            mAudioTACallbackList = new SparseArray<>();

    /**
     * Manages requests related to entertainment source change,
     * information source change and audio mode.
     *
     * @see AudioModeConnector
     */
    private final AudioModeConnector mAudioModeConnector = new AudioModeConnector();

    /**
     * Policy with mixed audio routing rules.
     */
    private AudioPolicy mAudioRoutingPolicy;

    /**
     * Audio Mode Service Broadcast Receiver
     */
    private final AudioModeServiceBroadcastReceiver mAudioModeServiceBroadcastReceiver =
            new AudioModeServiceBroadcastReceiver();

    /**
     * Listener for AudioFocus requests from 2ndPartyApp/3rdPartyApp/PrivilegedApp
     *
     * @see SystemFocusListener
     */
    private SystemFocusListener mSystemFocusListener = new SystemFocusListener();

    /**
     * Audio settings to read from V-CPU
     *
     * @see AudioModeManager.AudioSettings
     */
    private AudioModeManager.AudioSettings mAudioSettings;

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({AMM_STOPPED, AMM_STARTING, AMM_STARTED})
    @interface AmmState {
    }

    /**
     * AMM state: fully stopped
     */
    @VisibleForTesting
    static final int AMM_STOPPED = 0;

    /**
     * AMM is starting (until AMM control response is received from V-CPU)
     * All requests to AMM are enqueued
     */
    @VisibleForTesting
    static final int AMM_STARTING = 1;

    /**
     * AMM state: fully started
     */
    @VisibleForTesting
    static final int AMM_STARTED = 2;

    @AmmState
    private int mAudioModeManagerState = AMM_STOPPED;

    /**
     * Executor for direct requests to V-CPU (that can be run in parallel)
     */
    private final PausableThreadPoolExecutor mThreadPoolExecutor =
            PausableThreadPoolExecutor.newThreadPoolExecutor(5);

    /**
     * All requests to AudioModeConnector run on this executor
     */
    private final PausableThreadPoolExecutor mSingleThreadPoolExecutor =
            PausableThreadPoolExecutor.newThreadPoolExecutor(1);

    /**
     * A queue to store received AmpSurroundAvailableNotification from V-CPU
     */
    private final SynchronousQueue<AmpSurroundAvailableNotification>
            mAmpSurroundAvailableNotificationQueue = new SynchronousQueue<>(true);

    /**
     * A list of clients' listeners for AmpSurroundAvailableNotification
     */
    private final RemoteCallbackList<IAudioModeServiceIntegerCallback>
            mAmpSurroundAvailableNotificationListeners = new RemoteCallbackList<>();

    private final Object mSurroundAvailableBroadcastLock = new Object();

    /**
     * Is VR Blower Setting Enabled
     */
    private boolean mIsVrBlowerSettingEnabled;

    /**
     * True after V-CPU responded AUDIO_MODE_MANAGER_CONTROL_RESPONSE for
     * AUDIO_MODE_MANAGER_CONTROL_NOTIFICATION with AUDIO_MODE_MANAGER_START (cmd=958a, dat=01)
     * V-CPU does not respond to some commands while AMM is not started.
     */
    @Override
    public boolean isAudioModeManagerStarted() {
        return mAudioModeManagerState == AMM_STARTED;
    }

    @VisibleForTesting
    boolean isAudioModeManagerStopped() {
        return mAudioModeManagerState == AMM_STOPPED;
    }

    @VisibleForTesting
    synchronized void setAudioModeManagerState(@AmmState int state) {
        mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_219C, state);
        mAudioModeManagerState = state;

        switch (state) {
            case AMM_STOPPED:
            case AMM_STARTING:
            default:
                mThreadPoolExecutor.pause();
                mThreadPoolExecutor.clear();
                mSingleThreadPoolExecutor.pause();
                mSingleThreadPoolExecutor.clear();
                break;
            case AMM_STARTED:
                mThreadPoolExecutor.resume();
                mSingleThreadPoolExecutor.resume();
                break;
        }
    }

    /**
     * Classes with private fields should have a constructor
     */
    public AudioModeService() {
        //nothing to do here
    }

    /**
     * OnCreate implementation
     * Initialization of logdog instance {@link DLog}
     * Adds listener to Audio Mode Connector {@link AudioModeConnector}
     * Creates intentFilter for Extended Service Manager Broadcast Receiver
     * Registers Extended Service Manager Broadcast Receiver
     * {@link AudioModeService#mExtSrvMgnBroadcastReceiver}
     */
    @Override
    public void onCreate() {
        mDLog = DLog.getInstanceForAudModeSrv();
        mDLog.logOnCreate(AudioModeService.class.getSimpleName());
        mAudioModeConnector.addListener(mAudioModeConnectorCallback);

        IntentFilter intentFilter = new IntentFilter(Const.ESM_REBOOT_ACTION_INTENT);
        registerReceiver(mExtSrvMgnBroadcastReceiver, intentFilter, Const.ACCESS_MELCO_SERVICES,
                null);
        intentFilter = new IntentFilter(Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT);
        registerReceiver(mFwServiceRebootBroadcastReceiver, intentFilter,
                Const.ACCESS_MELCO_SERVICES, null);
    }

    /**
     * OnStartCommand implementation
     *
     * @param intent  Extended Service Manager intent
     * @param flags   Additional data about this start request.
     * @param startId A unique integer representing this specific request to start.
     * @return {@link Service#START_REDELIVER_INTENT}
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        mDLog.logOnStartCommand(AudioModeService.class.getSimpleName());

        if (intent != null && intent.getExtras() != null
                && intent.getExtras().getBinder(Const.ESM_SERVICE) != null) {
            // Add our IBinder instance to Extended Service Manager
            registerToExtendedServiceManager(intent.getExtras().getBinder(Const.ESM_SERVICE));
            onRegisteredToExtendedServiceManager();
        } else {
            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2007);

            ServiceConnection connection = new ServiceConnection() {
                public void onServiceConnected(ComponentName name, IBinder esmBinder) {
                    registerToExtendedServiceManager(esmBinder);
                    onRegisteredToExtendedServiceManager();
                }

                public void onServiceDisconnected(ComponentName name) {
                }
            };
            Intent esmIntent = new Intent();
            esmIntent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
            bindService(esmIntent, connection, BIND_AUTO_CREATE);
        }
        super.onStartCommand(intent, flags, startId);
        return START_STICKY;
    }

    /**
     * Continue startup after registration to Extended ServiceManager:
     * Connects to CpuComService {@link #connectToCpuComService()}
     * Connects to VehiclePowerService {@link #connectToVehiclePowerService()}
     * Connects to VehicleConfigService {@link #connectToVehicleConfigService()}
     * Sets Volume Change ignoring responses for {@link #mAudioModeConnector}
     * and starts this connector.
     */
    private void onRegisteredToExtendedServiceManager() {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2008);

        connectToCpuComService();

        mAudioModeConnector.startConnector();

        connectToVehicleConfigService();

        connectToVehiclePowerService();
    }

    /**
     * Connect to VehicleConfigService
     * Set binder for Reader VehicleConfigManager
     */
    private void connectToVehicleConfigService() {
        IBinder vehicleConfigBinder =
                ExtSrvManager.getInstance().getService(Const.VEHICLE_CONFIG_READER_SERVICE);

        if (vehicleConfigBinder == null) {
            mDLog.e(DLog.LOG_ID_AUDIOMODESERVICE_2209);
            return;
        }

        VehicleConfigManager.setReaderBinder(vehicleConfigBinder);
    }

    /**
     * Connect to CpuComService.
     * Gets CpuComManager Binder from ExtSrvManager, binds with local CpuComManager
     * and subscribes to V-cpu responses {@link #subscribeToVCpuResponses()}
     */
    private void connectToCpuComService() {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2009);
        IBinder cpuComService = ExtSrvManager.getInstance().getService(Const.CPU_COM_SERVICE);
        if (cpuComService == null) {
            mDLog.e(DLog.LOG_ID_AUDIOMODESERVICE_2010);
            return;
        }
        CpuComManager.setBinder(cpuComService);

        mCpuComManager = CpuComManager.getInstance();

        subscribeToVCpuResponses();
    }

    /**
     * Connect and subscribe to VehiclePowerService
     * Gets binder from vehiclePowerService and to binds with local VehiclePowerServiceManager
     * and subscribes to this service using {@link #mVehiclePowerServiceListener}
     */
    private void connectToVehiclePowerService() {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2011);
        IBinder vehiclePowerService = ExtSrvManager.getInstance().getService(
                Const.VEHICLE_POWER_SERVICE);
        if (vehiclePowerService == null) {
            mDLog.e(DLog.LOG_ID_AUDIOMODESERVICE_2012);
            return;
        }

        VehiclePowerServiceManager.setBinder(vehiclePowerService);

        try {
            VehiclePowerServiceManager.getInstance().subscribeFWService(
                    mVehiclePowerServiceListener, AudioModeService.class.getCanonicalName());
        } catch (RemoteException e) {
            mDLog.e(DLog.LOG_ID_AUDIOMODESERVICE_2013, e);
        }
    }

    /**
     * Check whether feature enabled
     *
     * @return true if the carline is HDCC, DT or RU false otherwise
     */
    private boolean vrBlowerSettingEnabled() {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_220E);
        if (mIsGen5FeaturesActive) return false;
        VCString vcString = new VCString();
        VehicleConfigManager vehicleConfigManager = VehicleConfigManager.getInstance();
        return (vehicleConfigManager != null)
                && (vehicleConfigManager.getString("VEHICLE_MODEL", vcString) == Error.ERR_SUCCESS)
                && (vcString.value.equals("DJ/D2") || vcString.value.equals("DT")
                || vcString.value.equals("RU"));
    }

    /**
     * Check whether Gen5 features enabled
     *
     * @return true if the carline is DT25 false otherwise
     */
    private boolean isGen5FeaturesActive() {
        final byte CAN_ARCHI_ATLHI = (byte) 0x02;

        VehicleConfigManager vehicleConfigManager = VehicleConfigManager.getInstance();
        if (vehicleConfigManager != null) {
            VCString vehicleModelVcString = new VCString();
            int status = vehicleConfigManager.getString("VEHICLE_MODEL",
                    vehicleModelVcString);

            if (status == Error.ERR_SUCCESS) {
                VCByte CANarch = new VCByte();
                status = vehicleConfigManager.getByte("CAN_ARCHI", CANarch);
                if (status == Error.ERR_SUCCESS) {
                    if (vehicleModelVcString.value.equals("DT")
                            && CANarch.value == CAN_ARCHI_ATLHI) {
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2211);
                    return false;
                }
            } else {
                mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2210);
                return false;
            }
        } else {
            mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2212);
            return false;
        }
    }

    /**
     * Coldboot processing
     */
    private void coldboot() {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2016);

        setupRoutingSettings();

        registerAudioDeviceCallback();

        if (themedSoundsEnabled()) {
            mConfirmationToneIdentifiers =
                    new String[]{"Conf_1_FiatLatam.wav", "Conf_2_FiatLatam.wav",
                            "Conf_3_FiatLatam.wav", "Lock.ogg",
                            "NFCInitiated.ogg"};
        }

        mIsGen5FeaturesActive = isGen5FeaturesActive();
        mAudioModeConnector.setGen5FeaturesState(mIsGen5FeaturesActive);

        // vrBlowerSettingEnabled() uses mIsGen5FeaturesActive, it must be set before the call
        mIsVrBlowerSettingEnabled = vrBlowerSettingEnabled();

        resume();

        if (isAudioModeManagerStopping.get()) {
            mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21ED);
            return;
        }

        /* send IgnoringVolumeChange to V-CPU */
        VolumeChangeIgnoringRequest request =
                new VolumeChangeIgnoringRequest(VolumeChangeIgnoringRequest.IGNORE_STATE_OFF,
                        VolumeChangeIgnoringRequest.VOLUME_GROUP_ENTERTAINMENT);
        request.sendCmd(mCpuComManager);

        requestRingtoneMuteStateChangeOff();
    }

    /**
     * Send empty commands to all queues to unblock possible waiting for a response and interrupt
     * current running requests early.
     */
    private void unblockResponseQueues() {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_219B);
        boolean offerFailed = false;

        offerFailed |= !mAudioSettingNotificationQueue.offer(new AudioSettingNotification());
        offerFailed |= !mVolumeGettingResponseQueue.offer(new VolumeGettingResponse());
        offerFailed |= !mAudioModeStateNotificationQueue.offer(new AudioModeStateNotification());
        offerFailed |= !mLastAudioInformationNotificationQueue.offer(
                new LastAudioInformationNotification());
        offerFailed |= !mMuteStateGettingResponseQueue.offer(new MuteStateGettingResponse());
        offerFailed |= !mVolumeChangeIgnoringResponseQueue.offer(
                new VolumeChangeIgnoringResponse());
        offerFailed |= !mSignalSourceStateGettingResponseQueue.offer(
                new SignalSourceStateGettingResponse());
        offerFailed |= !mEqParameterResponseQueue.offer(new EqParameterResponse());
        offerFailed |= !mConfirmationToneStateGettingResponseQueue.offer(
                new ConfirmationTonesPlayResponse());
        offerFailed |= !mAlarmGettingResponseQueue.offer(
                new EntertainmentAndInformationAlertsPlayResponse());

        if (offerFailed) {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_21E5);
        }
    }


    /**
     * If onAppStop has been requested during onAppStart/Restart/Resume then unblock all
     * Startup Queues
     */
    private void unblockStartupQueues(){
        mAudioModeManagerControlResponseQueue.offer(new AudioModeManagerControlResponse());
    }

    /**
     * Shutdown processing(the same for Suspend case)
     */
    private void shutdown() {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2017);
        mVehiclePowerServiceListenerExecutor.clear();
        isAudioModeManagerStopping.set(true);
        unblockStartupQueues();

        // Stop sound processing for all apps
        // and only then continue processing of Shutdown/Suspend event
        requestStopAll(() -> {
            setAudioModeManagerState(AMM_STOPPED);

            // unblock all queues that are possibly waiting for a response from V-CPU
            unblockResponseQueues();

            /* Stop EQTool thread if it's running */
            if (mEqToolConnector != null) {
                mEqToolConnector.stopEqToolThread();
            }

            try {
                /* unregister AudioModeServiceBroadcastReceiver */
                unregisterReceiver(mAudioModeServiceBroadcastReceiver);
            } catch (IllegalArgumentException e) {
                mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21B3, e);
            }

            // Send notification AudioModeManagerControlNotification to V-CPU
            AudioModeManagerControlNotification notification =
                    new AudioModeManagerControlNotification(
                            AudioModeManagerControlNotification.AUDIO_MODE_MANAGER_STOP);

            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2018);

            notification.sendCmd(mCpuComManager);

            /* Lock AudioFocus processing */
            AudioManager audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
            audioManager.setAudioFocusProcessingLocked(true);
            isAudioModeManagerStopping.set(false);

            // notify VPS that AMM have stopped
            try {
                VehiclePowerServiceManager.getInstance().stopCompleteEfw(
                        AudioModeService.class.getCanonicalName());
            } catch (RemoteException e) {
                mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2099, e);
            }
        });

    }

    /**
     * Restart processing same as coldboot
     */
    private void restart() {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2019);
        resume();
    }

    /**
     * Common part for Coldboot/Restart/Resume cases
     */
    private void resume() {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2020);
        /* initialize intent filter */
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ACTION_PLAY_BEEP);
        /* register AudioModeServiceBroadcastReceiver */
        registerReceiver(mAudioModeServiceBroadcastReceiver, intentFilter);

        lastAudioProcessing();

        if(isAudioModeManagerStopping.get()){
            mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21EC);
            return;
        }

        /* Start EQTool thread again */
        if (EQToolConnector.canRun()) {
            if (mEqToolConnector == null) {
                mEqToolConnector = new EQToolConnector(mEqParameterResponseQueue);
            }
            mEqToolConnector.startEqToolThread();
        }

        /* Synchronize VR blower status with V-CPU */
        if (mIsVrBlowerSettingEnabled) {
            sendVrBlowerSettingRequest(VrBlowerSettingRequest.STATUS_NOT_ACTIVE);
        }
    }

    /**
     * Last audio processing
     * <p>
     * Android PF Design 6.3.1.8.1 Sound control in Coldboot
     */
    private void lastAudioProcessing() {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2021);

        AudioModeManagerControlNotification notification =
                new AudioModeManagerControlNotification(
                        AudioModeManagerControlNotification.AUDIO_MODE_MANAGER_START);

        // wait for a response with timeout of 2 seconds and 5 retries
        AudioModeManagerControlResponse response;
        int retries = 5;
        final int AMMControlResponseTimeout = 2;
        try {
            do {
                if(isAudioModeManagerStopping.get()){
                    return;
                }
                retries--;
                notification.sendCmd(mCpuComManager);
                response = mAudioModeManagerControlResponseQueue.poll(
                        AMMControlResponseTimeout,
                        TimeUnit.SECONDS);
                if (response != null) {
                    break;
                }
            } while (retries > 0);
        } catch (InterruptedException e) {
            response = null;
            mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2022);
            // Restore interrupted state...
            Thread.currentThread().interrupt();
        }

        if(isAudioModeManagerStopping.get()){
            return;
        }

        if (response != null) {
            int audioMode = response.getAudioMode();
            int signalSourceStatus = response.getSignalSourceStatus();

            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2023, audioMode, signalSourceStatus);

            onSignalSourceStateChanged(signalSourceStatus);

            switch (audioMode) {
                case AudioModeManagerControlResponse.AUDIO_MODE_OFF:
                    AudioStateMachine.getInstance().requestAudioModeOff();
                    break;
                case AudioModeManagerControlResponse.AUDIO_MODE_ON:
                    AudioStateMachine.getInstance().requestAudioModeOn();
                    break;
                case AudioModeManagerControlResponse.AUDIO_MODE_ON_WITHOUT_ENTERTAINMENT:
                    AudioStateMachine.getInstance().requestAudioModeOnNotStartEntertainment();
                    break;
                default:
                    mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2024, audioMode);
                    break;
            }

            mAudioModeConnector.setLastAudioSourceId(response.getLastAudioInfo());
        } else {
            mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2025);
        }

        /* send AudioSettingGettingRequest to V-CPU */
        AudioSettingGettingRequest request = new AudioSettingGettingRequest();
        request.sendCmd(mCpuComManager);

        AudioSettingNotification audioSettingNotification = receiveAudioSettingNotification(
                VCPU_TIMEOUT_FOR_AUDIO_SETTINGS, TimeUnit.SECONDS);
        if (audioSettingNotification != null) {
            readAudioSettingsFromNotification(audioSettingNotification);
            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2047);
        }

        /* enable requests processing of all queued requests */
        setAudioModeManagerState(AMM_STARTED);

        /* unlock AudioFocus processing */
        AudioManager audioManager = (AudioManager) getSystemService(AUDIO_SERVICE);
        audioManager.setAudioFocusProcessingLocked(false);
    }

    private AudioSettingNotification receiveAudioSettingNotification(int timeout,
            TimeUnit timeUnit) {
        AudioSettingNotification notification;
        try {
            notification = mAudioSettingNotificationQueue.poll(timeout,
                    timeUnit);
        } catch (InterruptedException e) {
            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2046);
            notification = null;
            // Restore interrupted state...
            Thread.currentThread().interrupt();
        }

        return notification;
    }

    /**
     * onDestroy implementation
     * Destroys service, terminates logdog {@link AudioModeService#mDLog}
     * removes receiver {@link AudioModeService#mAudioModeServiceBroadcastReceiver}
     */
    @Override
    public void onDestroy() {
        mDLog.logOnDestroy(AudioModeService.class.getSimpleName());
        try {
            /* unregister AudioModeServiceBroadcastReceiver */
            unregisterReceiver(mAudioModeServiceBroadcastReceiver);
        } catch (IllegalArgumentException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21B4, e);
        }

        mDLog.terminate();
    }

    /**
     * onBind implementation
     * Disallow bind to Melco Services
     *
     * @param intent The Intent that was used to bind to this service
     * @return null
     */
    @Override
    public IBinder onBind(Intent intent) {
        /* Android PF Design 3.4.1 Disallow bind to Melco Services */
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2027);
        return null;
    }

    /**
     * Gets audio settings from V-CPU
     *
     * @return true - settings got successfully
     * false - otherwise
     */
    @Override
    public boolean requestAudioSettingFromVCPU() {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2196);
        /* send AudioSettingGettingRequest to V-CPU */
        AudioSettingGettingRequest request = new AudioSettingGettingRequest();
        request.sendCmd(mCpuComManager);

        /* wait for a response with timeout */
        AudioSettingNotification notification = receiveAudioSettingNotification(
                VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);

        if (isAudioModeManagerStarted() && notification != null) {
            readAudioSettingsFromNotification(notification);
            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2047);
            return true;
        }
        return false;
    }

    /**
     * Read params from notification and put them to mAudioSettings
     *
     * @param notification - notification to read from
     */
    private void readAudioSettingsFromNotification(@NonNull AudioSettingNotification notification) {
        mAudioSettings = new AudioModeManager.AudioSettings();
        if (notification.getFaderLevel() == AudioSettingNotification.FADE_LEVEL_NONE) {
            mAudioSettings.fadePresent = AudioModeManager.AUDIO_SETTING_VALUE_DISABLED;
            mAudioSettings.fade = 0;
        } else {
            mAudioSettings.fadePresent = AudioModeManager.AUDIO_SETTING_VALUE_ENABLED;
            mAudioSettings.fade = notification.getFaderLevel();
        }
        if (notification.getBalanceLevel() == AudioSettingNotification.BALANCE_LEVEL_NONE) {
            mAudioSettings.balancePresent = AudioModeManager.AUDIO_SETTING_VALUE_DISABLED;
            mAudioSettings.balance = 0;
        } else {
            mAudioSettings.balancePresent = AudioModeManager.AUDIO_SETTING_VALUE_ENABLED;
            mAudioSettings.balance = notification.getBalanceLevel();
        }
        if (notification.getBassLevel() == AudioSettingNotification.BASS_LEVEL_NONE) {
            mAudioSettings.equalizerBassPresent = AudioModeManager.AUDIO_SETTING_VALUE_DISABLED;
            mAudioSettings.equalizerBass = 0;
        } else {
            mAudioSettings.equalizerBassPresent = AudioModeManager.AUDIO_SETTING_VALUE_ENABLED;
            mAudioSettings.equalizerBass = notification.getBassLevel();
        }
        if (notification.getMidLevel() == AudioSettingNotification.MID_LEVEL_NONE) {
            mAudioSettings.equalizerMidPresent = AudioModeManager.AUDIO_SETTING_VALUE_DISABLED;
            mAudioSettings.equalizerMid = 0;
        } else {
            mAudioSettings.equalizerMidPresent = AudioModeManager.AUDIO_SETTING_VALUE_ENABLED;
            mAudioSettings.equalizerMid = notification.getMidLevel();
        }
        if (notification.getTrebleLevel() == AudioSettingNotification.TREBLE_LEVEL_NONE) {
            mAudioSettings.equalizerTreblePresent = AudioModeManager.AUDIO_SETTING_VALUE_DISABLED;
            mAudioSettings.equalizerTreble = 0;
        } else {
            mAudioSettings.equalizerTreblePresent = AudioModeManager.AUDIO_SETTING_VALUE_ENABLED;
            mAudioSettings.equalizerTreble = notification.getTrebleLevel();
        }
        if (notification.getSpeedControlVolume()
                == AudioSettingNotification.SPEED_CONTROL_VOLUME_NONE) {
            mAudioSettings.speedAdjustedVolumeLevelPresent
                    = AudioModeManager.AUDIO_SETTING_VALUE_DISABLED;
            mAudioSettings.speedAdjustedVolumeLevel = 0;
        } else {
            mAudioSettings.speedAdjustedVolumeLevelPresent
                    = AudioModeManager.AUDIO_SETTING_VALUE_ENABLED;
            mAudioSettings.speedAdjustedVolumeLevel = notification.getSpeedControlVolume();
        }
        if (notification.getSurroundSound() == AudioSettingNotification.SURROUND_SOUND_NONE) {
            mAudioSettings.surroundSoundPresent = AudioModeManager.AUDIO_SETTING_VALUE_DISABLED;
            mAudioSettings.surroundSoundEnabled = 0;
        } else {
            mAudioSettings.surroundSoundPresent = AudioModeManager.AUDIO_SETTING_VALUE_ENABLED;
            mAudioSettings.surroundSoundEnabled = notification.getSurroundSound();
        }
        if (notification.getLoudness() == AudioSettingNotification.LOUDNESS_NONE) {
            mAudioSettings.loudnessPresent = AudioModeManager.AUDIO_SETTING_VALUE_DISABLED;
            mAudioSettings.loudnessEnabled = 0;
        } else {
            mAudioSettings.loudnessPresent = AudioModeManager.AUDIO_SETTING_VALUE_ENABLED;
            mAudioSettings.loudnessEnabled = notification.getLoudness();
        }
        if (notification.getAuxVolumeOffset() == AudioSettingNotification.AUX_ABSENT) {
            mAudioSettings.auxVolumePresent = AudioModeManager.AUDIO_SETTING_VALUE_DISABLED;
            mAudioSettings.auxVolumeOffset = 0;
        } else {
            mAudioSettings.auxVolumePresent = AudioModeManager.AUDIO_SETTING_VALUE_ENABLED;
            mAudioSettings.auxVolumeOffset = notification.getAuxVolumeOffset();
        }
    }

    @Override
    public AudioModeManager.AudioSettings getAudioSettings() {
        return mAudioSettings;
    }

    /**
     * Is used to pass
     * {@link com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.MuteStateGettingResponse} object
     * received from V-CPU to requesting
     * thread
     */
    private final ResponseSynchronousQueue<MuteStateGettingResponse>
            mMuteStateGettingResponseQueue = new ResponseSynchronousQueue<>(true);

    /**
     * Is used to register audio mute state changes
     */
    private final RemoteCallbackList<IAudioModeServiceIntegerCallback> mOnMuteStateChangeListeners =
            new RemoteCallbackList<>();

    /**
     * Is used to pass LastAudioInformationNotification object received from V-CPU to requesting
     * thread
     */
    private final ResponseSynchronousQueue<LastAudioInformationNotification>
            mLastAudioInformationNotificationQueue = new ResponseSynchronousQueue<>(true);

    /**
     * Is used to pass VolumeGettingResponse object received from V-CPU to requesting
     * thread
     */
    private final ResponseSynchronousQueue<VolumeGettingResponse> mVolumeGettingResponseQueue =
            new ResponseSynchronousQueue<>(true);

    /**
     * Is used to register volume changes
     */
    private final RemoteCallbackList<IAudioModeServiceVolumeNotificationCallback>
            mOnVolumeChangeListeners = new RemoteCallbackList<>();

    /**
     * Is used to pass {@link AudioSettingNotification} object received from V-CPU to requesting
     * thread
     */
    private final ResponseSynchronousQueue<AudioSettingNotification>
            mAudioSettingNotificationQueue = new ResponseSynchronousQueue<>(true);

    /**
     * Is used to pass {@link VolumeChangeIgnoringResponse} object received from V-CPU to requesting
     * thread
     */
    private final ResponseSynchronousQueue<VolumeChangeIgnoringResponse>
            mVolumeChangeIgnoringResponseQueue = new ResponseSynchronousQueue<>(true);

    /**
     * Is used to pass AudioModeStateNotification object received from V-CPU to requesting thread
     */
    private final ResponseSynchronousQueue<AudioModeStateNotification>
            mAudioModeStateNotificationQueue = new ResponseSynchronousQueue<>(true);

    /**
     * Is used to pass EqParameterResponse object received from V-CPU to requesting thread
     */
    private final ResponseSynchronousQueue<EqParameterResponse> mEqParameterResponseQueue =
            new ResponseSynchronousQueue<>(true);

    /**
     * Is used to pass VrBlowerSettingResponse object received from V-CPU to requesting thread
     */
    private final ResponseSynchronousQueue<VrBlowerSettingResponse> mVrBlowerSettingResponseQueue =
            new ResponseSynchronousQueue<>(true);

    /**
     * Register AudioModeService in Extended Service Manager
     * AudioModeManager bind to AMService over ExtSrvManager
     *
     * @param esmBinder Extended Service Manager binder
     */
    private void registerToExtendedServiceManager(IBinder esmBinder) {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2028);
        ExtSrvManager.setBinder(esmBinder);
        ExtSrvManager.getInstance().addService(AUDIO_MODE_SERVICE, mBinder);
    }

    /**
     * Is used to pass AudioModeManagerControlResponse object received from V-CPU to requesting
     * thread
     */
    private final ResponseSynchronousQueue<AudioModeManagerControlResponse>
            mAudioModeManagerControlResponseQueue = new ResponseSynchronousQueue<>(true);

    /**
     * Is used to pass {@link SignalSourceStateGettingResponse} object received from V-CPU to
     * requesting thread
     */
    private final ResponseSynchronousQueue<SignalSourceStateGettingResponse>
            mSignalSourceStateGettingResponseQueue = new ResponseSynchronousQueue<>(true);

    private final ResponseSynchronousQueue<ConfirmationTonesPlayResponse>
            mConfirmationToneStateGettingResponseQueue = new ResponseSynchronousQueue<>(true);

    private final ResponseSynchronousQueue<EntertainmentAndInformationAlertsPlayResponse>
            mAlarmGettingResponseQueue = new ResponseSynchronousQueue<>(true);

    /**
     * Is used to register audio source state changes
     */
    private final RemoteCallbackList<IAudioModeServiceAudioSourceStateInfoCallback>
            mOnAudioSourceStateListeners = new RemoteCallbackList<>();

    /**
     * Is used to register ringtone mute state changes
     */
    private final RemoteCallbackList<IAudioModeServiceIntegerCallback>
            mOnRingtoneMuteStateListeners = new RemoteCallbackList<>();

    /**
     * Is used to register audio Signal Source changes
     */
    private final RemoteCallbackList<IAudioModeServiceIntegerCallback> mOnSignalSourceListeners =
            new RemoteCallbackList<>();

    /**
     * Is used to register audio Confirmation Tone changes
     */
    private final RemoteCallbackList<IAudioModeServiceIntegerCallback>
            mOnConfirmationToneListeners =
            new RemoteCallbackList<>();

    /**
     * Is used to register audio Entertainment/Infotainment alert changes
     */
    private final RemoteCallbackList<IAudioModeServiceIntegerCallback> mOnAlertListeners =
            new RemoteCallbackList<>();

    /**
     * Is used to register listeners of audio settings changes
     */
    private final RemoteCallbackList<IAudioModeServiceAudioSettingsCallback>
            mOnAudioSettingsChangedListeners = new RemoteCallbackList<>();

    static final int AUDIOSETTINGS_NOTIFY_DELAY = 2000;

    /**
     * Calls AudioSettings change listeners 2 seconds after the last change made
     */
    private final CallbackRateLimiter mOnAudioSettingsChangedCallbackRateLimiter =
            new CallbackRateLimiter(AUDIOSETTINGS_NOTIFY_DELAY,
                    this::notifyAudioSettingsChangedListeners);

    /**
     * Local instance of EQTool
     */
    private EQToolConnector mEqToolConnector;

    private final Object mUpdateRoutingLock = new Object();

    /**
     * Subscribe to all V-CPU responses we have to listen on
     */
    private void subscribeToVCpuResponses() {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2029);
        List<CpuCommand> cpuCommands = new ArrayList<>();
        /* Add all responses and notifications we need to listen to from V-CPU */
        cpuCommands.add(new LastAudioInformationNotification());
        cpuCommands.add(new VolumeChangeNotification());
        cpuCommands.add(new VolumeGettingResponse());
        cpuCommands.add(new AudioSettingNotification());
        cpuCommands.add(new MuteStateChangeNotification());
        cpuCommands.add(new MuteStateGettingResponse());
        cpuCommands.add(new AudioModeStateNotification());
        cpuCommands.add(new AudioModeManagerControlResponse());
        cpuCommands.add(new ConfirmationTonesPlayResponse());
        cpuCommands.add(new EntertainmentAndInformationAlertsPlayResponse());
        cpuCommands.add(new SignalSourceStateGettingResponse());
        cpuCommands.add(new SignalSourceChangeNotification());
        cpuCommands.add(new RingtoneMuteStateChangeNotification());
        cpuCommands.add(new VolumeChangeIgnoringResponse());
        cpuCommands.add(new EqParameterResponse());
        cpuCommands.add(new CanMuteChangeNotification());
        cpuCommands.add(new AmpSurroundAvailableNotification());
        cpuCommands.add(new VrBlowerSettingResponse());

        mCpuComManager.subscribeListCB(cpuCommands, mCpuComServiceListener);

        mCpuComManager.subscribeErrorCB(new ICpuComServiceErrorListener.Stub() {
            @Override
            public void onError(int i, CpuCommand cpuCommand) throws RemoteException {
                mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2030,
                        i, cpuCommand.data.length,
                        VCpuCommands.toHexString(cpuCommand));
            }
        });
    }

    /**
     * Register notifications callbacks for Entertainment sources
     *
     * @param audioSourceId Source ID
     * @param callback      Entertainment Callback
     * @see AudioSourceIdConstants
     */
    @Override
    public void registerAudioCallback(int audioSourceId,
            IAudioModeServiceEntertainmentCallback callback) {
        synchronized (mAudioEntertainmentCallbackListLock) {
            RemoteCallbackList<IAudioModeServiceEntertainmentCallback> callbackList;

            // check if callback already registered for particular audio sourceId
            callbackList = mAudioEntertainmentCallbackList.get(audioSourceId);
            if (callbackList != null) {
                /* If the callback was already registered (determined by checking to see if the
                   callback.asBinder() object is already in the list), then it will be left as-is */
                callbackList.register(callback);
            } else {
                callbackList = new RemoteCallbackList<>();
                callbackList.register(callback);
                mAudioEntertainmentCallbackList.put(audioSourceId, callbackList);
            }
        }
    }

    /**
     * Register notifications callbacks for Information sources
     *
     * @param audioSourceId Source ID
     * @param callback      Information Callback
     * @see AudioSourceIdConstants
     */
    @Override
    public void registerAudioCallback(int audioSourceId,
            IAudioModeServiceInformationCallback callback) {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2180, audioSourceId);
        synchronized (mAudioInformationCallbackListLock) {
            RemoteCallbackList<IAudioModeServiceInformationCallback> callbackList;

            // check if callback already registered for particular audio sourceId
            callbackList = mAudioInformationCallbackList.get(audioSourceId);
            if (callbackList != null) {
                /* If the callback was already registered (determined by checking to see if the
                   callback.asBinder() object is already in the list), then it will be left as-is */
                callbackList.register(callback);
            } else {
                callbackList = new RemoteCallbackList<>();
                callbackList.register(callback);
                mAudioInformationCallbackList.put(audioSourceId, callbackList);
            }
        }
    }

    @Override
    public boolean unregisterAudioCallback(int audioSourceId,
            IAudioModeServiceInformationCallback callback) {

        synchronized (mAudioInformationCallbackListLock) {
            boolean found = false;
            RemoteCallbackList<IAudioModeServiceInformationCallback> callbackList
                    = mAudioInformationCallbackList.get(audioSourceId);

            if (callbackList != null) {
                callbackList.unregister(callback);

                if (callbackList.getRegisteredCallbackCount() == 0) {
                    mAudioInformationCallbackList.remove(audioSourceId);
                }
                found = true;
            }

            return found;
        }
    }

    /**
     * Register notifications callbacks for Entertainment(TA) sources
     *
     * @param audioSourceId Source ID
     * @param callback      TA Callback
     * @see AudioSourceIdConstants
     */
    @Override
    public void registerAudioCallback(int audioSourceId, IAudioModeServiceTACallback callback) {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2181, audioSourceId);
        synchronized (mAudioTACallbackListLock) {
            RemoteCallbackList<IAudioModeServiceTACallback> callbackList;

            // check if callback already registered for particular audio sourceId
            callbackList = mAudioTACallbackList.get(audioSourceId);
            if (callbackList != null) {
                /* If the callback was already registered (determined by checking to see if the
                   callback.asBinder() object is already in the list), then it will be left as-is */
                callbackList.register(callback);
            } else {
                callbackList = new RemoteCallbackList<>();
                callbackList.register(callback);
                mAudioTACallbackList.put(audioSourceId, callbackList);
            }
        }
    }

    @Override
    public boolean unregisterAudioCallback(int audioSourceId,
            IAudioModeServiceTACallback callback) {

        synchronized (mAudioTACallbackListLock) {
            boolean found = false;
            RemoteCallbackList<IAudioModeServiceTACallback> callbackList
                    = mAudioTACallbackList.get(audioSourceId);

            if (callbackList != null) {
                callbackList.unregister(callback);

                if (callbackList.getRegisteredCallbackCount() == 0) {
                    mAudioTACallbackList.remove(audioSourceId);
                }
                found = true;
            }

            return found;
        }
    }

    /**
     * Audio Mode Connector Callback listener
     *
     * @see AudioModeService#onCreate()
     * @see AudioModeConnector.IAudioStatus
     */
    private AudioModeConnector.IAudioStatus mAudioModeConnectorCallback =
            new AudioModeConnector.IAudioStatus() {

                /**
                 * doAction implementation for {@link AudioModeConnector.IAudioStatus}
                 *
                 * @param action        {@link AudioModeManager.Action}
                 * @param audioSourceId source ID {@link AudioSourceIdConstants}
                 * @param sessionId     Audio Session Id {@link RequestObject#mSessionId }
                 * @param reasonInfo    {@link AudioModeManager.ReasonInfo}
                 * @param parameter     parameter to pass to action callback
                 *                      {@link RequestObject#mParameter}
                 */
                @Override
                public void doAction(@AudioModeManager.Action int action, int audioSourceId,
                        String sessionId, AudioModeManager.ReasonInfo reasonInfo,
                        Object parameter) {
                    mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2032,
                            action, audioSourceId, reasonInfo.reason, sessionId);

                    switch (audioSourceId) {
                        case AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL:
                            /* nothing to do here */
                            break;
                        case AudioSourceIdConstants.AUDIO_SOURCE_CONFIRMATION:
                            if (action == AudioModeManager.ACTION_START) {
                                playConfirmationTone((Integer) parameter);
                            } else if (action == AudioModeManager.ACTION_STOP) {
                                stopConfirmationToneMediaPlayer();
                            } else {
                                /* do nothing */
                            }
                            break;
                        case AudioSourceIdConstants.AUDIO_SOURCE_ALERT:
                            if (action == AudioModeManager.ACTION_START) {
                                playAlert((Integer) parameter, sessionId);
                            } else if (action == AudioModeManager.ACTION_STOP) {
                                stopAlertMediaPlayer(sessionId);
                            } else {
                                /* do nothing */
                            }
                            break;
                        case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_3RD_ENT_GAIN:
                        case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_ENT_TRANSIENT:
                        case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_ENT_MAYDUCK:
                        case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_GAIN:
                        case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_TRANSIENT:
                        case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_MAYDUCK:
                        case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_GAIN:
                        case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_TRANSIENT:
                        case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_MAYDUCK:
                            do3rdPartyAppAction(audioSourceId, action, (AudioFocusInfo) parameter);
                            break;
                        default:

                            if (null != mAudioEntertainmentCallbackList.get(audioSourceId)) {
                                sendCallbackForEntertainmentSource(action, audioSourceId, sessionId,
                                        reasonInfo);
                            } else if (null != mAudioInformationCallbackList.get(audioSourceId)) {
                                sendCallbackForInformationSource(action, audioSourceId, sessionId,
                                        reasonInfo);
                            } else if (null != mAudioTACallbackList.get(audioSourceId)) {
                                sendCallbackForTASource(action, audioSourceId, sessionId,
                                        reasonInfo);
                            } else {
                                mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2185, audioSourceId);
                            }
                            break;
                    }
                }

                /**
                 * Notifies all listeners about source state change
                 * implementation for {@link AudioModeConnector.IAudioStatus}
                 */
                @Override
                public void notifyAudioSourceStateListeners(
                        List<AudioModeManager.AudioSourceStateInfo> audioSourceStateInfo) {
                    mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2034);

                    if (!audioSourceStateInfo.isEmpty()) {
                        synchronized (mOnAudioSourceStateListeners) {
                            int callbacksAmount = mOnAudioSourceStateListeners.beginBroadcast();
                            for (int index = 0; index < callbacksAmount; index++) {
                                try {
                                    mOnAudioSourceStateListeners.getBroadcastItem(index).onSuccess(
                                            audioSourceStateInfo);
                                } catch (RemoteException e) {
                                    mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2035, e);
                                }
                            }
                            mOnAudioSourceStateListeners.finishBroadcast();
                        }
                    }
                }

                @Override
                public boolean isAudioModeManagerStarted() {
                    return AudioModeService.this.isAudioModeManagerStarted();
                }

                @Override
                public List<AudioModeManager.AudioSourceStateInfo> getCurrentActiveSources() {
                    return getActiveSources();
                }

                @Override
                public void notifyEndPointService(int action) {
                    if (mEndPointServiceNotificationCallback != null) {
                        try {
                            mEndPointServiceNotificationCallback.dispatchNotification(
                                    action);
                        } catch (RemoteException e) {
                            mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21E6, e);
                        }
                    } else {
                        mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21E7);
                    }
                }
            };

    /**
     * Executor for processing of VCPU responses and notifications.
     * Due to Binder behavior, the response may be lost while processing another response.
     * Executor reduces execution latency, to avoid response loss.
     */
    private final PausableThreadPoolExecutor mOnReceiveCmdExecutor =
            PausableThreadPoolExecutor.newThreadPoolExecutor(1);

    private final PausableThreadPoolExecutor mAudioModeNotifyExecutor =
            PausableThreadPoolExecutor.newThreadPoolExecutor(1);
    private final PausableThreadPoolExecutor mMuteStateNotifyExecutor =
            PausableThreadPoolExecutor.newThreadPoolExecutor(1);
    private final PausableThreadPoolExecutor mVolumeChangeNotifyExecutor =
            PausableThreadPoolExecutor.newThreadPoolExecutor(1);
    private final PausableThreadPoolExecutor mSignalSourceChangeNotifyExecutor =
            PausableThreadPoolExecutor.newThreadPoolExecutor(1);
    private final PausableThreadPoolExecutor mRingtoneMuteStateNotifyExecutor =
            PausableThreadPoolExecutor.newThreadPoolExecutor(1);
    private final PausableThreadPoolExecutor mCanMuteChangeNotifyExecutor =
            PausableThreadPoolExecutor.newThreadPoolExecutor(1);

    /**
     * Process VCPU response and notification. Unblocked queues which waiting for
     * response or notify listeners. Invalid response is handled by ResponseSynchronousQueue
     * Invalid notification is handled here.
     *
     * @param command VCPU command
     */
    private void processVcpuResponse(CpuCommand command) {
        String errorDuringConstructMsg = "";
        boolean wasAddedToQueue = false;
        switch (command.subCmd) {
            case VCpuCommands.SUBCMD_AUDIO_MODE_STATE_NOTIFICATION:
                //handle notification request from APP
                AudioModeStateNotification audioModeStateNotification =
                        new AudioModeStateNotification(command);
                if (audioModeStateNotification.getSequenceNumber()
                        != AudioModeStateNotification.SEQUENCE_NUMBER_NOTIFICATION) {
                    try {
                        wasAddedToQueue = mAudioModeStateNotificationQueue.offer(
                                audioModeStateNotification,
                                VCPU_RESPONSE_OFFER_TIMEOUT, TimeUnit.MILLISECONDS);
                    } catch (InterruptedException e) {
                        mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_220F,
                                VCpuCommands.toHexString(command), e);
                        // Restore interrupted state...
                        Thread.currentThread().interrupt();
                    }
                } else {
                    if (audioModeStateNotification.isInvalidCommand()) {
                        errorDuringConstructMsg = audioModeStateNotification.getErrorMsg();
                        break;
                    }
                    mAudioModeNotifyExecutor.execute(
                            () -> notifyAudioModeState(audioModeStateNotification));
                }
                break;
            case VCpuCommands.SUBCMD_AUDIO_MUTE_STATE_NOTIFICATION:
                MuteStateChangeNotification muteStateChangeNotification =
                        new MuteStateChangeNotification(command);
                if (muteStateChangeNotification.isInvalidCommand()) {
                    errorDuringConstructMsg = muteStateChangeNotification.getErrorMsg();
                    break;
                }
                mMuteStateNotifyExecutor.execute(
                        () -> notifyMuteStateListeners(muteStateChangeNotification));
                break;
            case VCpuCommands.SUBCMD_AUDIO_MUTE_STATE_GETTING_RESPONSE:
                try {
                    wasAddedToQueue = mMuteStateGettingResponseQueue.offer(
                            new MuteStateGettingResponse(command),
                            VCPU_RESPONSE_OFFER_TIMEOUT, TimeUnit.MILLISECONDS);
                } catch (InterruptedException e) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_220F, VCpuCommands.toHexString(command),
                            e);
                    // Restore interrupted state...
                    Thread.currentThread().interrupt();
                }
                break;
            case VCpuCommands.SUBCMD_AUDIO_MODE_MANAGER_CONTROL_RESPONSE:
                try {
                    wasAddedToQueue = mAudioModeManagerControlResponseQueue.offer(
                            new AudioModeManagerControlResponse(command),
                            VCPU_RESPONSE_OFFER_TIMEOUT, TimeUnit.MILLISECONDS);
                } catch (InterruptedException e) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_220F, VCpuCommands.toHexString(command),
                            e);
                    // Restore interrupted state...
                    Thread.currentThread().interrupt();
                }
                break;
            case VCpuCommands.SUBCMD_AUDIO_LASTAUDIO_INFORMATION_NOTIFICATION:
                try {
                    wasAddedToQueue = mLastAudioInformationNotificationQueue.offer(
                            new LastAudioInformationNotification(command),
                            VCPU_RESPONSE_OFFER_TIMEOUT, TimeUnit.MILLISECONDS);
                } catch (InterruptedException e) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_220F, VCpuCommands.toHexString(command),
                            e);
                    // Restore interrupted state...
                    Thread.currentThread().interrupt();
                }
                break;
            case VCpuCommands.SUBCMD_AUDIO_VOLUME_CHANGE_IGNORING_RESPONSE:
                try {
                    wasAddedToQueue = mVolumeChangeIgnoringResponseQueue.offer(
                            new VolumeChangeIgnoringResponse(command),
                            VCPU_RESPONSE_OFFER_TIMEOUT, TimeUnit.MILLISECONDS);
                } catch (InterruptedException e) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_220F, VCpuCommands.toHexString(command),
                            e);
                    // Restore interrupted state...
                    Thread.currentThread().interrupt();
                }
                break;
            case VCpuCommands.SUBCMD_AUDIO_VOLUME_GETTING_RESPONSE:
                try {
                    wasAddedToQueue = mVolumeGettingResponseQueue.offer(
                            new VolumeGettingResponse(command),
                            VCPU_RESPONSE_OFFER_TIMEOUT, TimeUnit.MILLISECONDS);
                } catch (InterruptedException e) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_220F, VCpuCommands.toHexString(command),
                            e);
                    // Restore interrupted state...
                    Thread.currentThread().interrupt();
                }
                break;
            case VCpuCommands.SUBCMD_AUDIO_VOLUME_CHANGE_NOTIFICATION:
                VolumeChangeNotification volumeChangeNotification =
                        new VolumeChangeNotification(command);
                if (volumeChangeNotification.isInvalidCommand()) {
                    errorDuringConstructMsg = volumeChangeNotification.getErrorMsg();
                    break;
                }
                mVolumeChangeNotifyExecutor.execute(
                        () -> notifyVolumeChangeListeners(volumeChangeNotification));
                break;
            case VCpuCommands.SUBCMD_AUDIO_SIGNAL_SOURCE_STATE_GETTING_RESPONSE:
                try {
                    wasAddedToQueue = mSignalSourceStateGettingResponseQueue.offer(
                            new SignalSourceStateGettingResponse(command),
                            VCPU_RESPONSE_OFFER_TIMEOUT, TimeUnit.MILLISECONDS);
                } catch (InterruptedException e) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_220F, VCpuCommands.toHexString(command),
                            e);
                    // Restore interrupted state...
                    Thread.currentThread().interrupt();
                }
                break;
            case VCpuCommands.SUBCMD_AUDIO_SIGNAL_SOURCE_CHANGE_NOTIFICATION:
                SignalSourceChangeNotification signalSourceChangeNotification =
                        new SignalSourceChangeNotification(command);
                if (signalSourceChangeNotification.isInvalidCommand()) {
                    errorDuringConstructMsg =
                            signalSourceChangeNotification.getErrorMsg();
                    break;
                }
                mSignalSourceChangeNotifyExecutor.execute(
                        () -> onSignalSourceChangeNotification(signalSourceChangeNotification));
                break;
            case VCpuCommands.SUBCMD_AUDIO_CONFIRMATION_TONES_PLAY_RESPONSE:
                try {
                    wasAddedToQueue = mConfirmationToneStateGettingResponseQueue.offer(
                            new ConfirmationTonesPlayResponse(command),
                            VCPU_RESPONSE_OFFER_TIMEOUT, TimeUnit.MILLISECONDS);
                } catch (InterruptedException e) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_220F, VCpuCommands.toHexString(command),
                            e);
                    // Restore interrupted state...
                    Thread.currentThread().interrupt();
                }
                break;
            case VCpuCommands
                    .SUBCMD_AUDIO_ENTERTAINMENT_AND_INFORMATION_ALERTS_PLAY_RESPONSE:
                try {
                    wasAddedToQueue = mAlarmGettingResponseQueue.offer(
                            new EntertainmentAndInformationAlertsPlayResponse(command),
                            VCPU_RESPONSE_OFFER_TIMEOUT, TimeUnit.MILLISECONDS);
                } catch (InterruptedException e) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_220F, VCpuCommands.toHexString(command),
                            e);
                    // Restore interrupted state...
                    Thread.currentThread().interrupt();
                }
                break;
            case VCpuCommands.SUBCMD_AUDIO_SETTING_NOTIFICATION:
                try {
                    wasAddedToQueue = mAudioSettingNotificationQueue.offer(
                            new AudioSettingNotification(command), AUDIO_SETTING_OFFER_TIMEOUT,
                            TimeUnit.MILLISECONDS);
                } catch (InterruptedException e) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_220F, VCpuCommands.toHexString(command),
                            e);
                    // Restore interrupted state...
                    Thread.currentThread().interrupt();
                }
                break;
            case VCpuCommands.SUBCMD_AUDIO_RINGTONE_MUTE_STATE_CHANGE_NOTIFICATION:
                RingtoneMuteStateChangeNotification
                        ringtoneMuteStateChangeNotification =
                        new RingtoneMuteStateChangeNotification(command);
                if (ringtoneMuteStateChangeNotification.isInvalidCommand()) {
                    errorDuringConstructMsg =
                            ringtoneMuteStateChangeNotification.getErrorMsg();
                    break;
                }
                mRingtoneMuteStateNotifyExecutor.execute(
                        () -> notifyRingtoneMuteStateChangeListeners(
                                ringtoneMuteStateChangeNotification));
                break;
            case VCpuCommands.SUBCMD_AUDIO_EQ_PARAMETER_RESPONSE:
                try {
                    wasAddedToQueue = mEqParameterResponseQueue.offer(
                            new EqParameterResponse(command),
                            VCPU_RESPONSE_OFFER_TIMEOUT, TimeUnit.MILLISECONDS);
                } catch (InterruptedException e) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_220F, VCpuCommands.toHexString(command),
                            e);
                    // Restore interrupted state...
                    Thread.currentThread().interrupt();
                }
                break;
            case VCpuCommands.SUBCMD_AUDIO_CANMUTE_CHANGE_NOTIFICATION:
                CanMuteChangeNotification canMuteChangeNotification =
                        new CanMuteChangeNotification(
                                command);
                if (canMuteChangeNotification.isInvalidCommand()) {
                    errorDuringConstructMsg =
                            canMuteChangeNotification.getErrorMsg();
                    break;
                }
                mCanMuteChangeNotifyExecutor.execute(
                        () -> notifyCanMuteChangeListeners(canMuteChangeNotification));
                break;
            case VCpuCommands.SUBCMD_AUDIO_AMP_SURROUND_AVAILABLE_NOTIFICATION:
                notifyAmpSurroundAvailableStateListeners(
                        new AmpSurroundAvailableNotification(command));
                break;
            case VCpuCommands.SUBCMD_VFUNC_VR_BLOWER_SETTING_RESPONSE:
                try {
                    wasAddedToQueue = mVrBlowerSettingResponseQueue.offer(
                            new VrBlowerSettingResponse(command),
                            VCPU_RESPONSE_OFFER_TIMEOUT, TimeUnit.MILLISECONDS);
                } catch (InterruptedException e) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_220F, VCpuCommands.toHexString(command),
                            e);
                    // Restore interrupted state...
                    Thread.currentThread().interrupt();
                }
                break;
            default:
                mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2167,
                        VCpuCommands.toHexString(command));
                break;
        }

        if (errorDuringConstructMsg.isEmpty()) {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_21F1,
                    VCpuCommands.toHexString(command), wasAddedToQueue);
        } else {
            mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21F2,
                    VCpuCommands.toHexString(command), wasAddedToQueue, errorDuringConstructMsg);
        }
    }

    /**
     * Receives notifications for received V-CPU responses and notifications
     * Called on a background thread
     */
    private final ICpuComServiceListener mCpuComServiceListener =
            new ICpuComServiceListener.Stub() {

                /**
                 * onReceiveCmd implementation for CpuComManager
                 *
                 * @param command existing command, comes from V-CPU
                 */
                @Override
                public void onReceiveCmd(CpuCommand command) {
                    mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2036, VCpuCommands.toHexString(command));
                    if (command.cmd != VCpuCommands.CMD_AUDIO
                            && command.cmd != VCpuCommands.CMD_VFUNC) {
                        mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2167,
                                VCpuCommands.toHexString(command));
                        return;
                    }

                    mOnReceiveCmdExecutor.execute(() -> processVcpuResponse(command));
                }
            };

    /**
     * Update AudioFocus status for Android BT according to action for 2nd App BTA source If BTA
     * source has been stopped, then clear saved afi
     *
     * @param action Action for AUDIOSOURCE_ID_ENT_BTA
     */
    private void notifyBTAudioFocusWithBTAAction(@AudioModeManager.Action int action) {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_21F6, action);
        mAfiChangeLock.lock();
        try {
            if (mSavedAfi != null) {
                switch (action) {
                    case AudioModeManager.ACTION_START:
                    case AudioModeManager.ACTION_RESUME:
                        notifyAudioFocusChange(mSavedAfi, AudioManager.AUDIOFOCUS_GAIN);
                        break;
                    case AudioModeManager.ACTION_PAUSE:
                        notifyAudioFocusChange(mSavedAfi,
                                AudioManager.AUDIOFOCUS_LOSS_TRANSIENT);
                        break;
                    case AudioModeManager.ACTION_STOP:
                        notifyAudioFocusChange(mSavedAfi, AudioManager.AUDIOFOCUS_LOSS);
                        mSavedAfi = null;
                        break;
                    default:
                        break;
                }
            } else {
                mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_21F7);
            }
        } finally {
            mAfiChangeLock.unlock();
        }
    }

    /**
     * Clear mSavedAfi when Bluetooth requests Abandon
     *
     * @param afi new afi from Abandon request
     */
    private void clearBTASavedAfi(AudioFocusInfo afi) {
        mAfiChangeLock.lock();
        try {
            if (mSavedAfi != null) {
                if (afi.getClientUid() == mSavedAfi.getClientUid()) {
                    mSavedAfi = null;
                } else {
                    mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_21F4);
                }
            } else {
                mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_21F5);
            }
        } finally {
            mAfiChangeLock.unlock();
        }
    }

    /**
     * Set mSavedAfi after AudioFocus request from Bluetooth
     *
     * @param afi new BT afi
     */
    private void setSavedAfiForBTA(AudioFocusInfo afi) {
        mAfiChangeLock.lock();
        mSavedAfi = afi;
        mAfiChangeLock.unlock();
    }

    /**
     * IAudioModeService AIDL interface implementation
     */
    private final IAudioModeService.Stub mBinder = new IAudioModeService.Stub() {

        /**
         * Implementation of Last Audio Information Request
         * {@link AudioModeManager#requestLastAudio(AudioModeManager.Callback)}
         * <p>
         * Android PF Design 6.3.1.8.4.2 LastAudio sequence(1stPartyApp/AppService)
         *
         * @param callback Integer Callback
         */
        @Override
        public void requestLastAudio(IAudioModeServiceIntegerCallback callback) {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2037);

            if (isAudioModeManagerStopped()) {
                mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2199);
                try {
                    callback.onFailure(MESSAGE_AMM_NOT_STARTED);
                } catch (RemoteException e) {
                    /* remote end died, nothing to do */
                    mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_219A, e);
                }
            } else {
                mThreadPoolExecutor.execute(
                        new LastAudioRequest(callback, mCpuComManager,
                                mLastAudioInformationNotificationQueue, mDLog,
                                AudioModeService.this));
            }
        }

        /**
         * Implementation of Volume Change Request
         * {@link AudioModeManager#requestChangeVolume(int, int)}
         * <p>
         * Android PF Design 6.3.1.5 Volume control
         *
         * @param volumeGroup volume group for which sets volume level
         * @param volumeLevel volume level, range 0..38
         * @see AudioModeManager#VOLUME_GROUP_ENTERTAINMENT
         * @see AudioModeManager#VOLUME_GROUP_NAVIGATION
         * @see AudioModeManager#VOLUME_GROUP_PHONE
         * @see AudioModeManager#VOLUME_GROUP_VR
         * @see AudioModeManager#VOLUME_GROUP_RINGTONE
         */
        @Override
        public void requestChangeVolume(@AudioModeManager.VolumeGroup int volumeGroup,
                int volumeLevel) {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2040, volumeGroup, volumeLevel);

            if (isAudioModeManagerStopped()) {
                mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2199);
            } else {
                mThreadPoolExecutor.execute(
                        new ChangeVolumeRequest(volumeGroup, volumeLevel, mCpuComManager));
            }
        }

        /**
         * Implementation of Volume (for all Volume group) Request
         * {@link AudioModeManager#requestVolume(AudioModeManager.Callback)}
         * <p>
         * Android PF Design 6.3.1.5 Volume control
         *
         * @param callback VolumeInfo Callback
         */
        @Override
        public void requestVolume(IAudioModeServiceVolumeInfoCallback callback) {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2041);

            if (isAudioModeManagerStopped()) {
                mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2199);
                try {
                    callback.onFailure(MESSAGE_AMM_NOT_STARTED);
                } catch (RemoteException e) {
                    /* remote end died, nothing to do */
                    mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_219A, e);
                }
            } else {
                mThreadPoolExecutor.execute(
                        new VolumeRequest(callback, mCpuComManager, mVolumeGettingResponseQueue,
                                mDLog, AudioModeService.this));
            }
        }

        /**
         * Implementation of registration callback to VolumeChangeListeners
         * {@link AudioModeManager#registerOnVolumeChangeListenerCallback()}
         *
         * @param callback VolumeNotification Callback
         * @see AudioModeService#mOnVolumeChangeListeners
         */
        @Override
        public void registerOnVolumeChangeListenerCallback(
                IAudioModeServiceVolumeNotificationCallback callback) {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2044);
            synchronized (mOnVolumeChangeListeners) {
                mOnVolumeChangeListeners.register(callback);
            }
        }

        /**
         * Implementation of removing callback from VolumeChangeListeners
         * {@link AudioModeManager#unregisterOnVolumeChangeListener}
         *
         * @param callback VolumeNotification Callback
         * @see AudioModeService#mOnVolumeChangeListeners
         */
        @Override
        public void unregisterOnVolumeChangeListenerCallback(
                IAudioModeServiceVolumeNotificationCallback callback) {
            synchronized (mOnVolumeChangeListeners) {
                mOnVolumeChangeListeners.unregister(callback);
            }
        }

        /**
         * Implementation of Audio Settings Request
         * {@link AudioModeManager#requestAudioSetting(AudioModeManager.Callback)}
         * <p>
         * Android PF Design 6.3.1.7  Audio settings
         *
         * @param callback AudioSettings Callback
         */
        @Override
        public void requestAudioSetting(IAudioModeServiceAudioSettingsCallback callback) {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2045);
            try {
                if (isAudioModeManagerStopped()) {
                    mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2199);
                    callback.onFailure(MESSAGE_AMM_NOT_STARTED);
                } else if (mAudioSettings != null) {
                    callback.onSuccess(mAudioSettings);
                } else {
                    mThreadPoolExecutor.execute(
                            new AudioSettingRequest(callback, AudioModeService.this, mDLog));
                }
            } catch (RemoteException e) {
                mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2049, e);
            }
        }

        /**
         * Implementation of Play Confirmation Tone request
         * {@link AudioModeManager#playConfirmationTone(int)}
         *
         * @param type Confirmation Play Tones Type
         * @see AudioModeService#CONFIRMATION_PLAY_TONES_TYPE_CONF1
         * @see AudioModeService#CONFIRMATION_PLAY_TONES_TYPE_CONF2
         * @see AudioModeService#CONFIRMATION_PLAY_TONES_TYPE_CONF3
         * @see AudioModeService#CONFIRMATION_PLAY_TONES_TYPE_CONF4
         * @see AudioModeService#CONFIRMATION_PLAY_TONES_TYPE_CONF5
         * @see AudioModeService#requestConfTonePlayStart(int)
         */
        @Override
        public void requestConfirmationPlayTone(@ConfirmationPlayTonesType int type) {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2050, type);

            if (isAudioModeManagerStopped()) {
                mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2199);
                return;
            }

            requestConfTonePlayStart(type);
        }

        /**
         * Implementation of Audio Setting Change request
         * {@link AudioModeManager#requestChangeAudioSetting(int, int,
         * AudioModeManager.Callback)}
         * Requests Audio setting using {@link AudioModeService#requestAudioSettingFromVCPU()}
         * (sets {@link AudioModeService#mAudioSettings} for checking setting and for using
         * as a buffer) further sends {@link AudioSettingControlRequest} with passed setting and
         * waits notification from V-CPU. Extracts Notification from
         * {@link AudioModeService#mAudioSettingNotificationQueue}. In case of success
         * sends onSuccess() to AudioModeManager and updates {@link
         * AudioModeService#mAudioSettings}
         * <p>
         * Android PF Design 6.3.1.7  Audio settings
         *
         * @param setting  AudioSetting of sound quality for 1stPartyApp/AppService
         * @param value    value of AudioSetting
         * @param callback completion callback that indicates changing of AudioSetting
         * @see AudioModeManager#AUDIO_SETTING_FADE
         * @see AudioModeManager#AUDIO_SETTING_BALANCE
         * @see AudioModeManager#AUDIO_SETTING_EQ_BASS
         * @see AudioModeManager#AUDIO_SETTING_EQ_MID
         * @see AudioModeManager#AUDIO_SETTING_EQ_TREBLE
         * @see AudioModeManager#AUDIO_SETTING_SPEED_ADJ_VOLUME
         * @see AudioModeManager#AUDIO_SETTING_SURROUND_SOUND_ENABLED
         * @see AudioModeManager#AUDIO_SETTING_LOUDNESS_ENABLED
         * @see AudioModeManager#AUDIO_SETTING_AUX_VOL_OFFSET
         */
        @Override
        public void requestChangeAudioSetting(int setting, int value,
                IAudioModeServiceCallback callback) {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2052, setting, value);

            try {
                if (isAudioModeManagerStopped()) {
                    mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2199);
                    callback.onFailure(MESSAGE_AMM_NOT_STARTED);
                    return;
                }
            } catch (RemoteException e) {
                mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2054, e);
                return;
            }

            mThreadPoolExecutor.execute(new AudioSettingChangeRequest(setting, value, callback,
                    AudioModeService.this, mDLog, mCpuComManager, mAudioSettingNotificationQueue));
            mOnAudioSettingsChangedCallbackRateLimiter.call();
        }

        /**
         * Implementation of AudioModeState Request
         * {@link AudioModeManager#requestAudioModeState(AudioModeManager.Callback)}
         * Creates {@link AudioModeStateGettingRequest} using
         * {@link AudioModeConnector#getSequenceNumber()} and sends to V-CPU
         * {@link AbstractCommand#sendCmd(CpuComManager)}. Waits for a notification and extracts
         * from {@link AudioModeService#mAudioModeStateNotificationQueue}. Returns
         * {@link AudioModeStateNotification#getAudioMode()} into AudioModeManager.
         * <p>
         * Android PF Design 6.3.1.3.9 Audio mode
         *
         * @param callback Integer Callback
         */
        @Override
        public void requestAudioModeState(final IAudioModeServiceIntegerCallback callback) {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2063);

            if (isAudioModeManagerStopped()) {
                mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2199);
                try {
                    callback.onFailure(MESSAGE_AMM_NOT_STARTED);
                } catch (RemoteException e) {
                    /* remote end died, nothing to do */
                    mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_219A, e);
                }
            } else {
                mThreadPoolExecutor.execute(
                        new AudioModeStateRequest(callback, mAudioModeConnector,
                                AudioModeService.this, mCpuComManager,
                                mAudioModeStateNotificationQueue, mDLog));
            }
        }

        /**
         * Implementation of EntertainmentSourceChangeStart Request
         * {@link AudioModeManager#requestSourceChangeStart(int,
         * AudioModeManager.OnEntertainmentActionListener)}
         * Synchronized by {@link AudioModeService#mEntertainmentSourceChangeLock} for
         * Source Change. Uses {@link AudioStateMachine} instance for finds an object with
         * corresponding parameters {@link AudioStateMachine#findBySourceId(int, String)}.
         * If {@link RequestObject} is null requestObject is formed using passed parameter:
         * - generates sequence number for current session{@link
         * AudioModeConnector#getSequenceNumber()}
         * - registers notifications callbacks for Entertainment sources
         * {@link AudioModeService#registerAudioCallback(int,
         * IAudioModeServiceEntertainmentCallback) }
         * - creates {@link RequestObject#RequestObject(int, int, String)} with
         * passed parameters and sets request type
         * {@link RequestObject#REQUEST_TYPE_SOURCE_CHANGE_START}
         * - sends requestObject to AudioStateMachine
         * {@link AudioModeConnector#runCmd(RequestObject)}
         * if the request object was listed do nothing
         * <p>
         * Android PF Design 6.3.1.3.2.1 Basic sequence(Source change of the entertainment source)
         *
         * @param audioSourceId source ID
         * @param callback      Entertainment Callback
         * @param clientId      {@link RequestObject#mSessionId}
         * @see AudioSourceIdConstants
         */
        @Override
        public void requestEntertainmentSourceChangeStart(int audioSourceId,
                IAudioModeServiceEntertainmentCallback callback, String clientId) {

            if (isAudioModeManagerStopped()) {
                mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2199);
            } else {
                mSingleThreadPoolExecutor.execute(
                        new EntertainmentSourceChangeStartRequest(audioSourceId, callback, clientId,
                                mDLog, AudioStateMachine.getInstance(),
                                AudioModeService.this,
                                RequestObject.REQUEST_TYPE_SOURCE_CHANGE_START));
            }
        }

        /**
         * Implementation of TASourceChangeStart Request
         * {@link AudioModeManager#requestTAStart(int, AudioModeManager.OnTAActionListener)}
         * Synchronized by {@link AudioModeService#mTASourceChangeLock} for Source Change.
         * Uses {@link AudioStateMachine} instance for finds an object with
         * corresponding parameters {@link AudioStateMachine#findBySourceId(int,
         * java.lang.String)}. If {@link RequestObject} is null, requestObject is
         * formed using passed parameter:
         * - generates sequence number for current session
         * {@link AudioModeConnector#getSequenceNumber()}
         * - registers notifications callbacks for Entertainment sources
         * {@link AudioModeService#registerAudioCallback(int,
         * IAudioModeServiceEntertainmentCallback)}
         * - creates {@link RequestObject#RequestObject(int, int, java.lang.String)} with
         * passed parameters and sets request type
         * {@link RequestObject#REQUEST_TYPE_SOURCE_CHANGE_START}
         * - sends requestObject to AudioStateMachine
         * {@link AudioModeConnector#runCmd(RequestObject)}
         * if the request object was listed do nothing
         * <p>
         * Android PF Design 6.3.1.3.2.1 Basic sequence(Source change of the entertainment
         * source)
         *
         * @param audioSourceId source ID {@link AudioSourceIdConstants}
         * @param callback      TA Callback
         * @param clientId      {@link RequestObject#mSessionId}
         */
        @Override
        public void requestTASourceChangeStart(int audioSourceId,
                IAudioModeServiceTACallback callback,
                String clientId) {

            if (isAudioModeManagerStopped()) {
                mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2199);
            } else {
                mSingleThreadPoolExecutor.execute(
                        new TASourceChangeStartRequest(audioSourceId, callback, clientId, mDLog,
                                AudioModeService.this, AudioStateMachine.getInstance()));
            }
        }

        /**
         * Implementation of TASourceChangeEnd Request
         * {@link AudioModeManager#requestTAEnd(int, AudioModeManager.OnTAActionListener)}
         * Synchronized by {@link AudioModeService#mTASourceChangeLock} for Source Change
         * Uses {@link AudioStateMachine} instance for finds an object with corresponding
         * parameters {@link AudioStateMachine#findBySourceId(int, java.lang.String)}
         * If {@link RequestObject} is non-null:
         * - Gets callbackList from {@link AudioModeService#mAudioTACallbackList}
         * - Removes from the callbackList a callback
         * - Sets type {@link RequestObject#REQUEST_TYPE_SOURCE_CHANGE_END} for requestObject
         * - sends requestObject to AudioStateMachine
         * {@link AudioModeConnector#runCmd(RequestObject)}
         * <p>
         * Android PF Design 6.3.1.3.2.1 Basic sequence(Source change of the entertainment
         * source)
         *
         * @param audioSourceId source ID
         * @param callback      TA Callback
         * @param clientId      {@link RequestObject#mSessionId}
         * @see AudioSourceIdConstants
         */
        @Override
        public void requestTASourceChangeEnd(int audioSourceId,
                IAudioModeServiceTACallback callback,
                String clientId) {

            if (isAudioModeManagerStopped()) {
                mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2199);
            } else {
                mSingleThreadPoolExecutor.execute(
                        new TASourceChangeEndRequest(audioSourceId, callback, clientId, mDLog,
                                AudioModeService.this, AudioStateMachine.getInstance()));
            }
        }

        /**
         * Implementation of TACancel Request
         * {@link AudioModeManager#requestTACancel()}
         * Synchronized by {@link AudioModeService#mTASourceChangeLock}. Uses
         * {@link AudioStateMachine} instance for finds an object with corresponding
         * parameters {@link AudioStateMachine#findBySourceId(int, java.lang.String)}
         * If {@link RequestObject} is non-null:
         * - sets Request type {@link RequestObject#REQUEST_TYPE_TA_CANCEL }
         * - sends requestObject to AudioStateMachine
         * {@link AudioModeConnector#runCmd(RequestObject)}
         * <p>
         * Android PF Design 6.3.1.3.3.4 Basic sequence (TA cancel)
         */
        @Override
        public void requestTACancel() {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2194);

            if (isAudioModeManagerStopped()) {
                mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2199);
            } else {
                mSingleThreadPoolExecutor.execute(
                        new TACancelRequest(mDLog, AudioModeService.this,
                                AudioStateMachine.getInstance()));
            }
        }

        /**
         * Implementation of Interrupt Start
         * {@link AudioModeManager#startInterrupt(int,
         * AudioModeManager.OnInformationActionListener)}
         * Synchronized by {@link AudioModeService#mInterruptLock} for interruption.
         * Uses {@link AudioStateMachine} instance for finds an object with corresponding
         * parameters {@link AudioStateMachine#findBySourceId(int, java.lang.String)}
         * If {@link RequestObject} is null:
         * - generates sequence number for current session
         * {@link AudioModeConnector#getSequenceNumber()}
         * - registers callback {@link AudioModeService#registerAudioCallback(int,
         * IAudioModeServiceInformationCallback)}
         * - sets Request Type to {@link RequestObject#REQUEST_TYPE_INTERRUPT_START}
         * - sends requestObject to AudioStateMachine
         * {@link AudioModeConnector#runCmd(RequestObject)}
         * <p>
         * Android PF Design 6.3.1.3.3 Interrupt control of the information source
         *
         * @param audioSourceId source ID
         * @param callback      Information Callback
         * @param clientId      {@link RequestObject#mSessionId}
         * @see AudioSourceIdConstants
         */
        @Override
        public void startInterrupt(int audioSourceId, IAudioModeServiceInformationCallback callback,
                String clientId) {

            if (isAudioModeManagerStopped()) {
                mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2199);
            } else {
                if (shouldSendVrBlowerSettingRequest(audioSourceId)) {
                    sendVrBlowerSettingRequest(VrBlowerSettingRequest.STATUS_ACTIVE);
                }
                mSingleThreadPoolExecutor.execute(
                        new InterruptStartRequest(audioSourceId, callback, clientId, mDLog,
                                AudioModeService.this, AudioStateMachine.getInstance()));
            }
        }

        /**
         * Implementation of Interrupt Stop
         * {@link AudioModeManager#stopInterrupt(int, AudioModeManager.OnInformationActionListener)}
         * Synchronized by {@link AudioModeService#mInterruptLock} for interruption
         * Uses {@link AudioStateMachine} instance for finds an object with corresponding
         * parameters {@link AudioStateMachine#findBySourceId(int, java.lang.String)}
         * If {@link RequestObject} is non-null:
         * - Gets callbackList from {@link AudioModeService#mAudioInformationCallbackList}
         * - Removes from the callbackList a callback
         * - Sets type {@link RequestObject#REQUEST_TYPE_INTERRUPT_STOP} for requestObject
         * - sends requestObject to AudioStateMachine
         * {@link AudioModeConnector#runCmd(RequestObject)}
         * <p>
         * Android PF Design 6.3.1.3.3 Interrupt control of the information source
         *
         * @param audioSourceId source ID {@link AudioSourceIdConstants}
         * @param callback      Information Callback
         * @param clientId      {@link RequestObject#mSessionId}
         */
        @Override
        public void stopInterrupt(int audioSourceId, IAudioModeServiceInformationCallback callback,
                String clientId) {

            if (isAudioModeManagerStopped()) {
                mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2199);
            } else {
                if (shouldSendVrBlowerSettingRequest(audioSourceId)) {
                    sendVrBlowerSettingRequest(VrBlowerSettingRequest.STATUS_NOT_ACTIVE);
                }
                mSingleThreadPoolExecutor.execute(
                        new InterruptStopRequest(audioSourceId, callback, clientId, mDLog,
                                AudioModeService.this, AudioStateMachine.getInstance()));
            }
        }

        /**
         * Implementation for Interrupt cancel
         * {@link AudioModeManager#cancelInterrupt(int)}
         * Synchronized by {@link AudioModeService#mInterruptLock} for interruption
         * Generates sequence number using {@link AudioModeConnector#getSequenceNumber()}.
         * Creates {@link RequestObject} instance with generated sequence number and
         * {@link AudioSourceIdConstants#AUDIO_SOURCE_OFF}. Sets request type
         * {@link RequestObject#REQUEST_TYPE_INTERRUPT_CANCEL}, sets Audio Source type.
         * And sends to AudioStateMachine {@link AudioModeConnector#runCmd(RequestObject)}
         * <p>
         * Android PF Design 6.3.1.3.3 Interrupt control of the information source
         *
         * @param priorityType Audio Source Priority
         * @see AudioModeManager#PRIORITY_TYPE_ECALL
         * @see AudioModeManager#PRIORITY_TYPE_VR
         * @see AudioModeManager#PRIORITY_TYPE_HFP
         * @see AudioModeManager#PRIORITY_TYPE_NAV
         * @see AudioModeManager#PRIORITY_TYPE_APP_TTS
         * @see AudioModeManager#PRIORITY_TYPE_ENTERTAINMENT
         */
        @Override
        public void cancelInterrupt(@AudioModeManager.PriorityType int priorityType) {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2080, priorityType);

            if (isAudioModeManagerStopped()) {
                mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2199);
            } else {
                mSingleThreadPoolExecutor.execute(
                        new GenericRequest(AudioSourceIdConstants.AUDIO_SOURCE_OFF,
                                RequestObject.REQUEST_TYPE_INTERRUPT_CANCEL, mDLog, priorityType,
                                AudioModeService.this));
            }
        }

        /**
         * Implementation of Change Entertainment Mute Request
         * {@link AudioModeManager#requestChangeEntertainmentMute(int)}
         * Send request with passed mute state using
         * {@link AudioModeService#runRequest(int, int, Object)}
         * <p>
         * Android PF Design 6.3.1.5.5.2 Mute control from 1stPartyApp/AppService
         *
         * @param mute new mute state
         * @see AudioModeManager#MUTE_OFF
         * @see AudioModeManager#MUTE_ON
         * @see AudioModeManager#MUTE_TOGGLE
         */
        @Override
        public void requestChangeEntertainmentMute(@AudioModeManager.MuteState int mute) {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2082, mute);

            if (isAudioModeManagerStopped()) {
                mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2199);
            } else {
                mSingleThreadPoolExecutor.execute(
                        new GenericRequest(AudioSourceIdConstants.AUDIO_SOURCE_OFF,
                                RequestObject.REQUEST_ENTERTAINMENT_MUTE_CONTROL, mDLog, mute,
                                AudioModeService.this));
            }
        }

        /**
         * Implementation of Mute State Request
         * {@link AudioModeManager#requestEntertainmentMuteState(AudioModeManager.Callback)}
         * Creates {@link MuteStateGettingRequest} request and sends to V-CPU
         * {@link AbstractCommand#sendCmd(CpuComManager)}. Waits for
         * {@link MuteStateGettingResponse} notification and extracts it from
         * {@link AudioModeService#mMuteStateGettingResponseQueue}. Returns
         * {@link MuteStateGettingResponse#getMuteStateGettingStatus()} to AudioModeManager
         * <p>
         * Android PF Design 6.3.1.5.5.2 Mute control from 1stPartyApp/AppService
         *
         * @param callback Integer Callback
         */
        @Override
        public void requestMuteState(IAudioModeServiceIntegerCallback callback) {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2083);

            if (isAudioModeManagerStopped()) {
                mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2199);
                try {
                    callback.onFailure(MESSAGE_AMM_NOT_STARTED);
                } catch (RemoteException e) {
                    /* remote end died, nothing to do */
                    mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_219A, e);
                }
            } else {
                mThreadPoolExecutor.execute(new MuteStateRequest(callback, mCpuComManager,
                        mMuteStateGettingResponseQueue, mDLog, AudioModeService.this));
            }
        }

        /**
         * Implementation of OnEntertainmentMuteStateChangeCallback registration
         * {@link AudioModeManager#registerOnEntertainmentMuteStateChangeCallback()}
         * Registers callback to {@link AudioModeService#mOnMuteStateChangeListeners}
         *
         * @param callback Integer Callback
         */
        @Override
        public void registerOnEntertainmentMuteStateChangeCallback(
                IAudioModeServiceIntegerCallback callback) {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2086);
            synchronized (mOnMuteStateChangeListeners) {
                mOnMuteStateChangeListeners.register(callback);
            }
        }

        /**
         * Implementation of OnEntertainmentMuteStateChangeCallback removing
         * {@link AudioModeManager#unregisterOnEntertainmentMuteStateChangeListener(
         *AudioModeManager.OnEntertainmentMuteStateListener)}
         * Removes callback from {@link AudioModeService#mOnMuteStateChangeListeners}
         *
         * @param callback Integer Callback
         */
        @Override
        public void unregisterOnEntertainmentMuteStateChangeCallback(
                IAudioModeServiceIntegerCallback callback) {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2163);
            synchronized (mOnMuteStateChangeListeners) {
                mOnMuteStateChangeListeners.unregister(callback);
            }
        }

        /**
         * Implementation EntertainmentAndInformationAlertsPlay Request
         * {@link AudioModeManager#playAlert(int)}
         * Calls {@link AudioModeService#requestAlertPlayStart(int)}
         * <p>
         * CFTS019 7.1.6.2.3  Entertainment and Information Alerts (R1L Add)
         *
         * @param type type of Entertainment and Information Alerts
         * @see AudioModeManager#ALERT_TYPE_1
         * @see AudioModeManager#ALERT_TYPE_2
         * @see AudioModeManager#ALERT_TYPE_3
         * @see AudioModeManager#ALERT_TYPE_4
         * @see AudioModeManager#ALERT_TYPE_5
         * @see AudioModeManager#ALERT_TYPE_6
         * @see AudioModeManager#ALERT_TYPE_7
         * @see AudioModeManager#ALERT_TYPE_8
         * @see AudioModeManager#ALERT_TYPE_9
         */
        @Override
        public void requestEntertainmentAndInformationAlertsPlay(int type) {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2090, type);

            if (isAudioModeManagerStopped()) {
                mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2199);
                return;
            }

            requestAlertPlayStart(type);
        }

        /**
         * Implementation of ArbitrationTableCondition setting
         * {@link AudioModeManager#setArbitrationTableCondition(int, int, int)}
         * Sets arbitration table condition
         * {@link AudioStateMachine#setArbitrationTableCondition(int, int, int)}
         * <p>
         * Android PF Design 6.3.1.3.7.1 Arbitration table dynamic condition change
         *
         * @param currentType          current audio source type in Arbitration table
         * @param newType              new audio source type in Arbitration table
         * @param arbitrationCondition new condition for the given current and new type
         * @see AudioModeManager.ArbitrationType
         * @see AudioModeManager.ArbitrationType
         * @see AudioModeManager.ArbitrationCondition
         */
        @Override
        public void setArbitrationTableCondition(@AudioModeManager.ArbitrationType int currentType,
                @AudioModeManager.ArbitrationType int newType,
                @AudioModeManager.ArbitrationCondition int arbitrationCondition) {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2091,
                    currentType, newType, arbitrationCondition);
            AudioStateMachine.getInstance().setArbitrationTableCondition(currentType, newType,
                    arbitrationCondition);
        }

        /**
         * Implementation of Arbitration Table Condition getting
         * {@link AudioModeManager#getArbitrationTableCondition(int, int)}
         * <p>
         * Android PF Design 6.3.1.3.7.1 Arbitration table dynamic condition change
         * Gets Arbitration Table Condition
         * {@link AudioStateMachine#getArbitrationTableCondition(int, int)}
         *
         * @param currentType current audio source type in Arbitration table
         * @param newType     new audio source type in Arbitration table
         * @return arbitrationTableCondition
         * @see AudioModeManager.ArbitrationType
         * @see AudioModeManager.ArbitrationType
         * @see AudioModeManager.ArbitrationCondition
         */
        @Override
        public int getArbitrationTableCondition(@AudioModeManager.ArbitrationType int currentType,
                @AudioModeManager.ArbitrationType int newType) {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2092, currentType, newType);
            int arbitrationTableCondition =
                    AudioStateMachine.getInstance().getArbitrationTableCondition(currentType,
                            newType);
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2093, arbitrationTableCondition);
            return arbitrationTableCondition;
        }

        /**
         * Implementation of OnAudioSourceStateListenerCallback registration
         * {@link AudioModeManager#registerOnAudioSourceStateListenerCallback()}
         * Registers callback to {@link AudioModeService#mOnAudioSourceStateListeners}
         *
         * @param callback AudioSourceStateInfo Callback
         */
        @Override
        public void registerOnAudioSourceStateListenerCallback(
                IAudioModeServiceAudioSourceStateInfoCallback callback) {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2094);
            synchronized (mOnAudioSourceStateListeners) {
                mOnAudioSourceStateListeners.register(callback);
            }
        }

        /**
         * Implementation of OnAudioSourceStateListenerCallback removing
         * {@link AudioModeManager#unregisterOnAudioSourceStateListener(
         *AudioModeManager.OnAudioSourceStateListener)}
         * Removes callback from {@link AudioModeService#mOnAudioSourceStateListeners}
         *
         * @param callback AudioSourceStateInfo Callback
         */
        @Override
        public void unregisterOnAudioSourceStateListenerCallback(
                IAudioModeServiceAudioSourceStateInfoCallback callback) {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2174);
            synchronized (mOnAudioSourceStateListeners) {
                mOnAudioSourceStateListeners.unregister(callback);
            }
        }

        /**
         * Implementation of AudioSourceStateInfo getting
         * {@link AudioModeManager#getAudioSourceStateInfo()}
         * <p>
         * Android PF Design 6.3.1.3.8.2 Audio state change information getting
         *
         * @return all active sources {@link AudioModeService#getActiveSources()}
         */
        @Override
        public List<AudioModeManager.AudioSourceStateInfo> getAudioSourceStateInfo() {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2095);
            return getActiveSources();
        }

        /**
         * Implementation of Ignoring Volume Change Request
         * {@link AudioModeManager#requestIgnoringVolumeChange(int, int,
         * AudioModeManager.Callback)}
         * Creates {@link VolumeChangeIgnoringRequest} request with passed parameters
         * and sends to V-CPU {@link AbstractCommand#sendCmd(CpuComManager)}
         * Waits response from V-CPU and extracts it from
         * {@link AudioModeService#mVolumeChangeIgnoringResponseQueue}
         * Generates {@link AudioModeManager.ResultIgnoringVolumeChange} from response using
         * {@link VolumeChangeIgnoringResponse#getVolumeChangeIgnoringState()}
         * {@link VolumeChangeIgnoringResponse#getVolumeChangeVolumeGroup()}
         * and returns result to AudioModeManager
         * <p>
         * Android PF Design 6.3.1.5.5.1.5 Ignoring volume change control
         *
         * @param mute        ignore state
         * @param volumeGroup volume group for ignoring volume change control
         * @param callback    IgnoringVolumeChange Callback
         * @see AudioModeManager#IGNORE_STATE_OFF
         * @see AudioModeManager#IGNORE_STATE_ON
         * @see AudioModeManager#VOLUME_GROUP_ENTERTAINMENT
         * @see AudioModeManager#VOLUME_GROUP_NAVIGATION
         * @see AudioModeManager#VOLUME_GROUP_PHONE
         * @see AudioModeManager#VOLUME_GROUP_VR
         * @see AudioModeManager#VOLUME_GROUP_RINGTONE
         */
        @Override
        public void requestIgnoringVolumeChange(int mute, int volumeGroup,
                IAudioModeServiceIgnoringVolumeChangeCallback callback) {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2169);

            if (isAudioModeManagerStopped()) {
                mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2199);
                try {
                    callback.onFailure(MESSAGE_AMM_NOT_STARTED);
                } catch (RemoteException e) {
                    /* remote end died, nothing to do */
                    mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_219A, e);
                }
            } else {
                mSingleThreadPoolExecutor.execute(
                        new IgnoringVolumeChangeRequest(mute, volumeGroup, callback, mCpuComManager,
                                mDLog, mVolumeChangeIgnoringResponseQueue, AudioModeService.this));
            }
        }

        /**
         * Implementation of ChangeRingtoneMute Request
         * {@link AudioModeManager#requestChangeRingtoneMute(int)}
         * Creates {@link RingtoneMuteControlRequest} and send to V-CPU
         * {@link AbstractCommand#sendCmd(CpuComManager)}
         * <p>
         * Android PF Design 6.3.1.5.5.2.1 Ringtone mute control from 1stPartyApp/AppService
         *
         * @param ringtoneMuteState Ringtone Mute State
         * @see AudioModeManager#RINGTONE_MUTE_OFF
         * @see AudioModeManager#RINGTONE_MUTE_ON
         */
        @Override
        public void requestChangeRingtoneMute(
                @AudioModeManager.RingtoneMuteState int ringtoneMuteState) {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2164, ringtoneMuteState);

            if (isAudioModeManagerStopped()) {
                mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2199);
            } else {
                mThreadPoolExecutor.execute(
                        new ChangeRingtoneMuteRequest(ringtoneMuteState, mCpuComManager));
            }
        }

        /**
         * Implementation of OnRingtoneMuteStateListenerCallback registration
         * {@link AudioModeManager#registerOnRingtoneMuteStateListenerCallback()}
         * Register callback to {@link AudioModeService#mOnRingtoneMuteStateListeners}
         *
         * @param callback Integer Callback
         */
        @Override
        public void registerOnRingtoneMuteStateListenerCallback(
                IAudioModeServiceIntegerCallback callback) {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2175);
            synchronized (mOnRingtoneMuteStateListeners) {
                mOnRingtoneMuteStateListeners.register(callback);
            }
        }

        /**
         * Implementation of OnRingtoneMuteStateListenerCallback removing
         * {@link AudioModeManager#unregisterOnRingtoneMuteStateListener(
         *AudioModeManager.OnRingtoneMuteStateListener)}
         * Removes callback from {@link AudioModeService#mOnRingtoneMuteStateListeners}
         * <p>
         * Android PF Design 6.3.1.5.5.2.1 Ringtone mute control from 1stPartyApp/AppService
         *
         * @param callback Integer Callback
         */
        @Override
        public void unregisterOnRingtoneMuteStateListenerCallback(
                IAudioModeServiceIntegerCallback callback) {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2176);
            synchronized (mOnRingtoneMuteStateListeners) {
                mOnRingtoneMuteStateListeners.unregister(callback);
            }
        }

        /**
         * @param callback Integer Callback
         */
        @Override
        public void registerOnSignalSourceNotification(IAudioModeServiceIntegerCallback callback) {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_21A0);
            synchronized (mOnSignalSourceListeners) {
                mOnSignalSourceListeners.register(callback);
            }
        }

        /**
         * Implementation of removing callback from mOnSignalSourceListeners
         * {@link AudioModeManager#unregisterSignalSourceEventCallback(AudioModeManager.OnSignalSourceStateListener)}
         *
         * @param callback Callback
         * @see AudioModeService#mOnSignalSourceListeners
         */
        @Override
        public void unregisterOnSignalSourceNotification(
                IAudioModeServiceIntegerCallback callback) {
            synchronized (mOnSignalSourceListeners) {
                mOnSignalSourceListeners.unregister(callback);
            }
        }

        /**
         * @param callback Integer Callback
         */
        @Override
        public void registerOnConfirmationToneNotification(
                IAudioModeServiceIntegerCallback callback) {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_21A1);
            synchronized (mOnConfirmationToneListeners) {
                mOnConfirmationToneListeners.register(callback);
            }
        }

        /**
         * Implementation of removing callback from mOnConfirmationToneListeners
         * {@link AudioModeManager#unregisterConfirmationToneEventCallback(AudioModeManager.OnConfirmationToneStateListener)}
         *
         * @param callback Callback
         * @see AudioModeService#mOnConfirmationToneListeners
         */
        @Override
        public void unregisterOnConfirmationToneNotification(
                IAudioModeServiceIntegerCallback callback) {
            synchronized (mOnConfirmationToneListeners) {
                mOnConfirmationToneListeners.unregister(callback);
            }
        }

        /**
         * @param callback Integer Callback
         */
        @Override
        public void registerOnAlertNotification(IAudioModeServiceIntegerCallback callback) {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_21A2);
            synchronized (mOnAlertListeners) {
                mOnAlertListeners.register(callback);
            }
        }


        /**
         * Implementation of removing callback from mOnAlertListeners
         * {@link AudioModeManager#unregisterAlertEventCallback(AudioModeManager.OnAlertStateListener)}
         *
         * @param callback Callback
         * @see AudioModeService#mOnAlertListeners
         */
        @Override
        public void unregisterOnAlertNotification(
                IAudioModeServiceIntegerCallback callback) {
            synchronized (mOnAlertListeners) {
                mOnAlertListeners.unregister(callback);
            }
        }

        /**
         * Implementation of forcible source change
         * <p>
         * Android PF 6.3.1.3.10 Entertainment source change at Profile Change
         *
         * @param audioSourceId audio source ID
         * @param callback      Entertainment callback
         * @param clientId      SessionID {@link RequestObject#mSessionId}
         */
        @Override
        public void requestForceSourceChangeStart(int audioSourceId,
                IAudioModeServiceEntertainmentCallback callback, String clientId) {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_21AF, audioSourceId, clientId);
            if (isAudioModeManagerStopped()) {
                mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2199);
            } else {
                mSingleThreadPoolExecutor.execute(
                        new EntertainmentSourceChangeStartRequest(audioSourceId, callback, clientId,
                                mDLog, AudioStateMachine.getInstance(),
                                AudioModeService.this,
                                RequestObject.REQUEST_TYPE_FORCE_SOURCE_CHANGE_START));
            }
        }

        @Override
        public void registerOnAudioModeServiceEndPointNotificationCallback(
                IAudioModeServiceEndPointNotificationCallback callback) {
            mEndPointServiceNotificationCallback = callback;
            if (mIsGen5FeaturesActive && isAudioSourceActive(
                    AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL,
                    AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL)) {
                try {
                    mEndPointServiceNotificationCallback.dispatchNotification(
                            AudioModeManager.END_POINT_START);
                } catch (RemoteException e) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21E6, e);
                }
            }
        }

        @Override
        public void unregisterOnAudioModeServiceEndPointNotificationCallback(
                IAudioModeServiceEndPointNotificationCallback callback) {
            if (mEndPointServiceNotificationCallback != null &&
                    callback.asBinder().equals(mEndPointServiceNotificationCallback.asBinder())) {
                mEndPointServiceNotificationCallback = null;
            } else {
                mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21E8);
            }
        }

        /**
         * Implementation of surround sound availability request
         * 7.1.7-1 Audio Setting (SurroundMenusAvailable)
         *
         * @param callback Callback that is notified of V-CPU response
         */
        @Override
        public void requestSurroundSoundAvailable(IAudioModeServiceIntegerCallback callback) {
            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_21FA, callback);
            if (isAudioModeManagerStopped()) {
                mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2199);
            } else {
                mThreadPoolExecutor.execute(new AmpSurroundAvailableRequest(mCpuComManager,
                        mAmpSurroundAvailableNotificationQueue, mDLog, callback));
            }
        }

        /**
         * Implementation of surround sound listener registration
         * 7.1.7-1 Audio Setting (SurroundMenusAvailable)
         *
         * @param callback Client's listener
         */
        @Override
        public void registerOnSurroundSoundAvailableListener(
                IAudioModeServiceIntegerCallback callback) {
            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_21FB, callback);
            mAmpSurroundAvailableNotificationListeners.register(callback);
        }

        /**
         * Implementation of surround sound listener unregistration
         * 7.1.7-1 Audio Setting (SurroundMenusAvailable)
         *
         * @param callback Client's listener
         */
        @Override
        public void unregisterOnSurroundSoundAvailableListener(
                IAudioModeServiceIntegerCallback callback) {
            mAmpSurroundAvailableNotificationListeners.unregister(callback);
        }

        /**
         * Registers a callback listener of Audio Settings change
         * All listeners are called 2 seconds after the last audiosetting change is made
         *
         * @param callback IAudioModeServiceAudioSettingsCallback Callback
         */
        @Override
        public void registerOnAudioSettingsChangedListener(
                IAudioModeServiceAudioSettingsCallback callback) {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2204);
            synchronized (mOnAudioSettingsChangedListeners) {
                mOnAudioSettingsChangedListeners.register(callback);
            }
        }


        /**
         * Removes a callback listener of Audio Settings change
         *
         * @param callback Callback
         * @see AudioModeService#mOnAudioSettingsChangedListeners
         */
        @Override
        public void unregisterOnAudioSettingsChangedListener(
                IAudioModeServiceAudioSettingsCallback callback) {
            synchronized (mOnAudioSettingsChangedListeners) {
                mOnAudioSettingsChangedListeners.unregister(callback);
            }
        }

        /**
         * Uses to decide if E-call/R-call should be started
         *
         * @param result of notifyEndPointService operation
         */
        @Override
        public void setEndPointStreamChangeResult(int result) {
            mAudioModeConnector.setEndPointStreamChangeResult(result);
        }

        @Override
        public boolean isGen5FeaturesActive() {
            return mIsGen5FeaturesActive;
        }
    };

    /**
     * Check if audioSourceId is currently active
     *
     * @param audioSourceId which would be checked
     * @return true if at least one of audioSourceIds is active
     */
    private boolean isAudioSourceActive(int... audioSourceId) {
        return mAudioModeConnector.isAudioSourceActive(audioSourceId);
    }

    /**
     * Executor for blocking operations on listeners. During startup, the
     * VehiclePowerServiceListener may be blocked by waiting for a response, and a call to another
     * listener method will be queued (by Binder). But onAppStop needs to be started immediately.
     * This executor executes startup commands, and the background thread executes onAppStop.
     */
    private final PausableThreadPoolExecutor mVehiclePowerServiceListenerExecutor =
            PausableThreadPoolExecutor.newThreadPoolExecutor(1);

    /**
     * True during AMM stopping. Needed for stopping startup process.
     */
    private final AtomicBoolean isAudioModeManagerStopping = new AtomicBoolean(false);

    /**
     * Receives notifications from vehicle power service.
     * Called on a background thread. Executor performs startup commands
     * and background thread performs onAppStop
     */
    private final IVehiclePowerServiceListener mVehiclePowerServiceListener =
            new IVehiclePowerServiceListener.Stub() {
                @Override
                public void onAppStart() throws RemoteException {
                    mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2096);
                    if (!isAudioModeManagerStopping.get()) {
                        mVehiclePowerServiceListenerExecutor.execute(() -> {
                            coldboot();
                            try {
                                VehiclePowerServiceManager.getInstance().startComplete(
                                        AudioModeService.class.getCanonicalName());
                            } catch (RemoteException e) {
                                mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21EE, e);
                            }
                        });
                    } else {
                        mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21F3);
                    }
                }

                @Override
                public void onAppRestart() throws RemoteException {
                    mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2097);
                    if (!isAudioModeManagerStopping.get()) {
                        mVehiclePowerServiceListenerExecutor.execute(() -> {
                            setAudioModeManagerState(AMM_STARTING);
                            restart();
                            try {
                                VehiclePowerServiceManager.getInstance().restartCompleteEfw(
                                        AudioModeService.class.getCanonicalName());
                            } catch (RemoteException e) {
                                mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21F8, e);
                            }
                        });
                    } else {
                        mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21EA);
                    }
                }

                @Override
                public void onAppStop() throws RemoteException {
                    mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2098);
                    shutdown();
                }

                @Override
                public void onAppResume() throws RemoteException {
                    mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2100);
                    if (!isAudioModeManagerStopping.get()) {
                        mVehiclePowerServiceListenerExecutor.execute(() -> {
                            setAudioModeManagerState(AMM_STARTING);
                            resume();
                            try {
                                VehiclePowerServiceManager.getInstance().resumeCompleteEfw(
                                        AudioModeService.class.getCanonicalName());
                            } catch (RemoteException e) {
                                mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21F9, e);
                            }
                        });
                    } else {
                        mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21EB);
                    }
                }

            };

    /**
     * runRequest method for forming requestObject of runCmd method
     * {@link AudioModeConnector#runCmd(RequestObject)}
     *
     * @param audioSourceId source ID {@link AudioSourceIdConstants}
     * @param requestType   requestType {@link RequestObject#mRequestType}
     * @param parameter     parameter {@link RequestObject#mParameter}
     * @param clientId      SessionID {@link RequestObject#mSessionId}
     */
    @Override
    public void runRequest(int audioSourceId, int requestType, Object parameter, String clientId) {
        mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2103,
                audioSourceId, requestType, clientId);
        int sequenceNumber = mAudioModeConnector.getSequenceNumber();
        RequestObject requestObject;
        if (audioSourceId > 0) {
            requestObject = AudioStateMachine.getInstance().findBySourceId(audioSourceId, clientId);
        } else if (!TextUtils.isEmpty(clientId)) {
            requestObject = AudioStateMachine.getInstance().findByClientId(clientId);
        } else {
            requestObject = null;
        }
        if (requestObject == null) {
            requestObject = new RequestObject(sequenceNumber, audioSourceId, clientId);
        }
        requestObject.setRequestType(requestType);
        requestObject.setParameter(parameter);
        mAudioModeConnector.runCmd(requestObject);
    }

    /**
     * Request of Signal Source Active
     */
    private void requestSignalSourceActive() {
        mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2104);

        mSingleThreadPoolExecutor.execute(
                new GenericRequest(AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL,
                        RequestObject.REQUEST_TYPE_SIGNAL_SOURCE_ACTIVE, mDLog,
                        AudioModeService.this));
    }

    /**
     * Request of Signal Source Inactive
     */
    private void requestSignalSourceInactive() {
        mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2105);

        mSingleThreadPoolExecutor.execute(
                new GenericRequest(AudioSourceIdConstants.AUDIO_SOURCE_SIGNAL,
                        RequestObject.REQUEST_TYPE_SIGNAL_SOURCE_INACTIVE, mDLog,
                        AudioModeService.this));
    }

    private final Object mAlertLock = new Object();
    private final Object mConfirmationLock = new Object();

    /**
     * Receives notifications from MediaPlayer when Confirmation tone playback is finished
     */
    MediaPlayer.OnCompletionListener mConfToneOnCompletionListener =
            new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer mediaPlayer) {
                    mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_21D3);
                    synchronized (mConfirmationLock) {
                        if (mConfirmationTonePlayer != null) {
                            mConfirmationTonePlayer.release();
                            mConfirmationTonePlayer = null;
                            requestConfTonePlayStop();
                        }
                    }
                }
            };

    /**
     * MediaPlayer for confirmation tone playback
     * Declared as global variable, since sometimes Java GC can finalize the player before
     * the completion, which is not a desired behavior.
     */
    private MediaPlayer mConfirmationTonePlayer;

    /**
     * Start playback of Confirmation tone
     *
     * @param type Confirmation Play Tones Type
     * @see AudioModeManager.ConfirmationTones
     */
    private void startConfirmationToneMediaPlayer(@AudioModeManager.ConfirmationTones int type) {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_21D4);
        synchronized (mConfirmationLock) {
            mConfirmationTonePlayer = new MediaPlayer();
            String tag = "addr=" + AudioModeManager.NOTIFICATION_AND_ALERT;
            mConfirmationTonePlayer.setAudioAttributes(
                    new AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                            .addTag(tag)
                            .build()
            );
            try {
                String filePath = SOUND_EFFECTS_PATH
                        + mConfirmationToneIdentifiers[type];
                mConfirmationTonePlayer.setDataSource(filePath);
                mConfirmationTonePlayer.setOnCompletionListener(mConfToneOnCompletionListener);
                mConfirmationTonePlayer.prepare();
                mConfirmationTonePlayer.start();
            } catch (IOException e) {
                mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21D5, e);
                requestConfTonePlayStop();
            } catch (RuntimeException e) {
                mConfirmationTonePlayer = null;
                mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21FF, DLog.getErrorTypeFromException(e),
                        DLog.getErrorLineFromException(e), DLog.getErrorClassFromException(e),
                        DLog.getErrorPackageFromException(e));
                requestConfTonePlayStop();
            }
        }

    }

    private void stopConfirmationToneMediaPlayer() {
        boolean isNotify = false;
        synchronized (mConfirmationLock) {
            if (mConfirmationTonePlayer != null) {
                mConfirmationTonePlayer.stop();
                mConfirmationTonePlayer.release();
                mConfirmationTonePlayer = null;
                isNotify = true;
            }
            if (isNotify) {
                notifyConfirmationToneStatusListeners(AudioModeManager.SYSSOUND_DEACTIVE);
                mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21E2);
            }
        }
    }

    /**
     * Receives notifications from MediaPlayer when Alert playback is finished
     */
    MediaPlayer.OnCompletionListener mAlertOnCompletionListener =
            new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer mediaPlayer) {
                    mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_21D7);
                    synchronized (mAlertLock) {
                        if (mAlertPlayer != null) {
                            mAlertPlayer.release();
                            mAlertPlayer = null;
                            requestAlertPlayStop();
                        }
                    }
                }
            };

    /**
     * MediaPlayer for alert playback
     * Declared as global variable, since sometimes Java GC can finalize the player before
     * the completion, which is not a desired behavior.
     */
    private MediaPlayer mAlertPlayer;

    /**
     * Start playback of Alerts
     *
     * @param type type of Entertainment and Information Alerts
     * @see AudioModeManager.AlertType
     */
    private void startAlertMediaPlayer(@AudioModeManager.AlertType int type) {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_21D8);
        synchronized (mAlertLock) {
            mAlertPlayer = new MediaPlayer();
            String tag = "addr=" + AudioModeManager.NOTIFICATION_AND_ALERT;
            mAlertPlayer.setAudioAttributes(
                    new AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                            .addTag(tag)
                            .build()
            );
            try {
                String filePath = Environment.getRootDirectory() + SOUND_EFFECTS_PATH
                        + mAlertToneIdentifiers[type];
                mAlertPlayer.setDataSource(filePath);
                mAlertPlayer.prepare();
                mAlertPlayer.setOnCompletionListener(mAlertOnCompletionListener);
                mAlertPlayer.start();
            } catch (IOException e) {
                mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21D9, e);
                requestAlertPlayStop();
            } catch (RuntimeException e) {
                mAlertPlayer = null;
                mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2200, DLog.getErrorTypeFromException(e),
                        DLog.getErrorLineFromException(e), DLog.getErrorClassFromException(e),
                        DLog.getErrorPackageFromException(e));
                requestAlertPlayStop();
            }
        }
    }

    private void stopAlertMediaPlayer(String clientId) {
        boolean isNotify = false;
        if (clientId.equals(getActiveAlertClientId())) {
            synchronized (mAlertLock) {
                if (mAlertPlayer != null) {
                    mAlertPlayer.stop();
                    mAlertPlayer.release();
                    mAlertPlayer = null;
                    isNotify = true;
                }
            }
            if (isNotify) {
                notifyAlertStatusListeners(AudioModeManager.SYSSOUND_DEACTIVE);
                mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21E3);
            }
        }
    }

    /**
     * Request of Conf Tone Play Start
     */
    private void requestConfTonePlayStart(@ConfirmationPlayTonesType int type) {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2106, type);
        mSingleThreadPoolExecutor.execute(
                new GenericRequest(AudioSourceIdConstants.AUDIO_SOURCE_CONFIRMATION,
                        RequestObject.REQUEST_TYPE_CONF_TONE_PLAY_START, mDLog, type,
                        AudioModeService.this));
    }

    /**
     * Request of Conf Tone Play Stop
     */
    private void requestConfTonePlayStop() {
        mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2107);
        mSingleThreadPoolExecutor.execute(
                new GenericRequest(AudioSourceIdConstants.AUDIO_SOURCE_CONFIRMATION,
                        RequestObject.REQUEST_TYPE_CONF_TONE_PLAY_STOP, mDLog, null, "",
                        AudioModeService.this, new Runnable() {
                    @Override
                    public void run() {
                        notifyConfirmationToneStatusListeners(
                                AudioModeManager.SYSSOUND_DEACTIVE);
                    }
                }));
    }

    private void onPlayConfirmationToneResponse(ConfirmationTonesPlayResponse response) {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_21DB);

        int retArbitration = response.getResult();

        if (retArbitration == ConfirmationTonesPlayResponse.RESULT_ACCEPT) {
            notifyConfirmationToneStatusListeners(AudioModeManager.SYSSOUND_ACTIVE);

            startConfirmationToneMediaPlayer(response.getConfirmationTonesType());
        } else {
            mSingleThreadPoolExecutor.execute(
                    new GenericRequest(AudioSourceIdConstants.AUDIO_SOURCE_CONFIRMATION,
                            RequestObject.REQUEST_TYPE_CONF_TONE_PLAY_STOP, mDLog, null, "",
                            AudioModeService.this));
        }
    }

    private int mAlertSequenceNumber = 0;
    private String mActiveAlertClientId = "";
    private final Object mAlertClientIdLock = new Object();

    private synchronized String genAlertClientId() {
        mAlertSequenceNumber = (mAlertSequenceNumber % 0xFF) + 1;
        return "Alert#" + mAlertSequenceNumber;
    }

    private String getActiveAlertClientId() {
        synchronized (mAlertClientIdLock) {
            return mActiveAlertClientId;
        }
    }

    private void setActiveAlertClientId(String clientId) {
        synchronized (mAlertClientIdLock) {
            mActiveAlertClientId = clientId;
        }
    }

    /**
     * Request of Alert Play Start
     */
    private void requestAlertPlayStart(int type) {
        String clientId = genAlertClientId();
        mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2108, type, clientId);
        mSingleThreadPoolExecutor.execute(
                new GenericRequest(AudioSourceIdConstants.AUDIO_SOURCE_ALERT,
                        RequestObject.REQUEST_TYPE_ALERT_PLAY_START, mDLog, type, clientId,
                        AudioModeService.this));
    }

    /**
     * Request of Alert Play Stop
     */
    private void requestAlertPlayStop() {
        String clientId = getActiveAlertClientId();
        mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2109, clientId);
        mSingleThreadPoolExecutor.execute(
                new GenericRequest(AudioSourceIdConstants.AUDIO_SOURCE_ALERT,
                        RequestObject.REQUEST_TYPE_ALERT_PLAY_STOP, mDLog, null, clientId,
                        AudioModeService.this, new Runnable() {
                    @Override
                    public void run() {
                        notifyAlertStatusListeners(
                                AudioModeManager.SYSSOUND_DEACTIVE);
                    }
                }));
    }

    /**
     * Request of Stop All
     */
    private void requestStopAll(Runnable completitionCallback) {
        mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2110);

        mVehiclePowerServiceListenerExecutor.execute(
                new GenericRequest(AudioSourceIdConstants.AUDIO_SOURCE_OFF,
                        RequestObject.REQUEST_TYPE_STOP_ALL, mDLog, null, "",
                        AudioModeService.this, completitionCallback));
    }

    /**
     * Request of AudioMode Off
     */
    private void requestAudioModeOff() {
        mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2111);

        mSingleThreadPoolExecutor.execute(
                new GenericRequest(AudioSourceIdConstants.AUDIO_SOURCE_OFF,
                        RequestObject.REQUEST_TYPE_AUDIO_MODE_OFF, mDLog, AudioModeService.this));
    }

    /**
     * Request of AudioMode On
     */
    private void requestAudioModeOn() {
        mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2112);

        mSingleThreadPoolExecutor.execute(
                new GenericRequest(AudioSourceIdConstants.AUDIO_SOURCE_OFF,
                        RequestObject.REQUEST_TYPE_AUDIO_MODE_ON, mDLog, AudioModeService.this));
    }

    /**
     * Request of AudioMode On Except Entertainment
     */
    private void requestAudioModeOnExceptEntertainment() {
        mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2113);

        mSingleThreadPoolExecutor.execute(
                new GenericRequest(AudioSourceIdConstants.AUDIO_SOURCE_OFF,
                        RequestObject.REQUEST_TYPE_AUDIO_MODE_ON_NOT_START_ENTERTAINMENT, mDLog,
                        AudioModeService.this));
    }

    /**
     * Request of Audio Focus
     */
    private void requestAudioFocus(int audioSourceId, @NonNull AudioFocusInfo afi) {
        mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2114, audioSourceId, afi.getClientId());

        mSingleThreadPoolExecutor.execute(
                new GenericRequest(audioSourceId,
                        RequestObject.REQUEST_TYPE_3RD_REQUEST_FOCUS, mDLog, afi, afi.getClientId(),
                        AudioModeService.this));
    }

    /**
     * Abandon of Audio Focus
     *
     * @param afi AudioFocusInfo
     */
    private void abandonAudioFocus(@NonNull AudioFocusInfo afi) {
        mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2115, afi.getClientId());

        mSingleThreadPoolExecutor.execute(
                new AudioFocusAbandonRequest(afi, mDLog, AudioStateMachine.getInstance(),
                        AudioModeService.this));
    }

    /**
     * Notifies all listeners about volume change
     *
     * @param volumeChangeNotification instance if notification from V-CPU
     */
    private void notifyVolumeChangeListeners(VolumeChangeNotification volumeChangeNotification) {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2118,
                volumeChangeNotification.getVolumeGroup(),
                volumeChangeNotification.getVolumeLevel(),
                volumeChangeNotification.getReason(),
                volumeChangeNotification.getKeySenseVolumeLimitStatus());
        synchronized (mOnVolumeChangeListeners) {
            int callbacksAmount = mOnVolumeChangeListeners.beginBroadcast();
            for (int index = 0; index < callbacksAmount; index++) {
                try {
                    mOnVolumeChangeListeners.getBroadcastItem(index).onSuccess(
                            volumeChangeNotification.getVolumeGroup(),
                            volumeChangeNotification.getVolumeLevel(),
                            volumeChangeNotification.getReason(),
                            volumeChangeNotification.getKeySenseVolumeLimitStatus());
                } catch (RemoteException e) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2119, e);
                }
            }
            mOnVolumeChangeListeners.finishBroadcast();
        }
    }

    /**
     * Notifies all listeners about mute state change
     *
     * @param command instance if notification from V-CPU
     */
    private void notifyMuteStateListeners(final MuteStateChangeNotification command) {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2120, command.getMuteState());
        synchronized (mOnMuteStateChangeListeners) {
            final int N = mOnMuteStateChangeListeners.beginBroadcast();
            for (int i = 0; i < N; ++i) {
                try {
                    mOnMuteStateChangeListeners.getBroadcastItem(i).onSuccess(command
                            .getMuteState());
                } catch (RemoteException e) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2121, e);
                }
            }
            mOnMuteStateChangeListeners.finishBroadcast();
        }
    }

    /**
     * Notifies all applications about audio mode change
     *
     * @param command instance if notification from V-CPU
     */
    private void notifyAudioModeState(final AudioModeStateNotification command) {
        int audioMode = command.getAudioMode();

        mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2192, audioMode);

        switch (audioMode) {
            case AudioModeStateNotification.AUDIO_MODE_OFF:
                requestAudioModeOff();
                break;
            case AudioModeStateNotification.AUDIO_MODE_ON:
                requestAudioModeOn();
                break;
            case AudioModeStateNotification.AUDIO_MODE_ON_WITHOUT_ENTERTAINMENT:
                requestAudioModeOnExceptEntertainment();
                break;
            default:
                mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2193, audioMode);
                break;
        }
    }

    /**
     * Read usage pattern from system property.
     *
     * @return number of pattern, default 2 if no property.
     */
    private int getPattern() {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2122);
        return PATTERN_TWO;
    }

    /**
     * Routing settings in case pattern one
     *
     * @return mixed audio policy with using devices
     */
    private AudioPolicy settingPatternOne(AudioPolicy.Builder builder,
            AudioDeviceInfo[] audioDeviceInfos) {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2126);
        for (AudioDeviceInfo deviceInfo : audioDeviceInfos) {
            String address = deviceInfo.getAddress();
            switch (address) {
                case AudioModeManager.ENTERTAINMENT:
                case AudioModeManager.NAVI:
                case AudioModeManager.TEL_8:
                case AudioModeManager.TEL_16:
                case AudioModeManager.TEL_24:
                case AudioModeManager.TEL_32:
                case AudioModeManager.TEL_48:
                case AudioModeManager.ALTERNATE:
                    AudioMixingRule mixingRule = new AudioMixingRule.Builder()
                            .addTagRule()
                            .build();
                    AudioFormat audioFormat = new AudioFormat.Builder()
                            .setSampleRate(deviceInfo.getSampleRates()[0])
                            .setChannelMask(deviceInfo.getChannelMasks()[0])
                            .setEncoding(deviceInfo.getEncodings()[0])
                            .build();
                    AudioMix audioMix = new AudioMix.Builder(mixingRule)
                            .setRouteFlags(AudioMix.ROUTE_FLAG_RENDER)
                            .setFormat(audioFormat)
                            .setDevice(deviceInfo)
                            .build();
                    builder.addMix(audioMix);
                    break;
                default:
                    // skipping audio device
                    break;
            }
        }

        return builder.build();
    }

    /**
     * Routing settings in case pattern two.
     *
     * @return mixed audio policy with using AudioAttributes.
     */
    private AudioPolicy settingPatternTwo(AudioPolicy.Builder builder,
            AudioDeviceInfo[] audioDeviceInfos) {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2127);

        final int[] entertainmentUsages = {
                AudioAttributes.USAGE_UNKNOWN,
                AudioAttributes.USAGE_MEDIA,
                AudioAttributes.USAGE_GAME,
                AudioAttributes.USAGE_VIRTUAL_SOURCE,
        };

        final int[] naviUsages = {
                AudioAttributes.USAGE_ALARM,
                AudioAttributes.USAGE_NOTIFICATION,
                AudioAttributes.USAGE_NOTIFICATION_COMMUNICATION_REQUEST,
                AudioAttributes.USAGE_NOTIFICATION_COMMUNICATION_INSTANT,
                AudioAttributes.USAGE_NOTIFICATION_COMMUNICATION_DELAYED,
                AudioAttributes.USAGE_NOTIFICATION_EVENT,
                AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE,
                AudioAttributes.USAGE_ASSISTANCE_SONIFICATION
        };

        final int[] tel8usages = {};

        final int[] tel16usages = {
                AudioAttributes.USAGE_VOICE_COMMUNICATION,
                AudioAttributes.USAGE_VOICE_COMMUNICATION_SIGNALLING,
                AudioAttributes.USAGE_NOTIFICATION_RINGTONE,
        };

        final int[] tel24usages = {};

        final int[] tel32usages = {};

        final int[] tel48usages = {};

        final int[] telVrUsages = {};

        final int[] alternateUsages = {
                AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY,
                AudioAttributes.USAGE_ASSISTANT,
        };

        final int[] notificationAndAlertUsages = {};

        for (AudioDeviceInfo deviceInfo : audioDeviceInfos) {
            AudioMixingRule.Builder mixingRuleBuilder = new AudioMixingRule.Builder();

            // Adding mixing rules by usage for output devices. Devices with types EAVB, USB_HADSET
            // and USB_DEVICE should be skipped in this operation.
            if (!deviceInfo.getAddress().startsWith(EAVB_SOCKET_NAME) &&
                    deviceInfo.getType() != AudioDeviceInfo.TYPE_USB_HEADSET &&
                    deviceInfo.getType() != AudioDeviceInfo.TYPE_USB_DEVICE) {
                String address = deviceInfo.getAddress();
                final int[] usages;
                switch (address) {
                    case AudioModeManager.ENTERTAINMENT:
                        usages = entertainmentUsages;
                        break;
                    case AudioModeManager.NAVI:
                        usages = naviUsages;
                        break;
                    case AudioModeManager.TEL_8:
                        usages = tel8usages;
                        break;
                    case AudioModeManager.TEL_16:
                        usages = tel16usages;
                        break;
                    case AudioModeManager.TEL_24:
                        usages = tel24usages;
                        break;
                    case AudioModeManager.TEL_32:
                        usages = tel32usages;
                        break;
                    case AudioModeManager.TEL_48:
                        usages = tel48usages;
                        break;
                    case AudioModeManager.TEL_VR:
                        usages = telVrUsages;
                        break;
                    case AudioModeManager.ALTERNATE:
                        usages = alternateUsages;
                        break;
                    case AudioModeManager.NOTIFICATION_AND_ALERT:
                        usages = notificationAndAlertUsages;
                        break;
                    default:
                        continue;
                }

                for (int usage : usages) {
                    AudioAttributes audioAttributes = new AudioAttributes.Builder()
                            .setUsage(usage)
                            .build();
                    mixingRuleBuilder.addRule(audioAttributes,
                            AudioMixingRule.RULE_MATCH_ATTRIBUTE_USAGE);
                }
            }

            mixingRuleBuilder.addTagRule();

            final int[] samplingRates = deviceInfo.getSampleRates();
            final int[] channelMasks = deviceInfo.getChannelMasks();
            final int[] encodings = deviceInfo.getEncodings();
            int samplingRate, channelMask, encoding;

            samplingRate = (samplingRates.length == 0)
                    ? AudioFormat.SAMPLE_RATE_UNSPECIFIED : samplingRates[0];
            if (channelMasks.length == 0) {
                channelMask = (deviceInfo.isSink())
                        ? AudioFormat.CHANNEL_OUT_DEFAULT : AudioFormat.CHANNEL_IN_DEFAULT;
            } else {
                channelMask = channelMasks[0];
            }
            encoding = (encodings.length == 0) ? AudioFormat.ENCODING_PCM_16BIT : encodings[0];

            AudioFormat audioFormat = new AudioFormat.Builder()
                    .setSampleRate(samplingRate)
                    .setChannelMask(channelMask)
                    .setEncoding(encoding)
                    .build();

            AudioMix audioMix = new AudioMix.Builder(mixingRuleBuilder.build())
                    .setDevice(deviceInfo)
                    .setFormat(audioFormat)
                    .setRouteFlags(AudioMix.ROUTE_FLAG_RENDER)
                    .build();

            builder.addMix(audioMix);
        }

        return builder.build();
    }

    /**
     * Routing settings on system startup.
     */
    private void setupRoutingSettings() {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2128);
        AudioManager audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        if (audioManager == null) {
            mDLog.e(DLog.LOG_ID_AUDIOMODESERVICE_2129);
            return;
        }

        AudioDeviceInfo[] deviceInfos = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS);
        if (deviceInfos == null || deviceInfos.length == 0) {
            mDLog.e(DLog.LOG_ID_AUDIOMODESERVICE_2130);
            return;
        }

        AudioPolicy.Builder policyBuilder = new AudioPolicy.Builder(this)
                .setLooper(Looper.getMainLooper());

        policyBuilder.setAudioPolicyFocusListener(mSystemFocusListener);
        policyBuilder.setIsAudioFocusPolicy(true);

        if (getPattern() == PATTERN_ONE) {
            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2131);
            mAudioRoutingPolicy = settingPatternOne(policyBuilder, deviceInfos);
        } else {
            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2132);
            mAudioRoutingPolicy = settingPatternTwo(policyBuilder, deviceInfos);
        }
        audioManager.registerAudioPolicy(mAudioRoutingPolicy);
    }

    /**
     * Register audio device connection state changed callback.
     */
    private void registerAudioDeviceCallback() {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_21AB);
        AudioManager audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        if (audioManager == null) {
            mDLog.e(DLog.LOG_ID_AUDIOMODESERVICE_21A8);
            return;
        }
        audioManager.registerAudioDeviceCallback(new AudioModeServiceDeviceCallback(), null);
    }

    /**
     * Routing settings on audio device reconnection.
     */
    private void updateRoutingSettings() {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_21AC);
        synchronized (mUpdateRoutingLock) {
            if (mAudioRoutingPolicy == null) {
                mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_21A9);
                return;
            }
            AudioManager audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
            if (audioManager == null) {
                mDLog.e(DLog.LOG_ID_AUDIOMODESERVICE_21AA);
                return;
            }
            //unregister current audio policy
            audioManager.unregisterAudioPolicy(mAudioRoutingPolicy);
            // and then create new one
            setupRoutingSettings();
        }
    }

    /**
     * Change State of Signal Source
     *
     * @param notification Signal Source change notification
     */
    private void onSignalSourceChangeNotification(SignalSourceChangeNotification notification) {
        onSignalSourceStateChanged(notification.getSignalSourceStatus());
        notifySignalSourceStatusListeners(notification.getSignalSourceStatus());
    }

    /**
     * State of Signal Source has been changed
     *
     * @param state 0 - deactivated, 1 - active
     */
    private void onSignalSourceStateChanged(int state) {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2136, state);
        if (state == 0) {
            // Signal Source has been deactivated
            unlockEntertainmentAndInformationAlerts();
            requestSignalSourceInactive();
        } else {
            // Signal Source has been activated
            requestSignalSourceActive();
        }
    }

    /**
     * Notifies all listeners about Status of Signal Source
     *
     * @param status 0 - deactivated, 1 - active
     */
    private void notifySignalSourceStatusListeners(int status) {
        synchronized (mOnSignalSourceListeners) {
            final int N = mOnSignalSourceListeners.beginBroadcast();
            for (int i = 0; i < N; ++i) {
                try {
                    mOnSignalSourceListeners.getBroadcastItem(i).onSuccess(status);
                } catch (RemoteException e) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21A3, e);
                }
            }
            mOnSignalSourceListeners.finishBroadcast();
        }
    }

    /**
     * Notifies all listeners about Status of Signal Source
     *
     * @param status 0 - deactivated, 1 - active
     */
    private void notifyConfirmationToneStatusListeners(int status) {
        synchronized (mOnConfirmationToneListeners) {
            final int N = mOnConfirmationToneListeners.beginBroadcast();
            for (int i = 0; i < N; ++i) {
                try {
                    mOnConfirmationToneListeners.getBroadcastItem(i).onSuccess(status);
                } catch (RemoteException e) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21A4, e);
                }
            }
            mOnConfirmationToneListeners.finishBroadcast();
        }
    }

    /**
     * Notifies all listeners about State of Entertainment/Information Alert
     *
     * @param status 0 - deactivated, 1 - active
     */
    private void notifyAlertStatusListeners(int status) {
        synchronized (mOnAlertListeners) {
            final int N = mOnAlertListeners.beginBroadcast();
            for (int i = 0; i < N; ++i) {
                try {
                    mOnAlertListeners.getBroadcastItem(i).onSuccess(status);
                } catch (RemoteException e) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21A5, e);
                }
            }
            mOnAlertListeners.finishBroadcast();
        }
    }

    /**
     * BroadcastReceiver implementation
     */
    private class AudioModeServiceBroadcastReceiver extends BroadcastReceiver {

        @Override
        public void onReceive(Context context, Intent intent) {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2137);
            String intentAction = intent.getAction();
            int beepType = intent.getIntExtra(EXTRA_BEEP_TYPE, -1);
            int confirmationPlayToneType = -1;
            /* determine Intent action */
            if (intentAction != null && intentAction.contentEquals(ACTION_PLAY_BEEP)) {
                /* determine needed confirmation sound */
                switch (beepType) {
                    case BEEP1:
                        confirmationPlayToneType = CONFIRMATION_PLAY_TONES_TYPE_CONF1;
                        break;
                    case BEEP2:
                        confirmationPlayToneType = CONFIRMATION_PLAY_TONES_TYPE_CONF3;
                        break;
                    case BEEP3:
                        confirmationPlayToneType = CONFIRMATION_PLAY_TONES_TYPE_CONF2;
                        break;
                    default:
                        break;
                }

                if (confirmationPlayToneType >= 0) {
                    /* send ConfirmationTonesPlayRequest to V-CPU */
                    try {
                        mBinder.requestConfirmationPlayTone(confirmationPlayToneType);
                    } catch (RemoteException e) {
                        mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2138, e);
                    }
                } else {
                    mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2139, confirmationPlayToneType);
                }
            }
        }
    }


    /**
     * Unlocks Entertainment And Alerts lock when Listen Signal Source change notification
     * returns Inactive
     */
    private void unlockEntertainmentAndInformationAlerts() {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2140);
        if (mEntertainmentAndInformationAlertsLock.isLocked()) {
            mEntertainmentAndInformationAlertsLock.unlock();
        }
    }

    /**
     * Play Confirmation Tone
     *
     * @param type Confirmation Play Tone Type
     */
    private void playConfirmationTone(int type) {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2141, type);
        /* send ConfirmationTonesPlayRequest to V-CPU */
        int sequence = mAudioModeConnector.getSequenceNumber();
        ConfirmationTonesPlayRequest request = new ConfirmationTonesPlayRequest(
                sequence, type);
        request.sendCmd(mCpuComManager);
        ConfirmationTonesPlayResponse notification;
        try {
            notification = mConfirmationToneStateGettingResponseQueue.poll(
                    AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21DE, e);
            notification = null;
            // Restore interrupted state...
            Thread.currentThread().interrupt();
        }
        if (notification != null) {
            onPlayConfirmationToneResponse(notification);
        } else {
            mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21E0);
            mSingleThreadPoolExecutor.execute(
                    new GenericRequest(AudioSourceIdConstants.AUDIO_SOURCE_CONFIRMATION,
                            RequestObject.REQUEST_TYPE_CONF_TONE_PLAY_STOP, mDLog, null, "",
                            AudioModeService.this));
        }
    }

    /**
     * Send V-CPU command to play Alert
     *
     * @param type alert type
     */
    private void playAlert(int type, String clientId) {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2143, type, clientId);

        /* send EntertainmentAndInformationAlertsPlayRequest to V-CPU */
        int sequenceNumber = mAudioModeConnector.getSequenceNumber();
        EntertainmentAndInformationAlertsPlayRequest request =
                new EntertainmentAndInformationAlertsPlayRequest(sequenceNumber, type);
        request.sendCmd(mCpuComManager);
        EntertainmentAndInformationAlertsPlayResponse notification;
        try {
            notification = mAlarmGettingResponseQueue.poll(
                    AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21DF, e);
            notification = null;
            // Restore interrupted state...
            Thread.currentThread().interrupt();
        }

        if (notification != null) {
            onPlayAlertResponse(notification, clientId);
        } else {
            mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21E1);
            mSingleThreadPoolExecutor.execute(
                    new GenericRequest(AudioSourceIdConstants.AUDIO_SOURCE_ALERT,
                            RequestObject.REQUEST_TYPE_ALERT_PLAY_STOP, mDLog, null, clientId,
                            AudioModeService.this));
        }
    }

    /**
     * Response of PlayAlert from V-CPU
     * if result is ok send stop request into V-CPU
     * if result is negative request play start again
     *
     * @param response EntertainmentAndInformationAlertsPlayResponse
     */
    private void onPlayAlertResponse(EntertainmentAndInformationAlertsPlayResponse response,
            String clientId) {
        int result = response.getResult();
        switch (result) {
            case EntertainmentAndInformationAlertsPlayResponse.RESULT_ACCEPT:
                setActiveAlertClientId(clientId);

                notifyAlertStatusListeners(AudioModeManager.SYSSOUND_ACTIVE);

                startAlertMediaPlayer(response.getAlertType());
                break;
            case EntertainmentAndInformationAlertsPlayResponse.RESULT_NG:
                // NG(Entertainment and Information Alerts cannot play
                // during playback of Signal Source)
                // Retry, will wait until signal source is finished
                requestAlertPlayStart(response.getAlertType());
                break;
            default:
                mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21E9, result);
        }
    }

    /**
     * Get all active sources
     */
    private List<AudioModeManager.AudioSourceStateInfo> getActiveSources() {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2145);
        List<AudioModeManager.AudioSourceStateInfo> stateInfo = new ArrayList<>();
        List<RequestObject> requestObjects = AudioStateMachine.getInstance().gettingRequest();

        for (RequestObject requestObject : requestObjects) {
            AudioModeManager.AudioSourceStateInfo sourceStateInfo = new AudioModeManager
                    .AudioSourceStateInfo();
            sourceStateInfo.audioSourceId = requestObject.getAudioSourceId();
            sourceStateInfo.priorityType = AudioSourceIdUtil.getPriorityTypeForId(
                    sourceStateInfo.audioSourceId);
            sourceStateInfo.audioSourceType = AudioSourceIdUtil.audioSourceTypeById(
                    sourceStateInfo.audioSourceId);
            int audioSourceState;

            /* 6.3.1.3.8.1 Audio state change notification
               AudioModeManager must notify information of state change on all active sources,
               sources during wait and sources during suspend
             */
            switch (requestObject.getCurrentStatus()) {
                case AudioModeManager.ACTION_START:
                case AudioModeManager.ACTION_RESUME:
                    audioSourceState = AudioModeManager.AUDIOSOURCE_STATE_PLAY;
                    break;
                case AudioModeManager.ACTION_PAUSE:
                    audioSourceState = AudioModeManager.AUDIOSOURCE_STATE_PAUSE;
                    break;
                case AudioModeManager.ACTION_WAIT:
                    audioSourceState = AudioModeManager.AUDIOSOURCE_STATE_WAIT;
                    break;
                default:
                    continue;
            }
            sourceStateInfo.audioSourceState = audioSourceState;
            sourceStateInfo.reason = requestObject.getReason();
            sourceStateInfo.isTA = AudioSourceIdUtil.getTypeById(sourceStateInfo.audioSourceId) ==
                    AudioSourceIdUtil.AUDIO_REQ_ENTERTAINMENT_TA;
            stateInfo.add(sourceStateInfo);
        }
        return stateInfo;
    }

    /**
     * mMediaFocusControl.requestAudioFocus waits for the AMM to finish processing. But AMM can call
     * audioManager.unlockAudioFocus() directly from onAudioFocusRequest and this can lead to race
     * condition: AMM unlocks AudioFocus before blocking (on the AudioService (AOSP) side)
     */
    PausableThreadPoolExecutor mAudioFocusRequestExecutor =
            PausableThreadPoolExecutor.newThreadPoolExecutor(1);

    /**
     * Listens to AudioFocus requests from 2ndPartyApp/3rdPartyApp/PrivilegedApp
     * AudioPolicyFocusListener extension
     */
    private class SystemFocusListener extends AudioPolicyFocusListener {

        /**
         * Called whenever an application requests audio focus.
         * Only ever called if the {@link AudioPolicy} was built with
         * {@link AudioPolicy.Builder#setIsAudioFocusPolicy(boolean)} set to {@code true}.
         *
         * @param afi           information about the focus request and the requester
         * @param requestResult the result that was returned synchronously by the framework to the
         *                      application, {@link #AUDIOFOCUS_REQUEST_FAILED},or
         *                      {@link #AUDIOFOCUS_REQUEST_DELAYED}.
         */
        @Override
        public void onAudioFocusRequest(AudioFocusInfo afi, int requestResult) {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2146);
            if (afi == null) {
                mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2147);
                return;
            }
            mAudioFocusRequestExecutor.execute(() -> {
                int usage = afi.getAttributes().getUsage();
                int gainRequest = afi.getGainRequest();
                int audioSourceId = audioSourceIdForFocusInfo(usage, gainRequest);
                int clientUid = afi.getClientUid();
                String callingPackageName = afi.getPackageName();
                mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2148,
                        gainRequest, audioSourceId, clientUid,
                        afi.getAttributes().toString(), afi.getClientId(), callingPackageName);

                if (shouldIgnoreAudioFocusFromPackage(callingPackageName)) {
                    if (callingPackageName.startsWith("com.android.bluetooth") 
                            && usage == AudioAttributes.USAGE_MEDIA) {
                        notifyResultForBTAAudioFocus(afi);
                        setSavedAfiForBTA(afi);
                    } else {
                        mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2149, requestResult,
                                callingPackageName);
                        if (requestResult == AudioManager.AUDIOFOCUS_REQUEST_DELAYED) {
                            notifyAudioFocusResult(afi, AudioManager.AUDIOFOCUS_REQUEST_GRANTED);
                        } else {
                            notifyAudioFocusResult(afi, AudioManager.AUDIOFOCUS_REQUEST_FAILED);
                        }
                    }
                } else if (gainRequest == AudioManager.AUDIOFOCUS_NONE) {
                    mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2150);
                    notifyAudioFocusResult(afi, AudioManager.AUDIOFOCUS_REQUEST_FAILED);
                } else {
                    RequestObject requestObject = AudioStateMachine.getInstance().findBySourceId(
                            audioSourceId, afi.getClientId());
                    if (requestObject != null && requestObject.isStartOrResume()) {
                        mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2069, audioSourceId);
                        notifyAudioFocusResult(afi, AudioManager.AUDIOFOCUS_REQUEST_GRANTED);
                    } else {
                        requestAudioFocus(audioSourceId, afi);
                    }
                }
            });
        }

        /**
         * Called whenever an application abandons audio focus.
         * Only ever called if the {@link AudioPolicy} was built with
         * {@link AudioPolicy.Builder#setIsAudioFocusPolicy(boolean)} set to {@code true}.
         *
         * @param afi information about the focus request being abandoned and the original
         *            requester.
         */
        @Override
        public void onAudioFocusAbandon(AudioFocusInfo afi) {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2151);
            if (afi == null) {
                mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2152);
                return;
            }

            int usage = afi.getAttributes().getUsage();
            int gainRequest = afi.getGainRequest();
            int audioSourceId = audioSourceIdForFocusInfo(usage, gainRequest);
            int clientUid = afi.getClientUid();
            String callingPackageName = afi.getPackageName();
            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2153,
                    gainRequest, audioSourceId, clientUid,
                    afi.getAttributes().toString(), afi.getClientId(), callingPackageName);

            if (shouldIgnoreAudioFocusFromPackage(callingPackageName)) {
                if (callingPackageName.startsWith("com.android.bluetooth")
                        && usage == AudioAttributes.USAGE_MEDIA) {
                    clearBTASavedAfi(afi);
                } else {
                    mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2154, callingPackageName);
                }
            } else {
                abandonAudioFocus(afi);
            }
        }
    }

    /**
     * AudioFocus requests are ignored from:
     * (com.android.car or com.android.server.telecom)
     *
     * @param packageName calling package name
     * @return true if audio focus request should be ignored
     */
    private boolean shouldIgnoreAudioFocusFromPackage(String packageName) {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2155, packageName);
        return packageName.startsWith("com.android.");
    }

    /**
     * Checks AudioStateMachine if BTA is present and started.
     * If BTA is present with status Start or Resume GRANTED will be returned to BT.
     * Otherwise, FAILED will be returned to BT.
     *
     * @param afi afi from com.android.bluetooth
     */
    private void notifyResultForBTAAudioFocus(AudioFocusInfo afi) {
        if (AudioStateMachine.getInstance().isAudioSourceIdActive(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_BTA)) {
            notifyAudioFocusResult(afi, AudioManager.AUDIOFOCUS_REQUEST_GRANTED);
        } else {
            notifyAudioFocusResult(afi, AudioManager.AUDIOFOCUS_REQUEST_FAILED);
        }
    }

    /**
     * Android PF Design Table. 6.3.1-5 Route by Usage
     *
     * @param usage AudioAttributes Usage
     * @return route to use for given usage, depending on current pattern
     */
    private String routeForUsage(int usage) {
        String route;
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2156, usage);
        int pattern = getPattern();
        mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2157, pattern);
        if (pattern == PATTERN_ONE) {
            /* pattern 1: all go to Entertainment route */
            route = AudioModeManager.ENTERTAINMENT;
        } else if (pattern == PATTERN_TWO) {
            switch (usage) {
                case AudioAttributes.USAGE_UNKNOWN:
                case AudioAttributes.USAGE_MEDIA:
                case AudioAttributes.USAGE_GAME:
                case AudioAttributes.USAGE_VIRTUAL_SOURCE:
                    route = AudioModeManager.ENTERTAINMENT;
                    break;
                case AudioAttributes.USAGE_VOICE_COMMUNICATION:
                case AudioAttributes.USAGE_VOICE_COMMUNICATION_SIGNALLING:
                case AudioAttributes.USAGE_NOTIFICATION_RINGTONE:
                case AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY: /* VR */
                case AudioAttributes.USAGE_ASSISTANT: /* VR */
                    route = AudioModeManager.TEL_16;
                    break;
                case AudioAttributes.USAGE_ALARM:
                case AudioAttributes.USAGE_NOTIFICATION:
                case AudioAttributes.USAGE_NOTIFICATION_COMMUNICATION_REQUEST:
                case AudioAttributes.USAGE_NOTIFICATION_COMMUNICATION_INSTANT:
                case AudioAttributes.USAGE_NOTIFICATION_COMMUNICATION_DELAYED:
                case AudioAttributes.USAGE_NOTIFICATION_EVENT:
                case AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE:
                case AudioAttributes.USAGE_ASSISTANCE_SONIFICATION:
                    route = AudioModeManager.NAVI;
                    break;
                default:
                    throw new IllegalArgumentException("Unknown usage value: " + usage);
            }
        } else {
            throw new IllegalArgumentException("Unknown pattern value: " + pattern);
        }
        return route;
    }

    /**
     * Get audioSourceId for Entertainment Route
     *
     * @param gainRequest GainRequest from AudioFocusInfo
     * @return source id for Entertainment Route
     */
    private int audioSourceIdForEntertainmentRoute(int gainRequest) {
        int audioSourceId;
        switch (gainRequest) {
            case AudioManager.AUDIOFOCUS_NONE:
                audioSourceId = AudioSourceIdConstants.AUDIO_SOURCE_OFF;
                break;
            case AudioManager.AUDIOFOCUS_GAIN:
                audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_3RD_ENT_GAIN;
                break;
            case AudioManager.AUDIOFOCUS_GAIN_TRANSIENT:
            case AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE:
                audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_ENT_TRANSIENT;
                break;
            case AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK:
                audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_ENT_MAYDUCK;
                break;
            default:
                throw new IllegalArgumentException(
                        "Unknown gain request value for Ent route" + gainRequest);
        }
        return audioSourceId;
    }

    /**
     * Get audioSourceId for Navi Route
     *
     * @param gainRequest GainRequest from AudioFocusInfo
     * @return source id for Navi Route
     */
    private int audioSourceIdForNaveRoute(int gainRequest) {
        int audioSourceId;
        switch (gainRequest) {
            case AudioManager.AUDIOFOCUS_NONE:
                audioSourceId = AudioSourceIdConstants.AUDIO_SOURCE_OFF;
                break;
            case AudioManager.AUDIOFOCUS_GAIN:
                audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_GAIN;
                break;
            case AudioManager.AUDIOFOCUS_GAIN_TRANSIENT:
            case AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE:
                audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_TRANSIENT;
                break;
            case AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK:
                audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_MAYDUCK;
                break;
            default:
                throw new IllegalArgumentException(
                        "Unknown gain request value for Navi route" + gainRequest);
        }
        return audioSourceId;
    }

    /**
     * Get audioSourceId for Tel Route
     *
     * @param gainRequest GainRequest from AudioFocusInfo
     * @return source id for Tel Route
     */
    private int audioSourceIdForTelRoute(int gainRequest) {
        int audioSourceId;
        switch (gainRequest) {
            case AudioManager.AUDIOFOCUS_NONE:
                audioSourceId = AudioSourceIdConstants.AUDIO_SOURCE_OFF;
                break;
            case AudioManager.AUDIOFOCUS_GAIN:
                audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_GAIN;
                break;
            case AudioManager.AUDIOFOCUS_GAIN_TRANSIENT:
            case AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE:
                audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_TRANSIENT;
                break;
            case AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK:
                audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_MAYDUCK;
                break;
            default:
                throw new IllegalArgumentException(
                        "Unknown gain request value for Tel route" + gainRequest);
        }
        return audioSourceId;
    }

    /**
     * Get audioSourceId For Focus Info
     *
     * @param usage       AudioAttributes usage
     * @param gainRequest GainRequest from AudioFocusInfo
     * @return audioSourceId for given usage and gainRequest
     * @see SystemFocusListener#onAudioFocusRequest(AudioFocusInfo, int)
     * @see SystemFocusListener#onAudioFocusAbandon(AudioFocusInfo)
     */
    private int audioSourceIdForFocusInfo(int usage, int gainRequest) {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2158, usage, gainRequest);
        String route = routeForUsage(usage);
        mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2159, route);

        int audioSourceId;

        switch (route) {
            case AudioModeManager.ENTERTAINMENT:
                audioSourceId = audioSourceIdForEntertainmentRoute(gainRequest);
                break;
            case AudioModeManager.NAVI:
                audioSourceId = audioSourceIdForNaveRoute(gainRequest);
                break;
            case AudioModeManager.TEL_16:
                audioSourceId = audioSourceIdForTelRoute(gainRequest);
                break;
            default:
                throw new IllegalArgumentException("Unknown route value " + route);
        }

        return audioSourceId;
    }

    /**
     * Unlock AudioFocus processing after 2ndPartyApp/3rdPartyApp/PrivilegedApp requested audio
     * focus
     *
     * @param result {@link AudioManager.AUDIOFOCUS_REQUEST_FAILED} or
     *               {@link AudioManager.AUDIOFOCUS_REQUEST_GRANTED}
     */
    private void notifyAudioFocusResult(@NonNull AudioFocusInfo afi, int result) {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2160, result);
        /* unlock AudioFocus processing */
        AudioManager audioManager = (AudioManager) getSystemService(AUDIO_SERVICE);
        audioManager.setFocusRequestResult(afi, result, mAudioRoutingPolicy);
    }

    /**
     * Notify 2ndPartyApp/3rdPartyApp/PrivilegedApp to pause or resume playback
     *
     * @param afi         the recipient of the focus change, that has previously requested audio
     *                    focus, and that was received by the {@code AudioPolicy} through
     *                    {@link AudioPolicy.AudioPolicyFocusListener#onAudioFocusRequest(AudioFocusInfo,
     *                    int)}.
     * @param focusChange the type of focus change, one of AudioManager.AUDIOFOCUS_GAIN,
     *                    AudioManager.AUDIOFOCUS_LOSS, AudioManager.AUDIOFOCUS_LOSS_TRANSIENT
     *                    and AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK.
     */
    private void notifyAudioFocusChange(@NonNull AudioFocusInfo afi, int focusChange) {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2161, focusChange);
        AudioManager audioManager = (AudioManager) getSystemService(AUDIO_SERVICE);
        audioManager.dispatchAudioFocusChange(afi, focusChange, mAudioRoutingPolicy);
    }

    /**
     * Notify 2ndPartyApp/3rdPartyApp/PrivilegedApp to pause or resume playback
     *
     * @param audioSourceId source ID {@link AudioSourceIdConstants}
     * @param action        {@link AudioModeManager.Action}
     * @param afi           the recipient of the focus change, that has previously requested audio
     *                      focus, and that was received by the {@code AudioPolicy} through
     *                      {@link AudioPolicy.AudioPolicyFocusListener#onAudioFocusRequest(AudioFocusInfo,
     *                      int)}.
     */
    private void do3rdPartyAppAction(int audioSourceId, @AudioModeManager.Action int action,
            @NonNull AudioFocusInfo afi) {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2162,
                audioSourceId, action, afi.getPackageName());
        switch (action) {
            case AudioModeManager.ACTION_DENY:
            case AudioModeManager.ACTION_WAIT:
                notifyAudioFocusResult(afi, AudioManager.AUDIOFOCUS_REQUEST_FAILED);
                break;
            case AudioModeManager.ACTION_PAUSE:
                notifyAudioFocusChange(afi, getAudioFocusLoss());
                break;
            case AudioModeManager.ACTION_RESUME:
                notifyAudioFocusChange(afi, AudioManager.AUDIOFOCUS_GAIN);
                break;
            case AudioModeManager.ACTION_START:
                notifyAudioFocusResult(afi, AudioManager.AUDIOFOCUS_REQUEST_GRANTED);
                break;
            case AudioModeManager.ACTION_STOP:
                notifyAudioFocusChange(afi, AudioManager.AUDIOFOCUS_LOSS);
                break;
            default:
                throw new IllegalArgumentException("Unknown action value: action" + action);
        }
    }

    /**
     * Get audio focus loss for 3rdParty source in AudioModeManager.ACTION_PAUSE case
     *
     * @return audio focus loss
     * @see #do3rdPartyAppAction
     */
    private int getAudioFocusLoss() {
        int audioFocusLoss = AudioManager.AUDIOFOCUS_LOSS_TRANSIENT;
        RequestObject active3rdPartySource =
                AudioStateMachine.getInstance().findActive3rdPartySource();
        if (active3rdPartySource != null) {
            audioFocusLoss = AudioSourceIdUtil.getAudioFocusLossForAudioSourceId(
                    active3rdPartySource.getAudioSourceId());
        }
        return audioFocusLoss;
    }

    /**
     * @return true if PROXI_THEMED_SOUNDS = [Fiat Latam]
     */
    private boolean themedSoundsEnabled() {
        //According to CR02787 for Themed_Sounds [Fiat Latam] value is 0x05.
        final byte THEMED_SOUND_FIAT_LATAM = 0x05;
        boolean ret = false;
        VCByte vcByte = new VCByte();
        VehicleConfigManager vehicleConfigManager = VehicleConfigManager.getInstance();
        if (vehicleConfigManager != null) {
            if (vehicleConfigManager.getByte("PROXI_THEMED_SOUNDS", vcByte)
                    == Error.ERR_SUCCESS) {
                if (vcByte.value == THEMED_SOUND_FIAT_LATAM) {
                    ret = true;
                }
            } else {
                mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2206);
            }
        } else {
            mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2207);
        }

        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2208, ret);
        return ret;
    }

    /**
     * Notifies all listeners about ringtone mute state change
     *
     * @param notification instance of notification from V-CPU
     */
    private void notifyRingtoneMuteStateChangeListeners(
            RingtoneMuteStateChangeNotification notification) {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2165);
        synchronized (mOnRingtoneMuteStateListeners) {
            int callbacksAmount = mOnRingtoneMuteStateListeners.beginBroadcast();
            for (int index = 0; index < callbacksAmount; index++) {
                try {
                    mOnRingtoneMuteStateListeners.getBroadcastItem(index).onSuccess(
                            notification.getRingtoneMuteState());
                } catch (RemoteException e) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2166, e);
                }
            }
            mOnRingtoneMuteStateListeners.finishBroadcast();
        }
    }

    private void notifyCanMuteChangeListeners(CanMuteChangeNotification notification) {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_21E4, notification.getCanSignalType(),
                notification.getMuteStatus());
        if (notification.getCanSignalType()
                == CanMuteChangeNotification.CAN_SIGNAL_TYPE_REVERSE_MUTE) {
            AudioStateMachine.getInstance().setReverseMuteState(notification.getMuteStatus());
        }
    }

    /**
     * Request ringtone mute mute state change to OFF
     */
    private void requestRingtoneMuteStateChangeOff() {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2178);
        try {
            mBinder.requestChangeRingtoneMute(AudioModeManager.RINGTONE_MUTE_OFF);
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2177, e);
        }
    }

    /**
     * Send callbacks to AudioModeManager of source change request for Entertainment source
     *
     * @param action        action for audioSourceId
     * @param audioSourceId Entertainment audio source
     * @param sessionId     source change session
     * @param reasonInfo    source change reason
     */
    private void sendCallbackForEntertainmentSource(@AudioModeManager.Action int action,
            int audioSourceId,
            String sessionId, AudioModeManager.ReasonInfo reasonInfo) {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2182,
                action, audioSourceId, reasonInfo.reason, sessionId);
        RemoteCallbackList<IAudioModeServiceEntertainmentCallback> callbacks =
                mAudioEntertainmentCallbackList.get(audioSourceId);
        if (null == callbacks) {
            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2186);
            return;
        }
        if (0 == callbacks.getRegisteredCallbackCount()) {
            mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21B0);
            return;
        }
        if (audioSourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_BTA) {
            notifyBTAudioFocusWithBTAAction(action);
        }

        //noinspection SynchronizationOnLocalVariableOrMethodParameter
        synchronized (callbacks) {
            int i = callbacks.beginBroadcast();
            while (i > 0) {
                i--;
                try {
                    callbacks.getBroadcastItem(i).dispatchAction(
                            audioSourceId, sessionId, action, reasonInfo);
                } catch (RemoteException e) {
                    // The RemoteCallbackList will take care of removing
                    // the dead object for us.
                    mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2187, e);
                }
            }
            callbacks.finishBroadcast();
        }
    }

    /**
     * Send callbacks to AudioModeManager of source change request for Information source
     *
     * @param action        action for audioSourceId
     * @param audioSourceId Information audio source
     * @param sessionId     source change session
     * @param reasonInfo    source change reason
     */
    private void sendCallbackForInformationSource(@AudioModeManager.Action int action,
            int audioSourceId,
            String sessionId, AudioModeManager.ReasonInfo reasonInfo) {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2183,
                action, audioSourceId, reasonInfo.reason, sessionId);
        RemoteCallbackList<IAudioModeServiceInformationCallback> callbacks =
                mAudioInformationCallbackList.get(audioSourceId);
        if (null == callbacks) {
            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2188);
            return;
        }

        if (0 == callbacks.getRegisteredCallbackCount()) {
            mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21B1);
            return;
        }

        //noinspection SynchronizationOnLocalVariableOrMethodParameter
        synchronized (callbacks) {
            int i = callbacks.beginBroadcast();
            while (i > 0) {
                i--;
                try {
                    callbacks.getBroadcastItem(i).dispatchAction(
                            audioSourceId, sessionId, action, reasonInfo);
                } catch (RemoteException e) {
                    // The RemoteCallbackList will take care of removing
                    // the dead object for us.
                    mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2189, e);
                }
            }
            callbacks.finishBroadcast();
        }
    }

    /**
     * Send callbacks to AudioModeManager of source change request for Entertainment(TA) source
     *
     * @param action        action for audioSourceId
     * @param audioSourceId Entertainment(TA) audio source
     * @param sessionId     source change session
     * @param reasonInfo    source change reason
     */
    private void sendCallbackForTASource(@AudioModeManager.Action int action, int audioSourceId,
            String sessionId, AudioModeManager.ReasonInfo reasonInfo) {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2184,
                action, audioSourceId, reasonInfo.reason, sessionId);
        RemoteCallbackList<IAudioModeServiceTACallback> callbacks =
                mAudioTACallbackList.get(audioSourceId);
        if (null == callbacks) {
            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2190);
            return;
        }

        if (0 == callbacks.getRegisteredCallbackCount()) {
            mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21B2);
            return;
        }

        //noinspection SynchronizationOnLocalVariableOrMethodParameter
        synchronized (callbacks) {
            int i = callbacks.beginBroadcast();
            while (i > 0) {
                i--;
                try {
                    callbacks.getBroadcastItem(i).dispatchAction(
                            audioSourceId, sessionId, action, reasonInfo);
                } catch (RemoteException e) {
                    // The RemoteCallbackList will take care of removing
                    // the dead object for us.
                    mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2191, e);
                }
            }
            callbacks.finishBroadcast();
        }
    }

    /**
     * AudioDeviceCallback class implementation.
     * Will be handling connection state of an audio
     * devices and updating audio policy.
     */
    private class AudioModeServiceDeviceCallback extends AudioDeviceCallback {
        public void onAudioDevicesAdded(AudioDeviceInfo[] addedDevices) {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_21AD);
            if (addedDevices.length != 0) {
                updateRoutingSettings();
            }
        }

        public void onAudioDevicesRemoved(AudioDeviceInfo[] removedDevices) {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_21AE);
            if (removedDevices.length != 0) {
                updateRoutingSettings();
            }
        }
    }

    /**
     * Adds a notification to a queue if there is a waiting thread,
     * otherwise broadcasts the notification to clients.
     *
     * @param notification Notification from V-CPU
     */
    private void notifyAmpSurroundAvailableStateListeners(
            final AmpSurroundAvailableNotification notification) {
        mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_21FC, notification.getSurroundAvailableState());
        boolean wasAddedToQueue = false;

        try {
            wasAddedToQueue = mAmpSurroundAvailableNotificationQueue.offer(notification,
                VCPU_RESPONSE_OFFER_TIMEOUT,
                TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2216);
            // Restore interrupted state...
            Thread.currentThread().interrupt();
        }
          
        if (wasAddedToQueue) {
            return;
        }

        synchronized (mSurroundAvailableBroadcastLock) {
            int n = mAmpSurroundAvailableNotificationListeners.beginBroadcast();
            while (n > 0) {
                n--;
                try {
                    mAmpSurroundAvailableNotificationListeners.getBroadcastItem(n)
                            .onSuccess(notification.getSurroundAvailableState());
                } catch (RemoteException e) {
                    //Nothing to do here
                }
            }
            mAmpSurroundAvailableNotificationListeners.finishBroadcast();
        }
    }

    /**
     * Adds a notification to a queue if there is a waiting thread,
     * otherwise broadcasts the notification to clients.
     */
    private void notifyAudioSettingsChangedListeners() {
        mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2205,
                mOnAudioSettingsChangedListeners.getRegisteredCallbackCount());

        synchronized (mOnAudioSettingsChangedListeners) {
            int n = mOnAudioSettingsChangedListeners.beginBroadcast();
            while (n > 0) {
                n--;
                try {
                    mOnAudioSettingsChangedListeners.getBroadcastItem(n)
                            .onSuccess(mAudioSettings);
                } catch (RemoteException e) {
                    //Nothing to do here
                }
            }
            mOnAudioSettingsChangedListeners.finishBroadcast();
        }
    }

    /**
     * Sends VR Blower Setting Request until an expected response is received
     * Android PF Design 7.1.11.2 Basic sequence of FAN Mute
     *
     * @param status VR Blower Status
     */
    private void sendVrBlowerSettingRequest(int status) {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_220A, status);
        int retries = 3;
        final int VR_BLOWER_SETTING_REQUEST_TIMEOUT = 1;
        QueuePoller<VrBlowerSettingResponse> poller =
                new QueuePoller<>(mVrBlowerSettingResponseQueue, mDLog);
        VrBlowerSettingRequest request = new VrBlowerSettingRequest(status);
        VrBlowerSettingResponse response;
        do {
            retries--;
            request.sendCmd(mCpuComManager);
            response = poller.pollWithTimeout(VR_BLOWER_SETTING_REQUEST_TIMEOUT,
                    DLog.LOG_ID_AUDIOMODESERVICE_220B);
            if (response == null || response.getStatus() != status) {
                mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_220D);
            } else {
                break;
            }
        } while (retries > 0);
    }

    /**
     * Check if VrBlowerSettingRequest should be sent
     *
     * @param audioSourceId Source ID to check if it's a VR source
     * @return true if a request should be sent, false otherwise
     */
    private boolean shouldSendVrBlowerSettingRequest(int audioSourceId) {
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_220C, audioSourceId);
        return mIsVrBlowerSettingEnabled && (AudioSourceIdUtil.getPriorityTypeForId(audioSourceId)
                == AudioModeManager.PRIORITY_TYPE_VR);
    }
}
