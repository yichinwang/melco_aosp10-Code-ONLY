/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CarPlaySameDevConnect.java
/// @brief    CarPlaySameDevConnect.
/// @details  CarPlaySameDevConnect.
/// @version 1.0
/// @author  chaoyankai
/// @date    2018-12-04
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-12-04               chaoyankai         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp.connect;


import android.os.Message;
import android.os.Looper;
import android.os.Handler;
import android.os.HandlerThread;

import com.android.internal.util.State;
import com.android.internal.util.IState;
import com.android.internal.util.StateMachine;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.IpodIapConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CarPlayStack;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.CarPlayManager;



/*
 *CarPlaySameDevConnect states.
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
 *     IapAuthSuccessState                   IapAuthFailState
 *     ----------------------      --------------------------------------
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
 *     ------------------------------------------------------------------
 *                                    IdleState
 *     ------------------------------------------------------------------
 */

public class CarPlaySameDevConnect {
    private static final String TAG = "CarPlaySameDevConnect";


    private ConnectStateMachine mStateMachine;
    private CarPlayManager mManager;
    private DeviceMirrorDevice mLinkDevice;

    // attached Apple device, waiting wired cp connection or only iap over usb.
    private DeviceMirrorDevice mWaitingLinkDevice;
    private CarPlayIapSessionManager mIapSessionManager;

    private boolean mIsStartIap = false;

    private static final int CARLAY_STACK_WAIT_TIME = 1000;

    private static final int SEND_USB_REST_STATE_DELAY = 500;

    private boolean mIsUsbResetStarted = false;
    private static final int CHECK_USB_RESET_STATE_MAX_CNT = 6;
    private static final int CHECK_USB_RESET_STATE_WAIT_TIME = 500;
    private static final int IAP_AUTH_TIMEOUT = 2;
    private static final int IAP_AUTH_TIMEOUT_TIME = 20000;

    /**
     * Construct this is construct function of the class.
     *
     * @param manager is callback handler from manager module
     */
    public CarPlaySameDevConnect(
        CarPlayManager manager, CarPlayIapSessionManager iapSessionManager) {
        mManager = manager;
        mIapSessionManager = iapSessionManager;

        HandlerThread connectThread = new HandlerThread("CarPlaySameDevConnect");
        connectThread.start();
        mStateMachine = new ConnectStateMachine(TAG, connectThread.getLooper());
        mStateMachine.start();
    }

    private class ConnectStateMachine extends StateMachine {

