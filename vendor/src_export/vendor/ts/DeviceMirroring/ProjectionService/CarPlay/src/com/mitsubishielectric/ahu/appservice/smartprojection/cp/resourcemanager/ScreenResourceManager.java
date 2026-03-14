/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    ScreenResourceManager.java
/// @brief    ScreenResourceManager.
/// @details  ScreenResourceManager.
/// @version 1.0
/// @author  chaoyankai
/// @date    2018-06-13
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-13               chaoyankai         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp.resourcemanager;

import android.os.Message;
import android.os.Looper;
import android.os.HandlerThread;
import android.os.SystemClock;
import android.app.ActivityManager;

import android.content.Context;
import android.content.Intent;
import android.content.ComponentName;


import com.android.internal.util.State;
import com.android.internal.util.StateMachine;
import com.android.internal.util.IState;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CarPlayStartInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CarPlayResourceStateChange;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CpConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.CarPlayManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CarPlayStack;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CarPlayStackCmdHandler;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CpStackConst;

import java.util.Timer;
import java.util.TimerTask;

/**
 * Screen ResourceManager module of CarPlay.
 */

public class ScreenResourceManager {

    private static final String TAG = "CarPlay ScreenResourceManager";

    private ScreenStateMachine mStateMachine;

    private CarPlayManager mCarPlayManager;

    private static final int SCREEN_TYPE_UNKNOWN             = 0;
    private static final int SCREEN_TYPE_HU_NORMAL_PRIORITY  = 1;
    private static final int SCREEN_TYPE_HU_HIGH_PRIORITY    = 2;
    private static final int SCREEN_TYPE_HU_HIGHEST_PRIORITY = 3;
    private static final int SCREEN_TYPE_CARPLAY             = 4;

    private static final int HU_NORMAL_SCREEN_START     = 1;
    private static final int HU_HIGH_SCREEN_START       = 2;
    private static final int HU_HIGHEST_SCREEN_START    = 3;
    private static final int CARPLAY_SCREEN_START       = 4;

    private static final int SCREEN_CHANGED_TO_HU       = 5;
    private static final int SCREEN_CHANGED_TO_CARPLAY  = 6;

    private static final int REQUEST_CARPLAY_UI         = 7;
    private static final int START_CARPLAY_DISPLAY      = 8;

    private static final int CARPLAY_CONNECTED         = 10;
    private static final int CARPLAY_DISCONNECTED      = 11;

    private static final int HU_HIGHEST_SCREEN_STOP    = 12;
    private static final int HU_HIGH_SCREEN_STOP       = 13;
    private static final int SCREEN_IN_MAP             = 14;
    private static final int TOUCH_DEVICE_LIST         = 15;

    private static final int CARPLAY_SCREEN_TEARDOWN   = 16;
    private static final int FORCE_BACK_TO_INTAKE      = 17;
    private static final int FORCE_BACK_TO_INCARPLAY   = 18;
    private static final int FORCE_BACK_TO_INCARPLAYDISCONNECT   = 19;

    private static final int SCREEN_RESOURCE_CHANGED_TO_HU       = 20;
    private static final int SCREEN_RESOURCE_CHANGED_TO_CARPLAY  = 21;

    // siri or phone started or stopped event.
    private static final int CARPLAY_APP_STARTED       = 22;
    private static final int CARPLAY_APP_STOPPED       = 23;

    private static final int SCREEN_CHANGED_TO_TMP_CARPLAY       = 25;
    private static final int TOUCH_OEM_ICON            = 27;

    private static final int CHECK_APP_IN_TMP_CARPLAY            = 28;
    private static final int CHECK_ENTITY_IN_TMP_CARPLAY         = 29;

    private static final int VEHICLE_POWER_MODE_OFF    = 30;

    private static final int SWITCH_DEVICE_POPUP_DISMISSED       = 31;

    // usecase: native view with popup showing -> siri started -> popup dismissed.
    private static final int POPUP_DISMISSED_BY_CP_SCREEN        = 32;

    private boolean mCarPlayConnected;

    public static final int ACCESSORY_CONFIRM_WAIT_TIME   = 5000;
    public static final int CONTROLLER_CONFIRM_WAIT_TIME  = 5000;
    public static final int SAVE_SCREEN_WIRED_DISCONNECT_WAIT_TIME = 1000;
    public static final int STATUS_CHANGE_WAIT_TIME   = 300;

    private static final int SCREEN_RESOURCE_CHANGE_CONFIRM_TIMER = 1000;
    private static final int CONTROLLER_SCREEN_CONFIRM_TIMER = 5000;
    private static final int CARPLAY_APP_CONFIRM_TIMER = 1000;

    private static final int CARPLAY_WIRED_DISCONNECT_TIMER_IDLE = 0;
    private static final int CARPLAY_WIRED_DISCONNECT_TIMER_ACTIVED = 1;
    private static final int CARPLAY_WIRED_DISCONNECT_TIMER_DEACTIVED = 2;

    /**
     * The lock is used to protect mAccessoryConfirmTimer.
     */
    private Object mAccessoryConfirmTimerLock = new Object();

    private Timer mAccessoryConfirmTimer = new Timer();
    private TimerTask mAccessoryConfirmTask;
    private boolean mAccessoryConfirmedTimerActivated = false;

    /**
     * The lock is used to protect mWaitingTimer.
     */
    private Object mStatusChangeWaitingTimerLock = new Object();

    private Timer mStatusChangeWaitingTimer = new Timer();
    private TimerTask mStatusChangeWaitingTask;
    private boolean mStatusChangeWaitingTimerActivated = false;


    /**
     * The lock is used to protect mControllerConfirmTimer.
     */
    private Object mControllerConfirmTimerLock = new Object();

    private Timer mControllerConfirmTimer = new Timer();
    private TimerTask mControllerConfirmTask;
    private boolean mControllerConfirmedTimerActivated = false;

    private Object mSaveScreenWiredDisTimerLock = new Object();

    private Timer mSaveScreenWiredDisTimer = new Timer();
    private TimerTask mSaveScreenWiredDisScreenTask;
    private int mSaveScreenWiredDisTimerActivated = CARPLAY_WIRED_DISCONNECT_TIMER_IDLE;

    private int mTransferInStartInfo = CpConst.TRANSFER_TYPE_NONE;

    private boolean mScreenIsTearDown = false;

    private static final int CP_APP_STATE_NONE = 0;
    private static final int CP_APP_STATE_SIRI = 1;
    private static final int CP_APP_STATE_PHONE = 2;
    private int mCarPlayAppState = CP_APP_STATE_NONE;

    private boolean mIsScreenSetup = false;

    /**
     * This flag record if pupop showing.
     */
    private boolean mIsPopupShowing = false;
    /**
     * This flag record if screen off.
     * power off and screen off may concurrent, and only power off release,
     * so need separately record.
     */
    private boolean mIsScreenOffing = false;
    /**
     * This flag record if power off.
     * power off and screen off may concurrent, and only screen off release,
     * so need separately record.
     */
    private boolean mIsPowerOffing = false;
    /**
     * This flag record if native vr screen showing.
     */
    private boolean mIsNativeVrShowing = false;
    /**
     * This flag record if alexa display card showing.
     */
    private boolean mIsAlexDisplayCardShowing = false;

    private CpConst.BorrowType mBorrowType = CpConst.BorrowType.BORROW_TYPE_NONE;

    /**
     * construct of the class.
     */
    public ScreenResourceManager(CarPlayManager manager) {

        HandlerThread resourceManagerThread = new HandlerThread("ScreenResourceManager");
        resourceManagerThread.start();
        mStateMachine = new ScreenStateMachine(TAG, resourceManagerThread.getLooper());
        mStateMachine.start();

        mCarPlayManager = manager;
        mCarPlayConnected = false;

        // mCpPowerOffManager = new CpPowerOffManager(this);
        // mCpScreenOffManager = new CpScreenOffManager(this);
    }

    private class ScreenStateMachine extends StateMachine {

        public ScreenStateMachine(String name, Looper looper) {
            super(name, looper);

            addState(mIdleState);
            addState(mInCarPlayDisconnect);
            addState(mInCarPlay);
            addState(mInTempCarPlay);
            addState(mInTake);
            addState(mInBorrowUser);
            addState(mInBorrowNever);

            setInitialState(mIdleState);
        }

        private IdleState             mIdleState = new IdleState();
        private InCarPlayDisconnect   mInCarPlayDisconnect = new InCarPlayDisconnect();
        private InCarPlay             mInCarPlay = new InCarPlay();
        private InTempCarPlay         mInTempCarPlay = new InTempCarPlay();
        private InTake                mInTake = new InTake();
        private InBorrowUser          mInBorrowUser = new InBorrowUser();
        private InBorrowNever         mInBorrowNever = new InBorrowNever();

        private IState mPreState = mIdleState;
        private Message mPreMessage;

        private CarPlayStack  mStack = CarPlayStack.getInstance();

        public CpConst.CarPlayEntity mScreenEntity = CpConst.CarPlayEntity.CARPLAY_ENTITY_NONE;

        private boolean mLastUserModeIsCarPlay = false;

        private IState mCurState = mIdleState;

        private boolean mScreenOwerIsCarPlay = false;

        // CACDF-30318.
        // After device switch popup dismissed by touching cp icon.
        // only state changed to mInCarPlay without no unborrow.
        // If press cp icon, unborrow need be sent.
        private boolean mIphoneInBorrowState = false;

        /**
         * When carplay is not connected, in IdleState.
         */
        class IdleState extends State {
            private boolean isFirstChange = false;

            @Override
            public void enter() {
                mCurState = mIdleState;
                LogUtil.info(TAG, "IdleState enter");
                isFirstChange = true;

                mScreenOwerIsCarPlay = false;
            }

