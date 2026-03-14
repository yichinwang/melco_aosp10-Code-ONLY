/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    AapAudioFocusManager.java
/// @brief    AapAudioFocusManager.
/// @details  Manage audio focus.
/// @version 1.0
/// @author  guoxin
/// @date    2018-06-08
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-08               guoxin         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.aap.audiofocus;

import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.Process;
import android.os.SystemClock;

import com.google.android.projection.protocol.GalReceiver;
import com.google.android.projection.protocol.GalVerificationVendorExtension;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.audio.AapAudioManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.sink.GalIntegration;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.bluetooth.AapBluetoothManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.video.AapVideoManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceChangeNotify;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.common.AapConfig;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth.BluetoothConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.AapController;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;

import java.util.LinkedList;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/**
 * An example of how to handle audio focus transitions and handling audio
 * requests from the phone.
 */
public class AapAudioFocusManager implements ResourceChangeNotify {

    private static final String TAG = AapAudioFocusManager.class.getSimpleName();
    private static final String UNSOLICITED = "unsolicited";
    private static final String AUDIO_ID = "audio_id";
    private static final int SLEEP_500 = 500;
    private static final int SLEEP_200 = 200;
    private static final int AAP_FADE_TIME = 100;
    public static final int AAP_FADE_VOLUME_DUCK = -10;
    public static final int AAP_FADE_VOLUME_UNDUCK = 0;
    private static final int REQUEST_WAIT_TIME_MS = 100;
    private static final int AA_FADE_VOLUME_DUCK_MAX = -100;

    // Following state defined in AudioModeManager.
    // Audio source is playing audio.
    public static final int AUDIOSOURCE_STATE_PLAY = 0;

    // Audio source is paused
    public static final int AUDIOSOURCE_STATE_PAUSE = 1;

    private GalIntegration mGal;
    private static AapAudioFocusManager mAapAudioFocusManager;
    private AapBluetoothManager mAapBluetoothManager = null;
    private ResourceManager mResourceManager;
    private AapController mAapController;
    private AapVideoManager mAapVideoManager;
    private FocusState mCurrentState;
    private FocusState mLastState;
    private final ConcurrentLinkedQueue<FocusRequest> mFocusQue
        = new ConcurrentLinkedQueue<FocusRequest>();
    private HandleFocusThread mHandleFocusThread = null;
    private FocusRequest mWaitFocusRequest = null;
    private static BluetoothConst.BtPhoneStatus mPhoneStatus
        = BluetoothConst.BtPhoneStatus.PHONE_STATUS_IDLE;
    private static BluetoothConst.BtPhoneStatus mBtPhoneStatus
        = BluetoothConst.BtPhoneStatus.PHONE_STATUS_IDLE;
    private int mMdRequestFocusIndex = 0;
    private boolean mIsWaitPhoneStatus = false;
    private boolean mIsSelfPhoneCallSkiped = false;
    private boolean mIsVrInterruptMedia = false;
    private boolean mIsWaitPowerOn = false;
    private Handler mOnstopReleaseFocusHandler = null;
    private Object mLock = new Object();
    private final Semaphore mVrInPoweroffSemaphore = new Semaphore(0);
    private boolean mIsPhoneStarted = false;
    private boolean mIsHandleVrFocus = false;
    private boolean mIsMuteBySelf = false;
    private boolean mIsTomTomNaviPlay = false;
    private boolean mIsShowBeforeNatvieVr = false;
    private boolean mIsNatvieVrStarted = false;
    private boolean mCallState = false;
    private boolean mIsSendPasueKey = false;
    private boolean mIsNeedUnduckAfterVrGain = false;
    private boolean mIsScreenOff = false;
    private boolean mIsPowerOff = false;
    private boolean mIsPowerOffConfirmOn = false;
    private boolean mIsCheckSourceChanged = false;
    ResourceConst.AudioId mLastSourceId = ResourceConst.AudioId.NO_APP;

    private AapBluetoothManager.PhoneCallStatusListener mPhoneCallStatusListener
        = new AapBluetoothManager.PhoneCallStatusListener() {
            @Override
            public void notifyImsPhoneStatus(
                BluetoothConst.BtPhoneStatus phoneStatus) {
                LogUtil.info(TAG, "notifyImsPhoneStatus phoneStatus:" + phoneStatus);
                LogUtil.info(TAG, "Ims phone:" + phoneStatus
                    + " bt phone:" + mBtPhoneStatus
                    + " handle vr:" + mIsHandleVrFocus);
                mPhoneStatus = phoneStatus;
                if (mPhoneStatus == BluetoothConst.BtPhoneStatus.PHONE_STATUS_ACTIVE
                    && mBtPhoneStatus == BluetoothConst.BtPhoneStatus.PHONE_STATUS_ACTIVE) {
                    if (!mIsHandleVrFocus) {
                        mIsHandleVrFocus = true;
                        sendPhoneInterruptStart();
                    }
                } else {
                    if (mIsHandleVrFocus) {
                        sendPhoneInterruptEnd();
                        mIsHandleVrFocus = false;
                    }
                }
            }

            @Override
            public void notifyBtPhoneStatus(
                BluetoothConst.BtPhoneStatus phoneStatus) {
                LogUtil.info(TAG, "Bt phone:" + phoneStatus
                    + " ims phone:" + mPhoneStatus
                    + " handle vr:" + mIsHandleVrFocus);
                mBtPhoneStatus = phoneStatus;
                if (mPhoneStatus == BluetoothConst.BtPhoneStatus.PHONE_STATUS_ACTIVE
                    && mBtPhoneStatus == BluetoothConst.BtPhoneStatus.PHONE_STATUS_ACTIVE) {
                    if (!mIsHandleVrFocus) {
                        mIsHandleVrFocus = true;
                        sendPhoneInterruptStart();
                    }
                }
                boolean isVrRunningInPowerOff = StateManager.getInstance()
                    .getVrRunningInPowerOffState();
                LogUtil.info(TAG, "notifyBtPhoneStatus isVrRunningInPowerOff:" + isVrRunningInPowerOff);
                if (mBtPhoneStatus == BluetoothConst.BtPhoneStatus.PHONE_STATUS_IDLE
                    && isVrRunningInPowerOff
                    && !mAapBluetoothManager.isCurrentDeviceCalling()) {
                    if (mResourceManager != null) {
                        mResourceManager.phoneCallStateChanged(
                            ResourceConst.PhoneStatus.STATUS_OFF);
                    }
                    StateManager.getInstance().setVrRunningInPowerOffState(false);
                    if (mIsHandleVrFocus) {
                        sendPhoneInterruptEnd();
                        mIsHandleVrFocus = false;
                    }
                }
            }
        };


    /**
     * update phone call status.
     */
    public static synchronized void updateImsPhoneStatus(
        BluetoothConst.BtPhoneStatus phoneStatus) {
        LogUtil.info(TAG, "updateImsPhoneStatus phoneStatus:" + phoneStatus);
        mPhoneStatus = phoneStatus;
    }

    /**
     * update phone call status.
     */
    public static synchronized void updateBtPhoneStatus(
        BluetoothConst.BtPhoneStatus phoneStatus) {
        LogUtil.info(TAG, "updateBtPhoneStatus phoneStatus:" + phoneStatus);
        mBtPhoneStatus = phoneStatus;
    }

    /**
     * Notify BT phone state.
     */
    public void notifyPhoneCallState(boolean callstate) {
        LogUtil.info(TAG, "notifyPhoneCallState callstate:" + callstate);
        mCallState = callstate;
    }

    private void sendPhoneInterruptStart() {
        mIsPhoneStarted = true;
        int mdCurrentFocusState = StateManager.getInstance().getMdCurrentFocusState();
        LogUtil.info(TAG, "sendPhoneInterruptStart, the md curr state:" + mdCurrentFocusState);
        if (mdCurrentFocusState == FocusStateType.AUDIO_FOCUS_STATE_GAIN_TRANSIENT) {
            StateManager.getInstance().setGainTransientBeforePhone(true);
        }
        boolean isReqNaviInGainTransient = StateManager.getInstance().isReqNaviInGainTransient();
        synchronized (mLock) {
            if (StateManager.getInstance().getVrFocusState()) {
                removeDelayFocusMessage(AapConfig.VR_FOCUS_RELEASE_DELAY);
                // CACDF-30714 modify leaking out FM sound
                SystemClock.sleep(SLEEP_200);
                int result = mResourceManager.requestAudioFocus(
                    ResourceConst.AudioFocusRequest.AUDIOFOCUS_VR_RELEASE);
                LogUtil.info(TAG,"Request Hu release success result:" + result);
                LogUtil.info(TAG,"sendPhoneInterruptStart mIsVrInterruptMedia:"
                    + mIsVrInterruptMedia);
                if (mIsVrInterruptMedia) {
                    mIsVrInterruptMedia = false;
                    StateManager.getInstance().setMediaFocusState(true);
                }
            } else {
                LogUtil.info(TAG,"notifyPhoneStatus already release VR focus");
            }
            if (isReqNaviInGainTransient
                && StateManager.getInstance().getNaviFocusState()) {
                LogUtil.info(TAG, "Unduck max and release navi focus");
                removeDelayFocusMessage(AapConfig.NAVI_FOCUS_RELEASE_DELAY);
                SystemClock.sleep(SLEEP_200);
                unduckAudio();
                StateManager.getInstance().setReqNaviInGainTransient(false);
            }
        }
        FocusRequest focusRequest = new FocusRequest();
        StateManager.getInstance().setVrFocusState(false);
        focusRequest.huRequest =
                ResourceConst.AudioFocusNotify.AUDIOFOCUS_PHONE_INTERRUPT_START;
        focusRequest.isMdRequest = false;
        focusRequest.reqIndex = 0;
        focusRequest.selfAudioId = ResourceConst.AudioId.PROJECTION_AAP_MEDIA;
        focusRequest.causeAudioId = ResourceConst.AudioId.NATIVE_HIGHPRIORITY;
        mFocusQue.offer(focusRequest);
    }

