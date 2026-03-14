/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CarPlayConnectManager.java
/// @brief    CarPlayConnectManager.
/// @details  CarPlayConnectManager.
/// @version 1.0
/// @author  linwanyu
/// @date    2021-04-22
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2021-04-22               linwanyu         Create.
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
import android.content.SharedPreferences;
import android.content.Context;
import android.bluetooth.BluetoothDevice;
import android.hardware.usb.UsbDevice;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.IpodIapConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.StatusConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.ipod.IapController;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CarPlayStack;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.resourcemanager.CarPlayLastUserMode;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CpConst;
import com.mitsubishielectric.ahu.android.carplay.CarPlayClient;
import com.mitsubishielectric.ahu.android.carplay.CarPlay;

import com.mitsubishielectric.ahu.appservice.smartprojection.cp.CarPlayManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.transport.CarPlayTransport;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CarPlayStackCmdHandler;

import java.util.Arrays;

import java.util.Timer;
import java.util.TimerTask;
import java.util.HashMap;
import java.util.Map;

/*
 *CarPlayConnectManager states.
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
 *                        WaitingCarPlayCapability
 *                       ------------------
 *                             /  \
 *                            /    \mStartCarPlaySession
 *     -> CarPlayCapability  /      \   <- CarPlayAvailabilty
 *                          /        \
 *     ----------------------      --------------------------------------
 *     DobubleCheckDevice                   ConnectionWithIap
 *     ----------------------      --------------------------------------
 *                        \                                           |
 *                         \                                          |
 *     -> Check device in   \                                         |
 *       local device list   \                                        |
 *                           /\                                       |
 *                  -> Yes  /  \  <- No                               |
 *                         /    \ <- CarPlayAvailabilty               |
 *     ----------------------  ---------------------------            |
 *     ConnectionWithBonjour        ConnectionWithIap                 |
 *     ----------------------  ---------------------------            |
 *                       |                 |                          |
 *      Client Connected |                 |                          |
 *                    -> |                 | <-  Session Started   -> |
 *                       |                 |                          |
 *              --------------------------------------------------------------
 *                                    Connecting
 *              --------------------------------------------------------------
 *                                     |
 *                   Disconnect  ->    |
 *                                     |
 *                                     |
 *              ------------------------------------------------
 *                                    IdleState
 *              ------------------------------------------------
 */


public class CarPlayConnectManager {

    private static final String TAG = "CarPlayConnectManager";

    public static final int CONNECT = 0x01;
    public static final int DISCONNECT = 0x02;
    public static final int CARPLAYCAPABILITY = 0x03;
    public static final int CARPLAYAVAILABILTY = 0x04;
    public static final int CLIENT_CONNECTED = 0x05;
    public static final int CLIENT_UPDATED = 0x06;
    public static final int CLIENT_DISCONNECTED = 0x07;
    public static final int SESSION_START = 0x08;
    public static final int SESSION_STOP = 0x09;
    public static final int BTADDRESS_UPDATED  = 0x10;
    public static final int DELAY_CHECK  = 0x11;
    private static final String DEFAULT_VALUE = "nothing";
    public static final int CONNECTED_SAME_DEVICE  = 0x01;

    /**
     * The delay time to send message.
     */
    private static final long CARPLAY_DELAY_CHECK = 1000L * 3;

    private ConnectStateMachine mStateMachine;
    private DeviceMirrorDevice mLinkDevice;
    private CarPlayClient mClient;
    private Context mContext;
    private SharedPreferences mSharedPreferences;

    private String mSerialNumber = null;
    private String mBtMac = null;
    private boolean mIsClientConnected = false;
    private boolean mIsClientUpdated = false;
    private boolean mIsIapAuthSuccess = false;
    private String mDeviceBtAddress = null;
    private boolean mIsUsbconnected = false;
    private boolean mIsReceivedAvailable = false;

