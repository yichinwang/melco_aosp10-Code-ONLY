/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CarPlayWiFiConnect.java
/// @brief    CarPlayWiFiConnect.
/// @details  CarPlayWiFiConnect.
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
import android.bluetooth.BluetoothSocket;
import android.bluetooth.BluetoothDevice;
import android.os.SystemClock;


import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.IpodIapConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.StatusConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.ipod.IapController;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CarPlayStack;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.resourcemanager.CarPlayLastUserMode;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CpConst;

import com.mitsubishielectric.ahu.appservice.smartprojection.cp.CarPlayManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.transport.CarPlayTransport;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CarPlayStackCmdHandler;

import java.util.Arrays;

import java.util.Timer;
import java.util.TimerTask;


public class CarPlayWiFiConnect {

    private static final String TAG = "CarPlayWiFiConnect";

    private static final int TRANSPORT_OPEN_FAIL = -1;

    private static final int WIFI_MAC_ADDR_BYTE_LEN = 6;

    private static final int WIFI_MAC_ADDR_STR_LEN = 16;

    private static final int CHECK_IDLE_STATE_MAX_CNT = 30;
    private static final int CHECK_IDLE_STATE_WAIT_TIME = 100;

    public static final int SESSION_STOP_WAIT_TIME = 2000;

    public static final int SESSION_COMPLETE_WAIT_TIME = 200;

    private static final int CHECK_SESSION_COMPLETE_MAX_CNT = 20;

    private static final long WAIT_TIME_SESSION_STOP = 500L;

    private ConnectStateMachine mStateMachine;
    private CarPlayManager mManager;
    private CarPlayIapSessionManager mIapSessionManager;
    private DeviceMirrorDevice mLastLinkDevice;
    private DeviceMirrorDevice mLinkDevice;
    private DeviceMirrorDevice mReqCapDevice;
    private CarPlayTransport mCarPlayTransport;
    private String mSerialNumber;
    private int mBtSessionHandle = -1;
    private byte[] mIPhoneWiFiMac;

    private Timer mSessionStopWaitTimer = new Timer();
    private TimerTask mSessionStopWaitTask;
    private boolean mSessionStopWaitTimerActivated = false;

    // CACDF-35463 block iap access before iap inited ok.
    private boolean mIsWifiIapSessionAvailable = false;

    /**
     * These definitions are for deviceState.
     */
    public static final int WIFI_DISCONNECTED = 0;
    public static final int WIFI_CONNECTED    = 1;

    // the following is for wifi capability update.
    private static final int CARPLAY_CAPABLITY_SUCCESS_CODE = 1;
    private static final int IAP_SUCCESS_CODE = 2;
    private static final int WIFI_SEND_SUCCESS_CODE = 4;
    private static final int BT_IAP_DEINIT_CODE = 7;

    private int mBtStatus;
    // the above is for wifi capability update.

    private boolean mIsDeactivatingNotified = false;

    private boolean mConnectCancelled = false;

    // CACAQ-8839.
    private boolean mIsCapReqForAutoReConnect = false;

