/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CarPlayWiFiCapUpdate.java
/// @brief    CarPlayWiFiCapUpdate.
/// @details  CarPlayWiFiCapUpdate.
/// @version 1.0
/// @author  chaoyankai
/// @date    2018-12-31
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-12-31               chaoyankai         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp.connect;


import android.os.Message;
import android.os.Looper;
import android.os.HandlerThread;
import com.android.internal.util.State;
import com.android.internal.util.IState;
import com.android.internal.util.StateMachine;
import android.bluetooth.BluetoothSocket;
import android.bluetooth.BluetoothDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CpConst;


import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.IpodIapConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.ipod.IapController;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CarPlayStack;

import com.mitsubishielectric.ahu.appservice.smartprojection.cp.CarPlayManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.transport.CarPlayTransport;


public class CarPlayWiFiCapUpdate {

    private static final String TAG = "CarPlayWiFiCapUpdate";

    private static final int TRANSPORT_OPEN_FAIL = -1;

    private static final int CARPLAY_CAPABLITY_SUCCESS_CODE = 1;
    private static final int IAP_SUCCESS_CODE = 2;
    private static final int WIFI_SEND_SUCCESS_CODE = 4;
    private static final int BT_IAP_DEINIT_CODE = 7;

    private WiFiCapUpdateStateMachine mStateMachine;
    private CarPlayManager mManager;
    private CarPlayIapSessionManager mIapSessionManager;
    private DeviceMirrorDevice mLinkDevice;
    private CarPlayTransport mCarPlayTransport;

    private int mBtStatus;

    /**
     * Construct this is construct function of the class.
     *
     * @param manager is callback handler from manager module
     */
    public CarPlayWiFiCapUpdate(CarPlayManager manager,
        CarPlayIapSessionManager iapSessionManager) {

        mManager = manager;

        mIapSessionManager = iapSessionManager;

        mCarPlayTransport = CarPlayTransport.getInstance();

        HandlerThread wifiCapUpdateThread = new HandlerThread("CarPlayWiFiCapUpdate");
        wifiCapUpdateThread.start();
        mStateMachine = new WiFiCapUpdateStateMachine(TAG, wifiCapUpdateThread.getLooper());
        mStateMachine.start();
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

    private class WiFiCapUpdateStateMachine extends StateMachine {

        WiFiCapUpdateStateMachine(String name, Looper looper) {
            super(name, looper);

            addState(mIdleState);
            addState(mIapAuthForWirelessCapabilityState);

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

        private CarPlayStack mStack = CarPlayStack.getInstance();

        private IState mCurState = mIdleState;

        class IdleState extends State {
            @Override
            public void enter() {
                mCurState = mIdleState;
                LogUtil.info(TAG, "IdleState enter");
                mBtStatus = 0;
                // mCarPlayTransport.close(CarPlayTransport.CARPLAY_TRANSPORT_BT);
                // mCarPlayTransport.close(CarPlayTransport.CARPLAY_TRANSPORT_WIFI);
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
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

                int ret = mIapSessionManager.startIapInit(mLinkDevice, CarPlayConnect.IAP_SESSION_TYPE_BT,
                    false);
                if (ret == CpConst.ABORT_ERROR_CODE) {
                    transitionTo(mIdleState);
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
                        // notifyWirelessCapabilityUpdated(message.arg1);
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
                    case CarPlayConnect.IAP2_AUTH_FAILED: {
                        mBtStatus = BT_IAP_DEINIT_CODE;
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnect.BLUETOOTH_SESSION_INFO_COMPLETED: {
                        LogUtil.info(TAG, "BLUETOOTH_SESSION_INFO_COMPLETED");
                        mBtStatus = mBtStatus | WIFI_SEND_SUCCESS_CODE;
                        LogUtil.info(TAG,"mBtStatus:" + mBtStatus);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnect.DISCONNECT: {
                        mBtStatus = BT_IAP_DEINIT_CODE;
                        retVal = HANDLED;
                        break;
                    }
                    default:
                        retVal = NOT_HANDLED;
                        break;
                }

                if (mBtStatus == BT_IAP_DEINIT_CODE
                        || mBtStatus == (CARPLAY_CAPABLITY_SUCCESS_CODE | IAP_SUCCESS_CODE)) {

                    mIapSessionManager.startIapDeinit(mLinkDevice,
                        CarPlayConnect.IAP_SESSION_TYPE_BT, null);
                    transitionTo(mIdleState);
                    LogUtil.info(TAG,"notifyWirelessCapabilityUpdated wirelessCap="
                        + wirelessCap);
                    notifyWirelessCapabilityUpdated(wirelessCap);
                }
                return retVal;
            }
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
     * This method is used to indicate bt link disconnected.
     */
    public void btDisConnect(BluetoothDevice btDev) {
        LogUtil.info(TAG, "btDisConnect, currentState="
            + mStateMachine.getCurState().getName());
        mStateMachine.sendMessage(CarPlayConnect.DISCONNECT);
    }

    /**
     * This method is used to update wireless capability, iap2 auth is need.
     *
     */
    public void reqUpdateWirelessCapability(DeviceMirrorDevice linkDevice) {
        LogUtil.info(TAG, "reqUpdateWirelessCapability, currentState="
            + mStateMachine.getCurState().getName());

        LogUtil.info(TAG, "reqUpdateWirelessCapability, mBluetoothDevice.isConnected() = "
            + linkDevice.getBluetoothDevice().isConnected());
        if (!linkDevice.getBluetoothDevice().isConnected()) {
            return;
        }

        mLinkDevice = linkDevice;
        //mStateMachine.sendMessage(CarPlayConnect.REQ_UPDATE_WIRELESS_CAPABILITY);

        mStateMachine.notifyWirelessCapabilityUpdated(1);
    }

    /**
     * This method is used to notify that rfcomm is connected.
     *
     * @param bluetoothSocket The remote bluetooth socket.
     */
    public void updateWirelessSocket(BluetoothSocket bluetoothSocket) {
        // not use.
        //mCarPlayTransport.updateWirelessSocket(bluetoothSocket);
        int status = mCarPlayTransport.open(CarPlayTransport.CARPLAY_TRANSPORT_BT);
        if (status == TRANSPORT_OPEN_FAIL) {
            LogUtil.info(TAG, "TRANSPORT_OPEN_FAIL");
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
     * IapLib notify wireless capability status.
     *
     * @param capability indicates wifi capability.
     */
    public void notifyWirelessCapabilityUpdated(int capability) {
        LogUtil.info(TAG, "notifyWirelessCapabilityUpdated capability =" + capability);

        mStateMachine.sendMessage(CarPlayConnect.WIRELESS_CAPABILITY_UPDATED, capability);
    }

    /**
     * This notify from IapService indicating bt session completed.
     */
    public void btSessionCompleted() {
        LogUtil.info(TAG, "notifyWirelessCapabilityUpdated btSessionCompleted");

        mStateMachine.sendMessage(CarPlayConnect.BLUETOOTH_SESSION_INFO_COMPLETED);
    }
}

