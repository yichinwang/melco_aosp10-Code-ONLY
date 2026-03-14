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
import android.os.HandlerThread;

import com.android.internal.util.State;
import com.android.internal.util.IState;
import com.android.internal.util.StateMachine;

import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CpConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CarPlayStack;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CpStackConst;

import java.util.Timer;
import java.util.TimerTask;

/**
 * System Power Off module of CarPlay.
 */
public class CpPowerOffManager {
    private static final String TAG = "CpPowerOffManager";
    static CpPowerOffManager sCpPowerOffManager = null;

    private static final int POWER_ON = 1;
    private static final int POWER_OFF = 2;
    private static final int TELEPHONY_START = 3;
    private static final int SIRI_START = 4;
    private static final int ACTIVITY_CHANGED = 5;
    private static final int TELEPHONY_STOP = 6;
    private static final int SIRI_STOP = 7;
    private static final int SIRI_END = 8;
    private static final int APP_START = 9;
    private static final int CONNECTED = 10;
    private static final int DISCONNECTED = 11;
    private static final int BACK_TO_CONNECTED = 12;
    private static final int PLAY_MUSIC = 13;

    private static final int SIRI_END_WAIT_TIME = 10000;
    private static final int SIRI_END_WAIT_UPDATE_TIME = 3000; // update timer wait time

    private static boolean ifStartTimer = false;
    private static boolean isPlayMusic = false;
    private static boolean ifStartPhoneTimer = false;

    private ScreenResourceManager mScreenResourceManager = null;
    private AudioResourceManager mAudioResourceManager = null;

    private PowerOffManagerStateMachine mPowerOffStateMachine;

    // HU actual power off state.
    private ResourceConst.PowerStatus mRealPowerOffState = ResourceConst.PowerStatus.STATUS_ON;

    /**
     * Construct of the class.
     */
    public CpPowerOffManager(ScreenResourceManager screenManager,
        AudioResourceManager audioManager) {

        mScreenResourceManager = screenManager;
        mAudioResourceManager = audioManager;

        HandlerThread powerOffManagerThread = new HandlerThread("powerOffManagerThread");
        powerOffManagerThread.start();
        mPowerOffStateMachine = new PowerOffManagerStateMachine(TAG,
            powerOffManagerThread.getLooper());
        mPowerOffStateMachine.start();

        sCpPowerOffManager = this;
    }

    /**
     * Obtain an instance of the CpPowerOffManager class.
     * This is the generic method to get an instance of the class. The first instance should be
     * retrieved using the getInstanceWithContext method.
     */
    public static CpPowerOffManager getInstance() {
        if (sCpPowerOffManager == null) {
            throw new IllegalStateException(
                    "Attempted to retrieve a CpPowerOffManager before constructor was called.");
        }
        return sCpPowerOffManager;
    }

    private class PowerOffManagerStateMachine extends StateMachine {

        public PowerOffManagerStateMachine(String name, Looper looper) {
            super(name, looper);

            addState(mIdleState);
            addState(mPowerOffState);
            addState(mIdleTelState);
            addState(mIdleSiriState);
            addState(mTelephonyState);
            addState(mSiriState);
            addState(mSiriEndingState);
            addState(mPhoneEndingState);
            addState(mPowerOffEndingState);

            setInitialState(mIdleState);
        }

        private IdleState             mIdleState = new IdleState();
        private PowerOffState         mPowerOffState = new PowerOffState();
        private IdleTelState          mIdleTelState = new IdleTelState();
        private IdleSiriState         mIdleSiriState  = new IdleSiriState();
        private TelephonyState        mTelephonyState = new TelephonyState();
        private SiriState             mSiriState = new SiriState();
        private SiriEndingState  mSiriEndingState = new SiriEndingState();
        private PhoneEndingState  mPhoneEndingState = new PhoneEndingState();
        private PowerOffEndingState   mPowerOffEndingState = new PowerOffEndingState();

