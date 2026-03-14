/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CpAudioFocusManager.java
/// @brief    CpAudioFocusManager.
/// @details  CpAudioFocusManager.
/// @version 1.0
/// @author  chaoyankai
/// @date    2018-10-20
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-10-20               chaoyankai         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp.resourcemanager;


import android.os.Bundle;
import android.os.Message;
import android.os.Looper;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.SystemClock;

import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.LinkedBlockingQueue;

import com.android.internal.util.State;
import com.android.internal.util.IState;
import com.android.internal.util.StateMachine;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;

import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CpConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CarPlayStack;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CpStackConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceConst;


/**
 * Audio Focus Manager module of CarPlay.
 */

public class CpAppStateManager {
    private static final String TAG = "CpAppStateManager";

    /**
     * This defination is event of AppStateManagerStateMachine.
     * For siri and telephony, app state changed to drive statemachine.
     */
    public static final int VOICE_RECOGNIZE_START   = 0x01; // from app state changed event (1, 1, 1).
    public static final int SIRI_STOP               = 0x02; // from app state changed event (1, 0, 0).
    public static final int PHONECALL_ALERT_START   = 0x03; // from app state changed event (2, 1, 0).
    public static final int PHONECALL_STOP          = 0x05; // from app state changed event (2, 0, 0).
    public static final int DUCK_START              = 0x06; // from app state changed event.
    public static final int UNDUCK_START            = 0x07; // from app state changed event.
    public static final int APP_STOP                = 0x08; // from app state changed event.
    public static final int AWAIT_POWER_ON          = 0x09;
    public static final int FOCUS_RELEASED          = 0x0A;
    public static final int PHONECALL_START_8K_8K   = 0x0B;
    public static final int PHONECALL_START_8K_16K  = 0x0C;
    public static final int PHONECALL_START_16K_16K = 0x0D;
    public static final int PHONECALL_START_8K_24K = 0x0E;
    public static final int PHONECALL_START_16K_24K = 0x0F;
    public static final int PHONECALL_START_24K_24K = 0x10;
    public static final int PHONECALL_START_8K_32K = 0x11;
    public static final int PHONECALL_START_16K_32K = 0x12;
    public static final int PHONECALL_START_24K_32K = 0x13;
    public static final int PHONECALL_START_32K_32K = 0x14;
    public static final int PHONECALL_START_8K_48K = 0x15;
    public static final int PHONECALL_START_16K_48K = 0x16;
    public static final int PHONECALL_START_32K_48K = 0x17;
    public static final int PHONECALL_START_24K_48K = 0x18;
    public static final int PHONECALL_START_48K_48K = 0x19;
    public static final int SIRI_AUDIO_FOCUS_GAINED = 0x1A;
    public static final int SIRI_AUDIO_FOCUS_BEWAIT = 0x1B;
    public static final int SIRI_MIC_FOCUS_GAINED   = 0x1C;
    public static final int MUSIC_START             = 0x1D;
    public static final int TIMER_END               = 0x1E;
    public static final int SESSION_END             = 0x1F;

    public static final int CARPLAY_TELEPHONY_NONE   = 0;
    public static final int CARPLAY_TELEPHONY_8K_8K   = 1;
    public static final int CARPLAY_TELEPHONY_8K_16K  = 2;
    public static final int CARPLAY_TELEPHONY_16K_16K = 3;
    public static final int CARPLAY_TELEPHONY_8K_24K = 4;
    public static final int CARPLAY_TELEPHONY_16K_24K = 5;
    public static final int CARPLAY_TELEPHONY_24K_24K = 6;
    public static final int CARPLAY_TELEPHONY_8K_32K = 7;
    public static final int CARPLAY_TELEPHONY_16K_32K = 8;
    public static final int CARPLAY_TELEPHONY_24K_32K = 9;
    public static final int CARPLAY_TELEPHONY_32K_32K = 10;
    public static final int CARPLAY_TELEPHONY_8K_48K = 11;
    public static final int CARPLAY_TELEPHONY_16K_48K = 12;
    public static final int CARPLAY_TELEPHONY_24K_48K = 13;
    public static final int CARPLAY_TELEPHONY_32K_48K = 14;
    public static final int CARPLAY_TELEPHONY_48K_48K = 15;

    private static final int MUTE_STATE_OFF = 0;
    private static final int MUTE_STATE_ON  = 1;

    private static final int SIRI_END_WAIT_TIME = 1000;
    private static final int BT_PHONE_END_MUTE_OFF = 30000;

    private static final int SAMPLE_RATE_NONE = 0;
    private static final int SAMPLE_RATE_8K  = 8000;
    private static final int SAMPLE_RATE_16K = 16000;
    private static final int SAMPLE_RATE_24K = 24000;
    private static final int SAMPLE_RATE_32K = 32000;
    private static final int SAMPLE_RATE_48K = 48000;

    private static final int AUDIO_FOCUS_GAIN_WAIT_CNT = 10;
    private static final long AUDIO_TYPE_POLLING_INTERVAL_MS = 50;

    private static final int SLEEP_10 = 10;

    private AudioResourceManager mAudioResourceManager = null;

    private CpMicFocusManager mCpMicFocusManager = null;

    private CpAudioFocusManager mCpAudioFocusManager = null;

    private AppStateManagerStateMachine mAppStateMachine;

    private final LinkedBlockingQueue<Integer> mQueue
        = new LinkedBlockingQueue<Integer>();

    private int mAudioType;
    private boolean mCpNaviActivity = false;

    private static final int SIGNAL_PROCESS_STATUS_NOT_START = 0;
    private static final int SIGNAL_PROCESS_STATUS_WAITING   = 1;
    private static final int SIGNAL_PROCESS_STATUS_COMPLETED = 2;

    private Timer mSiriWaitEndTimer = new Timer();
    private TimerTask mSiriWaitEndTask;

    private Timer mMuteWaitEndTimer = new Timer();
    private TimerTask mMuteWaitEndTask;

    private static Lock mFocusLock = new ReentrantLock();

    private boolean isSiri = false;
    private boolean isTbt = false;
    private boolean isPhone = false;
    private boolean mIsAfterPowerOffSiri = false;
    private boolean mIsNeedMute = false;
    private int mPreAudioEntity = CpConst.CarPlayEntity.CARPLAY_ENTITY_NONE.ordinal();
    private int mPreScreenEntity = CpConst.CarPlayEntity.CARPLAY_ENTITY_NONE.ordinal();

    /**
     * Construct of the Class.
     */
    public CpAppStateManager(AudioResourceManager manager, CpAudioFocusManager focusManager) {

        mAudioResourceManager = manager;

        mCpAudioFocusManager = focusManager;

        mCpMicFocusManager = new CpMicFocusManager(manager);

        HandlerThread appStateManagerThread = new HandlerThread("appStateManagerThread");
        appStateManagerThread.start();
        mAppStateMachine = new AppStateManagerStateMachine(TAG, appStateManagerThread.getLooper());
        mAppStateMachine.start();
    }


    private class AppStateManagerStateMachine extends StateMachine {

        public AppStateManagerStateMachine(String name, Looper looper) {
            super(name, looper);

            addState(mIdleState);
            addState(mAwaitingState);
            addState(mVrState);
            addState(mVrAudioFocusState);
            addState(mPhoneCallAlertState);
            addState(mPhoneCallState);
            addState(mDuckState);
            addState(mSiriToPhoneState);
            addState(mSiriWaitEndState);

            setInitialState(mIdleState);

        }

        private IdleState           mIdleState = new IdleState();
        private AwaitingState       mAwaitingState = new AwaitingState();
        private VrAudioFocusState   mVrAudioFocusState = new VrAudioFocusState();
        private VrState             mVrState = new VrState();
        private PhoneCallAlertState mPhoneCallAlertState = new PhoneCallAlertState();
        private PhoneCallState      mPhoneCallState = new PhoneCallState();
        private DuckState           mDuckState = new DuckState();
        private SiriToPhoneState    mSiriToPhoneState = new SiriToPhoneState();
        private SiriWaitEndState    mSiriWaitEndState = new SiriWaitEndState();

        private Handler mRequestSiriAudioFocusHandler = null;

        private Handler mRequestPhoneAudioFocusHandler = null;

        private boolean mNativeSiriWaiting = false;

        private boolean mPlayNeedReSend = false;

        private IState mCurState = mIdleState;

        boolean mAudioFocusGained;

        // CACDF-62165
        // app state changed sequence:
        // 1 1 1 -> 1 1 2 -> 2 1 0 -> 1 0 0 -> 2 0 0
        // -> 1 1 1(cannot as siri start)
        boolean mSiriInterruptedByPhone = false;

        // CACDF-69911
        // audio request may early than app state changed.
        // need also switch to PhoneAlertState and set correct type.
        // set timing: audio request received but state not in PhoneAlertState.
        // clear timing: phone ended, app state changed to phone, session destoryed.
        int mCallTypeBeforeAppState = -1;

        class IdleState extends State {
            @Override
            public void enter() {
                mCurState = mIdleState;
                mAudioType = CpStackConst.STACK_AUDIO_MAIN_UNKNOWN;
                if (!mIsNeedMute) {
                    requestChangeEntertainmentMute(MUTE_STATE_OFF);
                    LogUtil.info(TAG,"stop mute");
                }
                mIsNeedMute = false;
                mPlayNeedReSend = false;
                LogUtil.info(TAG, "AppState IdleState enter");
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case VOICE_RECOGNIZE_START: {
                        // CACDF-62165
                        LogUtil.info(TAG, "AppState IdleState VOICE_RECOGNIZE_START"
                            + " mSiriInterruptedByPhone = " + mSiriInterruptedByPhone);
                        if (mSiriInterruptedByPhone) {
                            mSiriInterruptedByPhone = false;
                            LogUtil.info(TAG, "Ignore VOICE_RECOGNIZE_START once");
                            retVal = HANDLED;
                            break;
                        }

                        // need check real power off state.
                        if (CpPowerOffManager.getInstance().isRealPowerOff()) {
                            LogUtil.info(TAG, "isRealPowerOff");
                            mNativeSiriWaiting = false;
                            mIsAfterPowerOffSiri = true;
                            transitionTo(mAwaitingState);
                        } else {
                            mNativeSiriWaiting = false;
                            mIsAfterPowerOffSiri = false;
                            transitionTo(mVrAudioFocusState);
                        }
                        retVal = HANDLED;
                        break;
                    }
                    case PHONECALL_ALERT_START: {

                        // CACDF-62165
                        mSiriInterruptedByPhone = false;

                        LogUtil.info(TAG, "start PowerOff to ScreenOff");
                        CpScreenOffManager.getInstance().carPlayPhoneStatusChanged(
                            CpConst.AppStatus.STATUS_ON);
                        CpPowerOffManager.getInstance().carPlayPhoneStatusChanged(
                            CpConst.AppStatus.STATUS_ON);

                        transitionTo(mPhoneCallAlertState);
                        retVal = HANDLED;
                        break;
                    }
                    case DUCK_START: {
                        requestDuckAudioFocus(CpStackConst.STACK_AUDIO_MAIN_DUCK);
                        transitionTo(mDuckState);
                        retVal = HANDLED;
                        break;
                    }
                    default:
                        retVal = NOT_HANDLED;
                        break;
                }
                return retVal;
            }
        }

