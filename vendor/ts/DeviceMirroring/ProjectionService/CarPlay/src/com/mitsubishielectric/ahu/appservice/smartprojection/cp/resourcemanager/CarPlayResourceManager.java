/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CarPlayResourceManager.java
/// @brief    CarPlayResourceManager.
/// @details  CarPlayResourceManager.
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
import android.os.Handler;
import android.util.Log;

import com.android.internal.util.State;
import com.android.internal.util.StateMachine;

import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceConst;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;

import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CarPlayStartInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CpConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CarPlayResourceStateChange;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CarPlayAppStateChange;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.CarPlayManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CarPlayStack;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CpStackConst;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.Timer;
import java.util.TimerTask;

/**
 * ResourceManager module of CarPlay.
 */

public class CarPlayResourceManager implements CarPlayManager.EventListener {

    private static final String TAG = "CarPlayResourceManager";

    static CarPlayResourceManager sCarPlayResourceManager = null;

    private ScreenResourceManager mScreenResourceManager;
    private AudioResourceManager mAudioResourceManager;
    private CarPlayLastUserMode mLastUserMode;

    private CarPlayManager mCarPlayManager;

    private CpScreenOffManager mCpScreenOffManager;
    private CpPowerOffManager mCpPowerOffManager;

    protected Object mLock = new Object();

    private static final int EVENT_BACKCAMERA_ON  = 1;
    private static final int EVENT_BACKCAMERA_OFF = 2;
    private static final int BACKCAMERA_CONFIRM   = 3;
    // for delay process quickly power cmd.
    private static final int EVENT_POWER_ON       = 4;
    // for delay process quickly power cmd.
    private static final int EVENT_POWER_OFF      = 5;
    private static final int POWER_CONFIRM        = 6;
    private static final int EVENT_SCREEN_ON      = 7;
    private static final int EVENT_SCREEN_OFF     = 8;
    private static final int SCREEN_CONFIRM       = 9;
    private static final int EVENT_POPUP_ON       = 10;
    private static final int EVENT_POPUP_OFF      = 11;
    private static final int POPUP_CONFIRM        = 12;
    private static final int EVENT_REQUEST_UI     = 13;
    private static final int REQUEST_UI_CONFIRM   = 14;

    // for screen status changed.
    private static final int EVENT_SCREEN_SETUP     = 15;
    private static final int EVENT_SCREEN_TEARDOWN  = 16;

    // for wait previous power process finished.
    private static final int POWER_TRY_CONFIRM      = 17;

    // for wait previous power process finished.
    private static final int POPUP_DISMISSED_BY_OTHER = 18;

    private static final int POPUP_ON_CONFIRM         = 19;

    private static final int EVENT_CONFIRM_TIMEROUT        = 500;
    private static final int EVENT_TRY_CONFIRM_TIMEROUT    = 200;
    private static final int REQUEST_UI_CONFIRM_TIMEROUT   = 100;

    private static final int POPUP_OFF_CONFIRM_TIMEROUT    = 20;

    // for wait previous power process finished wait cnt.
    private static final int POWER_TRY_CONFIRM_MAX_CNT     = 10;

    private static final int EVENT_ALEXADISPLAYCARD_ON  = 21;
    private static final int EVENT_ALEXADISPLAYCARD_OFF = 22;

    private ExternalEventHandler mExternalEventHandler;

    private static int SCREEN_STATUS_SETUP    = 1;
    private static int SCREEN_STATUS_TEARDOWN = 2;

    private boolean mVehiclePowerOn = true;
    private boolean mEventRequestUi = false;
    private int mAppLaunch = 0;

    private static final int DEV_SWITCH_POPUP_ACTION_DEFAULT       = -1;
    // before dev switch popup showing, DMM will receive the event.
    private static final int DEV_SWITCH_POPUP_ACTION_SHOW          = 0;
    // before dev switch popup dismissed by X, DMM will receive the event.
    private static final int DEV_SWITCH_POPUP_ACTION_DISMISS_X     = 1;
    // before dev switch popup dismissed by NO, DMM will receive the event.
    private static final int DEV_SWITCH_POPUP_ACTION_DISMISS_NO    = 2;
    // before dev switch popup dismissed by YES, DMM will receive the event.
    private static final int DEV_SWITCH_POPUP_ACTION_DISMISS_YES   = 3;
    // before dev switch popup dismissed by touching other icon, DMM will receive the event.
    private static final int DEV_SWITCH_POPUP_ACTION_DISMISS_OTHER = 4;

    private int mDevSwitchPopupAction = DEV_SWITCH_POPUP_ACTION_DEFAULT;

