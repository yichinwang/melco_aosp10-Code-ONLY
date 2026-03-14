/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CarPlayStackEventHandler.java
/// @brief    CarPlayStackEventHandler.
/// @details  CarPlayStackEventHandler.
/// @version 1.0
/// @author  chengjie
/// @date    2018-09-23
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-09-25               chengjie         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts;

import android.util.Log;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;


import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CpConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;

import com.mitsubishielectric.ahu.android.carplay.CarPlay;
import com.mitsubishielectric.ahu.android.carplay.CarPlayClient;

import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth.BluetoothController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.resourcemanager.CarPlayResourceManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.connect.CarPlayConnect;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.CarPlayManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CarPlayStartInfo;

import java.util.Arrays;
import java.lang.StringBuffer;
import java.util.Timer;
import java.util.TimerTask;

/**
 * StackEventHandler module of CarPlay.
 */
public class CarPlayStackEventHandler {

    private static final String TAG = "CarPlayStackEventHandler";

    private static final int BIT_MASK_0XFF = 0xFF;

    private CarPlayManager mCarPlayManager;

    private HandlerThread mHandlerThread;

    public StackEventHandler mStackEventHandler;

    public static final int NATIVE_VIEW_CONFIRM_WAIT_TIME   = 3000;

    public static final int SURFACE_WAITING_WAIT_TIME       = 3000;

    public static final int SURFACE_DESTORY_CONFIRM_WAIT_TIME  = 3000;

    public static final int SURFACE_FILLED_CONFIRM_WAIT_TIME  = 4000;

    /**
     * The lock is used to protect mNativeViewConfirmTimer.
     */
    private Object mNativeViewConfirmTimerLock = new Object();

    private Timer mNativeViewConfirmTimer = new Timer();
    private TimerTask mNativeViewConfirmTask;
    private boolean mNativeViewConfirmedTimerActivated = false;

    /**
     * The lock is used to protect mWindowManagerNativeViewConfirmTimer.
     */
    private Object mWindowManagerNativeViewConfirmTimerLock = new Object();

    private Timer mWindowManagerNativeViewConfirmTimer = new Timer();
    private TimerTask mWindowManagerNativeViewConfirmTask;
    private boolean mWindowManagerNativeViewConfirmedTimerActivated = false;

    /**
     * The lock is used to protect mSurfaceWaitingTimer.
     */
    private Object mSurfaceWaitingTimerLock = new Object();

    private Timer mSurfaceWaitingTimer = new Timer();
    private TimerTask mSurfaceWaitingTask;
    private boolean mSurfaceWaitingTimerActivated = false;

    /**
     * The lock is used to protect mSurfaceDestoryConfirmTimer.
     */
    private Object mSurfaceDestoryConfirmTimerLock = new Object();

    private Timer mSurfaceDestoryConfirmTimer = new Timer();
    private TimerTask mSurfaceDestoryConfirmTask;
    private boolean mSurfaceDestoryConfirmTimerActivated = false;

    /**
     * The lock is used to protect mSurfaceFilledConfirmTimer.
     */
    private Object mSurfaceFilledConfirmTimerLock = new Object();

    private Timer mSurfaceFilledConfirmTimer = new Timer();
    private TimerTask mSurfaceFilledConfirmTask;
    private boolean mSurfaceFilledConfirmTimerActivated = false;

    /**
     * The lock is used to protect mWindowManagerSurfaceFilledConfirmTimer.
     */
    private Object mWindowManagerSurfaceFilledConfirmTimerLock = new Object();

    private Timer mWindowManagerSurfaceFilledConfirmTimer = new Timer();
    private TimerTask mWindowManagerSurfaceFilledConfirmTask;
    private boolean mWindowManagerSurfaceFilledConfirmTimerActivated = false;

    private int mScreenCurrentEntity = CP_RESOURCE_ENTITY_NONE;

    // screen entity state.
    private static final int CP_RESOURCE_ENTITY_NONE       = 0;
    private static final int CP_RESOURCE_ENTITY_CONTROLLER = 1;
    private static final int CP_RESOURCE_ENTITY_ACCESSORY  = 2;
    private static final int CP_RESOURCE_ENTITY_WAITING    = 3;

    private int mSurfaceState = CP_SURFACE_STATE_IDLE;

    private static final int BT_PHONE_IS_CALLING  = 1;


