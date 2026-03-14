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
/// 2018-01-26               chaoyankai         Create.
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
public class CpScreenOffManager {
    private static final String TAG = "CpScreenOffManager";
    static CpScreenOffManager sCpScreenOffManager = null;

    private static final int SCREEN_ON = 1;
    private static final int SCREEN_OFF = 2;
    private static final int TELEPHONY_START = 3;
    private static final int SIRI_START = 4;
    private static final int ACTIVITY_CHANGED = 5;
    private static final int TELEPHONY_STOP = 6;
    private static final int SIRI_STOP = 7;
    private static final int SIRI_END = 8;
    private static final int APP_START = 9;
    private static final int CONNECTED = 10;
    private static final int DISCONNECTED = 11;

    private static final int SIRI_END_WAIT_TIME = 5000;

    private ScreenResourceManager mScreenResourceManager = null;

    private ScreenOffManagerStateMachine mScreenOffStateMachine;

    private boolean isChangeActivity = false;

    private static boolean ifStartTimer = false;

    /**
     * Construct of the class.
     */
    public CpScreenOffManager(ScreenResourceManager manager) {

        mScreenResourceManager = manager;

        HandlerThread screenOffManagerThread = new HandlerThread("screenOffManagerThread");
        screenOffManagerThread.start();
        mScreenOffStateMachine = new ScreenOffManagerStateMachine(TAG,
            screenOffManagerThread.getLooper());
        mScreenOffStateMachine.start();

        sCpScreenOffManager = this;
    }

    /**
     * Obtain an instance of the CpScreenOffManager class.
     * This is the generic method to get an instance of the class. The first instance should be
     * retrieved using the getInstanceWithContext method.
     */
    public static CpScreenOffManager getInstance() {
        if (sCpScreenOffManager == null) {
            throw new IllegalStateException(
                    "Attempted to retrieve a CpScreenOffManager before constructor was called.");
        }
        return sCpScreenOffManager;
    }

    private class ScreenOffManagerStateMachine extends StateMachine {

        public ScreenOffManagerStateMachine(String name, Looper looper) {
            super(name, looper);

            addState(mIdleState);
            addState(mScreenOffState);
            addState(mTelephonyState);
            addState(mSiriState);
            addState(mSiriPhoneEndingState);

            setInitialState(mIdleState);
        }

        private IdleState       mIdleState = new IdleState();
        private ScreenOffState  mScreenOffState = new ScreenOffState();
        private TelephonyState  mTelephonyState = new TelephonyState();
        private SiriState       mSiriState = new SiriState();
        private SiriPhoneEndingState mSiriPhoneEndingState = new SiriPhoneEndingState();

        private Timer mSiriWaitEndTimer = new Timer();
        private TimerTask mSiriWaitEndTask;

        private CpConst.CarPlayEntity mScreenEntity = CpConst.CarPlayEntity.CARPLAY_ENTITY_NONE;

        private IState mCurState = mIdleState;