    private static final long WAIT_CARPLAYAVAILABILTY_COMMING = 1000;
    private static final int MAX_SAVED_DEVICE = 20;

    /**
     * CarPlayConnectManager.
     */
    public CarPlayConnectManager() {
        HandlerThread connectThread = new HandlerThread("CarPlayConnectManager");
        connectThread.start();
        mStateMachine = new ConnectStateMachine(TAG, connectThread.getLooper());
        mStateMachine.start();
        mClient = null;
        mLinkDevice = null;
    }

    /**
     * init.
     */
    public void init(Context context) {
        mContext = context;
        mSharedPreferences = mContext.getSharedPreferences("cpConnectionManager", Context.MODE_PRIVATE);
    }

    /**
     * connect.
     */
    public void connect(DeviceMirrorDevice device) {
        LogUtil.info(TAG, "connect, device currentState="
            + mStateMachine.getCurState().getName());
        int isSameDeviceConnected = checkConnectSameDevice(device);
        mStateMachine.sendMessage(CarPlayConnectManager.CONNECT, isSameDeviceConnected);
        mLinkDevice = device;
    }

    /**
     * Check if Connect Same Device.
     */
    private int checkConnectSameDevice(DeviceMirrorDevice device) {
        LogUtil.info(TAG, "checkConnectSameDevice, linkType ="
            + device.getLinkType() + " DeviceId: " + device.getDeviceId());
        if (mLinkDevice == null) {
            return CONNECTED_SAME_DEVICE;
        } else if ((device.getLinkType() == mLinkDevice.getLinkType())
            && (device.getDeviceId() == mLinkDevice.getDeviceId())) {
            return CONNECTED_SAME_DEVICE;
        }
        return 0;
    }

    /**
     * Sync Connection Idle Status.
     */
    public void syncConnectionIdleStatus(int linkType, DeviceMirrorDevice device) {
        LogUtil.info(TAG, "syncConnectionIdleStatus, linkType=" + linkType);
        boolean clearStatus = false;
        if (mStateMachine.getCurState() == mStateMachine.mIdleState) {
            return;
        }
        if (device == null) {
            if (mLinkDevice == null) {
                if (linkType == DeviceMirrorConst.DeviceMirrorType
                            .DEVICE_MIRROR_TYPE_WIRELESS.ordinal()
                    && !CarPlayConnect.getInstance().isUsbActived()) {
                    clearStatus = true;
                } else if (linkType == DeviceMirrorConst.DeviceMirrorType
                            .DEVICE_MIRROR_TYPE_WIRE.ordinal()
                    && !CarPlayConnect.getInstance().isWiFiActived()) {
                    clearStatus = true;
                }
            } else if (mLinkDevice.getLinkType() == linkType) {
                clearStatus = true;
            }
        } else if (checkConnectSameDevice(device) == CONNECTED_SAME_DEVICE) {
            clearStatus = true;
        }
        if (clearStatus) {
            mStateMachine.sendMessage(CarPlayConnectManager.DISCONNECT);
        }
    }

    /**
     * disconnect.
     */
    public void disconnect(DeviceMirrorDevice device) {
        LogUtil.info(TAG, "disconnect, currentState="
            + mStateMachine.getCurState().getName());
        mLinkDevice = null;
        mStateMachine.sendMessage(CarPlayConnectManager.DISCONNECT);
    }

    /**
     * notify CarPlay Capability Updated.
     */
    public void notifyCarPlayCapabilityUpdated(int deviceHandle, int capability) {
        mLinkDevice = CarPlayConnect.getInstance().getLinkDevice();
        LogUtil.info(TAG, "notifyCarPlayCapabilityUpdated, currentState="
                + mStateMachine.getCurState().getName() + "deviceHandle"
                + deviceHandle + "curdevice" + mLinkDevice.getDeviceHandle());
        if (deviceHandle == mLinkDevice.getDeviceHandle()) {
            mStateMachine.sendMessage(CarPlayConnectManager.CARPLAYCAPABILITY,
                    deviceHandle, capability);
        }
    }