    // IDLE state, request ui not called.
    // changed to CP_SURFACE_STATE_REQUESTUI_CALLED.
    private static final int CP_SURFACE_STATE_IDLE                   = 0;

    // request ui already called.
    // changed to CP_SURFACE_STATE_SHOW_STARTED.
    private static final int CP_SURFACE_STATE_REQUESTUI_CALLED       = 1;

    // show started, it means surface is be used by Stack.
    private static final int CP_SURFACE_STATE_SHOW_STARTED           = 2;

    // means surface is already destoryed.
    // the surface is already used by Stack.
    private static final int CP_SURFACE_STATE_DESTORYED              = 3;

    // means surface already destoryed, but new surface be created.
    // the new surface need be release after sometime.
    private static final int CP_SURFACE_STATE_DESTORYED_NEED_CONFIRM = 4;

    /**
     * The construct of the class.
     */
    public CarPlayStackEventHandler(CarPlayManager manager) {
        mCarPlayManager = manager;

        createStackEventHandler();
    }

    /**
     * device status change notification.
     */
    public void deviceStatusChanged(int status, String serialNum) {

        LogUtil.info(TAG, "deviceStatusChanged: status:" + status);

        if (status == CpStackConst.STACK_DEVICE_STATUS_CONNECTED) {
            // do nothing
        } else if (status == CpStackConst.STACK_DEVICE_STATUS_DISCONNECTED) {
            CarPlayConnect.getInstance().onSessionClosed();
        }
    }

    /**
     * iap2 session active notification.
     */
    public void deviceIap2SessionActived() {
        LogUtil.info(TAG, "deviceIap2SessionActived");
    }

    /**
     * set input mode notification.
     */
    public void setInputMode(int mode) {
        LogUtil.info(TAG, "setInputMode mode:" + mode);
    }

    /**
     * disable bluetooth notification.
     */
    public void disableBluetooth(byte[] deviceId, int isBtPhoneCalling) {
        LogUtil.info(TAG, "disableBluetooth "
            + "isBtPhoneCalling : " + isBtPhoneCalling);
        mCarPlayManager.disableBluetooth(deviceId);
        if (isBtPhoneCalling == BT_PHONE_IS_CALLING) {
            CarPlayResourceManager.getInstance().disableBluetooth();
        }
    }

    public void clientDisconnect() {
        CarPlayResourceManager.getInstance().releaseCurrentAudio();
        CarPlayResourceManager.getInstance().releaseCurrentMic();
    }

    public void checkNeedExitProcess() {
        LogUtil.info(TAG, "checkNeedExitProcess ");
        CarPlayStack.getInstance().checkNeedExitProcess();
    }

    /**
     * resource request notification.
     */
    public int resourceRequest(int resource, int requestType, int sampleRate, int vocoderSampleRate) {
        if ((resource == CpConst.CarPlayResource.CARPLAY_RESOURCE_SCREEN.ordinal())
            && (requestType == 1)) {
            CarPlayStack.getInstance().respScreenResRequest();
            return 0;
        }

        return CarPlayResourceManager.getInstance().resourceRequest(resource,
            requestType, sampleRate, vocoderSampleRate);
    }

    /**
     * resource change notification.
     */
    public void resourceChanged(int screenEntity, int audioEntity,
            int perScreenEntity, int perAudioEntity) {

        LogUtil.info(TAG, "resourceChanged: screenEntity:" + screenEntity);

        CarPlayResourceManager.getInstance().resourceChanged(screenEntity, audioEntity,
                perScreenEntity, perAudioEntity);
        mScreenCurrentEntity = screenEntity;
    }

    /**
     * app state change notification.
     */
    public void appStateChanged(int phoneEntity,
            int tbtEntity, int speechEntity, int speechMode) {

        LogUtil.info(TAG, "appStateChanged: phoneEntity:" + phoneEntity
            + " tbtEntity:" + tbtEntity + " speechEntity:" + speechEntity + "speechMode" + speechMode);

        CarPlayResourceManager.getInstance().appStateChanged(phoneEntity, tbtEntity, speechEntity, speechMode);
    }

    /**
     * CP support features update.
     */
    public void onSupportFeaturesUpdate(int supportFeatures) {
        LogUtil.info(TAG, "onSupportFeaturesUpdate");
        mCarPlayManager.onSupportFeaturesUpdate(supportFeatures);
    }

