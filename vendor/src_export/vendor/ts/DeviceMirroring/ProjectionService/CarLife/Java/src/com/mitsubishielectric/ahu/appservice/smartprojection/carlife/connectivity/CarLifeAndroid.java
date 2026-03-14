///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    CarLifeAndroid.java
/// @brief   The connectivity utils of CarLife for Android.
/// @details The connectivity utils of CarLife for Android.
/// @version 1.0
/// @author  yinyn
/// @date    2019-01-10
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                        NAME                  DESCRIPTION
/// 2019-01-10                  yinyn                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.Constant;
import com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.ByteConvert;
import com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.CarLifeManager;
import android.hardware.usb.UsbDevice;
import android.content.Context;
import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbManager;
import android.hardware.usb.UsbEndpoint;
import android.hardware.usb.UsbInterface;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import android.hardware.usb.UsbConstants;
import java.util.concurrent.locks.ReentrantLock;
import com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.adapter.ProgressAdapter;

/**
 * android carlife manager.
 */
class CarLifeAndroid {
    /**
    * TAG.
    */
    private static final String TAG = "CarLifeAndroid";

    private static CarLifeAndroid carLifeAndroid;

    private static final int TIME_OUT = 0;
    private static final int SEND_BUFFER_SIZE = 320 * 1024;
    private static final int RECEIVE_BUFFER_SIZE = 320 * 1024;
    private int msgType = -1;
    private static final int MSG_CMD_HU_PROTOCOL_VERSION = 0x00018001;

    private static Context mContext;
    private static UsbDevice connectedUsbDevice;

    private static UsbManager mUsbManager;
    private static UsbInterface mUsbInterface;
    private static UsbDeviceConnection mUsbDeviceConnection;
    private static UsbEndpoint mUsbEndpointIn;
    private static UsbEndpoint mUsbEndpointOut;

    private static final int AOA_MAX_BUFFER_BYTES = 16 * 1024;
    private static final int AOA_MIN_BYTES = 8;
    private static final int AOA_MAX_BYTES = 64 * 1024 * 1024;
    private static byte[] mDataBuffer = new byte[AOA_MAX_BUFFER_BYTES];

    //read from usb port
    private static AoaReadThread mAOAReadThread;
    //read from native carlife server
    private static SocketReadThread mSocketReadThread;
    private static SocketReadThread mSocketReadVideoThread;
    private static SocketReadThread mSocketReadAudioThread;
    private static SocketReadThread mSocketReadAudioTTSThread;
    private static SocketReadThread mSocketReadAudioVRThread;
    private static SocketReadThread mSocketReadTouchThread;

    private static final int MIN_MSG_TYPE = 1;
    private static final int MAX_MSG_TYPE = 6;

    private static final short TOTAL_SOCKET_SERVER_COUNT = 6;
    private static short socketServerCount = 0;

    private static final int FIRST_BYTE = 0;
    private static final int SECOND_BYTE = 1;
    private static final int THIRD_BYTE = 2;
    private static final int FOURTH_BYTE = 3;
    private static final int FIFTH_BYTE = 4;
    private static final int SIXTH_BYTE = 5;
    private static final int SEVENTH_BYTE = 6;
    private static final int EIGHTH_BYTE = 7;


    private static final int COPY_DEST_POS = 4;
    private static final int COPY_LENGTH = 4;

    private static final int CONNECT_PROGRESS_60 = 60;
    private static final int CONNECT_PROGRESS_80 = 80;
    private static final int CONNECT_PROGRESS_100 = 100;

    // use staic lock to keep unique.
    private static ReentrantLock sLock = new ReentrantLock();
    private static boolean sIsPendingAoaReadThread = false;

    private CarLifeAndroid() {
        carLifeAndroid = this;
    }

    protected static synchronized CarLifeAndroid getInstance() {
        if (carLifeAndroid == null) {
            carLifeAndroid = new CarLifeAndroid();
        }
        return carLifeAndroid;
    }