    /**
     * notify CarPlay Availabilty Updated.
     */
    public void notifyCarPlayAvailabiltyUpdated(int deviceHandle,
        int capability, boolean isUsbCapabilty) {
        LogUtil.info(TAG, "notifyCarPlayAvailabiltyUpdated, currentState="
            + mStateMachine.getCurState().getName() + " isUsbCapabilty: " + isUsbCapabilty);
        if ((isUsbCapabilty &&  CarPlayConnect.getInstance().isUsbActived())
            || (!isUsbCapabilty &&  CarPlayConnect.getInstance().isWiFiActived())) {
            mIsUsbconnected = isUsbCapabilty;
            mStateMachine.sendMessage(CarPlayConnectManager.CARPLAYAVAILABILTY,
                deviceHandle, capability);
        }
        mLinkDevice = CarPlayConnect.getInstance().getLinkDevice();
    }

    /**
     * on Client Notification.
     */
    public void onClientNotification(int notification, CarPlayClient client) {
        LogUtil.info(TAG, "onClientNotification, currentState="
            + mStateMachine.getCurState().getName());
        if (!isConnectedDeviceReceived(client)) {
            return;
        }
        switch (notification) {
            case CarPlay.CLIENT_CONNECTED://1
                mStateMachine.sendMessage(CarPlayConnectManager.CLIENT_CONNECTED);
                mClient = client;
                break;
            case CarPlay.CLIENT_DISCONNECTED://2
                mStateMachine.sendMessage(CarPlayConnectManager.CLIENT_DISCONNECTED);
                mClient = null;
                break;
            case CarPlay.CLIENT_UPDATE://3
                mStateMachine.sendMessage(CarPlayConnectManager.CLIENT_UPDATED);
                mClient = client;
                break;
            case CarPlay.CLIENT_SESSION_STOPPED://5
                mStateMachine.sendMessage(CarPlayConnectManager.SESSION_STOP);
                mClient = null;
                break;
            default:
                break;
        }
    }

    /**
     * BT CarPlay Addr Updated.
     */
    public void btCarPlayAddrUpdated(String btAddr) {
        LogUtil.info(TAG, "btCarPlayAddrUpdated, currentState="
            + mStateMachine.getCurState().getName());
        mDeviceBtAddress = btAddr;
        mStateMachine.sendMessage(CarPlayConnectManager.BTADDRESS_UPDATED);
    }

    /**
     * Check Device in Device List or not.
     */
    public boolean checkInDeviceList() {
        getLinkDeviceInfo();
        boolean isInDeviceList = false;
        String secondValue = DEFAULT_VALUE;
        if (mSerialNumber != null || mBtMac != null) {
            LogUtil.info(TAG, "checkInDeviceList start");
            if (mBtMac != null) {
                secondValue = mSharedPreferences.getString(mBtMac, DEFAULT_VALUE);
                LogUtil.info(TAG, "checkInDeviceList secondValue: " + secondValue);
                if (mSerialNumber != null && secondValue != mSerialNumber) {
                    LogUtil.info(TAG, "checkInDeviceList mSerialNumber "
                        + mSerialNumber + " secondValue " + secondValue);
                    String tmpValue = mSharedPreferences.getString(mSerialNumber, DEFAULT_VALUE);
                    if (tmpValue != DEFAULT_VALUE) {
                        SharedPreferences.Editor edit = mSharedPreferences.edit();
                        edit.remove(mSerialNumber);
                        edit.remove(mBtMac);
                        edit.apply();
                        LogUtil.info(TAG, "checkInDeviceList saveDeviceToDeviceList");
                        saveDeviceToDeviceList();
                    }
                }
            } else {
                secondValue = mSharedPreferences.getString(mSerialNumber, DEFAULT_VALUE);
            }
        }
        if (secondValue != DEFAULT_VALUE) {
            isInDeviceList = true;
        }
        LogUtil.info(TAG, "checkInDeviceList, isInDeviceList=" + isInDeviceList);
        return isInDeviceList;
    }