    /**
     * CP Client Mac Addr Recv.
     */
    public void onCpClientMacAddrRecv(byte[] clientMac) {
        LogUtil.info(TAG, "onCpClientMacAddrRecv");
        mCarPlayManager.onCpClientMacAddrRecv(clientMac);
    }

    /**
     * native ui launch notification.
     */
    public void nativeUiLaunch() {
        mCarPlayManager.nativeUiLaunch();
    }

    /**
     * duck audio notification.
     */
    public void duckAudio(int durationMsec, int volumedB) {

        LogUtil.info(TAG, "duckAudio: durationMsec:" + durationMsec
            + " volumedB:" + volumedB);

        mCarPlayManager.duckAudio(durationMsec, volumedB);
    }

    /**
     * unduck audio notification.
     */
    public void unduckAudio(int durationMsec) {

        LogUtil.info(TAG, "unduckAudio: durationMsec:" + durationMsec);

        mCarPlayManager.unduckAudio(durationMsec);
    }

    /**
     * general notification.
     */
    public void notification(int notify, int param1, int param2, int param3) {

        LogUtil.info(TAG, "notification: notify:" + notify
            + " param1:" + param1
            + " param2:" + param2
            + " param3:" + param3);

        CarPlayResourceManager.getInstance().notification(notify, param1,
            param2, param3);

        if ((notify == CpStackConst.NOTIFY_SCREEN_STARTED)
            || (notify == CpStackConst.NOTIFY_SCREEN_STOPPED)) {
            stopSurfaceFilledConfirmTimer();
            stopWindowManagerSurfaceFilledConfirmTimer();
        }
        if (notify == CpStackConst.NOTIFY_SCREEN_STOPPED) {
            mCarPlayManager.resetStartActivityTag();
        }
    }

    /**
     * check if carplay surface need release.
     */
    public boolean isScreenNeedRelease() {
        return CarPlayResourceManager.getInstance().isScreenNeedRelease();
    }

    /**
     * Get last resource state when starting carplay session connect.
     *
     * @param resourceType in resource type.
     */
    public CarPlayStartInfo getLastResourceState(CpConst.CarPlayResource resourceType) {
        return CarPlayResourceManager.getInstance().getLastResourceState(resourceType);
    }

    /**
     * Get cur resource state when ending carplay session connect.
     *
     * @param resourceType in resource type.
     */
    public CpConst.ResourceStatus getCurResourceState(CpConst.CarPlayResource resourceType) {
        return CarPlayResourceManager.getInstance().getCurResourceState(resourceType);
    }

    /**
     * Get current Borrow Type.
     *
     * @param resourceType in resource type.
     */
    public int getCurrrentBorrowType(CpConst.CarPlayResource resourceType) {
        return CarPlayResourceManager.getInstance().getCurrrentBorrowType(resourceType);
    }


    /**
     * When bt phone -> carplay phone, play cmd need be sent if audio last mode is carplay.
     *
     */
    public void setPlayReSendFlag() {
        CarPlayResourceManager.getInstance().setPlayReSendFlag();
    }


    // Following is workaround for black screen.

    /**
     * The api be called after session started.
     * CACDF-29732.
     */
    public void sessionStarted() {
        mSurfaceState = CP_SURFACE_STATE_IDLE;
        stopNativeViewConfirmTimer();
        stopWindowManagerNativeViewConfirmTimer();
        stopSurfaceWaitingTimer();
        stopSurfaceDestoryConfirmTimer();
        stopSurfaceFilledConfirmTimer();
        stopWindowManagerSurfaceFilledConfirmTimer();
    }

    /**
     * The api be called after session started.
     * CACDF-29732.
     */
    public void sessionStopped() {
        mSurfaceState = CP_SURFACE_STATE_IDLE;
        stopNativeViewConfirmTimer();
        stopWindowManagerNativeViewConfirmTimer();
        stopSurfaceWaitingTimer();
        stopSurfaceDestoryConfirmTimer();
        stopSurfaceFilledConfirmTimer();
        stopWindowManagerSurfaceFilledConfirmTimer();
    }

    /**
     * The api be called after screen borrow called.
     */
    public void screenBorrowCalled() {
        LogUtil.info(TAG, "screenBorrowCalled surface state = " + mSurfaceState);

        // for backcamera, screen hide before borrow cmd send.
        // native view confirm timer need stop.
        stopNativeViewConfirmTimer();
        stopWindowManagerNativeViewConfirmTimer();
        stopSurfaceWaitingTimer();
        stopSurfaceDestoryConfirmTimer();
        stopSurfaceFilledConfirmTimer();
        stopWindowManagerSurfaceFilledConfirmTimer();
    }