    protected void start(Context context, UsbDevice usbDevice) {
        LogUtil.info(TAG,"start context:" + context + " usbDevice:" + usbDevice);
        this.mContext = context;
        this.connectedUsbDevice = usbDevice;

        mUsbManager = (UsbManager) mContext.getSystemService(Context.USB_SERVICE);
        mUsbDeviceConnection = mUsbManager.openDevice(connectedUsbDevice);
        if (mUsbDeviceConnection == null) {
            LogUtil.info(TAG, "connection failed to open");
            CarLifeManager.getInstance().notifyConnectFailed();
            return;
        }
        mUsbInterface = connectedUsbDevice.getInterface(0);
        if (mUsbInterface == null) {
            LogUtil.info(TAG, "interface not available");
            CarLifeManager.getInstance().notifyConnectFailed();
            return;
        }
        if (!mUsbDeviceConnection.claimInterface(mUsbInterface, true)) {
            LogUtil.info(TAG, "interface could not be claimed");
            CarLifeManager.getInstance().notifyConnectFailed();
            return;
        }

        for (int i = 0; i < mUsbInterface.getEndpointCount(); ++i) {
            UsbEndpoint ep = mUsbInterface.getEndpoint(i);
            if (ep.getType() == UsbConstants.USB_ENDPOINT_XFER_BULK) {
                if (ep.getDirection() == UsbConstants.USB_DIR_IN) {
                    LogUtil.info(TAG, String.format("Found bulk IN endpoint at %d", i));
                    mUsbEndpointIn = ep;
                } else if (ep.getDirection() == UsbConstants.USB_DIR_OUT) {
                    LogUtil.info(TAG, String.format("Found bulk OUT endpoint at %d", i));
                    mUsbEndpointOut = ep;
                }
            }
        }
        if (mUsbEndpointIn == null) {
            LogUtil.info(TAG, "Could not find USB bulk in endpoint");
        }
        if (mUsbEndpointOut == null) {
            LogUtil.info(TAG, "Could not find USB bulk out endpoint");
        }

        ProgressAdapter.getInstance().updateProgress(CONNECT_PROGRESS_60);
        startSocketReadThread();
        ProgressAdapter.getInstance().updateProgress(CONNECT_PROGRESS_80);
        startAoaReadThread();
        if (socketServerCount < TOTAL_SOCKET_SERVER_COUNT) {
            LogUtil.info(TAG, "Error socketServerCount is " + socketServerCount);
        } else {
            CarLifeManager.getInstance().connect(Constant.CONNECT_WITH_AOA);
            ProgressAdapter.getInstance().updateProgress(CONNECT_PROGRESS_100);
        }
    }

    protected void stop() {
        LogUtil.info(TAG, "enter stop");
        if (connectedUsbDevice != null) {
            LogUtil.info(TAG, "connectedUsbDevice != null do stop work");
            stopAoaReadThread();
            stopSocketReadThread();
            if (mUsbDeviceConnection != null) {
                mUsbDeviceConnection.releaseInterface(mUsbInterface);
                mUsbDeviceConnection.close();
            }
            mUsbManager = null;
            mUsbInterface = null;
            mUsbDeviceConnection = null;
            mUsbEndpointIn = null;
            mUsbEndpointOut = null;
        }
    }


    /**
    * startSocketReadThread.
    */
    private void startSocketReadThread() {
        LogUtil.info(TAG, "enter startSocketReadThread");
        try {
            stopSocketReadThread();
            mSocketReadThread =
                new SocketReadThread(Constant.SOCKET_LOCALHOST_PORT, Constant
                                     .SERVER_SOCKET_NAME);
            mSocketReadThread.start();

            mSocketReadVideoThread = new SocketReadThread(Constant.SOCKET_VIDEO_LOCALHOST_PORT,
                    Constant.SERVER_SOCKET_VIDEO_NAME);
            mSocketReadVideoThread.start();

            mSocketReadAudioThread = new SocketReadThread(Constant.SOCKET_AUDIO_LOCALHOST_PORT,
                    Constant.SERVER_SOCKET_AUDIO_NAME);
            mSocketReadAudioThread.start();

            mSocketReadAudioTTSThread = new SocketReadThread(Constant
                    .SOCKET_AUDIO_TTS_LOCALHOST_PORT,
                    Constant.SERVER_SOCKET_AUDIO_TTS_NAME);
            mSocketReadAudioTTSThread.start();

            mSocketReadAudioVRThread = new SocketReadThread(Constant.SOCKET_AUDIO_VR_LOCALHOST_PORT,
                    Constant.SERVER_SOCKET_AUDIO_VR_NAME);
            mSocketReadAudioVRThread.start();

            mSocketReadTouchThread = new SocketReadThread(Constant.SOCKET_TOUCH_LOCALHOST_PORT,
                    Constant.SERVER_SOCKET_TOUCH_NAME);
            mSocketReadTouchThread.start();
        } catch (Exception ex) {
            LogUtil.info(TAG, "Start SocketRead Thread Fail");
            ex.printStackTrace();
        }
    }