    /**
     * Save Device to Device List.
     */
    public void getCountOfSavedDeviceAndDeleteIfFull() {
        int count = 0;
        Map<String,String> map=(Map<String, String>)mSharedPreferences.getAll();
        for (Map.Entry<String, String> entry : map.entrySet()) {
            LogUtil.info(TAG, "getCountOfSavedDevice key"+ entry.getKey() + " value:"+ entry.getValue());
            ++count;
            if (count >= MAX_SAVED_DEVICE) {
                deleteDeviceBasedKey(entry.getKey());
            }
        }
        LogUtil.info(TAG, "getCountOfSavedDevice count"+ count);
    }

    /**
     * Delete Device Based Key.
     */
    public void deleteDeviceBasedKey(String key) {
        LogUtil.info(TAG, "deleteDeviceBasedKey ");
        String secondValue = mSharedPreferences.getString(key, DEFAULT_VALUE);
        SharedPreferences.Editor edit = mSharedPreferences.edit();
        edit.remove(key);
        edit.remove(secondValue);
        edit.apply();
    }

    /**
     * Save Device to Device List.
     */
    public void saveDeviceToDeviceList() {
        LogUtil.info(TAG, "saveDeviceToDeviceList enter");
        getCountOfSavedDeviceAndDeleteIfFull();
        getLinkDeviceInfo();
        String firstValue = null;
        String secondValue = "default";
        if (mBtMac != null) {
            firstValue = mBtMac;
            if (mSerialNumber != null) {
                LogUtil.info(TAG, "saveDeviceToDeviceList mSerialNumber " + mSerialNumber);
                secondValue = mSerialNumber;
            }
        } else if (mSerialNumber != null) {
            firstValue = mSerialNumber;
        }

        if (firstValue != null) {
            SharedPreferences.Editor edit = mSharedPreferences.edit();
            edit.putString(firstValue, secondValue);
            edit.apply();
            LogUtil.info(TAG, "saveDeviceToDeviceList firstValue: "
                + firstValue + "secondValue: " + secondValue);
        }
    }

    /**
     * Delete Device From Device List.
     */
    private void deleteDeviceFromDeviceList() {
        LogUtil.info(TAG, "deleteDeviceFromDeviceList enter");
        getLinkDeviceInfo();
        String secondValue = "default";
        if (mBtMac != null) {
            LogUtil.info(TAG, "deleteDeviceFromDeviceList delete based bt address");
            deleteDeviceBasedKey(mBtMac);
        } else if (mSerialNumber != null) {
            LogUtil.info(TAG, "deleteDeviceFromDeviceList delete based SerialNumber");
            deleteDeviceBasedKey(mSerialNumber);
        }
    }

    /**
     * Get Link Device Info.
     */
    private void getLinkDeviceInfo() {
        if (CarPlayConnect.getInstance().isUsbActived() && mLinkDevice != null) {
            UsbDevice usbDevice = mLinkDevice.getUsbDevice();
            if (usbDevice != null) {
                mSerialNumber = usbDevice.getSerialNumber();
            }
        } else if (mLinkDevice != null) {
            BluetoothDevice bluetoothDevice = mLinkDevice.getBluetoothDevice();
            if (bluetoothDevice != null) {
                mBtMac = bluetoothDevice.getAddress();
            }
            mSerialNumber = CarPlayConnect.getInstance().getSerialNumber();
        }
        LogUtil.info(TAG, "getLinkDeviceInfo, mSerialNumber= " + mSerialNumber
            + " mBtMac= " + mBtMac);
    }