    /**
     * The api be called after request ui called.
     */
    public void requestUiCalled() {
        LogUtil.info(TAG, "requestUiCalled surface state = " + mSurfaceState);
        mSurfaceState = CP_SURFACE_STATE_REQUESTUI_CALLED;
    }

    /**
     * Stack is waiting surface.
     */
    public void startWaitingSurface() {
        LogUtil.info(TAG, "startWaitingSurface surface state = " + mSurfaceState);

        // surface may really destoryed.
        if (mSurfaceState == CP_SURFACE_STATE_DESTORYED) {
            mSurfaceState = CP_SURFACE_STATE_IDLE;
        }

        // if surface not created in 3s.
        // send take cmd to iPhone.
        // the time be stopped by show.
        startSurfaceWaitingTimer();
    }

    /**
     * Stack is starting decoding using the surface.
     */
    public void surfaceStartShowing() {
        LogUtil.info(TAG, "surfaceStartShowing surface state = " + mSurfaceState);
        mSurfaceState = CP_SURFACE_STATE_SHOW_STARTED;
    }

    /**
     * screen hide.
     * which = true, showprojection start screen show.
     * which = false, window manager start screen show.
     */
    public void screenHide() {
        // cp surface is background.

        // if screen entity still in controller after 2s.
        // need sent take cmd to iPhone.

        // the timer be stopped when show.
        stopNativeViewConfirmTimer();
        startNativeViewConfirmTimer();

        // stop surface filled confirm timer after surface hide.
        stopSurfaceFilledConfirmTimer();
    }

    /**
     * screen show.
     */
    public void screenShow() {
        LogUtil.info(TAG, "screenShow surface state = " + mSurfaceState);

        // stop native view cmd.
        stopNativeViewConfirmTimer();
        stopWindowManagerNativeViewConfirmTimer();

        // stop surface waiting timer.
        stopSurfaceWaitingTimer();

        if (mSurfaceState == CP_SURFACE_STATE_REQUESTUI_CALLED) {
            // first show after request ui means start showing.
            surfaceStartShowing();

        } else if (mSurfaceState == CP_SURFACE_STATE_DESTORYED) {
            // new surface show after previous surface destoryed, need release surface.
            LogUtil.info(TAG, "screenShow          --------------------------------:");
            mSurfaceState = CP_SURFACE_STATE_DESTORYED_NEED_CONFIRM;

            // wait final state.
            // after that, the surface may be create and destoryed many times.
            // the timer be stopped by surface destory.
            startSurfaceDestoryConfirmTimer();
        }

        // CACDF-31682.
        // because iPhone may in borrow never or other abnormal state.
        // so request ui may cannot work.
        // in order to avoid black screen keeping,
        // after shown, final screen mode need be checked.
        stopSurfaceFilledConfirmTimer();
        startSurfaceFilledConfirmTimer();

    }

    /**
     * screen show.
     */
    public void surfaceDestoryed() {
        LogUtil.info(TAG, "surfaceDestoryed surface state = " + mSurfaceState);
        // cp surface is destoryed.
        mSurfaceState = CP_SURFACE_STATE_DESTORYED;

        // stop timer.
        stopSurfaceDestoryConfirmTimer();

        // stop surface filled confirm timer after surface destoryed.
        stopSurfaceFilledConfirmTimer();
        stopWindowManagerSurfaceFilledConfirmTimer();
    }

    /**
     * start native view confirm timer.
     */
    public void startNativeViewConfirmTimer() {
        return;
        /*
        synchronized (mNativeViewConfirmTimerLock) {
            LogUtil.info(TAG, "startNativeViewConfirmTimer is started = "
                + mNativeViewConfirmedTimerActivated);

            if (mNativeViewConfirmedTimerActivated) {
                return;
            }

            onNativeViewConfirmTimerHandler();
            mNativeViewConfirmTimer.schedule(mNativeViewConfirmTask, NATIVE_VIEW_CONFIRM_WAIT_TIME);
            mNativeViewConfirmedTimerActivated = true;
        }*/
    }