    /**
     * stopSocketReadThread.
     */
    private void stopSocketReadThread() {
        LogUtil.info(TAG, "enter stopSocketReadThread");
        try {
            if (null != mSocketReadThread) {
                mSocketReadThread.cancel();
                mSocketReadThread = null;
            }

            if (null != mSocketReadVideoThread) {
                mSocketReadVideoThread.cancel();
                mSocketReadVideoThread = null;
            }

            if (null != mSocketReadAudioThread) {
                mSocketReadAudioThread.cancel();
                mSocketReadAudioThread = null;
            }

            if (null != mSocketReadAudioTTSThread) {
                mSocketReadAudioTTSThread.cancel();
                mSocketReadAudioTTSThread = null;
            }

            if (null != mSocketReadAudioVRThread) {
                mSocketReadAudioVRThread.cancel();
                mSocketReadAudioVRThread = null;
            }

            if (null != mSocketReadTouchThread) {
                mSocketReadTouchThread.cancel();
                mSocketReadTouchThread = null;
            }

        } catch (Exception ex) {
            LogUtil.info(TAG, "Stop SocketRead Thread Fail");
            ex.printStackTrace();
        }
    }

    /**
     * startAoaReadThread.
     */
    private void startAoaReadThread() {
        try {
            stopAoaReadThread();
            setAoaReadThreadPendingState(true);
            LogUtil.info(TAG, "startAoaReadThread");
            mAOAReadThread = new AoaReadThread();
            mAOAReadThread.start();
        } catch (Exception ex) {
            LogUtil.info(TAG, "Start AoaReadThread Fail");
            ex.printStackTrace();
        }
    }

    /**
    * stopAoaReadThread.
    */
    private void stopAoaReadThread() {
        LogUtil.info(TAG, "stopAoaReadThread");
        setAoaReadThreadPendingState(false);
        try {
            if (null != mAOAReadThread) {
                mAOAReadThread.cancel();
                mAOAReadThread = null;
            }
        } catch (Exception ex) {
            LogUtil.info(TAG, "Stop AoaReadThread Fail");
            ex.printStackTrace();
        }
    }

    private class AoaReadThread extends Thread {
        private boolean isRunning = false;

        private byte[] msg = new byte[Constant.LEN_OF_MSG_HEAD];
        private byte[] msgHead = new byte[Constant.LEN_OF_MSG_HEAD];
        private int typeMsg = -1;
        private int lenMsg = -1;
        private int ret = -1;
        private static final int SLEEP_TIME = 100;

        public AoaReadThread() {
            LogUtil.info(TAG, "ReadThread Created");
        }

        public void cancel() {
            isRunning = false;
        }