    /**
     * The construct of the class.
     */
    public CarPlayResourceManager(CarPlayManager manager) {
        if (sCarPlayResourceManager != null) {
            throw new IllegalStateException(
                "sCarPlayResourceManager was already created, use getInstance instead.");
        }
        sCarPlayResourceManager = this;
        mCarPlayManager = manager;

        mLastUserMode = new CarPlayLastUserMode(this, manager);

        mScreenResourceManager = new ScreenResourceManager(manager);
        mAudioResourceManager = new AudioResourceManager(manager);

        mCpScreenOffManager = new CpScreenOffManager(mScreenResourceManager);
        mCpPowerOffManager = new CpPowerOffManager(mScreenResourceManager,mAudioResourceManager);

        createExternalEventHandler();
    }

    /**
     *  Obtain an instance of the CarPlayResourceManager class.
     *  This is the generic method to get an instance of the class. The first instance should be
     *  retrieved using the getInstanceWithContext method.
     */
    public static CarPlayResourceManager getInstance() {
        if (sCarPlayResourceManager == null) {
            throw new IllegalStateException(
                    "Attempted to retrieve a CarPlayResourceManager before construct was called.");
        }
        return sCarPlayResourceManager;
    }


    /**
     * Global Event from Connect Module.
     */
    @Override
    public void onConnected(DeviceMirrorDevice device) {
    }

    @Override
    public void onDisconnected(DeviceMirrorDevice device) {
    }

    @Override
    public void onSessionEstablished(DeviceMirrorDevice device) {
        mLastUserMode.carPlayConnected();

        mScreenResourceManager.onSessionEstablished(device);
        mAudioResourceManager.onSessionEstablished(device);
        mCpScreenOffManager.onSessionEstablished();
        mCpPowerOffManager.onSessionEstablished();
    }

    @Override
    public void onSessionDestoryed(DeviceMirrorDevice device) {
        mLastUserMode.carPlayDisconnected();

        mScreenResourceManager.onSessionDestoryed(device);
        mAudioResourceManager.onSessionDestoryed(device);
        mCpScreenOffManager.onSessionDestoryed();
        mCpPowerOffManager.onSessionDestoryed();
    }

    /**
     * Following event is from HU resourcemanager.
     */
    public void wiredCpScreenDestoryed(DeviceMirrorDevice device) {
        mScreenResourceManager.onSessionDestoryed(device);
    }

    /**
     * Following event is from HU resourcemanager.
     */
    public void sessionDisconnected(DeviceMirrorDevice device) {
        mScreenResourceManager.onSessionDestoryed(device);
        mAudioResourceManager.onSessionDestoryed(device);
    }

    /**
     * Following event is from HU resourcemanager.
     */
    public void screenFocusChangedTo(ResourceConst.ScreenPriorityId screenId,
        boolean isUserInitiated) {
        LogUtil.info(TAG, "screenFocusChangedTo mVehiclePowerOn = " + mVehiclePowerOn
            + " mDevSwitchPopupAction = " + mDevSwitchPopupAction);
        if (!mVehiclePowerOn) {
            return;
        }

        // CACAQ-7465.
        // When user touch device switch notification, HMI will call the api.
        // DMM should ignore next normal screen change.
        if (mDevSwitchPopupAction != DEV_SWITCH_POPUP_ACTION_SHOW) {
            mScreenResourceManager.screenFocusChangedTo(screenId, isUserInitiated);
        }

        mDevSwitchPopupAction = DEV_SWITCH_POPUP_ACTION_DEFAULT;
    }

    /**
     * release screen when wired cp disconnect.
     */
    public void releaseScreenWiredCpDisconnect() {
        mScreenResourceManager.saveScreenWiredDisconnect();
    }

    /**
     * Following event is from CarPlayManager.
     */
    public void screenChangedToCarPlay(boolean isQuested) {
        LogUtil.info(TAG, "screenChangedToCarPlay mVehiclePowerOn = " + mVehiclePowerOn);
        if (!mVehiclePowerOn) {
            return;
        }

        mScreenResourceManager.screenChangedToCarPlay(isQuested);
    }

    /**
     * Following event is from resetConfirmTimer.
     */
    public void resetConfirmTimer() {
        mScreenResourceManager.resetConfirmTimer();
    }

    /**
     * Following event is for user touch device list icon.
     */
    public void deviceListTouched() {
        LogUtil.info(TAG, "deviceListTouched mVehiclePowerOn = " + mVehiclePowerOn);
        if (!mVehiclePowerOn) {
            return;
        }

        mScreenResourceManager.deviceListTouched();
    }

    /**
     * Notify vehicle power mode to cp module.
     * @param ignoff current is ignoff or not.
     */
    public void vehiclePowerModeChangedTo(boolean ignoff) {
        LogUtil.info(TAG, "vehiclePowerModeChangedTo ignoff = " + ignoff);

        mVehiclePowerOn = !ignoff;

        mScreenResourceManager.vehiclePowerModeChangedTo(ignoff);
        mAudioResourceManager.vehiclePowerModeChangedTo(ignoff);

        if (ignoff) {
            // CACDF-26092.
            mCpPowerOffManager.powerStatusChangedTo(ResourceConst.PowerStatus.STATUS_ON);
            mCpScreenOffManager.screenStatusChangedTo(ResourceConst.ScreenStatus.STATUS_ON);
            // CACDF-134607
            CarPlayStack.getInstance().vehicleIgnOff();
        }
    }