    /**
     * stop native view confirm timer.
     */
    public void stopNativeViewConfirmTimer() {
        synchronized (mNativeViewConfirmTimerLock) {
            LogUtil.info(TAG, "stopNativeViewConfirmTimer is started = "
                + mNativeViewConfirmedTimerActivated);

            if (!mNativeViewConfirmedTimerActivated) {
                return;
            }
            mNativeViewConfirmedTimerActivated = false;

            mNativeViewConfirmTask.cancel();
        }
    }

    /**
     * If screen entity still keep in controller after hide, send take to iPhone.
     */
    public void onNativeViewConfirmTimerHandler() {
        mNativeViewConfirmTask = new TimerTask() {
            @Override
            public void run() {
                stopNativeViewConfirmTimer();
                LogUtil.info(TAG, "onNativeViewConfirmTimerHandler mScreenCurrentEntity:"
                    + mScreenCurrentEntity);

                if (mScreenCurrentEntity == CP_RESOURCE_ENTITY_CONTROLLER) {
                    LogUtil.info(TAG, "onNativeViewConfirmTimerHandler 111111111111111111");
                    // send screen take to iPhone.
                    // need not release surface.
                    CarPlayResourceManager.getInstance().forceChangeToTakeState(false);
                }
            }
        };
    }

    /**
     * start native view confirm timer.
     */
    public void startWindowManagerNativeViewConfirmTimer() {
        synchronized (mWindowManagerNativeViewConfirmTimerLock) {
            LogUtil.info(TAG, "startWindowManagerNativeViewConfirmTimer is started = "
                + mWindowManagerNativeViewConfirmedTimerActivated);

            if (mWindowManagerNativeViewConfirmedTimerActivated) {
                return;
            }

            onWindowManagerNativeViewConfirmTimerHandler();
            mWindowManagerNativeViewConfirmTimer.schedule(mWindowManagerNativeViewConfirmTask,
                         NATIVE_VIEW_CONFIRM_WAIT_TIME);
            mWindowManagerNativeViewConfirmedTimerActivated = true;
        }
    }

    /**
     * stop native view confirm timer.
     */
    public void stopWindowManagerNativeViewConfirmTimer() {
        synchronized (mWindowManagerNativeViewConfirmTimerLock) {
            LogUtil.info(TAG, "stopWindowManagerNativeViewConfirmTimer is started = "
                + mWindowManagerNativeViewConfirmedTimerActivated);

            if (!mWindowManagerNativeViewConfirmedTimerActivated) {
                return;
            }
            mWindowManagerNativeViewConfirmedTimerActivated = false;

            mWindowManagerNativeViewConfirmTask.cancel();
        }
    }

    /**
     * If screen entity still keep in controller after hide, send take to iPhone.
     */
    public void onWindowManagerNativeViewConfirmTimerHandler() {
        mWindowManagerNativeViewConfirmTask = new TimerTask() {
            @Override
            public void run() {
                stopWindowManagerNativeViewConfirmTimer();
                LogUtil.info(TAG, "onWindowManagerNativeViewConfirmTimerHandler mScreenCurrentEntity:"
                    + mScreenCurrentEntity);

                if (mScreenCurrentEntity == CP_RESOURCE_ENTITY_CONTROLLER) {
                    LogUtil.info(TAG, "onWindowManagerNativeViewConfirmTimerHandler 111111111111111111");
                    // send screen take to iPhone.
                    // need not release surface.
                    CarPlayResourceManager.getInstance().forceChangeToTakeState(false);
                }
            }
        };
    }

    /**
     * start surface waiting timer.
     */
    public void startSurfaceWaitingTimer() {
        return;
        /*
        synchronized (mSurfaceWaitingTimerLock) {
            LogUtil.info(TAG, "startSurfaceWaitingTimer is started = "
                + mSurfaceWaitingTimerActivated);

            if (mSurfaceWaitingTimerActivated) {
                return;
            }

            onSurfaceWaitingTimerHandler();
            mSurfaceWaitingTimer.schedule(mSurfaceWaitingTask, SURFACE_WAITING_WAIT_TIME);
            mSurfaceWaitingTimerActivated = true;
        }*/
    }

    /**
     * stop surface waiting timer.
     */
    public void stopSurfaceWaitingTimer() {
        synchronized (mSurfaceWaitingTimerLock) {
            LogUtil.info(TAG, "stopSurfaceWaitingTimer is started = "
                + mSurfaceWaitingTimerActivated);

            if (!mSurfaceWaitingTimerActivated) {
                return;
            }
            mSurfaceWaitingTimerActivated = false;

            mSurfaceWaitingTask.cancel();
        }
    }