    /**
     * Check if connected device send notification when received client notification.
     * @return true if connected device send notification to HU, false otherwise.
     */
    public boolean isConnectedDeviceReceived(CarPlayClient client) {
        boolean isUsbActive = CarPlayConnect.getInstance().isUsbActived();
        LogUtil.info(TAG, "isConnectedDeviceReceived, isUsbActive: " + isUsbActive
            + " mType : " + client.mType);
        if (CarPlay.CLIENTTYPE_USB == client.mType && isUsbActive) {
            return true;
        } else if (CarPlay.CLIENTTYPE_WIFI == client.mType && !isUsbActive) {
            DeviceMirrorDevice linkDevice = CarPlayConnect.getInstance().getConnectedDevice();
            if (linkDevice != null) {
                BluetoothDevice bluetoothDevice = linkDevice.getBluetoothDevice();
                if (bluetoothDevice != null) {
                    mBtMac = bluetoothDevice.getAddress();
                    return CarPlayStack.getInstance().isSameBtAddr(mBtMac, client);
                }
            }
        }
        return false;
    }

    /**
     * Clear Connect Device Info.
     */
    public void clearConnectDeviceInfo() {
        mIsClientConnected = false;
        mIsClientUpdated = false;
        mDeviceBtAddress = null;
        mIsIapAuthSuccess = false;
        mIsUsbconnected  = false;
        mIsReceivedAvailable = false;
    }

    private class ConnectStateMachine extends StateMachine {

        ConnectStateMachine(String name, Looper looper) {
            super(name, looper);

            addState(mIdleState);
            addState(mWaitingCarPlayConnectState);
            addState(mDobubleCheckDeviceState);
            addState(mConnectionWithBonjourState);
            addState(mConnectionWithIapState);
            addState(mConnectingState);

            setInitialState(mIdleState);
        }

        /**
         * Idle state.
         * No device insert in this state.
         */
        private IdleState mIdleState = new IdleState();

        private WaitingCarPlayConnectState  mWaitingCarPlayConnectState
            = new WaitingCarPlayConnectState();

        private DobubleCheckDeviceState  mDobubleCheckDeviceState
            = new DobubleCheckDeviceState();

        private ConnectionWithBonjourState mConnectionWithBonjourState
            = new ConnectionWithBonjourState();

        private ConnectionWithIapState mConnectionWithIapState
            = new ConnectionWithIapState();

        private ConnectingState mConnectingState
            = new ConnectingState();

        private IState mCurState = mIdleState;