        class IdleState extends State {
            @Override
            public void enter() {
                mCurState = mIdleState;
                isChangeActivity = false;
                LogUtil.info(TAG, "IdleState enter");
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case SCREEN_OFF: {
                        mScreenResourceManager.screenStatusChangedTo(
                            ResourceConst.ScreenStatus.STATUS_OFF);
                        transitionTo(mScreenOffState);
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

        class ScreenOffState extends State {
            @Override
            public void enter() {
                mCurState = mScreenOffState;
                isChangeActivity = false;
                LogUtil.info(TAG, "ScreenOffState enter");
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case SCREEN_ON: {
                        mScreenResourceManager.screenStatusChangedTo(
                            ResourceConst.ScreenStatus.STATUS_ON);
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case TELEPHONY_START: {
                        setDeviceMirroringRunning(true);
                        transitionTo(mTelephonyState);
                        retVal = HANDLED;
                        break;
                    }
                    case SIRI_START: {
                        setDeviceMirroringRunning(true);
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

        class TelephonyState extends State {
            @Override
            public void enter() {
                mCurState = mTelephonyState;
                LogUtil.info(TAG, "TelephonyState enter");
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case TELEPHONY_STOP: {
                        if (!isChangeActivity) {
                            transitionTo(mSiriPhoneEndingState);
                        } else {
                            isChangeActivity = false;
                            transitionTo(mIdleState);
                        }
                        retVal = HANDLED;
                        break;
                    }
                    case DISCONNECTED: {
                        mScreenResourceManager.setDeviceMirroringRunning(false);
                        transitionTo(mScreenOffState);
                        retVal = HANDLED;
                        break;
                    }
                    case ACTIVITY_CHANGED: {
                        isChangeActivity = true;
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
                LogUtil.info(TAG, "SiriState enter");
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case SIRI_STOP: {
                        if (!isChangeActivity) {
                            transitionTo(mSiriPhoneEndingState);
                        } else {
                            isChangeActivity = false;
                            transitionTo(mIdleState);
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
                        mScreenResourceManager.setDeviceMirroringRunning(false);
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case ACTIVITY_CHANGED: {
                        isChangeActivity = true;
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

        // During siri or phone, user may touch cp icon,
        // then the screen will stay in cp view after siri or phone end.
        class SiriPhoneEndingState extends State {
            @Override
            public void enter() {
                mCurState = mSiriPhoneEndingState;
                LogUtil.info(TAG, "SiriPhoneEndingState enter");
                if (mScreenEntity == CpConst.CarPlayEntity.CARPLAY_ENTITY_ACCESSORY) {
                    carPlaySiriEnded();
                } else {
                    startSiriWaitTimer();
                }
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case SIRI_END: {
                        if (!isChangeActivity) {
                            mScreenResourceManager.setDeviceMirroringRunning(false);
                            transitionTo(mScreenOffState);
                        } else {
                            isChangeActivity = false;
                            transitionTo(mIdleState);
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
                        mScreenResourceManager.setDeviceMirroringRunning(false);
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case APP_START: {
                        mScreenResourceManager.changeToCarPlay();
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case ACTIVITY_CHANGED: {
                        stopSiriWaitTimer();
                        isChangeActivity = true;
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

        private void setDeviceMirroringRunning(boolean isRunning) {
            try {
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        mScreenResourceManager.setDeviceMirroringRunning(isRunning);
                    }
                }).start();
            } catch (Exception ex) {
                LogUtil.info(TAG, "setDeviceMirroringRunning Exception");
            }
        }

        public void startSiriWaitTimer() {
            LogUtil.info(TAG, "startSiriWaitTimer");
            ifStartTimer = true;
            mScreenEntity = CpConst.CarPlayEntity.CARPLAY_ENTITY_NONE;
            onSiriWaitHandler();
            mSiriWaitEndTimer.schedule(mSiriWaitEndTask, SIRI_END_WAIT_TIME);
        }

        public void stopSiriWaitTimer() {
            LogUtil.info(TAG, "stopSiriWaitTimer");
            ifStartTimer = false;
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
                }
            };
        }

        public void carPlayAppChanged() {
            this.sendMessage(APP_START);
        }

        public void carPlaySiriEnded() {
            this.sendMessage(SIRI_END);
        }

        public void screenResourceChanged(CpConst.CarPlayEntity screenEntity) {
            LogUtil.info(TAG, "screenResourceChanged screenEntity = " + screenEntity);
            if (ifStartTimer) {
                LogUtil.info(TAG, "ifStartTimer " + ifStartTimer);
                if (screenEntity == CpConst.CarPlayEntity.CARPLAY_ENTITY_ACCESSORY) {
                    stopSiriWaitTimer();
                    carPlaySiriEnded();
                }
            }
            mScreenEntity = screenEntity;
        }

        public IState getCurState() {
            return mCurState;
        }

    }

    /**
     * The screen status event is received from IMS.
     */
    public void screenStatusChangedTo(ResourceConst.ScreenStatus screenStatus) {
        LogUtil.info(TAG, "screenStatusChangedTo" + " screenStatus = " + screenStatus);

        if (screenStatus == ResourceConst.ScreenStatus.STATUS_ON) {
            mScreenOffStateMachine.sendMessage(SCREEN_ON);
        } else {
            if (ifStartTimer) {
                LogUtil.info(TAG, "ifStartTimer " + ifStartTimer + " enter screenoff in advance");
                mScreenOffStateMachine.stopSiriWaitTimer();
                mScreenOffStateMachine.carPlayAppChanged();
            }
            mScreenOffStateMachine.sendMessage(SCREEN_OFF);
        }
    }

    /**
     * The carplay phone status event is received from CpAppStateManager.
     */
    public void carPlayPhoneStatusChanged(CpConst.AppStatus appStatus) {
        LogUtil.info(TAG, "carPlayPhoneStatusChanged appStatus=" + appStatus);

        if (appStatus == CpConst.AppStatus.STATUS_ON) {
            mScreenOffStateMachine.sendMessage(TELEPHONY_START);
        } else {
            mScreenOffStateMachine.sendMessage(TELEPHONY_STOP);
        }
    }

    /**
     * The carplay siri status event is received from CpAppStateManager.
     */
    public void carPlaySiriStatusChanged(CpConst.AppStatus appStatus) {
        LogUtil.info(TAG, "carPlaySiriStatusChanged appStatus=" + appStatus
            + " isChangeActivity=" + isChangeActivity);

        if (appStatus == CpConst.AppStatus.STATUS_ON) {
            mScreenOffStateMachine.sendMessage(SIRI_START);
        } else {
            mScreenOffStateMachine.sendMessage(SIRI_STOP);
        }
    }

    /**
     * The carplay siri status event is received from ScreenResourceManager.
     */
    public void topActivityChanged() {
        LogUtil.info(TAG, "topActivityChanged isChangeActivity=" + isChangeActivity);
        if (!isChangeActivity) {
            mScreenOffStateMachine.sendMessage(ACTIVITY_CHANGED);
        }
    }

    /**
     * If the state of screenoff is mScreenOffState.
     */
    public boolean isScreenOff() {
        if (mScreenOffStateMachine.mScreenOffState
            == mScreenOffStateMachine.getCurState()) {
            return true;
        }
        return false;
    }

    /**
     * If the state of screenoff is mScreenOffState.
     */
    public boolean isSiriState() {
        if (mScreenOffStateMachine.mSiriState
            == mScreenOffStateMachine.getCurState()) {
            return true;
        }
        return false;
    }

    /**
     * The carplay screen resource changed event is received from ScreenResourceManager.
     * Map started.
     */
    public void carPlayScreenResourceChanged(CpConst.CarPlayEntity screenEntity) {
        mScreenOffStateMachine.screenResourceChanged(screenEntity);
    }

    public void onSessionEstablished() {
        LogUtil.info(TAG, "onSessionEstablished");
        // mScreenOffStateMachine.sendMessage(CONNECTED);
    }

    public void onSessionDestoryed() {
        LogUtil.info(TAG, "onSessionDestoryed");
        mScreenOffStateMachine.sendMessage(DISCONNECTED);
    }

}