            @Override
            public boolean processMessage(Message message) {
                LogUtil.info(TAG, "IdleState message.what = " + message.what);

                if (isFirstChange && (message.what == HU_NORMAL_SCREEN_START)) {
                    isFirstChange = false;
                    LogUtil.info(TAG, "Ignore the booting change");
                    return HANDLED;
                }

                boolean retVal;
                switch (message.what) {
                    /**
                     * The case is when hu normal screen start.
                     * this is entry of the stateMachine, carplay may not connected now.
                     */
                    case HU_NORMAL_SCREEN_START: {
                        LogUtil.info(TAG, "IdleState HU_NORMAL_SCREEN_START");

                        // take
                        // send take to apple
                        acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_TAKE,
                            CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_USER);

                        transitionTo(mInTake);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when hu high screen start.
                     * this is entry of the stateMachine, carplay may not connected now.
                     */
                    case HU_HIGH_SCREEN_START: {
                        LogUtil.info(TAG, "IdleState HU_HIGH_SCREEN_START");

                        // borrow user
                        // send borrow user to apple
                        acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_BORROW,
                            CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_USER);

                        transitionTo(mInBorrowUser);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when hu highest screen start.
                     * this is entry of the stateMachine, carplay may not connected now.
                     */
                    case HU_HIGHEST_SCREEN_START: {
                        LogUtil.info(TAG, "IdleState HU_HIGHEST_SCREEN_START");

                        // borrow never
                        // send borrow never to apple
                        acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_BORROW,
                            CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_NEVER);

                        transitionTo(mInBorrowNever);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when screen focus from hu normal to carplay.
                     * carplay siri or incall coming.
                     */
                    case SCREEN_CHANGED_TO_TMP_CARPLAY: {
                        LogUtil.info(TAG, "IdleState SCREEN_CHANGED_TO_TMP_CARPLAY");

                        transitionTo(mInTempCarPlay);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when carplay screen started, request by Apple.
                     */
                    case SCREEN_CHANGED_TO_CARPLAY: {
                        LogUtil.info(TAG, "IdleState SCREEN_CHANGED_TO_CARPLAY");

                        transitionTo(mInCarPlay);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when user want to start carplay display.
                     */
                    case START_CARPLAY_DISPLAY: {
                        LogUtil.info(TAG, "IdleState START_CARPLAY_DISPLAY");
                        launchApp(message.arg1);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is used to back to InCarPlay.
                     */
                    case FORCE_BACK_TO_INCARPLAY: {
                        LogUtil.info(TAG, "IdleState FORCE_BACK_TO_INCARPLAY");

                        transitionTo(mInCarPlay);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * native ui -> borrow -> siri -> unborrow.
                     */
                    case SCREEN_RESOURCE_CHANGED_TO_HU: {
                        LogUtil.info(TAG, "IdleState SCREEN_RESOURCE_CHANGED_TO_HU"
                            + " mScreenIsTearDown=" + mScreenIsTearDown
                            + " mCarPlayConnected =" + mCarPlayConnected);

                        if (mScreenIsTearDown && mCarPlayConnected) {
                            mCarPlayManager.releaseScreen();
                        }
                        mScreenIsTearDown = false;
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when carplay screen starting, request by Apple.
                     * Apple device is now waiting next Surface and available cmd.
                     *//*
                    case CARPLAY_SCREEN_STARTING: {
                        transitionTo(mInCarPlayStarting);
                        retVal = HANDLED;
                        break;
                    }*/
                    default:
                        retVal = NOT_HANDLED;
                        break;
                }
                return retVal;
            }

            @Override
            public void exit() {
                mPreMessage = getCurrentMessage();
                mPreState = getCurState();
                mScreenIsTearDown = false;
            }
        }

        class InCarPlayDisconnect extends State {

            // After carplay disconnected, screen will resumed to last screen.
            // This change will be ignored;
            private boolean isFirstChange = false;
            private boolean isUnexpectChange = false;

            @Override
            public void enter() {
                mCurState = mInCarPlayDisconnect;
                LogUtil.info(TAG, "PreState:" + getPreState().getName());
                LogUtil.info(TAG, "InCarPlayDisconnect enter");
                isFirstChange = true;
                isUnexpectChange = false;
                mScreenOwerIsCarPlay = false;

                // cp show -> disconnect -> native ui -> connect -> no cp show issue.
                // will receive HU_NORMAL_SCREEN_START cmd when disconnect in cp show.
                // lead to StateMachine tranlate to Intake, last user mode is wrong.
                // so, remove HU_NORMAL_SCREEN_START cmd.
                if (hasMessages(HU_NORMAL_SCREEN_START)) {
                    LogUtil.info(TAG, "Has HU_NORMAL_SCREEN_START enter InCarPlayDisconnect");
                    removeMessages(HU_NORMAL_SCREEN_START);
                }

                // cp show -> disconnect -> native ui -> connect -> no cp show issue.
                // receive screen normal changed when in disconnect stateMachine.
                // lead to StateMachine tranlate to Intake, last user mode is wrong.
                // so, ignore normal screen start cmd when last screen is showprojection.
                if (mCurScreenId == ResourceConst.ScreenPriorityId.PRIORITY_LEVEL_MAX ||
                    mStatusChangeWaitingTimerActivated) {
                    LogUtil.info(TAG, "LastscreenId is showprojection enter InCarPlayDisconnect mStatusChangeWaitingTimerActivated: "
                    + mStatusChangeWaitingTimerActivated);
                    isUnexpectChange = true;
                }
            }

            @Override
            public boolean processMessage(Message message) {
                // CACDF-36205
                // It will send HU_NORMAL_SCREEN_START cmd
                // when cp disconnect(cp showing -> native showing).
                // Ignore the first HU_NORMAL_SCREEN_START cmd
                // to make next connection is cp showing (LastUserMode is carplay).

                // But, Sometimes We will enter Take state firstly
                // when cp disconnect(cp showing -> native showing).
                // Then enter disconnect state, it will ignore
                // HU_NORMAL_SCREEN_START cmd when next screen transition.
                // it will lead to LastUserMode is wrong(CACDF-36305)
                // CACDF-117415 Do not ignore second time screen changed when usb disconnected
                if (isFirstChange && (message.what == HU_NORMAL_SCREEN_START)
                    && (mSaveScreenWiredDisTimerActivated != CARPLAY_WIRED_DISCONNECT_TIMER_DEACTIVED)
                    && ((getPreState() == mInCarPlay)
                        || (getPreState() == mInTempCarPlay)
                        || isUnexpectChange)) {
                    isFirstChange = false;
                    mSaveScreenWiredDisTimerActivated = CARPLAY_WIRED_DISCONNECT_TIMER_IDLE;
                    LogUtil.info(TAG, "Ignore the resumed change");
                    return HANDLED;
                }

                boolean retVal;
                switch (message.what) {
                    /**
                     * The case is when screen focus from carplaydisconnect to hu normal.
                     */
                    case HU_NORMAL_SCREEN_START: {
                        LogUtil.info(TAG, "InCarPlayDisconnect HU_NORMAL_SCREEN_START");

                        transitionTo(mInTake);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when screen focus from carplaydisconnect to hu high.
                     */
                    case HU_HIGH_SCREEN_START: {
                        LogUtil.info(TAG, "InCarPlayDisconnect HU_HIGH_SCREEN_START");

                        // borrow user
                        // send borrow user to apple
                        acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_BORROW,
                            CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_USER);

                        transitionTo(mInBorrowUser);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when screen focus from carplaydisconnect to hu highest.
                     */
                    case HU_HIGHEST_SCREEN_START: {
                        LogUtil.info(TAG, "InCarPlayDisconnect HU_HIGHEST_SCREEN_START");

                        // borrow never
                        // send borrow never to apple
                        acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_BORROW,
                            CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_NEVER);

                        transitionTo(mInBorrowNever);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when carplay screen started, request by Apple.
                     */
                    case SCREEN_CHANGED_TO_TMP_CARPLAY: {
                        LogUtil.info(TAG, "InCarPlayDisconnect SCREEN_CHANGED_TO_TMP_CARPLAY");

                        transitionTo(mInTempCarPlay);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when carplay reconnect.
                     */
                    case SCREEN_CHANGED_TO_CARPLAY: {
                        LogUtil.info(TAG, "InCarPlayDisconnect SCREEN_CHANGED_TO_CARPLAY");

                        transitionTo(mInCarPlay);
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
                mPreMessage = getCurrentMessage();
                mPreState = getCurState();
                mSaveScreenWiredDisTimerActivated = CARPLAY_WIRED_DISCONNECT_TIMER_IDLE;
            }
        }

        class InCarPlay extends State {
            @Override
            public void enter() {
                mCurState = mInCarPlay;
                LogUtil.info(TAG, "PreState:" + getPreState().getName());
                LogUtil.info(TAG, "InCarPlay enter mIsPopupShowing = " + mIsPopupShowing);

                CarPlayLastUserMode.getInstance().carPlayDisPlayed();

                mLastUserModeIsCarPlay = true;

                mScreenOwerIsCarPlay = true;
            }

            public boolean isIphoneInBorrowState() {
                LogUtil.info(TAG, "isIphoneInBorrowState mIphoneInBorrowState:"
                    + mIphoneInBorrowState);
                return mIphoneInBorrowState;
            }

            public void sendUnborrowCmd() {
                mIphoneInBorrowState = false;
                releaseResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_UNBORROW);
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal = NOT_HANDLED;
                switch (message.what) {
                    /**
                     * The case is when screen focus from carplay to hu normal.
                     */
                    case HU_NORMAL_SCREEN_START:
                    case TOUCH_DEVICE_LIST: {
                        LogUtil.info(TAG, "InCarPlay HU_NORMAL_SCREEN_START or TOUCH_DEVICE_LIST");

                        // take
                        // send take to apple
                        acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_TAKE,
                            CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_USER);

                        transitionTo(mInTake);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when screen focus from carplay to hu high.
                     */
                    case HU_HIGH_SCREEN_START: {
                        LogUtil.info(TAG, "InCarPlay HU_HIGH_SCREEN_START mIsPopupShowing = "
                            + mIsPopupShowing);

                        if (mIsPopupShowing) {
                            mCarPlayManager.releaseScreenDirectly();
                        }

                        // borrow user
                        // send borrow user to apple
                        acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_BORROW,
                            CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_USER);

                        transitionTo(mInBorrowUser);

                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when screen focus from carplay to hu highest.
                     */
                    case HU_HIGHEST_SCREEN_START: {
                        LogUtil.info(TAG, "InCarPlay HU_HIGHEST_SCREEN_START");

                        // borrow never
                        // send borrow never to apple
                        acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_BORROW,
                            CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_NEVER);

                        transitionTo(mInBorrowNever);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when carplay screen turn down.
                     * Adding process of mInBorrowUser for CACDF-18415.
                     * when power off/on quickly, the screen teardown may recevied after power on.
                     * remove block for CACDF-20982.
                     */
                    case CARPLAY_SCREEN_TEARDOWN: {
                        LogUtil.info(TAG, "InCarPlay CARPLAY_SCREEN_TEARDOWN PreState:" + getPreState().getName());

                        // release screen focus:
                        mCarPlayManager.releaseScreen();
                        // back to last state.
                        // modify in 0602,
                        // case: screen off->siri->start map
                        // ->touch low power icon->enter native(received modechanged(2) and notification(2))
                        transitionTo(mInTake);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when carplay disconnect.
                     */
                    case CARPLAY_DISCONNECTED: {
                        LogUtil.info(TAG, "InCarPlay CARPLAY_DISCONNECTED");

                        transitionTo(mInCarPlayDisconnect);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when carplay disconnect.
                     */
                    case FORCE_BACK_TO_INTAKE: {
                        LogUtil.info(TAG, "InCarPlay FORCE_BACK_TO_INTAKE");

                        transitionTo(mInTake);
                        mCarPlayManager.releaseScreen();
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * native ui -> siri -> borrow -> unborrow.
                     */
                    case SCREEN_RESOURCE_CHANGED_TO_HU: {
                        LogUtil.info(TAG, "InCarPlay SCREEN_RESOURCE_CHANGED_TO_HU"
                            + " mScreenIsTearDown=" + mScreenIsTearDown
                            + " mCarPlayConnected=" + mCarPlayConnected);

                        if (mScreenIsTearDown) {
                            mScreenIsTearDown = false;
                            if (mCarPlayConnected) {
                                mCarPlayManager.releaseScreen();
                            }
                            transitionTo(mInTake);
                        }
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
                mPreMessage = getCurrentMessage();
                mPreState = getCurState();
                mScreenIsTearDown = false;
                mIphoneInBorrowState = false;
            }
        }

        /*
         * The state is used in siri or phone or other carplay view automatic show.
         * during native UI.
         */
        class InTempCarPlay extends State {

            /* CACDF-37328
             * Start cp connect -> launch app -> backcamera on(Borrow Never)
             * -> resourceRequest(not comming) (need send requestUI cmd)
            * record screen setup to backcamera on's time
             * between launch app with requestUI cmd.
             */
            private boolean mScreenSetupComed = false;

            @Override
            public void enter() {
                mCurState = mInTempCarPlay;
                LogUtil.info(TAG, "PreState:" + getPreState().getName());
                LogUtil.info(TAG, "InTempCarPlay enter");

                mScreenOwerIsCarPlay = true;
                mScreenSetupComed = false;
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal = NOT_HANDLED;
                switch (message.what) {
                    /**
                     * The event will be used to check if carplay app started, like siri, phone.
                     * in other case, like short message, will enter into mInCarPlay.
                     */
                    case CHECK_APP_IN_TMP_CARPLAY: {
                        LogUtil.info(TAG, "InTempCarPlay CHECK_APP_IN_TMP_CARPLAY, mCarPlayAppState = "
                            + mCarPlayAppState);

                        if (mCarPlayAppState == CP_APP_STATE_NONE) {
                            transitionTo(mInCarPlay);
                        }
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when user touch DEVICE icon or oem icon.
                     */
                    case HU_NORMAL_SCREEN_START:
                    case TOUCH_DEVICE_LIST: {
                        LogUtil.info(TAG, "InTempCarPlay HU_NORMAL_SCREEN_START or TOUCH_DEVICE_LIST");

                        // take
                        // send take to apple
                        acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_TAKE,
                            CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_USER);

                        transitionTo(mInTake);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when screen focus from carplay to hu high.
                     */
                    case HU_HIGH_SCREEN_START: {
                        LogUtil.info(TAG, "InTempCarPlay HU_HIGH_SCREEN_START");

                        // borrow user
                        // send borrow user to apple
                        acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_BORROW,
                            CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_USER);

                        transitionTo(mInBorrowUser);

                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when screen focus from carplay to hu highest.
                     */
                    case HU_HIGHEST_SCREEN_START: {
                        LogUtil.info(TAG, "InTempCarPlay HU_HIGHEST_SCREEN_START");

                        // borrow never
                        // send borrow never to apple
                        acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_BORROW,
                            CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_NEVER);

                        transitionTo(mInBorrowNever);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when carplay screen turn down.
                     */
                    case CARPLAY_SCREEN_TEARDOWN: {
                        LogUtil.info(TAG, "InTempCarPlay CARPLAY_SCREEN_TEARDOWN PreState:" + getPreState().getName());

                        // release screen focus:
                        mCarPlayManager.releaseScreen();
                        transitionTo(mInTake);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when app stopped, the CarPlay view may keep show after that.
                     */
                    case CARPLAY_APP_STOPPED: {
                        LogUtil.info(TAG, "InTempCarPlay CARPLAY_APP_STOPPED, check entity after 5s");

                        sendMessageDelayed(CHECK_APP_IN_TMP_CARPLAY, CONTROLLER_SCREEN_CONFIRM_TIMER);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * If CarPlay view keep show after app stopped, state will changed to InCarPlay.
                     */
                    case CHECK_ENTITY_IN_TMP_CARPLAY: {
                        LogUtil.info(TAG, "InTempCarPlay CHECK_ENTITY_IN_TMP_CARPLAY, cur entity = "
                            + mScreenEntity);

                        if (mScreenEntity == CpConst.CarPlayEntity.CARPLAY_ENTITY_CONTROLLER) {
                            transitionTo(mInCarPlay);
                        }
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when carplay disconnect.
                     */
                    case CARPLAY_DISCONNECTED: {
                        LogUtil.info(TAG, "InTempCarPlay CARPLAY_DISCONNECTED");

                        transitionTo(mInCarPlayDisconnect);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when bake to take.
                     */
                    case FORCE_BACK_TO_INTAKE: {
                        LogUtil.info(TAG, "InTempCarPlay FORCE_BACK_TO_INTAKE");

                        transitionTo(mInTake);
                        mCarPlayManager.releaseScreen();
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when screen focus from hu normal to carplay. unknown.
                     */
                    case SCREEN_CHANGED_TO_CARPLAY: {
                        LogUtil.info(TAG, "InTempCarPlay SCREEN_CHANGED_TO_CARPLAY");

                        transitionTo(mInCarPlay);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is used for InTempCarPlay -> BorrowUser,
                     * screen teardown received in BorrowUser,
                     * show view will be released after BorrowUser end.
                     */
                    case SCREEN_RESOURCE_CHANGED_TO_HU: {
                        LogUtil.info(TAG, "InTempCarPlay SCREEN_RESOURCE_CHANGED_TO_HU"
                            + " mScreenIsTearDown=" + mScreenIsTearDown
                            + " mCarPlayAppState=" + mCarPlayAppState);

                        // if phone still alive, show view will not release.
                        if (mCarPlayAppState == CP_APP_STATE_PHONE) {
                            break;
                        }

                        if (mScreenIsTearDown) {
                            mScreenIsTearDown = false;
                            if (mCarPlayConnected) {
                                mCarPlayManager.releaseScreen();
                            }
                            transitionTo(mInTake);
                        }
                        retVal = HANDLED;
                        break;
                    }
                    default:
                        retVal = NOT_HANDLED;
                        break;
                }
                return retVal;
            }

            /* CACDF-37328
             * set screen setup flag when screen setup cmd.
             */
            public void screenSetup(boolean flag) {
                LogUtil.info(TAG, "InTempCarPlay"
                    + " screenSetup = " + flag);
                mScreenSetupComed = flag;
            }

            /* CACDF-37328
             * get screen setup flag when backcamera off.
             */
            public boolean getIsScreenSetup() {
                LogUtil.info(TAG, "InTempCarPlay"
                    + " mScreenSetupComed = " + mScreenSetupComed);
                return mScreenSetupComed;
            }

            @Override
            public void exit() {
                mPreMessage = getCurrentMessage();
                mPreState = getCurState();
                mScreenIsTearDown = false;
            }
        }

        class InTake extends State {
            @Override
            public void enter() {
                mCurState = mInTake;
                LogUtil.info(TAG, "PreState:" + getPreState().getName());
                LogUtil.info(TAG, "InTake enter");

                mLastUserModeIsCarPlay = false;

                CarPlayLastUserMode.getInstance()
                    .clearLastUserMode(CpConst.CarPlayResource.CARPLAY_RESOURCE_SCREEN);

                mScreenOwerIsCarPlay = false;

                // cp connected -> disconnect cp.
                // receive teardown when disconnect cp.
                // But, session destoryed before transition to take.
                // Should force transition to disconnect after transition to take.
                if ((mPreState == mInCarPlay) && (!mCarPlayConnected)) {
                    LogUtil.info(TAG, "Force transtion to carplaydisconnect in take state");
                    CarPlayLastUserMode.getInstance()
                            .setLastUserMode(CpConst.CarPlayResource.CARPLAY_RESOURCE_SCREEN);
                    transitionTo(mInCarPlayDisconnect);
                }
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    /**
                     * The case is when screen focus from hu normal to hu high.
                     */
                    case HU_HIGH_SCREEN_START: {
                        LogUtil.info(TAG, "InTake HU_HIGH_SCREEN_START");

                        // borrow user
                        // send borrow user to apple
                        acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_BORROW,
                            CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_USER);

                        transitionTo(mInBorrowUser);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when screen focus from hu normal to hu highest.
                     */
                    case HU_HIGHEST_SCREEN_START: {
                        LogUtil.info(TAG, "InTake HU_HIGHEST_SCREEN_START");

                        // borrow never
                        // send borrow never to apple
                        acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_BORROW,
                            CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_NEVER);

                        transitionTo(mInBorrowNever);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when screen focus from hu normal to temp carplay.
                     * carplay siri or incall coming.
                     */
                    case SCREEN_CHANGED_TO_TMP_CARPLAY: {
                        LogUtil.info(TAG, "InTake SCREEN_CHANGED_TO_TMP_CARPLAY");

                        transitionTo(mInTempCarPlay);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when screen focus from hu normal to carplay.
                     * user touch icon in navi bar.
                     */
                    case SCREEN_CHANGED_TO_CARPLAY: {
                        LogUtil.info(TAG, "InTake SCREEN_CHANGED_TO_CARPLAY");

                        transitionTo(mInCarPlay);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when user want to start carplay display.
                     */
                    case START_CARPLAY_DISPLAY: {
                        LogUtil.info(TAG, "InTake START_CARPLAY_DISPLAY");
                        launchApp(message.arg1);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is used to back to InCarPlay.
                     */
                    case FORCE_BACK_TO_INCARPLAY: {
                        LogUtil.info(TAG, "InTake FORCE_BACK_TO_INCARPLAY");

                        transitionTo(mInCarPlay);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is used to back to InCarPlay.
                     */
                    case FORCE_BACK_TO_INCARPLAYDISCONNECT: {
                        LogUtil.info(TAG, "InTake FORCE_BACK_TO_INCARPLAYDISCONNECT");

                        CarPlayLastUserMode.getInstance()
                            .setLastUserMode(CpConst.CarPlayResource.CARPLAY_RESOURCE_SCREEN);

                        transitionTo(mInCarPlayDisconnect);
                        startStatusChangeWaitingTimer();
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * native ui -> borrow -> siri -> unborrow.
                     */
                    case SCREEN_RESOURCE_CHANGED_TO_HU: {
                        LogUtil.info(TAG, "InTake SCREEN_RESOURCE_CHANGED_TO_HU"
                            + " mScreenIsTearDown=" + mScreenIsTearDown);

                        if (mScreenIsTearDown  && mCarPlayConnected) {
                            mCarPlayManager.releaseScreen();
                        }
                        mScreenIsTearDown = false;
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
                mPreMessage = getCurrentMessage();
                mPreState = getCurState();
                mScreenIsTearDown = false;
            }
        }

        class InBorrowUser extends State {
            // The value is used to record phone started during borrow user.
            boolean mPhoneStarted  = false;
            boolean isCpConnectedInTheState = false;

            // The value is used to record if borrow user cmd need resend.
            // user for borrowuser -> phone -> backcamera on -> backcamera off.
            // when backcamera off, on unborrow need be send.
            // the borrow user cmd need be send after phone stopped.
            // This value only be set when backcamera off.
            private boolean mBorrowUserIsNeed = false;

            @Override
            public void enter() {
                mCurState = mInBorrowUser;
                LogUtil.info(TAG, "PreState:" + getPreState().getName());
                LogUtil.info(TAG, "InBorrowUser enter mIsPopupShowing = " + mIsPopupShowing);
                mScreenIsTearDown = false;

                // the flag meaning cp connect in the state.
                isCpConnectedInTheState = false;

                // used for borrow user -> phone start -> borrow never -> phone stop -> borrow user.
                if (mCarPlayAppState != CP_APP_STATE_PHONE) {
                    mPhoneStarted = false;
                }
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    /**
                     * The case is when screen focus from hu high to hu highest.
                     */
                    case HU_HIGHEST_SCREEN_START: {
                        LogUtil.info(TAG, "InBorrowUser HU_HIGHEST_SCREEN_START mBorrowUserIsNeed: "
                            + mBorrowUserIsNeed);

                        // mBorrowUserIsNeed true means borrow user cmd not send,
                        // so unborrow should not be send when enter backcamera again.
                        if (!mBorrowUserIsNeed) {
                            //CACDF-134607
                            CarPlayStackCmdHandler.getInstance().ignoreScreenResourceReq();
                            releaseResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_UNBORROW);
                            // borrow never
                            // send borrow never to apple
                            acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_BORROW,
                                CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_NEVER);

                        } else {
                            acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_BORROW,
                                CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_NEVER);
                        }

                        transitionTo(mInBorrowNever);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when screen focus from popup to cp view.
                     */
                    case POPUP_DISMISSED_BY_CP_SCREEN: {
                        LogUtil.info(TAG, "InBorrowUser POPUP_DISMISSED_BY_CP_SCREEN");

                        // CACDF-33929.
                        // cp connected -> native showing -> popup on -> siri/phone start
                        // -> popup dismissed -> native showing.
                        // cp connected -> native showing -> popup on -> siri/phone start
                        // -> cp keep showing.

                        transitionTo(mInTempCarPlay);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when screen focus from hu highest stop.
                     */
                    case HU_HIGH_SCREEN_STOP: {
                        LogUtil.info(TAG, "InBorrowUser HU_HIGH_SCREEN_STOP PreState:" + getPreState().getName());

                        int lastUserModeState = CarPlayLastUserMode.getInstance()
                            .getLastUserModeState(CpConst.CarPlayResource.CARPLAY_RESOURCE_SCREEN);
                        if (lastUserModeState == CarPlayLastUserMode.LAST_USER_MODE_STATE_ENABLED) {
                            LogUtil.info(TAG, "Last User Mode is CarPlay");

                            releaseResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_UNBORROW);

                            // CACDF-37328
                            // PreState is TempCarPlay.
                            // release BorrowUser before ScreenSetup
                            // need Request Ui after Unborrow
                            if ((mPreState == mStateMachine.mInCarPlayDisconnect)
                                || (mPreState == mStateMachine.mIdleState)
                                || ((mPreState == mStateMachine.mInTempCarPlay)
                                     && !mStateMachine.getIsScreenSetup())) {
                                LogUtil.info(TAG, "CarPlay need be launched, issue requestUi");
                                requestUi();
                            }

                            if (mPreState == mStateMachine.mInBorrowNever) {
                                screenResourceChangeConfirm();
                                transitionTo(mInCarPlay);
                                retVal = HANDLED;
                                break;
                            }

                        } else if (mPreState == mStateMachine.mInTake
                            || mPreState == mStateMachine.mIdleState
                            || mPreState == mStateMachine.mInTempCarPlay) {
                            LogUtil.info(TAG, "Last User Mode is not CarPlay");

                            // CACDF-32456.
                            // cp connected -> native showing -> popup on
                            // -> popup off -> (send unborrow) -> native showing
                            // native showing -> cp disconnect -> popup on -> cp connect
                            // -> popup off ->(send take) -> native showing
                            if (isCpConnectedInTheState) {
                                acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_TAKE,
                                    CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_USER);
                            } else {
                                releaseResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_UNBORROW);
                            }
                        } else {
                            LogUtil.info(TAG, "Last User Mode is not CarPlay");
                        }

                        if (mPreState == mStateMachine.mInBorrowNever) {
                            releaseResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_UNBORROW);

                            // have no target state to return, so return to mInTempCarPlay.
                            mScreenIsTearDown = true;
                            screenResourceChangeConfirm();
                            transitionTo(mInTempCarPlay);
                            retVal = HANDLED;
                            break;
                        }

                        screenResourceChangeConfirm();

                        transitionTo(mPreState);

                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when screen focus from hu normal to carplay.
                     * carplay siri or incall coming.
                     */
                    case SCREEN_CHANGED_TO_CARPLAY: {
                        LogUtil.info(TAG, "InBorrowUser SCREEN_CHANGED_TO_CARPLAY");
                        transitionTo(mInCarPlay);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when vehicle power mode change to ign off.
                     */
                    case VEHICLE_POWER_MODE_OFF: {
                        LogUtil.info(TAG, "InBorrowUser VEHICLE_POWER_MODE_OFF");
                        releaseResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_UNBORROW);
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when touch device list icon during siri.
                     */
                    case HU_NORMAL_SCREEN_START:
                    case TOUCH_DEVICE_LIST: {
                        LogUtil.info(TAG, "InBorrowUser TOUCH_DEVICE_LIST or HU_NORMAL_SCREEN_START"
                            + " mIsPopupShowing=" + mIsPopupShowing);
                        if (mIsPopupShowing) {
                            LogUtil.info(TAG, "Ignore native screen change during popup showing");
                            mIsScreenOffing = false;
                            mIsPowerOffing = false;
                            retVal = HANDLED;
                            break;
                        }

                        // CACDF-41421.
                        // Ignore background top activity changed.
                        if (mScreenEntity == CpConst.CarPlayEntity.CARPLAY_ENTITY_ACCESSORY) {
                            LogUtil.info(TAG, "Ignore background top activity change");
                            retVal = HANDLED;
                            break;
                        }

                        // take
                        // send take to apple
                        acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_TAKE,
                            CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_USER);

                        // usecase: screen/power off -> siri start -> touch DEVICES btn.
                        // there is no external screen/power on event.
                        // but the flag need be released.
                        mIsScreenOffing = false;
                        mIsPowerOffing = false;

                        transitionTo(mInTake);
                        retVal = HANDLED;
                        break;
                    }
                    case SCREEN_IN_MAP: {
                        LogUtil.info(TAG, "InBorrowUser SCREEN_IN_MAP");

                        // usecase: screen/power off -> siri start -> map started.
                        // there is no external screen/power on event.
                        // but the flag need be released.
                        mIsScreenOffing = false;
                        mIsPowerOffing = false;

                        transitionTo(mInCarPlay);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when screen focus from hu normal to carplay.
                     * carplay siri or incall coming.
                     */
                    case CARPLAY_SCREEN_TEARDOWN: {
                        LogUtil.info(TAG, "InBorrowUser CARPLAY_SCREEN_TEARDOWN, PreState: "
                            + getPreState().getName());

                        mScreenIsTearDown = true;
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when screen focus from hu high to carplay.
                     * case1: audio screen changed by system, to recovery source.
                     * case2: carplay incall coming.
                     */
                    case START_CARPLAY_DISPLAY: {
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The event means carplay app started.
                     */
                    case CARPLAY_APP_STARTED: {
                        LogUtil.info(TAG, "InBorrowUser CARPLAY_APP_STARTED mCarPlayAppState: "
                            + mCarPlayAppState);

                        if (mCarPlayAppState == CP_APP_STATE_PHONE) {
                            mPhoneStarted = true;
                        }
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The event means carplay app stopped.
                     */
                    case CARPLAY_APP_STOPPED: {
                        LogUtil.info(TAG, "InBorrowUser CARPLAY_APP_STOPPED mBorrowUserIsNeed: "
                            + mBorrowUserIsNeed);

                        mPhoneStarted = false;

                        // if borrow user missing when backcamera stop,borrow user cmd should be resend.
                        if (mBorrowUserIsNeed) {
                            mBorrowUserIsNeed = false;
                            acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_BORROW,
                                CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_USER);
                        }
                        retVal = HANDLED;
                        break;
                    }
                    case CARPLAY_CONNECTED: {
                        LogUtil.info(TAG, "InBorrowUser CARPLAY_CONNECTED");
                        isCpConnectedInTheState = true;
                        retVal = HANDLED;
                        break;
                    }
                    case CARPLAY_DISCONNECTED: {
                        LogUtil.info(TAG, "InBorrowUser CARPLAY_DISCONNECTED PreState: "
                            + getPreState().getName());
                        isCpConnectedInTheState = false;
                        if (getPreState() == mInCarPlay) {
                            mPreState = mStateMachine.mInCarPlayDisconnect;
                        }
                        retVal = HANDLED;
                        break;
                    }
                    case SWITCH_DEVICE_POPUP_DISMISSED: {
                        LogUtil.info(TAG, "InBorrowUser SWITCH_DEVICE_POPUP_DISMISSED PreState: "
                            + getPreState().getName());

                        // the flags need be released as InBorrowUser exist.
                        mIsScreenOffing = false;
                        mIsPowerOffing = false;
                        mIsPopupShowing = false;
                        mIsNativeVrShowing = false;

                        if (!mCarPlayConnected) {
                            LogUtil.info(TAG, "InBorrowUser SWITCH_DEVICE_POPUP_DISMISSED, cp already disconnect");
                            transitionTo(mInTake);
                            retVal = HANDLED;
                            break;
                        }

                        // CACDF-58584 change to InCarPlay state if device switch popup dismissed by cp view.
                        LogUtil.info(TAG, "InBorrowUser SWITCH_DEVICE_POPUP_DISMISSED mScreenEntity: "
                            + mScreenEntity);

                        if ((mPreState == mInCarPlay) || (mPreState == mInTempCarPlay)
                            || (mScreenEntity == CpConst.CarPlayEntity.CARPLAY_ENTITY_CONTROLLER)
                            || (mScreenEntity == CpConst.CarPlayEntity.CARPLAY_ENTITY_WAITING_AVAILABLE)) {
                            mIphoneInBorrowState = true;
                            transitionTo(mInCarPlay);
                            retVal = HANDLED;
                            break;
                        }

                        transitionTo(mPreState);
                        retVal = HANDLED;
                        break;
                    }
                    default:
                        retVal = NOT_HANDLED;
                        break;
                }
                return retVal;
            }


            // called by InBorrowNever when backcamera stop.
            public boolean isPhoneStarted() {
                LogUtil.info(TAG, "InBorrowUser isPhoneStarted mPhoneStarted:" + mPhoneStarted);
                return mPhoneStarted;
            }

            // called by InBorrowNever when carplay app stop.
            public void setPhoneStartedFlag(boolean flag) {
                LogUtil.info(TAG, "InBorrowUser setPhoneStartedFlag flag:" + flag);
                mPhoneStarted = flag;
            }

            // called by InBorrowNever when backcamera stop.
            public void setBorrowUserIsNeedFlag(boolean flag) {
                LogUtil.info(TAG, "InBorrowUser setBorrowUserIsNeedFlag flag:" + flag);
                mBorrowUserIsNeed = flag;
            }

            @Override
            public void exit() {
                mPreMessage = getCurrentMessage();
                mPreState = getCurState();
                mBorrowUserIsNeed = false;
            }
        }

        class InBorrowNever extends State {
            boolean isCpConnectedInTheState = false;

            @Override
            public void enter() {
                mCurState = mInBorrowNever;
                LogUtil.info(TAG, "PreState:" + getPreState().getName());
                LogUtil.info(TAG, "InBorrowNever enter");

                // the flag meaning cp connect in the state.
                isCpConnectedInTheState = false;
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    /**
                     * The case is when screen focus from hu highest to hu normal.
                     */
                    case HU_NORMAL_SCREEN_START: {
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when screen focus from hu highest stop.
                     */
                    case HU_HIGHEST_SCREEN_STOP: {
                        LogUtil.info(TAG, "InBorrowNever HU_HIGHEST_SCREEN_STOP PreState:" + getPreState().getName());

                        int lastUserModeState = CarPlayLastUserMode.getInstance()
                            .getLastUserModeState(CpConst.CarPlayResource.CARPLAY_RESOURCE_SCREEN);
                        if (lastUserModeState == CarPlayLastUserMode.LAST_USER_MODE_STATE_ENABLED) {
                            LogUtil.info(TAG, "Last User Mode is CarPlay");

                            if (mPreState == mStateMachine.mInBorrowUser) {
                                LogUtil.info(TAG, "mCarPlayAppState = " + mCarPlayAppState);

                                // when phone started during borrow user,
                                // borrow user should not be send when backcamera stopped.
                                if (mInBorrowUser.isPhoneStarted()) {
                                    releaseResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_UNBORROW);
                                    mInBorrowUser.setBorrowUserIsNeedFlag(true);
                                } else {
                                    CarPlayStackCmdHandler.getInstance().ignoreScreenResourceReq();
                                    releaseResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_UNBORROW);
                                    acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_BORROW,
                                        CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_USER);
                                }
                                transitionTo(mPreState);
                                retVal = HANDLED;
                                break;
                            }

                            releaseResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_UNBORROW);

                            // CACDF-37328
                            // PreState is TempCarPlay
                            // (backcamera on when launch activity in cp connection).
                            // backcamera off before ScreenSetup
                            // need Request Ui after Unborrow

                            if ((mPreState == mStateMachine.mInCarPlayDisconnect)
                                || (mPreState == mStateMachine.mIdleState)
                                || ((mPreState == mStateMachine.mInTempCarPlay)
                                     && !mStateMachine.getIsScreenSetup())) {
                                LogUtil.info(TAG, "CarPlay need be launched, issue requestUi");
                                requestUi();
                            }
                        } else if (mPreState == mStateMachine.mInTake
                            || mPreState == mStateMachine.mIdleState) {
                            LogUtil.info(TAG, "Last User Mode is not CarPlay");

                            // CACDF-29135
                            // cp connected -> native showing -> backcamera on
                            // -> backcamera off -> (send unborrow) -> native showing
                            // native showing -> cp disconnect -> backcamera on -> cp connect
                            // -> backcamera off ->(send take) -> native showing
                            if (isCpConnectedInTheState) {
                                acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_TAKE,
                                    CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_USER);
                            } else {
                                // CACDF-31080.
                                // unborrow method incorrect.
                                releaseResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_UNBORROW);
                            }
                        } else if (mPreState == mStateMachine.mInBorrowUser) {
                            LogUtil.info(TAG, "mCarPlayAppState = " + mCarPlayAppState);

                            // when phone started during borrow user,
                            // borrow user should not be send when backcamera stopped.
                            if (mInBorrowUser.isPhoneStarted()) {
                                releaseResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_UNBORROW);
                                mInBorrowUser.setBorrowUserIsNeedFlag(true);
                            } else {
                                CarPlayStackCmdHandler.getInstance().ignoreScreenResourceReq();
                                releaseResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_UNBORROW);
                                acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_BORROW,
                                    CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_USER);
                            }
                        } else {
                            LogUtil.info(TAG, "Last User Mode is not CarPlay");
                            // this case is mPreState is mInTempCarPlay.
                            // CACDF-31753, unborrow missing.
                            releaseResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_UNBORROW);
                        }

                        screenResourceChangeConfirm();

                        transitionTo(mPreState);

                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when screen focus from hu normal to carplay.
                     * carplay siri or incall coming.
                     */
                    case SCREEN_CHANGED_TO_CARPLAY: {
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when screen focus from hu normal to carplay.
                     * carplay siri or incall coming.
                     */
                    case CARPLAY_SCREEN_TEARDOWN: {
                        LogUtil.info(TAG, "InBorrowNever CARPLAY_SCREEN_TEARDOWN, PreState: "
                            + getPreState().getName());

                        mScreenIsTearDown = true;
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when screen focus from hu high to carplay.
                     * case1: audio screen changed by system, to recovery source.
                     * case2: carplay incall coming.
                     */
                    case START_CARPLAY_DISPLAY: {
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when vehicle power mode change to ign off.
                     */
                    case VEHICLE_POWER_MODE_OFF: {
                        LogUtil.info(TAG, "InBorrowNever VEHICLE_POWER_MODE_OFF");
                        releaseResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_UNBORROW);
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case CARPLAY_CONNECTED: {
                        LogUtil.info(TAG, "InBorrowNever CARPLAY_CONNECTED");
                        isCpConnectedInTheState = true;
                        retVal = HANDLED;
                        break;
                    }
                    case CARPLAY_DISCONNECTED: {
                        LogUtil.info(TAG, "InBorrowNever CARPLAY_DISCONNECTED PreState: "
                            + getPreState().getName());
                        if (getPreState() == mInCarPlay) {
                            mPreState = mStateMachine.mInCarPlayDisconnect;
                        }
                        isCpConnectedInTheState = false;
                        retVal = HANDLED;
                        break;
                    }
                    case CARPLAY_APP_STOPPED: {
                        LogUtil.info(TAG, "InBorrowNever CARPLAY_APP_STOPPED");

                        mInBorrowUser.setPhoneStartedFlag(false);

                        retVal = HANDLED;
                        break;
                    }
                    case CARPLAY_APP_STARTED: {
                        LogUtil.info(TAG, "InBorrowNever CARPLAY_APP_STOPPED " + mCarPlayAppState);

                        if (mCarPlayAppState == CP_APP_STATE_PHONE) {
                            mInBorrowUser.setPhoneStartedFlag(true);
                        }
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
                mPreState = getCurState();
            }
        }

        public IState getPreState() {
            return mPreState;
        }

        public void launchApp(int app) {
            LogUtil.info(TAG, "launchApp app = " + app);

            mStack.appLaunch(app);
        }

        /**
         * Used to confirm last screen resource.
         */
        public void screenResourceChangeConfirm() {
            LogUtil.info(TAG, "screenResourceChangeConfirm mScreenIsTearDown = " + mScreenIsTearDown);

            if (mScreenIsTearDown) {
                try {
                    new Thread(new Runnable() {
                        @Override
                        public void run() {
                            SystemClock.sleep(SCREEN_RESOURCE_CHANGE_CONFIRM_TIMER);
                            LogUtil.info(TAG, "screenResourceChangeConfirm after sleep"
                                + " mScreenEntity = " + mScreenEntity.ordinal());
                            if (mScreenEntity
                                == CpConst.CarPlayEntity.CARPLAY_ENTITY_ACCESSORY) {
                                sendMessage(SCREEN_RESOURCE_CHANGED_TO_HU);
                            }
                            return;
                        }
                    }).start();
                } catch (Exception ex) {
                    LogUtil.info(TAG, "screenResourceChangeConfirm Exception");
                }
            }
        }

        public void acquireResource(CpConst.CarPlayTransfer transfer,
            CpConst.CarPlayConstraint constraint) {

            if (!mCarPlayConnected) {
                LogUtil.info(TAG, "acquireResource carplay not connected");
                return;
            }

            LogUtil.info(TAG, "acquireResource "
                + "transfer:" + CpConst.CarPlayTransfer.toString(transfer)
                + " constraint:" + CpConst.CarPlayConstraint.toString(constraint));

            CarPlayResourceStateChange stateChange = new CarPlayResourceStateChange();
            stateChange.transferPriority = CpConst.CarPlayPriority.CARPLAY_PRIORITY_USER;

            if (transfer == CpConst.CarPlayTransfer.CARPLAY_TRANSFER_TAKE) {
                // HU request screen focus from CarPlay to HU normal audio, like fm.
                stateChange.takeConstraint = constraint;
                stateChange.borrowOrUnborrowConstraint =
                    CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_ANYTIME;
                stateChange.borrowType = CpConst.BorrowType.BORROW_TYPE_NONE;
            } else {
                // HU request screen focus from CarPlay to HU high/highest audio,
                // like vr/backcamera.
                stateChange.takeConstraint = CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_INVALID;
                stateChange.borrowOrUnborrowConstraint = constraint;
                stateChange.borrowType = mBorrowType;
            }

            resetConfirmTimer();

            CarPlayStackCmdHandler.getInstance().acquireResource(
                CpConst.CarPlayResource.CARPLAY_RESOURCE_SCREEN.ordinal(),
                transfer, stateChange);

        }

        public void releaseResource(CpConst.CarPlayTransfer transfer) {

            if (!mCarPlayConnected) {
                LogUtil.info(TAG, "releaseResource carplay not connected");
                return;
            }

            LogUtil.info(TAG, "releaseScreenResource"
                + " transfer:" + CpConst.CarPlayTransfer.toString(transfer)
                + " curEntity: " + mScreenEntity.ordinal());

            resetConfirmTimer();

            CarPlayStackCmdHandler.getInstance().releaseResource(
                CpConst.CarPlayResource.CARPLAY_RESOURCE_SCREEN.ordinal(),
                transfer.ordinal(), mBorrowType.ordinal());
        }

        public void requestUi() {
            LogUtil.info(TAG, "requestUi");

            if (!mCarPlayConnected) {
                LogUtil.info(TAG, "releaseResource carplay not connected");
                return;
            }

            // mCarPlayManager.requestSurface();
            // screenResourceRequest();
            CarPlayStackCmdHandler.getInstance().requestUi();
        }

        public boolean isScreenOwnerInCarPlay() {
            return mScreenOwerIsCarPlay;
        }

        public IState getCurState() {
            return mCurState;
        }

        /* CACDF-37328
         * set screen setup flag when screen setup cmd.
         */
        public void screenSetup(boolean flag) {
            mInTempCarPlay.screenSetup(flag);
        }

        /* CACDF-37328
         * get screen setup flag when backcamera off.
         */
        public boolean getIsScreenSetup() {
            return mInTempCarPlay.getIsScreenSetup();
        }

    }

    /**
     * Following event is for user touch device list icon.
     */
    public void deviceListTouched() {
        LogUtil.info(TAG, "deviceListTouched curState:"
            + mStateMachine.getCurState().getName());

        /**
        * carplay.
        * process TOUCH_DEVICE_LIST for InCarPlay state for CACDF-18447.
        * when transfer to device list, there is may no topActivity changed event.
        */
        if ((mStateMachine.mInBorrowUser == mStateMachine.getCurState())
            || (mStateMachine.mInCarPlay == mStateMachine.getCurState())
            || (mStateMachine.mInTempCarPlay == mStateMachine.getCurState())) {
            mStateMachine.sendMessage(TOUCH_DEVICE_LIST);
            CpScreenOffManager.getInstance().topActivityChanged();
        }
    }

    /**
     * Following event is for enterring to carplay when show.
     */
    public void screenChangedToCarPlay(boolean isQuested) {
        LogUtil.info(TAG, "screenChangedToCarPlay curState:"
            + mStateMachine.getCurState().getName()
            + " mCarPlayAppState:" + mCarPlayAppState
            + " isQuested:" + isQuested);

        /**
        * carplay.
        */
        if (mStateMachine.mInCarPlay != mStateMachine.getCurState()) {
            if (isQuested) {
                mStateMachine.sendMessage(SCREEN_CHANGED_TO_TMP_CARPLAY);
                mStateMachine.sendMessageDelayed(CHECK_APP_IN_TMP_CARPLAY, CARPLAY_APP_CONFIRM_TIMER);
            } else {
                mStateMachine.sendMessage(SCREEN_CHANGED_TO_CARPLAY);
            }
        }
    }

    private void normalScreenChanged() {

        IState status = mStateMachine.getCurState();
        LogUtil.info(TAG, "normalScreenChanged test curState:"
            + status.getName());

        CpScreenOffManager.getInstance().topActivityChanged();
        CpPowerOffManager.getInstance().topActivityChanged();

        // CACDF-75014 if native vr start before carplay session start,
        // when detect tomtom screen, then maybe send take to iphone incorrently.
        // the infoRespone of resoures display incorrently. So avoid this.
        // we need to check whether it is native vr status when screen changed.
        if (CarPlayNaviVrManager.getInstance().getTomTomStatus()) {
            LogUtil.info(TAG, "ignore the screen state change during native vr running");
            return;
        }

        /**
        * take.
        */
        if (mStateMachine.mInTake != mStateMachine.getCurState()) {
            // ignore the normal screen changed when save screen after wired
            // disconnect timer activeted.
            if (mSaveScreenWiredDisTimerActivated != CARPLAY_WIRED_DISCONNECT_TIMER_ACTIVED) {
                mStateMachine.sendMessage(HU_NORMAL_SCREEN_START);
            }
        }
    }

    private void highScreenChanged() {

        LogUtil.info(TAG, "highScreenChanged cur:"
            + mStateMachine.getCurState().getName());

        /**
        * borrow user.
        */
        if (mStateMachine.mInBorrowUser != mStateMachine.getCurState()) {
            mStateMachine.sendMessage(HU_HIGH_SCREEN_START);
        }
    }

    /**
     * start save cp screen when wired cp disconnect timer.
     */
    public void startSaveScreenWiredDisTimer() {
        synchronized (mSaveScreenWiredDisTimerLock) {
            LogUtil.info(TAG, "startSaveScreenWiredDisTimer is started = "
                    + mSaveScreenWiredDisTimerActivated);

            if (mSaveScreenWiredDisTimerActivated  == CARPLAY_WIRED_DISCONNECT_TIMER_ACTIVED) {
                return;
            }

            onSaveScreenWiredDisTimerHandler();
            mSaveScreenWiredDisTimer.schedule(mSaveScreenWiredDisScreenTask, SAVE_SCREEN_WIRED_DISCONNECT_WAIT_TIME);
            mSaveScreenWiredDisTimerActivated = CARPLAY_WIRED_DISCONNECT_TIMER_ACTIVED;
        }
    }

    /**
     * stop save cp screen when wired cp disconnect timer.
     */
    public void stopSaveScreenWiredDisTimer() {
        synchronized (mSaveScreenWiredDisTimerLock) {
            LogUtil.info(TAG, "stopSaveScreenWiredDisTimer is started = "
                    + mSaveScreenWiredDisTimerActivated);

            if (mSaveScreenWiredDisTimerActivated != CARPLAY_WIRED_DISCONNECT_TIMER_ACTIVED) {
                return;
            }

            mSaveScreenWiredDisTimerActivated = CARPLAY_WIRED_DISCONNECT_TIMER_DEACTIVED;

            mSaveScreenWiredDisScreenTask.cancel();
        }
    }

    /**
     * save screen when wired cp disconnect timer handler.
     */
    public void onSaveScreenWiredDisTimerHandler() {
        mSaveScreenWiredDisScreenTask = new TimerTask() {
            @Override
            public void run() {
                stopSaveScreenWiredDisTimer();
                LogUtil.info(TAG, "onSaveScreenWiredDisTimerHandler curState:"
                        + mStateMachine.getCurState().getName());
            }
        };
    }

    private void highestScreenChanged() {

        LogUtil.info(TAG, "highestScreenChanged cur:"
            + mStateMachine.getCurState().getName());

        /**
         * borrow never.
         */
        if (mStateMachine.mInBorrowNever != mStateMachine.getCurState()) {
            mStateMachine.sendMessage(HU_HIGHEST_SCREEN_START);
        }
    }

    private void carplayScreenChanged(boolean isUserInitiated) {
        /*
        LogUtil.info(TAG, "carplayScreenChanged"
            + " isUserInitiated:" + isUserInitiated
            + " curState:" + mStateMachine.getCurState().getName()
            + " curEntity:" + mStateMachine.mScreenEntity.ordinal());

        if (!mCarPlayConnected) {
            LogUtil.error(TAG, "carplay not connect");
            return;
        }
        */
    }

    private ResourceConst.ScreenPriorityId mCurScreenId
        = ResourceConst.ScreenPriorityId.PRIORITY_LEVEL_DEFAULT;

    /**
     * When screen focus change in ViewManager, this api need be called.
     * The focus change need get permission from Apple.
     *
     * @param screenId is screen type
     */
    public void screenFocusChangedTo(ResourceConst.ScreenPriorityId screenPriority,
        boolean isUserInitiated) {
        LogUtil.info(TAG, "screenFocusChangedTo screenPriority = " + screenPriority.ordinal());
        LogUtil.info(TAG, "screenFocusChangedTo mCurScreenId = " + mCurScreenId);
        // CACDF-112449 Do not clear last user mode in case of Ecall
        if (mCurScreenId == screenPriority) {
            return;
        }
        if ((screenPriority == ResourceConst.ScreenPriorityId.PRIORITY_LEVEL_THIRTEEN)
            || (mCurScreenId == ResourceConst.ScreenPriorityId.PRIORITY_LEVEL_THIRTEEN)) {
            mCurScreenId = screenPriority;
            return;
        }
        mCurScreenId = screenPriority;

        if ((mStateMachine.mInCarPlay == mStateMachine.getCurState())
            && (screenPriority != ResourceConst.ScreenPriorityId.PRIORITY_LEVEL_MAX)) {
            CpPowerOffManager.getInstance().topActivityChanged();
        }

        // if ((screenPriority == ResourceConst.ScreenPriorityId.PRIORITY_LEVEL_ONE)
        //     || (screenPriority == ResourceConst.ScreenPriorityId.PRIORITY_LEVEL_TWO)
        //     || (screenPriority == ResourceConst.ScreenPriorityId.PRIORITY_LEVEL_THREE)
        //     || (screenPriority == ResourceConst.ScreenPriorityId.PRIORITY_LEVEL_CUSTOMIZE)) {
        //     normalScreenChanged();
        // } else if (screenPriority
        //     == ResourceConst.ScreenPriorityId.PRIORITY_LEVEL_MAX) {
        //     carplayScreenChanged(isUserInitiated);
        // }
        if (screenPriority
             != ResourceConst.ScreenPriorityId.PRIORITY_LEVEL_MAX) {
            normalScreenChanged();
        }
    }

    /**
     * When received modeChanged event from Apple device.
     * the api will be called.
     */
    public void screenResourceChanged(int screenEntity) {

        LogUtil.info(TAG, "screenResourceChanged"
            + " entity:" + screenEntity
            + " curState:" + mStateMachine.getCurState().getName()
            + " curEntity:" + mStateMachine.mScreenEntity.ordinal());

        if (screenEntity == CpConst.CarPlayEntity.CARPLAY_ENTITY_ACCESSORY.ordinal()) {

            CpPowerOffManager.getInstance().carPlayScreenResourceChanged(
                CpConst.CarPlayEntity.CARPLAY_ENTITY_ACCESSORY);

            CpScreenOffManager.getInstance().carPlayScreenResourceChanged(
                CpConst.CarPlayEntity.CARPLAY_ENTITY_ACCESSORY);

            if (mStateMachine.mScreenEntity == CpConst.CarPlayEntity.CARPLAY_ENTITY_ACCESSORY) {
                LogUtil.info(TAG, "ignore overlap");
                return;
            }
            mStateMachine.mScreenEntity = CpConst.CarPlayEntity.CARPLAY_ENTITY_ACCESSORY;

            stopControllerConfirmTimer();
            startAccessoryConfirmTimer();

        } else if (screenEntity == CpConst.CarPlayEntity.CARPLAY_ENTITY_CONTROLLER.ordinal()) {

            CpPowerOffManager.getInstance().carPlayScreenResourceChanged(
                CpConst.CarPlayEntity.CARPLAY_ENTITY_CONTROLLER);

            CpScreenOffManager.getInstance().carPlayScreenResourceChanged(
                CpConst.CarPlayEntity.CARPLAY_ENTITY_CONTROLLER);

            if (mStateMachine.mScreenEntity == CpConst.CarPlayEntity.CARPLAY_ENTITY_CONTROLLER) {
                LogUtil.info(TAG, "ignore overlap");
                return;
            }
            mStateMachine.mScreenEntity = CpConst.CarPlayEntity.CARPLAY_ENTITY_CONTROLLER;

            stopAccessoryConfirmTimer();
            startControllerConfirmTimer();

        } else if (screenEntity
            == CpConst.CarPlayEntity.CARPLAY_ENTITY_WAITING_AVAILABLE.ordinal()) {
            // CACDF-30348.
            // cp show -> backcamera on -> screen=2 -> backcamera off -> screen=3 ->screen=1
            // after backcamera off 1s, screenResourceChangeConfirm() will judge if screen == 2.
            // DMM will release display activity if screen == 2.(screen may is 3 in the timing).
            mStateMachine.mScreenEntity = CpConst.CarPlayEntity.CARPLAY_ENTITY_WAITING_AVAILABLE;

            // start siri in native ui.
            // stateMachine is in TempCarplay.
            // stop accessory confirm timer to avoid send take when timer end.
            stopAccessoryConfirmTimer();
        }

    }

    /**
     * start confirm timer.
     */
    public void startAccessoryConfirmTimer() {
        synchronized (mAccessoryConfirmTimerLock) {
            LogUtil.info(TAG, "startAccessoryConfirmTimer is started = "
                + mAccessoryConfirmedTimerActivated);

            if (mAccessoryConfirmedTimerActivated) {
                return;
            }

            onAccessoryConfirmTimerHandler();
            mAccessoryConfirmTimer.schedule(mAccessoryConfirmTask, ACCESSORY_CONFIRM_WAIT_TIME);
            mAccessoryConfirmedTimerActivated = true;
        }
    }

    /**
     * stop confirm timer.
     */
    public void stopAccessoryConfirmTimer() {
        synchronized (mAccessoryConfirmTimerLock) {
            LogUtil.info(TAG, "stopAccessoryConfirmTimer is started = "
                + mAccessoryConfirmedTimerActivated);

            if (!mAccessoryConfirmedTimerActivated) {
                return;
            }
            mAccessoryConfirmedTimerActivated = false;

            mAccessoryConfirmTask.cancel();
        }
    }

    /**
     * re-start confirm timer.
     */
    public void restartAccessoryConfirmTimer() {
        synchronized (mAccessoryConfirmTimerLock) {
            LogUtil.info(TAG, "restartAccessoryConfirmTimer is started = "
                + mAccessoryConfirmedTimerActivated);

            if (mAccessoryConfirmedTimerActivated) {
                mAccessoryConfirmTask.cancel();

                onAccessoryConfirmTimerHandler();
                mAccessoryConfirmTimer.schedule(mAccessoryConfirmTask, ACCESSORY_CONFIRM_WAIT_TIME);
                mAccessoryConfirmedTimerActivated = true;
            }
        }
    }

    /**
     * mode changed event may be not final mode, need confirm if final mode .
     */
    public void onAccessoryConfirmTimerHandler() {
        mAccessoryConfirmTask = new TimerTask() {
            @Override
            public void run() {
                stopAccessoryConfirmTimer();
                LogUtil.info(TAG, "onAccessoryConfirmTimerHandler curState:"
                    + mStateMachine.getCurState().getName());

                // CACDF-30847/CACDF-30688.
                // for native showing -> phone start -> phone stop immediately case.
                // screen state from InTake -> InTempCarPlay
                // may no screen setup and screen tear down(using to release display)
                // need the confirm timer to release display.
                if ((mStateMachine.getCurState() == mStateMachine.mInCarPlay)
                    || (mStateMachine.getCurState() == mStateMachine.mInTempCarPlay)) {
                    mStateMachine.sendMessage(FORCE_BACK_TO_INTAKE);
                }
            }
        };
    }

    /**
     * start Status Change Waiting timer.
     */
    public void startStatusChangeWaitingTimer() {
        synchronized (mStatusChangeWaitingTimerLock) {
            LogUtil.info(TAG, "startStatusChangeWaitingTimer is started = "
                + mStatusChangeWaitingTimerActivated);

            if (mStatusChangeWaitingTimerActivated) {
                return;
            }

            onStatusChangeWaitingTimerHandler();
            mStatusChangeWaitingTimer.schedule(mStatusChangeWaitingTask, STATUS_CHANGE_WAIT_TIME);
            mStatusChangeWaitingTimerActivated = true;
        }
    }

    /**
     * stop Status Change Waiting timer.
     */
    public void stopStatusChangeWaitingTimer() {
        synchronized (mStatusChangeWaitingTimerLock) {
            LogUtil.info(TAG, "stopStatusChangeWaitingTimer is started = "
                + mStatusChangeWaitingTimerActivated);

            if (!mStatusChangeWaitingTimerActivated) {
                return;
            }
            mStatusChangeWaitingTimerActivated = false;

            mStatusChangeWaitingTask.cancel();
        }
    }

    /**
     * mode changed event may be not final mode, need confirm if final mode .
     */
    public void onStatusChangeWaitingTimerHandler() {
        mStatusChangeWaitingTask = new TimerTask() {
            @Override
            public void run() {
                stopStatusChangeWaitingTimer();
                LogUtil.info(TAG, "onStatusChangeWaitingTimerHandler curState:"
                    + mStateMachine.getCurState().getName());
            }
        };
    }

    /**
     * start confirm timer.
     */
    public void startControllerConfirmTimer() {
        synchronized (mControllerConfirmTimerLock) {
            LogUtil.info(TAG, "startControllerConfirmTimer is started = "
                    + mControllerConfirmedTimerActivated);

            if (mControllerConfirmedTimerActivated) {
                return;
            }

            onControllerConfirmTimerHandler();
            mControllerConfirmTimer.schedule(mControllerConfirmTask, CONTROLLER_CONFIRM_WAIT_TIME);
            mControllerConfirmedTimerActivated = true;
        }
    }

    /**
     * stop confirm timer.
     */
    public void stopControllerConfirmTimer() {
        synchronized (mControllerConfirmTimerLock) {
            LogUtil.info(TAG, "stopControllerConfirmTimer is started = "
                + mControllerConfirmedTimerActivated);

            if (!mControllerConfirmedTimerActivated) {
                return;
            }

            mControllerConfirmedTimerActivated = false;

            mControllerConfirmTask.cancel();
        }
    }

    /**
     * re-start confirm timer.
     */
    public void restartControllerConfirmTimer() {
        synchronized (mControllerConfirmTimerLock) {
            LogUtil.info(TAG, "restartControllerConfirmTimer is started = "
                + mControllerConfirmedTimerActivated);

            if (mControllerConfirmedTimerActivated) {
                mControllerConfirmTask.cancel();

                onControllerConfirmTimerHandler();
                mControllerConfirmTimer.schedule(mControllerConfirmTask, CONTROLLER_CONFIRM_WAIT_TIME);
                mControllerConfirmedTimerActivated = true;
            }
        }
    }

    /**
     * mode changed event may be not final mode, need confirm if final mode .
     */
    public void onControllerConfirmTimerHandler() {
        mControllerConfirmTask = new TimerTask() {
            @Override
            public void run() {
                stopControllerConfirmTimer();
                LogUtil.info(TAG, "onControllerConfirmTimerHandler curState:"
                    + mStateMachine.getCurState().getName()
                    + " mIsScreenSetup = " + mIsScreenSetup);
                if (!mIsScreenSetup) {
                    mCarPlayManager.releaseScreen();
                }

                if (mStateMachine.getCurState() == mStateMachine.mInTake) {
                    mStateMachine.sendMessage(FORCE_BACK_TO_INCARPLAY);
                }
            }
        };
    }

    /**
     * reset confirm timer.
     */
    public void resetConfirmTimer() {
        LogUtil.info(TAG, "resetConfirmTimer");

        if (!mCarPlayConnected) {
            LogUtil.info(TAG, "resetConfirmTimer carplay not connected");
            return;
        }

        restartControllerConfirmTimer();

        restartAccessoryConfirmTimer();
    }

    /**
     * general notification.
     */
    public void notification(int notify, int param1, int param2, int param3) {
        LogUtil.info(TAG, "notification: notify:" + notify
            + " param1:" + param1
            + " param2:" + param2
            + " param3:" + param3);

        if (notify == CpStackConst.NOTIFY_SCREEN_STARTED) {
            mIsScreenSetup = true;
            mStateMachine.screenSetup(true);
        }

        if (notify == CpStackConst.NOTIFY_SCREEN_STOPPED) {
            mIsScreenSetup = false;

            // release screen.
            // ignore the teardown when the save screen after wired cp
            // disconnect timer activated
            if (mSaveScreenWiredDisTimerActivated != CARPLAY_WIRED_DISCONNECT_TIMER_ACTIVED) {
                mStateMachine.sendMessage(CARPLAY_SCREEN_TEARDOWN);
            }
        }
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
            if (speechEntity != CpStackConst.STACK_ENTITY_CONTROLLER) {
                // x x !1 -1
                if (mCarPlayAppState == CP_APP_STATE_SIRI) {
                    mCarPlayAppState = CP_APP_STATE_NONE;
                    mStateMachine.sendMessage(CARPLAY_APP_STOPPED);
                }
            }

            if (phoneEntity != CpStackConst.STACK_ENTITY_CONTROLLER) {
                // !1 x x -1
                if (mCarPlayAppState == CP_APP_STATE_PHONE) {
                    mCarPlayAppState = CP_APP_STATE_NONE;
                    mStateMachine.sendMessage(CARPLAY_APP_STOPPED);
                }
            }
        }

        if ((speechEntity == CpStackConst.STACK_ENTITY_CONTROLLER)
                && (phoneEntity == CpStackConst.STACK_ENTITY_NONE)) {
            // 0 X 1 X
            if (mCarPlayAppState == CP_APP_STATE_NONE) {
                mCarPlayAppState = CP_APP_STATE_SIRI;
                mCarPlayManager.resetStartActivityTag();
            }
        }

        if (phoneEntity == CpStackConst.STACK_ENTITY_CONTROLLER) {

            // 1 X X X
            if (mCarPlayAppState !=  CP_APP_STATE_PHONE) {
                mCarPlayAppState = CP_APP_STATE_PHONE;
                mStateMachine.sendMessage(CARPLAY_APP_STARTED);
                mCarPlayManager.resetStartActivityTag();
            }
        }
    }

    /**
     * When received resource release event from Apple device.
     * the api will be called.
     */
    public int releaseScreenFocus() {
        LogUtil.info(TAG, "releaseScreenFocus");

        mCarPlayManager.releaseScreen();
        return 0;
    }

    /**
     * when native Vr screen status changed,
     * the api will be called.
     */
    public void nativeVrStatusChangedTo(ResourceConst.NativeVrStatus nativeVrStatus) {
        LogUtil.info(TAG, "nativeVrStatusChangedTo nativeVrStatus = " + nativeVrStatus);
        mBorrowType = CpConst.BorrowType.BORROW_TYPE_NATIVE_VR;
        if (nativeVrStatus == ResourceConst.NativeVrStatus.STATUS_ON) {
            mIsNativeVrShowing = true;

            mStateMachine.sendMessage(HU_HIGH_SCREEN_START);
        } else if (nativeVrStatus == ResourceConst.NativeVrStatus.STATUS_OFF) {
            LogUtil.info(TAG, "nativeVrStatusChangedTo"
                + " mIsPowerOffing = " + mIsPowerOffing
                + " mIsPopupShowing = " + mIsPopupShowing
                + " mIsScreenOffing = " + mIsScreenOffing
                + " mIsAlexDisplayCardShowing = " + mIsAlexDisplayCardShowing);
            mIsNativeVrShowing = false;

            if (mIsPopupShowing || mIsPowerOffing
                    || mIsScreenOffing || mIsAlexDisplayCardShowing) {
                LogUtil.info(TAG, "Ignore nativevr off "
                        + "during popup/poweroff/screenoff/alexadisplaycard");
                return;
            }

            mStateMachine.sendMessage(HU_HIGH_SCREEN_STOP);
        }
    }

    /**
     * Alexa Display Card status has changed.
     * @param displayCardStatus status display card status.
     */
    public void alexaDisplayCardStatusChangedTo(boolean displayCardStatus) {
        LogUtil.info(TAG, "alexaDisplayCardStatusChangedTo displayCardStatus = "
                + displayCardStatus);
        mBorrowType = CpConst.BorrowType.BORROW_TYPE_3RD_APP;
        mIsAlexDisplayCardShowing = displayCardStatus;
        if (displayCardStatus) {
            mStateMachine.sendMessage(HU_HIGH_SCREEN_START);
        } else {
            LogUtil.info(TAG, "alexaDisplayCardStatusChangedTo"
                    + " mIsScreenOffing = " + mIsScreenOffing
                    + " mIsPopupShowing = " + mIsPopupShowing
                    + " mIsNativeVrShowing = " + mIsNativeVrShowing
                    + " mIsPowerOffing = " + mIsPowerOffing);
            if (mIsPopupShowing || mIsScreenOffing
                    || mIsNativeVrShowing || mIsPowerOffing) {
                LogUtil.info(TAG, "Ignore alexadisplaycard off "
                        + "during popup/screenoff/nativevr/poweroff");
                return;
            }
            mStateMachine.sendMessage(HU_HIGH_SCREEN_STOP);
        }
    }

    /**
     * When screen controled by hardkey(off/on) , this api need be called.
     * The focus change need get permission from Apple.
     * @param screenStatus is screen status type
     */
    public void screenStatusChangedTo(ResourceConst.ScreenStatus screenStatus) {
        LogUtil.info(TAG, "screenStatusChangedTo screenStatus = " + screenStatus);
        if (CpPowerOffManager.getInstance().isPowerOn()) {
            mIsPowerOffing = false;
        }

        mBorrowType = CpConst.BorrowType.BORROW_TYPE_DISPLAY_OFF;

        if (screenStatus == ResourceConst.ScreenStatus.STATUS_OFF) {
            mIsScreenOffing = true;

            mStateMachine.sendMessage(HU_HIGH_SCREEN_START);
        } else if (screenStatus == ResourceConst.ScreenStatus.STATUS_ON) {
            LogUtil.info(TAG, "screenStatusChangedTo"
                + " mIsPowerOffing = " + mIsPowerOffing
                + " mIsPopupShowing = " + mIsPopupShowing
                + " mIsNativeVrShowing = " + mIsNativeVrShowing
                + " mIsAlexDisplayCardShowing = " + mIsAlexDisplayCardShowing);

            mIsScreenOffing = false;

            if (mIsPopupShowing || mIsPowerOffing
                    || mIsNativeVrShowing || mIsAlexDisplayCardShowing) {
                LogUtil.info(TAG, "Ignore screen on "
                        + "during popup/poweroff/nativevr/alexadisplaycard");
                return;
            }

            mStateMachine.sendMessage(HU_HIGH_SCREEN_STOP);
        }

    }

    /**
     * The event received from IMS indicating native power off status changed.
     * Using for screen resource manager.
     */
    public void powerStatusChangedTo(ResourceConst.PowerStatus powerStatus) {
        LogUtil.info(TAG, "powerStatusChangedTo powerStatus = " + powerStatus);

        mBorrowType = CpConst.BorrowType.BORROW_TYPE_STANDBY;

        if (powerStatus == ResourceConst.PowerStatus.STATUS_OFF) {
            mIsPowerOffing = true;

            mStateMachine.sendMessage(HU_HIGH_SCREEN_START);
        } else if (powerStatus == ResourceConst.PowerStatus.STATUS_ON) {
            LogUtil.info(TAG, "powerStatusChangedTo"
                + " mIsScreenOffing = " + mIsScreenOffing
                + " mIsPopupShowing = " + mIsPopupShowing
                + " mIsNativeVrShowing = " + mIsNativeVrShowing
                + " mIsAlexDisplayCardShowing = " + mIsAlexDisplayCardShowing);

            mIsPowerOffing = false;

            if (mIsPopupShowing || mIsScreenOffing
                    || mIsNativeVrShowing || mIsAlexDisplayCardShowing) {
                LogUtil.info(TAG, "Ignore power on "
                        + "during popup/screenoff/nativevr/alexadisplaycard");
                return;
            }

            mStateMachine.sendMessage(HU_HIGH_SCREEN_STOP);
        }

    }

    /**
     * The event received from CarPlayAppStateChange indicating popup.
     * Using for screen resource manager.
     */
    public void popupStatusChangedTo(
        ResourceConst.PowerOffConfirmStatus status) {
        LogUtil.info(TAG, "popupStatusChangedTo" + " status = " + status);

        mBorrowType = CpConst.BorrowType.BORROW_TYPE_UI_NOTIFICATION;

        if (status == ResourceConst.PowerOffConfirmStatus.STATUS_OFF) {
            LogUtil.info(TAG, "popupStatusChangedTo"
                + " mIsPowerOffing = " + mIsPowerOffing
                + " mIsScreenOffing = " + mIsScreenOffing
                + " mIsNativeVrShowing = " + mIsNativeVrShowing
                + " mIsAlexDisplayCardShowing = " + mIsAlexDisplayCardShowing
                + " mScreenEntity = "
                + mStateMachine.mScreenEntity);

            mIsPopupShowing = false;

            if (mIsScreenOffing || mIsPowerOffing
                    || mIsNativeVrShowing || mIsAlexDisplayCardShowing) {
                LogUtil.info(TAG, "Ignore popup off "
                        + "during screen/poweroff/nativevr/alexadisplaycard");
                return;
            }

            // Send HU_HIGH_SCREEN_STOP cmd when cp is disconnect
            if (mStateMachine.mScreenEntity == CpConst.CarPlayEntity.CARPLAY_ENTITY_ACCESSORY
                || mStateMachine.mScreenEntity == CpConst.CarPlayEntity.CARPLAY_ENTITY_WAITING_AVAILABLE
                || !mCarPlayConnected) {
                mStateMachine.sendMessage(HU_HIGH_SCREEN_STOP);
            } else {
                mStateMachine.sendMessage(POPUP_DISMISSED_BY_CP_SCREEN);
            }
        } else if (status == ResourceConst.PowerOffConfirmStatus.STATUS_ON) {
            mIsPopupShowing = true;
            mStateMachine.sendMessage(HU_HIGH_SCREEN_START);
        }
    }

    /**
     * Transiton from device switch popup to InCarPlay.
     */
    public void switchDevPopupDismissed() {
        LogUtil.info(TAG, "SwitchDevPopupDismissed, currentstate: "
            + mStateMachine.getCurState().getName());

        mStateMachine.sendMessage(SWITCH_DEVICE_POPUP_DISMISSED);
    }

    /**
     * The event received from CarPlayAppStateChange indicating native backcamera status changed.
     * Using for screen resource manager.
     */
    public void backCameraStatusChangedTo(ResourceConst.AppState state) {
        LogUtil.info(TAG, "backCameraStatusChangedTo AppState = " + state);
        mBorrowType = CpConst.BorrowType.BORROW_TYPE_BACKCAMERA;
        if (state == ResourceConst.AppState.APP_ON) {
            mStateMachine.sendMessage(HU_HIGHEST_SCREEN_START);
        } else if (state == ResourceConst.AppState.APP_OFF) {
            mStateMachine.sendMessage(HU_HIGHEST_SCREEN_STOP);
        }
    }

    /**
     * This function is used to process popup status changed.
     */
    public void forceChangeToTakeState(boolean needRelease) {
        LogUtil.info(TAG, "forceChangeToTakeState,curState="
            + mStateMachine.getCurState().getName());

        mStateMachine.acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_TAKE,
            CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_USER);

        if (needRelease) {
            mCarPlayManager.releaseScreen();
        }
    }

    /**
     * Notify vehicle power mode to cp module.
     * @param ignoff current is ignoff or not.
     */
    public void vehiclePowerModeChangedTo(boolean ignoff) {
        LogUtil.info(TAG, "vehiclePowerModeChangedTo powerMode = " + ignoff);

        if (ignoff) {
            // CACDF-26223.
            mIsPopupShowing = false;

            // usecase:
            // power/screen off -> backcamera start -> ign off.
            // the flags need be released.
            mIsPowerOffing = false;
            mIsScreenOffing = false;
            mIsNativeVrShowing = false;

            mStateMachine.sendMessage(VEHICLE_POWER_MODE_OFF);
        }
    }

    /**
     * The event received from CpPowerOffManager indicating CarPlay phone or siri status changed.
     * Using for power off sequence.
     */
    public void phoneCallStateChanged(ResourceConst.PhoneStatus phoneCallState) {
        mCarPlayManager.phoneCallStateChanged(phoneCallState);
    }

    /**
     * The event received from CpPowerOffManager indicating CarPlay app.
     *  or native top Activity changed.
     * Using for power off sequence.
     */
    public void phoneDisplayStateChanged(ResourceConst.PhoneDisplayStatus phoneDisplayState) {
        mCarPlayManager.phoneDisplayStateChanged(phoneDisplayState);
    }

    /**
     * The event received from CpAppStateManager indicating CarPlay app.
     *  or native top Activity changed.
     * Using for screen off sequence.
     */
    public void setDeviceMirroringRunning(boolean isRunning) {
        LogUtil.info(TAG, "setDeviceMirroringRunning,isRunning =" + isRunning);
        mCarPlayManager.setDeviceMirroringRunning(isRunning);
    }

    /**
     * When received requesting resource from Apple device.
     * the api will be called.
     */
    public int screenResourceRequest() {

        LogUtil.info(TAG, "screenResourceRequest,curState="
            + mStateMachine.getCurState().getName());

        int res = mCarPlayManager.requestVideoFocus(false);
        if (res == ResourceConst.VideoFocusReqResult
            .VIDEOFOCUS_REQUEST_GRANTED.ordinal()) {
            LogUtil.info(TAG, "screen focus request success");

            return CpConst.CarPlayResourceStatus.CARPLAY_RESOURCE_STATUS_AVAILABLE.ordinal();
        } else {
            LogUtil.info(TAG, "screen focus request fail");

            return CpConst.CarPlayResourceStatus.CARPLAY_RESOURCE_STATUS_BUSY.ordinal();
        }
    }

    /**
     * Following call is from Video Resource Manager.
     */
    public void startCarPlayDisplay(DeviceMirrorConst.HmiLastMode mode) {
        LogUtil.info(TAG, "startCarPlayDisplay mode = " + mode);
        LogUtil.info(TAG, "curState=" + mStateMachine.getCurState().getName());
        LogUtil.info(TAG, "perState=" + mStateMachine.getPreState().getName());

        int app = CpStackConst.STACK_APP_DEFAULT;

        if (mode == DeviceMirrorConst.HmiLastMode.MIRROR_HOME) {
            app = CpStackConst.STACK_APP_HOME;
        } else if (mode == DeviceMirrorConst.HmiLastMode.MIRROR_MEDIA) {
            app = CpStackConst.STACK_APP_MUSIC;
        } else if (mode == DeviceMirrorConst.HmiLastMode.MIRROR_PHONE) {
            app = CpStackConst.STACK_APP_PHONE;
        }

        mStateMachine.sendMessage(START_CARPLAY_DISPLAY, app);
    }

    /**
     * Record transfer type of startInfo.
     *
     * @param transfer int transfer type.
     */
    public void recordStartInfo(int transfer) {
        LogUtil.info(TAG, "screen: recordStartInfo transfer = " + transfer);
        mTransferInStartInfo = transfer;
    }

    /**
     * Get current resource state when ending carplay session connect.
     */
    public CpConst.ResourceStatus getCurResourceState() {
        LogUtil.info(TAG, "screen: getCurResourceState");
        if (mStateMachine.getCurState() != null) {
            LogUtil.info(TAG, " curState:" + mStateMachine.getCurrentState().getName());
        }

        if (mStateMachine.getCurState() == mStateMachine.mInBorrowNever) {
            return CpConst.ResourceStatus.RESOURCE_IN_BORROW_NEVER;
        } else if (mStateMachine.getCurState() == mStateMachine.mInBorrowUser) {
            return CpConst.ResourceStatus.RESOURCE_IN_BORROW_USER;
        } else {
            int lastUserModeState = CarPlayLastUserMode.getInstance()
                .getLastUserModeState(CpConst.CarPlayResource.CARPLAY_RESOURCE_SCREEN);
            if (lastUserModeState == CarPlayLastUserMode.LAST_USER_MODE_STATE_ENABLED) {
                LogUtil.info(TAG, "Last User Mode is CarPlay");
                return CpConst.ResourceStatus.RESOURCE_IN_NICE_TO_HAVE;
            }
        }

        return CpConst.ResourceStatus.RESOURCE_IN_TAKE;
    }

    /**
     * Get last resource state when starting carplay session connect.
     */
    public CarPlayStartInfo getLastResourceState() {
        LogUtil.info(TAG, "screen: getLastResourceState");
        if (mStateMachine.getCurState() != null) {
            LogUtil.info(TAG, " curState:" + mStateMachine.getCurState().getName());
        }
        if (mStateMachine.getPreState() != null) {
            LogUtil.info(TAG, " PreState:" + mStateMachine.getPreState().getName());
        }

        CarPlayStartInfo outStartInfo = new CarPlayStartInfo();

        int lastUserModeState = CarPlayLastUserMode.getInstance()
            .getLastUserModeState(CpConst.CarPlayResource.CARPLAY_RESOURCE_SCREEN);

        LogUtil.info(TAG, " lastUserModeState = " + lastUserModeState);

        if (mStateMachine.getCurState() == mStateMachine.mInBorrowUser) {

            // Apple can borrow reasource.
            outStartInfo.screenTransfer = CpConst.CarPlayTransfer
                .CARPLAY_TRANSFER_BORROW.ordinal();
            outStartInfo.screenTransferInfo.transferPriorityValue =
                CpConst.CarPlayPriority.CARPLAY_PRIORITY_USER.ordinal();
            outStartInfo.screenTransferInfo.takeConstraintValue =
                CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_INVALID.ordinal();
            outStartInfo.screenTransferInfo.borrowOrUnborrowConstraintValue =
                CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_USER.ordinal();

            recordStartInfo(CpConst.TRANSFER_TYPE_BORROW_USER);

            return outStartInfo;
        } else if (mStateMachine.getCurState() == mStateMachine.mInBorrowNever) {

            // Apple can borrow reasource never.
            outStartInfo.screenTransfer = CpConst.CarPlayTransfer
                .CARPLAY_TRANSFER_BORROW.ordinal(); // 3
            outStartInfo.screenTransferInfo.transferPriorityValue =
                CpConst.CarPlayPriority.CARPLAY_PRIORITY_USER.ordinal(); // 2
            outStartInfo.screenTransferInfo.takeConstraintValue =
                CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_INVALID.ordinal(); // 0
            outStartInfo.screenTransferInfo.borrowOrUnborrowConstraintValue =
                CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_NEVER.ordinal(); // 3

            recordStartInfo(CpConst.TRANSFER_TYPE_BORROW_NEVER);

            return outStartInfo;
        }

        if (CarPlayLastUserMode.LAST_USER_MODE_STATE_DISABLED
            == lastUserModeState) {
            LogUtil.info(TAG, " decide to donot launch carplay screen.");
            outStartInfo.screenTransfer = CpConst.CarPlayTransfer
                .CARPLAY_TRANSFER_TAKE.ordinal(); // 1

            outStartInfo.screenTransferInfo.transferPriorityValue =
                    CpConst.CarPlayPriority.CARPLAY_PRIORITY_USER.ordinal(); // 2
            outStartInfo.screenTransferInfo.takeConstraintValue =
                    CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_USER.ordinal(); // 2
            outStartInfo.screenTransferInfo.borrowOrUnborrowConstraintValue =
                CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_ANYTIME.ordinal(); // 1

            recordStartInfo(CpConst.TRANSFER_TYPE_TAKE);

            return outStartInfo;
        }

        if (mStateMachine.getCurState() == mStateMachine.mInTake) {
            outStartInfo.screenTransfer = CpConst.CarPlayTransfer
                .CARPLAY_TRANSFER_TAKE.ordinal(); // 1
            outStartInfo.screenTransferInfo.transferPriorityValue =
                    CpConst.CarPlayPriority.CARPLAY_PRIORITY_USER.ordinal(); // 2
            outStartInfo.screenTransferInfo.takeConstraintValue =
                    CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_USER.ordinal(); // 2

            outStartInfo.screenTransferInfo.borrowOrUnborrowConstraintValue =
                CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_ANYTIME.ordinal(); // 1

            recordStartInfo(CpConst.TRANSFER_TYPE_TAKE);

        } else if (mStateMachine.getCurState() == mStateMachine.mInCarPlayDisconnect) {

            outStartInfo.screenTransfer = CpConst.CarPlayTransfer
                .CARPLAY_TRANSFER_TAKE.ordinal();

            outStartInfo.screenTransferInfo.transferPriorityValue =
                CpConst.CarPlayPriority.CARPLAY_PRIORITY_NICETOHAVE.ordinal();
            outStartInfo.screenTransferInfo.takeConstraintValue =
                CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_ANYTIME.ordinal();
            outStartInfo.screenTransferInfo.borrowOrUnborrowConstraintValue =
                CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_ANYTIME.ordinal();

            recordStartInfo(CpConst.TRANSFER_TYPE_NICE_TO_HAVE);

            return outStartInfo;
        }

        if (CarPlayLastUserMode.LAST_USER_MODE_STATE_ENABLED
            == lastUserModeState) {

            LogUtil.info(TAG, " decide to launch carplay screen ");
            outStartInfo.screenTransfer = CpConst.CarPlayTransfer
                .CARPLAY_TRANSFER_TAKE.ordinal();

            outStartInfo.screenTransferInfo.transferPriorityValue =
                CpConst.CarPlayPriority.CARPLAY_PRIORITY_NICETOHAVE.ordinal();
            outStartInfo.screenTransferInfo.takeConstraintValue =
                CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_ANYTIME.ordinal();
            outStartInfo.screenTransferInfo.borrowOrUnborrowConstraintValue =
                CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_ANYTIME.ordinal();

            recordStartInfo(CpConst.TRANSFER_TYPE_NICE_TO_HAVE);
        }

        return outStartInfo;

    }

    /**
     * Get current Borrow Type.
     */
    public int getCurrrentBorrowType() {
        return mBorrowType.ordinal();
    }

    private int screenTypeToPriority(int screenId) {

        LogUtil.info(TAG, "screenTypeToPriority screenId=" + screenId);

        int destPriority = SCREEN_TYPE_UNKNOWN;
        // modify by 0822
        /*
        if ((ResourceConst.ScreenId.PROJECTION_MEDIA.ordinal() == screenId)
            || (ResourceConst.ScreenId.PROJECTION_MEDIA.ordinal() == screenId)) {
            destPriority = SCREEN_TYPE_CARPLAY;
        } else if (ResourceConst.ScreenId.NATIVE_MEDIA.ordinal() == screenId) {
            destPriority = SCREEN_TYPE_HU_NORMAL_PRIORITY;
        } else if (ResourceConst.ScreenId.NATIVE_VR.ordinal() == screenId) {
            destPriority = SCREEN_TYPE_HU_HIGH_PRIORITY;
        } else if (ResourceConst.ScreenId.NATIVE_PHONE_CALL.ordinal() == screenId) {
            destPriority = SCREEN_TYPE_HU_HIGHEST_PRIORITY;
        }*/



        /*
        LogUtil.info(TAG, "screenTypeToPriority destPriority="
            + mProirityToString(destPriority));*/

        return destPriority;
    }

    public void onSessionEstablished(DeviceMirrorDevice device) {
        LogUtil.info(TAG, "onSessionEstablished, mTransferInStartInfo = " + mTransferInStartInfo
            + " currentState = " + mStateMachine.getCurState().getName());

        // send carplay_connect message
        mStateMachine.sendMessage(CARPLAY_CONNECTED);
        mCarPlayConnected = true;

        if (mTransferInStartInfo == CpConst.TRANSFER_TYPE_BORROW_USER) {

            if (mStateMachine.getCurState() == mStateMachine.mInBorrowNever) {
                CarPlayStackCmdHandler.getInstance().ignoreScreenResourceReq();
                mStateMachine.releaseResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_UNBORROW);

                mStateMachine.acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_BORROW,
                    CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_NEVER);
                return;
            }

            // CACDF-36146
            // 1. LastUserMode = carplay
            //     1.1 bacamera on before cp start connect(startinfo BorrowUser).
            //     1.2 bacamera off before cp connect completed.
            //     1.3 send Unborrow + requestUI cmd to iphone when cp connected.
            // 2. LastUserMode = not carplay
            //     2.1 bacamera on before cp start connect(startinfo BorrowUser).
            //     2.2 bacamera off before cp connect completed.
            //     2.3 send Take cmd to iphone when cp connected.
            if (mStateMachine.getCurState() != mStateMachine.mInBorrowUser) {
                int lastUserModeState = CarPlayLastUserMode.getInstance()
                    .getLastUserModeState(CpConst.CarPlayResource.CARPLAY_RESOURCE_SCREEN);
                if (lastUserModeState == CarPlayLastUserMode.LAST_USER_MODE_STATE_ENABLED) {
                    LogUtil.info(TAG, "Last User Mode is CarPlay, issue request ui");
                    mStateMachine.releaseResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_UNBORROW);
                    mStateMachine.requestUi();
                } else {
                    LogUtil.info(TAG, "Last User Mode is not CarPlay, need send take cmd to iphone");
                    mStateMachine.acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_TAKE,
                                    CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_USER);
                }
            }
        } else if (mTransferInStartInfo == CpConst.TRANSFER_TYPE_BORROW_NEVER) {

            if (mStateMachine.getCurState() == mStateMachine.mInBorrowUser) {
                CarPlayStackCmdHandler.getInstance().ignoreScreenResourceReq();
                mStateMachine.releaseResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_UNBORROW);

                mStateMachine.acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_BORROW,
                    CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_USER);
                return;
            }

            // CACDF-36146
            // 1. LastUserMode = carplay
            //     1.1 bacamera on before cp start connect(startinfo BorrowNever).
            //     1.2 bacamera off before cp connect completed.
            //     1.3 send Unborrow + requestUI cmd to iphone when cp connected.
            // 2. LastUserMode = not carplay
            //     2.1 bacamera on before cp start connect(startinfo BorrowNever).
            //     2.2 bacamera off before cp connect completed.
            //     2.3 send Take cmd to iphone when cp connected.
            if (mStateMachine.getCurState() != mStateMachine.mInBorrowNever) {
                int lastUserModeState = CarPlayLastUserMode.getInstance()
                    .getLastUserModeState(CpConst.CarPlayResource.CARPLAY_RESOURCE_SCREEN);
                if (lastUserModeState == CarPlayLastUserMode.LAST_USER_MODE_STATE_ENABLED) {
                    LogUtil.info(TAG, "Last User Mode is CarPlay, issue request ui");
                    mStateMachine.releaseResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_UNBORROW);
                    mStateMachine.requestUi();
                } else {
                    LogUtil.info(TAG, "Last User Mode is not CarPlay, need send take cmd to iphone");
                    mStateMachine.acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_TAKE,
                                    CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_USER);
                }
            }
        } else {

            if (mStateMachine.getCurState() == mStateMachine.mInBorrowUser) {

                mStateMachine.acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_BORROW,
                    CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_USER);

            } else if (mStateMachine.getCurState() == mStateMachine.mInBorrowNever) {

                mStateMachine.acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_BORROW,
                    CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_NEVER);

            }
        }
    }

    /**
     * When received requesting resource from Apple device.
     * the api will be called.
     */
    public void onSessionDestoryed(DeviceMirrorDevice device) {
        LogUtil.info(TAG, "onSessionDestoryed curstate:" + mStateMachine.getCurState().getName()
            + " mScreenEntity:" + mStateMachine.mScreenEntity);

        // CACDF-29180 remove twice onSessionDestoryed to resource manager.
        if (!mCarPlayConnected) {
            LogUtil.info(TAG, "ignore overlap onSessionDestoryed");
            // CACDF-65263.
            // In CarPlay -> backcamera on -> Ign off.
            // after Ign off, DMM will send screen unborrow.
            // After that, screen setup request will notified.
            // In the twice notification, need following process:
            mIsScreenSetup = false;
            return;
        }

        if (mStateMachine.mScreenEntity == CpConst.CarPlayEntity.CARPLAY_ENTITY_CONTROLLER) {
            if (mStateMachine.getCurState() == mStateMachine.mInTake) {
                mStateMachine.sendMessage(FORCE_BACK_TO_INCARPLAYDISCONNECT);
            }
        }

        mIsScreenSetup = false;

        mCarPlayConnected = false;
        stopControllerConfirmTimer();
        stopAccessoryConfirmTimer();
        mStateMachine.sendMessage(CARPLAY_DISCONNECTED);
    }

    /**
     * save screen when wired cp disconnect.
     */
    public void saveScreenWiredDisconnect() {
        stopSaveScreenWiredDisTimer();
        startSaveScreenWiredDisTimer();
    }

    /**
     * judge isIphoneInBorrowState.
     */
    public boolean checkIphoneInBorrowState() {
        LogUtil.info(TAG, "checkIphoneInBorrowState curstate" + mStateMachine.getCurState().getName());
        if ((mStateMachine.getCurState() == mStateMachine.mInCarPlay)
            && mStateMachine.mInCarPlay.isIphoneInBorrowState()) {
            mStateMachine.mInCarPlay.sendUnborrowCmd();
            return true;
        } else {
            return false;
        }
    }

    /**
     * isInCarPlayState.
     */
    public boolean isInCarPlayState() {
        LogUtil.info(TAG, "isInCarPlayState curstate" + mStateMachine.getCurState().getName());
        LogUtil.info(TAG, "isInCarPlayState mIsScreenSetup:" + mIsScreenSetup);


        if ((mStateMachine.getCurState() == mStateMachine.mInCarPlay) || mIsScreenSetup) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * isScreenShowAllow.
     */
    public boolean isScreenShowAllow() {
        LogUtil.info(TAG, "isScreenShowAllow curstate" + mStateMachine.getCurState().getName());

        if (mStateMachine.getCurState() == mStateMachine.mInBorrowNever) {
            return false;
        } else {
            return true;
        }
    }

    /**
     * isScreenInBorrowState.
     */
    public boolean isScreenInBorrowState() {
        LogUtil.info(TAG, "isScreenInBorrowState curstate " + mStateMachine.getCurState().getName());

        if ((mStateMachine.getCurState() == mStateMachine.mInBorrowNever)
            || (mStateMachine.getCurState() == mStateMachine.mInBorrowUser)) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * when poweroff, open the map by siri, the func will be called.
     */
    public void changeToCarPlay() {
        LogUtil.info(TAG, "changeToCarPlay, currentstate: "
            + mStateMachine.getCurState().getName());
        mStateMachine.sendMessage(SCREEN_IN_MAP);
    }

    /**
     * check if carplay surface need release.
     */
    public boolean isScreenNeedRelease() {
        LogUtil.info(TAG, "isScreenNeedRelease curstate " + mStateMachine.getCurState().getName());

        if ((mStateMachine.getCurState() == mStateMachine.mInCarPlay)
            || (mStateMachine.getCurState() == mStateMachine.mInTempCarPlay)) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * check if carplay surface need release.
     */
    public boolean isScreenOwnerInCarPlay() {
        LogUtil.info(TAG, "IsScreenOwnerInCarPlay curstate " + mStateMachine.isScreenOwnerInCarPlay());

        return mStateMachine.isScreenOwnerInCarPlay();
    }
}


