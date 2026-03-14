///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    CarPlayRfCommController.java
/// @brief   The class of RFCOMM controller.
/// @details Managers establishing RFCOMM connection and listens for connected
/// by Client bluetooth device.
/// @version 1.0
/// @author  chaoyankai
/// @date    2019-03-20
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2019-03-20                     chaoyankai                           Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth;


import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothServerSocket;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.os.SystemClock;
import android.os.ParcelUuid;
import android.text.TextUtils;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.LinkController;

import java.io.IOException;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import javax.annotation.Nullable;

/**
 * The class of RFCOMM controller.
 */

public class CarPlayRfCommController {

    private static final String TAG = "CarPlayRfCommController";

    private static final UUID KNOW_UUID_CARPLAY = UUID
        .fromString("fecacade-afde-cade-defa-cade00000000");
    // private static final UUID UUID_CARPLAY = UUID
    //     .fromString("d31fbf50-5d57-2797-a240-41cd484388ec");
    private static final UUID UUID_CARPLAY = UUID
        .fromString("ec884348-cd41-40a2-9727-575d50bf1fd3");
    private static final UUID UUID_IAP = UUID
        .fromString("00000000-deca-fade-deca-deafdecacafe");
    private static final UUID UUID_IAP_ACCESSARY = UUID
        .fromString("ffcacade-afde-cade-defa-cade00000000");

    private static final String IAP_NAME     = "IAP Bluetooth RFCOMM Device";
    private static final String CARPLAY_NAME = "CarPlay Bluetooth RFCOMM Device";

    private static final int RFCOMM_SOCKET_SLEEP_1000 = 1000;

    private BluetoothAdapter mBluetoothAdapter;
    /**
     * The bluetooth server socket.
     */
    private BluetoothServerSocket mServerSocket;
    /**
     * The connected bluetooth device.
     */
    private final Map<BluetoothDevice, BluetoothSocket> mConnectedIapDevices =
            new ConcurrentHashMap<>();

    private boolean mRunIapRfcommServer = false;
    private boolean mRunCarPlayRfcommServer = false;

    private BluetoothSocket mIapRfCommSocket;
    private BluetoothSocket mCarplayBtSocket = null;

    private IapRfcommServerThread     mIapRfcommServerThread = null;
    private CarPlayRfcommServerThread mCarPlayRfcommServerThread = null;

    private static final int RFCOMM_SOCKET_RETRY_MAXCNT = 10;

    private boolean mConnectFailed = false;
    private boolean mCancelConnect = false;
    private boolean mIsStartConnect = false;

    public  CarPlayRfCommController() {
        LogUtil.verbose(TAG, "CarPlayRfCommController construct!");
        mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
    }

    /**
     * Start CarPlayRfcommServerThread.
     */
    public void startRfcommServerThread() {
        LogUtil.verbose(TAG, "startCarPlayRfcommServerThread is invoke!");

        startIapRfcommServerThread();
        startCarPlayRfcommServerThread();
    }

    /**
     * Stop IAP RfcommServerThread.
     */
    public void startIapRfcommServerThread() {
        LogUtil.verbose(TAG, "startIapRfcommServerThread is invoke!");

        if (mIapRfcommServerThread != null) {
            stopIapRfcommServerThread();
        }
        mIapRfcommServerThread = new IapRfcommServerThread(mBluetoothAdapter);
        mRunIapRfcommServer = true;
        mIapRfcommServerThread.start();
    }

    /**
     * Stop RfcommServerThread.
     */
    public void startCarPlayRfcommServerThread() {
        LogUtil.verbose(TAG, "startCarPlayRfcommServerThread is invoke!");
        if (mCarPlayRfcommServerThread != null) {
            stopCarPlayRfcommServerThread();
        }

        mCarPlayRfcommServerThread = new CarPlayRfcommServerThread(mBluetoothAdapter);
        mRunCarPlayRfcommServer = true;
        mCarPlayRfcommServerThread.start();
    }

    /**
     * Stop IAP RfcommServerThread.
     */
    public void stopRfcommServerThread() {
        LogUtil.verbose(TAG, "stopRfcommServerThread is invoke!");
        stopIapRfcommServerThread();
        stopCarPlayRfcommServerThread();
    }