    public void cpAudioFocusGained(ResourceConst.AudioId causeAudioId) {
        mAudioResourceManager.cpAudioFocusGained(causeAudioId);
    }

    /**
     * Following event is from HU resourcemanager.
     */
    public void audioFocusChangedTo(ResourceConst.AudioId causeAudioId,
            ResourceConst.AudioFocusNotify focusChange) {
        LogUtil.info(TAG, "audioFocusChangedTo mVehiclePowerOn = " + mVehiclePowerOn);
        if (!mVehiclePowerOn) {
            return;
        }

        mAudioResourceManager.audioFocusChangedTo(causeAudioId, focusChange);

        if ((causeAudioId == ResourceConst.AudioId.NATIVE_TOMTOM_VR
            || causeAudioId == ResourceConst.AudioId.NATIVE_ALEXA_VR)
            && (mAudioResourceManager.checkIsHasNativeVr())) {
            if (focusChange == ResourceConst.AudioFocusNotify.AUDIOFOCUS_GAIN) {
                if (causeAudioId == ResourceConst.AudioId.NATIVE_TOMTOM_VR) {
                    mScreenResourceManager.nativeVrStatusChangedTo(
                        ResourceConst.NativeVrStatus.STATUS_ON);
                } else {
                    // do nothing
                }
                CarPlayStack.getInstance().nativeVrStateChange(true);
            } else if (focusChange == ResourceConst.AudioFocusNotify.AUDIOFOCUS_LOSS) {
                if (causeAudioId == ResourceConst.AudioId.NATIVE_TOMTOM_VR) {
                    mScreenResourceManager.nativeVrStatusChangedTo(
                        ResourceConst.NativeVrStatus.STATUS_OFF);
                } else {
                    // do nothing
                }
                CarPlayStack.getInstance().nativeVrStateChange(false);
            }
        }
    }

    public void screenStatusChangedTo(ResourceConst.ScreenStatus screenStatus) {
        synchronized (mLock) {
            if (screenStatus == ResourceConst.ScreenStatus.STATUS_ON) {
                mExternalEventHandler.sendEmptyMessage(EVENT_SCREEN_ON);
            } else {
                mExternalEventHandler.sendEmptyMessage(EVENT_SCREEN_OFF);
            }
        }
    }

    public void screenStatusChangedToInner(ResourceConst.ScreenStatus screenStatus) {
        LogUtil.info(TAG, "screenStatusChangedToInner mVehiclePowerOn = " + mVehiclePowerOn);
        if (!mVehiclePowerOn) {
            return;
        }

        mCpScreenOffManager.screenStatusChangedTo(screenStatus);
    }

    public void powerStatusChangedTo(ResourceConst.PowerStatus powerStatus) {
        mCpPowerOffManager.updateRealPowerOff(powerStatus);

        synchronized (mLock) {
            if (powerStatus == ResourceConst.PowerStatus.STATUS_ON) {
                mExternalEventHandler.sendEmptyMessage(EVENT_POWER_ON);
            } else {
                mExternalEventHandler.sendEmptyMessage(EVENT_POWER_OFF);
            }
        }
    }

    public void powerStatusChangedToInner(ResourceConst.PowerStatus powerStatus) {
        LogUtil.info(TAG, "powerStatusChangedToInner mVehiclePowerOn = " + mVehiclePowerOn);
        if (!mVehiclePowerOn) {
            return;
        }

        mCpPowerOffManager.powerStatusChangedTo(powerStatus);
    }

    /**
     * This function is used to process popup status changed.
     */
    public void popupStatusChangedTo(ResourceConst.PowerOffConfirmStatus status) {
        LogUtil.info(TAG, "popupStatusChangedTo mDevSwitchPopupAction = " + mDevSwitchPopupAction
            + ", mVehiclePowerOn = " + mVehiclePowerOn);
        // CACDF-32655, ignore popup change after ign on.
        if (!mVehiclePowerOn) {
            return;
        }

        // CACAQ-7465.
        // When user dismiss the device switch popup by YES or touch other icon.
        // DMM should send no cmd to iPhone for next popup dismissed event.
        // When user dismiss the device switch popup by X or NO.
        // DMM should send unborrow for next popup dismissed event.
        if ((mDevSwitchPopupAction == DEV_SWITCH_POPUP_ACTION_DISMISS_YES)
            || (mDevSwitchPopupAction == DEV_SWITCH_POPUP_ACTION_DISMISS_OTHER)) {
            mScreenResourceManager.switchDevPopupDismissed();
        } else {
            if (status == ResourceConst.PowerOffConfirmStatus.STATUS_ON) {
                synchronized (mLock) {
                    mExternalEventHandler.sendEmptyMessage(EVENT_POPUP_ON);
                }
            } else {
                // waiting switchDevPopupAction 4
                synchronized (mLock) {
                    mExternalEventHandler.sendEmptyMessage(EVENT_POPUP_OFF);
                }
            }
        }

        mDevSwitchPopupAction = DEV_SWITCH_POPUP_ACTION_DEFAULT;
    }