    /**
     * If screen entity still keep in waiting state, need take screen.
     */
    public void onSurfaceWaitingTimerHandler() {
        mSurfaceWaitingTask = new TimerTask() {
            @Override
            public void run() {
                stopSurfaceWaitingTimer();
                LogUtil.info(TAG, "onSurfaceWaitingTimerHandler mScreenCurrentEntity:"
                    + mScreenCurrentEntity);

                // LOG-1016-2021.txt
                if (mScreenCurrentEntity == CP_RESOURCE_ENTITY_WAITING) {
                    LogUtil.info(TAG, "onSurfaceWaitingTimerHandler 222222222222222");
                    // send screen take to iPhone.
                    // need release surface.
                    CarPlayResourceManager.getInstance().forceChangeToTakeState(true);
                }
            }
        };
    }

    /**
     * start destory confirm timer.
     */
    public void startSurfaceDestoryConfirmTimer() {
        return;
        /*
        synchronized (mSurfaceDestoryConfirmTimerLock) {
            LogUtil.info(TAG, "startSurfaceDestoryConfirmTimer is started = "
                + mSurfaceDestoryConfirmTimerActivated);

            if (mSurfaceDestoryConfirmTimerActivated) {
                return;
            }

            onSurfaceDestoryConfirmTimerHandler();
            mSurfaceDestoryConfirmTimer.schedule(mSurfaceDestoryConfirmTask, SURFACE_DESTORY_CONFIRM_WAIT_TIME);
            mSurfaceDestoryConfirmTimerActivated = true;
        }*/
    }

    /**
     * stop surface waiting timer.
     */
    public void stopSurfaceDestoryConfirmTimer() {
        synchronized (mSurfaceDestoryConfirmTimerLock) {
            LogUtil.info(TAG, "stopSurfaceDestoryConfirmTimer is started = "
                + mSurfaceDestoryConfirmTimerActivated);

            if (!mSurfaceDestoryConfirmTimerActivated) {
                return;
            }
            mSurfaceDestoryConfirmTimerActivated = false;

            mSurfaceDestoryConfirmTask.cancel();
        }
    }

    /**
     * If new surface still not used after some time, the new surface need released.
     */
    public void onSurfaceDestoryConfirmTimerHandler() {
        mSurfaceDestoryConfirmTask = new TimerTask() {
            @Override
            public void run() {
                stopSurfaceDestoryConfirmTimer();
                LogUtil.info(TAG, "onSurfaceDestoryConfirmTimerHandler mSurfaceState:"
                    + mSurfaceState);

                if (mSurfaceState == CP_SURFACE_STATE_DESTORYED_NEED_CONFIRM) {
                    LogUtil.info(TAG, "onSurfaceDestoryConfirmTimerHandler 3333333333333333");
                    // send screen take to iPhone.
                    // need release surface.
                    CarPlayResourceManager.getInstance().forceChangeToTakeState(true);
                }
            }
        };
    }

    /**
     * start surface filled confirm timer.
     */
    public void startSurfaceFilledConfirmTimer() {
        // return;
        synchronized (mSurfaceFilledConfirmTimerLock) {
            LogUtil.info(TAG, "startSurfaceFilledConfirmTimer is started = "
                + mSurfaceFilledConfirmTimerActivated
                + " mScreenCurrentEntity = "
                + mScreenCurrentEntity);

            /**
             * CACDF-64607.
             * The showprojection showing is later than WiddowMgr surface.
             * If surface already filled in WindowMgr suface, the confirm timer is not needed.
             */
            if (mSurfaceFilledConfirmTimerActivated
                || (mScreenCurrentEntity == CP_RESOURCE_ENTITY_CONTROLLER)) {
                return;
            }

            onSurfaceFilledConfirmTimerHandler();
            mSurfaceFilledConfirmTimer.schedule(mSurfaceFilledConfirmTask, SURFACE_FILLED_CONFIRM_WAIT_TIME);
            mSurfaceFilledConfirmTimerActivated = true;
        }
    }

