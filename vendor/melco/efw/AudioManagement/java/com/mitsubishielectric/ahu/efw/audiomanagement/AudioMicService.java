/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.AUDIO_MIC_SERVICE;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.media.AudioManager;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.SystemClock;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioMicManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Implements Audio Management (Input)
 * Android PF Design 6.3.2 Input
 *
 * On system boot VehiclePowerService starts AudioMicService
 * Further service has been registered with ExtendedServiceManager
 * and VehiclePowerService.
 */
public final class AudioMicService extends Service {

    private DLog mDLog;

    /**
     * Instance of Android AudioManager
     */
    private AudioManager mAudioManager;

    /**
     * ReentrantLock to synchronize AudioMicService.
     * A true argument is required to determine the order of entry into the section.
     */
    private ReentrantLock mAudioMicServiceLock = new ReentrantLock(true);

    /**
     * Timeout for AUDIO_SIGNAL_PROCESSING_MIC_OPEN=false waiting
     */
    private static final long  WAIT_MIC_PERIOD_MS = 1000;
    private static final String AUDIO_SIGNAL_PROCESSING_MIC_OPEN_FALSE =
            "AUDIO_SIGNAL_PROCESSING_MIC_OPEN=false";
    private static final String AUDIO_SIGNAL_PROCESSING_MIC_OPEN =
            "AUDIO_SIGNAL_PROCESSING_MIC_OPEN";

    /**
     * Class for keeping all info about Mic client in one place
     */
    private class CurrentMic {
        private boolean mMicInUse;
        private int mCurrentUserAudioSourceId;
        private int mCurrentUserId;
        private IAudioMicDispatcher mCurrentDispatcher;

        /**
         * Classes with private fields should have a constructor
         */
        public CurrentMic() {
            // nothing to do here
        }

        /**
         * Copy constructor
         */
        public CurrentMic(CurrentMic currentMic) {
            mMicInUse = currentMic.mMicInUse;
            mCurrentUserAudioSourceId = currentMic.mCurrentUserAudioSourceId;
            mCurrentUserId = currentMic.mCurrentUserId;
            mCurrentDispatcher = currentMic.mCurrentDispatcher;
        }

        /**
         * Resets current settings of the mic
         */
        public void resetCurrentMic() {
            mDLog.d(DLog.LOG_ID_AUDIOMICSERVICE_1);
            mMicInUse = false;
            mCurrentUserId = -1;
            mCurrentUserAudioSourceId = AudioSourceIdConstants.AUDIO_SOURCE_OFF;
            mCurrentDispatcher = null;
        }

        /**
         * Sets current settings of the mic
         *
         * @param audioSourceId     AudioSourceId of requesting app
         * @param currentUserId     the Id of MicRequest record using getIdForAudioMicListener
         * @param currentDispatcher current AudioMicDispatcher
         * @see AudioSourceIdConstants
         * @see AudioMicManager#getIdForAudioMicListener(AudioMicManager.OnMicEventListener)
         * @see AudioMicManager.AudioMicDispatcherImpl
         */
        public void setCurrentMic(int audioSourceId, int currentUserId,
                IAudioMicDispatcher currentDispatcher) {

            mMicInUse = true;
            mCurrentUserAudioSourceId = audioSourceId;
            mCurrentUserId = currentUserId;
            mCurrentDispatcher = currentDispatcher;
        }

        /**
         * Checks if the mic is in use
         *
         * @return true - in use, false - otherwise
         */
        boolean isMicInUse() {
            mDLog.d(DLog.LOG_ID_AUDIOMICSERVICE_3, mMicInUse);
            return mMicInUse;
        }

        /**
         * Getter for sourceId
         *
         * @return current audioSourceId
         */
        int getAudioSourceId() {
            return mCurrentUserAudioSourceId;
        }

        /**
         * Getter for userId
         *
         * @return current userId
         */
        int getUserId() {
            return mCurrentUserId;
        }

        /**
         * Getter for dispatcher
         *
         * @return current dispetcher
         */
        IAudioMicDispatcher getDispatcher() {
            return mCurrentDispatcher;
        }
    }

