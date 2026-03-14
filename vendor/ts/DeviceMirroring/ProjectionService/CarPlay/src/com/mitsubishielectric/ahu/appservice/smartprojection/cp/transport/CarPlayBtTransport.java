/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CarPlayBtTransport.java
/// @brief    CarPlayBtTransport.
/// @details  CarPlayBtTransport.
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
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.connect.CarPlayConnect;

// import java.net.ServerSocket;
// import java.net.Socket;
import android.net.LocalServerSocket;
import android.net.LocalSocket;
import android.util.Log;
import android.bluetooth.BluetoothSocket;
import android.bluetooth.BluetoothDevice;
import android.os.ParcelUuid;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.util.Set;
import java.util.Iterator;
import java.util.UUID;
import java.util.Arrays;


/**
 * Bt Transport module of CarPlay.
 */

public class CarPlayBtTransport {

    private static final int BT_TRANSPORT_STATE_IDLE   = 0;
    private static final int BT_TRANSPORT_STATE_OPEN   = 1;
    private static final int BT_TRANSPORT_STATE_CLOSED = 2;
    private static final int BUFFER_SIZE = 2048;

    private static final int NUMBER_0XFF = 0xFF;
    private static final int NUMBER_BYTE_LEN = 8;

    private static final String TAG = CarPlayBtTransport.class.getSimpleName();
    private static final String BT_SOCKET_ADDRESS = "BT_SOCKET_ADDRESS";
    private static final UUID UUID_IAP = UUID.fromString("00000000-deca-fade-deca-deafdecacafe");

    static CarPlayTransport sCarPlayTransport = null;

    private InputStream mTransportInput = null;
    private OutputStream mTransportOutput = null;
    private TransportReadThread mTransportReadThread;
    private LocalServerSocket mTransportSocketServer = null;

    private InputStream mRfcommInput = null;
    private OutputStream mRfcommOutput = null;
    private BluetoothSocket mRfcommSocket = null;
    private RfcommReadThread mRfcommReadThread;

    private BluetoothDevice mTargetBtDev;

    private int mBtTransportState = BT_TRANSPORT_STATE_IDLE;

    /**
     * Surface Lock.
     */
    private Object  mLock = new Object();

    /**
     * Construct this is construct function of the class.
     *
     * @param manager is callback handler from manager module
     */
    public CarPlayBtTransport(CarPlayTransport manager) {

    }

    public void setmRfcommSocket(BluetoothSocket bluetoothSocket, BluetoothDevice btDev) {
        this.mRfcommSocket = bluetoothSocket;
        this.mTargetBtDev = btDev;
    }

    public boolean checkCpRfcommActive() {
        return (mRfcommSocket == null);
    }
    /**
     * init bt channel.
     *
     * @return result.
     */
    public int init() {
        LogUtil.info(TAG, "init");
        try {
            mTransportSocketServer = new LocalServerSocket(BT_SOCKET_ADDRESS);
            LogUtil.info(TAG, "btLocalServerSocketAddress init:"
                + BT_SOCKET_ADDRESS);
        } catch (IOException ex) {
            LogUtil.error(TAG, "mTransportSocketServer init failed");
            ex.printStackTrace();
            return -1;
        }
        return 0;
    }


    /**
     * open bt channel.
     *
     * @return result.
     */
    public int open() {
        // create socket server
        LogUtil.error(TAG, "CarPlayBtTransport open");
        mRfcommReadThread = new RfcommReadThread();
        mTransportReadThread = new TransportReadThread();
        if (mTransportSocketServer == null) {
            try {
                mTransportSocketServer = new LocalServerSocket(BT_SOCKET_ADDRESS);
                LogUtil.info(TAG, "btLocalServerSocketAddress open:"
                    + BT_SOCKET_ADDRESS + "and wait for native transport connect until success");
            } catch (IOException ex) {
                LogUtil.error(TAG, "create socket failed");
                ex.printStackTrace();
                return -1;
            }
        }
        //this.mRfcommSocket = bluetoothSocket;
        mTransportReadThread.startThread();
        mRfcommReadThread.startThread();
        return 0;
    }


