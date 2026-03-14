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

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;

import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CpConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CarPlayStack;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CpStackConst;

import java.util.Timer;
import java.util.TimerTask;



/**
 * Audio Focus Manager module of CarPlay.
 */

public class CpStackNotifyManager {
    private static final String TAG = "CpStackNotifyManager";

    public static final int ALERT_START           = 0x01; // from notify changed event.
    public static final int MAIN_AUDIO_STOP       = 0x02; // from notify changed event.
    public static final int RELEASE_FOCUS         = 0x03; // from notify changed event.
    public static final int PHONE_START           = 0x04; // from notify changed event.
    public static final int BACK_TO_ALERT         = 0x05; // from notify changed event.
    public static final int SLEEP_TIME            = 100; // slep time.
    public static final int ALERT_END_WAIT_TIME   = 200; // timer wait phone start.

    private AudioResourceManager mAudioResourceManager = null;

    private NotifyManagerStateMachine mNotifyStateMachine;

    private Timer mAlertWaitEndTimer = new Timer();
    private TimerTask mAlertWaitEndTask;

    /**
     * Construct of the Class.
     */
    public CpStackNotifyManager(AudioResourceManager manager) {

        mAudioResourceManager = manager;

        HandlerThread notifyManagerThread = new HandlerThread("CpStackNotifyManager");
        notifyManagerThread.start();
        mNotifyStateMachine = new NotifyManagerStateMachine(TAG, notifyManagerThread.getLooper());
        mNotifyStateMachine.start();
    }


    private class NotifyManagerStateMachine extends StateMachine {

        public NotifyManagerStateMachine(String name, Looper looper) {
            super(name, looper);

            addState(mIdleState);
            addState(mAlertState);
            addState(mWaitState);

            setInitialState(mIdleState);
        }

        private IdleState           mIdleState = new IdleState();
        private AlertState          mAlertState = new AlertState();
        private WaitState           mWaitState = new WaitState();

        private IState mCurState = mIdleState;

        class IdleState extends State {
            @Override
            public void enter() {
                mCurState = mIdleState;
                LogUtil.info(TAG, "IdleState enter");
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case ALERT_START: {
                        transitionTo(mAlertState);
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

        class AlertState extends State {
            @Override
            public void enter() {
                mCurState = mAlertState;
                LogUtil.info(TAG, "AlertState enter");
                // starting a timer to wait next mode change
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case MAIN_AUDIO_STOP: {
                        // releaseAudioFocus(CpStackConst.STACK_AUDIO_MAIN_ALERT);
                        transitionTo(mWaitState);
                        retVal = HANDLED;
                        break;
                    }

                    case PHONE_START: {
                        LogUtil.info(TAG, "phone call start,do not release alert");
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

        // The state is used for avoid audio release between alert and phone.
        class WaitState extends State {
            @Override
            public void enter() {
                mCurState = mWaitState;
                LogUtil.info(TAG,"WaitState enter");
                startAlertWaitTimer();
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case RELEASE_FOCUS: {
                        LogUtil.info(TAG, "release alert audio focus");
                        transitionTo(mIdleState);
                        releaseAudioFocus(CpStackConst.STACK_AUDIO_MAIN_ALERT);
                        retVal = HANDLED;
                        break;
                    }
                    case BACK_TO_ALERT: {
                        LogUtil.info(TAG, "back to Alert");
                        transitionTo(mAlertState);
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

        private void releaseAudioFocus(int audioType) {
            mAudioResourceManager.releaseAudioFocus(audioType);
        }

        public void startAlertWaitTimer() {
            LogUtil.info(TAG, "startAlertWaitTimer");

            onAlertWaitHandler();
            mAlertWaitEndTimer.schedule(mAlertWaitEndTask, ALERT_END_WAIT_TIME);
        }

        public void stopAlertWaitTimer() {
            LogUtil.info(TAG, "stopAlertWaitTimer");

            // mAlertWaitEndTimer.cancel();
            mAlertWaitEndTask.cancel();
        }

        public void onAlertWaitHandler() {
            mAlertWaitEndTask = new TimerTask() {
                @Override
                public void run() {
                    LogUtil.info(TAG, "onAlertWaitEndHandler");

                    stopAlertWaitTimer();
                    alertEnd();
                }
            };
        }

        public void alertEnd() {
            this.sendMessage(RELEASE_FOCUS);
        }

        public void backToAlert() {
            this.sendMessage(BACK_TO_ALERT);
        }

        public IState getCurState() {
            return mCurState;
        }
    }


    /**
     * Called by CpAudioFocusManager when alert started.
     */
    public boolean alertAudioStart() {
        LogUtil.info(TAG, "alertAudioStart curState = "
            + mNotifyStateMachine.getCurState().getName());

        if (mNotifyStateMachine.getCurState() == mNotifyStateMachine.mWaitState) {
            // In some time, there are two continus alert when incoming call.
            // Timer of first alert ending should be stopped.
            // Then keep current audio focus for next alert ring.
            mNotifyStateMachine.stopAlertWaitTimer();

            mNotifyStateMachine.backToAlert();
            return false;
        }

        mNotifyStateMachine.sendMessage(ALERT_START);
        return true;
    }


    /**
     * Called by CpAudioFocusManager when main audio stop.
     */
    public void mainAudioStop() {
        mNotifyStateMachine.sendMessage(MAIN_AUDIO_STOP);
    }

    /**
     * Called by CpAudioFocusManager when phone call start.
     */
    public void phoneCallStart() {
        LogUtil.info(TAG, "reveive phone call start from native");
        mNotifyStateMachine.sendMessage(PHONE_START);
    }

    /**
     * general notification.
     */
    public void notification(int notify, int param1, int param2, int param3) {
        LogUtil.info(TAG, "notification: notify:" + notify
            + " param1:" + param1
            + " param2:" + param2
            + " param3:" + param3);

        try {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        Thread.currentThread().sleep(SLEEP_TIME);
                    } catch (Exception ex) {
                        LogUtil.info(TAG, "sleep Exception");
                    }
                }
            }).start();
        } catch (Exception ex) {
            LogUtil.info(TAG, "appStateChanged Exception");
        }
    }
}