    /**
     * Stop IAP RfcommServerThread.
     */
    public void stopIapRfcommServerThread() {
        LogUtil.verbose(TAG, "stopIapRfcommServerThread is invoke!");
        mRunIapRfcommServer = false;
        if (mIapRfcommServerThread != null) {
            mIapRfcommServerThread.stopThread();
            mIapRfcommServerThread.interrupted();
            mIapRfcommServerThread = null;
        }
    }

    /**
     * reStart IAP RfcommServer.
     */
    public void reStartIapRfcommServer() {
        LogUtil.verbose(TAG, "reStartIapRfcommServer is invoke!");
        if (mIapRfcommServerThread != null) {
            mIapRfcommServerThread.stopServer();
        }
        LogUtil.verbose(TAG, "reStartIapRfcommServer is end!");
    }

    /**
     * Stop RfcommServerThread.
     */
    public void stopCarPlayRfcommServerThread() {
        LogUtil.verbose(TAG, "stopCarPlayRfcommServerThread is invoke!");
        mRunCarPlayRfcommServer = false;
        if (mCarPlayRfcommServerThread != null) {
            mCarPlayRfcommServerThread.stopThread();
            mCarPlayRfcommServerThread.interrupted();
            mCarPlayRfcommServerThread = null;
        }
    }

    private class IapRfcommServerThread extends Thread {
        private BluetoothAdapter mAdapter = null;
        private BluetoothServerSocket mSocket = null;

        public IapRfcommServerThread(BluetoothAdapter adapter) {
            mAdapter = adapter;
        }

        public void stopThread() {
            if (mSocket != null) {
                LogUtil.debug(TAG, "Force close server socket to interrupt accept() method");
                try {
                    mSocket.close();
                } catch (IOException ex) {
                    LogUtil.error(TAG, "mSocket close error: " + ex.toString());
                } catch (NullPointerException ex) {
                    LogUtil.error(TAG, "mSocket close error: " + ex.toString());
                }
            }
        }

        public void stopServer() {
            if (mSocket != null) {
                LogUtil.debug(TAG, "Force close server socket to interrupt accept() method");
                try {
                    mSocket.close();
                } catch (IOException ex) {
                    LogUtil.error(TAG, "mSocket close error: " + ex.toString());
                } catch (NullPointerException ex) {
                    LogUtil.error(TAG, "mSocket close error: " + ex.toString());
                }
            }
        }

        @Override
        public void run() {
            LogUtil.verbose(TAG, "IapRfcommServerThread start, adapter " + mAdapter);
            while (mRunIapRfcommServer) {
                if (mAdapter != null) {
                    if (mSocket == null) {
                        try {
                            if (!mAdapter.isEnabled()) {
                                LogUtil.info(TAG, "IapRFCom Bluetooth is close continue");
                                SystemClock.sleep(RFCOMM_SOCKET_SLEEP_1000);
                                continue;
                            }
                            mSocket = mAdapter.listenUsingRfcommWithServiceRecord(
                                    IAP_NAME, UUID_IAP_ACCESSARY);
                            LogUtil.info(TAG, "IapRfcomm Get BT server socket: " + mSocket);
                        } catch (NullPointerException nullExcep) {
                            LogUtil.error(TAG, "IapRfcomm listen error: " + nullExcep.toString());
                            SystemClock.sleep(RFCOMM_SOCKET_SLEEP_1000);
                            continue;
                        } catch (IOException excep) {
                            LogUtil.error(TAG, "IapRfcomm listen error: " + excep.toString());
                            SystemClock.sleep(RFCOMM_SOCKET_SLEEP_1000);
                            continue;
                        }
                    }
                    if (mSocket != null) {
                        LogUtil.verbose(TAG, "IapRfcomm Try to accepting connection request...");
                        try {
                            BluetoothSocket clientSocket = mSocket.accept();
                            LogUtil.info(TAG, "IapRfcomm Get BT client socket: " + clientSocket);
                            if (clientSocket != null) {
                                if (!mRunIapRfcommServer) {
                                    LogUtil.debug(TAG,
                                        "IapRfcomm Should stop rfcomm server here, close client socket");
                                    closeSocket(clientSocket);
                                    break;
                                }
                                // do not use the socket.
                                closeSocket(clientSocket);
                                clientSocket = null;
                            }
                        } catch (IOException excep) {
                            LogUtil.error(TAG, "IapRfcomm accept error: " + excep.toString());
                            if (!mRunIapRfcommServer) {
                                break;
                            }

                            try {
                                mSocket.close();
                                mSocket = null;
                            } catch (IOException ex) {
                                LogUtil.error(TAG, "IapRfcomm mSocket close error: " + ex.toString());
                            }
                            SystemClock.sleep(RFCOMM_SOCKET_SLEEP_1000);
                            continue;
                        }
                    }
                }
            }
        }
    }