        @Override
        public void run() {
            isRunning = true;
            LogUtil.info(TAG, "Begin to read data by AOA");
            try {
                while (isRunning) {
                    if (!isRunning) {
                        LogUtil.info(TAG, "read data cancled");
                        return;
                    }

                    if (getAoaReadThreadPendingState()) {
                        try {
                            Thread.sleep(SLEEP_TIME);
                        } catch (InterruptedException ex) {
                            ex.printStackTrace();
                            Thread.currentThread().interrupt();
                        }
                        continue;
                    }

                    ret = bulkTransferIn(msgHead, Constant.LEN_OF_MSG_HEAD);
                    if (ret < 0) {
                        LogUtil.info(TAG, "bulkTransferIn fail 1" + ret);
                        break;
                    } else if (ret == 0) {
                        continue;
                    }

                    typeMsg = ByteConvert.bytesToInt(new byte[] {msgHead[FIRST_BYTE],
                                                             msgHead[SECOND_BYTE],
                                                             msgHead[THIRD_BYTE],
                                                             msgHead[FOURTH_BYTE]});
                    lenMsg = ByteConvert.bytesToInt(new byte[] {msgHead[FIFTH_BYTE],
                                                            msgHead[SIXTH_BYTE],
                                                            msgHead[SEVENTH_BYTE],
                                                            msgHead[EIGHTH_BYTE]});
                    //LogUtil.info(TAG,"typeMsg = " + typeMsg + ", lenMsg = " + lenMsg);

                    if (typeMsg < MIN_MSG_TYPE || typeMsg > MAX_MSG_TYPE
                        || lenMsg < AOA_MIN_BYTES || lenMsg > AOA_MAX_BYTES) {
                        LogUtil.info(TAG, "typeMsg or lenMsg is error");
                        break;
                    }

                    if (msg.length < lenMsg) {
                        msg = new byte[lenMsg];
                    }

                    if (bulkTransferIn(msg, lenMsg) < 0) {
                        LogUtil.info(TAG, "bulkTransferIn fail 2");
                        break;
                    }

                    switch (typeMsg) {
                        case Constant.MSG_CHANNEL_ID:
                            mSocketReadThread.writeData(msg, 0, lenMsg);
                            break;
                        case Constant.MSG_CHANNEL_ID_VIDEO:
                            mSocketReadVideoThread.writeData(msg, 0, lenMsg);
                            break;
                        case Constant.MSG_CHANNEL_ID_AUDIO:
                            mSocketReadAudioThread.writeData(msg, 0, lenMsg);
                            break;
                        case Constant.MSG_CHANNEL_ID_AUDIO_TTS:
                            mSocketReadAudioTTSThread.writeData(msg, 0, lenMsg);
                            break;
                        case Constant.MSG_CHANNEL_ID_AUDIO_VR:
                            mSocketReadAudioVRThread.writeData(msg, 0, lenMsg);
                            break;
                        case Constant.MSG_CHANNEL_ID_TOUCH:
                            mSocketReadTouchThread.writeData(msg, 0, lenMsg);
                            break;
                        default:
                            LogUtil.info(TAG, "AoaReadThread typeMsg error");
                            break;
                    }
                }
            } catch (Exception ex) {
                LogUtil.info(TAG, "Exception when read data by AOA");
                ex.printStackTrace();
            }
        }
    }

    private class SocketReadThread extends Thread {
        private ServerSocket mServerSocket = null;
        private boolean isRunning = false;
        private int mSocketPort = -1;
        private String mSocketName = null;
        private String mThreadName = null;

        private Socket mSocket = null;
        private BufferedInputStream mInputStream = null;
        private BufferedOutputStream mOutputStream = null;

        private int lenMsgHead = -1;
        private int lenMsgData = -1;
        private int lenMsg = -1;

        private byte[] msg = new byte[Constant.MSG_VIDEO_HEAD_SIZE_BYTE];
        private byte[] head = new byte[Constant.LEN_OF_MSG_HEAD];

        public SocketReadThread(int port, String name) {
            try {
                mThreadName = name + "SocketReadThread";
                LogUtil.info(TAG, "Create " + mThreadName);

                mSocketPort = port;
                mSocketName = name;
                mServerSocket = new ServerSocket(mSocketPort);

                isRunning = true;
                ++socketServerCount;

                if (mSocketName.equals(Constant.SERVER_SOCKET_NAME)) {
                    System.arraycopy(ByteConvert.intToBytes(Constant.MSG_CHANNEL_ID), 0, head, 0,
                                     COPY_LENGTH);
                } else if (mSocketName.equals(Constant.SERVER_SOCKET_VIDEO_NAME)) {
                    System.arraycopy(ByteConvert.intToBytes(Constant.MSG_CHANNEL_ID_VIDEO), 0,
                                     head, 0, COPY_LENGTH);
                } else if (mSocketName.equals(Constant.SERVER_SOCKET_AUDIO_NAME)) {
                    System.arraycopy(ByteConvert.intToBytes(Constant.MSG_CHANNEL_ID_AUDIO), 0,
                                     head, 0, COPY_LENGTH);
                } else if (mSocketName.equals(Constant.SERVER_SOCKET_AUDIO_TTS_NAME)) {
                    System.arraycopy(ByteConvert.intToBytes(Constant.MSG_CHANNEL_ID_AUDIO_TTS),
                                     0, head, 0, COPY_LENGTH);
                } else if (mSocketName.equals(Constant.SERVER_SOCKET_AUDIO_VR_NAME)) {
                    System.arraycopy(ByteConvert.intToBytes(Constant.MSG_CHANNEL_ID_AUDIO_VR), 0,
                                     head, 0, COPY_LENGTH);
                } else if (mSocketName.equals(Constant.SERVER_SOCKET_TOUCH_NAME)) {
                    System.arraycopy(ByteConvert.intToBytes(Constant.MSG_CHANNEL_ID_TOUCH), 0,
                                     head, 0, COPY_LENGTH);
                }
            } catch (Exception ex) {
                LogUtil.info(TAG, "Create " + mThreadName + " fail +\n\r"
                             + ex.getLocalizedMessage());
                ex.printStackTrace();
            }
        }