    /**
     * Instance of {@link CurrentMic} for keeping all info about Mic client
     */
    private CurrentMic mCurrentMicInfo = new CurrentMic();
    /**
     * Instance of ConcurrentHashMap for keeping all audioSourceIds, which a set\reset to
     * be transient
     */
    private ConcurrentHashMap<Integer, Boolean> mTransientStatusMap =
            new ConcurrentHashMap<>();
    /**
     * Instance of {@link CurrentMic} for keeping all info about transient Mic client
     * to be able to restore it, after hi priority audioSourceId releases Mic
     */
    private CurrentMic mTransientMic = new CurrentMic();

    /**
     * This BroadcastReceiver is used for receive message from Extended Service Manager
     */
    private final BroadcastReceiver mExtSrvMgnBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            mDLog.d(DLog.LOG_ID_AUDIOMICSERVICE_7);
            if (intent != null && intent.getExtras() != null
                    && intent.getExtras().getBinder(Const.ESM_SERVICE) != null) {
                registerToExtendedServiceManager(intent.getExtras().getBinder(Const.ESM_SERVICE));
            } else {
                mDLog.w(DLog.LOG_ID_AUDIOMICSERVICE_43);
            }
        }
    };

    /**
     * Receives notifications from vehicle power service.
     */
    private final IVehiclePowerServiceListener mVehiclePowerServiceListener =
            new IVehiclePowerServiceListener.Stub() {
                @Override
                public void onAppStart() {
                    mDLog.d(DLog.LOG_ID_AUDIOMICSERVICE_37);
                    try {
                        VehiclePowerServiceManager.getInstance().startComplete(
                                AudioMicService.class.getCanonicalName());
                    } catch (RemoteException e) {
                        mDLog.e(DLog.LOG_ID_AUDIOMICSERVICE_40, e);
                    }
                }

                @Override
                public void onAppRestart() {
                    mDLog.d(DLog.LOG_ID_AUDIOMICSERVICE_38);
                    try {
                        VehiclePowerServiceManager.getInstance().restartCompleteEfw(
                                AudioMicService.class.getCanonicalName());
                    } catch (RemoteException e) {
                        mDLog.e(DLog.LOG_ID_AUDIOMICSERVICE_40, e);
                    }
                }

                @Override
                public void onAppStop() {
                    mDLog.d(DLog.LOG_ID_AUDIOMICSERVICE_39);
                    mCurrentMicInfo.resetCurrentMic();
                    mTransientMic.resetCurrentMic();
                    try {
                        VehiclePowerServiceManager.getInstance()
                                .stopCompleteEfw(AudioMicService.class.getCanonicalName());
                    } catch (RemoteException e) {
                        mDLog.e(DLog.LOG_ID_AUDIOMICSERVICE_40, e);
                    }
                }

                @Override
                public void onAppResume() {
                    mDLog.d(DLog.LOG_ID_AUDIOMICSERVICE_41);
                    try {
                        VehiclePowerServiceManager.getInstance().resumeCompleteEfw(
                                AudioMicService.class.getCanonicalName());
                    } catch (RemoteException e) {
                        mDLog.e(DLog.LOG_ID_AUDIOMICSERVICE_40, e);
                    }
                }
            };

    /**
     * Default constructor
     * Getting of logdog instance {@link DLog}
     */
    public AudioMicService() {
        mDLog = DLog.getInstanceForAudMicSrv();
    }

    /**
     * onCreate implementation
     * Creates of logdog log {@link DLog#logOnCreate(java.lang.String)}
     * Registers {@link BroadcastReceiver} Extended Service Manager Broadcast Receiver
     * using created {@link IntentFilter}
     */
    @Override
    public void onCreate() {
        mDLog.logOnCreate(AudioMicService.class.getSimpleName());

        IntentFilter intentFilter = new IntentFilter(Const.ESM_REBOOT_ACTION_INTENT);
        registerReceiver(mExtSrvMgnBroadcastReceiver, intentFilter,
                Const.ACCESS_MELCO_SERVICES, null);
        mAudioManager = (AudioManager) getSystemService(AUDIO_SERVICE);
    }

    /**
     * onStart implementation
     * Adds our IBinder instance to Extended Service Manager
     * {@link AudioMicService#registerToExtendedServiceManager(android.content.Intent)}
     * and connect to Vehicle Power Manager {@link AudioMicService#connectToVehiclePowerService()}
     *
     * @param intent  Extended Service Manager intent
     * @param flags   Additional data about this start request.
     * @param startId A unique integer representing this specific request to start.
     * @return {@link Service#START_REDELIVER_INTENT}
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        mDLog.logOnStartCommand(AudioMicService.class.getSimpleName());

        if (intent != null && intent.getExtras() != null
                && intent.getExtras().getBinder(Const.ESM_SERVICE) != null) {
            // Add our IBinder instance to Extended Service Manager
            registerToExtendedServiceManager(intent.getExtras().getBinder(Const.ESM_SERVICE));
            connectToVehiclePowerService();
        } else {
            mDLog.i(DLog.LOG_ID_AUDIOMICSERVICE_42);

            ServiceConnection connection = new ServiceConnection() {
                public void onServiceConnected(ComponentName name, IBinder esmBinder) {
                    registerToExtendedServiceManager(esmBinder);
                    connectToVehiclePowerService();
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
     * Connect and subscribe to VehiclePowerService
     * Gets binder from vehiclePowerService and to binds with local VehiclePowerServiceManager
     * and subscribes to this service using {@link #mVehiclePowerServiceListener}
     */
    private void connectToVehiclePowerService() {
        mDLog.d(DLog.LOG_ID_AUDIOMICSERVICE_14);
        IBinder vehiclePowerService = ExtSrvManager.getInstance().getService(
                Const.VEHICLE_POWER_SERVICE);
        if (vehiclePowerService == null) {
            mDLog.e(DLog.LOG_ID_AUDIOMICSERVICE_15);
            return;
        }

        VehiclePowerServiceManager.setBinder(vehiclePowerService);

        try {
            VehiclePowerServiceManager.getInstance()
                    .subscribeFWService(mVehiclePowerServiceListener,
                            AudioMicService.class.getCanonicalName());
        } catch (RemoteException e) {
            mDLog.e(DLog.LOG_ID_AUDIOMICSERVICE_16, e);
        }
    }

    /**
     * onDestroy implementation
     * Terminates logdog
     */
    @Override
    public void onDestroy() {
        mDLog.logOnDestroy(AudioMicService.class.getSimpleName());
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
        mDLog.d(DLog.LOG_ID_AUDIOMICSERVICE_18, Thread.currentThread().getId());
        return null;
    }

    /**
     * Set hfp_start=true during requestMic (for sources which use hfp module),
     * to start hfp, and hfp_start=false to stop hfp, after releaseMic.
     *
     * @param status true: start hfp module, false: stop
     */
    private void setHfpStart(boolean status) {
        mDLog.d(DLog.LOG_ID_AUDIOMICSERVICE_48, status);
        if (mAudioManager == null) {
            mAudioManager = (AudioManager) getSystemService(AUDIO_SERVICE);
        }
        mAudioManager.setParameters("hfp_start=" + status);
    }

    /**
     * Set hfp_start=true for hfp module start.
     * If mic is in use wait WAIT_MIC_PERIOD_MS for mic releasing
     */
    private void hfpStart() {
        mDLog.d(DLog.LOG_ID_AUDIOMICSERVICE_49);

        if (mAudioManager == null) {
            mAudioManager = (AudioManager) getSystemService(AUDIO_SERVICE);
        }

        long timeout = SystemClock.elapsedRealtime() + WAIT_MIC_PERIOD_MS;
        boolean isStateEqual = AUDIO_SIGNAL_PROCESSING_MIC_OPEN_FALSE.equals(
                mAudioManager.getParameters(AUDIO_SIGNAL_PROCESSING_MIC_OPEN));

        while (SystemClock.elapsedRealtime() < timeout && !isStateEqual) {
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                mDLog.d(DLog.LOG_ID_AUDIOMICSERVICE_50);
                // Restore interrupted state...
                Thread.currentThread().interrupt();
                break;
            }
            isStateEqual = AUDIO_SIGNAL_PROCESSING_MIC_OPEN_FALSE.equals(
                    mAudioManager.getParameters(AUDIO_SIGNAL_PROCESSING_MIC_OPEN));
        }
        if (!isStateEqual) {
            mDLog.d(DLog.LOG_ID_AUDIOMICSERVICE_51);
        }
        setHfpStart(true);
    }

    /**
     * Set hfp_start=false to stop hfp.
     */
    private void hfpStop(){
        setHfpStart(false);
    }

    /**
     * Register AudioMicService in Extended Service Manager
     * AudioMicManager bind to AudioMicService over ExtSrvManager
     *
     * @param esmBinder Extended Service Manager binder
     */
    private void registerToExtendedServiceManager(IBinder esmBinder) {
        mDLog.d(DLog.LOG_ID_AUDIOMICSERVICE_19);
        ExtSrvManager.setBinder(esmBinder);
        ExtSrvManager.getInstance().addService(AUDIO_MIC_SERVICE, mBinder);
    }

    /**
     * Checks if audioSourceId is allowed or not to use Mic
     *
     * @param audioSourceId - id to be checked
     * @return true if allowed, false - otherwise
     * @see AudioSourceIdConstants
     */
    private boolean verifyAudioSourceId(int audioSourceId) {
        mDLog.d(DLog.LOG_ID_AUDIOMICSERVICE_20, audioSourceId);
        boolean isAllowedToUseMic;
        switch (audioSourceId) {
            /*List of allowed AudioSourceId according to Table 1.1.1-1 in
              CFTS019_SoftwareSystem-Architecure_Specification_AndroidPF_1.1*/
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU_MULTI:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_NB:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_SWB:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_FB:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_FACETIME:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_INCALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_BLUETOOTH_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_CALL:
                isAllowedToUseMic = true;
                break;
            default:
                isAllowedToUseMic = false;
        }
        mDLog.d(DLog.LOG_ID_AUDIOMICSERVICE_21, isAllowedToUseMic);
        return isAllowedToUseMic;
    }

    /**
     * Check if Alexa VR can interrupt this audioSourceId
     *
     * @return true if current source can be interrupted by Alexa VR
     */
    private boolean isSourceCanBeInterruptedByAlexaVR(int audioSourceId) {
        boolean canBeInterrupted = true;
        switch (AudioSourceIdUtil.getTypeById(audioSourceId)) {
            case AudioSourceIdUtil.AUDIO_REQ_VR_CARPLAY:
            case AudioSourceIdUtil.AUDIO_REQ_VR_ANDROIDAUTO:
            case AudioSourceIdUtil.AUDIO_REQ_VR_CARLIFE:
            case AudioSourceIdUtil.AUDIO_REQ_VR_TOMTOM:
            case AudioSourceIdUtil.AUDIO_REQ_BT_VR:
            case AudioSourceIdUtil.AUDIO_REQ_SIRI_EFM:
            case AudioSourceIdUtil.AUDIO_REQ_HFP_CARPLAY:
            case AudioSourceIdUtil.AUDIO_REQ_HFP_RCALL:
            case AudioSourceIdUtil.AUDIO_REQ_HFP_MULTIPLE_INCOMINGL:
            case AudioSourceIdUtil.AUDIO_REQ_HFP:
            case AudioSourceIdUtil.AUDIO_REQ_ECALL:
                canBeInterrupted = false;
                break;
        }

        return canBeInterrupted;
    }

    /**
     * Compare audio source Priorities.
     * According CFTS019-910 (CACDF-73915):
     * "If a VR session (non-phone, phone or NAV) is active and
     * a HFP, E-Call/R-Call initiates then the VR session shall be canceled."
     *
     * @param newAudioSourceId
     * @param currentAudioSourceId
     * @return if source change for mic is needed
     */
    private boolean isMicRequestGranted(int newAudioSourceId, int currentAudioSourceId) {
        if (AudioSourceIdUtil.getPriority(currentAudioSourceId) == AudioSourceIdUtil.PRIORITY_VR
                && AudioSourceIdUtil.getPriority(newAudioSourceId)
                == AudioSourceIdUtil.PRIORITY_HFP) {
            return true;
        } else if (AudioSourceIdUtil.getTypeById(currentAudioSourceId)
                == AudioSourceIdUtil.AUDIO_REQ_HFP_CARPLAY
                && (newAudioSourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_VR)) {
            return false;
        } else if ((AudioSourceIdUtil.getTypeById(newAudioSourceId)
                == AudioSourceIdUtil.AUDIO_REQ_VR_ALEXA) && !isSourceCanBeInterruptedByAlexaVR(
                currentAudioSourceId)) {
            return false;
        } else {
            return (AudioSourceIdUtil.getPriority(newAudioSourceId) <=
                    AudioSourceIdUtil.getPriority(currentAudioSourceId));
        }
    }

     /**
     * Check if sourceId is set to be transient
     */
    private boolean getTransientStatus(int audioSourceId) {
        Boolean isTransient = mTransientStatusMap.get(audioSourceId);
        if (isTransient == null) {
            isTransient = Boolean.FALSE;
        }
        return isTransient;
    }

    /**
     * Check if audio source uses hfp for mic input
     * @param audioSourceId
     * @return true if source hfp module for mic input
     */
    private boolean isHfpSetParamsNeeded(int audioSourceId) {
        // Carplay and RCALL don't use hfp module for call.
        if ((AudioSourceIdUtil.getTypeById(audioSourceId)
                == AudioSourceIdUtil.AUDIO_REQ_HFP_CARPLAY) || (AudioSourceIdUtil.getTypeById(
                audioSourceId) == AudioSourceIdUtil.AUDIO_REQ_HFP_RCALL)) {
            return false;
        }
        return (AudioSourceIdUtil.getPriority(audioSourceId) == AudioSourceIdUtil.PRIORITY_HFP);
    }

    /**
     * IAudioMicService AIDL interface implementation
     */
    private final IAudioMicService.Stub mBinder = new IAudioMicService.Stub() {

        /**
         * Request Mic, result of request {@link AudioMicManager#EVENT_NOT_GRANTED}
         * will be send to micDispatcher
         *
         * @param audioSourceId of the application
         * @param micDispatcher realization of interface OnMicEventListener
         * @param id            id of entry in the hash map of MicRequests
         * @see AudioSourceIdConstants
         * or CFTS019_SoftwareSystem-Architecure_Specification_AndroidPF_Appendix(AudioManagement)
         * @see AudioMicManager.AudioMicDispatcherImpl
         * @see AudioMicManager#getIdForAudioMicListener(AudioMicManager.OnMicEventListener)
         */
        @Override
        public void requestMic(int audioSourceId, IAudioMicDispatcher micDispatcher, int id) {
            try {
                mAudioMicServiceLock.lock();
                android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_AUDIO);
                mDLog.d(DLog.LOG_ID_AUDIOMICSERVICE_22, mCurrentMicInfo.mCurrentUserAudioSourceId,
                        mCurrentMicInfo.getUserId(), audioSourceId, id);
                if (!verifyAudioSourceId(audioSourceId)) {
                    mDLog.i(DLog.LOG_ID_AUDIOMICSERVICE_32);
                    try {
                        micDispatcher.dispatchAudioMicChange(AudioMicManager.EVENT_ERROR, id,
                                audioSourceId);
                    } catch (RemoteException e) {
                        mDLog.w(DLog.LOG_ID_AUDIOMICSERVICE_33, e);
                    }
                    return;
                }

                if (!mCurrentMicInfo.isMicInUse()) {
                    //save new info
                    mCurrentMicInfo.setCurrentMic(audioSourceId, id, micDispatcher);
                    mDLog.i(DLog.LOG_ID_AUDIOMICSERVICE_30);
                    try {
                        micDispatcher.dispatchAudioMicChange(AudioMicManager.EVENT_GRANTED, id,
                                audioSourceId);
                        if (isHfpSetParamsNeeded(audioSourceId)) {
                            hfpStart();
                        }
                    } catch (RemoteException e) {
                        mCurrentMicInfo.resetCurrentMic();
                        mDLog.w(DLog.LOG_ID_AUDIOMICSERVICE_31, e);
                    }
                    return;
                }

                //If the caller is the same, do nothing
                if (mCurrentMicInfo.getUserId() == id &&
                        mCurrentMicInfo.getAudioSourceId() == audioSourceId) {
                    mDLog.i(DLog.LOG_ID_AUDIOMICSERVICE_29);
                    return;
                }

                //compare priorities
                if (isMicRequestGranted(audioSourceId, mCurrentMicInfo.getAudioSourceId())) {
                    mDLog.i(DLog.LOG_ID_AUDIOMICSERVICE_23);
                    try {
                        //Send release notification
                        mCurrentMicInfo.getDispatcher().dispatchAudioMicChange(
                                AudioMicManager.EVENT_RELEASE_NOTIFICATION,
                                mCurrentMicInfo.getUserId(), audioSourceId);
                        if (isHfpSetParamsNeeded(mCurrentMicInfo.getAudioSourceId())) {
                            hfpStop();
                        }

                        if (getTransientStatus(mCurrentMicInfo.getAudioSourceId())) {
                            mTransientMic = new CurrentMic(mCurrentMicInfo);
                        }
                    } catch (RemoteException e) {
                        mDLog.w(DLog.LOG_ID_AUDIOMICSERVICE_24, e);
                    }
                    //save new info
                    mCurrentMicInfo.setCurrentMic(audioSourceId, id, micDispatcher);
                    mDLog.i(DLog.LOG_ID_AUDIOMICSERVICE_25);
                    try {
                        mCurrentMicInfo.getDispatcher().dispatchAudioMicChange(
                                AudioMicManager.EVENT_GRANTED, id, audioSourceId);
                        if (isHfpSetParamsNeeded(audioSourceId)) {
                            hfpStart();
                        }
                    } catch (RemoteException e) {
                        mCurrentMicInfo.resetCurrentMic();
                        mDLog.w(DLog.LOG_ID_AUDIOMICSERVICE_26, e);
                    }
                } else {
                    mDLog.i(DLog.LOG_ID_AUDIOMICSERVICE_27);
                    try {
                        micDispatcher.dispatchAudioMicChange(AudioMicManager.EVENT_NOT_GRANTED, id,
                                audioSourceId);
                    } catch (RemoteException e) {
                        mDLog.w(DLog.LOG_ID_AUDIOMICSERVICE_28, e);
                    }
                }
            } finally {
                mAudioMicServiceLock.unlock();
            }
        }

        /**
         * Release Mic
         * releases Mic, making it available for other users
         *
         * @param audioSourceId of the application,
         * @param micDispatcher realization of interface OnMicEventListener
         * @param id            id of entry in the hash map of MicRequests
         * @see AudioSourceIdConstants
         * or CFTS019_SoftwareSystem-Architecure_Specification_AndroidPF_Appendix(AudioManagement)
         * @see AudioMicManager.AudioMicDispatcherImpl
         * @see AudioMicManager#getIdForAudioMicListener(AudioMicManager.OnMicEventListener)
         */
        @Override
        public void releaseMic(int audioSourceId, IAudioMicDispatcher micDispatcher, int id) {
            mDLog.d(DLog.LOG_ID_AUDIOMICSERVICE_34, audioSourceId, id);
            try {
                mAudioMicServiceLock.lock();
                if (mCurrentMicInfo.isMicInUse()) {
                    if (verifyAudioSourceId(audioSourceId)) {
                        try {
                            if (getTransientStatus(audioSourceId)) {
                                micDispatcher.dispatchReleaseMic(mCurrentMicInfo.getUserId() == id, id);
                            } else {
                                micDispatcher.dispatchReleaseMic(true, id);
                            }
                        } catch (RemoteException e) {
                            mDLog.w(DLog.LOG_ID_AUDIOMICSERVICE_45, e);
                        }
                        if (mCurrentMicInfo.getUserId() == id) {
                            // This is normal release
                            mCurrentMicInfo.resetCurrentMic();
                            if (isHfpSetParamsNeeded(audioSourceId)) {
                                hfpStop();
                            }
                            if (getTransientStatus(audioSourceId)) {
                                mTransientMic.resetCurrentMic();
                            }
                        }

                        if (mTransientMic.isMicInUse() && !mCurrentMicInfo.isMicInUse()) {
                            requestMic(mTransientMic.getAudioSourceId(),
                                    mTransientMic.getDispatcher(), mTransientMic.getUserId());
                            mTransientMic.resetCurrentMic();
                        }
                    } else {
                        mDLog.i(DLog.LOG_ID_AUDIOMICSERVICE_35);
                    }
                } else {
                    mDLog.i(DLog.LOG_ID_AUDIOMICSERVICE_36);
                }
            } finally {
                mAudioMicServiceLock.unlock();
            }
        }

        /**
         * Set Transient, switches on\off possibility of transient mic release
         * @see HAC-109, HAC-203
         *
         * @param audioSourceId of the application,
         * @param state         what status of transient is to set (true\false)
         */
        @Override
        public void setTransient(int audioSourceId, boolean state) {
            mDLog.d(DLog.LOG_ID_AUDIOMICSERVICE_46, audioSourceId, state);
            try {
                mAudioMicServiceLock.lock();
                if (verifyAudioSourceId(audioSourceId)) {
                    mTransientStatusMap.put(audioSourceId, state);
                    if (!state && mTransientMic.getAudioSourceId() == audioSourceId) {
                        mTransientMic.resetCurrentMic();
                    }
                } else {
                    mDLog.w(DLog.LOG_ID_AUDIOMICSERVICE_47);
                }
            } finally {
                mAudioMicServiceLock.unlock();
            }
        }
    };
}