    private class CarPlayRfcommServerThread extends Thread {
        private BluetoothAdapter mAdapter = null;
        private BluetoothServerSocket mSocket = null;

        public CarPlayRfcommServerThread(BluetoothAdapter adapter) {
            mAdapter = adapter;
        }

        public void stopThread() {
            if (mSocket != null) {
                LogUtil.debug(TAG,
                    "CarPlayRfcomm Force close server socket to interrupt accept() method");
                try {
                    mSocket.close();
                } catch (IOException ex) {
                    LogUtil.error(TAG, "CarPlayRfcomm mSocket close error: " + ex.toString());
                } catch (NullPointerException ex) {
                    LogUtil.error(TAG, "mSocket close error: " + ex.toString());
                }
            }
        }

        @Override
        public void run() {
            LogUtil.verbose(TAG, "CarPlayRfcommServerThread start, adapter " + mAdapter);
            while (mRunCarPlayRfcommServer) {
                if (mAdapter != null) {
                    if (mSocket == null) {
                        try {
                            if (!mAdapter.isEnabled()) {
                                LogUtil.info(TAG, "RfCom Bluetooth is close continue");
                                SystemClock.sleep(RFCOMM_SOCKET_SLEEP_1000);
                                continue;
                            }
                            mSocket = mAdapter.listenUsingRfcommWithServiceRecord(
                                    CARPLAY_NAME, UUID_CARPLAY);
                            LogUtil.info(TAG, "CarPlayRfcomm Get BT server socket: " + mSocket);
                        } catch (NullPointerException nullExcep) {
                            LogUtil.error(TAG, "CarPlayRfcomm listen error: " + nullExcep.toString());
                            SystemClock.sleep(RFCOMM_SOCKET_SLEEP_1000);
                            continue;
                        } catch (IOException excep) {
                            LogUtil.error(TAG, "CarPlayRfcomm listen error: " + excep.toString());
                            SystemClock.sleep(RFCOMM_SOCKET_SLEEP_1000);
                            continue;
                        }
                    }
                    if (mSocket != null) {
                        LogUtil.verbose(TAG, "CarPlayRfcomm Try to accepting connection request...");
                        try {
                            BluetoothSocket clientSocket = mSocket.accept();
                            LogUtil.info(TAG, "CarPlayRfcomm Get BT client socket: " + clientSocket);
                            if (clientSocket != null) {
                                if (!mRunCarPlayRfcommServer) {
                                    LogUtil.debug(TAG,
                                        "CarPlayRfcomm Should stop rfcomm server here, close client socket");
                                    closeSocket(clientSocket);
                                    break;
                                }
                                // do not use the socket.
                                closeSocket(clientSocket);
                                clientSocket = null;
                            }
                        } catch (IOException excep) {
                            LogUtil.error(TAG, "CarPlayRfcomm accept error: " + excep.toString());
                            try {
                                mSocket.close();
                                mSocket = null;
                            } catch (IOException ex) {
                                LogUtil.error(TAG, "CarPlayRfcomm mSocket close error: " + ex.toString());
                            }
                            SystemClock.sleep(RFCOMM_SOCKET_SLEEP_1000);
                            continue;
                        }
                    }
                }
            }
        }
    }

    /**
     * Check if Rfcomm connected.
     *
     * @param device The bluetooth device.
     */
    public boolean isRfcommConnected(BluetoothDevice device) {
        return false;
    }

    private void closeSocket(BluetoothSocket socket) {
        if (socket != null) {
            try {
                LogUtil.info(TAG, "closeSocket start close:" + socket.isConnected());
                socket.close();
                LogUtil.info(TAG, "closeSocket finish close:" + socket.isConnected());
            } catch (IOException ex) {
                LogUtil.info(TAG, "closeSocket Exception");
                ex.printStackTrace();
            }
        }
    }