    private void sendPhoneInterruptEnd() {
        FocusRequest focusRequest = new FocusRequest();
        if (mIsPhoneStarted) {
            focusRequest.huRequest =
                    ResourceConst.AudioFocusNotify.AUDIOFOCUS_PHONE_INTERRUPT_END;
            focusRequest.isMdRequest = false;
            focusRequest.reqIndex = 0;
            focusRequest.selfAudioId = ResourceConst.AudioId.PROJECTION_AAP_MEDIA;
            focusRequest.causeAudioId = ResourceConst.AudioId.NATIVE_HIGHPRIORITY;
            mFocusQue.offer(focusRequest);
        }
        mIsPhoneStarted = false;
    }

    /**
     * Start  Handle Focus thread.
     */
    public void startHandleFocusThread() {
        LogUtil.verbose(TAG, "startHandleFocusThread is invoke!");
        if (mHandleFocusThread != null) {
            stopHandleFocusThread();
        }
        mHandleFocusThread = new HandleFocusThread();
        mHandleFocusThread.start();
    }

    /**
     * Stop Handle Focus thread.
     */
    public void stopHandleFocusThread() {
        LogUtil.verbose(TAG, "stopHandleFocusThread is invoke!");
        if (mHandleFocusThread != null) {
            try {
                mHandleFocusThread.finishFocusThread();
                mHandleFocusThread.join();
            } catch (InterruptedException exception) {
                exception.printStackTrace();
                LogUtil.info(TAG, "stopHandleFocusThread InterruptedException");
                Thread.currentThread().interrupt();
            }
            mHandleFocusThread = null;
        }
    }

    public class HandleFocusThread extends Thread {
        private boolean handleFocusFlag = true;

        public void finishFocusThread() {
            handleFocusFlag = false;
        }