    public void popupStatusChangedToInner(ResourceConst.PowerOffConfirmStatus status) {
        LogUtil.info(TAG, "popupStatusChangedToInner mVehiclePowerOn = " + mVehiclePowerOn);
        if (!mVehiclePowerOn) {
            return;
        }

        mScreenResourceManager.popupStatusChangedTo(status);
    }

    public void backCameraStatusChangedTo(ResourceConst.AppState state) {

        synchronized (mLock) {
            if (state == ResourceConst.AppState.APP_ON) {
                mExternalEventHandler.sendEmptyMessage(EVENT_BACKCAMERA_ON);
            } else {
                mExternalEventHandler.sendEmptyMessage(EVENT_BACKCAMERA_OFF);
            }
        }
    }

    /**
     * CarPlay applaunch is from HU resourcemanager.
     */
    public void carPlayStatusChangedTo(int app) {
        synchronized (mLock) {
            LogUtil.info(TAG, "carPlayStatusChangedTo app : " + app);
            mExternalEventHandler.sendEmptyMessage(EVENT_REQUEST_UI);
            mAppLaunch = app;
        }
    }

    public void backCameraStatusChangedToInner(ResourceConst.AppState state) {
        LogUtil.info(TAG, "backCameraStatusChangedToInner mVehiclePowerOn = " + mVehiclePowerOn);
        if (!mVehiclePowerOn) {
            return;
        }

        mScreenResourceManager.backCameraStatusChangedTo(state);
    }

    /**
     * This function is used to for state to take.
     */
    public void forceChangeToTakeState(boolean needRelease) {
        mScreenResourceManager.forceChangeToTakeState(needRelease);
        // LOG-1016-1825.txt.
        mCarPlayManager.forceChangeToTakeState();
    }

    private void createExternalEventHandler() {
        Looper looper;
        if ((looper = Looper.myLooper()) != null) {
            mExternalEventHandler = new ExternalEventHandler(this, looper);
        } else if ((looper = Looper.getMainLooper()) != null) {
            mExternalEventHandler = new ExternalEventHandler(this, looper);
        } else {
            mExternalEventHandler = null;
        }
    }

    public class ExternalEventHandler extends Handler {
        private CarPlayResourceManager     mResourceManager;

        // this status record backcamera status;
        private ResourceConst.AppState     backCameraStatus = ResourceConst.AppState.APP_OFF;

        // this status record screen off status;
        private ResourceConst.ScreenStatus screenOffStatus  = ResourceConst.ScreenStatus.STATUS_OFF;

        // this status record power off status;
        private ResourceConst.PowerStatus  powerOffStatus   = ResourceConst.PowerStatus.STATUS_OFF;

        private boolean mAlexDisplayCardStatus = false;

        // this status record popup status;
        private ResourceConst.PowerOffConfirmStatus  popupStatus
            = ResourceConst.PowerOffConfirmStatus.STATUS_OFF;

        private boolean devSwitchPopupActionFour = false;

        private int screenStatus = SCREEN_STATUS_TEARDOWN;

        private int mPowerWaitCnt = 0;

        public ExternalEventHandler(CarPlayResourceManager rm, Looper looper) {
            super(looper);
            mResourceManager = rm;
        }