    /**
     * close bt channel.
     *
     * @return result.
     */
    public synchronized int close() {
        LogUtil.info(TAG, "close");
        if (mTransportReadThread != null) {
            mTransportReadThread.stopThread();
        }
        if (mRfcommReadThread != null) {
            mRfcommReadThread.stopThread();
        }
        try {
            if (mRfcommSocket != null) {
                mRfcommSocket.close();
                mRfcommSocket = null;
            }
            synchronized (mLock) {
                if (mTransportSocketServer != null) {
                    mTransportSocketServer.close();
                    mTransportSocketServer = null;
                }
            }
        } catch (IOException io) {
            LogUtil.error(TAG, "close socket fail:" + io.getMessage());
        }
        return 0;
    }

    /**
     * deinit bt channel.
     *
     * @return result.
     */
    public int deinit() {

        return 0;
    }

    /**
     * This Transport Read Thread.
     */
    class TransportReadThread extends Thread {

        //private LocalServerSocket btServer = null;
        private boolean isRunning;

        public TransportReadThread() {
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
            LogUtil.info(TAG, "BtServerThread run and btServer: "
                + mTransportSocketServer);
            try {
                if (mTransportSocketServer == null) {
                    LogUtil.info(TAG, "TransportSocketServer create error! exit");
                    return ;
                }
                transportSocket = mTransportSocketServer.accept();
                LogUtil.info(TAG, "Java: socket connect success!");
                mTransportOutput = transportSocket.getOutputStream();
                mTransportInput = transportSocket.getInputStream();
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
                        if (mRfcommSocket != null) {
                            if (mRfcommSocket.isConnected()) {
                                if (len <= length) {
                                    mRfcommOutput.write(bufferRead);
                                } else {
                                    LogUtil.info(TAG,"len: " + len + " is large than length:"
                                        + length + ", drop this data");
                                }
                            } else {
                                LogUtil.info(TAG,"socket is not connected!");
                            }
                        }
                    } else {
                        this.stopThread();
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
                } catch (NullPointerException ex) {
                    LogUtil.info(TAG,"TransportReadThread  error occur:NullPointer");
                    ex.printStackTrace();
                } catch (IOException ex) {
                    LogUtil.info(TAG,"TransportReadThread  error occur");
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
                        LogUtil.info(TAG, "TransportReadThread close socket server");
                        mTransportSocketServer.close();
                        mTransportSocketServer = null;
                    }
                }
            } catch (IOException ex) {
                LogUtil.info(TAG, "TransportReadThread  error");
                ex.printStackTrace();
            }

        }
    }

    private class RfcommReadThread extends Thread {
        private boolean isRunning;

        private RfcommReadThread() {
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
            BluetoothDevice targetBtDev = mTargetBtDev;
            LogUtil.info(TAG, "ConnectThread run!!!!!!!!!");
            try {
                if (mRfcommSocket != null) {
                    mRfcommInput = mRfcommSocket.getInputStream();
                    mRfcommOutput = mRfcommSocket.getOutputStream();

                    byte[] buffer = new byte[BUFFER_SIZE];
                    int bytes = 0;
                    while (isRunning) {
                        //bluetooth socket read data
                        LogUtil.info(TAG, "bluetooth socket read startt");
                        if (mRfcommInput != null) {
                            bytes = mRfcommInput.read(buffer);
                        } else {
                            LogUtil.info(TAG, "mRfcommInput is null");
                            CarPlayConnect.getInstance().btDisConnect(targetBtDev);
                            close();
                            return;
                        }
                        if (bytes > 0) {
                            final byte[] data = new byte[bytes];
                            System.arraycopy(buffer, 0, data, 0, bytes);
                            // LogUtil.info(TAG, "btsocket read string byte bluetoothsocket : "
                            //     + Arrays.toString(data));
                            //java socket send
                            mTransportOutput.write(data);
                            // LogUtil.info(TAG, "localsocket write: " + Arrays.toString(data));
                            LogUtil.info(TAG, "localsocket write");
                        } else {
                            LogUtil.info(TAG, "rfcomm socket disconnect");
                        }
                    }
                }
            } catch (NullPointerException nullExcep) {
                LogUtil.info(TAG, "ConnectThread connect error occur : nullExcep");
                CarPlayConnect.getInstance().btDisConnect(targetBtDev);
                close();
                return;
            } catch (IOException ex) {
                ex.printStackTrace();

                LogUtil.info(TAG, "ConnectThread connect error occur");
                CarPlayConnect.getInstance().btDisConnect(targetBtDev);
                close();
                return;
            }
        }
    }

}