        ConnectStateMachine(String name, Looper looper) {
            super(name, looper);

            addState(mIdleState);
            addState(mIapAuthingState);
            addState(mIapAuthSuccessState);
            addState(mIapAuthFailedState);
            addState(mResetUsbState);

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
         * Iap2 auth success state.
         */
        private IapAuthSuccessState         mIapAuthSuccessState = new IapAuthSuccessState();

        /**
         * Iap2 auth failed state.
         * Iap2 auth failed event received or timeout.
         */
        private IapAuthFailedState         mIapAuthFailedState = new IapAuthFailedState();

        /**
         * wait for resetUsb.
         */
        private ResetUsbState               mResetUsbState = new ResetUsbState();

        private CarPlayStack mStack = CarPlayStack.getInstance();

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
                LogUtil.info(TAG, "SameDev IapAuthingState enter");

                mLinkDevice.setCurrentMode(DeviceMirrorConst.DeviceMirrorMode
                    .DEVICE_MIRROR_MODE_CARPLAY.toNumber());

                mIapSessionManager.startIapInit(mLinkDevice, CarPlayConnect.IAP_SESSION_TYPE_USB,
                    false);
                Message msg = new Message();
                msg.what = IAP_AUTH_TIMEOUT;
                myHandler.sendMessageDelayed(msg, IAP_AUTH_TIMEOUT_TIME);
                LogUtil.info(TAG, "SameDev IapAuthingState start timer");
                setIsStartIap(true);
                // mManager.setupIap2(mLinkDevice, DeviceMirrorConst.DeviceMirrorMode
                //         .DEVICE_MIRROR_MODE_CARPLAY);
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case CarPlayConnect.IAP2_AUTH_SUCCESS: {
                        if (mLinkDevice != null) {
                            LogUtil.info(TAG, "iap over same dev of device handle: "
                                + mLinkDevice.getDeviceHandle());
                        }
                        transitionTo(mIapAuthSuccessState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnect.IAP2_AUTH_FAILED: {
                        notifySameDevDisconnected(true);
                        transitionTo(mResetUsbState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnect.IAP_AUTH_TIMEOUT:
                        LogUtil.info(TAG, "IapAuthingState IAP_AUTH_TIMEOUT");
                        mManager.onVehicleReqResetUsb(mLinkDevice,
                                DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY);
                        transitionTo(mResetUsbState);
                        retVal = HANDLED;
                        break;
                    case CarPlayConnect.DISCONNECT: {
                        notifySameDevDisconnected(true);
                        transitionTo(mResetUsbState);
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
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case CarPlayConnect.DISCONNECT: {
                        transitionTo(mResetUsbState);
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

        class IapAuthSuccessState extends State {
            @Override
            public void enter() {
                mCurState = mIapAuthSuccessState;
                LogUtil.info(TAG, "IapAuthSuccessState enter");
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case CarPlayConnect.DISCONNECT: {
                        // usb cable deattached.
                        notifySameDevDisconnected(true);
                        transitionTo(mResetUsbState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnect.SAMEDEV_WIRELESS_CP_DISCONNECTED: {
                        // wireless cp disconnected.
                        notifySameDevDisconnected(false);
                        transitionTo(mResetUsbState);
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

        class ResetUsbState extends State {
            @Override
            public void enter() {
                mCurState = mResetUsbState;
                LogUtil.info(TAG, "ResetUsbState enter");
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

        public IState getCurState() {
            return mCurState;
        }

    }

    /**
     * it means iap auth start.
     * @param value [description]
     */
    public void setIsStartIap(boolean value) {
        mIsStartIap = value;
    }

    /**
     * get start iap auth status.
     * true is start, false is not.
     */
    public boolean getIsStartIap() {
        return mIsStartIap;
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
     * Function isConnected is check iap2 is connected or not.
     * @return [description]
     */
    public boolean isConnected() {
        LogUtil.info(TAG, "isConnected, currentState=" + mStateMachine.getCurState().getName());

        if (mStateMachine.getCurState() == mStateMachine.mIapAuthSuccessState) {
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

        if (mStateMachine.getCurState() != mStateMachine.mIdleState) {
            return -1;
        }

        mLinkDevice = device;
        mStateMachine.sendMessage(CarPlayConnect.CONNECT);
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
        if (myHandler.hasMessages(IAP_AUTH_TIMEOUT)) {
            myHandler.removeMessages(IAP_AUTH_TIMEOUT);
            LogUtil.info(TAG, "disconnect remove IAP_AUTH_TIMEOUT ");
        }
        setIsStartIap(false);
        mStateMachine.sendMessage(CarPlayConnect.DISCONNECT);
        return 0;
    }

    /**
     * iPhone device supported CarPlay Attach.
     * CarPlay module may need transfor from wireless to wired.
     *
     * @param linkDevice device attached
     */
    public void onAppleDeviceAttach(DeviceMirrorDevice linkDevice) {
        LogUtil.info(TAG, "onAppleDeviceAttach");
        mWaitingLinkDevice = linkDevice;
    }

    /**
     * iPhone device supported CarPlay Attach.
     * CarPlay module may need process this deattach event.
     *
     * @param linkDevice device deattached
     */
    public void onAppleDeviceDeAttach(DeviceMirrorDevice linkDevice) {
        LogUtil.info(TAG, "onAppleDeviceDeAttach");
        mWaitingLinkDevice = null;
    }

    /**
     * get Linked Device.
     * @return device which current connected.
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
     * The event is from CarPlayManager.
     * using to notify same dev connection wireless cp connected.
     * if same device usb attached, iap over usb will be started.
     */
    public void wirelessCpConnected(DeviceMirrorDevice device) {
        LogUtil.info(TAG, "wirelessCpConnected");
        if ((device != null) && (mWaitingLinkDevice != null)) {
            if ((device.getUsbDevice() != null)
                && (mWaitingLinkDevice.getUsbDevice() != null)) {
                if (device.getUsbDevice().getSerialNumber().equals(
                    mWaitingLinkDevice.getUsbDevice().getSerialNumber())) {
                    // device of wireless cp connected is same with
                    // device usb cable attached.
                    // need start iap2 over usb after wireless cp conneted.
                    LogUtil.info(TAG, "same device, wireless cp connected");
                    mLinkDevice = mWaitingLinkDevice;
                    mWaitingLinkDevice = null;

                    mStateMachine.sendMessage(CarPlayConnect.CONNECT);
                }

            }
        }
    }

    /**
     * set usb bus start reset.
     */
    public void  setIsUsbResetStarted() {
        LogUtil.info(TAG, "setIsUsbResetStarted");
        mIsUsbResetStarted = true;
    }

    /**
     * The event is from CarPlayManager.
     * using to notify same dev connection wireless cp disconnected.
     * if iap over bt started, it need be ended.
     */
    public void wirelessCpDisconnected() {
        LogUtil.info(TAG, "wirelessCpDisconnected");

        if (mStateMachine.getCurState() == mStateMachine.mIapAuthSuccessState) {
            mIsUsbResetStarted = false;
            mStateMachine.sendMessage(CarPlayConnect.SAMEDEV_WIRELESS_CP_DISCONNECTED);

            // CACDF-68252
            // We will check the usb reset start flag mIsUsbResetStarted, and time out set 3s.
            // After starting usb reset and setSwitchModeFlag, inform CMS the LinkStatus.
            int checkCnt = 0;
            while (checkCnt++ < CHECK_USB_RESET_STATE_MAX_CNT) {
                LogUtil.info(TAG, "usb reset not started. mIsUsbResetStarted " + mIsUsbResetStarted
                    + " checkCnt " + checkCnt);
                if (mIsUsbResetStarted) {
                    break;
                }
                try {
                    Thread.currentThread().sleep(CHECK_USB_RESET_STATE_WAIT_TIME);
                } catch (Exception ex) {
                    LogUtil.info(TAG, "sleep Exception");
                }
            }
        }
    }

    /**
     * iap2AuthResult this api called by linkController via PhoneManager.
     *
     * @param resultCode indicates iap2 auth result
     */
    public void iap2AuthResult(int resultCode) {
        LogUtil.info(TAG, "iap2AuthResult resultCode=" + resultCode);
        if (myHandler.hasMessages(IAP_AUTH_TIMEOUT)) {
            myHandler.removeMessages(IAP_AUTH_TIMEOUT);
            LogUtil.info(TAG, "iap2AuthResult remove IAP_AUTH_TIMEOUT");
        }
        setIsStartIap(false);
        if (IpodIapConst.IapInitStatus.IAP_INIT_OK == resultCode) {
            mStateMachine.sendMessage(CarPlayConnect.IAP2_AUTH_SUCCESS);
        } else {
            mStateMachine.sendMessage(CarPlayConnect.IAP2_AUTH_FAILED);
        }
    }

    /**
     * while same device wired cp is activated, the wireless cp disconnect ,
     * the wired cp should change status.
     * the linktype of device should change wireless to wire.
     * the DeviceMirrorStatus should be LINK_STATUS_ACTIVATED.
     */
    public void notifySameDevStatusChange() {
        LogUtil.info(TAG, "wireless disconnect, and same device is connected"
            + " set device type to wire");
        if (mStateMachine.getCurState() == mStateMachine.mIdleState) {
            return;
        }
        mLinkDevice.setLinkType(
            DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE.ordinal());
        if (mStateMachine.getCurState() == mStateMachine.mIapAuthSuccessState) {
            LogUtil.info(TAG, "samedevice mIapAuthSuccessState");
            mManager.onCarPlayDeviceStatusChanged(mLinkDevice,
                DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATED,
                DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);
        } else if (mStateMachine.getCurState() == mStateMachine.mIapAuthingState) {
            LogUtil.info(TAG, "samedevice is activating");
            mManager.onCarPlayDeviceStatusChanged(mLinkDevice,
                DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATING,
                DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);
        }
    }

    /**
     * This method is used to notify session disconnected.
     * @param isDeattached
     *        true: usb cable deattached.
     *        false:wireless cp disconnected.
     */
    public void notifySameDevDisconnected(boolean isDeattached) {
        LogUtil.info(TAG, "notifySameDevDisconnected");
        mIapSessionManager.startIapDeinit(mLinkDevice,
            CarPlayConnect.IAP_SESSION_TYPE_USB, null);

        if (isDeattached) {
            myHandler.sendEmptyMessageDelayed(1, SEND_USB_REST_STATE_DELAY);
        } else {
            myHandler.sendEmptyMessageDelayed(0, SEND_USB_REST_STATE_DELAY);
        }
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

    private Handler myHandler = new Handler() {

        public void handleMessage(Message msg) {
            if (msg.what == IAP_AUTH_TIMEOUT) {
                LogUtil.info(TAG, "IAP_AUTH_TIMEOUT");
                mStateMachine.sendMessage(CarPlayConnect.IAP_AUTH_TIMEOUT);
            } else if (msg.what == 1) {
                LogUtil.info(TAG, "SameDevice usb cable deattached, role usb mode to host");

                // for iap2 over usb, when usb cable deattached,
                // only need role usb mode to host.
                mLinkDevice.setLinkType(
                    DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE.ordinal());
                mManager.onVehicleReqRoleUsbToHost(mLinkDevice,
                    DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY);
                mStateMachine.sendMessage(CarPlayConnect.DISCONNECT);
            } else {
                LogUtil.info(TAG, "SameDevice wireless cp disconnect,reset usb");

                // for iap2 over usb, when wireless cp disconnected,
                // usb vbus reset is need, letting to usb attached again.
                mLinkDevice.setLinkType(
                    DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE.ordinal());
                mManager.onVehicleReqResetUsb(mLinkDevice,
                    DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY);
                mStateMachine.sendMessage(CarPlayConnect.DISCONNECT);
            }
        }
    };
}