        private Timer mSiriWaitEndTimer = new Timer();
        private TimerTask mSiriWaitEndTask;

        private Timer mPhoneWaitEndTimer = new Timer();
        private TimerTask mPhoneWaitEndTask;

        private CpConst.CarPlayEntity mScreenEntity = CpConst.CarPlayEntity.CARPLAY_ENTITY_NONE;

        private IState mCurState = mIdleState;

        // used to record if top activity changed in a state.
        private boolean mActivityChange = false;

        class IdleState extends State {
            @Override
            public void enter() {
                mCurState = mIdleState;
                isPlayMusic = false;
                LogUtil.info(TAG, "IdleState enter");
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case POWER_OFF: {
                        mScreenResourceManager.powerStatusChangedTo(
                            ResourceConst.PowerStatus.STATUS_OFF);
                        transitionTo(mPowerOffState);
                        retVal = HANDLED;
                        break;
                    }
                    case TELEPHONY_START: {
                        // This cmd is used to notify ISM phone started,
                        // then ISM will not enter power off when user touch power off icon.
                        phoneCallStateChanged(ResourceConst.PhoneStatus.STATUS_ON);
                        transitionTo(mIdleTelState);
                        retVal = HANDLED;
                        break;
                    }
                    case SIRI_START: {
                        // This cmd is used to notify ISM siri started,
                        // then ISM will not enter power off when user touch power off icon.
                        phoneCallStateChanged(ResourceConst.PhoneStatus.STATUS_ON);
                        transitionTo(mIdleSiriState);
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

        class PowerOffState extends State {
            @Override
            public void enter() {
                mCurState = mPowerOffState;
                LogUtil.info(TAG, "PowerOffState enter");
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case POWER_ON: {
                        mScreenResourceManager.powerStatusChangedTo(
                            ResourceConst.PowerStatus.STATUS_ON);
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case TELEPHONY_START: {
                        mScreenResourceManager.phoneDisplayStateChanged(
                            ResourceConst.PhoneDisplayStatus.STATUS_ON);

                        phoneCallStateChanged(ResourceConst.PhoneStatus.STATUS_ON);
                        transitionTo(mTelephonyState);
                        retVal = HANDLED;
                        break;
                    }
                    case SIRI_START: {
                        mScreenResourceManager.phoneDisplayStateChanged(
                            ResourceConst.PhoneDisplayStatus.STATUS_ON);

                        phoneCallStateChanged(ResourceConst.PhoneStatus.STATUS_ON);
                        transitionTo(mSiriState);
                        retVal = HANDLED;
                        break;
                    }
                    default:
                        retVal = NOT_HANDLED;
                        break;
                }
                return retVal;
            }

            @Override
            public void exit() {
                if (mAudioResourceManager.getMainAudioFocusHold()) {
                    mAudioResourceManager.clearAndUpdateLocalIpcMediaInfor();
                }
                LogUtil.info(TAG, "PowerOffState exit");
            }
        }

        class IdleTelState extends State {
            @Override
            public void enter() {
                mCurState = mIdleTelState;
                LogUtil.info(TAG, "IdleTelState enter");
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case TELEPHONY_STOP: {
                        // This cmd is used to notify ISM phone stopped.
                        mScreenResourceManager.phoneCallStateChanged(
                            ResourceConst.PhoneStatus.STATUS_OFF);
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case DISCONNECTED: {
                        mScreenResourceManager.phoneCallStateChanged(
                            ResourceConst.PhoneStatus.STATUS_OFF);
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

        class TelephonyState extends State {
            @Override
            public void enter() {
                mActivityChange = false;
                mCurState = mTelephonyState;
                LogUtil.info(TAG, "TelephonyState enter");
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case TELEPHONY_STOP: {
                        if (mActivityChange) {
                            // top activity changed during the state.
                            mScreenResourceManager.phoneCallStateChanged(
                                ResourceConst.PhoneStatus.STATUS_OFF);
                            transitionTo(mIdleState);
                        } else {
                            // no top activity changed during the state.
                            // CACDF-41272.
                            // If operating CarPlay view before Phone end,
                            // CarPlay view may not exit.
                            LogUtil.info(TAG, "TelephonyState TELEPHONY_STOP");
                            transitionTo(mPhoneEndingState);
                        }
                        retVal = HANDLED;
                        break;
                    }
                    case DISCONNECTED: {
                        mScreenResourceManager.phoneCallStateChanged(
                            ResourceConst.PhoneStatus.STATUS_OFF);
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case ACTIVITY_CHANGED: {
                        mActivityChange = true;
                        mScreenResourceManager.phoneDisplayStateChanged(
                            ResourceConst.PhoneDisplayStatus.STATUS_OFF);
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

        class IdleSiriState extends State {
            @Override
            public void enter() {
                mCurState = mIdleSiriState;
                LogUtil.info(TAG, "IdleSiriState enter");
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case SIRI_STOP: {
                        // This cmd is used to notify ISM siri stopped.
                        phoneCallStateChanged(ResourceConst.PhoneStatus.STATUS_OFF);
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case TELEPHONY_START: {
                        phoneCallStateChanged(ResourceConst.PhoneStatus.STATUS_ON);
                        transitionTo(mIdleTelState);
                        retVal = HANDLED;
                        break;
                    }
                    case DISCONNECTED: {
                        mScreenResourceManager.phoneCallStateChanged(
                            ResourceConst.PhoneStatus.STATUS_OFF);
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case ACTIVITY_CHANGED: {
                        mScreenResourceManager.phoneDisplayStateChanged(
                            ResourceConst.PhoneDisplayStatus.STATUS_OFF);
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


        class SiriState extends State {
            @Override
            public void enter() {
                mCurState = mSiriState;
                mActivityChange = false;
                LogUtil.info(TAG, "SiriState enter");
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case SIRI_STOP: {
                        if (mActivityChange) {
                            // top activity changed during the state.
                            mScreenResourceManager.phoneCallStateChanged(
                                ResourceConst.PhoneStatus.STATUS_OFF);
                            transitionTo(mIdleState);
                        } else {
                            // no top activity changed during the state.
                            transitionTo(mSiriEndingState);
                        }
                        retVal = HANDLED;
                        break;
                    }
                    case TELEPHONY_START: {
                        transitionTo(mTelephonyState);
                        retVal = HANDLED;
                        break;
                    }
                    case DISCONNECTED: {
                        mScreenResourceManager.phoneCallStateChanged(
                            ResourceConst.PhoneStatus.STATUS_OFF);
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case ACTIVITY_CHANGED: {
                        mActivityChange = true;
                        mScreenResourceManager.phoneDisplayStateChanged(
                            ResourceConst.PhoneDisplayStatus.STATUS_OFF);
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

        class SiriEndingState extends State {
            @Override
            public void enter() {
                mCurState = mSiriEndingState;
                LogUtil.info(TAG, "SiriEndingState enter mScreenEntity = " + mScreenEntity);
                if (mScreenEntity == CpConst.CarPlayEntity.CARPLAY_ENTITY_CONTROLLER) {
                    // starting a timer to wait next mode change
                    startSiriWaitTimer();
                } else {
                    if (isPlayMusic) {
                        LogUtil.info(TAG, "Just PlayMusic");
                        carPlayAppChanged();
                        carPlaySiriEnded();
                        music();
                    } else {
                        LogUtil.info(TAG, "End siri");
                        carPlaySiriEnded();
                    }
                }
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case SIRI_END: {
                        mScreenResourceManager.phoneCallStateChanged(
                            ResourceConst.PhoneStatus.STATUS_OFF);
                        transitionTo(mPowerOffEndingState);
                        retVal = HANDLED;
                        break;
                    }
                    case TELEPHONY_START: {
                        transitionTo(mTelephonyState);
                        retVal = HANDLED;
                        break;
                    }
                    case DISCONNECTED: {
                        mScreenResourceManager.phoneCallStateChanged(
                            ResourceConst.PhoneStatus.STATUS_OFF);
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case APP_START: {
                        mScreenResourceManager.phoneDisplayStateChanged(
                            ResourceConst.PhoneDisplayStatus.STATUS_OFF);
                        retVal = HANDLED;
                        break;
                    }
                    case ACTIVITY_CHANGED: {
                        // stop power off process, back to idle.
                        stopSiriWaitTimer();
                        mScreenResourceManager.phoneDisplayStateChanged(
                            ResourceConst.PhoneDisplayStatus.STATUS_OFF);
                        phoneCallStateChanged(ResourceConst.PhoneStatus.STATUS_OFF);
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case SIRI_START: {
                        // CACDF-28803;
                        // a new siri may start during siri ending.
                        stopSiriWaitTimer();
                        transitionTo(mSiriState);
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

        class PhoneEndingState extends State {
            @Override
            public void enter() {
                mCurState = mPhoneEndingState;
                LogUtil.info(TAG, "PhoneEndingState enter mScreenEntity = " + mScreenEntity);
                startPhoneWaitTimer();
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case SIRI_END: {
                        mScreenResourceManager.phoneCallStateChanged(
                            ResourceConst.PhoneStatus.STATUS_OFF);
                        transitionTo(mPowerOffEndingState);
                        retVal = HANDLED;
                        break;
                    }
                    case TELEPHONY_START: {
                        transitionTo(mTelephonyState);
                        retVal = HANDLED;
                        break;
                    }
                    case DISCONNECTED: {
                        mScreenResourceManager.phoneCallStateChanged(
                            ResourceConst.PhoneStatus.STATUS_OFF);
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case APP_START: {
                        mScreenResourceManager.phoneDisplayStateChanged(
                            ResourceConst.PhoneDisplayStatus.STATUS_OFF);
                        retVal = HANDLED;
                        break;
                    }
                    case ACTIVITY_CHANGED: {
                        // stop power off process, back to idle.
                        stopPhoneWaitTimer();
                        mScreenResourceManager.phoneDisplayStateChanged(
                            ResourceConst.PhoneDisplayStatus.STATUS_OFF);
                        phoneCallStateChanged(ResourceConst.PhoneStatus.STATUS_OFF);
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case SIRI_START: {
                        // CACDF-28803;
                        // a new siri may start during siri ending.
                        stopPhoneWaitTimer();
                        transitionTo(mSiriState);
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

        class PowerOffEndingState extends State {
            @Override
            public void enter() {
                mCurState = mPowerOffEndingState;
                LogUtil.info(TAG, "PowerOffEndingState enter");
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case POWER_OFF: {
                        mScreenResourceManager.phoneDisplayStateChanged(
                            ResourceConst.PhoneDisplayStatus.STATUS_OFF);
                        transitionTo(mPowerOffState);
                        retVal = HANDLED;
                        break;
                    }
                    // cp->power off->siri start->siri stop->power off
                    // ->power on immediately.
                    // the last power on need be processed.
                    case POWER_ON: {
                        mScreenResourceManager.powerStatusChangedTo(
                            ResourceConst.PowerStatus.STATUS_ON);
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case TELEPHONY_START: {
                        LogUtil.info(TAG, "PowerOffEndingState handle call started");
                        mScreenResourceManager.phoneDisplayStateChanged(
                            ResourceConst.PhoneDisplayStatus.STATUS_ON);

                        phoneCallStateChanged(ResourceConst.PhoneStatus.STATUS_ON);
                        transitionTo(mTelephonyState);
                        retVal = HANDLED;
                        break;
                    }
                    case BACK_TO_CONNECTED:
                        mScreenResourceManager.changeToCarPlay();
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    case PLAY_MUSIC:
                        transitionTo(mIdleState);
                        mScreenResourceManager.setDeviceMirroringRunning(false);
                        retVal = HANDLED;
                        break;
                    case SIRI_START:
                        mScreenResourceManager.phoneDisplayStateChanged(
                                ResourceConst.PhoneDisplayStatus.STATUS_ON);
                        phoneCallStateChanged(ResourceConst.PhoneStatus.STATUS_ON);
                        transitionTo(mSiriState);
                        retVal = HANDLED;
                        break;
                    default:
                        retVal = NOT_HANDLED;
                        break;
                }
                return retVal;
            }
        }

        private void phoneCallStateChanged(ResourceConst.PhoneStatus status) {
            try {
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        mScreenResourceManager.phoneCallStateChanged(status);
                    }
                }).start();
            } catch (Exception ex) {
                LogUtil.info(TAG, "phoneCallStateChanged Exception");
            }
        }

        private void phoneDisPlayStateChanged(ResourceConst.PhoneDisplayStatus state) {
            try {
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        mScreenResourceManager.phoneDisplayStateChanged(state);
                    }
                }).start();
            } catch (Exception ex) {
                LogUtil.info(TAG, "phoneDisPlayStateChanged Exception");
            }
        }

        public void startSiriWaitTimer() {
            LogUtil.info(TAG, "startSiriWaitTimer");
            ifStartTimer = true;
            onSiriWaitHandler();
            mSiriWaitEndTimer.schedule(mSiriWaitEndTask, SIRI_END_WAIT_TIME);
        }

        public void updateSiriWaitTimer() {
            LogUtil.info(TAG, "updateSiriWaitTimer");
            ifStartTimer = true;
            onSiriWaitHandler();
            mSiriWaitEndTimer.schedule(mSiriWaitEndTask, SIRI_END_WAIT_UPDATE_TIME);
        }

        public void stopSiriWaitTimer() {
            LogUtil.info(TAG, "stopSiriWaitTimer");
            ifStartTimer = false;
            isPlayMusic = false;
            mSiriWaitEndTask.cancel();
        }

        public void onSiriWaitHandler() {
            mSiriWaitEndTask = new TimerTask() {
                @Override
                public void run() {
                    LogUtil.info(TAG, "onSiriWaitEndHandler mScreenEntity = " + mScreenEntity);
                    stopSiriWaitTimer();
                    LogUtil.info(TAG, "Controller still hold the screen, map started");
                    carPlayAppChanged();
                    carPlaySiriEnded();
                    backToConnected();
                }
            };
        }

        public void startPhoneWaitTimer() {
            LogUtil.info(TAG, "startPhoneWaitTimer");
            ifStartPhoneTimer = true;
            onPhoneWaitHandler();
            mPhoneWaitEndTimer.schedule(mPhoneWaitEndTask, SIRI_END_WAIT_TIME);
        }

        public void stopPhoneWaitTimer() {
            LogUtil.info(TAG, "stopPhoneWaitTimer");
            ifStartPhoneTimer = false;
            isPlayMusic = false;
            mPhoneWaitEndTask.cancel();
        }

        public void onPhoneWaitHandler() {
            mPhoneWaitEndTask = new TimerTask() {
                @Override
                public void run() {
                    LogUtil.info(TAG, "onPhoneWaitHandler mScreenEntity = " + mScreenEntity);
                    stopPhoneWaitTimer();
                    if (mScreenEntity == CpConst.CarPlayEntity.CARPLAY_ENTITY_ACCESSORY) {
                        LogUtil.info(TAG, "isPlayMusic = " + isPlayMusic);
                        if (isPlayMusic) {
                            transferToScreenoff();
                        } else {
                            carPlaySiriEnded();
                        }
                    } else {
                        LogUtil.info(TAG, "Controller still hold the screen, map started");
                        carPlayAppChanged();
                        carPlaySiriEnded();
                        backToConnected();
                    }
                }
            };
        }

        public void carPlayAppChanged() {
            this.sendMessage(APP_START);
        }

        public void carPlaySiriEnded() {
            this.sendMessage(SIRI_END);
        }

        public void backToConnected() {
            this.sendMessage(BACK_TO_CONNECTED);
        }

        public void music() {
            this.sendMessage(PLAY_MUSIC);
        }

        public void screenResourceChanged(CpConst.CarPlayEntity screenEntity) {
            LogUtil.info(TAG, "screenResourceChanged screenEntity = " + screenEntity);
            if (ifStartTimer) {
                LogUtil.info(TAG, "ifStartTimer " + ifStartTimer);
                if (screenEntity == CpConst.CarPlayEntity.CARPLAY_ENTITY_ACCESSORY) {
                    if (isPlayMusic) {
                        stopSiriWaitTimer();
                        LogUtil.info(TAG, "Just PlayMusic");
                        transferToScreenoff();
                    } else {
                        stopSiriWaitTimer();
                        LogUtil.info(TAG, "End siri");
                        carPlaySiriEnded();
                    }
                }
            }
            if (ifStartPhoneTimer) {
                LogUtil.info(TAG, "ifStartPhoneTimer " + ifStartPhoneTimer);
                if (screenEntity == CpConst.CarPlayEntity.CARPLAY_ENTITY_ACCESSORY) {
                    if (isPlayMusic) {
                        stopPhoneWaitTimer();
                        LogUtil.info(TAG, "Just PlayMusic");
                        transferToScreenoff();
                    } else {
                        LogUtil.info(TAG, "Waiting Audio Play Status");
                    }
                }
            }
            mScreenEntity = screenEntity;
        }

        public void transferToScreenoff() {
            LogUtil.info(TAG, "transferToScreenoff");
            carPlayAppChanged();
            carPlaySiriEnded();
            music();
        }

        public void audioResourceChanged(CpConst.CarPlayEntity audioEntity) {
            LogUtil.info(TAG, "audioResourceChanged audioEntity = " + audioEntity);
            if (ifStartTimer) {
                LogUtil.info(TAG, "ifStartTimer " + ifStartTimer);
                if (audioEntity == CpConst.CarPlayEntity.CARPLAY_ENTITY_ACCESSORY) {
                    stopSiriWaitTimer();
                    updateSiriWaitTimer();
                }
            }
        }

        public void playMusic() {
            LogUtil.info(TAG, "playMusic ");
            if (ifStartTimer) {
                LogUtil.info(TAG, "ifStartTimer " + ifStartTimer);
                // set this tag to judge if play muisc
                isPlayMusic = true;
            }
            if (ifStartPhoneTimer) {
                isPlayMusic = true;
                LogUtil.info(TAG, "mScreenEntity " + mScreenEntity);
                if (mScreenEntity == CpConst.CarPlayEntity.CARPLAY_ENTITY_ACCESSORY) {
                    stopPhoneWaitTimer();
                    transferToScreenoff();
                }
            }
        }

        public IState getCurState() {
            return mCurState;
        }

    }

    /**
     * The power status event is received from IMS.
     */
    public void powerStatusChangedTo(ResourceConst.PowerStatus powerStatus) {
        LogUtil.info(TAG, "powerStatusChangedTo" + " powerStatus = " + powerStatus);
        mAudioResourceManager.powerStatusChangedTo(powerStatus);
        if (powerStatus == ResourceConst.PowerStatus.STATUS_ON) {
            mPowerOffStateMachine.sendMessage(POWER_ON);
        } else {
            mPowerOffStateMachine.sendMessage(POWER_OFF);
        }
    }

    /**
     * The carplay phone status event is received from CpAppStateManager.
     */
    public void carPlayPhoneStatusChanged(CpConst.AppStatus appStatus) {
        LogUtil.info(TAG, "carPlayPhoneStatusChanged appStatus=" + appStatus);

        if (appStatus == CpConst.AppStatus.STATUS_ON) {
            mPowerOffStateMachine.sendMessage(TELEPHONY_START);
        } else {
            mPowerOffStateMachine.sendMessage(TELEPHONY_STOP);
        }
    }

    /**
     * The carplay siri status event is received from CpAppStateManager.
     */
    public void carPlaySiriStatusChanged(CpConst.AppStatus appStatus) {
        LogUtil.info(TAG, "carPlaySiriStatusChanged appStatus=" + appStatus);

        if (appStatus == CpConst.AppStatus.STATUS_ON) {
            mPowerOffStateMachine.sendMessage(SIRI_START);
        } else {
            mPowerOffStateMachine.sendMessage(SIRI_STOP);
        }
    }

    public void siriPlayMusic(){
        mPowerOffStateMachine.playMusic();
    }

    /**
     * The carplay siri status event is received from ScreenResourceManager.
     */
    public void topActivityChanged() {
        LogUtil.info(TAG, "topActivityChanged curState = "
            + mPowerOffStateMachine.getCurState().getName());

        mPowerOffStateMachine.sendMessage(ACTIVITY_CHANGED);
    }

    /**
     * If the state of screenoff is mPowerOffState.
     */
    public boolean isPowerOff() {
        if (mPowerOffStateMachine.mPowerOffState
            == mPowerOffStateMachine.getCurState()) {
            return true;
        }
        return false;
    }

    /**
     * If the state of screenoff is not power off.
     */
    public boolean isPowerOn() {
        if (mPowerOffStateMachine.mIdleState
            == mPowerOffStateMachine.getCurState()
            || (mPowerOffStateMachine.mPowerOffEndingState
            == mPowerOffStateMachine.getCurState() && isPlayMusic)) {
            return true;
        }
        return false;
    }

    /**
     * Update HU real power off state.
     */
    public void updateRealPowerOff(ResourceConst.PowerStatus powerStatus) {
        LogUtil.info(TAG, "updateRealPowerOff" + " powerStatus = " + powerStatus);

        mRealPowerOffState = powerStatus;
    }

    /**
     * If HU in real power off.
     */
    public boolean isRealPowerOff() {
        LogUtil.info(TAG, "isRealPowerOff mRealPowerOffState = " + mRealPowerOffState);

        if (mRealPowerOffState == ResourceConst.PowerStatus.STATUS_OFF) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * If the state of poweroff is mPowerOffEndingState.
     */
    public boolean isPowerOffEnding() {
        if (mPowerOffStateMachine.mPowerOffEndingState
            == mPowerOffStateMachine.getCurState()) {
            return true;
        }
        return false;
    }
    /**
     * If the state of poweroff is mTelephonyState.
     */
    public boolean isTelePhony() {
        if (mPowerOffStateMachine.mTelephonyState
            == mPowerOffStateMachine.getCurState()) {
            return true;
        }
        return false;
    }

    /**
     * If the state of poweroff is mSiriState.
     */
    public boolean isSiriState() {
        if (mPowerOffStateMachine.mSiriState
            == mPowerOffStateMachine.getCurState()) {
            return true;
        }
        return false;
    }

    /**
     * The carplay screen resource changed event is received from ScreenResourceManager.
     * Map started.
     */
    public void carPlayScreenResourceChanged(CpConst.CarPlayEntity screenEntity) {
        mPowerOffStateMachine.screenResourceChanged(screenEntity);
    }

    public void carPlayAudioResourceChanged(CpConst.CarPlayEntity screenEntity) {
        mPowerOffStateMachine.audioResourceChanged(screenEntity);
    }

    public void onSessionEstablished() {
        LogUtil.info(TAG, "onSessionEstablished");
        mPowerOffStateMachine.sendMessage(CONNECTED);
    }

    public void onSessionDestoryed() {
        LogUtil.info(TAG, "onSessionDestoryed");
        mPowerOffStateMachine.sendMessage(DISCONNECTED);
    }

}