        public void cancel() {
            try {
                if (null != mServerSocket) {
                    mServerSocket.close();
                    LogUtil.info(TAG, mThreadName + " server socket is close");
                }
                if (null != mSocket) {
                    mSocket.close();
                    LogUtil.info(TAG, mThreadName + " socket is close");
                    mSocket = null;
                }
                if (null != mInputStream) {
                    mInputStream.close();
                    mInputStream = null;
                }
                if (null != mOutputStream) {
                    mOutputStream.close();
                    mOutputStream = null;
                }

                isRunning = false;
            } catch (Exception ex) {
                LogUtil.info(TAG, "Close " + mThreadName + " fail");
                ex.printStackTrace();
            }
        }

        public int readData(byte[] buffer, int offset, int len) {
            int ret = -1;
            try {
                if (null != mInputStream) {
                    int cnt;

                    cnt = len;
                    int dataLen = 0;
                    while (cnt > 0) {
                        ret = mInputStream.read(buffer, offset + dataLen, cnt);
                        if (ret > 0) {
                            cnt -= ret;
                            dataLen += ret;
                        } else {
                            LogUtil.info(TAG, mSocketName + " Receive Data Error: ret = " + ret);
                            throw new IOException();
                        }
                    }
                    if (dataLen != len) {
                        LogUtil.info(TAG, mSocketName
                                     + " Receive Data Error: dataLen = "
                                     + dataLen);
                        throw new IOException();
                    }
                    return dataLen;
                } else {
                    LogUtil.info(TAG, mSocketName + " Receive Data Fail, mInputStream is null");
                    throw new IOException();
                }
            } catch (Exception ex) {
                LogUtil.info(TAG, mSocketName + " IOException, Receive Data Fail");
                ex.printStackTrace();
                return ret;
            }
        }

        public int writeData(byte[] buffer, int offset, int len) {
            try {
                if (null != mOutputStream) {
                    mOutputStream.write(buffer, offset, len);
                    mOutputStream.flush();
                    return len;
                } else {
                    LogUtil.info(TAG, mSocketName + " Send Data Fail, mOutputStream is null");
                    throw new IOException();
                }
            } catch (Exception ex) {
                LogUtil.info(TAG, mSocketName + " IOException, Send Data Fail");
                ex.printStackTrace();
                return -1;
            }
        }