    // CACAQ-10956.
    // true: touch enable in iphone.
    private boolean mIsWirelessCpConfirmed = false;
    private boolean mIsSessionStopping = false;
    /**
     * Construct this is construct function of the class.
     *
     * @param manager is callback handler from manager module
     */
    public CarPlayWiFiConnect(CarPlayManager manager, CarPlayIapSessionManager iapSessionManager) {
        mManager = manager;

        mIapSessionManager = iapSessionManager;

        mCarPlayTransport = CarPlayTransport.getInstance();

        HandlerThread connectThread = new HandlerThread("CarPlayWifiConnect");
        connectThread.start();
        mStateMachine = new ConnectStateMachine(TAG, connectThread.getLooper());
        mStateMachine.start();
        mLinkDevice = null;
        mReqCapDevice = null;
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

    private class ConnectStateMachine extends StateMachine {

        ConnectStateMachine(String name, Looper looper) {
            super(name, looper);

            addState(mIdleState);
            addState(mIapAuthForWirelessCapabilityState);
            addState(mIapAuthForWirelessCapabilityCompletedState);
            addState(mIapAuthingState);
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
         * Start to iap2 auth for update wifi capability requestion.
         */
        private IapAuthForWirelessCapabilityState  mIapAuthForWirelessCapabilityState
            = new IapAuthForWirelessCapabilityState();

        /**
         * Iap auth completed and wifi capability got.
         */
        private IapAuthForWirelessCapabilityCompletedState
            mIapAuthForWirelessCapabilityCompletedState
                = new IapAuthForWirelessCapabilityCompletedState();

        /**
         * Iap2 authing state.
         * iap2Setup of LinkController will be called in this state.
         */
        private IapAuthingState             mIapAuthingState = new IapAuthingState();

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
         * Before return to Idle, we need wait onSessionStopped event from stack.
         */
        private SessionStoppingState        mSessionStoppingState
            = new SessionStoppingState();

        private CarPlayStack mStack = CarPlayStack.getInstance();

        private boolean mScreenNeedShow = false;

        private boolean mIsInIdleState = false;

        private boolean mIsWiFiOverBtCompleted = false;
        private boolean mIsBtDisableCompleted = false;

        private IState mCurState = mIdleState;

        // CACDF-24112.
        // After OOB, DM will call reqUpdateWirelessCapability.
        // In this special request, iap session should be closed after capability updated.
        // To avoid next wireless cp connection failed.
        private boolean mIsInWiredCpConnecting = false;

        private boolean mIsSessionEstablished = false;

        class IdleState extends State {
            @Override
            public void enter() {
                mCurState = mIdleState;
                LogUtil.info(TAG, "IdleState enter");
                // CACAQ-18354, delete route when wireless CarPlay disconnected
                if (mManager != null) {
                    mManager.deleteRouteForWirrelessCarPlay();
                }
                if ((mReqCapDevice != null) && (!mReqCapDevice.equals(mLinkDevice))
                        && hasMessages(CarPlayConnect.SWITCH_DEVICE_TO_CONNECT)) {
                    LogUtil.info(TAG, "return to IdleState,not to sync");
                } else {
                    if (mManager != null) {
                        mManager.syncConnectionIdleStatus(DeviceMirrorConst.DeviceMirrorType
                                .DEVICE_MIRROR_TYPE_WIRELESS.ordinal(), mLinkDevice);
                    }
                }
                mReqCapDevice = null;

                // the flag life cycle:
                // need clear when session stopped.
                mIsWifiIapSessionAvailable = false;
                mIsCapReqForAutoReConnect = false;

                // mCarPlayTransport.close(CarPlayTransport.CARPLAY_TRANSPORT_BT);
                // mCarPlayTransport.close(CarPlayTransport.CARPLAY_TRANSPORT_WIFI);

                if ((mBtSessionHandle != -1) && (mLinkDevice != null)) {
                    LogUtil.info(TAG, "mBtSessionHandle : " + mBtSessionHandle);
                    mBtSessionHandle = -1;
                    mIapSessionManager.startIapDeinit(mLinkDevice,
                        CarPlayConnect.IAP_SESSION_TYPE_BT, null);
                }

                if (!mIsInWiredCpConnecting) {
                    mStack.carPlayStop();
                }

                mIPhoneWiFiMac = null;
                mIsInIdleState = true;

                mIsBtDisableCompleted = false;
                mIsWiFiOverBtCompleted = false;

                mIsInWiredCpConnecting = false;

                mIsSessionEstablished = false;
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case CarPlayConnect.SWITCH_DEVICE_TO_CONNECT:
                    case CarPlayConnect.CONTINUE_TO_CONNECT:
                    case CarPlayConnect.CONNECT: {
                        LogUtil.info(TAG, "Connect message: " + message.what);
                        transitionTo(mIapAuthingState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnect.REQ_UPDATE_WIRELESS_CAPABILITY: {
                        transitionTo(mIapAuthForWirelessCapabilityState);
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

        class IapAuthForWirelessCapabilityState extends State {
            int wirelessCap = 0;

            @Override
            public void enter() {
                mCurState = mIapAuthForWirelessCapabilityState;
                LogUtil.info(TAG, "IapAuthForWirelessCapabilityState enter " + mLinkDevice);
                wirelessCap = 0;
                mBtStatus = 0;
                mIsWirelessCpConfirmed = false;

                if (mManager.isConnected()) {
                    mIsInWiredCpConnecting = true;
                }

                // mSerialNumber is received through iap over bt session.
                mSerialNumber = null;
                mReqCapDevice = mLinkDevice;
                mBtSessionHandle = mIapSessionManager.startIapInit(mLinkDevice, CarPlayConnect.IAP_SESSION_TYPE_BT,
                    mIsCapReqForAutoReConnect);
                if (mLinkDevice != null) {
                    LogUtil.info(TAG, "iap over bt of device handle: "
                        + mLinkDevice.getDeviceHandle());
                }
                if (mBtSessionHandle == CpConst.ABORT_ERROR_CODE) {
                    // CACDF-145052 avoid the failure affect for wired cp connection.
                    if (mManager.isUsbActived()) {
                        mIsInWiredCpConnecting = true;
                    }
                    transitionTo(mIdleState);
                } else {
                    mReqCapDevice = null;
                }
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case CarPlayConnect.WIRELESS_CAPABILITY_UPDATED: {
                        LogUtil.info(TAG, "WIRELESS_CAPABILITY_UPDATED capability:"
                            + message.arg1);
                        wirelessCap = message.arg1;
                        mBtStatus = mBtStatus | CARPLAY_CAPABLITY_SUCCESS_CODE;
                        LogUtil.info(TAG,"mBtStatus:" + mBtStatus);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnect.IAP2_AUTH_SUCCESS: {
                        mBtStatus = mBtStatus | IAP_SUCCESS_CODE;
                        LogUtil.info(TAG,"mBtStatus:" + mBtStatus);
                        retVal = HANDLED;
                        break;
                    }
                    // Because bt paired failed or other reason, may blocked in the state.
                    // The DISCONNECT need be used to return to Idle state.
                    case CarPlayConnect.DISCONNECT:
                    case CarPlayConnect.BT_DISCONNECT:
                    case CarPlayConnect.IAP2_AUTH_FAILED: {

                        mIapSessionManager.startIapDeinit(mLinkDevice,
                            CarPlayConnect.IAP_SESSION_TYPE_BT, null);

                        mBtStatus = BT_IAP_DEINIT_CODE;
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        // CACDF-77374 bt disconnect/disconnect/iap2 auth failed when statemachine
                        // is in mIapAuthForWirelessCapabilityState, we should transition the state to idle.
                        // so return. Avoid entering the wrong state(mIapAuthForWirelessCapabilityCompletedState)
                        // through the following code.
                        return retVal;
                    }
                    case CarPlayConnect.FORCE_BT_DISCONNECT: {
                        // CACDF-67557 wired cp connecting start when wireless cp disconnecting.
                        // wireless cp needn't invoke CarPlayStop, so we set mIsInWiredCpConnecting true.
                        mIsInWiredCpConnecting = true;
                        mIapSessionManager.startIapDeinit(mLinkDevice,
                            CarPlayConnect.IAP_SESSION_TYPE_BT, null);

                        mBtStatus = BT_IAP_DEINIT_CODE;
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        return retVal;
                    }
                    case CarPlayConnect.CONTINUE_TO_CONNECT: {
                        LogUtil.info(TAG,"CONTINUE_TO_CONNECT in getCapabilityState");
                        if (mStack != null) {
                            mStack.startCarPlayService();
                        }
                        transitionTo(mSessionConnectingState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnect.SWITCH_DEVICE_TO_CONNECT: {
                        LogUtil.info(TAG, "SWITCH_DEVICE_TO_CONNECT in getCapabilityState");
                        mIapSessionManager.startIapDeinit(mLastLinkDevice,
                                CarPlayConnect.IAP_SESSION_TYPE_BT, null);
                        transitionTo(mIapAuthingState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnect.SESSION_ESTABLISH_SUCCESS: {
                        stopSessionByResetAp(null);
                        retVal = HANDLED;
                        break;
                    }
                    default:
                        retVal = NOT_HANDLED;
                        break;
                }

                if (mBtStatus == BT_IAP_DEINIT_CODE
                        || mBtStatus == (CARPLAY_CAPABLITY_SUCCESS_CODE | IAP_SUCCESS_CODE)) {
                    if (mIsInWiredCpConnecting) {
                        mIapSessionManager.startIapDeinit(mLinkDevice,
                            CarPlayConnect.IAP_SESSION_TYPE_BT, null);
                        transitionTo(mIdleState);
                        notifyWirelessCapabilityUpdated(wirelessCap);
                        return retVal;
                    }

                    transitionTo(mIapAuthForWirelessCapabilityCompletedState);
                    notifyWirelessCapabilityUpdated(wirelessCap);
                }
                return retVal;
            }

            @Override
            public void exit() {
                LogUtil.info(TAG, "exit : " + mCurState);
            }
        }


        class IapAuthForWirelessCapabilityCompletedState extends State {

            @Override
            public void enter() {
                mCurState = mIapAuthForWirelessCapabilityCompletedState;
                LogUtil.info(TAG, "IapAuthForWirelessCapabilityCompletedState enter ");
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case CarPlayConnect.BT_DISCONNECT: {
                        removeMessages(CarPlayConnect.CONTINUE_TO_CONNECT);
                        removeMessages(CarPlayConnect.SWITCH_DEVICE_TO_CONNECT);
                        removeMessages(CarPlayConnect.SWITCH_DEVICE_TO_REQCAPUPDATE);
                        mIapSessionManager.startIapDeinit(mLinkDevice,
                            CarPlayConnect.IAP_SESSION_TYPE_BT, null);

                        // CACDF-34227 iap deinit is not over before return contiune to connect.
                        if (hasMessages(CarPlayConnect.CONTINUE_TO_CONNECT)) {
                            LogUtil.info(TAG, "After BT_DISCONNECT has CONTINUE_TO_CONNECT");
                            transitionTo(mIapAuthingState);
                        } else if (hasMessages(CarPlayConnect.SWITCH_DEVICE_TO_CONNECT)) {
                            LogUtil.info(TAG, "After BT_DISCONNECT has SWITCH_DEVICE_TO_CONNECT");
                            transitionTo(mIapAuthingState);
                        } else if (hasMessages(CarPlayConnect.SWITCH_DEVICE_TO_REQCAPUPDATE)) {
                            LogUtil.info(TAG, "After BT_DISCONNECT has SWITCH_DEVICE_TO_REQCAPUPDATE");
                            transitionTo(mIapAuthForWirelessCapabilityState);
                        } else {
                            LogUtil.info(TAG, "After BT_DISCONNECT has no other message");
                            transitionTo(mIdleState);
                        }

                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnect.FORCE_BT_DISCONNECT: {
                        // CACDF-67557 wired cp connecting start when wireless cp disconnecting.
                        // wireless cp needn't invoke CarPlayStop, so we set mIsInWiredCpConnecting true.
                        mIsInWiredCpConnecting = true;
                        mIapSessionManager.startIapDeinit(mLinkDevice,
                            CarPlayConnect.IAP_SESSION_TYPE_BT, null);
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnect.SWITCH_DEVICE_TO_REQCAPUPDATE: {
                        mIapSessionManager.startIapDeinit(mLastLinkDevice,
                            CarPlayConnect.IAP_SESSION_TYPE_BT, null);

                        transitionTo(mIapAuthForWirelessCapabilityState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnect.CONTINUE_TO_CONNECT: {
                        LogUtil.info(TAG,"CONTINUE_TO_CONNECT");

                        transitionTo(mSessionConnectingState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnect.SWITCH_DEVICE_TO_CONNECT: {
                        LogUtil.info(TAG, "SWITCH_DEVICE_TO_CONNECT");

                        mIapSessionManager.startIapDeinit(mLastLinkDevice,
                            CarPlayConnect.IAP_SESSION_TYPE_BT, null);

                        transitionTo(mIapAuthingState);
                        retVal = HANDLED;
                        break;
                    }
                    // Because bt paired failed or other reason, may blocked in the state.
                    // The DISCONNECT need be used to return to Idle state.
                    case CarPlayConnect.DISCONNECT: {
                        LogUtil.info(TAG,"DISCONNECT");

                        mIapSessionManager.startIapDeinit(mLinkDevice,
                            CarPlayConnect.IAP_SESSION_TYPE_BT, null);

                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnect.SESSION_ESTABLISH_SUCCESS: {
                        stopSessionByResetAp(null);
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
                LogUtil.info(TAG, "exit : " + mCurState);
            }
        }

        class IapAuthingState extends State {
            @Override
            public void enter() {
                mCurState = mIapAuthingState;
                LogUtil.info(TAG, "IapAuthingState enter");

                mStack.startCarPlayService();

                /*
                 * When wireless carplay connection started before bt connected.
                 * The fault will occur.
                 * And LinkController timeout out may be clear by bt pairing fault.
                 */
                // mSerialNumber is received through iap over bt session.
                mSerialNumber = null;
                mBtSessionHandle = mIapSessionManager.startIapInit(mLinkDevice,
                    CarPlayConnect.IAP_SESSION_TYPE_BT, false);
                if (mLinkDevice != null) {
                    LogUtil.info(TAG, "iap over bt of device handle: "
                        + mLinkDevice.getDeviceHandle());
                }
                if (mBtSessionHandle == CpConst.ABORT_ERROR_CODE) {
                    LogUtil.info(TAG, "IapAuthing over bt failed");
                    if (hasMessages(CarPlayConnect.DISCONNECT)) {
                        LogUtil.info(TAG, "IapAuthingState there is msg need process");
                    } else {
                        notifyCarPlaySessionConnectFailed(DeviceMirrorConst
                                .LinkErrorCode.ERROR_BT_IAP2_AUTH);
                        transitionTo(mIdleState);
                    }
                }
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case CarPlayConnect.IAP2_AUTH_SUCCESS: {
                        transitionTo(mSessionConnectingState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnect.IAP2_AUTH_FAILED: {
                        mIapSessionManager.startIapDeinit(mLinkDevice,
                            CarPlayConnect.IAP_SESSION_TYPE_BT, null);
                        if (mConnectCancelled) {
                            LogUtil.info(TAG, "IapAuthingState ignore iap2 failure of cancel cmd");
                        } else {
                            notifyCarPlaySessionConnectFailed(DeviceMirrorConst
                                .LinkErrorCode.ERROR_BT_IAP2_AUTH);
                        }
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnect.DISCONNECT: {
                        mIapSessionManager.startIapDeinit(mLinkDevice,
                            CarPlayConnect.IAP_SESSION_TYPE_BT, null);

                        //CACDF-65132, notify deactivated after deactivating notified.
                        // only for ign off interrupt case.
                        if (message.obj != null) {
                            boolean isIgnOffInterrupt = (boolean)message.obj;
                            if (isIgnOffInterrupt) {
                                LogUtil.info(TAG, "IapAuthingState IGNOFF DISCONNECT");
                                notifyCarPlayDisconnected();
                            }
                        }

                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnect.SESSION_ESTABLISH_SUCCESS: {
                        stopSessionByResetAp(mLinkDevice);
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

                // set SystemProperties connect mode.
                SystemProperties.set(CarPlayConnect.DEBUG_DMM_CONNECT_MODE,
                    CarPlayConnect.DMM_CONNECT_MODE_WIRELESSCP);

                LogUtil.info(TAG, "SessionConnectingState enter");
                mManager.updateConnectDevice(mLinkDevice);

                mIsSessionEstablished = false;
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case CarPlayConnect.SESSION_ESTABLISH_SUCCESS: {
                        if (mConnectCancelled) {
                            LogUtil.info(TAG, "SessionConnectingState cancelled");

                            // this timing, only meaning cp session established.
                            // need call stop of cp stack and deinit iap over bt.
                            mStack.carPlayStop();

                            mIapSessionManager.startIapDeinit(mLinkDevice,
                                CarPlayConnect.IAP_SESSION_TYPE_BT, null);

                            transitionTo(mIdleState);
                            retVal = HANDLED;
                            break;
                        }

                        mIsSessionEstablished = true;

                        // notify to inner module(ScreenResourceManager/AudioResourceManager).
                        // session established.
                        mManager.onSessionEstablishedInner(mLinkDevice);

                        mScreenNeedShow = (boolean)message.obj;
                        notifyCarPlayStartShow(mScreenNeedShow);

                        mCarPlayTransport.open(CarPlayTransport.CARPLAY_TRANSPORT_WIFI);

                        mIapSessionManager.startIapInit(mLinkDevice,
                            CarPlayConnect.IAP_SESSION_TYPE_WIFI, false);
                        if (mLinkDevice != null) {
                            LogUtil.info(TAG, "iap over wifi of device handle: "
                                + mLinkDevice.getDeviceHandle());
                        }

                        checkConnectionCompleted();
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnect.WIRELESS_CONNECTION_COMPLETED: {

                        transitionTo(mSessionEstablishedState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnect.WIRELESS_CP_CONNECT_CANCELLED: {
                        LogUtil.info(TAG, "SessionConnectingState WIRELESS_CP_CONNECT_CANCELLED");

                        // this timing, meaning cp session established and inner process done.
                        // need do inner destory process.
                        // for onSessionEstablishedInner
                        mManager.onSessionDestoryedInnerForCancel(mLinkDevice);

                        // for possible iap over bt.
                        mIapSessionManager.startIapDeinit(mLinkDevice,
                            CarPlayConnect.IAP_SESSION_TYPE_BT, null);

                        // for startIapInit over wifi
                        mIapSessionManager.startIapDeinit(mLinkDevice,
                            CarPlayConnect.IAP_SESSION_TYPE_WIFI, null);

                        mStack.carPlayStop();

                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnect.SESSION_CLOSED: {
                        mIsSessionEstablished = false;
                        // disable bt may be not called.
                        mIapSessionManager.startIapDeinit(mLinkDevice,
                            CarPlayConnect.IAP_SESSION_TYPE_BT, null);

                        // over wifi may be already created.
                        mIapSessionManager.startIapDeinit(mLinkDevice,
                            CarPlayConnect.IAP_SESSION_TYPE_WIFI, null);

                        notifyCarPlaySessionConnectFailed(DeviceMirrorConst
                            .LinkErrorCode.ERROR_SESSION_FAILURE);

                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnect.SESSION_ESTABLISH_FAILED: {
                        // disable bt may be not called.
                        mIapSessionManager.startIapDeinit(mLinkDevice,
                            CarPlayConnect.IAP_SESSION_TYPE_BT, null);

                        // over wifi may be already created.
                        mIapSessionManager.startIapDeinit(mLinkDevice,
                            CarPlayConnect.IAP_SESSION_TYPE_WIFI, null);

                        notifyCarPlaySessionConnectFailed(DeviceMirrorConst
                            .LinkErrorCode.ERROR_SESSION_FAILURE);
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnect.DISCONNECT: {

                        // CACDF-56530.
                        // need do inner destory process.
                        // for onSessionEstablishedInner.
                        mManager.onSessionDestoryedInnerForCancel(mLinkDevice);

                        mIapSessionManager.startIapDeinit(mLinkDevice,
                            CarPlayConnect.IAP_SESSION_TYPE_BT, null);

                        mIapSessionManager.startIapDeinit(mLinkDevice,
                            CarPlayConnect.IAP_SESSION_TYPE_WIFI, null);

                        mStack.carPlayStop();

                        // CACDF-65132, notify deactivated after deactivating notified.
                        // only for ign off interrupt case.
                        if (message.obj != null) {
                            boolean isIgnOffInterrupt = (boolean)message.obj;
                            if (isIgnOffInterrupt) {
                                LogUtil.info(TAG, "SessionConnectingState IGNOFF DISCONNECT");
                                notifyCarPlayDisconnected();
                            }
                        }

                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnect.DISABLE_BLUETOOTH: {
                        byte[] btAddr = (byte[])message.obj;

                        mIapSessionManager.startIapDeinit(mLinkDevice,
                            CarPlayConnect.IAP_SESSION_TYPE_BT, btAddr);

                        mIsBtDisableCompleted = true;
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
                LogUtil.info(TAG, "SessionEstablishedState enter");
                notifyCarPlaySessionConnected(mScreenNeedShow);

                // merge device using usb serial number.
                // CACDF-31347, move mergeDevice timing to session established.
                if (mSerialNumber != null) {
                    mManager.updateSerialNumberExternal(mSerialNumber, mLinkDevice);
                }
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case CarPlayConnect.DISCONNECT: {
                        // CACDF-28039.
                        // notify session destoryed event to Inner module.
                        mManager.onSessionDestoryedInner(mLinkDevice);

                        mIapSessionManager.startIapDeinit(mLinkDevice,
                            CarPlayConnect.IAP_SESSION_TYPE_WIFI, null);

                        mStack.carPlayStop();

                        transitionTo(mSessionStoppingState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnect.SESSION_ABORT:
                    case CarPlayConnect.SESSION_CLOSED: {
                        // CACDF-28039.
                        // notify session destoryed event to Inner module.
                        mManager.onSessionDestoryedInner(mLinkDevice);

                        mIapSessionManager.startIapDeinit(mLinkDevice,
                            CarPlayConnect.IAP_SESSION_TYPE_WIFI, null);

                        notifyCarPlaySessionDisconnected();

                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnect.DISABLE_BLUETOOTH: {
                        byte[] btAddr = (byte[])message.obj;

                        mIapSessionManager.startIapDeinit(mLinkDevice,
                            CarPlayConnect.IAP_SESSION_TYPE_BT, btAddr);

                        mIsBtDisableCompleted = true;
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
                mIsSessionEstablished = false;
                //mManager.stopTethering();
            }
        }

        class SessionStoppingState extends State {
            @Override
            public void enter() {
                mCurState = mSessionStoppingState;
                LogUtil.info(TAG, "SessionStoppingState enter");

                startSessionStopWaitTimer();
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

        /**
         * notify iap over wifi completed.
         *
         */
        public void notifyIapOverWiFiCompled() {
            LogUtil.info(TAG, "notifyIapOverWiFiCompled");
            mIsWiFiOverBtCompleted = true;
        }

        public void checkConnectionCompleted() {
            mIsInIdleState = false;

            try {
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        int tryCnt = 0;
                        while (!mIsInIdleState && (tryCnt++) < CHECK_SESSION_COMPLETE_MAX_CNT) {
                            try {
                                Thread.currentThread().sleep(SESSION_COMPLETE_WAIT_TIME);
                            } catch (Exception ex) {
                                LogUtil.info(TAG, "sleep Exception");
                            }

                            if (!mIsSessionEstablished) {
                                LogUtil.info(TAG, "checkConnectionCompleted, session destoryed");
                                return;
                            }

                            if (mConnectCancelled) {
                                LogUtil.info(TAG, "checkConnectionCompleted cancelled");
                                mStateMachine.sendMessage(CarPlayConnect.WIRELESS_CP_CONNECT_CANCELLED);
                                return;
                            }

                            LogUtil.info(TAG, "checkConnectionCompleted mIsWiFiOverBtCompleted = "
                                + mIsWiFiOverBtCompleted
                                + " mIsBtDisableCompleted = "
                                + mIsBtDisableCompleted);
                            if (mIsWiFiOverBtCompleted && mIsBtDisableCompleted) {
                                mStateMachine.sendMessage(CarPlayConnect.WIRELESS_CONNECTION_COMPLETED);
                                return;
                            }
                        }

                        if (!mIsInIdleState) {
                            LogUtil.info(TAG, "forced to connection completed state");
                            mStateMachine.sendMessage(CarPlayConnect.WIRELESS_CONNECTION_COMPLETED);
                        }
                    }
                }).start();
            } catch (Exception ex) {
                LogUtil.info(TAG, "checkConnectionCompleted Exception");
            }
        }

        public boolean checkIsInIdleState() {
            return mIsInIdleState;
        }

        public boolean clearIsInIdleState() {
            return mIsInIdleState = false;
        }

        public boolean checkIsSessionEstablished() {
            return mIsSessionEstablished;
        }

        public IState getCurState() {
            return mCurState;
        }

        /**
         * This method is used to notify wireless capability updated.
         *
         * @param wirelessCap wireless carplay status.
         */
        public void notifyWirelessCapabilityUpdated(int wirelessCap) {
            try {
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        mManager.notifyWirelessCarPlayCapabilityUpdated(wirelessCap);
                    }
                }).start();
            } catch (Exception ex) {
                LogUtil.info(TAG, "notifyWirelessCapabilityUpdated Exception");
            }
        }

        /**
         * This method is used to notify session connect failed.
         */
        public void notifyCarPlaySessionConnectFailed(DeviceMirrorConst
            .LinkErrorCode errorCode) {
            try {
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        final DeviceMirrorConst.LinkErrorCode mErrorCode = errorCode;
                        mManager.onSessionEstablishFailed(mLinkDevice, mErrorCode);
                    }
                }).start();
            } catch (Exception ex) {
                LogUtil.info(TAG, "notifyCarPlaySessionDisconnected Exception");
            }
        }

        /**
         * This method is used to notify session connected.
         */
        public void notifyCarPlayStartShow(boolean needShow) {
            LogUtil.info(TAG, "notifyCarPlayStartShow needShow is " + needShow);

            if (needShow) {
                mManager.requestVideoFocus(true);
            }
        }

        /**
         * This method is used to notify session connected.
         */
        public void notifyCarPlaySessionConnected(boolean needShow) {
            LogUtil.info(TAG, "notifyCarPlaySessionConnected needShow is " + needShow);

            // notify to external modules
            mManager.onSessionEstablished(mLinkDevice);

            mManager.getInnerEventHandler().onSessionEstablished(mLinkDevice);
        }

        /**
         * This method is used to notify session disconnected.
         */
        public void notifyCarPlaySessionDisconnected() {
            try {
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        mManager.getInnerEventHandler().onSessionDestoryed(mLinkDevice);
                    }
                }).start();
            } catch (Exception ex) {
                LogUtil.info(TAG, "notifyCarPlaySessionDisconnected Exception");
            }
        }

        /**
         * This method is used to notify connecting(not completed) disconnected.
         */
        public void notifyCarPlayDisconnected() {
            try {
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        mManager.onSessionDestoryed(mLinkDevice);
                    }
                }).start();
            } catch (Exception ex) {
                LogUtil.info(TAG, "notifyCarPlayDisconnected Exception");
            }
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
     * [isConnected description]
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
     * Check if iap over bt is authing.
     * @return true is iapbtauthing.
     */
    public boolean isIapBtAuthing(DeviceMirrorDevice device) {
        LogUtil.info(TAG, "isIapBtAuthing, currentState=" + mStateMachine.getCurState().getName());
        if (((mStateMachine.getCurState() == mStateMachine.mIapAuthForWirelessCapabilityCompletedState)
                || (mStateMachine.getCurState() == mStateMachine.mIapAuthForWirelessCapabilityState))
                && (mLinkDevice.getBluetoothDevice() != null)) {
            if (device != null && device.getBluetoothDevice() != null
                    && device.getBluetoothDevice().getAddress() != null
                    && device.getBluetoothDevice().getAddress().equals(mLinkDevice.getBluetoothDevice().getAddress())) {
                LogUtil.info(TAG, "isIapBtAuthing");
                return true;
            }
        }

        return false;
    }

    /**
     * Check if session connecting.
     */
    public boolean isSessionConnecting() {
        LogUtil.info(TAG, "isSessionConnecting, currentState=" + mStateMachine.getCurState().getName());

        if (mStateMachine.getCurState() == mStateMachine.mSessionConnectingState) {
            return true;
        }

        return false;
    }

    /**
     * This method is used to check is session established.
     */
    public boolean isSessionEstablished() {
        LogUtil.info(TAG, "isSessionEstablished, currentState="
            + mStateMachine.getCurState().getName()
            + " flag=" + mStateMachine.checkIsSessionEstablished());

        return mStateMachine.checkIsSessionEstablished();
    }

    /**
     * Check a handle if is for wireless connection.
     */
    public boolean isWirelessHandle(int handle) {
        LogUtil.info(TAG, "isWirelessHandle, handle = " + handle
            + " mBtSessionHandle = " + mBtSessionHandle);

        if (handle == mBtSessionHandle) {
            return true;
        }
        return false;
    }

    /**
     * Notify bluetooth should disconnect.
     */
    public void disableBluetooth(byte[] btAddr) {
        LogUtil.info(TAG, "disableBluetooth, currentState=" + mStateMachine.getCurState().getName());
        mStateMachine.sendMessage(CarPlayConnect.DISABLE_BLUETOOTH, btAddr);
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
            && (mStateMachine.getCurState() != mStateMachine.mIapAuthForWirelessCapabilityCompletedState)
            && (mStateMachine.getCurState() != mStateMachine.mIapAuthForWirelessCapabilityState)
            && (mLinkDevice != null)) {
            LogUtil.info(TAG, "pending connection need be disconnected");
            // CACDF-59863, do not notify deactivating when disconnect be triggerred by inner.
            disconnect(mLinkDevice, false, StatusConst.ConnectErrorCode.INVALID_CODE);
        }

        return connectInner(device);
    }

    /**
     * Connect linkController call this api to start inner connection.
     *
     * @param device is link device
     */
    public int connectInner(DeviceMirrorDevice device) {
        if ((device == null) || (device.getBluetoothDevice() == null)) {
            LogUtil.info(TAG, "connectInner, device or device.getBluetoothDevice() is null");
            return -1;
        }

        LogUtil.info(TAG, "connectInner, currentState=" + mStateMachine.getCurState().getName());
        LogUtil.info(TAG, "connectInner, device addr =" + device.getBluetoothDevice().getAddress());
        mIsDeactivatingNotified = false;

        mIsWifiIapSessionAvailable = false;
        mIsCapReqForAutoReConnect = false;
        mConnectCancelled = false;

        // CACAQ-10956.
        // Common will show a Popup notifying user to choose Enable CarPlay in iPhone.
        // The showing timing is for first connection without Enable CarPlay chosen.
        if (mIsWirelessCpConfirmed) {
            mManager.saveFirstConnectVauleForWirelessCp(device.getDeviceId());
            mManager.notifyPopupCpSessionStarting();
        }

        if (((mStateMachine.getCurState() == mStateMachine.mIapAuthForWirelessCapabilityCompletedState)
                || (mStateMachine.getCurState() == mStateMachine.mIapAuthForWirelessCapabilityState))
            && (mLinkDevice.getBluetoothDevice() != null)) {

            LogUtil.info(TAG, "connectInner, mLinkDevice addr =" + mLinkDevice.getBluetoothDevice().getAddress());

            if (device.getBluetoothDevice().getAddress().equals(mLinkDevice.getBluetoothDevice().getAddress())) {

                mLastLinkDevice = mLinkDevice;
                mLinkDevice = device;

                // CACDF-35419 incorretly set audio last user mode for first connect cp.
                // The first connect cp state need be recorded for audio process.
                CarPlayLastUserMode.getInstance().carPlayConnectStarting(mLinkDevice);

                mStateMachine.sendMessage(CarPlayConnect.CONTINUE_TO_CONNECT);
            } else {

                mLastLinkDevice = mLinkDevice;
                mLinkDevice = device;

                // CACDF-35419 incorretly set audio last user mode for first connect cp.
                // The first connect cp state need be recorded for audio process.
                CarPlayLastUserMode.getInstance().carPlayConnectStarting(mLinkDevice);

                mStateMachine.sendMessage(CarPlayConnect.SWITCH_DEVICE_TO_CONNECT);
            }
            return 0;
        }

        mLinkDevice = device;

        // CACDF-35419 incorretly set audio last user mode for first connect cp.
        // The first connect cp state need be recorded for audio process.
        CarPlayLastUserMode.getInstance().carPlayConnectStarting(mLinkDevice);

        mStateMachine.sendMessage(CarPlayConnect.CONNECT);
        // CACAQ-18354, route add for wireless CarPlay
        if (mManager != null) {
            mManager.addRouteForWirrelessCarPlay();
        }
        return 0;
    }

    /**
     * Disconnect linkController call this api to when detecting device disconnect.
     *
     * @param device is link device
     */
    public int disconnect(DeviceMirrorDevice device, boolean fromExt,
        StatusConst.ConnectErrorCode connectErrorCode) {
        LogUtil.info(TAG, "disconnect, currentState=" + mStateMachine.getCurState().getName()
            + " connectErrorCode=" + connectErrorCode);

        if (mStateMachine.getCurState() == mStateMachine.mIdleState) {
            return -1;
        }

        // CACDF-52207.
        // The wireless cp connection is starting ending,
        // after the timing, and before next wireless cp connection starting,
        // DMM will not start session establishment(calling start() to stack) even received
        // onClientConnected.
        CarPlayStack.getInstance().serviceConnectionStopped();

        // CACDF-74273, add release WindowManager surface timing.
        // If connection timeout immediately after session established, surface may keep showing.
        mManager.hideWinMgrSurface();

        if (fromExt) {
            // CACDF-31100.
            // Need notify DEACTIVATING before starting disconnect.
            mManager.onCarPlayDeviceStatusChanged(device,
                DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATING,
                DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);
        }
        mIsDeactivatingNotified = true;

        mStateMachine.clearIsInIdleState();

        boolean isIgnOffInterrupt = false;
        if (connectErrorCode == StatusConst.ConnectErrorCode.SYSTEM_STATE_CHANGE_SLEEP
                || connectErrorCode == StatusConst.ConnectErrorCode.ON_APP_STOP) {
            isIgnOffInterrupt = true;
        }
        LogUtil.info(TAG, "isIgnOffInterrupt=" + isIgnOffInterrupt);
        mStateMachine.sendMessage(CarPlayConnect.DISCONNECT, isIgnOffInterrupt);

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
     * CarPlayWiFiConnect cancelconnect operation.
     *
     * @param device the connected device.
     */
    public void cancelConnect(DeviceMirrorDevice device) {
        LogUtil.info(TAG, "cancelConnect, currentState=" + mStateMachine.getCurState().getName());
        mConnectCancelled = true;
        mStateMachine.sendMessage(CarPlayConnect.DISCONNECT);
    }

    /**
     * Timing1: bt socket exception occur.
     */
    public void btDisConnect(BluetoothDevice btDev) {

        // CACDF-28300.
        if ((btDev != null) && (mLinkDevice != null)) {
            if ((mLinkDevice.getBluetoothDevice() != null)
                && (btDev.getAddress() != null)
                && (btDev.getAddress()
                .equals(mLinkDevice.getBluetoothDevice().getAddress()))) {

                LogUtil.info(TAG, "btDisConnect, the pending device bt disconnected");

                mStateMachine.sendMessage(CarPlayConnect.BT_DISCONNECT);
                return;
            }
        }

        if (btDev != null) {
            LogUtil.info(TAG, "btDisConnect(" + btDev.getAddress() + ") not for pending device");
        }
    }

    /**
     * Timing2: usb connection start.
     */
    public void forceBtDisConnect() {
        LogUtil.info(TAG, "forceBtDisConnect");

        mStateMachine.sendMessage(CarPlayConnect.FORCE_BT_DISCONNECT);
    }

    /**
     * This method is used to update wireless capability, iap2 auth is need.
     *
     */
    public void reqUpdateWirelessCapability(DeviceMirrorDevice linkDevice,
        boolean isAutoReConnect) {
        LogUtil.info(TAG, "reqUpdateWirelessCapability, currentState="
            + mStateMachine.getCurState().getName()
            + " isAutoReConnect = " + isAutoReConnect);

        if (linkDevice.getBluetoothDevice() == null) {
            LogUtil.info(TAG, "reqUpdateWirelessCapability, linkDevice.getBluetoothDevice() is null");
            return;
        }

        // CACDF-32978.
        // BluetoothDevice.isConnect() meaning
        // "there is at least one open connection(a2dp/hfp..., but no sdp) to this device."
        // if getBluetoothDevice() != null, meaning bt already paird.
        // so the judge is not needed.
        // LogUtil.info(TAG, "reqUpdateWirelessCapability, mBluetoothDevice.isConnected() = "
        //    + linkDevice.getBluetoothDevice().isConnected());
        // if (!linkDevice.getBluetoothDevice().isConnected()) {
        //    return;
        // }

        mIsCapReqForAutoReConnect = isAutoReConnect;

        if (mStateMachine.getCurState()
            == mStateMachine.mIapAuthForWirelessCapabilityCompletedState) {

            // CACDF-29512.
            // do not start new capability update for same device.
            if ((mLinkDevice != null)
                && (mLinkDevice.getBluetoothDevice() != null)
                && (mLinkDevice.getBluetoothDevice().getAddress()
                .equals(linkDevice.getBluetoothDevice().getAddress()))
                && (mLinkDevice.getDeviceId() == linkDevice.getDeviceId())) {
                LogUtil.info(TAG, "reqUpdateWirelessCapability, ignore same device's request");
                return;
            }

            mLastLinkDevice = mLinkDevice;
            mLinkDevice = linkDevice;
            mStateMachine.sendMessage(CarPlayConnect.SWITCH_DEVICE_TO_REQCAPUPDATE);
            return;
        }

        // CACDF-67566 incorretly update the mLinkDevice,
        // DM request capablity of another device When session connected.
        if (mStateMachine.getCurState() == mStateMachine.mIdleState) {
            mLinkDevice = linkDevice;
            mStateMachine.sendMessage(CarPlayConnect.REQ_UPDATE_WIRELESS_CAPABILITY);
        }
    }

    /**
     * This method is used to notify that rfcomm is connected.
     *
     * @param bluetoothSocket The remote bluetooth socket.
     */
    public void updateWirelessSocket(BluetoothSocket bluetoothSocket) {
        BluetoothDevice targetBtDev = null;
        if (mLinkDevice != null) {
            targetBtDev = mLinkDevice.getBluetoothDevice();
        }

        mCarPlayTransport.updateWirelessSocket(bluetoothSocket, targetBtDev);
        int status = mCarPlayTransport.open(CarPlayTransport.CARPLAY_TRANSPORT_BT);
        if (status == TRANSPORT_OPEN_FAIL) {
            LogUtil.info(TAG, "TRANSPORT_OPEN_FAIL");
            onSessionEstablishFailed();
        }
    }

    /**
     * CACDF-35463 block iap access before iap inited ok.
     * This used to check if wifi iap session inited ok.
     */
    public boolean checkIsWifiIapSessionAvailable() {
        if (mStateMachine.getCurState() != mStateMachine.mSessionEstablishedState) {
            LogUtil.info(TAG, "checkIsWifiIapSessionAvailable cp not connected");
            return false;
        }

        return mIsWifiIapSessionAvailable;
    }

    /**
     * CACDF-35463 block iap access before iap inited ok.
     * This notify from IapService indicating iap session inited ok.
     *
     * @param transportMode 0:usb, 1:bt, 2:wifi.
     */
    public void notifyIapInitStatus(int transportMode) {
        LogUtil.info(TAG, "notifyIapInitStatus transportMode = " + transportMode);

        if (transportMode == IpodIapConst.TransportMode.TRANSPORT_MODE_WIFI) {
            mIsWifiIapSessionAvailable = true;
            // CACAQ-15498, check and set CarPlay device Handle to Ipod 
            // if last Source is CarPlay.
            mManager.checkAndSendDeviceHandleToIpod();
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

        if (mLinkDevice.getDeviceHandle() == -1) {
            //CACDF-163134
            //For the same device, "connect" is started quickly after "requestCapa",
            //and the value of "mLinkDevice.getDeviceHandle()" is not updated,
            //resulting in failure to update the capability.
            if (mLastLinkDevice != null && mLastLinkDevice.getBluetoothDevice() != null
                && deviceHandle == mLastLinkDevice.getDeviceHandle()
                && mLinkDevice.getBluetoothDevice() != null
                && mLastLinkDevice.getBluetoothDevice().getAddress()
                .equals(mLinkDevice.getBluetoothDevice().getAddress())) {
                LogUtil.info(TAG, "notifyWirelessCapabilityUpdated is same device.");
            } else {
                return false;
            }
        } else if (deviceHandle != mLinkDevice.getDeviceHandle()) {
            return false;
        }

        if (mStateMachine.getCurState() == mStateMachine.mIapAuthForWirelessCapabilityState) {
            mStateMachine.sendMessage(CarPlayConnect.WIRELESS_CAPABILITY_UPDATED, capability);
        } else {
            // CACDF-29512.
            // notify wifi cap updated forcely even not in wifi cap update process.
            mManager.notifyWirelessCarPlayCapabilityForceUpdated(mLinkDevice, capability);

            if ((capability == 0)
                && (mStateMachine.getCurState() == mStateMachine.mSessionEstablishedState)) {
                // CACDF-59946 disconnect cp when wireless cp not supported reported.
                // the not supported notification will clear capability in DM,
                // letting to DM do not disconnect cp when user delete the device from device list.
                disconnect(mLinkDevice, true, StatusConst.ConnectErrorCode.INVALID_CODE);
            }
        }
        return true;
    }

    /**
     * Notify< Wi-Fi is connected with iPhone or Android Phone>
     * Wi-Fi is connected/disconnected with iPhone or Android Phone.
     *
     * @param mac    The mac address of the connected/disconnected WiFi device.
     * @param status 1 - connected, 0 - disconnected.
     * @param txMac  can be HU's MAC or telephone's MAC.
     * @param reason of disconnecting from a local hotspot. The values can be
     * {@link Constants.DISCONNECT_REASON_OOR} or {@link Constants.DISCONNECT_REASON_DISASSOCIATION}
     */
    public void notifyWifiConnectStatus(String mac, int status, String txMac, int reason) {
        LogUtil.info(TAG, "notifyWifiConnectStatus mac = " + (mac != null)
                + " mIPhoneWiFiMac = " + (mIPhoneWiFiMac != null));
        if ((mac != null) && (mIPhoneWiFiMac != null)) {

            byte[] macBytes = new byte[WIFI_MAC_ADDR_BYTE_LEN];
            String [] strArr = mac.split(":");

            for (int i = 0; i < strArr.length; i++) {
                int value = Integer.parseInt(strArr[i], WIFI_MAC_ADDR_STR_LEN);
                macBytes[i] = (byte)value;
            }

            LogUtil.info(TAG, "notifyWifiConnectStatus macBytes = " + Arrays.toString(macBytes)
                + " status = " + status
                + " mIPhoneWiFiMac = " + Arrays.toString(mIPhoneWiFiMac));

            if (Arrays.equals(macBytes, mIPhoneWiFiMac)
                && (status == WIFI_DISCONNECTED)) {
                LogUtil.info(TAG, "notifyWifiConnectStatus CarPlay device disconnected");
                mManager.quitCarPlayDisplayActivity(mLinkDevice);
                // CACDF-31100.
                // Need notify DEACTIVATING before starting disconnect.
                if (isConnected()) {
                    // CACAQ-19055.
                    /*if (mac.equals(txMac)) {
                        // Disconnect by iPhone.
                        LogUtil.info(TAG, "wifi disconnected by iPhone");
                        mManager.onCarPlayDeviceStatusChanged(mLinkDevice,
                            DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATING,
                            DeviceMirrorConst.LinkErrorCode.ERROR_USER_SELECT_DISCONNECT);
                    } else {
                        // Disconnect from HU.
                        // or
                        // Disconnect by out of range,or unexpected disconnect.
                        mManager.onCarPlayDeviceStatusChanged(mLinkDevice,
                            DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATING,
                            DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);
                    }*/
                    // CACDF-146704 This is temporary solution，not to set "ERROR_USER_SELECT_DISCONNECT".
                    LogUtil.info(TAG, "wifi disconnected notify");
                    mManager.onCarPlayDeviceStatusChanged(mLinkDevice,
                        DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATING,
                        DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);

                }
                mIsDeactivatingNotified = true;

                mStateMachine.sendMessage(CarPlayConnect.DISCONNECT, false);
            }
        }
    }

    /**
     * device wifi mac notification.
     */
    public void onCpClientMacAddrRecv(byte[] wifiMac) {
        LogUtil.info(TAG, "onCpClientMacAddrRecv, wifiMac = " + Arrays.toString(wifiMac));
        mIPhoneWiFiMac = wifiMac;
    }

    /**
     * Update usb serial number after wireless carplay connect.
     *
     * @param serialNumber usb serial number
     */
    public void updateSerialNumber(String serialNumber) {
        mSerialNumber = serialNumber;

        // CACAQ-10956.
        // Notify popup cp session starting.
        // If user touch Enable CarPlay before starting connection.
        // Also record it, in connection again, the popup will not shown.
        if (mLinkDevice != null) {
            mManager.saveFirstConnectVauleForWirelessCp(mLinkDevice.getDeviceId());
        }
        mManager.notifyPopupCpSessionStarting();
        mIsWirelessCpConfirmed = true;
    }

    /**
     * Update usb serial number after wireless carplay connect.
     *
     */
    public String getSerialNumber() {
        return mSerialNumber;
    }

    /**
     * Get the Wi-Fi mac address of MD.
     */
    public byte[] getWifiMacOfMd() {
        return mIPhoneWiFiMac;
    }

    /**
     * Check if cp session established failed.
     */
    public boolean checkCpSessionFailed() {
        LogUtil.info(TAG, "checkCpSessionFailed, currentState="
            + mStateMachine.getCurState().getName());

        if (mStateMachine.getCurState() == mStateMachine.mSessionConnectingState) {
            return true;
        }
        return false;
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
     * notify iap over wifi completed.
     *
     */
    public void notifyIapOverWiFiCompled() {
        mStateMachine.notifyIapOverWiFiCompled();
    }

    /**
     * onSessionEstablished CarPlayNativeCallback will call this event.
     */
    public void onSessionEstablished(boolean needShow, byte[] wifiMac) {
        LogUtil.info(TAG, "onSessionEstablished, wifiMac = " + Arrays.toString(wifiMac));
        // mIPhoneWiFiMac = wifiMac;
        setSessionStopStatus(false);
        mStateMachine.sendMessage(CarPlayConnect.SESSION_ESTABLISH_SUCCESS, needShow);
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
        LogUtil.info(TAG, "onSessionClosed mIsDeactivatingNotified:" + mIsDeactivatingNotified
            + " mConnectCancelled:" + mConnectCancelled);
        if (mStateMachine.getCurState() == mStateMachine.mIdleState) {
            setSessionStopStatus(false);
            return ;
        }

        // CACDF-74273, add release WindowManager surface timing.
        // If session closed immediately after session established, surface may keep showing.
        mManager.hideWinMgrSurface();

        if (!mIsDeactivatingNotified && !mConnectCancelled && !mIsSessionStopping) {
            // CACDF-31100.
            // Need notify DEACTIVATING before starting disconnect.
            // if wifi carplay disconnected abnormal.
            mManager.onCarPlayDeviceStatusChanged(mLinkDevice,
                DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATING,
                DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);
        }

        mStateMachine.sendMessage(CarPlayConnect.SESSION_CLOSED);
        setSessionStopStatus(false);
    }

    /**
     * onSessionAbort CarPlayNativeCallback will call this event.
     * failsafe for CACDF-25392.
     */
    public void onSessionAbort() {
        mStateMachine.sendMessage(CarPlayConnect.SESSION_ABORT);
    }

    /**
     * session timeout because of bonjourA timeout.
     */
    public void onSessionBonjourTimeout() {
        LogUtil.info(TAG, "onSessionBonjourTimeout, currentState="
            + mStateMachine.getCurState().getName());

        if (mStateMachine.getCurState() == mStateMachine.mSessionConnectingState) {
            // when the timeout occur, wireless cp connect may already stopped.
            mManager.forceResetAp(mLinkDevice);
        }
    }

    /**
     * Stop the CarPlay session by reset Ap.
     */
    public void stopSessionByResetAp(DeviceMirrorDevice linkDevice) {
        mManager.forceResetAp(linkDevice);
        setSessionStopStatus(true);
        SystemClock.sleep(WAIT_TIME_SESSION_STOP);
    }

    /**
     * Set the status of session stop.
     * @param isStopping true is stopping, false is stopped.
     */
    public void setSessionStopStatus(boolean isStopping) {
        mIsSessionStopping = isStopping;
    }
}