        @Override
        public void handleMessage(Message msg) {
            synchronized (mLock) {
                LogUtil.info(TAG, "handleMessage Start: " + msg.what);

                switch (msg.what) {
                    // the following process is for backcamera.
                    case EVENT_BACKCAMERA_ON: {
                        backCameraStatus = ResourceConst.AppState.APP_ON;
                        mEventRequestUi = false;

                        if (hasMessages(BACKCAMERA_CONFIRM)) {
                            LogUtil.info(TAG, "EVENT_BACKCAMERA_ON wait final event");
                        } else {
                            sendEmptyMessageDelayed(BACKCAMERA_CONFIRM, EVENT_CONFIRM_TIMEROUT);
                        }
                        break;
                    }
                    case EVENT_BACKCAMERA_OFF: {
                        backCameraStatus = ResourceConst.AppState.APP_OFF;
                        mEventRequestUi = false;

                        if (hasMessages(BACKCAMERA_CONFIRM)) {
                            LogUtil.info(TAG, "EVENT_BACKCAMERA_OFF wait final event");
                        } else {
                            sendEmptyMessageDelayed(BACKCAMERA_CONFIRM, EVENT_CONFIRM_TIMEROUT);
                        }
                        break;
                    }
                    case BACKCAMERA_CONFIRM: {
                        LogUtil.info(TAG, "BACKCAMERA_CONFIRM backCameraStatus: "
                            + backCameraStatus);

                        mResourceManager.backCameraStatusChangedToInner(
                            backCameraStatus);
                        if (mEventRequestUi && (backCameraStatus == ResourceConst.AppState.APP_OFF)) {
                            sendEmptyMessageDelayed(REQUEST_UI_CONFIRM, REQUEST_UI_CONFIRM_TIMEROUT);
                        }
                        break;
                    }

                    case EVENT_REQUEST_UI: {
                        LogUtil.info(TAG, "EVENT_REQUEST_UI reuqest UI");
                        if (hasMessages(BACKCAMERA_CONFIRM)) {
                            LogUtil.info(TAG, "EVENT_REQUEST_UI wait final event");
                            mEventRequestUi = true;
                        } else {
                            mEventRequestUi = false;
                        }
                        break;
                    }
                    case REQUEST_UI_CONFIRM: {
                        LogUtil.info(TAG, "REQUEST_UI_CONFIRM reuqest UI");
                        CarPlayStack.getInstance().appLaunch(mAppLaunch);
                        mEventRequestUi = false;
                        break;
                    }
                    // the following process is for power off status.
                    case EVENT_POWER_ON: {
                        // this event meaning power on key touched.

                        // update local current power status.
                        powerOffStatus = ResourceConst.PowerStatus.STATUS_ON;

                        // new power status from user received, need reset try cnt.
                        mPowerWaitCnt = POWER_TRY_CONFIRM_MAX_CNT;

                        if (hasMessages(POWER_CONFIRM) || hasMessages(POWER_TRY_CONFIRM)) {
                            // there is power cmd processing.
                            LogUtil.info(TAG, "EVENT_POWER_ON wait final event");
                        } else {
                            // for quickly touch case, delay 500ms to process.
                            sendEmptyMessageDelayed(POWER_CONFIRM, EVENT_CONFIRM_TIMEROUT);
                        }
                        break;
                    }
                    case EVENT_POWER_OFF: {
                        // this event meaning power off key touch.

                        // update local current power status.
                        powerOffStatus = ResourceConst.PowerStatus.STATUS_OFF;

                        // new power status from user received, need reset try cnt.
                        mPowerWaitCnt = POWER_TRY_CONFIRM_MAX_CNT;

                        if (hasMessages(POWER_CONFIRM) || hasMessages(POWER_TRY_CONFIRM)) {
                            // there is power cmd processing.
                            LogUtil.info(TAG, "EVENT_POWER_OFF wait final event");
                        } else {
                            // for quickly touch case, delay 500ms to process.
                            sendEmptyMessageDelayed(POWER_CONFIRM, EVENT_CONFIRM_TIMEROUT);
                        }
                        break;
                    }
                    case POWER_CONFIRM: {
                        // user's power cmd need be processed.

                        LogUtil.info(TAG, "POWER_CONFIRM powerOffStatus: " + powerOffStatus
                            + " screenStatus: " + screenStatus);

                        if (mScreenResourceManager.isScreenOwnerInCarPlay()) {
                            // current screen owner is carplay.

                            if (hasMessages(POWER_TRY_CONFIRM)) {
                                // there is power cmd processing.
                                LogUtil.info(TAG, "POWER_CONFIRM wait final event");
                                break;
                            }

                            if (powerOffStatus == ResourceConst.PowerStatus.STATUS_ON) {
                                if (screenStatus == SCREEN_STATUS_SETUP) {
                                    // the user's power on cmd can be processed now.
                                    // but previous power off not finished.
                                    // wait some time to check.
                                    LogUtil.info(TAG, "power off is not finished, 1111111111111");
                                    sendEmptyMessageDelayed(POWER_TRY_CONFIRM, EVENT_TRY_CONFIRM_TIMEROUT);

                                    break;
                                }
                            }

                            if (powerOffStatus == ResourceConst.PowerStatus.STATUS_OFF) {
                                if (screenStatus == SCREEN_STATUS_TEARDOWN) {
                                    // the user's power off cmd can be processed now.
                                    // but previous power on not finished.
                                    // wait some time to check.
                                    LogUtil.info(TAG, "power on is not finished, 1111111111111");
                                    sendEmptyMessageDelayed(POWER_TRY_CONFIRM, EVENT_TRY_CONFIRM_TIMEROUT);

                                    break;
                                }
                            }
                        }

                        // for screen owner is accessory case.
                        // for screen owner is carplay, but previous process finished case.
                        // process directly.
                        mResourceManager.powerStatusChangedToInner(
                            powerOffStatus);
                        break;
                    }
                    case POWER_TRY_CONFIRM: {
                        // confirm if previous process finished.
                        LogUtil.info(TAG, "POWER_TRY_CONFIRM powerOffStatus: " + powerOffStatus
                            + " screenStatus: " + screenStatus);

                        if (powerOffStatus == ResourceConst.PowerStatus.STATUS_ON) {
                            if ((screenStatus == SCREEN_STATUS_SETUP) && (mPowerWaitCnt-- > 0)) {
                                // the current status is power on.
                                // but previous power off not finished.
                                // wait some time to check.
                                LogUtil.info(TAG, "power off is not finished, 2222222222222");
                                sendEmptyMessageDelayed(POWER_TRY_CONFIRM, EVENT_TRY_CONFIRM_TIMEROUT);

                                break;
                            }
                        }

                        if (powerOffStatus == ResourceConst.PowerStatus.STATUS_OFF) {
                            if ((screenStatus == SCREEN_STATUS_TEARDOWN) && (mPowerWaitCnt-- > 0)) {
                                // the current status is power on.
                                // but previous power off not finished.
                                // wait some time to check.
                                LogUtil.info(TAG, "power on is not finished, 22222222222222");
                                sendEmptyMessageDelayed(POWER_TRY_CONFIRM, EVENT_TRY_CONFIRM_TIMEROUT);

                                break;
                            }
                        }

                        // for screen owner is carplay, but previous process finished case.
                        // process directly.
                        mResourceManager.powerStatusChangedToInner(
                            powerOffStatus);
                        break;
                    }
                    case EVENT_SCREEN_SETUP: {
                        LogUtil.info(TAG, "EVENT_SCREEN_SETUP");

                        screenStatus = SCREEN_STATUS_SETUP;
                        break;
                    }
                    case EVENT_SCREEN_TEARDOWN: {
                        LogUtil.info(TAG, "EVENT_SCREEN_TEARDOWN");

                        screenStatus = SCREEN_STATUS_TEARDOWN;
                        break;
                    }
                    // the following process is for screen off status.
                    case EVENT_SCREEN_ON: {
                        screenOffStatus = ResourceConst.ScreenStatus.STATUS_ON;

                        if (hasMessages(SCREEN_CONFIRM)) {
                            LogUtil.info(TAG, "EVENT_SCREEN_ON wait final event");
                        } else {
                            sendEmptyMessageDelayed(SCREEN_CONFIRM, EVENT_CONFIRM_TIMEROUT);
                        }
                        break;
                    }
                    case EVENT_SCREEN_OFF: {
                        screenOffStatus = ResourceConst.ScreenStatus.STATUS_OFF;

                        if (hasMessages(SCREEN_CONFIRM)) {
                            LogUtil.info(TAG, "EVENT_SCREEN_OFF wait final event");
                        } else {
                            sendEmptyMessageDelayed(SCREEN_CONFIRM, EVENT_CONFIRM_TIMEROUT);
                        }
                        break;
                    }
                    case SCREEN_CONFIRM: {
                        LogUtil.info(TAG, "SCREEN_CONFIRM screenOffStatus: "
                            + screenOffStatus);

                        mResourceManager.screenStatusChangedToInner(
                            screenOffStatus);
                        break;
                    }
                    // the following process is for popup status.
                    /* case EVENT_POPUP_ON: {
                        popupStatus = ResourceConst.PowerOffConfirmStatus.STATUS_ON;

                        if (hasMessages(POPUP_CONFIRM)) {
                            LogUtil.info(TAG, "EVENT_POPUP_ON wait final event");
                        } else {
                            sendEmptyMessageDelayed(POPUP_CONFIRM, EVENT_CONFIRM_TIMEROUT);
                        }
                        break;
                    }*/
                    case EVENT_POPUP_OFF: {

                        devSwitchPopupActionFour = false;

                        if (hasMessages(POPUP_ON_CONFIRM)) {
                            sendEmptyMessageDelayed(POPUP_CONFIRM, 
                                EVENT_CONFIRM_TIMEROUT + POPUP_OFF_CONFIRM_TIMEROUT);
                        } else {
                            sendEmptyMessageDelayed(POPUP_CONFIRM, POPUP_OFF_CONFIRM_TIMEROUT);
                        }
                        break;
                    }
                    case POPUP_CONFIRM: {
                        LogUtil.info(TAG, "POPUP_CONFIRM devSwitchPopupActionFour: "
                            + devSwitchPopupActionFour);

                        if (!devSwitchPopupActionFour) {
                            mResourceManager.popupStatusChangedToInner(
                                ResourceConst.PowerOffConfirmStatus.STATUS_OFF);
                        } else {
                            mScreenResourceManager.switchDevPopupDismissed();
                        }

                        devSwitchPopupActionFour = false;
                        break;
                    }
                    case POPUP_DISMISSED_BY_OTHER: {
                        LogUtil.info(TAG, "POPUP_DISMISSED_BY_OTHER devSwitchPopupActionFour: "
                            + devSwitchPopupActionFour);

                        devSwitchPopupActionFour = true;
                        break;
                    }
                    case EVENT_POPUP_ON: {
                        // usecase:
                        // native showing -> popup showing -> backcamera on
                        // backcamere off -> popup on.
                        // popup showing after backcamera off
                        // because backcamera delay process, popup on need delay process.
                        if (hasMessages(BACKCAMERA_CONFIRM)
                            && (backCameraStatus == ResourceConst.AppState.APP_OFF)) {
                            LogUtil.info(TAG, "EVENT_POPUP_ON backcamera is waiting process");
                            LogUtil.info(TAG, "Delay process the EVENT_POPUP_ON");

                            sendEmptyMessageDelayed(POPUP_ON_CONFIRM, EVENT_CONFIRM_TIMEROUT);
                        } else {
                            mResourceManager.popupStatusChangedToInner(
                                ResourceConst.PowerOffConfirmStatus.STATUS_ON);
                        }
                        break;
                    }
                    case POPUP_ON_CONFIRM: {
                        LogUtil.info(TAG, "POPUP_ON_CONFIRM");

                        mResourceManager.popupStatusChangedToInner(
                            ResourceConst.PowerOffConfirmStatus.STATUS_ON);
                        break;
                    }
                    case EVENT_ALEXADISPLAYCARD_ON:
                        mScreenResourceManager.alexaDisplayCardStatusChangedTo(true);
                        break;
                    case EVENT_ALEXADISPLAYCARD_OFF:
                        mScreenResourceManager.alexaDisplayCardStatusChangedTo(false);
                        break;
                    default: {
                        LogUtil.error(TAG, "handleMessage() Unknown event type: " + msg.what);
                        break;
                    }
                }
            }
            LogUtil.info(TAG, "handleMessage end: " + msg.what);

        }
    }