    /**
     * CACDF-64607, the handler be triggerred incorrcet in start/stop siri quickly.
     * Reason is timeout after siri stopped.
     * Solution, stop the timer when siri starting stopping.
     * Siri action during screen mode is Controller.
     */
    public void siriLaunch(int siriAction) {
        LogUtil.info(TAG, "siriLaunch screen entity:" + mScreenCurrentEntity);
        if ((siriAction == CarPlay.SIRI_BTNDOWN)
            && ((mScreenCurrentEntity == CP_RESOURCE_ENTITY_CONTROLLER)
            || (mScreenCurrentEntity == CP_RESOURCE_ENTITY_WAITING))) {
            stopSurfaceFilledConfirmTimer();
        }
    }

    /**
     * stop surface filled confirm timer.
     */
    public void stopSurfaceFilledConfirmTimer() {
        synchronized (mSurfaceFilledConfirmTimerLock) {
            LogUtil.info(TAG, "stopSurfaceFilledConfirmTimer is started = "
                + mSurfaceFilledConfirmTimerActivated);

            if (!mSurfaceFilledConfirmTimerActivated) {
                return;
            }
            mSurfaceFilledConfirmTimerActivated = false;

            mSurfaceFilledConfirmTask.cancel();
        }
    }

    /**
     * If surface not filled after some time, the surface need released.
     */
    public void onSurfaceFilledConfirmTimerHandler() {
        mSurfaceFilledConfirmTask = new TimerTask() {
            @Override
            public void run() {
                stopSurfaceFilledConfirmTimer();
                LogUtil.info(TAG, "onSurfaceFilledConfirmTimerHandler mScreenCurrentEntity:"
                    + mScreenCurrentEntity);

                // Adding the waiting state for WindowManager Soution.
                // the timer may triggerred by show activity shown.
                // After received iPhone screen request, but WinMgrSurface not coming.

                // CACDF-64607, the handler be triggerred incorrcet in start/stop siri quickly.
                // Reason is timeout after siri stopped.
                // Solution, stop the timer when siri starting stopping.
                // Siri action during screen mode is Controller.
                if ((mScreenCurrentEntity == CP_RESOURCE_ENTITY_ACCESSORY)
                    || (mScreenCurrentEntity == CP_RESOURCE_ENTITY_WAITING)) {
                    LogUtil.info(TAG, "onSurfaceFilledConfirmTimerHandler 55555555555555");
                    // send screen take to iPhone.
                    // need release surface.
                    //CarPlayResourceManager.getInstance().forceChangeToTakeState(true);
                    ResourceManager.getInstance().startCarPlayHomeActivity();
                }
            }
        };
    }

    /**
     * start window manager surface filled confirm timer.
     */
    public void startWindowManagerSurfaceFilledConfirmTimer() {
        synchronized (mWindowManagerSurfaceFilledConfirmTimerLock) {
            LogUtil.info(TAG, "startWindowManagerSurfaceFilledConfirmTimer is started = "
                + mWindowManagerSurfaceFilledConfirmTimerActivated);

            if (mWindowManagerSurfaceFilledConfirmTimerActivated) {
                return;
            }

            onWindowManagerSurfaceFilledConfirmTimerHandler();
            mWindowManagerSurfaceFilledConfirmTimer.schedule(mWindowManagerSurfaceFilledConfirmTask,
                     SURFACE_FILLED_CONFIRM_WAIT_TIME);
            mWindowManagerSurfaceFilledConfirmTimerActivated = true;
        }
    }

    /**
     * stop surface filled confirm timer.
     */
    public void stopWindowManagerSurfaceFilledConfirmTimer() {
        synchronized (mWindowManagerSurfaceFilledConfirmTimerLock) {
            LogUtil.info(TAG, "stopWindowManagerSurfaceFilledConfirmTimer is started = "
                + mWindowManagerSurfaceFilledConfirmTimerActivated);

            if (!mWindowManagerSurfaceFilledConfirmTimerActivated) {
                return;
            }
            mWindowManagerSurfaceFilledConfirmTimerActivated = false;

            mWindowManagerSurfaceFilledConfirmTask.cancel();
        }
    }