        @Override
        public void run() {
            LogUtil.verbose(TAG, "HandleFocusThread run");
            Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO);
            while (handleFocusFlag && !Thread.currentThread().isInterrupted()) {
                while (!mFocusQue.isEmpty()) {
                    FocusRequest focusRequest = mFocusQue.poll();
                    boolean isMdRequest = focusRequest.isMdRequest;
                    int reqIndex = focusRequest.reqIndex;

                    LogUtil.info(TAG, "Handler isMdRequest:" + isMdRequest
                        + " reqIndex:" + reqIndex);
                    FocusState next = null;
                    if (isMdRequest) {
                        next = mCurrentState.doMdReqActionAndGetNextState(
                               mLastState, focusRequest.mdRequest);
                    } else {
                        HuReqAction huReqAction = new HuReqAction();
                        huReqAction.setLastState(mLastState);
                        huReqAction.setEvent(focusRequest.huRequest);
                        huReqAction.setSelfAudioId(focusRequest.selfAudioId);
                        huReqAction.setCauseAudioId(focusRequest.causeAudioId);
                        next = mCurrentState.doHuReqActionAndGetNextState(huReqAction);
                    }
                    if (next != null) {
                        transitToState(next, isMdRequest, reqIndex);
                    }
                }
                try {
                    Thread.sleep(AapConfig.SLEEP_10);
                } catch (InterruptedException exception) {
                    LogUtil.verbose(TAG, "HandleFocusThread InterruptedException:"
                        + exception.toString());
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    /**
     * Get the audio focus manager instance.
     */
    public static synchronized AapAudioFocusManager getInstance() {
        if (mAapAudioFocusManager == null) {
            mAapAudioFocusManager = new AapAudioFocusManager();
        }
        return mAapAudioFocusManager;
    }

    private AapAudioFocusManager() {
    }

    /**
     * shut Down audio focus manager.
     */
    public void releaseResource() {
        mMdRequestFocusIndex = 0;
        stopHandleFocusThread();
        if (mResourceManager != null) {
            mResourceManager.unregisterResourceNotify(this);
        }
        boolean vrFocusState = StateManager.getInstance().getVrFocusState();
        boolean naviFocusState = StateManager.getInstance().getNaviFocusState();
        boolean micFocusState = StateManager.getInstance().getMicFocusState();
        if (vrFocusState) {
            LogUtil.info(TAG,"releaseResource vr.");
            requestHuReleaseVrDelay();
        }
        if (naviFocusState) {
            LogUtil.info(TAG,"releaseResource navi.");
            requestHuReleaseNaviDelay();
        }
        if (micFocusState) {
            LogUtil.info(TAG,"releaseResource mic.");
            requestHuReleaseMicFocus();
        }
        if (StateManager.getInstance().getDuckAudioState()) {
            StateManager.getInstance().setDuckAudioState(false);
            unduckAudio();
        }
        if (mAapBluetoothManager != null) {
            mAapBluetoothManager.unRegisterPhoneCallStatusListener();
        }
        if (mOnstopReleaseFocusHandler != null
            && mOnstopReleaseFocusHandler.getLooper() != null) {
            LogUtil.info(TAG,"releaseResource onstop release handler looper.");
            mOnstopReleaseFocusHandler.getLooper().quit();
            mOnstopReleaseFocusHandler = null;
        }
        boolean isPowerOffDelay =
                StateManager.getInstance().getPowerOffDelayState();
        boolean isVrRunningInPowerOff = StateManager.getInstance()
            .getVrRunningInPowerOffState();
        LogUtil.info(TAG, "Disconnect release isVrRunningInPowerOff:"
            + isVrRunningInPowerOff
            + " isPowerOffDelay:" + isPowerOffDelay);
        if (isPowerOffDelay) {
            LogUtil.info(TAG, "Disconnect  release in delay power off, remove first");
            removePowerOffDelayMessage(AapConfig.POWER_OFF_RELEASE_DELAY);
        }

        StateManager.getInstance().resetAllState();
        if (mIsVrInterruptMedia) {
            LogUtil.info(TAG, "releaseResource reset mIsVrInterruptMedia flag");
            mIsVrInterruptMedia = false;
        }
        mIsMuteBySelf = false;
        mIsSendPasueKey = false;
        mIsShowBeforeNatvieVr = false;
        mIsNatvieVrStarted = false;
        mIsTomTomNaviPlay = false;
        mIsNeedUnduckAfterVrGain = false;
        mIsCheckSourceChanged = false;
    }

    /**
     * Save the state.
     */
    public void transitToState(FocusState next, boolean isMdReq, int reqIndex) {
        LogUtil.info(TAG, "transitToState next:" + next + " isMdReq:" + isMdReq);
        mCurrentState.exitState();
        mLastState = mCurrentState;
        mCurrentState = next;
        mCurrentState.enterState(isMdReq, reqIndex);
    }

    /**
     * Init manager.
     */
    public void init(GalIntegration gal, ResourceManager rm) {
        LogUtil.info(TAG,"Init  aap audio focus manager start.");
        mGal = gal;
        mResourceManager = rm;
        mAapController = AapController.getInstance();
        mAapBluetoothManager = AapBluetoothManager.getInstance();
        mAapBluetoothManager.registerPhoneCallStatusListener(mPhoneCallStatusListener);
        mAapVideoManager = AapVideoManager.getInstance();
        startHandleFocusThread();
        mCurrentState = LossFocusState.getInstance();
        mLastState = LossFocusState.getInstance();
        startOnstopReleaseFocusThread();
        if (mResourceManager != null) {
            mResourceManager.registerResourceNotify(this);
        }
        LogUtil.info(TAG,"Init  aap audio focus manager end.");
    }

    private class FocusRequest {
        public ResourceConst.AudioFocusNotify huRequest;
        public int mdRequest;
        public int reqIndex;
        public boolean isMdRequest;
        public ResourceConst.AudioId selfAudioId;
        public ResourceConst.AudioId causeAudioId;
    }

    /**
     * Handle audio focus request.
     */
    private synchronized void handleAudioFocusRequest(int request,
        boolean isMdRequest, int requestIndex) {
        LogUtil.info(TAG,"Handle audio focus request form MD.   Request is " + request);
        FocusRequest focusRequest = new FocusRequest();
        focusRequest.mdRequest = request;
        focusRequest.isMdRequest = isMdRequest;
        focusRequest.reqIndex = requestIndex;
        mFocusQue.offer(focusRequest);
    }

    /**
     * Judge the music playing state.
     */
    private boolean isMusicPlaying() {
        boolean result = false;
        if (mAapController != null) {
            int musicStatus = mAapController.getMusicStatus();
            boolean isMediaStart = StateManager.getInstance().isMediaStart();
            LogUtil.info(TAG,"isMusicPlaying  musicStatus: " + musicStatus
                + " isMediaStart:" + isMediaStart);
            if ((musicStatus == DeviceMirrorConst.MusicStatus.MUSIC_STATUS_PLAYING.ordinal()) || isMediaStart) {
                result = true;
            }
        }
        return result;
    }

    @Override
    public void cpAudioFocusGained(ResourceConst.AudioId causeAudioId) {
        // do nothing.
    }

    /**
     * Notify Projection Application screen focus has been changed.
     * @param audioId current audio.
     * @param focusChange lose audio focus type.
     */
    @Override
    public void audioFocusChangedTo(ResourceConst.AudioId selfAudioId,
            ResourceConst.AudioId causeAudioId,
            ResourceConst.AudioFocusNotify focusChange, boolean isHfpCall) {
        LogUtil.info(TAG, "audioFocusChangedTo Hu audio focus change"
            + " selfAudioId is "  + selfAudioId
            + " causeAudioId is " + causeAudioId);
        LogUtil.info(TAG, " focusChange is " + focusChange
            + " isHfpCall:" + isHfpCall
            + " mPhoneStatus:" + mPhoneStatus);
        FocusRequest focusRequest = new FocusRequest();
        focusRequest.huRequest = focusChange;
        focusRequest.isMdRequest = false;
        focusRequest.reqIndex = 0;
        focusRequest.causeAudioId = causeAudioId;
        focusRequest.selfAudioId = selfAudioId;
        LogUtil.info(TAG,"audioFocusChangedTo mIsVrInterruptMedia:" + mIsVrInterruptMedia
            + " mIsSendPasueKey:" + mIsSendPasueKey);
        if (causeAudioId == ResourceConst.AudioId.NATIVE_HIGHPRIORITY) {
            if (mBtPhoneStatus == BluetoothConst.BtPhoneStatus.PHONE_STATUS_ACTIVE
                || isHfpCall) {
                LogUtil.info(TAG,"audioFocusChangedTo phone is active return!");
                return;
            }
        }
        if (focusChange == ResourceConst.AudioFocusNotify.AUDIOFOCUS_LOSS) {
            LogUtil.info(TAG,"audioFocusChangedTo loss focus stop audiotrack "
                + " mBtPhoneStatus:" + mBtPhoneStatus);
            stopAudioTrack();
            if (mIsVrInterruptMedia) {
                LogUtil.info(TAG, "Hu change source interrupt Vr delay interrupt media");
                mIsVrInterruptMedia = false;
            }
            if (mBtPhoneStatus == BluetoothConst.BtPhoneStatus.PHONE_STATUS_ACTIVE
                && selfAudioId == ResourceConst.AudioId.PROJECTION_AAP_VR) {
                LogUtil.info(TAG, "BT phone interrupt AA VR");
                focusRequest.huRequest =
                        ResourceConst.AudioFocusNotify.AUDIOFOCUS_PHONE_INTERRUPT_START;
                focusRequest.isMdRequest = false;
                focusRequest.reqIndex = 0;
                focusRequest.selfAudioId = ResourceConst.AudioId.PROJECTION_AAP_MEDIA;
                focusRequest.causeAudioId = ResourceConst.AudioId.NATIVE_HIGHPRIORITY;
            }
        }
        if (focusChange == ResourceConst.AudioFocusNotify.AUDIOFOCUS_LOSS
            && (selfAudioId == ResourceConst.AudioId.PROJECTION_CARPLAY_MEDIA
            || selfAudioId == ResourceConst.AudioId.PROJECTION_CARLIFE_MEDIA)) {
            LogUtil.info(TAG, "audioFocusChangedTo " + selfAudioId
                + " interrupt AA, media focus loss return");
            return;
        }
        if (focusChange == ResourceConst.AudioFocusNotify.AUDIOFOCUS_LOSS_TRANSIENT) {
            if (causeAudioId == ResourceConst.AudioId.NATIVE_POWER_CHANGE) {
                if (mAapController != null) {
                    if (isMusicPlaying()) {
                        LogUtil.info(TAG,"audioFocusChangedTo loss focus by PowerOff, send pause key to MD");
                        mIsSendPasueKey = true;
                        mAapController.sendMediaPauseKey(true);
                        mAapController.sendMediaPauseKey(false);
                    } else {
                        LogUtil.info(TAG,"audioFocusChangedTo loss focus by PowerOff, music isn't playing, do nothing");
                    }
                    return;
                }
            }
        }
        if (focusChange == ResourceConst.AudioFocusNotify.AUDIOFOCUS_GAIN) {
            if (mAapController != null) {
                mAapController.updateAapMediaMetaData();
            }
            if (causeAudioId == ResourceConst.AudioId.NATIVE_POWER_CHANGE) {
                if (mAapController != null && mIsSendPasueKey) {
                    LogUtil.info(TAG,"audioFocusChangedTo get focus by PowerOn, send play key to MD");
                    mIsSendPasueKey = false;
                    mAapController.sendMediaPlayKey(true);
                    mAapController.sendMediaPlayKey(false);
                }
                return;
            }
        } else if (focusChange == ResourceConst.AudioFocusNotify.AUDIOFOCUS_INFORMATION_LOSS) {
            LogUtil.info(TAG,"audioFocusChangedTo Information loss by high priority");
            boolean isVrFocusReleaseDelay =
                    StateManager.getInstance().getVrReleaseFocusDelayState();
            LogUtil.info(TAG,"audioFocusChangedTo isVrFocusReleaseDelay:" + isVrFocusReleaseDelay);
            if (isVrFocusReleaseDelay) {
                removeDelayFocusMessage(AapConfig.VR_FOCUS_RELEASE_DELAY);
                StateManager.getInstance().setVrReleaseFocusDelayState(false);
            }
            if (mIsVrInterruptMedia) {
                mIsVrInterruptMedia = false;
                StateManager.getInstance().setMediaFocusState(true);
            }
            StateManager.getInstance().setVrFocusState(false);
            focusRequest.huRequest =
                    ResourceConst.AudioFocusNotify.AUDIOFOCUS_INFORMATION_LOSS;
            focusRequest.isMdRequest = false;
            focusRequest.reqIndex = 0;
            focusRequest.selfAudioId = ResourceConst.AudioId.PROJECTION_AAP_MEDIA;
            focusRequest.causeAudioId = ResourceConst.AudioId.NATIVE_HIGHPRIORITY;
        }
        mFocusQue.offer(focusRequest);
    }

    /**
     * request media again.
     *
     */
    @Override
    public void onDenyStateChange() {
    }

    @Override
    public void audioSourceStateChanged(
        ResourceConst.AudioId sourceId, int audioSourceState, boolean isTaAudio) {
        boolean  isReqNaviInGainTransient = StateManager.getInstance().isReqNaviInGainTransient();
        boolean  naviFocusState = StateManager.getInstance().getNaviFocusState();
        LogUtil.info(TAG, "audioSourceStateChanged sourceId " + sourceId
            + " naviFocusState:" + naviFocusState
            + " isReqNaviInGainTransient:" + isReqNaviInGainTransient
            + " mIsCheckSourceChanged:" + mIsCheckSourceChanged);
        if (!mIsCheckSourceChanged
            && (sourceId == ResourceConst.AudioId.NATIVE_MEDIA)
            && (sourceId != ResourceConst.AudioId.PROJECTION_AAP_MEDIA)) {
            mIsCheckSourceChanged = true;
            if (isReqNaviInGainTransient && naviFocusState) {
                LogUtil.info(TAG, "release special Navi when media source changed");
                reqHuAudioFocus(
                    ResourceConst.AudioFocusRequest.AUDIOFOCUS_NAVI_RELEASE);
            }
        }

        boolean isRealNavi = StateManager.getInstance().isRealNavi();
        LogUtil.info(TAG, "audioSourceStateChanged isRealNavi " + isRealNavi
            + " mLastSourceId:" + mLastSourceId);
        if (mLastSourceId == ResourceConst.AudioId.PROJECTION_AAP_MEDIA
            && sourceId == ResourceConst.AudioId.NATIVE_MEDIA) {
            if (isRealNavi && naviFocusState) {
                LogUtil.info(TAG, "relase real Navi");
                reqHuAudioFocus(
                    ResourceConst.AudioFocusRequest.AUDIOFOCUS_NAVI_RELEASE);
            }
        }
        mLastSourceId = sourceId;
        if (sourceId == ResourceConst.AudioId.PROJECTION_AAP_MEDIA) {
            // CACDF-25494 Update media info when getting media focus
            LogUtil.info(TAG, "Update media info when getting media focus");
            if (mAapController != null) {
                mAapController.updateAapMediaMetaData();
            }
        }
        if (ResourceConst.AudioId.NATIVE_TOMTOM_VR == sourceId
            || ResourceConst.AudioId.NATIVE_ALEXA_VR == sourceId) {
            boolean isVideoShow  = AapVideoManager.getInstance().isVideoShowing();
            LogUtil.info(TAG, "audioSourceStateChanged tomtomvr audioSourceState: " + audioSourceState
                + " isVideoShow:" + isVideoShow
                + " mIsShowBeforeNatvieVr:" + mIsShowBeforeNatvieVr);
            if (audioSourceState == AUDIOSOURCE_STATE_PLAY) {
                mIsNatvieVrStarted = true;
                if (isVideoShow) {
                    mIsShowBeforeNatvieVr = true;
                }
            } else {
                mIsNatvieVrStarted = false;
                if (mIsShowBeforeNatvieVr) {
                    mIsShowBeforeNatvieVr = false;
                    if (mAapController != null && !isVideoShow) {
                        mAapController.showMirrorHmi(DeviceMirrorConst.HmiLastMode.MIRROR_DEFAULT);
                    }
                }
            }
        }
        if (ResourceConst.AudioId.NATIVE_TOMTOM_NAVI == sourceId && mResourceManager != null) {
            boolean mediaFocusState = StateManager.getInstance().getMediaFocusState();
            boolean hasFocus = mResourceManager.getAaLastAudioFocusState();
            int vrSessionState = StateManager.getInstance().getVoiceSessionState();
            LogUtil.info(TAG, "audioSourceStateChanged tomtom Navi audioSourceState: " + audioSourceState
                + " mediaFocusState:" + mediaFocusState
                + " hasFocus:" + hasFocus
                + " vrSessionState:" + vrSessionState);
            if (audioSourceState == AUDIOSOURCE_STATE_PLAY) {
                mIsTomTomNaviPlay = true;
            } else {
                mIsTomTomNaviPlay = false;
            }
            if (hasFocus) {
                if (audioSourceState == AUDIOSOURCE_STATE_PLAY) {
                    if (vrSessionState == GalReceiver.VOICE_RECOGNITION_STATE_STARTED) {
                        mResourceManager.cancelInterrupt();
                    } else {
                        LogUtil.info(TAG, "TomTom play, set duck audio AAP_FADE_VOLUME_UNDUCK");
                        StateManager.getInstance().setDuckAudioState(true);
                        duckAudio(AAP_FADE_VOLUME_UNDUCK);
                    }
                } else {
                    boolean isDuck = StateManager.getInstance().getDuckAudioState();
                    LogUtil.info(TAG, "TomTom stop, set unduck audio isDuck:" + isDuck);
                    if (isDuck) {
                        StateManager.getInstance().setDuckAudioState(false);
                        unduckAudio();
                    }
                }
            }
            if (!mediaFocusState) {
                LogUtil.info(TAG, "TomTom change when mediaFocusState is false, do not send focus to MD");
                return;
            }
            FocusRequest focusRequest = new FocusRequest();
            focusRequest.isMdRequest = false;
            focusRequest.reqIndex = 0;
            focusRequest.causeAudioId = sourceId;
            focusRequest.selfAudioId = ResourceConst.AudioId.PROJECTION_AAP_MEDIA;
            if (audioSourceState == AUDIOSOURCE_STATE_PLAY) {
                focusRequest.huRequest = ResourceConst.AudioFocusNotify.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK;
                LogUtil.info(TAG, "TomTom play sends AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK to MD");
            } else {
                focusRequest.huRequest = ResourceConst.AudioFocusNotify.AUDIOFOCUS_GAIN;
                LogUtil.info(TAG, "TomTom stop ends AUDIOFOCUS_GAIN to MD");
            }
            mFocusQue.offer(focusRequest);
        }
    }

    @Override
    public void appStateChangedTo(ResourceConst.AppType appType,
                ResourceConst.AppState appState, int appValue) {
        // use to caplay/AA.
        if (appType == ResourceConst.AppType.REAR_CAMERA) {
            if (appState == ResourceConst.AppState.APP_ON) {
                AapVideoManager.getInstance().setHuVideoFocus(true);
            } else {
                AapVideoManager.getInstance().setHuVideoFocus(false);
            }
        }
    }

    @Override
    public void micFocusChangedTo(ResourceConst.MicChangeEvent event) {
        LogUtil.info(TAG, "micFocusChangedTo is " + event);
        if (event == ResourceConst.MicChangeEvent.EVENT_RELEASE_NOTIFICATION) {
            AapAudioManager.getInstance().pauseAudioRecorder();
        }
    }

    @Override
    public void cpMicFocusChangedTo(ResourceConst.MicChangeEvent event,
        ResourceConst.MicFocusRequest micId) {
    }

    @Override
    public void screenFocusChangedTo(ResourceConst.ScreenPriorityId
            screenPriorityId, boolean isUserInitiated) {
        LogUtil.info(TAG, "screenFocusChangedTo is " + screenPriorityId);
    }

    @Override
    public void screenStatusChangedTo(
            ResourceConst.ScreenStatus screenStatus) {
        LogUtil.info(TAG, "screenStatusChangedTo"
            + " screenStatus = " + screenStatus);
        if (mAapVideoManager != null) {
            if (screenStatus == ResourceConst.ScreenStatus.STATUS_OFF) {
                mAapVideoManager.setHuVideoFocus(true);
                mIsScreenOff = true;
            } else {
                mAapVideoManager.setHuVideoFocus(false);
                mIsScreenOff = false;
            }
        }
    }

    @Override
    public void uiScreenChanged(boolean isChanged) {
        boolean isVrRunningInPowerOff = StateManager.getInstance()
            .getVrRunningInPowerOffState();
        boolean isPhoneRunInPowerOff = StateManager.getInstance()
            .getPhoneRunningInPowerOffState();
        LogUtil.info(TAG, "uiScreenChanged is " + isChanged
            + " isVrRunningInPowerOff:" + isVrRunningInPowerOff
            + " isPhoneRunInPowerOff:" + isPhoneRunInPowerOff);
        if ((isVrRunningInPowerOff || isPhoneRunInPowerOff) && isChanged) {
            if (mResourceManager != null) {
                mResourceManager.phoneDisplayStateChanged(
                    ResourceConst.PhoneDisplayStatus.STATUS_OFF);
            }
        }
    }

    private static final int WAIT_VCPU_MAIN_STATUS_ON = 60;

    @Override
    public void powerStatusChangedTo(
            ResourceConst.PowerStatus powerStatus) {
        LogUtil.info(TAG, "powerStatusChangedTo"
            + " powerStatus = " + powerStatus);
        int mdCurrentFocusState = StateManager.getInstance().getMdCurrentFocusState();
        LogUtil.info(TAG, "powerStatusChangedTo"
            + " mdCurrentFocusState = " + mdCurrentFocusState
            + " mIsWaitPowerOn = " + mIsWaitPowerOn);
        if (powerStatus == ResourceConst.PowerStatus.STATUS_ON) {
            if (StateManager.getInstance().getVrRunningInPowerOffState()
                && mdCurrentFocusState == FocusStateType.AUDIO_FOCUS_STATE_GAIN_TRANSIENT
                && mIsWaitPowerOn) {
                LogUtil.info(TAG, "powerStatusChangedTo release VR in power off semaphore");
                mVrInPoweroffSemaphore.release();
            }

            if (mAapController != null) {
                mAapController.clearAaLocalIpcMediaInfo();
                mAapController.updateAapMediaMetaData();
            }
        }
        if (mAapVideoManager != null) {
            if (powerStatus == ResourceConst.PowerStatus.STATUS_OFF) {
                mAapVideoManager.setHuVideoFocus(true);
                mIsPowerOff = true;
            } else {
                mAapVideoManager.setHuVideoFocus(false);
                mIsPowerOff = false;
            }
        }
    }

    @Override
    public void powerOffConfirmChangedTo(
        ResourceConst.PowerOffConfirmStatus status) {
        LogUtil.info(TAG, "powerOffConfirmChangedTo"
            + " status = " + status);
        if (status == ResourceConst.PowerOffConfirmStatus.STATUS_ON) {
            mIsPowerOffConfirmOn = true;
            if (mAapController != null) {
                LogUtil.info(TAG, "powerOffConfirmChangedTo STATUS_ON quitAapDisplayActivity");
                mAapController.quitAapDisplayActivity();
            }
        } else {
            mIsPowerOffConfirmOn = false;
        }
    }

    @Override
    public void alexaDisplayCardStatusChangedTo(boolean displayCardStatus) {
        LogUtil.info(TAG, "alexaDisplayCardStatusChangedTo"
            + "Status = " + displayCardStatus);
        if (mAapVideoManager != null) {
            LogUtil.info(TAG, "mIsScreenOff = " + mIsScreenOff
                + " mIsPowerOff = " + mIsPowerOff
                + " mIsPowerOffConfirmOn = " + mIsPowerOffConfirmOn);
            if (mIsScreenOff || mIsPowerOff || mIsPowerOffConfirmOn) {
                LogUtil.info(TAG, "Ignore alexadisplaycard off "
                    + "When ScreenOff/PowerOff/PowerOffConfirmOn");
                return;
            } else {
                mAapVideoManager.alexaDisplayCardStatusChangedTo(displayCardStatus);
            }
        }
    }

    @Override
    public void vehiclePowerModeChangedTo(boolean powerMode) {
        // do nothing.
    }

    @Override
    public void initLocalLastAudioSource(ResourceConst.AudioId audioId, boolean isForConnect) {
        // do nothing.
    }

    @Override
    public void entertainmentMuteStateChangedTo(int state) {
        LogUtil.info(TAG, "entertainmentMuteStateChangedTo"
            + " state = " + state);
        int playState = DeviceMirrorConst.MusicStatus.MUSIC_STATUS_NOT_START.ordinal();
        boolean hasFocus = false;
        if (mAapController != null && mResourceManager != null) {
            playState = mAapController.getMusicStatus();
            hasFocus = mResourceManager.getAaLastAudioFocusState();
            LogUtil.info(TAG, "entertainmentMuteStateChangedTo"
                + " playState: " + playState
                + " hasFocus: " + hasFocus
                + " mIsMuteBySelf: " + mIsMuteBySelf);
            if (playState == DeviceMirrorConst.MusicStatus.MUSIC_STATUS_PLAYING.ordinal()
                && state == AapConfig.MUTE_STATE_ON
                && hasFocus) {
                mIsMuteBySelf = true;
                mAapController.sendMediaPauseKey(true);
                mAapController.sendMediaPauseKey(false);
            } else if (playState == DeviceMirrorConst.MusicStatus.MUSIC_STATUS_PAUSED.ordinal()
                && state == AapConfig.MUTE_STATE_OFF
                && hasFocus
                && mIsMuteBySelf) {
                mIsMuteBySelf = false;
                mAapController.sendMediaPlayKey(true);
                mAapController.sendMediaPlayKey(false);
            }
        }
    }

    @Override
    public void lastAudioBta() {
        LogUtil.info(TAG, "lastAudioBta mAapController  is null: " + (mAapController == null));
        if (mAapController != null) {
            mAapController.clearAaLocalIpcMediaInfo();
        }
    }

    /**
     * Request audio focus from HU.
     */
    public boolean reqHuAudioFocus(ResourceConst.AudioFocusRequest requestHuFocus) {
        LogUtil.info(TAG, "requestHuFocus is " + requestHuFocus);
        synchronized (mLock) {
            int result = ResourceConst.AudioFocusReqResult
                            .AUDIOFOCUS_REQUEST_GRANTED.ordinal();
            boolean isSuccess = false;
            boolean mediaFocusState = StateManager.getInstance().getMediaFocusState();
            boolean vrFocusState = StateManager.getInstance().getVrFocusState();
            boolean naviFocusState = StateManager.getInstance().getNaviFocusState();
            boolean isVrFocusReleaseDelay =
                    StateManager.getInstance().getVrReleaseFocusDelayState();
            boolean isNaviFocusReleaseDelay =
                    StateManager.getInstance().getNaviReleaseFocusDelayState();
            boolean isPowerpffDelay =
                    StateManager.getInstance().getPowerOffDelayState();
            LogUtil.info(TAG, "requestHuFocus is " + requestHuFocus
                + " isVrFocusReleaseDelay:" + isVrFocusReleaseDelay);
            LogUtil.info(TAG, "requestHuFocus isNaviFocusReleaseDelay:" + isNaviFocusReleaseDelay
                + " mIsVrInterruptMedia:" + mIsVrInterruptMedia);
            LogUtil.info(TAG, "requestHuFocus isPowerpffDelay:" + isPowerpffDelay
                + " naviFocusState:" + naviFocusState
                + " vrFocusState:" + vrFocusState
                + " mediaFocusState:" + mediaFocusState);

            if (requestHuFocus == ResourceConst.AudioFocusRequest.AUDIOFOCUS_MEDIA_GAIN) {
                if (mIsVrInterruptMedia) {
                    mIsVrInterruptMedia = false;
                    StateManager.getInstance().setMediaFocusState(true);
                    LogUtil.info(TAG,"Request Media in VR interrupt Meida, reset media interrupt flag.");
                    return true;
                }
                if (!mediaFocusState) {
                    if (mBtPhoneStatus == BluetoothConst.BtPhoneStatus.PHONE_STATUS_IDLE) {
                        result = mResourceManager.requestAudioFocus(requestHuFocus);
                        if (result == ResourceConst.AudioFocusReqResult
                            .AUDIOFOCUS_REQUEST_GRANTED.ordinal()) {
                            LogUtil.info(TAG,"Request Hu media audio focus success.");
                            if (isVrFocusReleaseDelay) {
                                removeDelayFocusMessage(AapConfig.VR_FOCUS_RELEASE_DELAY);
                                SystemClock.sleep(SLEEP_500);
                                int ret = mResourceManager.requestAudioFocus(
                                    ResourceConst.AudioFocusRequest.AUDIOFOCUS_VR_RELEASE);
                                if (result == ResourceConst.AudioFocusReqResult
                                    .AUDIOFOCUS_REQUEST_GRANTED.ordinal()) {
                                    StateManager.getInstance().setVrFocusState(false);
                                    LogUtil.info(TAG,"Request Media in delay vr, release vr success.");
                                }
                                handleVrRunningInPoweroff(true);
                            }
                            isSuccess = true;
                            StateManager.getInstance().setMediaFocusState(true);
                            LogUtil.info(TAG,"Request Hu media audio focus success update metaData.");
                            if (mAapController != null) {
                                mAapController.clearAaLocalIpcMediaInfo();
                                mAapController.updateAapMediaMetaData();
                            }
                        } else {
                            isSuccess = false;
                            StateManager.getInstance().setMediaFocusState(false);
                        }
                    } else {
                        LogUtil.info(TAG,"phone status is active req media focus failed return.");
                        isSuccess = false;
                        StateManager.getInstance().setMediaFocusState(false);
                    }
                } else {
                    isSuccess = true;
                    LogUtil.info(TAG, "already has AUDIOFOCUS_MEDIA_GAIN.");
                }
            } else if (requestHuFocus == ResourceConst.AudioFocusRequest.AUDIOFOCUS_VR_GAIN) {
                if (isVrFocusReleaseDelay) {
                    removeDelayFocusMessage(AapConfig.VR_FOCUS_RELEASE_DELAY);
                }
                if (isNaviFocusReleaseDelay) {
                    removeDelayFocusMessage(AapConfig.NAVI_FOCUS_RELEASE_DELAY);
                    int ret = mResourceManager.requestAudioFocus(
                        ResourceConst.AudioFocusRequest.AUDIOFOCUS_NAVI_RELEASE);
                    if (result == ResourceConst.AudioFocusReqResult
                            .AUDIOFOCUS_REQUEST_GRANTED.ordinal()) {
                        boolean isReqNaviGainTransient = StateManager.getInstance().isReqNaviInGainTransient();
                        StateManager.getInstance().setNaviFocusState(false);
                        if (StateManager.getInstance().getDuckAudioState() && !mIsNeedUnduckAfterVrGain) {
                            LogUtil.info(TAG, "request vr in delay navi, Set unduck audio");
                            StateManager.getInstance().setDuckAudioState(false);
                            AapAudioFocusManager.getInstance().unduckAudio();
                        } else if (isReqNaviGainTransient) {
                            LogUtil.info(TAG, "reqHuAudioFocus, forced release duck max!");
                            unduckAudio();
                            StateManager.getInstance().setReqNaviInGainTransient(false);
                        }
                        LogUtil.info(TAG,"Request VR in delay navi, release navi success.");
                    }
                }
                if (!vrFocusState) {
                    if (isPowerpffDelay) {
                        LogUtil.info(TAG, "VR remove power off delay handle");
                        removePowerOffDelayMessage(AapConfig.POWER_OFF_RELEASE_DELAY);
                    }
                    if (mBtPhoneStatus == BluetoothConst.BtPhoneStatus.PHONE_STATUS_IDLE) {
                        result = mResourceManager.requestAudioFocus(requestHuFocus);
                        if (result == ResourceConst.AudioFocusReqResult
                            .AUDIOFOCUS_REQUEST_GRANTED.ordinal()) {
                            LogUtil.info(TAG,"Request Hu VR audio focus success.");
                            isSuccess = true;
                            StateManager.getInstance().setVrFocusState(true);
                            if (mediaFocusState) {
                                LogUtil.info(TAG,"Request VR audio focus set media focus false.");
                                mIsVrInterruptMedia = true;
                                StateManager.getInstance().setMediaFocusState(false);
                            }
                            if (mIsNeedUnduckAfterVrGain) {
                                LogUtil.info(TAG, "requestHuFocus Set unduck audio after VR Gain");
                                mIsNeedUnduckAfterVrGain = false;
                                StateManager.getInstance().setDuckAudioState(false);
                                AapAudioFocusManager.getInstance().unduckAudio();
                            }
                        } else {
                            StateManager.getInstance().setVrFocusState(false);
                            isSuccess = false;
                        }
                    } else {
                        LogUtil.info(TAG,"phone status is active req vr focus failed return.");
                        StateManager.getInstance().setVrFocusState(false);
                        isSuccess = false;
                    }
                } else {
                    isSuccess = true;
                    LogUtil.info(TAG, "already has AUDIOFOCUS_VR_GAIN.");
                }
            } else if  (requestHuFocus == ResourceConst.AudioFocusRequest.AUDIOFOCUS_NAVI_GAIN) {
                if (isNaviFocusReleaseDelay) {
                    removeDelayFocusMessage(AapConfig.NAVI_FOCUS_RELEASE_DELAY);
                } else {
                    if (isVrFocusReleaseDelay) {
                        removeDelayFocusMessage(AapConfig.VR_FOCUS_RELEASE_DELAY);
                        int ret = mResourceManager.requestAudioFocus(
                            ResourceConst.AudioFocusRequest.AUDIOFOCUS_VR_RELEASE);
                        if (result == ResourceConst.AudioFocusReqResult
                            .AUDIOFOCUS_REQUEST_GRANTED.ordinal()) {
                            if (mIsVrInterruptMedia) {
                                LogUtil.info(TAG,"Request Navi in delay vr interrup media resume.");
                                mIsVrInterruptMedia = false;
                                StateManager.getInstance().setMediaFocusState(true);
                            }
                            StateManager.getInstance().setVrFocusState(false);
                            LogUtil.info(TAG,"Request Navi in delay vr, release vr success.");
                        }
                    }
                }
                boolean isNaviInGainTransient = StateManager.getInstance().isReqNaviInGainTransient();
                if (!naviFocusState) {
                    if (isPowerpffDelay) {
                        LogUtil.info(TAG, "Navi remove power off delay handle");
                        removePowerOffDelayMessage(AapConfig.POWER_OFF_RELEASE_DELAY);
                    }
                    result = mResourceManager.requestAudioFocus(requestHuFocus);
                    if (result == ResourceConst.AudioFocusReqResult
                        .AUDIOFOCUS_REQUEST_GRANTED.ordinal()) {
                        LogUtil.info(TAG,"Request Hu Navi audio focus success.");
                        isSuccess = true;
                        StateManager.getInstance().setNaviFocusState(true);
                        int audioFocusState = StateManager.getInstance().getMdCurrentFocusState();
                        LogUtil.info(TAG, "reqHuAudioFocus audioFocusState:" + audioFocusState
                                + " isNaviInGainTransient:" + isNaviInGainTransient);
                        if (isNaviInGainTransient) {
                            LogUtil.info(TAG, "Navi get focus ,duck max");
                            duckAudio(AA_FADE_VOLUME_DUCK_MAX);
                            return isSuccess;
                        }
                        if (audioFocusState == FocusStateType.AUDIO_FOCUS_STATE_GAIN) {
                            if (!StateManager.getInstance().getDuckAudioState()) {
                                LogUtil.info(TAG, "Set duck audio AAP_FADE_VOLUME_UNDUCK");
                                duckAudio(AAP_FADE_VOLUME_UNDUCK);
                                StateManager.getInstance().setDuckAudioState(true);
                            }
                        } else {
                            if (!StateManager.getInstance().getDuckAudioState()) {
                                LogUtil.info(TAG, "Set duck audio AAP_FADE_VOLUME_DUCK");
                                duckAudio(AAP_FADE_VOLUME_DUCK);
                                StateManager.getInstance().setDuckAudioState(true);
                            }
                        }
                    } else {
                        StateManager.getInstance().setNaviFocusState(false);
                        isSuccess = false;
                    }
                } else {
                    isSuccess = true;
                    if (isNaviInGainTransient) {
                        duckAudio(AA_FADE_VOLUME_DUCK_MAX);
                    }
                    LogUtil.info(TAG, "already has AUDIOFOCUS_NAVI_GAIN.");
                }
            } else if  (requestHuFocus == ResourceConst.AudioFocusRequest
                .AUDIOFOCUS_MEDIA_RELEASE) {
                if (mediaFocusState) {
                    StateManager.getInstance().setMediaFocusState(false);
                    result = mResourceManager.requestAudioFocus(requestHuFocus);
                } else {
                    LogUtil.info(TAG, "already release AUDIOFOCUS_MEDIA_RELEASE.");
                }
                isSuccess = true;
            } else if  (requestHuFocus == ResourceConst.AudioFocusRequest.AUDIOFOCUS_VR_RELEASE) {
                if (vrFocusState) {
                    if (isVrFocusReleaseDelay) {
                        LogUtil.info(TAG, "Vr release is in delay wait.");
                    } else {
                        LogUtil.info(TAG, "Vr release delay handle mIsVrInterruptMedia:"
                            + mIsVrInterruptMedia);
                        sendReleaseFocusDelayMessage(
                            AapConfig.VR_FOCUS_RELEASE_DELAY,
                            AapConfig.FOCUS_RELEASE_DELAY_TIME);
                    }
                } else {
                    LogUtil.info(TAG, "already release AUDIOFOCUS_VR_RELEASE.");
                }
                isSuccess = true;
            } else if  (requestHuFocus == ResourceConst.AudioFocusRequest.AUDIOFOCUS_NAVI_RELEASE) {
                boolean isReqNaviInGainTransient = StateManager.getInstance().isReqNaviInGainTransient();
                LogUtil.info(TAG, "Navi release isReqNaviInGainTransient:"
                    + isReqNaviInGainTransient
                    + " naviFocusState:" + naviFocusState);
                if (naviFocusState) {
                    if (isNaviFocusReleaseDelay) {
                        LogUtil.info(TAG, "Navi release is in delay wait.");
                    } else {
                        LogUtil.info(TAG, "Navi release delay handle.");
                        sendReleaseFocusDelayMessage(
                            AapConfig.NAVI_FOCUS_RELEASE_DELAY,
                            AapConfig.FOCUS_RELEASE_DELAY_TIME);
                    }
                } else {
                    LogUtil.info(TAG, "already release AUDIOFOCUS_NAVI_RELEASE.");
                }
                isSuccess = true;
            } else {
                LogUtil.info(TAG, "Unknown audio focus request type. Ignoring.");
            }
            // continueAudioData();
            return isSuccess;
        }
    }

    /**
     * Request Hu Release mic focus.
     *
     */
    private void requestHuReleaseMicFocus() {
        if (mResourceManager == null) {
            LogUtil.debug(TAG, "requestMicFocus mResourceManager is null");
            return;
        }
        int result = mResourceManager.requestMicFocus(ResourceConst
            .MicFocusRequest.MICFOCUS_RELEASE_ANDROIDAUTO_VR);
        LogUtil.debug(TAG, "requestMicFocus request : " + result);
        if (result == ResourceConst
            .MicFocusReqResult.MICFOCUS_REQUEST_GRANTED.ordinal()) {
            StateManager.getInstance().setMicFocusState(false);
        }
    }

    /**
     * Handle VR running in poweroff Delay.
     *
     */
    public void handleVrRunningInPoweroff(boolean keepOn) {
        boolean isVrRunningInPowerOff = StateManager.getInstance()
            .getVrRunningInPowerOffState();
        int vrSessionState = StateManager.getInstance().getVoiceSessionState();
        LogUtil.info(TAG, "handle Poweroff isVrRunningInPowerOff:"
            + isVrRunningInPowerOff
            + " vrSessionState:" + vrSessionState);
        if (isVrRunningInPowerOff && mResourceManager != null
            && vrSessionState == GalReceiver.VOICE_RECOGNITION_STATE_ENDED) {
            LogUtil.info(TAG, "handleVrRunningInPoweroff set phone status off :"
                 + " keepOn:" + keepOn);
            if (mAapBluetoothManager != null) {
                if (!mAapBluetoothManager.isCurrentDeviceCalling()) {
                    if (keepOn) {
                        mResourceManager.phoneDisplayStateChanged(
                            ResourceConst.PhoneDisplayStatus.STATUS_OFF);
                        mResourceManager.phoneCallStateChanged(ResourceConst
                            .PhoneStatus.STATUS_OFF);
                    } else {
                        mResourceManager.phoneCallStateChanged(ResourceConst
                            .PhoneStatus.STATUS_OFF);
                        mResourceManager.phoneDisplayStateChanged(
                            ResourceConst.PhoneDisplayStatus.STATUS_OFF);
                    }
                    StateManager.getInstance().setVrRunningInPowerOffState(false);
                }
            }
        }
    }

    /**
     * Request Hu Release Vr Delay.
     *
     */
    public void requestHuReleaseVrDelay() {
        LogUtil.info(TAG,"Request Hu release VR delay.");
        boolean vrFocusState = StateManager.getInstance().getVrFocusState();
        if (vrFocusState) {
            // StateManager.getInstance().setVrFocusState(false);
            if (mResourceManager != null) {
                int result = mResourceManager.requestAudioFocus(
                    ResourceConst.AudioFocusRequest.AUDIOFOCUS_VR_RELEASE);
                LogUtil.info(TAG,"Request Hu VR release delay success result:" + result
                    + " mIsVrInterruptMedia:" + mIsVrInterruptMedia);
            }
            SystemClock.sleep(AapConfig.SLEEP_100);
            StateManager.getInstance().setVrFocusState(false);
            if (mIsVrInterruptMedia) {
                mIsVrInterruptMedia = false;
                StateManager.getInstance().setMediaFocusState(true);
            }
            boolean isPowerOffDelay =
                    StateManager.getInstance().getPowerOffDelayState();
            boolean isVrRunningInPowerOff = StateManager.getInstance()
                .getVrRunningInPowerOffState();
            LogUtil.info(TAG, "Request Hu VR release isVrRunningInPowerOff:"
                + isVrRunningInPowerOff
                + " isPowerOffDelay:" + isPowerOffDelay);
            if (isPowerOffDelay) {
                LogUtil.info(TAG,"Request VR release in delay power off, remove first");
                removePowerOffDelayMessage(AapConfig.POWER_OFF_RELEASE_DELAY);
            }
            if (isVrRunningInPowerOff) {
                sendPowerOffDelayMessage(
                        AapConfig.POWER_OFF_RELEASE_DELAY, AapConfig.POWER_OFF_DELAY_TIME);
            }
        } else {
            LogUtil.info(TAG, "already release AUDIOFOCUS_VR_RELEASE.");
        }
    }

    /**
     * Request Hu Release Navi Delay.
     *
     */
    public void requestHuReleaseNaviDelay() {
        boolean naviFocusState = StateManager.getInstance().getNaviFocusState();
        boolean isNeedSendLossToMd = StateManager.getInstance().isNeedSendLossToMd();
        boolean isReqNaviInGainTransient = StateManager.getInstance().isReqNaviInGainTransient();
        LogUtil.info(TAG,"Request Hu release Navi delay naviFocusState:" + naviFocusState
            + " isNeedSendLossToMd:" + isNeedSendLossToMd
            + " isReqNaviInGainTransient:" + isReqNaviInGainTransient);
        if (naviFocusState) {
            if (isNeedSendLossToMd) {
                FocusRequest focusRequest = new FocusRequest();
                focusRequest.huRequest = ResourceConst.AudioFocusNotify.AUDIOFOCUS_LOSS;
                focusRequest.isMdRequest = false;
                focusRequest.reqIndex = 0;
                focusRequest.selfAudioId = ResourceConst.AudioId.PROJECTION_AAP_NAVI;
                focusRequest.causeAudioId = ResourceConst.AudioId.NATIVE_MEDIA;
                mFocusQue.offer(focusRequest);
                StateManager.getInstance().setNeedSendLossToMd(false);
            }
            int result = mResourceManager.requestAudioFocus(
                    ResourceConst.AudioFocusRequest.AUDIOFOCUS_NAVI_RELEASE);
            StateManager.getInstance().setNaviFocusState(false);
            if (StateManager.getInstance().getDuckAudioState()) {
                LogUtil.info(TAG, "Set unduck audio");
                StateManager.getInstance().setDuckAudioState(false);
                AapAudioFocusManager.getInstance().unduckAudio();
            }
            boolean isPowerOffDelay =
                    StateManager.getInstance().getPowerOffDelayState();
            boolean isVrRunningInPowerOff = StateManager.getInstance()
                .getVrRunningInPowerOffState();
            LogUtil.info(TAG, "Request Hu Navi release isVrRunningInPowerOff:"
                + isVrRunningInPowerOff
                + " isPowerOffDelay:" + isPowerOffDelay);
            if (isPowerOffDelay) {
                LogUtil.info(TAG,"Request Navi release in delay power off, remove first");
                removePowerOffDelayMessage(AapConfig.POWER_OFF_RELEASE_DELAY);
            }
            if (isVrRunningInPowerOff) {
                sendPowerOffDelayMessage(
                        AapConfig.POWER_OFF_RELEASE_DELAY, AapConfig.POWER_OFF_DELAY_TIME);
            }
        } else {
            LogUtil.info(TAG, "already release AUDIOFOCUS_NAVI_RELEASE.");
        }
        if (isReqNaviInGainTransient) {
            LogUtil.info(TAG, "Unduck max and reset reqNaviInGainTransient state");
            unduckAudio();
            StateManager.getInstance().setReqNaviInGainTransient(false);
        }
    }

    /**
     * Request Hu Release Navi immediately.
     *
     */
    public void releaseNaviFocusImmediately() {
        synchronized (mLock) {
            boolean naviFocusState = StateManager.getInstance().getNaviFocusState();
            boolean isRealNavi = StateManager.getInstance().isRealNavi();
            boolean isReqNaviInGainTransient = StateManager.getInstance().isReqNaviInGainTransient();
            LogUtil.info(TAG,"releaseNaviFocusImmediately naviFocusState:" + naviFocusState
                + " isReqNaviInGainTransient:" + isReqNaviInGainTransient);
            if (naviFocusState) {
                int result = mResourceManager.requestAudioFocus(
                    ResourceConst.AudioFocusRequest.AUDIOFOCUS_NAVI_RELEASE);
                LogUtil.info(TAG,"releaseNaviFocusImmediately result:" + result);
                StateManager.getInstance().setNaviFocusState(false);
                if (StateManager.getInstance().getDuckAudioState() || isReqNaviInGainTransient) {
                    LogUtil.info(TAG, "releaseNaviFocusImmediately Set unduck audio");
                    mIsNeedUnduckAfterVrGain = true;
                }
            } else {
                LogUtil.info(TAG, "already release AUDIOFOCUS_NAVI_RELEASE or not real Navi.");
            }
        }
    }

    /**
     * Send Poweroff Delay Message.
     * @param delayPowerOff .
     * @param delay time to delay.
     */
    public void sendPowerOffDelayMessage(int delayPowerOff, int delay) {
        LogUtil.info(TAG, "sendPowerOffDelayMessage delayPowerOff:"
            + delayPowerOff + " delay time:" + delay);
        StateManager.getInstance().setPowerOffDelayState(true);
        if (mOnstopReleaseFocusHandler != null) {
            mOnstopReleaseFocusHandler.sendEmptyMessageDelayed(delayPowerOff, delay);
        }
    }

    /**
     * Remove poweroff Delay Message.
     * @param delayPowerOff.
     */
    public void removePowerOffDelayMessage(int delayPowerOff) {
        boolean isPowerpffDelay =
                StateManager.getInstance().getPowerOffDelayState();
        LogUtil.info(TAG, "removePowerOffDelayMessage "
            + " isPowerpffDelay:" + isPowerpffDelay);
        if (mOnstopReleaseFocusHandler != null) {
            if (isPowerpffDelay) {
                StateManager.getInstance().setPowerOffDelayState(false);
                mOnstopReleaseFocusHandler.removeMessages(AapConfig.POWER_OFF_RELEASE_DELAY);
            }
        }
    }

    /**
     * Send Release Focus Delay Message.
     * @param delayFocus vr or navi.
     * @param delay time to delay.
     */
    public void sendReleaseFocusDelayMessage(int delayFocus, int delay) {
        LogUtil.info(TAG, "sendReleaseFocusDelayMessage delayFocus:"
            + delayFocus + " delay time:" + delay);
        if (delayFocus == AapConfig.VR_FOCUS_RELEASE_DELAY) {
            StateManager.getInstance().setVrReleaseFocusDelayState(true);
        } else if (delayFocus == AapConfig.NAVI_FOCUS_RELEASE_DELAY) {
            StateManager.getInstance().setNaviReleaseFocusDelayState(true);
        }
        if (mOnstopReleaseFocusHandler != null) {
            mOnstopReleaseFocusHandler.sendEmptyMessageDelayed(delayFocus, delay);
        }
    }

    /**
     * Remove Release Focus Delay Message.
     * @param delayFocus vr or navi.
     */
    public void removeDelayFocusMessage(int delayFocus) {
        boolean isVrFocusReleaseDelay =
                StateManager.getInstance().getVrReleaseFocusDelayState();
        boolean isNaviFocusReleaseDelay =
                StateManager.getInstance().getNaviReleaseFocusDelayState();
        LogUtil.info(TAG, "removeDelayFocusMessage "
            + " delayFocus:" + delayFocus
            + " isVrFocusReleaseDelay:" + isVrFocusReleaseDelay
            + " isNaviFocusReleaseDelay:" + isNaviFocusReleaseDelay);
        if (mOnstopReleaseFocusHandler != null) {
            if (isVrFocusReleaseDelay) {
                StateManager.getInstance().setVrReleaseFocusDelayState(false);
                mOnstopReleaseFocusHandler.removeMessages(AapConfig.VR_FOCUS_RELEASE_DELAY);
            }
            if (isNaviFocusReleaseDelay) {
                StateManager.getInstance().setNaviReleaseFocusDelayState(false);
                mOnstopReleaseFocusHandler.removeMessages(AapConfig.NAVI_FOCUS_RELEASE_DELAY);
            }
        }
    }


    private void startOnstopReleaseFocusThread() {
        new Thread() {
            public void run() {
                Looper.prepare();
                mOnstopReleaseFocusHandler = new Handler() {
                    @Override
                    public void handleMessage(Message msg) {
                        super.handleMessage(msg);
                        synchronized (mLock) {
                            int type = msg.arg1;
                            LogUtil.info(TAG, "startOnstopReleaseFocusThread action:" + msg.what);
                            switch (msg.what) {
                                case AapConfig.VR_FOCUS_RELEASE_DELAY:
                                    StateManager.getInstance()
                                        .setVrReleaseFocusDelayState(false);
                                    requestHuReleaseVrDelay();
                                    break;
                                case AapConfig.NAVI_FOCUS_RELEASE_DELAY:
                                    StateManager.getInstance()
                                            .setNaviReleaseFocusDelayState(false);
                                    requestHuReleaseNaviDelay();
                                    break;
                                case AapConfig.POWER_OFF_RELEASE_DELAY:
                                    StateManager.getInstance()
                                        .setPowerOffDelayState(false);
                                    handleVrRunningInPoweroff(false);
                                    break;
                                default:
                                    break;
                            }
                        }
                    }
                };
                Looper.loop();
            }
        }.start();
    }

    /**
     * Notify audio focus to MD.
     */
    public void setAudioFocus(int focusState, boolean unsolicited) {
        if (mAapController != null) {
            LogUtil.info(TAG,"Set audio focus to MD: " + focusState
                + " unsolicited: " + unsolicited
                + " AA connected:" + mAapController.isAapConnected());
            if (mGal != null && mAapController.isAapConnected()) {
                mGal.galReceiver.setAudioFocus(focusState, unsolicited);
            }
        }
    }

    /**
     * Audio focus callback from MD.
     */
    public void audioFocusRequestCallback(int request) {
        LogUtil.info(TAG, "audioFocusRequestCallback mdAudioFocusReq:" + request);
        LogUtil.info(TAG, "audioFocusRequestCallback mPhoneStatus:" + mPhoneStatus
                + " mBtPhoneStatus:" + mBtPhoneStatus);
        if (request == GalReceiver.AUDIO_FOCUS_GAIN) {
            LogUtil.info(TAG, "audioFocusRequestCallback send md focus gain!");
            mMdRequestFocusIndex++;
            StateManager.getInstance().setMdCurrentFocusState(
                FocusStateType.AUDIO_FOCUS_STATE_GAIN);
            setAudioFocus(FocusStateType.AUDIO_FOCUS_STATE_GAIN, false);
            mdAudioFocusReq(FocusReqType.GAIN_REQ);
        } else if (request == GalReceiver.AUDIO_FOCUS_GAIN_TRANSIENT) {
            LogUtil.info(TAG, "audioFocusRequestCallback mCallState:" + mCallState);
            if (mCallState == true) {
                setAudioFocus(FocusStateType.AUDIO_FOCUS_STATE_LOSS, false);
                return;
            }
            if (mResourceManager.isInPowerOff()
                    && !StateManager.getInstance().getVrRunningInPowerOffState()) {
                LogUtil.debug(TAG, "audioFocusRequestCallback Gaintransient in powerOff");
                mResourceManager.setStartCheckScreenChange(true);
                StateManager.getInstance().setVrRunningInPowerOffState(true);
                mResourceManager.phoneDisplayStateChanged(
                        ResourceConst.PhoneDisplayStatus.STATUS_ON);
                mResourceManager.phoneCallStateChanged(ResourceConst.PhoneStatus.STATUS_ON);
                LogUtil.debug(TAG, "audioFocusRequestCallback mIsWaitPowerOn:" + mIsWaitPowerOn);
                try {
                    mIsWaitPowerOn = true;
                    if (mVrInPoweroffSemaphore.tryAcquire(
                            REQUEST_WAIT_TIME_MS, TimeUnit.MILLISECONDS)) {
                        LogUtil.debug(TAG, "audioFocusRequestCallback tryAcquire poweron is true");
                        // CACDF-25223 Wait 60ms for VCPU MAIN STATUS ON after power on
                        SystemClock.sleep(WAIT_VCPU_MAIN_STATUS_ON);
                    } else {
                        LogUtil.debug(TAG, "audioFocusRequestCallback wait Poweron tryAcquire timeout");
                    }
                } catch (InterruptedException exception) {
                    LogUtil.debug(TAG, "audioFocusRequestCallback InterruptedException:"
                            + exception.toString());
                    Thread.currentThread().interrupt();
                }
            }
            mIsWaitPowerOn = false;
            int voiceSessionState = StateManager.getInstance().getVoiceSessionState();
            if (voiceSessionState != GalReceiver.VOICE_RECOGNITION_STATE_STARTED) {
                LogUtil.info(TAG, "audioFocusRequestCallback ReqNaviInGainTransient");
                mIsCheckSourceChanged = false;
                mMdRequestFocusIndex++;
                StateManager.getInstance().setMdCurrentFocusState(
                        FocusStateType.AUDIO_FOCUS_STATE_GAIN_TRANSIENT);
                StateManager.getInstance().setReqNaviInGainTransient(true);
                setAudioFocus(FocusStateType.AUDIO_FOCUS_STATE_GAIN_TRANSIENT, false);
                mdAudioFocusReq(FocusReqType.GAIN_TRANSIENT_MAY_DUCK_REQ);
                return;
            } else {
                mMdRequestFocusIndex++;
                StateManager.getInstance().setMdCurrentFocusState(
                        FocusStateType.AUDIO_FOCUS_STATE_GAIN_TRANSIENT);
                setAudioFocus(FocusStateType.AUDIO_FOCUS_STATE_GAIN_TRANSIENT, false);
                mdAudioFocusReq(FocusReqType.GAIN_TRANSIENT_REQ);

            }
        } else if (request == GalReceiver.AUDIO_FOCUS_GAIN_TRANSIENT_MAY_DUCK) {
            LogUtil.info(TAG, "audioFocusRequestCallback send  md focus GAIN_TRANSIENT_MAY_DUCK!");
            mMdRequestFocusIndex++;
            StateManager.getInstance().setRealNavi(true);
            StateManager.getInstance().setMdCurrentFocusState(
                FocusStateType.AUDIO_FOCUS_STATE_GAIN_TRANSIENT);
            setAudioFocus(FocusStateType.AUDIO_FOCUS_STATE_GAIN_TRANSIENT, false);
            mdAudioFocusReq(FocusReqType.GAIN_TRANSIENT_MAY_DUCK_REQ);
        } else if (request == GalReceiver.AUDIO_FOCUS_RELEASE) {
            mMdRequestFocusIndex++;
            StateManager.getInstance().setMdCurrentFocusState(
                FocusStateType.AUDIO_FOCUS_STATE_LOSS);
            setAudioFocus(FocusStateType.AUDIO_FOCUS_STATE_LOSS, false);
            mdAudioFocusReq(FocusReqType.RELEASE_REQ);
        } else {
            LogUtil.info(TAG, "Unknown audio focus request type. Ignoring.");
        }
    }

    /**
     * MD focus request.
     */
    public void mdAudioFocusReq(int event) {
        LogUtil.info(TAG, "mdAudioFocusReq event:" + event
            + " mMdRequestFocusIndex:" + mMdRequestFocusIndex);
        switch (event) {
            case FocusReqType.GAIN_REQ:
                StateManager.getInstance()
                    .setCurrentMdFocusReq(GalReceiver.AUDIO_FOCUS_GAIN);
                break;
            case FocusReqType.GAIN_TRANSIENT_REQ:
                StateManager.getInstance()
                    .setCurrentMdFocusReq(GalReceiver.AUDIO_FOCUS_GAIN_TRANSIENT);
                break;
            case FocusReqType.GAIN_TRANSIENT_MAY_DUCK_REQ:
                StateManager.getInstance()
                    .setCurrentMdFocusReq(
                        GalReceiver.AUDIO_FOCUS_GAIN_TRANSIENT_MAY_DUCK);
                break;
            case FocusReqType.RELEASE_REQ:
                StateManager.getInstance()
                    .setCurrentMdFocusReq(
                        GalReceiver.AUDIO_FOCUS_RELEASE);
                break;
            default:
                LogUtil.info(TAG, "Not MD request focus. Ignoring.");
        }
        handleAudioFocusRequest(event, true, mMdRequestFocusIndex);
    }

    /**
     * duck audio.
     */
    public void duckAudio(int volume) {
        LogUtil.info(TAG, "duckAudio is invoke.");
        if (mResourceManager != null) {
            mResourceManager.duckAudio(ResourceManager.DUCK_AUDIO_MODE_AAP, AAP_FADE_TIME, volume);
        }
    }

    /**
     * unduck audio.
     */
    public void unduckAudio() {
        LogUtil.info(TAG, "unDuckAudio is invoke.");
        if (mResourceManager != null) {
            mResourceManager.unDuckAudio(ResourceManager.DUCK_AUDIO_MODE_AAP);
        }
    }

    /**
     * continue Audio Data.
     */
    /*public void continueAudioData() {
        LogUtil.info(TAG,"continueAudioData is invoke");
        AapAudioManager.getInstance().continueAudioData();
    }*/


    /**
     * Flush and stop media play audio track.
     */
    public void stopAudioTrack() {
        LogUtil.info(TAG,"stopAudioTrack is invoke");
        AapAudioManager.getInstance().stopAudioTrack();
    }

    /**
     * check whether has valid Audio focus.
     */
    public boolean hasValidAudioFocus(AapConfig.ValidAudioFocusType type) {
        boolean result = false;
        switch (type) {
            case VALID_AUDIO_FOCUS_MEDIA:
                result = StateManager.getInstance().getMediaFocusState();
                break;
            case VALID_AUDIO_FOCUS_VR:
                result = StateManager.getInstance().getVrFocusState();
                break;
            case VALID_AUDIO_FOCUS_NAVI:
                result = StateManager.getInstance().getNaviFocusState();
                break;
            default:
                break;
        }
        return result;
    }

    /**
     * get currern md request index.
     */
    public int getCurrentMdRequestIndex() {
        return mMdRequestFocusIndex;
    }

    /**
     * get Tom Tom or Alexa Vr State.
     */
    public boolean getNativeVrState() {
        return mIsNatvieVrStarted;
    }

    /**
     * get Tom Tom Navi State.
     */
    public boolean getTomTomNaviState() {
        return mIsTomTomNaviPlay;
    }
}