    /**
     * app state change notification.
     */
    public void appStateChanged(int phoneEntity,
            int tbtEntity, int speechEntity, int speechMode) {
        mAudioResourceManager.appStateChanged(phoneEntity, tbtEntity, speechEntity, speechMode);
        mScreenResourceManager.appStateChanged(phoneEntity, tbtEntity, speechEntity, speechMode);
    }

    /**
     * Following event is from Apple device.
     */
    public void resourceChanged(int screenEntity, int audioEntity,
        int perScreenEntity, int perAudioEntity) {
        mCarPlayManager.resourceChanged(screenEntity, audioEntity);
        mScreenResourceManager.screenResourceChanged(screenEntity);
        mAudioResourceManager.audioResourceChanged(audioEntity, perAudioEntity);
    }

    /**
     * check screen show request way.
     */
    public boolean checkSurfaceIsRequested() {
        return mCarPlayManager.checkSurfaceRequestStatus();
    }

    /**
     * Following event is from Apple device.
     */
    public int resourceRequest(int resource, int requestType, int sampleRate, int vocoderSampleRate) {
        if (resource == CpConst.CarPlayResource.CARPLAY_RESOURCE_AUDIO.ordinal()) {
            return mAudioResourceManager.audioResourceRequest(requestType, sampleRate, vocoderSampleRate);
        } else {
            mCarPlayManager.requestSurface();
            return mScreenResourceManager.screenResourceRequest();
        }
    }