    /**
     * If surface not filled after some time, the surface need released.
     */
    public void onWindowManagerSurfaceFilledConfirmTimerHandler() {
        mWindowManagerSurfaceFilledConfirmTask = new TimerTask() {
            @Override
            public void run() {
                stopWindowManagerSurfaceFilledConfirmTimer();
                LogUtil.info(TAG, "onWindowManagerSurfaceFilledConfirmTimerHandler mScreenCurrentEntity:"
                    + mScreenCurrentEntity);

                // Adding the waiting state for WindowManager Soution.
                // the timer may triggerred by show activity shown.
                // After received iPhone screen request, but WinMgrSurface not coming.
                if ((mScreenCurrentEntity == CP_RESOURCE_ENTITY_ACCESSORY)
                    || (mScreenCurrentEntity == CP_RESOURCE_ENTITY_WAITING)) {
                    LogUtil.info(TAG, "onWindowManagerSurfaceFilledConfirmTimerHandler 55555555555555");
                    // send screen take to iPhone.
                    // need release surface.
                    CarPlayResourceManager.getInstance().forceChangeToTakeState(true);
                }
            }
        };
    }

    private void createStackEventHandler() {
        mHandlerThread = new HandlerThread(TAG);
        mHandlerThread.start();
        mStackEventHandler = new StackEventHandler(this, mHandlerThread.getLooper());
    }

    public StackEventHandler getStackEventHandler() {
        return mStackEventHandler;
    }

    /**
     * Helper class to handle the forwarding of stack events to the appropriate.
     * listeners
     */
    public class StackEventHandler extends Handler {
        private CarPlayStackEventHandler mCarPlayStackEventHandler;

        public StackEventHandler(CarPlayStackEventHandler cn, Looper looper) {
            super(looper);
            mCarPlayStackEventHandler = cn;
        }

        @Override
        public void handleMessage(Message msg) {
            if (mCarPlayStackEventHandler == null) {
                return;
            }

            switch (msg.what) {
                case CpStackConst.STACK_EVENT_DEVICE_STATUS_CHANGED: {
                    byte[] data = (byte[]) msg.obj;
                    mCarPlayStackEventHandler.deviceStatusChanged(msg.arg1,
                        null);
                    break;
                }
                case CpStackConst.STACK_EVENT_SET_INPUT_MODE: {
                    mCarPlayStackEventHandler.setInputMode(msg.arg1);
                    break;
                }
                case CpStackConst.STACK_EVENT_DISABLE_BLUETOOTH: {
                    int isBtPhoneCalling = msg.arg1;
                    byte[] deviceId = (byte[]) msg.obj;
                    mCarPlayStackEventHandler.disableBluetooth(deviceId, isBtPhoneCalling);
                    break;
                }
                case CpStackConst.STACK_EVENT_RESOURCE_REQUESTED: {
                    mCarPlayStackEventHandler.resourceRequest(msg.arg1, msg.arg2, 0, 0);
                    break;
                }
                case CpStackConst.STACK_EVENT_RESOURCE_CHANGED: {
                    int[] data = (int[])msg.obj;
                    mCarPlayStackEventHandler.resourceChanged(
                            data[CpConst.MSG_SCREEN_ENTITY_FOOT],
                            data[CpConst.MSG_AUDIO_ENTITY_FOOT],
                            data[CpConst.MSG_PERSCREEN_ENTITY_FOOT],
                            data[CpConst.MSG_PERAUDIO_ENTITY_FOOT]
                    );
                    break;
                }
                case CpStackConst.STACK_EVENT_NATIVE_UI_LAUNCH: {
                    mCarPlayStackEventHandler.nativeUiLaunch();
                    break;
                }
                case CpStackConst.STACK_EVENT_DUCK_AUDIO: {
                    mCarPlayStackEventHandler.duckAudio(msg.arg1, msg.arg2);
                    break;
                }
                case CpStackConst.STACK_EVENT_UNDUCK_AUDIO: {
                    mCarPlayStackEventHandler.unduckAudio(msg.arg1);
                    break;
                }
                case CpStackConst.STACK_EVENT_NOTIFICATION: {
                    int[] data = (int[]) msg.obj;
                    mCarPlayStackEventHandler.notification(msg.arg1,
                        data[0], data[1], data[2]);
                    break;
                }
                case CpStackConst.STACK_EVENT_RESOURCE_REQUESTED_VERSION2: {
                    int [] data = (int[]) msg.obj;
                    mCarPlayStackEventHandler.resourceRequest(msg.arg1,
                        data[0], data[1], data[2]);
                    break;
                }
                case CpStackConst.STACK_EVENT_CHECK_EXIT_PROCESS: {
                    mCarPlayStackEventHandler.checkNeedExitProcess();
                    break;
                }
                default:
                    LogUtil.error(TAG, "handleMessage() Unknown event type: " + msg.what);
                    break;
            }
        }
    }
}