    /**
     * Stop CarPlay Rfcomm retry when cp/cl/aap connection starting.
     */
    public void stopCarplayRfcommRetry() {
        LogUtil.info(TAG, "stopCarplayRfcommRetry");
        mConnectFailed = true;
        synchronized (this) {
            closeSocket(mCarplayBtSocket);
            mCarplayBtSocket = null;
        }
    }

    /**
     * CarPlay connection failed because of timeout.
     */
    public void connectTimeOut() {
        LogUtil.info(TAG, "connectTimeOut");
        mConnectFailed = true;
    }

    /**
     * set cancel connect CarPlay flag.
     */
    public void setCancelCarplayRfcomm(boolean isCancel) {
        LogUtil.info(TAG, "setCancelCarplayRfcomm isCancel:" + isCancel);
        mCancelConnect = isCancel;
        synchronized (this) {
            closeSocket(mCarplayBtSocket);
            mCarplayBtSocket = null;
        }
    }

    /**
     * get CarPlay Bluetooth Connect flag.
     */
    public boolean isCarPlayBluetoothConnect() {
        LogUtil.info(TAG, "isCarPlayBluetoothConnect is invoke");
        return mIsStartConnect;
    }

    /**
     * Get BluetoothSocket for CarPlay.
     *
     * @param device
     *         bluetoothdevice
     *
     * @return BluetoothSocket
     */
    public BluetoothSocket getCarPlayBluetoothSocket(BluetoothDevice device,
        boolean isAutoReConnect) {
        int tryCnt = RFCOMM_SOCKET_RETRY_MAXCNT;
        mConnectFailed = false;

        LogUtil.info(TAG, "getCarPlayBluetoothSocket isAutoReConnect = " + isAutoReConnect);
        if (isAutoReConnect) {
            LogUtil.info(TAG, "getCarPlayBluetoothSocket for cp auto reconnect, do not retry");
            tryCnt = 1;
        }

        if (device == null) {
            return null;
        }

        BluetoothSocket socket = null;
        ParcelUuid[] uuids = device.getUuids();
        if (uuids != null) {
            for (int i = 0; i < uuids.length; i++) {
                String uuidstr = uuids[i].getUuid().toString();
                LogUtil.info(TAG, "Bluetooth device uuid:" + uuidstr);
                if (uuidstr.equals(KNOW_UUID_CARPLAY.toString())) {
                    try {
                        LogUtil.info(TAG, "create CarPlay IAP Rfcomm Socket.");
                        socket = device.createRfcommSocketToServiceRecord(UUID_IAP);
                    } catch (IOException io) {
                        LogUtil.error(TAG, "This Device get mBluetoothSocket error! " + io
                                .getMessage());
                        socket = null;
                    }
                    if (socket != null) {
                        while (!mConnectFailed && !mCancelConnect) {
                            try {
                                synchronized (this) {
                                    mCarplayBtSocket = socket;
                                }
                                mIsStartConnect = true;
                                socket.connect();
                            } catch (IOException io) {
                                LogUtil.error(TAG, "socket connect exception " + io
                                        .getMessage() + " tryCnt = " + tryCnt);
                                tryCnt --;
                                LogUtil.error(TAG, "scoket  connect mConnectFailed:"
                                    + mConnectFailed + " mCancelConnect" + mCancelConnect);
                                if ((tryCnt > 0) && !mConnectFailed && !mCancelConnect) {
                                    SystemClock.sleep(RFCOMM_SOCKET_SLEEP_1000);
                                    continue;
                                } else {
                                    if (mCancelConnect) {
                                        mCancelConnect = false;
                                        LogUtil.error(TAG, "reset cancel connect flag");
                                    }
                                    socket = null;
                                    synchronized (this) {
                                        mCarplayBtSocket = null;
                                    }
                                    break;
                                }
                            }
                            LogUtil.error(TAG, "socket connect success");
                            break;
                        }

                        if (mConnectFailed || (tryCnt == 0)) {
                            socket = null;
                        }
                    }
                    break;
                }
            }
        }
        mIsStartConnect = false;
        // CACDF-86811
        // Add mCancelConnect flag clear timing,to avoid the flag blocked if cancel be called during rfcomm connecting.
        mCancelConnect = false;
        synchronized (this) {
            mCarplayBtSocket = null;
        }
        return socket;
    }

}