    /**
     * general notification.
     */
    public void notification(int notify, int param1, int param2, int param3) {
        synchronized (mLock) {
            if (notify == CpStackConst.STACK_EVENT_NOTIFIY_SCREEN_STARTED) {
                mExternalEventHandler.sendEmptyMessage(EVENT_SCREEN_SETUP);
            } else if (notify == CpStackConst.STACK_EVENT_NOTIFIY_SCREEN_STOPPED) {
                mExternalEventHandler.sendEmptyMessage(EVENT_SCREEN_TEARDOWN);

                // Adding in WindowManager Solution.
                // Using to hide Cp SurfaceView.
                mCarPlayManager.hideWinMgrSurface();
            }
        }

        mAudioResourceManager.notification(notify, param1,
            param2, param3);
        mScreenResourceManager.notification(notify, param1,
            param2, param3);
    }

    /**
     * Following call is from Video Resource Manager.
     */
    public void startCarPlayDisplay(DeviceMirrorConst.HmiLastMode mode) {
        mScreenResourceManager.startCarPlayDisplay(mode);
    }


    /**
     * Following call is from Native Module.
     */
    public void duckAudio(int durationMsec, int volumedB) {
        mAudioResourceManager.duckAudio(durationMsec, volumedB);
    }

    /**
     * Following call is from Native Module.
     */
    public void unduckAudio(int durationMsec) {
        mAudioResourceManager.unduckAudio(durationMsec);
    }

    /**
     * Get last resource state when starting carplay session connect.
     *
     * @param resourceType in resource type.
     * @param outTransfer out transfer type.
     * @param outTransferInfo out transfer info.
     */
    public CarPlayStartInfo getLastResourceState(CpConst.CarPlayResource resourceType) {
        if (resourceType == CpConst.CarPlayResource.CARPLAY_RESOURCE_SCREEN) {
            return mScreenResourceManager.getLastResourceState();
        } else {
            return mAudioResourceManager.getLastResourceState();
        }
    }