        class AwaitingState extends State {
            @Override
            public void enter() {
                mCurState = mAwaitingState;
                LogUtil.info(TAG, "AppState AwaitingState enter");

                CpPowerOffManager.getInstance().carPlaySiriStatusChanged(
                    CpConst.AppStatus.STATUS_ON);
                CpScreenOffManager.getInstance().carPlaySiriStatusChanged(
                    CpConst.AppStatus.STATUS_ON);
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case AWAIT_POWER_ON: {
                        transitionTo(mVrAudioFocusState);
                        retVal = HANDLED;
                        break;
                    }
                    case SESSION_END: {
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    default:
                        retVal = NOT_HANDLED;
                        break;
                }
                return retVal;
            }
        }

        class VrAudioFocusState extends State {
            boolean mMicFocusGained;

            @Override
            public void enter() {
                mCurState = mVrAudioFocusState;
                LogUtil.info(TAG, "VrAudioFocusState enter");
                mAudioType = CpStackConst.STACK_AUDIO_MAIN_SIRI_SPEAKING;

                mMicFocusGained = false;

                CpPowerOffManager.getInstance().carPlaySiriStatusChanged(
                    CpConst.AppStatus.STATUS_ON);
                CpScreenOffManager.getInstance().carPlaySiriStatusChanged(
                    CpConst.AppStatus.STATUS_ON);

                try {
                    new Thread(new Runnable() {
                        @Override
                        public void run() {
                            mAudioResourceManager
                                .requestMicFocus(ResourceConst.MicFocusRequest
                                    .MICFOCUS_REQUEST_CARPLAY_SPEECHRECOGNITION);

                            LogUtil.info(TAG, "requestMicFocus completed");

                            mFocusLock.lock();
                            mMicFocusGained = true;
                            mFocusLock.unlock();

                            // need not check mAudioFocusGained.
                            // If SIRI_MIC_FOCUS_GAINED can be processed,
                            // mAudioFocusGained already set to true.
                            sendMessage(SIRI_MIC_FOCUS_GAINED);

                            //CACDF-64645 checkMic ready sequence adjust for siri
                            mAudioResourceManager.checkMicReady();
                        }
                    }).start();
                } catch (Exception ex) {
                    LogUtil.info(TAG, "requestAudioFocus Exception");
                }

                mAudioResourceManager.requestSiriAudioFocusDirectly();
                // CACAQ-4932.
                mAudioFocusGained = true;

                LogUtil.info(TAG, "requestSiriAudioFocusDirectly completed,  mNativeSiriWaiting: "
                    + mNativeSiriWaiting);
                mFocusLock.lock();
                boolean micFocusGained = mMicFocusGained;
                mFocusLock.unlock();
                LogUtil.info(TAG, "mMicFocusGained = " + micFocusGained);

                if (mNativeSiriWaiting && micFocusGained) {
                    mNativeSiriWaiting = false;
                    transitionTo(mVrState);
                }
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case SIRI_AUDIO_FOCUS_GAINED: {
                        LogUtil.info(TAG, "SIRI_AUDIO_FOCUS_GAINED mNativeWaiting not used ");
                        retVal = HANDLED;
                        break;
                    }
                    case SIRI_AUDIO_FOCUS_BEWAIT: {
                        LogUtil.info(TAG, "SIRI_AUDIO_FOCUS_BEWAIT not used ");
                        retVal = HANDLED;
                        break;
                    }
                    case SIRI_STOP: {
                        // workaround for siri stop.
                        LogUtil.info(TAG, "SIRI_STOP");
                        mCpMicFocusManager
                            .releaseMicFocus(CpStackConst.STACK_AUDIO_MAIN_SIRI_SPEAKING);

                        mAudioResourceManager.releaseAudioFocus(CpStackConst
                            .STACK_AUDIO_MAIN_SIRI_SPEAKING);
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case SIRI_MIC_FOCUS_GAINED: {
                        LogUtil.info(TAG, "SIRI_MIC_FOCUS_GAINED mNativeSiriWaiting "
                            + mNativeSiriWaiting);

                        if (mNativeSiriWaiting) {
                            mNativeSiriWaiting = false;
                        }
                        transitionTo(mVrState);
                        retVal = HANDLED;
                        break;
                    }
                    default:
                        retVal = NOT_HANDLED;
                        break;
                }
                return retVal;
            }
        }