        @Override
        public void run() {
            LogUtil.info(TAG, "Begin to listen in " + mThreadName);
            try {
                if (null != mServerSocket && isRunning) {
                    mSocket = mServerSocket.accept();
                    if (null == mSocket) {
                        LogUtil.info(TAG, "One client connected fail: " + mThreadName);
                    } else {
                        LogUtil.info(TAG, "One client connected in " + mThreadName);
                        mSocket.setTcpNoDelay(true);
                        mSocket.setSendBufferSize(SEND_BUFFER_SIZE);
                        mSocket.setReceiveBufferSize(RECEIVE_BUFFER_SIZE);

                        mInputStream = new BufferedInputStream(mSocket.getInputStream());
                        mOutputStream = new BufferedOutputStream(mSocket.getOutputStream());
                    }
                }
            } catch (Exception ex) {
                LogUtil.info(TAG, "Get Exception in " + mThreadName);
                ex.printStackTrace();
                return;
            }
            try {
                while (mSocket != null && isRunning) {
                    if (!mSocket.isConnected()) {
                        LogUtil.info(TAG, "socket is disconnected when read data");
                        break;
                    }

                    msgType = -1;
                    if (mSocketName.equals(Constant.SERVER_SOCKET_NAME)
                            || mSocketName.equals(Constant.SERVER_SOCKET_TOUCH_NAME)) {
                        if (readData(msg, 0, Constant.MSG_CMD_HEAD_SIZE_BYTE) < 0) {
                            break;
                        }
                        lenMsgHead = Constant.MSG_CMD_HEAD_SIZE_BYTE;
                        lenMsgData = (int) ByteConvert.bytesToShort(new byte[] {msg[0], msg[1]});
                        msgType = ByteConvert.bytesToInt(msg[FIFTH_BYTE],
                                                        msg[SIXTH_BYTE],
                                                        msg[SEVENTH_BYTE],
                                                        msg[EIGHTH_BYTE]);
                    } else {
                        if (readData(msg, 0, Constant.MSG_VIDEO_HEAD_SIZE_BYTE) < 0) {
                            break;
                        }
                        lenMsgHead = Constant.MSG_VIDEO_HEAD_SIZE_BYTE;
                        lenMsgData = ByteConvert.bytesToInt(new byte[] {msg[FIRST_BYTE],
                                                                msg[SECOND_BYTE],
                                                                msg[THIRD_BYTE],
                                                                msg[FOURTH_BYTE]});
                    }
                    // LogUtil.info(TAG, "Data From CarLifeServer "
                    //              + "Channel = " + mSocketName
                    //              + ", lenMsgHead = " + lenMsgHead + ", "
                    //              + "lenMsgData = " + lenMsgData);
                    System.arraycopy(ByteConvert.intToBytes(lenMsgHead + lenMsgData),
                                                             0,
                                                             head,
                                                             COPY_DEST_POS,
                                                             COPY_LENGTH);

                    lenMsg = lenMsgHead + lenMsgData;
                    if (msg.length < lenMsg) {
                        byte[] tmpMsg = msg;
                        msg = new byte[lenMsg];
                        System.arraycopy(tmpMsg, 0, msg, 0, lenMsgHead);
                    }
                    if (readData(msg, lenMsgHead, lenMsgData) < 0) {
                        break;
                    }

                    if (bulkTransferOut(head, Constant.LEN_OF_MSG_HEAD, msg,
                                        lenMsg) < 0) {
                        LogUtil.info(TAG, "bulkTransferOut fail");
                        break;
                    }
                }

            } catch (Exception ex) {
                LogUtil.info(TAG, "get Exception in ReadThread");
                ex.printStackTrace();
            }
        }
    }

    private int bulkTransferOut(byte[] head, int lenHead, byte[] msg, int lenMsg) {
        synchronized (this) {
            if (bulkTransferOut(head, lenHead) < 0) {
                if (msgType == MSG_CMD_HU_PROTOCOL_VERSION) {
                    LogUtil.info(TAG, "bulkTransferOut fail 1 msg is MSG_CMD_HU_PROTOCOL_VERSION ignore");
                    return 0;
                } else {
                    LogUtil.info(TAG, "bulkTransferOut fail 1");
                    return -1;
                }
            }
            if (bulkTransferOut(msg, lenMsg) < 0) {
                LogUtil.info(TAG, "bulkTransferOut fail 2");
                return -1;
            }

            // After send first package data to MD, continue to run aoa read thread.
            setAoaReadThreadPendingState(false);
            return lenHead + lenMsg;
        }
    }

    private int bulkTransferOut(byte[] data, int len) {
        int ret = -1;
        int cnt = len;
        int readLen = -1;
        int dataLen = 0;
        try {
            if (mUsbDeviceConnection == null || mUsbEndpointOut == null) {
                LogUtil.info(TAG, "mUsbDeviceConnection or mUsbEndpointIn is null");
                throw new IOException();
            }

            if (len <= AOA_MAX_BUFFER_BYTES) {
                ret = mUsbDeviceConnection.bulkTransfer(mUsbEndpointOut, data, len, TIME_OUT);
                //LogUtil.info(TAG, "bulkTransferOut 1 ret:" + ret);
                if (ret <= 0) {
                    LogUtil.info(TAG, "bulkTransferOut error 1: ret = " + ret + " len = " + len);
                    LogUtil.info(TAG, "bulkTransferOut error 1: mUsbEndpointOut = " + mUsbEndpointOut);
                    return ret;
                }
                dataLen = ret;
            } else {
                while (cnt > 0) {
                    readLen = cnt > AOA_MAX_BUFFER_BYTES ? AOA_MAX_BUFFER_BYTES : cnt;
                    System.arraycopy(data, dataLen, mDataBuffer, 0, readLen);
                    ret = mUsbDeviceConnection.bulkTransfer(mUsbEndpointOut, mDataBuffer,
                                                            readLen, TIME_OUT);
                    //LogUtil.info(TAG, "bulkTransferOut 2 ret:" + ret);
                    if (ret <= 0) {
                        LogUtil.info(TAG, "bulkTransferOut error 2: ret = " + ret + " readLen = " + readLen);
                        LogUtil.info(TAG, "bulkTransferOut error 2: mUsbEndpointOut = " + mUsbEndpointOut);
                        return ret;
                    }
                    cnt -= ret;
                    dataLen += ret;
                }
            }

            if (dataLen != len) {
                LogUtil.info(TAG, "bulkTransferOut error 3: dataLen = "
                             + dataLen
                             + ", len = " + len);
                ret = -1;
                throw new IOException();
            }
            return dataLen;
        } catch (Exception ex) {
            LogUtil.info(TAG, "bulkTransferOut catch exception");
            ex.printStackTrace();
            return -1;
        }
    }

