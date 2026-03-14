/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CarPlayUsbConnect.java
/// @brief    CarPlayUsbConnect.
/// @details  CarPlayUsbConnect.
/// @version 1.0
/// @author  chaoyankai
/// @date    2018-06-13
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-13               chaoyankai         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp.connect;


import android.os.Message;
import android.os.Looper;
import android.os.HandlerThread;
import android.os.SystemProperties;

import com.android.internal.util.State;
import com.android.internal.util.IState;
import com.android.internal.util.StateMachine;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.IpodIapConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CarPlayStack;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.CarPlayManager;
import com.mitsubishielectric.ahu.android.carplay.CarPlayClient;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CarPlayStackCmdHandler;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.resourcemanager.CarPlayLastUserMode;
import com.mitsubishielectric.ahu.appservice.smartprojection.ipod.IapController;

import java.util.Timer;
import java.util.TimerTask;


/*
 *CarPlayUsbConnect states.
 *
 *
 *                       ------------------
 *                          IdleState
 *                       ------------------
 *                               |
 *             -> Connect Start  |
 *                               |
 *                               |
 *                       ------------------
 *                        IapAuthingState
 *                       ------------------
 *                             /  \
 *                            /    \
 *       -> IapAuth Success  /      \   <- Receive Fail or Timeout
 *                          /        \
 *     ----------------------      --------------------------------------
 *     SessionConnectingState                   IapAuthFailState
 *     ----------------------      --------------------------------------
 *                    |     \                                     |
 *                    |      \                                    |
 * -> Session Success |       \ <- Receive Fail or Timeout        |
 *                    |        \                                  |
 *                    |         \                                 |
 *     -----------------------   ---------------------------      |
 *     SessionEstablishedState   SessionEstablishFailedState      |
 *     -----------------------   ---------------------------      |
 *                    |                |                          |
 *                    |                |                          |
 *   -> Disonnect     |                |  <-  Disconnect  ->      |
 *                    |                |                          |
 *                    |                |                          |
 *     -----------------------         |                          |
 *              Disconnect             |                          |
 *     -----------------------         |                          |
 *                    |                |                          |
 *                    |                |                          |
 *                    |                |                          |
 *                    |                |                          |
 *                    |                |                          |
 *                  ------------------------------------------------
 *                                    IdleState
 *                  ------------------------------------------------
 */

public class CarPlayUsbConnect {
    private static final String TAG = "CarPlayUsbConnect";

    private ConnectStateMachine mStateMachine;
    private CarPlayManager mManager;
    private CarPlayIapSessionManager mIapSessionManager;
    private DeviceMirrorDevice mLinkDevice;
    private IapController mIapController;
    private CarPlayClient mCarPlayClient;

    private static final int CARLAY_STACK_WAIT_TIME = 1000;

    private static final int CHECK_IDLE_STATE_MAX_CNT = 25;
    private static final int CHECK_IDLE_STATE_WAIT_TIME = 200;

    private static final int SESSION_STOP_WAIT_TIME = 2000;

    private boolean mIsCurAttached = false;

    private boolean mIsDeactivatingNotified = false;

    private Timer mSessionStopWaitTimer = new Timer();
    private TimerTask mSessionStopWaitTask;
    private boolean mSessionStopWaitTimerActivated = false;

    // CACDF-35463 block iap access before iap inited ok.
    private boolean mIsUsbIapSessionAvailable = false;

    /**
     * The delay time to send message.
     */
    private static final long CARPLAY_MESSAGE_DELAY = 100;

    boolean mUsbxUped = false;

    /**
     * Construct this is construct function of the class.
     *
     * @param manager is callback handler from manager module
     */
    public CarPlayUsbConnect(CarPlayManager manager, CarPlayIapSessionManager iapSessionManager) {
        mManager = manager;
        mIapSessionManager = iapSessionManager;

        HandlerThread connectThread = new HandlerThread("CarPlayUsbConnect");
        connectThread.start();
        mStateMachine = new ConnectStateMachine(TAG, connectThread.getLooper());
        mStateMachine.start();
        mLinkDevice = null;
    }