    /**
     * Get current Borrow Type.
     *
     * @param resourceType in resource type.
     */
    public int getCurrrentBorrowType(CpConst.CarPlayResource resourceType) {
        if (resourceType == CpConst.CarPlayResource.CARPLAY_RESOURCE_SCREEN) {
            return mScreenResourceManager.getCurrrentBorrowType();
        } else {
            return mAudioResourceManager.getCurrrentBorrowType();
        }
    }

    /**
     * Get current resource state when ending carplay session connect.
     *
     * @param resourceType in resource type.
     */
    public CpConst.ResourceStatus getCurResourceState(CpConst.CarPlayResource resourceType) {
        if (resourceType == CpConst.CarPlayResource.CARPLAY_RESOURCE_SCREEN) {
            return mScreenResourceManager.getCurResourceState();
        } else {
            return mAudioResourceManager.getCurResourceState();
        }
    }

    /**
     * When bt phone -> carplay phone, play cmd need be sent if audio last mode is carplay.
     *
     */
    public void setPlayReSendFlag() {
        mAudioResourceManager.setPlayReSendFlag();
    }

    public AudioResourceManager getAudioResourceManager() {
        return mAudioResourceManager;
    }

    public void setDeviceMirroringRunning(boolean isRunning) {
        mScreenResourceManager.setDeviceMirroringRunning(isRunning);
    }

    public void releaseCurrentMic() {
        mAudioResourceManager.releaseCurrentMic();
    }

    public void releaseCurrentAudio() {
        mAudioResourceManager.releaseCurrentAudio();
    }

    /**
     * getscreenResourceManager.
     */
    public ScreenResourceManager getscreenResourceManager() {
        if (mScreenResourceManager != null) {
            return mScreenResourceManager;
        } else {
            return null;
        }
    }

    /**
     * judge current screen is in power off or screen off.
     */
    public boolean isInPowerOffScreenOffState() {
        return (mCpScreenOffManager.isScreenOff()
            || mCpPowerOffManager.isPowerOff());
    }

    /**
     * judge current carplay screen is in foreground or not.
     */
    public boolean isCarPlayShown() {
        return mScreenResourceManager.isInCarPlayState();
    }

    /**
     * judge isIphoneInBorrowState.
     */
    public boolean checkIphoneInBorrowState() {
        return mScreenResourceManager.checkIphoneInBorrowState();
    }

    /**
     * isScreenShowAllow.
     */
    public boolean isScreenShowAllow() {
        return mScreenResourceManager.isScreenShowAllow();
    }

    /**
     * check if carplay surface need release.
     */
    public boolean isScreenNeedRelease() {
        return mScreenResourceManager.isScreenNeedRelease();
    }

    /**
     * isScreenInBorrowState.
     */
    public boolean isScreenInBorrowState() {
        return mScreenResourceManager.isScreenInBorrowState();
    }

    /**
     * isBTphoneCalling.
     */
    public void disableBluetooth() {
        mAudioResourceManager.disableBluetooth();
    }

    /**
     * CACDF-35442, ignore for first(default) mode changed(Accessory) after connected.
     * clear local status when cp connection starting.
     */
    public void clearLocalStatus() {
        mAudioResourceManager.clearLocalStatus();
    }

    /**
     * * Switch Projection Popup is shown.
     *
     * @param press
     *     0: shown
     *     1: dismiss because of x
     *     2: dismiss because of No
     *     3: dismiss because of Yes
     *     4: dismiss because of other reasons
     */
    public void switchDevPopupAction(int press) {
        LogUtil.info(TAG, "switchDevPopupAction press = " + press);

        mDevSwitchPopupAction = press;

        if (mDevSwitchPopupAction == DEV_SWITCH_POPUP_ACTION_DISMISS_OTHER) {
            synchronized (mLock) {
                mExternalEventHandler.sendEmptyMessage(POPUP_DISMISSED_BY_OTHER);
            }
        }
    }

    /**
     * CACDF-34754, last audio source is in CarPlay, clear local record.
     */
    public void initLocalLastAudioSource(ResourceConst.AudioId audioId, boolean isForConnect) {
        mAudioResourceManager.initLocalLastAudioSource(audioId, isForConnect);
    }

    /**
     * Alexa Display Card Status Changed.
     * @param displayCardStatus alex display card status.
     */
    public void alexaDisplayCardStatusChangedTo(boolean displayCardStatus) {
        if (displayCardStatus) {
            mExternalEventHandler.sendEmptyMessage(EVENT_ALEXADISPLAYCARD_ON);
        } else {
            mExternalEventHandler.sendEmptyMessage(EVENT_ALEXADISPLAYCARD_OFF);
        }
    }
}


