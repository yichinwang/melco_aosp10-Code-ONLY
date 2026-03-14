/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CarPlayWiFiTransport.java
/// @brief    CarPlayWiFiTransport.
/// @details  CarPlayWiFiTransport.
/// @version 1.0
/// @author  chaoyankai
/// @date    2018-09-06
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-09-06               chaoyankai         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp.transport;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.CarPlayManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CarPlayStack;

import com.mitsubishielectric.ahu.android.carplay.CarPlayClient;
import com.mitsubishielectric.ahu.android.carplay.CarPlay;

import android.bluetooth.BluetoothSocket;
import android.net.LocalServerSocket;
import android.net.LocalSocket;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Arrays;


/**
 * WiFi Transport module of CarPlay.
 */

public class CarPlayWiFiTransport {

    static final int WIFI_TRANSPORT_STATE_IDLE   = 0;
    static final int WIFI_TRANSPORT_STATE_OPEN   = 1;
    static final int WIFI_TRANSPORT_STATE_CLOSED = 2;

    private static final int BUFFER_SIZE = 2048;

    private static final int NUMBER_0XFF = 0xFF;
    private static final int NUMBER_BYTE_LEN = 8;

    private static final String WIFI_SOCKET_ADDRESS = "WIFI_SOCKET_ADDRESS";

    private InputStream mTransportInput = null;
    private OutputStream mTransportOutput = null;
    private TransportThread mTransportThread;
    private LocalServerSocket mTransportSocketServer = null;

    private int mWiFiTransportState = WIFI_TRANSPORT_STATE_IDLE;

    private CarPlayClient mCarPlayClient = null;
    private CarPlayStack mCarPlayStack = null;
    private static final String TAG = CarPlayWiFiTransport.class.getSimpleName();

    private Object  mLock = new Object();

    /**
     * Construct this is construct function of the class.
     *
     * @param manager is callback handler from manager module
     */
    public CarPlayWiFiTransport(CarPlayTransport manager) {

    }


    /**
     * init wifi channel.
     *
     * @return result.
     */
    public int init() {
        LogUtil.info(TAG, "init");
        return 0;
    }

    /**
     * open wifi channel.
     *
     * @return result.
     */
    public int open() {
        try {
            synchronized (mLock) {
                mTransportSocketServer = new LocalServerSocket(WIFI_SOCKET_ADDRESS);
            }
            LogUtil.info(TAG, "wifiLocalServerSocket Address:"
                + WIFI_SOCKET_ADDRESS + "and wait for native until success");
            mCarPlayStack = CarPlayStack.getInstance();
            mCarPlayClient = mCarPlayStack.getCarPlayClient();
        } catch (IOException ex) {
            LogUtil.error(TAG, "create socket failed");
            ex.printStackTrace();
            return -1;
        }
        mTransportThread = new TransportThread();
        mTransportThread.startThread();
        return 0;
    }


    /**
     * close wifi channel.
     *
     * @return result.
     */
    public synchronized int close() {
        LogUtil.info(TAG, "close");
        if (mTransportThread != null) {
            mTransportThread.stopThread();
        }

        try {
            synchronized (mLock) {
                if (mTransportSocketServer != null) {
                    mTransportSocketServer.close();
                    mTransportSocketServer = null;
                }
            }
        } catch (IOException io) {
            LogUtil.error(TAG, "close socket fail:" + io.getMessage());
        }
        // mTransportSocketServer = null;
        return 0;
    }

    /**
     * deinit wifi channel.
     *
     * @return result.
     */
    public int deinit() {
        return 0;
    }

    /**
     * write meg to native over wifi, 0 is success.
     *                                -1 is fail
     * @param  msg [description]
     * @return     [description]
     */
    public int sendMsgToNative(byte[] msg) {
        if (mTransportOutput != null) {
            try {
                mTransportOutput.write(msg);
            } catch (IOException ex) {
                ex.printStackTrace();
            }
            return 0;
        } else {
            return -1;
        }
    }

    /**
     * This Transport Read Thread.
     */
    class TransportThread extends Thread {

        //private LocalServerSocket btServer = null;
        private boolean isRunning;

        public TransportThread() {
        }

        public void startThread() {
            isRunning = true;
            this.start();
        }

        public void stopThread() {
            isRunning = false;
        }

        @Override
        public void run() {
            //bt connected
            LocalSocket transportSocket = null;
            try {
                synchronized (mLock) {
                    LogUtil.info(TAG, "WiFiServerThread run and btServer: "
                        + mTransportSocketServer.toString());
                    transportSocket = mTransportSocketServer.accept();
                    LogUtil.info(TAG, "Java: socket connect success!");
                    mTransportOutput = transportSocket.getOutputStream();
                    mTransportInput = transportSocket.getInputStream();
                }
            } catch (IOException ex) {
                ex.printStackTrace();
            }
            int len = 0;
            int index = 0;
            while (isRunning) {
                try {
                    int length = 0;
                    byte[] readLength = {0, 0};
                    mTransportInput.read(readLength , 0, 2);
                    for (int i = 0; i < 2; i++) {
                        length += (readLength[i] & NUMBER_0XFF) << NUMBER_BYTE_LEN * i;
                    }
                    byte[] bufferRead = new byte[length];
                    len = mTransportInput.read(bufferRead);
                    if (len >= 0) {
                        if (mCarPlayClient != null) {
                            if (len <= length) {
                                mCarPlayClient.sendIap2Message(bufferRead, len);
                            } else {
                                LogUtil.info(TAG,"len: " + len + " is large than length:"
                                        + length + ", drop this data");
                            }
                        } else {
                            LogUtil.info(TAG,"CarPlayClient session is not connected!");
                        }
                    } else {
                        LogUtil.info(TAG, "waiting");
                        if (transportSocket != null) {
                            transportSocket.close();
                            transportSocket = null;
                        }
                        synchronized (mLock) {
                            if (mTransportSocketServer != null) {
                                mTransportSocketServer.close();
                                mTransportSocketServer = null;
                            }
                        }
                        return;
                    }
                    // Release memory of bufferRead.
                    bufferRead = null;
                } catch (IOException ex) {
                    LogUtil.info(TAG, "wifi disconnect");
                    ex.printStackTrace();
                }
            }
            try {
                if (transportSocket != null) {
                    transportSocket.close();
                    transportSocket = null;
                }
            } catch (IOException ex) {
                LogUtil.info(TAG, "Failed closing : transportSocket");
            }
            try {
                synchronized (mLock) {
                    if (mTransportSocketServer != null) {
                        LogUtil.info(TAG, "TransportThread close socket server");
                        mTransportSocketServer.close();
                        mTransportSocketServer = null;
                    }
                }
            } catch (IOException ex) {
                LogUtil.info(TAG, "TransportThread close error");
                ex.printStackTrace();
            }
        }
    }

}