    /**
    * setUsbInitHandle.
    */
    public void setUsbInitHandle(int usbSessionHandle) {
        LogUtil.info(TAG, "startIapInit usbSessionHandle = " + usbSessionHandle);
        if (mLinkDevice != null) {
            mLinkDevice.setDeviceHandle(usbSessionHandle);
        }
    }

    private class ConnectStateMachine extends StateMachine {

        ConnectStateMachine(String name, Looper looper) {
            super(name, looper);

            addState(mIdleState);
            addState(mIapAuthingState);
            addState(mIapAuthFailedState);
            addState(mSessionConnectingState);
            addState(mSessionEstablishedState);
            addState(mSessionStoppingState);

            setInitialState(mIdleState);
        }

        /**
         * Idle state.
         * No device insert in this state.
         */
        private IdleState                   mIdleState = new IdleState();

        /**
         * Iap2 authing state.
         * iap2Setup of LinkController will be called in this state.
         */
        private IapAuthingState             mIapAuthingState = new IapAuthingState();

        /**
         * Iap2 auth failed state.
         * Iap2 auth failed event received or timeout.
         * CarPlay connect failed event should be notified to LinkController.
         */
        private IapAuthFailedState          mIapAuthFailedState = new IapAuthFailedState();

        /**
         * Session connecting state, iap2 is authed before this state.
         * carplayStart of Stack will be called in this state.
         */
        private SessionConnectingState      mSessionConnectingState = new SessionConnectingState();

        /**
         * Session established success.
         * CarPlay connect success event should be notified to linkController
         * and other inner modules.
         * Iap2Manager module will start to location data transfer when receive the event.
         */
        private SessionEstablishedState     mSessionEstablishedState
            = new SessionEstablishedState();

        /**
         * Session Stopping state.
         * Before return to Idle, we need wait onSessionStopped event from  stack.
         */
        private SessionStoppingState        mSessionStoppingState
            = new SessionStoppingState();

        private CarPlayStack mStack = CarPlayStack.getInstance();

        private boolean mScreenNeedShow = false;

        private boolean mIsInIdleState = false;

        private IState mCurState = mIdleState;