        class IdleState extends State {
            @Override
            public void enter() {
                mCurState = mIdleState;
                LogUtil.info(TAG, "IdleState enter");
                mSerialNumber = null;
                mBtMac = null;
                clearConnectDeviceInfo();
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal = NOT_HANDLED;
                switch (message.what) {
                    case CarPlayConnectManager.CONNECT: {
                        transitionTo(mDobubleCheckDeviceState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnectManager.CARPLAYCAPABILITY: {
                        LogUtil.info(TAG, "CARPLAYCAPABILITY capability:" + message.arg2);
                        int deviceHandle = message.arg1;
                        int carplayCap = message.arg2;
                        if (carplayCap == 0) {
                            transitionTo(mIdleState);
                        } else {
                            transitionTo(mWaitingCarPlayConnectState);
                        }
                        CarPlayConnect.getInstance().notifyWirelessCapabilityUpdated(
                            deviceHandle, carplayCap);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnectManager.CARPLAYAVAILABILTY: {
                        LogUtil.info(TAG, "CARPLAYAVAILABILTY availablity:" + message.arg2);
                        int deviceHandle = message.arg1;
                        int carplayCap = message.arg2;
                        if (carplayCap == 0) {
                            transitionTo(mIdleState);
                        } else {
                            mIsReceivedAvailable = true;
                            transitionTo(mWaitingCarPlayConnectState);
                        }
                        CarPlayConnect.getInstance().notifyWirelessCapabilityUpdated(
                            deviceHandle, carplayCap);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnectManager.CLIENT_CONNECTED: {
                        mIsClientConnected = true;
                        retVal = NOT_HANDLED;
                        break;
                    }
                    case CarPlayConnectManager.CLIENT_UPDATED: {
                        mIsClientUpdated = true;
                        retVal = NOT_HANDLED;
                        break;
                    }
                    default:
                        LogUtil.info(TAG, "IdleState Message not handle");
                        retVal = NOT_HANDLED;
                        break;
                }
                return retVal;
            }
        }

        class WaitingCarPlayConnectState extends State {

            @Override
            public void enter() {
                mCurState = mWaitingCarPlayConnectState;
                LogUtil.info(TAG, "WaitingCarPlayConnectState enter ");
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal = NOT_HANDLED;
                switch (message.what) {
                    case CarPlayConnectManager.CONNECT: {
                        int isSameDeviceConnected = message.arg1;
                        LogUtil.info(TAG, "WaitingCarPlayConnectState isSameDeviceConnected: "
                            + isSameDeviceConnected);
                        if (isSameDeviceConnected != CONNECTED_SAME_DEVICE) {
                            clearConnectDeviceInfo();
                            transitionTo(mDobubleCheckDeviceState);
                            retVal = NOT_HANDLED;
                        } else {
                            if (mIsReceivedAvailable) {
                                transitionTo(mConnectionWithIapState);
                            } else {
                                transitionTo(mDobubleCheckDeviceState);
                            }
                            retVal = HANDLED;
                        }
                        break;
                    }
                    case CarPlayConnectManager.CARPLAYCAPABILITY: {
                        LogUtil.info(TAG, "CARPLAYCAPABILITY capability:" + message.arg2);
                        int deviceHandle = message.arg1;
                        int carplayCap = message.arg2;
                        transitionTo(mIdleState);
                        CarPlayConnect.getInstance().notifyWirelessCapabilityUpdated(
                            deviceHandle, carplayCap);
                        retVal = NOT_HANDLED;
                        break;
                    }
                    case CarPlayConnectManager.CARPLAYAVAILABILTY: {
                        LogUtil.info(TAG, "CARPLAYAVAILABILTY availablity:" + message.arg2);
                        int deviceHandle = message.arg1;
                        int carplayCap = message.arg2;
                        if (carplayCap == 0) {
                            transitionTo(mIdleState);
                        } else {
                            mIsReceivedAvailable = true;
                        }
                        CarPlayConnect.getInstance().notifyWirelessCapabilityUpdated(
                            deviceHandle, carplayCap);
                        retVal = NOT_HANDLED;
                        break;
                    }
                    case CarPlayConnectManager.DISCONNECT: {
                        transitionTo(mIdleState);
                        retVal = NOT_HANDLED;
                        break;
                    }
                    default:
                        retVal = NOT_HANDLED;
                        break;
                }
                return retVal;
            }
        }


        class DobubleCheckDeviceState extends State {

            @Override
            public void enter() {
                mCurState = mDobubleCheckDeviceState;
                if (mLinkDevice != null) {
                    if (checkInDeviceList()) {
                        transitionTo(mConnectionWithBonjourState);
                    }
                    LogUtil.info(TAG, "DobubleCheckDeviceState enter ");
                }
                if (!hasMessages(CarPlayConnectManager.DELAY_CHECK)) {
                    sendMessageDelayed(CarPlayConnectManager.DELAY_CHECK, CARPLAY_DELAY_CHECK);
                }
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal = NOT_HANDLED;
                switch (message.what) {
                    case CarPlayConnectManager.CARPLAYCAPABILITY: {
                        LogUtil.info(TAG, "CARPLAYCAPABILITY capability:" + message.arg2);
                        int deviceHandle = message.arg1;
                        int carplayCap = message.arg2;
                        if (carplayCap == 0) {
                            transitionTo(mIdleState);
                        } else {
                            sendMessageDelayed(CarPlayConnectManager.DELAY_CHECK, CARPLAY_DELAY_CHECK);
                        }
                        CarPlayConnect.getInstance().notifyWirelessCapabilityUpdated(
                            deviceHandle, carplayCap);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnectManager.CARPLAYAVAILABILTY: {
                        if (hasMessages(CarPlayConnectManager.DELAY_CHECK)) {
                            removeMessages(CarPlayConnectManager.DELAY_CHECK);
                        }
                        int carplayCap = message.arg2;
                        if (carplayCap == 0) {
                            transitionTo(mIdleState);
                        } else {
                            transitionTo(mConnectionWithIapState);
                        }
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnectManager.CONNECT: {
                        int isSameDeviceConnected = message.arg1;
                        LogUtil.info(TAG, "DobubleCheckDeviceState isSameDeviceConnected: "
                            + isSameDeviceConnected);
                        if (isSameDeviceConnected != CONNECTED_SAME_DEVICE) {
                            clearConnectDeviceInfo();
                            if (hasMessages(CarPlayConnectManager.DELAY_CHECK)) {
                                removeMessages(CarPlayConnectManager.DELAY_CHECK);
                            }
                            sendMessageDelayed(CarPlayConnectManager.DELAY_CHECK, CARPLAY_DELAY_CHECK);
                            retVal = NOT_HANDLED;
                        } else {
                            if ((mLinkDevice != null) && checkInDeviceList()) {
                                transitionTo(mConnectionWithBonjourState);
                            } else {
                                sendMessageDelayed(CarPlayConnectManager.DELAY_CHECK, CARPLAY_DELAY_CHECK);
                            }
                            retVal = HANDLED;
                        }
                        break;
                    }
                    case CarPlayConnectManager.DISCONNECT: {
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnectManager.CLIENT_CONNECTED: {
                        mIsClientConnected = true;
                        retVal = NOT_HANDLED;
                        break;
                    }
                    case CarPlayConnectManager.CLIENT_UPDATED: {
                        mIsClientUpdated = true;
                        retVal = NOT_HANDLED;
                        break;
                    }
                    case CarPlayConnectManager.BTADDRESS_UPDATED: {
                        LogUtil.info(TAG, "DobubleCheckDeviceState BTADDRESS_UPDATED");
                        mIsIapAuthSuccess = true;
                        retVal = NOT_HANDLED;
                        break;
                    }
                    case CarPlayConnectManager.DELAY_CHECK : {
                        LogUtil.info(TAG, "DobubleCheckDeviceState DELAY_CHECK ");
                        transitionTo(mConnectionWithBonjourState);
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

        class ConnectionWithBonjourState extends State {
            @Override
            public void enter() {
                mCurState = mConnectionWithBonjourState;
                LogUtil.info(TAG, "ConnectionWithBonjourState enter " + mIsIapAuthSuccess + " " + mIsClientConnected);
                if (mIsIapAuthSuccess && mDeviceBtAddress != null) {
                    LogUtil.info(TAG, "ConnectionWithBonjourState, btCarPlayAddrUpdated");
                    CarPlayStack.getInstance().btCarPlayAddrUpdated(mDeviceBtAddress);
                }
                if (mIsClientConnected) {
                    CarPlayStack.getInstance().onClientConnected(mClient);
                    transitionTo(mConnectingState);
                } else if (mIsClientUpdated) {
                    CarPlayStack.getInstance().onClientSessionUpdate(mClient);
                    transitionTo(mConnectingState);
                }
                saveDeviceToDeviceList();
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal = NOT_HANDLED;
                switch (message.what) {
                    case CarPlayConnectManager.CARPLAYCAPABILITY: {
                        LogUtil.info(TAG, "CARPLAYCAPABILITY capability:" + message.arg2);
                        int deviceHandle = message.arg1;
                        int carplayCap = message.arg2;
                        if (carplayCap == 0) {
                            transitionTo(mIdleState);
                        }
                        CarPlayConnect.getInstance().notifyWirelessCapabilityUpdated(
                            deviceHandle, carplayCap);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnectManager.DISCONNECT: {
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnectManager.CLIENT_CONNECTED: {
                        CarPlayStack.getInstance().onClientConnected(mClient);
                        transitionTo(mConnectingState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnectManager.CLIENT_UPDATED: {
                        CarPlayStack.getInstance().onClientSessionUpdate(mClient);
                        transitionTo(mConnectingState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnectManager.BTADDRESS_UPDATED: {
                        LogUtil.info(TAG, "ConnectionWithBonjourState BTADDRESS_UPDATED");
                        if (mDeviceBtAddress != null) {
                            CarPlayStack.getInstance().btCarPlayAddrUpdated(mDeviceBtAddress);
                        }
                        retVal = NOT_HANDLED;
                        break;
                    }
                    case CarPlayConnectManager.SESSION_START: {
                        transitionTo(mConnectingState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnectManager.SESSION_STOP: {
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnectManager.CARPLAYAVAILABILTY: {
                        LogUtil.info(TAG, "CARPLAYAVAILABILTY availablity:" + message.arg2);
                        int deviceHandle = message.arg1;
                        int carplayCap = message.arg2;
                        if (carplayCap == 0) {
                            transitionTo(mIdleState);
                        } else {
                            transitionTo(mConnectionWithIapState);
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
        }

        class ConnectionWithIapState extends State {
            @Override
            public void enter() {
                mCurState = mConnectionWithIapState;
                LogUtil.info(TAG, "ConnectionWithIapState enter");
                CarPlayConnect.getInstance().carPlayAvailabiltyUpdated(mIsUsbconnected);
                if (checkInDeviceList()) {
                    deleteDeviceFromDeviceList();
                }
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal = NOT_HANDLED;
                switch (message.what) {
                    case CarPlayConnectManager.DISCONNECT: {
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnectManager.SESSION_START: {
                        transitionTo(mConnectingState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnectManager.SESSION_STOP: {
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

        class ConnectingState extends State {
            @Override
            public void enter() {
                mCurState = mConnectingState;
                LogUtil.info(TAG, "ConnectingState enter");
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal = NOT_HANDLED;
                switch (message.what) {
                    case CarPlayConnectManager.CARPLAYCAPABILITY: {
                        LogUtil.info(TAG, "CARPLAYCAPABILITY capability:" + message.arg2);
                        int deviceHandle = message.arg1;
                        int carplayCap = message.arg2;
                        if (carplayCap == 0) {
                            transitionTo(mIdleState);
                        }
                        CarPlayConnect.getInstance().notifyWirelessCapabilityUpdated(
                            deviceHandle, carplayCap);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnectManager.DISCONNECT: {
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnectManager.CLIENT_CONNECTED: {
                        CarPlayStack.getInstance().onClientConnected(mClient);
                        retVal = NOT_HANDLED;
                        break;
                    }
                    case CarPlayConnectManager.BTADDRESS_UPDATED: {
                        LogUtil.info(TAG, "ConnectingState BTADDRESS_UPDATED");
                        if (mDeviceBtAddress != null) {
                            CarPlayStack.getInstance().btCarPlayAddrUpdated(mDeviceBtAddress);
                        }
                        retVal = NOT_HANDLED;
                        break;
                    }
                    case CarPlayConnectManager.SESSION_STOP: {
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case CarPlayConnectManager.CARPLAYAVAILABILTY: {
                        LogUtil.info(TAG, "CARPLAYAVAILABILTY availablity:" + message.arg2);
                        int deviceHandle = message.arg1;
                        int carplayCap = message.arg2;
                        if (carplayCap == 0) {
                            transitionTo(mIdleState);
                        } else {
                            transitionTo(mConnectionWithIapState);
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
        }

        public IState getCurState() {
            return mCurState;
        }
    }
}