    private int bulkTransferIn(byte[] data, int len) {
        int ret = -1;
        int cnt = len;
        int readLen = -1;
        int dataLen = 0;
        try {
            if (mUsbDeviceConnection == null || mUsbEndpointIn == null) {
                LogUtil.info(TAG, "mUsbDeviceConnection or mUsbEndpointIn is null");
                // AOAConnectManager.getInstance().msgDispatchCenter(AOAConnectManager.MsgType
                //         .ConnectStatus, CONNECT_FAILED);
                throw new IOException();
            }

            if (len <= AOA_MAX_BUFFER_BYTES) {
                ret = mUsbDeviceConnection.bulkTransfer(mUsbEndpointIn, data, len, TIME_OUT);
                // LogUtil.info(TAG, "Data From USB bulkTransferIn 1 ret:" + ret);
                if (ret < 0) {
                    LogUtil.info(TAG, "bulkTransferIn error 1: ret = " + ret + " len = " + len);
                    LogUtil.info(TAG, "bulkTransferIn error 1: mUsbEndpointIn = " + mUsbEndpointIn);
                    throw new IOException();
                } else if (ret == 0) {
                    return 0;
                }
                dataLen = ret;
            } else {
                while (cnt > 0) {
                    readLen = cnt > AOA_MAX_BUFFER_BYTES ? AOA_MAX_BUFFER_BYTES : cnt;
                    ret = mUsbDeviceConnection.bulkTransfer(mUsbEndpointIn, mDataBuffer, readLen,
                                                            TIME_OUT);
                    // LogUtil.info(TAG, "Data From USB bulkTransferIn 2 ret:" + ret);
                    if (ret < 0) {
                        LogUtil.info(TAG, "bulkTransferIn error 2: ret = " + ret + " readLen = " + readLen);
                        LogUtil.info(TAG, "bulkTransferIn error 2: mUsbEndpointIn = " + mUsbEndpointIn);
                        throw new IOException();
                    } else if (ret == 0) {
                        continue;
                    }
                    System.arraycopy(mDataBuffer, 0, data, dataLen, ret);
                    cnt -= ret;
                    dataLen += ret;
                }
            }

            if (dataLen != len) {
                LogUtil.info(TAG, "bulkTransferIn error 3: dataLen = "
                             + dataLen + ", len = " + len);
                // AOAConnectManager.getInstance().msgDispatchCenter(AOAConnectManager.MsgType
                //         .ConnectStatus, CONNECT_FAILED);
                throw new IOException();
            }
            return dataLen;
        } catch (Exception ex) {
            LogUtil.info(TAG, "bulkTransferIn catch exception");
            // AOAConnectManager.getInstance().msgDispatchCenter(AOAConnectManager.MsgType
            //         .ConnectStatus, CONNECT_FAILED);
            ex.printStackTrace();
            return -1;
        }

    }

    private void setAoaReadThreadPendingState(boolean pending) {
        sLock.lock();
        if (sIsPendingAoaReadThread != pending) {
            LogUtil.debug(TAG, "setAoaReadThreadPendingState pending:" + pending);
            sIsPendingAoaReadThread = pending;
        }
        sLock.unlock();
    }

    private boolean getAoaReadThreadPendingState() {
        sLock.lock();
        boolean isPendingAoaReadThread = sIsPendingAoaReadThread;
        sLock.unlock();
        return isPendingAoaReadThread;
    }
}