        class IdleState extends State {
            @Override
            public void enter() {
                mCurState = mIdleState;

                // the flag life cycle:
                // need clear when session stopped.
                mIsUsbIapSessionAvailable = false;
                if (mManager != null) {
                    mManager.syncConnectionIdleStatus(
                        DeviceMirrorConst.DeviceMirrorType
                        .DEVICE_MIRROR_TYPE_WIRE.ordinal(), mLinkDevice);
                }

                LogUtil.info(TAG, "IdleState enter");
                mIsInIdleState = true;
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case CarPlayConnect.CONNECT: {
                        transitionTo(mIapAuthingState);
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

        class IapAuthingState extends State {
            @Override
            public void enter() {
                mCurState = mIapAuthingState;
                LogUtil.info(TAG, "IapAuthingState enter");

                // set SystemProperties connect mode.
                SystemProperties.set(CarPlayConnect.DEBUG_DMM_CONNECT_MODE,
                    CarPlayConnect.DMM_CONNECT_MODE_WIREDCP);

                removeMessages(CarPlayConnect.ROLE_SWITCH_FAILED);

                mUsbxUped = false;
                mIapSessionManager.startIapInit(mLinkDevice, CarPlayConnect.IAP_SESSION_TYPE_USB,
                    false);

                if (hasMessages(CarPlayConnect.ROLE_SWITCH_FAILED)) {
                    LogUtil.info(TAG, "IapAuthingState has ROLE_SWITCH_FAILED");

                    // CACDF-32671 iap deinit before return to idle.
                    mIapSessionManager.startIapDeinit(mLinkDevice,
                        CarPlayConnect.IAP_SESSION_TYPE_USB, null);

                    transitionTo(mIdleState);
                } else {
                    LogUtil.info(TAG, "IapAuthingState has no ROLE_SWITCH_FAILED");
                    //mIapSessionManager.upCarPlayNetInf(mManager.isWiFiConnected());
                }
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case CarPlayConnect.CLIENT_CONNECTED:
                    case CarPlayConnect.IAP2_AUTH_SUCCESS: {
                        if (mLinkDevice != null) {
                            LogUtil.info(TAG, "iap over usb of device handle: "
                                + mLinkDevice.getDeviceHandle());
                        }
                        transitionTo(mSessionConnectingState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnect.IAP2_AUTH_FAILED: {
                        transitionTo(mIapAuthFailedState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnect.ROLE_SWITCH_FAILED: {
                        LogUtil.info(TAG, "ROLE_SWITCH_FAILED");
                        // Common module will handle the failed.
                        // notifyCarPlaySessionConnectRoleSwitchFailed();

                        // CACDF-32671 iap deinit before return to idle.
                        mIapSessionManager.startIapDeinit(mLinkDevice,
                            CarPlayConnect.IAP_SESSION_TYPE_USB, null);

                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnect.DEVICE_DEATTACH: {

                        // CACDF-28955.
                        mStack.iphoneDeattach();

                        notifyCarPlaySessionConnectFailed();
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnect.DISCONNECT: {

                        mStack.iphoneDeattach();

                        notifyCarPlaySessionConnectFailed();
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    // CACDF-104359, fix received onsession start before iap over usb completed
                    case CarPlayConnect.SESSION_ESTABLISH_SUCCESS: {
                        LogUtil.info(TAG, "IapAuthingState  Delay to handle message ");
                        Boolean screenNeedShow = (boolean)message.obj;
                        sendMessageDelayed(CarPlayConnect.SESSION_ESTABLISH_SUCCESS,
                            screenNeedShow, CARPLAY_MESSAGE_DELAY);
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

        class IapAuthFailedState extends State {
            @Override
            public void enter() {
                mCurState = mIapAuthFailedState;
                LogUtil.info(TAG, "IapAuthFailedState enter");

                notifyCarPlaySessionConnectFailed();
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case CarPlayConnect.DISCONNECT: {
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

        class SessionConnectingState extends State {
            @Override
            public void enter() {
                mCurState = mSessionConnectingState;
                LogUtil.info(TAG, "SessionConnectingState enter");

                mStack.startCarPlayService();
                // CACAQ-15498, check and set CarPlay device Handle to Ipod
                // if last Source is CarPlay.
                mManager.checkAndSendDeviceHandleToIpod();

                // mIapSessionManager.startIapInit(mLinkDevice,
                // CarPlayConnect.IAP_SESSION_TYPE_USB);
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case CarPlayConnect.SESSION_ESTABLISH_SUCCESS: {
                        mScreenNeedShow = (boolean)message.obj;
                        transitionTo(mSessionEstablishedState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnect.DEVICE_DEATTACH:
                    case CarPlayConnect.ROLE_SWITCH_FAILED:
                    case CarPlayConnect.SESSION_ESTABLISH_FAILED: {

                        // CACDF-28955.
                        mStack.iphoneDeattach();

                        notifyCarPlaySessionConnectFailed();
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnect.DISCONNECT: {
                        // if wired cp connection timeout, LinkController will call disconnect.

                        // CACDF-65134.
                        // For iPhone donot connect to 7000 port after CarPlay Control Connect issue.
                        // Stack has a 20s timer, it will block start() api.
                        // Need call stop() to stack to suspend it after DMM 15s timeout.
                        mStack.iphoneDeattach();

                        // CACDF-78820.
                        // If iPhone has no response during wired cp connection, 15s timeout will occur.
                        // Common will call disconnect, deinit iap over usb and notify fail to Common.
                        // usb vbus reset will execute.
                        notifyCarPlaySessionConnectFailed();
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

        class SessionEstablishedState extends State {
            @Override
            public void enter() {
                mCurState = mSessionEstablishedState;
                LogUtil.info(TAG, "SessionEstablishedState enter mScreenNeedShow is " + mScreenNeedShow);

                notifyCarPlaySessionConnected(mScreenNeedShow);
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case CarPlayConnect.DISCONNECT: {
                        // the case is for cp session destoryed normal(iPhone deattached).

                        // CACDF-28039.
                        // notify session destoryed event to Inner module.
                        mManager.onSessionDestoryedInner(mLinkDevice);

                        mStack.carPlayStop();

                        transitionTo(mSessionStoppingState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnect.SESSION_ABORT:
                    case CarPlayConnect.SESSION_CLOSED: {
                        // the case is for cp session destoryed abnormal.
                        mManager.onSessionDestoryedInner(mLinkDevice);

                        mIapSessionManager.startIapDeinit(mLinkDevice,
                            CarPlayConnect.IAP_SESSION_TYPE_USB, null);

                        notifyCarPlaySessionDisconnected();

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

            @Override
            public void exit() {
            }
        }

        // CACDF-31673.
        class SessionStoppingState extends State {
            @Override
            public void enter() {
                mCurState = mSessionStoppingState;
                LogUtil.info(TAG, "SessionStoppingState enter");
                startSessionStopWaitTimer();

                mIapSessionManager.startIapDeinit(mLinkDevice,
                    CarPlayConnect.IAP_SESSION_TYPE_USB, null);
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case CarPlayConnect.SESSION_CLOSED: {
                        stopSessionStopWaitTimer();

                        notifyCarPlaySessionDisconnected();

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

        /**
         * start confirm timer.
         */
        public void startSessionStopWaitTimer() {
            LogUtil.info(TAG, "startSessionStopWaitTimer");

            onSessionStopWaitTimerHandler();
            mSessionStopWaitTimer.schedule(mSessionStopWaitTask, SESSION_STOP_WAIT_TIME);
            mSessionStopWaitTimerActivated = true;
        }

        /**
         * stop confirm timer.
         */
        public void stopSessionStopWaitTimer() {
            LogUtil.info(TAG, "stopSessionStopWaitTimer is started = "
                + mSessionStopWaitTimerActivated);

            if (!mSessionStopWaitTimerActivated) {
                return;
            }
            mSessionStopWaitTimerActivated = false;

            mSessionStopWaitTask.cancel();
        }

        /**
         * onSessionStopWaitTimerHandler.
         */
        public void onSessionStopWaitTimerHandler() {
            mSessionStopWaitTask = new TimerTask() {
                @Override
                public void run() {
                    stopSessionStopWaitTimer();
                    LogUtil.info(TAG, "onSessionStopWaitTimerHandler curState:"
                        + mStateMachine.getCurState().getName());

                    mStateMachine.sendMessage(CarPlayConnect.SESSION_CLOSED);
                }
            };
        }

        public void carPlayStop() {
            mStack.carPlayStop();
        }

        public boolean checkIsInIdleState() {
            return mIsInIdleState;
        }

        public boolean clearIsInIdleState() {
            return mIsInIdleState = false;
        }

        public IState getCurState() {
            return mCurState;
        }

        /**
         * This method is used to notify session connect failed for role switch failed.
         */
        public void notifyCarPlaySessionConnectRoleSwitchFailed() {
            try {
                mManager.onSessionEstablishFailed(mLinkDevice);
            } catch (Exception ex) {
                LogUtil.info(TAG, "notifyCarPlaySessionConnectRoleSwitchFailed Exception");
            }
        }

        /**
         * This method is used to notify session connect failed.
         */
        public void notifyCarPlaySessionConnectFailed() {
            mIapSessionManager.startIapDeinit(mLinkDevice,
                    CarPlayConnect.IAP_SESSION_TYPE_USB, null);
            try {
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        mManager.onSessionEstablishFailed(mLinkDevice);
                    }
                }).start();
            } catch (Exception ex) {
                LogUtil.info(TAG, "notifyCarPlaySessionConnectFailed Exception");
            }
        }

        /**
         * This method is used to notify session connect failed.
         */
        public void notifyCarPlaySessionConnectFailed(DeviceMirrorConst
            .LinkErrorCode errorCode) {
            final DeviceMirrorConst.LinkErrorCode mErrorCode = errorCode;
            try {
                mIapSessionManager.startIapDeinit(mLinkDevice,
                    CarPlayConnect.IAP_SESSION_TYPE_USB, null);
                mManager.onSessionEstablishFailed(mLinkDevice, mErrorCode);
                iap2AuthFailToIdle(mLinkDevice);
            } catch (Exception ex) {
                LogUtil.info(TAG, "notifyCarPlaySessionConnectFailed Exception");
            }
        }

        /**
         * This method is used to notify session connected.
         */
        public void notifyCarPlaySessionConnected(boolean needShow) {
            LogUtil.info(TAG, "notifyCarPlaySessionConnected needShow is " + needShow);
            // CACDF-35466, launch cp show activity early for wired cp.
            if (needShow) {
                mManager.requestVideoFocus(true);
            }

            // notify to inner module(ScreenResourceManager/AudioResourceManager).
            // session established.
            mManager.onSessionEstablishedInner(mLinkDevice);

            // notify to external modules
            mManager.onSessionEstablished(mLinkDevice);

            mManager.getInnerEventHandler().onSessionEstablished(mLinkDevice);
        }

        /**
         * This method is used to notify session disconnected.
         */
        public void notifyCarPlaySessionDisconnected() {
            mManager.getInnerEventHandler().onSessionDestoryed(mLinkDevice);
        }
    }

    /**
     * This method is used to indicate the usb connection is running.
     */
    public boolean isActived() {
        if (mStateMachine.getCurState() != mStateMachine.mIdleState) {
            return true;
        }
        return false;
    }

    /**
     * Received notification of iap_deinit block.
     */
    public void notifyIapDeinitBlock() {
        LogUtil.info(TAG, "notifyIapDeinitBlock currentState is "
            + mStateMachine.getCurState().getName());
        // CACDF-95064 dmm didn't do usb role switch to host and vbus reset
        // because the iap deinit block.before DMM only do the workround
        // during wired carplay ending, Now modify the precondition to
        // all wired cp connection stages.
        mManager.onVehicleReqResetUsb(mLinkDevice,
            DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY);
    }

    /**
     * Function isConnected is check carplay is connected or not.
     * @return [description]
     */
    public boolean isConnected() {
        // LogUtil.info(TAG, "isConnected, currentState=" + mStateMachine.getCurState().getName());

        if (mStateMachine.getCurState() == mStateMachine.mSessionEstablishedState) {
            return true;
        }

        return false;
    }


    /**
     * Connect linkController call this api to start connection.
     *
     * @param device is link device
     */
    public int connect(DeviceMirrorDevice device) {
        LogUtil.info(TAG, "connect, currentState=" + mStateMachine.getCurState().getName());

        // the additional disconnect() is used to recovery when Common's timeout cannot work.
        if ((mStateMachine.getCurState() != mStateMachine.mIdleState)
            && (mLinkDevice != null)) {
            LogUtil.info(TAG, "pending connection need be disconnected");
            disconnect(mLinkDevice);
        }

        return connectInner(device);
    }

    /**
     * Connect linkController call this api to start inner connection.
     *
     * @param device is link device
     */
    public int connectInner(DeviceMirrorDevice device) {

        LogUtil.info(TAG, "connectInner, currentState=" + mStateMachine.getCurState().getName());

        if (mStateMachine.getCurState() != mStateMachine.mIdleState) {
            return -1;
        }

        mIsDeactivatingNotified = false;
        mIsCurAttached = true;
        mIsUsbIapSessionAvailable = false;

        mLinkDevice = device;

        // CACDF-35419 incorretly set audio last user mode for first connect cp.
        // The first connect cp state need be recorded for audio process.
        CarPlayLastUserMode.getInstance().carPlayConnectStarting(mLinkDevice);

        mStateMachine.sendMessage(CarPlayConnect.CONNECT);
        return 0;
    }

    /**
     * CACDF-35463 block iap access before iap inited ok.
     * This used to check if usb iap session inited ok.
     */
    public boolean checkIsUsbIapSessionAvailable() {
        if (mStateMachine.getCurState() != mStateMachine.mSessionEstablishedState) {
            LogUtil.info(TAG, "checkIsUsbIapSessionAvailable cp not connected");
            return false;
        }

        return mIsUsbIapSessionAvailable;
    }

    /**
     * CACDF-35463 block iap access before iap inited ok.
     * This notify from IapService indicating iap session inited ok.
     *
     * @param transportMode 0:usb, 1:bt, 2:wifi.
     */
    public void notifyIapInitStatus(int transportMode) {
        LogUtil.info(TAG, "notifyIapInitStatus transportMode =" + transportMode);

        // notify timing: avoid same device effect.
        if (mStateMachine.getCurState() == mStateMachine.mIdleState) {
            LogUtil.info(TAG, "notifyIapInitStatus ignore incorrect timing notify");
            return;
        }

        if (transportMode == IpodIapConst.TransportMode.TRANSPORT_MODE_USB_CP) {
            mIsUsbIapSessionAvailable = true;
        }
    }

    /**
     * [iap2AuthFailToIdle].
     * @param  device [linkdevice]
     * @return        [description]
     */
    public int iap2AuthFailToIdle(DeviceMirrorDevice device) {
        LogUtil.info(TAG, "iap2AuthFailToIdle, currentState="
            + mStateMachine.getCurState().getName());

        if (mStateMachine.getCurState() == mStateMachine.mIdleState) {
            return -1;
        }
        mStateMachine.sendMessage(CarPlayConnect.DISCONNECT);
        return 0;
    }

    /**
     * Disconnect linkController call this api to when detecting device disconnect.
     *
     * @param device is link device
     */
    public int disconnect(DeviceMirrorDevice device) {
        LogUtil.info(TAG, "disconnect, currentState=" + mStateMachine.getCurState().getName());

        if (mStateMachine.getCurState() == mStateMachine.mIdleState) {
            return -1;
        }

        // CACDF-52207.
        // The wired cp connection is starting ending,
        // after the timing, and before next iap over usb completed,
        // DMM will not start session establishment(calling start() to stack) even received,
        // onClientUpdated.
        CarPlayStack.getInstance().serviceConnectionStopped();

        // CACDF-74273, add release WindowManager surface timing.
        // If connection timeout immediately after session established, surface may keep showing.
        mManager.hideWinMgrSurface();

        // CACDF-31100.
        // Need notify DEACTIVATING before starting disconnect.
        if (mStateMachine.getCurState() == mStateMachine.mSessionEstablishedState) {
            // only notify DEACTIVING when current state is cp connected.
            mManager.onCarPlayDeviceStatusChanged(device,
                DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATING,
                DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);
        }
        mIsDeactivatingNotified = true;

        mStateMachine.clearIsInIdleState();

        mLinkDevice = device;
        mStateMachine.sendMessage(CarPlayConnect.DISCONNECT);

        int checkCnt = 0;
        while (!mStateMachine.checkIsInIdleState()
            && (checkCnt++ < CHECK_IDLE_STATE_MAX_CNT)) {
            LogUtil.info(TAG, "disconnect process is not completed.");
            try {
                Thread.currentThread().sleep(CHECK_IDLE_STATE_WAIT_TIME);
            } catch (Exception ex) {
                LogUtil.info(TAG, "sleep Exception");
            }
        }

        LogUtil.info(TAG, "disconnect process is completed.");
        return 0;
    }

    /**
     * get Linked Device.
     * @return [description]
     */
    public DeviceMirrorDevice getLinkDevice() {
        if (mLinkDevice != null) {
            LogUtil.info(TAG, "getLinkDevice");
            return mLinkDevice;
        } else {
            return null;
        }
    }

    /**
     * iap2AuthResult this api called by linkController via PhoneManager.
     *
     * @param resultCode indicates iap2 auth result
     */
    public void iap2AuthResult(int resultCode) {
        LogUtil.info(TAG, "iap2AuthResult resultCode=" + resultCode);

        if (IpodIapConst.IapInitStatus.IAP_INIT_OK == resultCode) {
            mStateMachine.sendMessage(CarPlayConnect.IAP2_AUTH_SUCCESS);
        } else {
            mStateMachine.sendMessage(CarPlayConnect.IAP2_AUTH_FAILED);
        }
    }

    /**
     * iPhone device supported CarPlay Attach.
     * CarPlay module may need process this deattach event.
     *
     * @param linkDevice device deattached
     */
    public void onAppleDeviceDeAttach(DeviceMirrorDevice linkDevice) {
        LogUtil.info(TAG, "onAppleDeviceDeAttach, currentState="
            + mStateMachine.getCurState().getName());

        if ((linkDevice != null)
            && (mLinkDevice != null)
            && (linkDevice.getDeviceId() == mLinkDevice.getDeviceId())) {
            LogUtil.info(TAG, "The connecting iPhone deattached");

            mIsCurAttached = false;

            mStateMachine.sendMessage(CarPlayConnect.DEVICE_DEATTACH);
        }
    }

    /**
     * for wired carplay, bt connection updated.
     */
    public void btConnectionUpdated() {
        mStateMachine.sendMessage(CarPlayConnect.IAP2_BT_CONNECTION_UPDATED);
    }

    /**
     * Callback when the roleSwitch failed.
     *
     * @param linkDevice link device
     */
    public void onRoleSwitchFailed(DeviceMirrorDevice linkDevice) {
        LogUtil.info(TAG, "onRoleSwitchFailed, currentState="
            + mStateMachine.getCurState().getName());

        mStateMachine.sendMessage(CarPlayConnect.ROLE_SWITCH_FAILED);
    }

    /**
     * onSessionEstablished CarPlayNativeCallback will call this event.
     */
    public void onSessionEstablished(boolean needShow) {
        LogUtil.info(TAG, "onSessionEstablished needShow " + needShow
            + " mIsCurAttached = " + mIsCurAttached);

        // CACDF-26233.
        // Before session established, the Apple may already deattached.
        if (!mIsCurAttached) {
            mStateMachine.carPlayStop();
            mStateMachine.sendMessage(CarPlayConnect.SESSION_ESTABLISH_FAILED);
            return;
        }

        mStateMachine.sendMessage(CarPlayConnect.SESSION_ESTABLISH_SUCCESS, needShow);
        //before receive the notification of callstate we need to call StartCallStateUpdates.
        mIapController = IapController.getInstance();
        mIapController.iap_startTelephony(mLinkDevice.getDeviceHandle());
    }

    /**
     * onSessionEstablishFailed CarPlayNativeCallback will call this event.
     */
    public void onSessionEstablishFailed() {
        LogUtil.info(TAG, "onSessionEstablishFailed");

        mStateMachine.sendMessage(CarPlayConnect.SESSION_ESTABLISH_FAILED);
    }

    /**
     * onSessionEstablishFailed CarPlayNativeCallback will call this event.
     */
    public void onSessionClosed() {
        LogUtil.info(TAG, "onSessionClosed mIsDeactivatingNotified:" + mIsDeactivatingNotified);

        // CACDF-74273, add release WindowManager surface timing.
        // If session closed immediately after session established, surface may keep showing.
        mManager.hideWinMgrSurface();

        if (!mIsDeactivatingNotified) {
            // CACDF-31100.
            // Need notify DEACTIVATING before starting disconnect.
            // if wifi carplay disconnected abnormal.
            mManager.onCarPlayDeviceStatusChanged(mLinkDevice,
                DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATING,
                DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);
        }

        mStateMachine.sendMessage(CarPlayConnect.SESSION_CLOSED);
    }

    /**
     * onSessionAbort CarPlayNativeCallback will call this event.
     * failsafe for CACDF-25392.
     */
    public void onSessionAbort() {
        mStateMachine.sendMessage(CarPlayConnect.SESSION_ABORT);
    }

    /**
     * Usb carplay session Client Connected notify, to connect device.
     */
    public void onUsbClientConnected(CarPlayClient client) {
        LogUtil.info(TAG, "onUsbClientConnected" + client);
        mCarPlayClient = client;

        mStateMachine.sendMessage(CarPlayConnect.CLIENT_CONNECTED);
    }

     /**
     * CACDF-43596.
     * upCarPlayNetInf.
     */
    public void upCarPlayNetInf(int usbPort) {
        LogUtil.info(TAG, "upCarPlayNetInf flag = " + mUsbxUped);
        if (mStateMachine.getCurState() != mStateMachine.mIapAuthingState) {
            return;
        }
        if (!mUsbxUped) {
            mUsbxUped = true;
            mIapSessionManager.upCarPlayNetInf(mManager.isWiFiConnected(), usbPort);
            CarPlayStack.getInstance().btCarPlayAddrUpdated(null);
        }
    }

    /**
     * IapLib notify wireless capability status.
     *
     * @param deviceHandle indicates device handle.
     * @param capability indicates wifi capability.
     */
    public boolean notifyWirelessCapabilityUpdated(int deviceHandle, int capability) {
        if (mLinkDevice == null) {
            return false;
        }
        LogUtil.info(TAG, "notifyWirelessCapabilityUpdated deviceHandle " + deviceHandle
            + " capability " + capability + " getDeviceHandle " + mLinkDevice.getDeviceHandle());

        if (deviceHandle != mLinkDevice.getDeviceHandle()) {
            return false;
        }

        mManager.notifyWirelessCarPlayCapabilityForceUpdated(mLinkDevice, capability);
        return true;
    }
}