        class VrState extends State {
            @Override
            public void enter() {
                mFocusLock.lock();
                mCurState = mVrState;

                boolean nativeSiriWaiting = mNativeSiriWaiting;
                mFocusLock.unlock();
                LogUtil.info(TAG, "VrState enter nativeSiriWaiting " + nativeSiriWaiting);
                if (nativeSiriWaiting) {
                    mNativeSiriWaiting = false;
                }

                CarPlayNaviVrManager.getInstance().notifyCpSiriStatus(true);
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case SIRI_STOP: {

                        CpPowerOffManager.getInstance().carPlaySiriStatusChanged(
                            CpConst.AppStatus.STATUS_OFF);
                        CpScreenOffManager.getInstance().carPlaySiriStatusChanged(
                            CpConst.AppStatus.STATUS_OFF);

                        mCpMicFocusManager
                            .releaseMicFocus(CpStackConst.STACK_AUDIO_MAIN_SIRI_SPEAKING);

                        mAudioResourceManager.releaseAudioFocus(CpStackConst
                            .STACK_AUDIO_MAIN_SIRI_SPEAKING);
                        transitionTo(mSiriWaitEndState);
                        retVal = HANDLED;
                        break;
                    }
                    case PHONECALL_ALERT_START: {

                        mSiriInterruptedByPhone = true;

                        requestChangeEntertainmentMute(MUTE_STATE_ON);
                        LogUtil.info(TAG,"start mute");
                        mCpMicFocusManager
                            .releaseMicFocus(CpStackConst.STACK_AUDIO_MAIN_SIRI_SPEAKING);

                        releaseAudioFocus(CpStackConst.STACK_AUDIO_MAIN_SIRI_SPEAKING);

                        CpScreenOffManager.getInstance().carPlayPhoneStatusChanged(
                            CpConst.AppStatus.STATUS_ON);
                        CpPowerOffManager.getInstance().carPlayPhoneStatusChanged(
                            CpConst.AppStatus.STATUS_ON);

                        transitionTo(mPhoneCallAlertState);
                        retVal = HANDLED;
                        break;
                    }
                    default:
                        retVal = NOT_HANDLED;
                        break;
                }
                return retVal;
            }
        }

        class SiriWaitEndState extends State {
            @Override
            public void enter() {
                mCurState = mSiriWaitEndState;
                requestChangeEntertainmentMute(MUTE_STATE_ON);
                startSiriEndTimer();
                LogUtil.info(TAG, "SiriWaitEndState enter");

                CarPlayNaviVrManager.getInstance().notifyCpSiriStatus(false);
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case MUSIC_START: {
                        LogUtil.info(TAG, "music start and release mute ");
                        requestChangeEntertainmentMute(MUTE_STATE_OFF);
                        stopSiriEndTimer();
                        mIsAfterPowerOffSiri = false;
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case TIMER_END: {
                        LogUtil.info(TAG, "Timer end");
                        mIsAfterPowerOffSiri = false;
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case VOICE_RECOGNIZE_START: {
                        LogUtil.info(TAG, "A new siri started");
                        requestChangeEntertainmentMute(MUTE_STATE_OFF);

                        // CACDF-28803.
                        // a new siri may start during siri end.
                        stopSiriEndTimer();
                        mNativeSiriWaiting = false;
                        // CACDF-31643.
                        // when start a new siri during power off,delay request audio focus.
                        if (CpPowerOffManager.getInstance().isRealPowerOff()) {
                            mIsAfterPowerOffSiri = true;
                            transitionTo(mAwaitingState);
                        } else {
                            mIsAfterPowerOffSiri = false;
                            CpPowerOffManager.getInstance().carPlaySiriStatusChanged(
                                CpConst.AppStatus.STATUS_ON);
                            CpScreenOffManager.getInstance().carPlaySiriStatusChanged(
                                CpConst.AppStatus.STATUS_ON);
                            transitionTo(mVrAudioFocusState);
                        }
                        retVal = HANDLED;
                        break;
                    }
                    case PHONECALL_ALERT_START: {
                        CpScreenOffManager.getInstance().carPlayPhoneStatusChanged(
                            CpConst.AppStatus.STATUS_ON);
                        CpPowerOffManager.getInstance().carPlayPhoneStatusChanged(
                            CpConst.AppStatus.STATUS_ON);
                        mIsAfterPowerOffSiri = false;
                        transitionTo(mPhoneCallAlertState);
                        retVal = HANDLED;
                        break;
                    }
                    default:
                        retVal = NOT_HANDLED;
                        break;
                }
                return retVal;
            }

        }

        class PhoneCallAlertState extends State {
            boolean mMicFocusGained;
            int mPhoneCallType = 0;

            @Override
            public void enter() {
                mCurState = mPhoneCallAlertState;
                LogUtil.info(TAG, "PhoneCallAlertState enter mSiriInterruptedByPhone"
                    + mSiriInterruptedByPhone
                    + " mCallTypeBeforeAppState:" + mCallTypeBeforeAppState);

                mMicFocusGained = false;
                mAudioFocusGained = false;
                mPhoneCallType = 0;

                if (mCallTypeBeforeAppState != -1) {
                    sendMessage(mCallTypeBeforeAppState);
                }

                CarPlayNaviVrManager.getInstance().notifyCpPhoneStatus(true);
            }

            public boolean isPhoneCallActived() {
                LogUtil.info(TAG, "isPhoneCallActived mPhoneCallType:" + mPhoneCallType);
                if (mPhoneCallType != 0) {
                    return true;
                } else {
                    return false;
                }
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case PHONECALL_STOP: {

                        clearCallTypeBeforeAppState();

                        CpPowerOffManager.getInstance().carPlayPhoneStatusChanged(
                            CpConst.AppStatus.STATUS_OFF);
                        CpScreenOffManager.getInstance().carPlayPhoneStatusChanged(
                            CpConst.AppStatus.STATUS_OFF);

                        // CACDF-62165.
                        if (mPhoneCallType != 0) {
                            // phone started by siri, not incoming phone interrupt siri.
                            mSiriInterruptedByPhone = false;
                        }

                        if (mPhoneCallType == PHONECALL_START_8K_8K) {
                            ResourceConst.AudioFocusRequest audioRequest =
                                ResourceConst.AudioFocusRequest
                                .AUDIOFOCUS_CARPLAY_TELEPHONY_NB_RELEASE;
                            mAudioResourceManager.requestTelAudioFocus(audioRequest);

                            mAudioResourceManager.requestMicFocus(ResourceConst.MicFocusRequest
                                .MICFOCUS_RELEASE_CARPLAY_TELEPHONY_NB, CARPLAY_TELEPHONY_8K_8K);
                        } else if (mPhoneCallType == PHONECALL_START_8K_16K) {
                            ResourceConst.AudioFocusRequest audioRequest =
                                ResourceConst.AudioFocusRequest
                                .AUDIOFOCUS_CARPLAY_TELEPHONY_RELEASE;
                            mAudioResourceManager.requestTelAudioFocus(audioRequest);

                            mAudioResourceManager.requestMicFocus(ResourceConst.MicFocusRequest
                                .MICFOCUS_RELEASE_CARPLAY_TELEPHONY, CARPLAY_TELEPHONY_8K_16K);
                        } else if (mPhoneCallType == PHONECALL_START_16K_16K) {
                            ResourceConst.AudioFocusRequest audioRequest =
                                ResourceConst.AudioFocusRequest
                                .AUDIOFOCUS_CARPLAY_TELEPHONY_RELEASE;
                            mAudioResourceManager.requestTelAudioFocus(audioRequest);

                            mAudioResourceManager.requestMicFocus(ResourceConst.MicFocusRequest
                                .MICFOCUS_RELEASE_CARPLAY_TELEPHONY, CARPLAY_TELEPHONY_16K_16K);
                        } else if (mPhoneCallType == PHONECALL_START_8K_24K) {
                            ResourceConst.AudioFocusRequest audioRequest =
                                ResourceConst.AudioFocusRequest
                                .AUDIOFOCUS_CARPLAY_FACETIME_RELEASE;
                            mAudioResourceManager.requestTelAudioFocus(audioRequest);

                            mAudioResourceManager.requestMicFocus(ResourceConst.MicFocusRequest
                                .MICFOCUS_RELEASE_CARPLAY_FACETIME, CARPLAY_TELEPHONY_8K_24K);
                        } else if (mPhoneCallType == PHONECALL_START_16K_24K) {
                            ResourceConst.AudioFocusRequest audioRequest =
                                ResourceConst.AudioFocusRequest
                                .AUDIOFOCUS_CARPLAY_FACETIME_RELEASE;
                            mAudioResourceManager.requestTelAudioFocus(audioRequest);

                            mAudioResourceManager.requestMicFocus(ResourceConst.MicFocusRequest
                                .MICFOCUS_RELEASE_CARPLAY_FACETIME, CARPLAY_TELEPHONY_16K_24K);
                        } else if (mPhoneCallType == PHONECALL_START_24K_24K) {
                            ResourceConst.AudioFocusRequest audioRequest =
                                ResourceConst.AudioFocusRequest
                                .AUDIOFOCUS_CARPLAY_FACETIME_RELEASE;
                            mAudioResourceManager.requestTelAudioFocus(audioRequest);

                            mAudioResourceManager.requestMicFocus(ResourceConst.MicFocusRequest
                                .MICFOCUS_RELEASE_CARPLAY_FACETIME, CARPLAY_TELEPHONY_24K_24K);
                        } else if (mPhoneCallType == PHONECALL_START_8K_32K) {
                            ResourceConst.AudioFocusRequest audioRequest =
                                ResourceConst.AudioFocusRequest
                                .AUDIOFOCUS_CARPLAY_TELEPHONY_SWB_RELEASE;
                            mAudioResourceManager.requestTelAudioFocus(audioRequest);

                            mAudioResourceManager.requestMicFocus(ResourceConst.MicFocusRequest
                                .MICFOCUS_RELEASE_CARPLAY_TELEPHONY_SWB, CARPLAY_TELEPHONY_8K_32K);
                        } else if (mPhoneCallType == PHONECALL_START_16K_32K) {
                            ResourceConst.AudioFocusRequest audioRequest =
                                ResourceConst.AudioFocusRequest
                                .AUDIOFOCUS_CARPLAY_TELEPHONY_SWB_RELEASE;
                            mAudioResourceManager.requestTelAudioFocus(audioRequest);

                            mAudioResourceManager.requestMicFocus(ResourceConst.MicFocusRequest
                                .MICFOCUS_RELEASE_CARPLAY_TELEPHONY_SWB, CARPLAY_TELEPHONY_16K_32K);
                        } else if (mPhoneCallType == PHONECALL_START_24K_32K) {
                            ResourceConst.AudioFocusRequest audioRequest =
                                ResourceConst.AudioFocusRequest
                                .AUDIOFOCUS_CARPLAY_TELEPHONY_SWB_RELEASE;
                            mAudioResourceManager.requestTelAudioFocus(audioRequest);

                            mAudioResourceManager.requestMicFocus(ResourceConst.MicFocusRequest
                                .MICFOCUS_RELEASE_CARPLAY_TELEPHONY_SWB, CARPLAY_TELEPHONY_24K_32K);
                        } else if (mPhoneCallType == PHONECALL_START_32K_32K) {
                            ResourceConst.AudioFocusRequest audioRequest =
                                ResourceConst.AudioFocusRequest
                                .AUDIOFOCUS_CARPLAY_TELEPHONY_SWB_RELEASE;
                            mAudioResourceManager.requestTelAudioFocus(audioRequest);

                            mAudioResourceManager.requestMicFocus(ResourceConst.MicFocusRequest
                                .MICFOCUS_RELEASE_CARPLAY_TELEPHONY_SWB, CARPLAY_TELEPHONY_32K_32K);
                        } else if (mPhoneCallType == PHONECALL_START_8K_48K) {
                            ResourceConst.AudioFocusRequest audioRequest =
                                ResourceConst.AudioFocusRequest
                                .AUDIOFOCUS_CARPLAY_TELEPHONY_FB_RELEASE;
                            mAudioResourceManager.requestTelAudioFocus(audioRequest);

                            mAudioResourceManager.requestMicFocus(ResourceConst.MicFocusRequest
                                .MICFOCUS_RELEASE_CARPLAY_TELEPHONY_FB, CARPLAY_TELEPHONY_8K_48K);
                        } else if (mPhoneCallType == PHONECALL_START_16K_48K) {
                            ResourceConst.AudioFocusRequest audioRequest =
                                ResourceConst.AudioFocusRequest
                                .AUDIOFOCUS_CARPLAY_TELEPHONY_FB_RELEASE;
                            mAudioResourceManager.requestTelAudioFocus(audioRequest);

                            mAudioResourceManager.requestMicFocus(ResourceConst.MicFocusRequest
                                .MICFOCUS_RELEASE_CARPLAY_TELEPHONY_FB, CARPLAY_TELEPHONY_16K_48K);
                        } else if (mPhoneCallType == PHONECALL_START_24K_48K) {
                            ResourceConst.AudioFocusRequest audioRequest =
                                ResourceConst.AudioFocusRequest
                                .AUDIOFOCUS_CARPLAY_TELEPHONY_FB_RELEASE;
                            mAudioResourceManager.requestTelAudioFocus(audioRequest);

                            mAudioResourceManager.requestMicFocus(ResourceConst.MicFocusRequest
                                .MICFOCUS_RELEASE_CARPLAY_TELEPHONY_FB, CARPLAY_TELEPHONY_24K_48K);
                        } else if (mPhoneCallType == PHONECALL_START_32K_48K) {
                            ResourceConst.AudioFocusRequest audioRequest =
                                ResourceConst.AudioFocusRequest
                                .AUDIOFOCUS_CARPLAY_TELEPHONY_FB_RELEASE;
                            mAudioResourceManager.requestTelAudioFocus(audioRequest);

                            mAudioResourceManager.requestMicFocus(ResourceConst.MicFocusRequest
                                .MICFOCUS_RELEASE_CARPLAY_TELEPHONY_FB, CARPLAY_TELEPHONY_32K_48K);
                        } else if (mPhoneCallType == PHONECALL_START_48K_48K) {
                            ResourceConst.AudioFocusRequest audioRequest =
                                ResourceConst.AudioFocusRequest
                                .AUDIOFOCUS_CARPLAY_TELEPHONY_FB_RELEASE;
                            mAudioResourceManager.requestTelAudioFocus(audioRequest);

                            mAudioResourceManager.requestMicFocus(ResourceConst.MicFocusRequest
                                .MICFOCUS_RELEASE_CARPLAY_TELEPHONY_FB, CARPLAY_TELEPHONY_48K_48K);
                        }
                        requestChangeEntertainmentMute(MUTE_STATE_OFF);
                        LogUtil.info(TAG,"phone ending, stop mute mPlayNeedReSend = " + mPlayNeedReSend);

                        if (mPlayNeedReSend) {
                            mPlayNeedReSend = false;
                            mAudioResourceManager.playAudio();
                        }

                        CarPlayNaviVrManager.getInstance().notifyCpPhoneStatus(false);

                        // CACAQ-15114 change the timing for subscribe and unsubscribe
                        // for ok button, subscribe ok key when carplay telephone is active
                        // unsubscribe ok key when carplay telephone is inactive.
                        // because there are a case that do not work properly.
                        // cp launched --> transition to M/P(radio),ok key with M/P doesn't
                        // work because cp is connected.
                        mAudioResourceManager.unsubscribeCarPlayOkKey();

                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case VOICE_RECOGNIZE_START: {
                        retVal = HANDLED;
                        break;
                    }
                    case PHONECALL_START_8K_8K: {
                        LogUtil.info(TAG,"start tele 8k -> 8k");
                        mAudioResourceManager.subscribeCarPlayOkKey();

                        ResourceConst.AudioFocusRequest audioType =
                            ResourceConst.AudioFocusRequest
                            .AUDIOFOCUS_CARPLAY_TELEPHONY_NB;
                        mAudioResourceManager.requestTelAudioFocus(audioType);
                        mAudioFocusGained = true;
                        LogUtil.info(TAG, "AudioFocusGained");

                        requestChangeEntertainmentMute(MUTE_STATE_OFF);
                        LogUtil.info(TAG,"stop mute");

                        mPhoneCallType = PHONECALL_START_8K_8K;
                        retVal = HANDLED;
                        break;
                    }
                    case PHONECALL_START_8K_16K: {
                        LogUtil.info(TAG,"start tele 8k -> 16k");
                        mAudioResourceManager.subscribeCarPlayOkKey();

                        ResourceConst.AudioFocusRequest audioType =
                            ResourceConst.AudioFocusRequest
                            .AUDIOFOCUS_CARPLAY_TELEPHONY;
                        mAudioResourceManager.requestTelAudioFocus(audioType);
                        mAudioFocusGained = true;
                        LogUtil.info(TAG, "AudioFocusGained");

                        requestChangeEntertainmentMute(MUTE_STATE_OFF);
                        LogUtil.info(TAG,"stop mute");

                        mPhoneCallType = PHONECALL_START_8K_16K;
                        retVal = HANDLED;
                        break;
                    }
                    case PHONECALL_START_16K_16K: {
                        LogUtil.info(TAG,"start tele 16k -> 16k");
                        mAudioResourceManager.subscribeCarPlayOkKey();

                        ResourceConst.AudioFocusRequest audioType =
                            ResourceConst.AudioFocusRequest
                            .AUDIOFOCUS_CARPLAY_TELEPHONY;
                        mAudioResourceManager.requestTelAudioFocus(audioType);
                        mAudioFocusGained = true;
                        LogUtil.info(TAG, "AudioFocusGained");

                        requestChangeEntertainmentMute(MUTE_STATE_OFF);
                        LogUtil.info(TAG,"stop mute");

                        mPhoneCallType = PHONECALL_START_16K_16K;
                        retVal = HANDLED;
                        break;
                    }
                    case PHONECALL_START_8K_24K: {
                        LogUtil.info(TAG,"start tele 8k --> 24k Facetime");
                        mAudioResourceManager.subscribeCarPlayOkKey();

                        ResourceConst.AudioFocusRequest audioType =
                            ResourceConst.AudioFocusRequest
                            .AUDIOFOCUS_CARPLAY_FACETIME;
                        mAudioResourceManager.requestTelAudioFocus(audioType);
                        mAudioFocusGained = true;
                        LogUtil.info(TAG, "AudioFocusGained");

                        requestChangeEntertainmentMute(MUTE_STATE_OFF);
                        LogUtil.info(TAG,"stop mute");

                        mPhoneCallType = PHONECALL_START_8K_24K;
                        retVal = HANDLED;
                        break;
                    }
                    case PHONECALL_START_16K_24K: {
                        LogUtil.info(TAG,"start tele 16k --> 24k Facetime");
                        mAudioResourceManager.subscribeCarPlayOkKey();

                        ResourceConst.AudioFocusRequest audioType =
                            ResourceConst.AudioFocusRequest
                            .AUDIOFOCUS_CARPLAY_FACETIME;
                        mAudioResourceManager.requestTelAudioFocus(audioType);
                        mAudioFocusGained = true;
                        LogUtil.info(TAG, "AudioFocusGained");

                        requestChangeEntertainmentMute(MUTE_STATE_OFF);
                        LogUtil.info(TAG,"stop mute");

                        mPhoneCallType = PHONECALL_START_16K_24K;
                        retVal = HANDLED;
                        break;
                    }
                    case PHONECALL_START_24K_24K: {
                        LogUtil.info(TAG,"start tele 24k --> 24k Facetime");
                        mAudioResourceManager.subscribeCarPlayOkKey();

                        ResourceConst.AudioFocusRequest audioType =
                            ResourceConst.AudioFocusRequest
                            .AUDIOFOCUS_CARPLAY_FACETIME;
                        mAudioResourceManager.requestTelAudioFocus(audioType);
                        mAudioFocusGained = true;
                        LogUtil.info(TAG, "AudioFocusGained");

                        requestChangeEntertainmentMute(MUTE_STATE_OFF);
                        LogUtil.info(TAG,"stop mute");

                        mPhoneCallType = PHONECALL_START_24K_24K;
                        retVal = HANDLED;
                        break;
                    }
                    case PHONECALL_START_8K_32K: {
                        LogUtil.info(TAG,"start tele 8k --> 32k");
                        mAudioResourceManager.subscribeCarPlayOkKey();

                        ResourceConst.AudioFocusRequest audioType =
                            ResourceConst.AudioFocusRequest
                            .AUDIOFOCUS_CARPLAY_TELEPHONY_SWB;
                        mAudioResourceManager.requestTelAudioFocus(audioType);
                        mAudioFocusGained = true;
                        LogUtil.info(TAG, "AudioFocusGained");

                        requestChangeEntertainmentMute(MUTE_STATE_OFF);
                        LogUtil.info(TAG,"stop mute");

                        mPhoneCallType = PHONECALL_START_8K_32K;
                        retVal = HANDLED;
                        break;
                    }
                    case PHONECALL_START_16K_32K: {
                        LogUtil.info(TAG,"start tele 16k -> 32k");
                        mAudioResourceManager.subscribeCarPlayOkKey();

                        ResourceConst.AudioFocusRequest audioType =
                            ResourceConst.AudioFocusRequest
                            .AUDIOFOCUS_CARPLAY_TELEPHONY_SWB;
                        mAudioResourceManager.requestTelAudioFocus(audioType);
                        mAudioFocusGained = true;
                        LogUtil.info(TAG, "AudioFocusGained");

                        requestChangeEntertainmentMute(MUTE_STATE_OFF);
                        LogUtil.info(TAG,"stop mute");

                        mPhoneCallType = PHONECALL_START_16K_32K;
                        retVal = HANDLED;
                        break;
                    }
                    case PHONECALL_START_24K_32K: {
                        LogUtil.info(TAG,"start tele 24k -> 32k");
                        mAudioResourceManager.subscribeCarPlayOkKey();

                        ResourceConst.AudioFocusRequest audioType =
                            ResourceConst.AudioFocusRequest
                            .AUDIOFOCUS_CARPLAY_TELEPHONY_SWB;
                        mAudioResourceManager.requestTelAudioFocus(audioType);
                        mAudioFocusGained = true;
                        LogUtil.info(TAG, "AudioFocusGained");

                        requestChangeEntertainmentMute(MUTE_STATE_OFF);
                        LogUtil.info(TAG,"stop mute");

                        mPhoneCallType = PHONECALL_START_24K_32K;
                        retVal = HANDLED;
                        break;
                    }
                    case PHONECALL_START_32K_32K: {
                        LogUtil.info(TAG,"start tele 32k -> 32k");
                        mAudioResourceManager.subscribeCarPlayOkKey();

                        ResourceConst.AudioFocusRequest audioType =
                            ResourceConst.AudioFocusRequest
                            .AUDIOFOCUS_CARPLAY_TELEPHONY_SWB;
                        mAudioResourceManager.requestTelAudioFocus(audioType);
                        mAudioFocusGained = true;
                        LogUtil.info(TAG, "AudioFocusGained");

                        requestChangeEntertainmentMute(MUTE_STATE_OFF);
                        LogUtil.info(TAG,"stop mute");

                        mPhoneCallType = PHONECALL_START_32K_32K;
                        retVal = HANDLED;
                        break;
                    }
                    case PHONECALL_START_8K_48K: {
                        LogUtil.info(TAG,"start tele 8k -> 48k");
                        mAudioResourceManager.subscribeCarPlayOkKey();

                        ResourceConst.AudioFocusRequest audioType =
                            ResourceConst.AudioFocusRequest
                            .AUDIOFOCUS_CARPLAY_TELEPHONY_FB;
                        mAudioResourceManager.requestTelAudioFocus(audioType);
                        mAudioFocusGained = true;
                        LogUtil.info(TAG, "AudioFocusGained");

                        requestChangeEntertainmentMute(MUTE_STATE_OFF);
                        LogUtil.info(TAG,"stop mute");

                        mPhoneCallType = PHONECALL_START_8K_48K;
                        retVal = HANDLED;
                        break;
                    }
                    case PHONECALL_START_16K_48K: {
                        LogUtil.info(TAG,"start tele 16k -> 48k");
                        mAudioResourceManager.subscribeCarPlayOkKey();

                        ResourceConst.AudioFocusRequest audioType =
                            ResourceConst.AudioFocusRequest
                            .AUDIOFOCUS_CARPLAY_TELEPHONY_FB;
                        mAudioResourceManager.requestTelAudioFocus(audioType);
                        mAudioFocusGained = true;
                        LogUtil.info(TAG, "AudioFocusGained");

                        requestChangeEntertainmentMute(MUTE_STATE_OFF);
                        LogUtil.info(TAG,"stop mute");

                        mPhoneCallType = PHONECALL_START_16K_48K;
                        retVal = HANDLED;
                        break;
                    }
                    case PHONECALL_START_24K_48K: {
                        LogUtil.info(TAG,"start tele 24k -> 48k");
                        mAudioResourceManager.subscribeCarPlayOkKey();

                        ResourceConst.AudioFocusRequest audioType =
                            ResourceConst.AudioFocusRequest
                            .AUDIOFOCUS_CARPLAY_TELEPHONY_FB;
                        mAudioResourceManager.requestTelAudioFocus(audioType);
                        mAudioFocusGained = true;
                        LogUtil.info(TAG, "AudioFocusGained");

                        requestChangeEntertainmentMute(MUTE_STATE_OFF);
                        LogUtil.info(TAG,"stop mute");

                        mPhoneCallType = PHONECALL_START_24K_48K;
                        retVal = HANDLED;
                        break;
                    }
                    case PHONECALL_START_32K_48K: {
                        LogUtil.info(TAG,"start tele 32k -> 48k");
                        mAudioResourceManager.subscribeCarPlayOkKey();

                        ResourceConst.AudioFocusRequest audioType =
                            ResourceConst.AudioFocusRequest
                            .AUDIOFOCUS_CARPLAY_TELEPHONY_FB;
                        mAudioResourceManager.requestTelAudioFocus(audioType);
                        mAudioFocusGained = true;
                        LogUtil.info(TAG, "AudioFocusGained");

                        requestChangeEntertainmentMute(MUTE_STATE_OFF);
                        LogUtil.info(TAG,"stop mute");

                        mPhoneCallType = PHONECALL_START_32K_48K;
                        retVal = HANDLED;
                        break;
                    }
                    case PHONECALL_START_48K_48K: {
                        LogUtil.info(TAG,"start tele 48k -> 48k");
                        mAudioResourceManager.subscribeCarPlayOkKey();

                        ResourceConst.AudioFocusRequest audioType =
                            ResourceConst.AudioFocusRequest
                            .AUDIOFOCUS_CARPLAY_TELEPHONY_FB;
                        mAudioResourceManager.requestTelAudioFocus(audioType);
                        mAudioFocusGained = true;
                        LogUtil.info(TAG, "AudioFocusGained");

                        requestChangeEntertainmentMute(MUTE_STATE_OFF);
                        LogUtil.info(TAG,"stop mute");

                        mPhoneCallType = PHONECALL_START_48K_48K;
                        retVal = HANDLED;
                        break;
                    }
                    default:
                        retVal = NOT_HANDLED;
                        break;
                }
                return retVal;
            }
        }

        class SiriToPhoneState extends State {
            @Override
            public void enter() {
                mCurState = mSiriToPhoneState;
                LogUtil.info(TAG, "SiriToPhoneState enter");
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case VOICE_RECOGNIZE_START: {
                        transitionTo(mPhoneCallState);
                        retVal = HANDLED;
                        break;
                    }
                    default:
                        retVal = NOT_HANDLED;
                        break;
                }
                return retVal;
            }
        }
        class PhoneCallState extends State {
            boolean mMicFocusGained;
            int mPhoneCallType = 0;

            @Override
            public void enter() {
                mCurState = mPhoneCallState;
                LogUtil.info(TAG, "PhoneCallState enter");

                mMicFocusGained = false;
                mAudioFocusGained = false;
                mPhoneCallType = 0;

                mAudioType = CpStackConst.STACK_AUDIO_MAIN_PHONE;
                mCpAudioFocusManager.phoneCallStart();

                // create a audio resouce changed, for appstate from alert to phone
                mCpAudioFocusManager.audioResourceChanged(CpConst
                    .CarPlayEntity.CARPLAY_ENTITY_CONTROLLER.ordinal());

            }

            public boolean isPhoneCallActived() {
                LogUtil.info(TAG, "isPhoneCallActived mPhoneCallType:" + mPhoneCallType);
                if (mPhoneCallType != 0) {
                    return true;
                } else {
                    return false;
                }
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal = NOT_HANDLED;
                switch (message.what) {
                    case PHONECALL_STOP: {

                        CpPowerOffManager.getInstance().carPlayPhoneStatusChanged(
                            CpConst.AppStatus.STATUS_OFF);
                        CpScreenOffManager.getInstance().carPlayPhoneStatusChanged(
                            CpConst.AppStatus.STATUS_OFF);

                        if (mPhoneCallType == PHONECALL_START_8K_8K) {
                            ResourceConst.AudioFocusRequest audioRequest =
                                ResourceConst.AudioFocusRequest
                                .AUDIOFOCUS_CARPLAY_TELEPHONY_NB_RELEASE;
                            mAudioResourceManager.requestTelAudioFocus(audioRequest);

                            mAudioResourceManager.requestMicFocus(ResourceConst.MicFocusRequest
                                .MICFOCUS_RELEASE_CARPLAY_TELEPHONY_NB, CARPLAY_TELEPHONY_8K_8K);
                        } else if (mPhoneCallType == PHONECALL_START_8K_16K) {
                            ResourceConst.AudioFocusRequest audioRequest =
                                ResourceConst.AudioFocusRequest
                                .AUDIOFOCUS_CARPLAY_TELEPHONY_RELEASE;
                            mAudioResourceManager.requestTelAudioFocus(audioRequest);

                            mAudioResourceManager.requestMicFocus(ResourceConst.MicFocusRequest
                                .MICFOCUS_RELEASE_CARPLAY_TELEPHONY, CARPLAY_TELEPHONY_8K_16K);
                        } else if (mPhoneCallType == PHONECALL_START_16K_16K) {
                            ResourceConst.AudioFocusRequest audioRequest =
                                ResourceConst.AudioFocusRequest
                                .AUDIOFOCUS_CARPLAY_TELEPHONY_RELEASE;
                            mAudioResourceManager.requestTelAudioFocus(audioRequest);

                            mAudioResourceManager.requestMicFocus(ResourceConst.MicFocusRequest
                                .MICFOCUS_RELEASE_CARPLAY_TELEPHONY, CARPLAY_TELEPHONY_16K_16K);
                        } else if (mPhoneCallType == PHONECALL_START_8K_24K) {
                            ResourceConst.AudioFocusRequest audioRequest =
                                ResourceConst.AudioFocusRequest
                                .AUDIOFOCUS_CARPLAY_FACETIME_RELEASE;
                            mAudioResourceManager.requestTelAudioFocus(audioRequest);

                            mAudioResourceManager.requestMicFocus(ResourceConst.MicFocusRequest
                                .MICFOCUS_RELEASE_CARPLAY_FACETIME, CARPLAY_TELEPHONY_8K_24K);
                        } else if (mPhoneCallType == PHONECALL_START_16K_24K) {
                            ResourceConst.AudioFocusRequest audioRequest =
                                ResourceConst.AudioFocusRequest
                                .AUDIOFOCUS_CARPLAY_FACETIME_RELEASE;
                            mAudioResourceManager.requestTelAudioFocus(audioRequest);

                            mAudioResourceManager.requestMicFocus(ResourceConst.MicFocusRequest
                                .MICFOCUS_RELEASE_CARPLAY_FACETIME, CARPLAY_TELEPHONY_16K_24K);
                        } else if (mPhoneCallType == PHONECALL_START_24K_24K) {
                            ResourceConst.AudioFocusRequest audioRequest =
                                ResourceConst.AudioFocusRequest
                                .AUDIOFOCUS_CARPLAY_FACETIME_RELEASE;
                            mAudioResourceManager.requestTelAudioFocus(audioRequest);

                            mAudioResourceManager.requestMicFocus(ResourceConst.MicFocusRequest
                                .MICFOCUS_RELEASE_CARPLAY_FACETIME, CARPLAY_TELEPHONY_24K_24K);
                        } else if (mPhoneCallType == PHONECALL_START_8K_32K) {
                            ResourceConst.AudioFocusRequest audioRequest =
                                ResourceConst.AudioFocusRequest
                                .AUDIOFOCUS_CARPLAY_TELEPHONY_SWB_RELEASE;
                            mAudioResourceManager.requestTelAudioFocus(audioRequest);

                            mAudioResourceManager.requestMicFocus(ResourceConst.MicFocusRequest
                                .MICFOCUS_RELEASE_CARPLAY_TELEPHONY_SWB, CARPLAY_TELEPHONY_8K_32K);
                        } else if (mPhoneCallType == PHONECALL_START_16K_32K) {
                            ResourceConst.AudioFocusRequest audioRequest =
                                ResourceConst.AudioFocusRequest
                                .AUDIOFOCUS_CARPLAY_TELEPHONY_SWB_RELEASE;
                            mAudioResourceManager.requestTelAudioFocus(audioRequest);

                            mAudioResourceManager.requestMicFocus(ResourceConst.MicFocusRequest
                                .MICFOCUS_RELEASE_CARPLAY_TELEPHONY_SWB, CARPLAY_TELEPHONY_16K_32K);
                        } else if (mPhoneCallType == PHONECALL_START_24K_32K) {
                            ResourceConst.AudioFocusRequest audioRequest =
                                ResourceConst.AudioFocusRequest
                                .AUDIOFOCUS_CARPLAY_TELEPHONY_SWB_RELEASE;
                            mAudioResourceManager.requestTelAudioFocus(audioRequest);

                            mAudioResourceManager.requestMicFocus(ResourceConst.MicFocusRequest
                                .MICFOCUS_RELEASE_CARPLAY_TELEPHONY_SWB, CARPLAY_TELEPHONY_24K_32K);
                        } else if (mPhoneCallType == PHONECALL_START_32K_32K) {
                            ResourceConst.AudioFocusRequest audioRequest =
                                ResourceConst.AudioFocusRequest
                                .AUDIOFOCUS_CARPLAY_TELEPHONY_SWB_RELEASE;
                            mAudioResourceManager.requestTelAudioFocus(audioRequest);

                            mAudioResourceManager.requestMicFocus(ResourceConst.MicFocusRequest
                                .MICFOCUS_RELEASE_CARPLAY_TELEPHONY_SWB, CARPLAY_TELEPHONY_32K_32K);
                        } else if (mPhoneCallType == PHONECALL_START_8K_48K) {
                            ResourceConst.AudioFocusRequest audioRequest =
                                ResourceConst.AudioFocusRequest
                                .AUDIOFOCUS_CARPLAY_TELEPHONY_FB_RELEASE;
                            mAudioResourceManager.requestTelAudioFocus(audioRequest);

                            mAudioResourceManager.requestMicFocus(ResourceConst.MicFocusRequest
                                .MICFOCUS_RELEASE_CARPLAY_TELEPHONY_FB, CARPLAY_TELEPHONY_8K_48K);
                        } else if (mPhoneCallType == PHONECALL_START_16K_48K) {
                            ResourceConst.AudioFocusRequest audioRequest =
                                ResourceConst.AudioFocusRequest
                                .AUDIOFOCUS_CARPLAY_TELEPHONY_FB_RELEASE;
                            mAudioResourceManager.requestTelAudioFocus(audioRequest);

                            mAudioResourceManager.requestMicFocus(ResourceConst.MicFocusRequest
                                .MICFOCUS_RELEASE_CARPLAY_TELEPHONY_FB, CARPLAY_TELEPHONY_16K_48K);
                        } else if (mPhoneCallType == PHONECALL_START_24K_48K) {
                            ResourceConst.AudioFocusRequest audioRequest =
                                ResourceConst.AudioFocusRequest
                                .AUDIOFOCUS_CARPLAY_TELEPHONY_FB_RELEASE;
                            mAudioResourceManager.requestTelAudioFocus(audioRequest);

                            mAudioResourceManager.requestMicFocus(ResourceConst.MicFocusRequest
                                .MICFOCUS_RELEASE_CARPLAY_TELEPHONY_FB, CARPLAY_TELEPHONY_24K_48K);
                        } else if (mPhoneCallType == PHONECALL_START_32K_48K) {
                            ResourceConst.AudioFocusRequest audioRequest =
                                ResourceConst.AudioFocusRequest
                                .AUDIOFOCUS_CARPLAY_TELEPHONY_FB_RELEASE;
                            mAudioResourceManager.requestTelAudioFocus(audioRequest);

                            mAudioResourceManager.requestMicFocus(ResourceConst.MicFocusRequest
                                .MICFOCUS_RELEASE_CARPLAY_TELEPHONY_FB, CARPLAY_TELEPHONY_32K_48K);
                        } else if (mPhoneCallType == PHONECALL_START_48K_48K) {
                            ResourceConst.AudioFocusRequest audioRequest =
                                ResourceConst.AudioFocusRequest
                                .AUDIOFOCUS_CARPLAY_TELEPHONY_FB_RELEASE;
                            mAudioResourceManager.requestTelAudioFocus(audioRequest);

                            mAudioResourceManager.requestMicFocus(ResourceConst.MicFocusRequest
                                .MICFOCUS_RELEASE_CARPLAY_TELEPHONY_FB, CARPLAY_TELEPHONY_48K_48K);
                        }

                        LogUtil.info(TAG,"phone ending, mPlayNeedReSend = " + mPlayNeedReSend);

                        if (mPlayNeedReSend) {
                            mPlayNeedReSend = false;
                            mAudioResourceManager.playAudio();
                        }

                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case PHONECALL_START_8K_8K: {
                        LogUtil.info(TAG,"start tele 8k -> 8k");
                        mAudioResourceManager.subscribeCarPlayOkKey();

                        ResourceConst.AudioFocusRequest audioType =
                            ResourceConst.AudioFocusRequest
                            .AUDIOFOCUS_CARPLAY_TELEPHONY_NB;
                        mAudioResourceManager.requestTelAudioFocus(audioType);
                        mAudioFocusGained = true;
                        LogUtil.info(TAG, "AudioFocusGained");

                        requestChangeEntertainmentMute(MUTE_STATE_OFF);
                        LogUtil.info(TAG,"stop mute");

                        mPhoneCallType = PHONECALL_START_8K_8K;
                        retVal = HANDLED;
                        break;
                    }
                    case PHONECALL_START_8K_16K: {
                        LogUtil.info(TAG,"start tele 8k -> 16k");
                        mAudioResourceManager.subscribeCarPlayOkKey();

                        ResourceConst.AudioFocusRequest audioType =
                            ResourceConst.AudioFocusRequest
                            .AUDIOFOCUS_CARPLAY_TELEPHONY;
                        mAudioResourceManager.requestTelAudioFocus(audioType);
                        mAudioFocusGained = true;
                        LogUtil.info(TAG, "AudioFocusGained");

                        requestChangeEntertainmentMute(MUTE_STATE_OFF);
                        LogUtil.info(TAG,"stop mute");

                        mPhoneCallType = PHONECALL_START_8K_16K;
                        retVal = HANDLED;
                        break;
                    }
                    case PHONECALL_START_16K_16K: {
                        LogUtil.info(TAG,"start tele 16k -> 16k");
                        mAudioResourceManager.subscribeCarPlayOkKey();

                        ResourceConst.AudioFocusRequest audioType =
                            ResourceConst.AudioFocusRequest
                            .AUDIOFOCUS_CARPLAY_TELEPHONY;
                        mAudioResourceManager.requestTelAudioFocus(audioType);
                        mAudioFocusGained = true;
                        LogUtil.info(TAG, "AudioFocusGained");

                        requestChangeEntertainmentMute(MUTE_STATE_OFF);
                        LogUtil.info(TAG,"stop mute");

                        mPhoneCallType = PHONECALL_START_16K_16K;
                        retVal = HANDLED;
                        break;
                    }
                    case PHONECALL_START_8K_24K: {
                        LogUtil.info(TAG,"start tele 8k --> 24k Facetime");
                        mAudioResourceManager.subscribeCarPlayOkKey();

                        ResourceConst.AudioFocusRequest audioType =
                            ResourceConst.AudioFocusRequest
                            .AUDIOFOCUS_CARPLAY_FACETIME;
                        mAudioResourceManager.requestTelAudioFocus(audioType);
                        mAudioFocusGained = true;
                        LogUtil.info(TAG, "AudioFocusGained");

                        requestChangeEntertainmentMute(MUTE_STATE_OFF);
                        LogUtil.info(TAG,"stop mute");

                        mPhoneCallType = PHONECALL_START_8K_24K;
                        retVal = HANDLED;
                        break;
                    }
                    case PHONECALL_START_16K_24K: {
                        LogUtil.info(TAG,"start tele 16k --> 24k Facetime");
                        mAudioResourceManager.subscribeCarPlayOkKey();

                        ResourceConst.AudioFocusRequest audioType =
                            ResourceConst.AudioFocusRequest
                            .AUDIOFOCUS_CARPLAY_FACETIME;
                        mAudioResourceManager.requestTelAudioFocus(audioType);
                        mAudioFocusGained = true;
                        LogUtil.info(TAG, "AudioFocusGained");

                        requestChangeEntertainmentMute(MUTE_STATE_OFF);
                        LogUtil.info(TAG,"stop mute");

                        mPhoneCallType = PHONECALL_START_16K_24K;
                        retVal = HANDLED;
                        break;
                    }
                    case PHONECALL_START_24K_24K: {
                        LogUtil.info(TAG,"start tele 24k --> 24k Facetime");
                        mAudioResourceManager.subscribeCarPlayOkKey();

                        ResourceConst.AudioFocusRequest audioType =
                            ResourceConst.AudioFocusRequest
                            .AUDIOFOCUS_CARPLAY_FACETIME;
                        mAudioResourceManager.requestTelAudioFocus(audioType);
                        mAudioFocusGained = true;
                        LogUtil.info(TAG, "AudioFocusGained");

                        requestChangeEntertainmentMute(MUTE_STATE_OFF);
                        LogUtil.info(TAG,"stop mute");

                        mPhoneCallType = PHONECALL_START_24K_24K;
                        retVal = HANDLED;
                        break;
                    }
                    case PHONECALL_START_8K_32K: {
                        LogUtil.info(TAG,"start tele 8k --> 32k");
                        mAudioResourceManager.subscribeCarPlayOkKey();

                        ResourceConst.AudioFocusRequest audioType =
                            ResourceConst.AudioFocusRequest
                            .AUDIOFOCUS_CARPLAY_TELEPHONY_SWB;
                        mAudioResourceManager.requestTelAudioFocus(audioType);
                        mAudioFocusGained = true;
                        LogUtil.info(TAG, "AudioFocusGained");

                        requestChangeEntertainmentMute(MUTE_STATE_OFF);
                        LogUtil.info(TAG,"stop mute");

                        mPhoneCallType = PHONECALL_START_8K_32K;
                        retVal = HANDLED;
                        break;
                    }
                    case PHONECALL_START_16K_32K: {
                        LogUtil.info(TAG,"start tele 16k -> 32k");
                        mAudioResourceManager.subscribeCarPlayOkKey();

                        ResourceConst.AudioFocusRequest audioType =
                            ResourceConst.AudioFocusRequest
                            .AUDIOFOCUS_CARPLAY_TELEPHONY_SWB;
                        mAudioResourceManager.requestTelAudioFocus(audioType);
                        mAudioFocusGained = true;
                        LogUtil.info(TAG, "AudioFocusGained");

                        requestChangeEntertainmentMute(MUTE_STATE_OFF);
                        LogUtil.info(TAG,"stop mute");

                        mPhoneCallType = PHONECALL_START_16K_32K;
                        retVal = HANDLED;
                        break;
                    }
                    case PHONECALL_START_24K_32K: {
                        LogUtil.info(TAG,"start tele 24k -> 32k");
                        mAudioResourceManager.subscribeCarPlayOkKey();

                        ResourceConst.AudioFocusRequest audioType =
                            ResourceConst.AudioFocusRequest
                            .AUDIOFOCUS_CARPLAY_TELEPHONY_SWB;
                        mAudioResourceManager.requestTelAudioFocus(audioType);
                        mAudioFocusGained = true;
                        LogUtil.info(TAG, "AudioFocusGained");

                        requestChangeEntertainmentMute(MUTE_STATE_OFF);
                        LogUtil.info(TAG,"stop mute");

                        mPhoneCallType = PHONECALL_START_24K_32K;
                        retVal = HANDLED;
                        break;
                    }
                    case PHONECALL_START_32K_32K: {
                        LogUtil.info(TAG,"start tele 32k -> 32k");
                        mAudioResourceManager.subscribeCarPlayOkKey();

                        ResourceConst.AudioFocusRequest audioType =
                            ResourceConst.AudioFocusRequest
                            .AUDIOFOCUS_CARPLAY_TELEPHONY_SWB;
                        mAudioResourceManager.requestTelAudioFocus(audioType);
                        mAudioFocusGained = true;
                        LogUtil.info(TAG, "AudioFocusGained");

                        requestChangeEntertainmentMute(MUTE_STATE_OFF);
                        LogUtil.info(TAG,"stop mute");

                        mPhoneCallType = PHONECALL_START_32K_32K;
                        retVal = HANDLED;
                        break;
                    }
                    case PHONECALL_START_8K_48K: {
                        LogUtil.info(TAG,"start tele 8k -> 48k");
                        mAudioResourceManager.subscribeCarPlayOkKey();

                        ResourceConst.AudioFocusRequest audioType =
                            ResourceConst.AudioFocusRequest
                            .AUDIOFOCUS_CARPLAY_TELEPHONY_FB;
                        mAudioResourceManager.requestTelAudioFocus(audioType);
                        mAudioFocusGained = true;
                        LogUtil.info(TAG, "AudioFocusGained");

                        requestChangeEntertainmentMute(MUTE_STATE_OFF);
                        LogUtil.info(TAG,"stop mute");

                        mPhoneCallType = PHONECALL_START_8K_48K;
                        retVal = HANDLED;
                        break;
                    }
                    case PHONECALL_START_16K_48K: {
                        LogUtil.info(TAG,"start tele 16k -> 48k");
                        mAudioResourceManager.subscribeCarPlayOkKey();

                        ResourceConst.AudioFocusRequest audioType =
                            ResourceConst.AudioFocusRequest
                            .AUDIOFOCUS_CARPLAY_TELEPHONY_FB;
                        mAudioResourceManager.requestTelAudioFocus(audioType);
                        mAudioFocusGained = true;
                        LogUtil.info(TAG, "AudioFocusGained");

                        requestChangeEntertainmentMute(MUTE_STATE_OFF);
                        LogUtil.info(TAG,"stop mute");

                        mPhoneCallType = PHONECALL_START_16K_48K;
                        retVal = HANDLED;
                        break;
                    }
                    case PHONECALL_START_24K_48K: {
                        LogUtil.info(TAG,"start tele 24k -> 48k");
                        mAudioResourceManager.subscribeCarPlayOkKey();

                        ResourceConst.AudioFocusRequest audioType =
                            ResourceConst.AudioFocusRequest
                            .AUDIOFOCUS_CARPLAY_TELEPHONY_FB;
                        mAudioResourceManager.requestTelAudioFocus(audioType);
                        mAudioFocusGained = true;
                        LogUtil.info(TAG, "AudioFocusGained");

                        requestChangeEntertainmentMute(MUTE_STATE_OFF);
                        LogUtil.info(TAG,"stop mute");

                        mPhoneCallType = PHONECALL_START_24K_48K;
                        retVal = HANDLED;
                        break;
                    }
                    case PHONECALL_START_32K_48K: {
                        LogUtil.info(TAG,"start tele 32k -> 48k");
                        mAudioResourceManager.subscribeCarPlayOkKey();

                        ResourceConst.AudioFocusRequest audioType =
                            ResourceConst.AudioFocusRequest
                            .AUDIOFOCUS_CARPLAY_TELEPHONY_FB;
                        mAudioResourceManager.requestTelAudioFocus(audioType);
                        mAudioFocusGained = true;
                        LogUtil.info(TAG, "AudioFocusGained");

                        requestChangeEntertainmentMute(MUTE_STATE_OFF);
                        LogUtil.info(TAG,"stop mute");

                        mPhoneCallType = PHONECALL_START_32K_48K;
                        retVal = HANDLED;
                        break;
                    }
                    case PHONECALL_START_48K_48K: {
                        LogUtil.info(TAG,"start tele 48k -> 48k");
                        mAudioResourceManager.subscribeCarPlayOkKey();

                        ResourceConst.AudioFocusRequest audioType =
                            ResourceConst.AudioFocusRequest
                            .AUDIOFOCUS_CARPLAY_TELEPHONY_FB;
                        mAudioResourceManager.requestTelAudioFocus(audioType);
                        mAudioFocusGained = true;
                        LogUtil.info(TAG, "AudioFocusGained");

                        requestChangeEntertainmentMute(MUTE_STATE_OFF);
                        LogUtil.info(TAG,"stop mute");

                        mPhoneCallType = PHONECALL_START_48K_48K;
                        retVal = HANDLED;
                        break;
                    }
                    default:
                        retVal = NOT_HANDLED;
                        break;
                }
                return retVal;
            }
        }

        class DuckState extends State {
            @Override
            public void enter() {
                mCurState = mDuckState;
                LogUtil.info(TAG, "DuckState enter");
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case UNDUCK_START: {
                        requestDuckAudioFocus(CpStackConst.STACK_AUDIO_MAIN_UNDUCK);
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    default:
                        retVal = NOT_HANDLED;
                        break;
                }
                return retVal;
            }
        }

        private void requestDuckAudioFocus(int audioType) {
        }

        private int requestAudioFocus(int audioType) {
            return mAudioResourceManager.requestAudioFocus(audioType);
        }

        private void releaseAudioFocus(int audioType) {
            mAudioResourceManager.releaseAudioFocus(audioType);
        }

        private void requestChangeEntertainmentMute(int muteState) {
            mAudioResourceManager.requestChangeEntertainmentMute(muteState);
        }

        public boolean getPhoneCallActive() {
            LogUtil.info(TAG, "getAppStateActive current state = "
                + getCurState().getName());
            if (((getCurState() == mPhoneCallAlertState)
                && mPhoneCallAlertState.isPhoneCallActived())
                || ((getCurState() == mPhoneCallState)
                && mPhoneCallState.isPhoneCallActived())) {
                return true;
            }
            return false;
        }

        public void startSiriEndTimer() {
            LogUtil.info(TAG, "startSiriEndTimer");
            onSiriWaitHandler();
            mSiriWaitEndTimer.schedule(mSiriWaitEndTask, SIRI_END_WAIT_TIME);
        }

        public void stopSiriEndTimer() {
            LogUtil.info(TAG, "stopSiriEndTimer");
            mSiriWaitEndTask.cancel();
        }

        public void onSiriWaitHandler() {
            mSiriWaitEndTask = new TimerTask() {
                @Override
                public void run() {
                    LogUtil.info(TAG, "onSiriWaitHandler");
                    stopSiriEndTimer();
                    timeEnd();
                }
            };
        }

        public void timeEnd() {
            this.sendMessage(TIMER_END);
        }

        public IState getCurState() {
            return mCurState;
        }

        public void setPlayReSendFlag() {
            LogUtil.info(TAG, "setPlayReSendFlag");
            mPlayNeedReSend = true;
        }

        public void checkIsAudioFocusGained() {
            if (mAudioFocusGained) {
                LogUtil.info(TAG, "audio focus already gained");
                return;
            }

            int tryCnt = 0;
            while (!mAudioFocusGained && (tryCnt++ < AUDIO_FOCUS_GAIN_WAIT_CNT)) {
                SystemClock.sleep(SLEEP_10);
                LogUtil.info(TAG, "audio focus is not gained, wait 10ms " + tryCnt);
            }
            return;
        }

        public void clearLocalInfo() {
            mSiriInterruptedByPhone = false;
            mCallTypeBeforeAppState = -1;
        }

        public void setCallTypeBeforeAppState(int type) {
            LogUtil.info(TAG, "setCallTypeBeforeAppState type = " + type);
            mCallTypeBeforeAppState = type;
        }

        public void clearCallTypeBeforeAppState() {
            LogUtil.info(TAG, "clearCallTypeBeforeAppState");
            mCallTypeBeforeAppState = -1;
        }

    }

    /**
     * resource change notification.
     */
    public void resourceChanged(int screenEntity, int audioEntity) {
        LogUtil.info(TAG, "resourceChanged mPreAudioEntity:" + mPreAudioEntity
                + ", mPreScreenEntity" + mPreScreenEntity + ", mIsAfterPowerOffSiri" + mIsAfterPowerOffSiri);
        mIsNeedMute = false;
        if (audioEntity == CpConst.CarPlayEntity.CARPLAY_ENTITY_ACCESSORY.ordinal()
                && mPreAudioEntity == CpConst.CarPlayEntity.CARPLAY_ENTITY_CONTROLLER.ordinal()) {
            if (mIsAfterPowerOffSiri) {
                if (mPreScreenEntity == CpConst.CarPlayEntity.CARPLAY_ENTITY_CONTROLLER.ordinal()
                        && screenEntity == CpConst.CarPlayEntity.CARPLAY_ENTITY_CONTROLLER.ordinal()) {
                    mIsNeedMute = true;
                }
                mIsAfterPowerOffSiri = false;
            }
        }
        mPreAudioEntity = audioEntity;
        mPreScreenEntity = screenEntity;
    }

    /**
     * app state change notification.
     */
    public void appStateChanged(int phoneEntity,
            int tbtEntity, int speechEntity, int speechMode) {
        LogUtil.info(TAG, "receive appStateChanged phoneEntity = " + phoneEntity
            + " tbtEntity = " + tbtEntity + " speechEntity = " + speechEntity
            + " speechMode = " + speechMode);

        if (speechMode == CpStackConst.STACK_SPEECH_NONE) {
            if (isSiri && speechEntity != CpStackConst.STACK_ENTITY_CONTROLLER) {
                // x x !1 -1
                mAppStateMachine.sendMessage(SIRI_STOP);
                isSiri = false;
            }

            if (isPhone && phoneEntity != CpStackConst.STACK_ENTITY_CONTROLLER) {
                // !1 x x -1
                mAppStateMachine.sendMessage(PHONECALL_STOP);
                isPhone = false;
            }

            if (isTbt && tbtEntity != CpStackConst.STACK_ENTITY_CONTROLLER) {
                // x !1 x -1
                mCpNaviActivity = false;
                CarPlayNaviFocusManager.getInstance().carPlayNaviStop();
                isTbt = false;
            }
        }

        if (!isSiri && (speechEntity == CpStackConst.STACK_ENTITY_CONTROLLER)
                && (phoneEntity == CpStackConst.STACK_ENTITY_NONE)) {
            isSiri = true;
            // 0 X 1 X
            mAppStateMachine.sendMessage(VOICE_RECOGNIZE_START);
        }

        if (!isPhone && (phoneEntity == CpStackConst.STACK_ENTITY_CONTROLLER)) {
            isPhone = true;
            // 1 X X X
            mAppStateMachine.clearCallTypeBeforeAppState();
            mAppStateMachine.sendMessage(PHONECALL_ALERT_START);
        }

        if (!isTbt && (tbtEntity == CpStackConst.STACK_ENTITY_CONTROLLER)
            && (phoneEntity == CpStackConst.STACK_ENTITY_NONE)) {
            isTbt = true;
            // 0 1 X X
            mCpNaviActivity = true;
            CarPlayNaviFocusManager.getInstance().carPlayNaviStart();
        }
    }

    /**
     * notification from iPhone, release telephone audio focus when teardown.
     */
    public void notification(int notify, int param1, int param2, int param3) {
        // CACDF-136317 release telephone audio focus by audio teardown.
        if (notify == CpStackConst.STACK_EVENT_NOTIFIY_AUDIO_MAIN_STARTED) {
            Integer type = Integer.valueOf(param1);
            saveCurrentMainAudioType(type);
        } else if ((notify == CpStackConst.STACK_EVENT_NOTIFIY_AUDIO_MAIN_STOPPED)) {
            int type = getCurrentMainAudioType();
            if ((type == CpStackConst.STACK_AUDIO_MAIN_PHONE) && getPhoneCallActive()) {
                LogUtil.info(TAG, "releaseTelAudioFocus");
                mAppStateMachine.sendMessage(PHONECALL_STOP);
            }
        }
    }

    private void saveCurrentMainAudioType(Integer type) {
        LogUtil.info(TAG, "saveCurrentMainAudioType type: " + type);
        if (mQueue != null) {
            mQueue.offer(type);
        }
    }

    private int getCurrentMainAudioType() {
        Integer type = Integer.valueOf(-1);
        if ((mQueue != null) && (mQueue.peek() != null)) {
            try {
                type = mQueue.poll(AUDIO_TYPE_POLLING_INTERVAL_MS,
                    TimeUnit.MILLISECONDS);
            } catch (InterruptedException exception) {
                LogUtil.info(TAG, "getCurrentMainAudioType exception: " + exception);
                Thread.currentThread().interrupt();
            }
        }
        LogUtil.info(TAG, "getCurrentMainAudioType type: " + type.intValue());
        return type.intValue();
    }

    private void clearCurrentMainAudioType() {
        LogUtil.info(TAG, "clearCurrentMainAudioType ");
        if (!mQueue.isEmpty()) {
            mQueue.clear();
        }
    }


    public void musicFocusGained() {
        LogUtil.info(TAG, "musicFocusGained");
        mAppStateMachine.sendMessage(MUSIC_START);
    }

    /**
     * Check if Phone audio focus gained.
     */
    public void checkPhoneAudioFocusGained() {
        mAppStateMachine.checkIsAudioFocusGained();
    }

    /**
     *  This method is used to indicate audio request.
     *
     */
    public int phoneAudioResourceRequest(int sampleRate, int vocoderSampleRate) {
        /*
         * CarPlay Tel 8k
         * Addr: 32
         * Usecase: USECASE_CARPLAY
         * Sample rate: SAMPLING_8000
         * ConfigData: SSE_CP_Tel_NB.scd

         * CarPlay Tel 8k->16k(perform upsampling in iPhone)
         * Addr: 4
         * Usecase: USECASE_CARPLAY
         * Sample rate: SAMPLING_16000
         * ConfigData: SSE_CP_Tel_NB_16k.scd

         * CarPlay Tel 16k
         * Addr: 4
         * Usecase: USECASE_CARPLAY
         * Sample rate: SAMPLING_16000
         * ConfigData: SSE_CP_Tel_WB.scd
        */

        if (sampleRate == SAMPLE_RATE_8K) {

            if (vocoderSampleRate == SAMPLE_RATE_8K) {
                if (isPhoneCallAlertState()) {
                    mAppStateMachine.sendMessage(PHONECALL_START_8K_8K);
                } else {
                    // two possible sequence:
                    // current state is in idle
                    // or current state is switching to PhoneAlertState.
                    // So, need check the value after switched to PhoneAlertState.
                    mAppStateMachine.setCallTypeBeforeAppState(PHONECALL_START_8K_8K);
                    mAppStateMachine.sendMessage(PHONECALL_ALERT_START);
                }

                mAudioResourceManager
                    .requestMicFocus(ResourceConst.MicFocusRequest
                        .MICFOCUS_REQUEST_CARPLAY_TELEPHONY_NB,
                        CARPLAY_TELEPHONY_8K_8K);
            } else {
                if (isPhoneCallAlertState()) {
                    mAppStateMachine.sendMessage(PHONECALL_START_8K_8K);
                } else {
                    // two possible sequence:
                    // current state is in idle
                    // or current state is switching to PhoneAlertState.
                    // So, need check the value after switched to PhoneAlertState.
                    mAppStateMachine.setCallTypeBeforeAppState(PHONECALL_START_8K_8K);
                    mAppStateMachine.sendMessage(PHONECALL_ALERT_START);
                }

                mAudioResourceManager
                    .requestMicFocus(ResourceConst.MicFocusRequest
                        .MICFOCUS_REQUEST_CARPLAY_TELEPHONY_NB,
                        CARPLAY_TELEPHONY_8K_8K);
            }

        } else if (sampleRate == SAMPLE_RATE_16K) {

            if (vocoderSampleRate == SAMPLE_RATE_8K) {
                if (isPhoneCallAlertState()) {
                    mAppStateMachine.sendMessage(PHONECALL_START_8K_16K);
                } else {
                    mAppStateMachine.setCallTypeBeforeAppState(PHONECALL_START_8K_16K);
                    mAppStateMachine.sendMessage(PHONECALL_ALERT_START);
                }

                mAudioResourceManager
                    .requestMicFocus(ResourceConst.MicFocusRequest
                        .MICFOCUS_REQUEST_CARPLAY_TELEPHONY,
                        CARPLAY_TELEPHONY_8K_16K);
            } else if (vocoderSampleRate == SAMPLE_RATE_16K)  {
                if (isPhoneCallAlertState()) {
                    mAppStateMachine.sendMessage(PHONECALL_START_16K_16K);
                } else {
                    mAppStateMachine.setCallTypeBeforeAppState(PHONECALL_START_16K_16K);
                    mAppStateMachine.sendMessage(PHONECALL_ALERT_START);
                }

                mAudioResourceManager
                    .requestMicFocus(ResourceConst.MicFocusRequest
                    .MICFOCUS_REQUEST_CARPLAY_TELEPHONY,
                     CARPLAY_TELEPHONY_16K_16K);
            } else {
                if (isPhoneCallAlertState()) {
                    mAppStateMachine.sendMessage(PHONECALL_START_16K_16K);
                } else {
                    mAppStateMachine.setCallTypeBeforeAppState(PHONECALL_START_16K_16K);
                    mAppStateMachine.sendMessage(PHONECALL_ALERT_START);
                }

                mAudioResourceManager
                    .requestMicFocus(ResourceConst.MicFocusRequest
                    .MICFOCUS_REQUEST_CARPLAY_TELEPHONY,
                    CARPLAY_TELEPHONY_16K_16K);
            }

        } else if (sampleRate == SAMPLE_RATE_24K) {
            if (vocoderSampleRate == SAMPLE_RATE_8K) {
                if (isPhoneCallAlertState()) {
                    mAppStateMachine.sendMessage(PHONECALL_START_8K_24K);
                } else {
                    mAppStateMachine.setCallTypeBeforeAppState(PHONECALL_START_8K_24K);
                    mAppStateMachine.sendMessage(PHONECALL_ALERT_START);
                }

                mAudioResourceManager
                    .requestMicFocus(ResourceConst.MicFocusRequest
                        .MICFOCUS_REQUEST_CARPLAY_FACETIME,
                        CARPLAY_TELEPHONY_8K_24K);
            } else if (vocoderSampleRate == SAMPLE_RATE_16K) {
                if (isPhoneCallAlertState()) {
                    mAppStateMachine.sendMessage(PHONECALL_START_16K_24K);
                } else {
                    mAppStateMachine.setCallTypeBeforeAppState(PHONECALL_START_16K_24K);
                    mAppStateMachine.sendMessage(PHONECALL_ALERT_START);
                }

                mAudioResourceManager
                    .requestMicFocus(ResourceConst.MicFocusRequest
                        .MICFOCUS_REQUEST_CARPLAY_FACETIME,
                        CARPLAY_TELEPHONY_16K_24K);
            } else if (vocoderSampleRate == SAMPLE_RATE_24K) {
                if (isPhoneCallAlertState()) {
                    mAppStateMachine.sendMessage(PHONECALL_START_24K_24K);
                } else {
                    mAppStateMachine.setCallTypeBeforeAppState(PHONECALL_START_24K_24K);
                    mAppStateMachine.sendMessage(PHONECALL_ALERT_START);
                }

                mAudioResourceManager
                    .requestMicFocus(ResourceConst.MicFocusRequest
                        .MICFOCUS_REQUEST_CARPLAY_FACETIME,
                        CARPLAY_TELEPHONY_24K_24K);
            } else {
                if (isPhoneCallAlertState()) {
                    mAppStateMachine.sendMessage(PHONECALL_START_24K_24K);
                } else {
                    mAppStateMachine.setCallTypeBeforeAppState(PHONECALL_START_24K_24K);
                    mAppStateMachine.sendMessage(PHONECALL_ALERT_START);
                }

                mAudioResourceManager
                    .requestMicFocus(ResourceConst.MicFocusRequest
                        .MICFOCUS_REQUEST_CARPLAY_FACETIME,
                        CARPLAY_TELEPHONY_24K_24K);
            }

        } else if (sampleRate == SAMPLE_RATE_32K) {

            if (vocoderSampleRate == SAMPLE_RATE_8K) {
                if (isPhoneCallAlertState()) {
                    mAppStateMachine.sendMessage(PHONECALL_START_8K_32K);
                } else {
                    mAppStateMachine.setCallTypeBeforeAppState(PHONECALL_START_8K_32K);
                    mAppStateMachine.sendMessage(PHONECALL_ALERT_START);
                }

                mAudioResourceManager
                    .requestMicFocus(ResourceConst.MicFocusRequest
                        .MICFOCUS_REQUEST_CARPLAY_TELEPHONY_SWB,
                        CARPLAY_TELEPHONY_8K_32K);
            } else if (vocoderSampleRate == SAMPLE_RATE_16K) {
                if (isPhoneCallAlertState()) {
                    mAppStateMachine.sendMessage(PHONECALL_START_16K_32K);
                } else {
                    mAppStateMachine.setCallTypeBeforeAppState(PHONECALL_START_16K_32K);
                    mAppStateMachine.sendMessage(PHONECALL_ALERT_START);
                }

                mAudioResourceManager
                    .requestMicFocus(ResourceConst.MicFocusRequest
                        .MICFOCUS_REQUEST_CARPLAY_TELEPHONY_SWB,
                        CARPLAY_TELEPHONY_16K_32K);
            } else if (vocoderSampleRate == SAMPLE_RATE_24K) {
                if (isPhoneCallAlertState()) {
                    mAppStateMachine.sendMessage(PHONECALL_START_24K_32K);
                } else {
                    mAppStateMachine.setCallTypeBeforeAppState(PHONECALL_START_24K_32K);
                    mAppStateMachine.sendMessage(PHONECALL_ALERT_START);
                }

                mAudioResourceManager
                    .requestMicFocus(ResourceConst.MicFocusRequest
                        .MICFOCUS_REQUEST_CARPLAY_TELEPHONY_SWB,
                        CARPLAY_TELEPHONY_24K_32K);
            } else if (vocoderSampleRate == SAMPLE_RATE_32K) {
                if (isPhoneCallAlertState()) {
                    mAppStateMachine.sendMessage(PHONECALL_START_32K_32K);
                } else {
                    mAppStateMachine.setCallTypeBeforeAppState(PHONECALL_START_32K_32K);
                    mAppStateMachine.sendMessage(PHONECALL_ALERT_START);
                }

                mAudioResourceManager
                    .requestMicFocus(ResourceConst.MicFocusRequest
                        .MICFOCUS_REQUEST_CARPLAY_TELEPHONY_SWB,
                        CARPLAY_TELEPHONY_32K_32K);
            } else {
                if (isPhoneCallAlertState()) {
                    mAppStateMachine.sendMessage(PHONECALL_START_32K_32K);
                } else {
                    mAppStateMachine.setCallTypeBeforeAppState(PHONECALL_START_32K_32K);
                    mAppStateMachine.sendMessage(PHONECALL_ALERT_START);
                }

                mAudioResourceManager
                    .requestMicFocus(ResourceConst.MicFocusRequest
                        .MICFOCUS_REQUEST_CARPLAY_TELEPHONY_SWB,
                        CARPLAY_TELEPHONY_32K_32K);
            }
        } else if (sampleRate == SAMPLE_RATE_48K) {

            if (vocoderSampleRate == SAMPLE_RATE_8K) {
                if (isPhoneCallAlertState()) {
                    mAppStateMachine.sendMessage(PHONECALL_START_8K_48K);
                } else {
                    mAppStateMachine.setCallTypeBeforeAppState(PHONECALL_START_8K_48K);
                    mAppStateMachine.sendMessage(PHONECALL_ALERT_START);
                }

                mAudioResourceManager
                    .requestMicFocus(ResourceConst.MicFocusRequest
                        .MICFOCUS_REQUEST_CARPLAY_TELEPHONY_FB,
                        CARPLAY_TELEPHONY_8K_48K);
            } else if (vocoderSampleRate == SAMPLE_RATE_16K) {
                if (isPhoneCallAlertState()) {
                    mAppStateMachine.sendMessage(PHONECALL_START_16K_48K);
                } else {
                    mAppStateMachine.setCallTypeBeforeAppState(PHONECALL_START_16K_48K);
                    mAppStateMachine.sendMessage(PHONECALL_ALERT_START);
                }

                mAudioResourceManager
                    .requestMicFocus(ResourceConst.MicFocusRequest
                        .MICFOCUS_REQUEST_CARPLAY_TELEPHONY_FB,
                        CARPLAY_TELEPHONY_16K_48K);
            } else if (vocoderSampleRate == SAMPLE_RATE_24K) {
                if (isPhoneCallAlertState()) {
                    mAppStateMachine.sendMessage(PHONECALL_START_24K_48K);
                } else {
                    mAppStateMachine.setCallTypeBeforeAppState(PHONECALL_START_24K_48K);
                    mAppStateMachine.sendMessage(PHONECALL_ALERT_START);
                }

                mAudioResourceManager
                    .requestMicFocus(ResourceConst.MicFocusRequest
                        .MICFOCUS_REQUEST_CARPLAY_TELEPHONY_FB,
                        CARPLAY_TELEPHONY_24K_48K);
            } else if (vocoderSampleRate == SAMPLE_RATE_32K) {
                if (isPhoneCallAlertState()) {
                    mAppStateMachine.sendMessage(PHONECALL_START_32K_48K);
                } else {
                    mAppStateMachine.setCallTypeBeforeAppState(PHONECALL_START_32K_48K);
                    mAppStateMachine.sendMessage(PHONECALL_ALERT_START);
                }

                mAudioResourceManager
                    .requestMicFocus(ResourceConst.MicFocusRequest
                        .MICFOCUS_REQUEST_CARPLAY_TELEPHONY_FB,
                        CARPLAY_TELEPHONY_32K_48K);
            } else if (vocoderSampleRate == SAMPLE_RATE_48K) {
                if (isPhoneCallAlertState()) {
                    mAppStateMachine.sendMessage(PHONECALL_START_48K_48K);
                } else {
                    mAppStateMachine.setCallTypeBeforeAppState(PHONECALL_START_48K_48K);
                    mAppStateMachine.sendMessage(PHONECALL_ALERT_START);
                }

                mAudioResourceManager
                    .requestMicFocus(ResourceConst.MicFocusRequest
                        .MICFOCUS_REQUEST_CARPLAY_TELEPHONY_FB,
                        CARPLAY_TELEPHONY_48K_48K);
            } else {
                if (isPhoneCallAlertState()) {
                    mAppStateMachine.sendMessage(PHONECALL_START_48K_48K);
                } else {
                    mAppStateMachine.setCallTypeBeforeAppState(PHONECALL_START_48K_48K);
                    mAppStateMachine.sendMessage(PHONECALL_ALERT_START);
                }

                mAudioResourceManager
                    .requestMicFocus(ResourceConst.MicFocusRequest
                        .MICFOCUS_REQUEST_CARPLAY_TELEPHONY_FB,
                        CARPLAY_TELEPHONY_48K_48K);
            }
        }

        return 0;
    }

    /**
     * Called by CarPlayStack disable bluetooth via HFP phone.
     */
    public void disableBluetooth() {
        LogUtil.info(TAG, "disableBluetooth and start mute on");
        mAppStateMachine.requestChangeEntertainmentMute(MUTE_STATE_ON);
        startMuteEndTimer();
    }

    private void startMuteEndTimer() {
        LogUtil.info(TAG, "startMuteEndTimer");
        onMuteWaitHandler();
        mMuteWaitEndTimer.schedule(mMuteWaitEndTask, BT_PHONE_END_MUTE_OFF);
    }

    private void stopMuteEndTimer() {
        LogUtil.info(TAG, "stopMuteEndTimer");
        mAppStateMachine.requestChangeEntertainmentMute(MUTE_STATE_OFF);
        mMuteWaitEndTask.cancel();
    }

    private void onMuteWaitHandler() {
        mMuteWaitEndTask = new TimerTask() {
            @Override
            public void run() {
                LogUtil.info(TAG, "onMuteWaitHandler");
                stopMuteEndTimer();
            }
        };
    }
    /**
     * Indicating session stopped.
     */
    public void onSessionDestoryed() {
        LogUtil.info(TAG, "onSessionDestoryed");
        mAppStateMachine.sendMessage(SESSION_END);
        mAppStateMachine.sendMessage(SIRI_STOP);

        mAppStateMachine.sendMessage(PHONECALL_STOP);

        mAppStateMachine.clearLocalInfo();

        if (mCpNaviActivity) {
            mCpNaviActivity = false;
            CarPlayNaviFocusManager.getInstance().carPlayNaviStop();
        }
        clearCurrentMainAudioType();
    }

    /**
     * Called by CarPlayStack when CarPlay connected.
     */
    public boolean getPhoneCallActive() {
        // CACDF-29755 modify carplay tel no sound between two calls.
        if (mAppStateMachine.getPhoneCallActive()) {
            return true;
        }
        return false;
    }

    /**
     * Called by CarPlayManager.
     */
    public boolean isPhoneCallAlertState() {
        if (mAppStateMachine.getCurState() == mAppStateMachine.mPhoneCallAlertState) {
            return true;
        }
        return false;
    }

    /**
     * Called by CarPlayManager.
     */
    public boolean isVrState() {
        if (mAppStateMachine.getCurState() == mAppStateMachine.mVrState) {
            return true;
        }
        return false;
    }

    public void isPowerOn() {
        LogUtil.info(TAG, "AWAIT_POWER_ON");
        mAppStateMachine.sendMessage(AWAIT_POWER_ON);
    }

    /**
     * Called by CpAudioFocusManager when request audio focus.
     */
    public int getCurAppAudioType() {
        return mAudioType;
    }


    /**
     * This method is used to request Mic Focus when carplay app stop.
     */
    public void  requestMicFocus(int audioType) {
        mCpMicFocusManager.requestMicFocus(audioType);
    }

    /**
     * When bt phone -> carplay phone, play cmd need be sent if audio last mode is carplay.
     *
     */
    public void setPlayReSendFlag() {
        mAppStateMachine.setPlayReSendFlag();
    }

    /**
     * This method is used to release Mic Focus when carplay app stop.
     */
    public void  releaseMicFocus(int audioType) {
        mCpMicFocusManager.releaseMicFocus(audioType);
    }
}
