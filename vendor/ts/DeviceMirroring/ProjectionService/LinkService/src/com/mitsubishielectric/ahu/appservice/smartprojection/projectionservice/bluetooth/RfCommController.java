///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    RfCommController.java
/// @brief   The class of RFCOMM controller.
/// @details Managers establishing RFCOMM connection and listens for connected
/// by Client bluetooth device.
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-25
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-25                  bing-song                 Create.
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

import com.google.android.projection.proto.WifiDiscoveryProtos.WifiStartRequest;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;

import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListeningExecutorService;
import com.google.common.util.concurrent.MoreExecutors;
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

public class RfCommController {

    private static final String TAG = "RfCommController";
    // Unique uuid used only by Android Auto
    private static final UUID KNOWN_UUID = UUID.fromString("4de17a00-52cb-11e6-bdf4-0800200c9a66");
    // private static final UUID KNOWN_UUID_CARPLAY = UUID
    //    .fromString("00000000-deca-fade-deca-deafdecacafe");
    private static final UUID KNOWN_UUID_CARPLAY = UUID
            .fromString("fecacade-afde-cade-defa-cade00000000");
    private static final UUID UUID_IAP = UUID
        .fromString("00000000-deca-fade-deca-deafdecacafe");

    private static final String SDP_NAME = "Android Auto Bluetooth RFCOMM Device";
    private static final int RFCOMM_SOCKET_SLEEP_1000 = 1000;

    private BluetoothAdapter mBluetoothAdapter;

    /**
     * The connected bluetooth device.
     */
    private final Map<BluetoothDevice, RfCommConnection> mConnectedDevices =
            new ConcurrentHashMap<>();

    private RfCommConnectionListener mRfCommConnectionListener;
    private RfcommServerThread mRfcommServerThread = null;

    private CarPlayRfCommController mCarPlayRfCommController  = null;

    public static final int MAX_DEVICE_SIZE = 4 ;
    private static final int DEFAULT_LOAD_FACTOR = 16;
    private Map<BluetoothDevice,BluetoothSocket> mRemoteDevices = new LinkedHashMap<BluetoothDevice,
            BluetoothSocket>(MAX_DEVICE_SIZE,DEFAULT_LOAD_FACTOR,true);

    private ListeningExecutorService mExecutorService;

    private Object  mLock = new Object();

    private static class RfCommControllerInner {
        private static RfCommController rfCommController = new RfCommController();
    }

    private boolean mRunRfcommServer = false;

    /**
     * Start RfcommServerThread.
     */
    public void startRfcommServerThread() {
        LogUtil.verbose(TAG, "startRfcommServerThread is invoke!");
        if (mRfcommServerThread != null) {
            stopRfcommServerThread();
        }
        mRunRfcommServer = true;
        mRfcommServerThread = new RfcommServerThread(mBluetoothAdapter);
        mRfcommServerThread.start();
    }

    /**
     * Start CarPlay RfcommServerThread.
     */
    public void startCarPlayRfcommServerThread() {
        if (mCarPlayRfCommController != null) {
            mCarPlayRfCommController.startRfcommServerThread();
        }
    }

    /**
     * Stop CarPlay RfcommServerThread.
     */
    public void stopCarPlayRfcommServerThread() {
        if (mCarPlayRfCommController != null) {
            mCarPlayRfCommController.stopRfcommServerThread();
        }
    }

    /**
     * Stop RfcommServerThread.
     */
    public void stopRfcommServerThread() {
        LogUtil.verbose(TAG, "stopRfcommServerThread is invoke!");
        mRunRfcommServer = false;
        if (mRfcommServerThread != null) {
            mRfcommServerThread.stopThread();
            mRfcommServerThread.interrupted();
            mRfcommServerThread = null;
        }
    }

    private class RfcommServerThread extends Thread {
        private BluetoothAdapter mAdapter = null;
        private BluetoothServerSocket mSocket = null;

        public RfcommServerThread(BluetoothAdapter adapter) {
            mAdapter = adapter;
        }

        public void stopThread() {
            //CACDF-163162 update null object reference
            synchronized (mLock) {
                if (mSocket != null) {
                    LogUtil.debug(TAG, "Force close server socket to interrupt accept() method!");
                    try {
                        mSocket.close();
                        mSocket = null;
                    } catch (IOException ex) {
                        LogUtil.error(TAG, "mSocket close error: " + ex.toString());
                    }
                }
            }
        }

        @Override
        public void run() {
            LogUtil.verbose(TAG, "RfcommServerThread start, adapter " + mAdapter);
            while (mRunRfcommServer) {
                if (mAdapter != null) {
                    if (mSocket == null) {
                        try {
                            if (!mAdapter.isEnabled()) {
                                LogUtil.info(TAG, "Bluetooth is close continue");
                                SystemClock.sleep(RFCOMM_SOCKET_SLEEP_1000);
                                continue;
                            }
                            mSocket = mAdapter.listenUsingRfcommWithServiceRecord(
                                    SDP_NAME, KNOWN_UUID);
                            LogUtil.info(TAG, "Get BT server socket: " + mSocket);
                        } catch (IOException excep) {
                            LogUtil.error(TAG, "listen error: " + excep.toString());
                            SystemClock.sleep(RFCOMM_SOCKET_SLEEP_1000);
                            continue;
                        }
                    }
                    if (mSocket != null) {
                        LogUtil.verbose(TAG, "Try to accepting connection request...");
                        try {
                            BluetoothSocket clientSocket = mSocket.accept();
                            LogUtil.info(TAG, "Get BT client socket: " + clientSocket);
                            if (clientSocket != null) {
                                if (!checkRfcommServerThread()) {
                                    LogUtil.debug(TAG,
                                        "Should stop rfcomm server here, close client socket");
                                    closeSocket(clientSocket);
                                    break;
                                }
                                RfCommController.this.receiveNewClientSocket(clientSocket);
                            }
                        } catch (IOException excep) {
                            LogUtil.error(TAG, "accept error: " + excep.toString());
                            synchronized (mLock) {
                                if (mSocket != null) {
                                    LogUtil.error(TAG, "start close mSocket!");
                                    try {
                                        mSocket.close();
                                        mSocket = null;
                                    } catch (IOException ex) {
                                        LogUtil.error(TAG, "mSocket close error: " + ex.toString());
                                    }
                                }
                            }
                            SystemClock.sleep(RFCOMM_SOCKET_SLEEP_1000);
                            continue;
                        }
                    }
                }
            }
        }

        public boolean checkRfcommServerThread() {
            //CACDF-166910 Add this function only for modify SonarQube check.
            return mRunRfcommServer;
        }
    }

    public static RfCommController getInstance() {
        return RfCommControllerInner.rfCommController;
    }

    /**
     * update socket map and notify aap.
     *
     * @param client The remote bluetooth socket.
     */
    public void receiveNewClientSocket(BluetoothSocket client) {
        if (client != null) {
            BluetoothDevice remoteDevice = client.getRemoteDevice();
            LogUtil.verbose(TAG, "new client: " + client + " device: " + remoteDevice);

            if (mRemoteDevices != null) {
                int size = mRemoteDevices.size() ;
                LogUtil.info(TAG,"receiveNewClientSocket remote device size:" + size);
                if (size >= MAX_DEVICE_SIZE) {
                    removeBluetoothSocket();
                }
                BluetoothSocket oldSocket = mRemoteDevices.get(remoteDevice);
                LogUtil.info(TAG,"receiveNewClientSocket oldSocket:" + oldSocket);
                if (oldSocket != null) {
                    closeSocket(oldSocket);
                }
                mRemoteDevices.put(remoteDevice,client);
            }
            LogUtil.info(TAG,"receiveNewClientSocket notify new socket");
            if (mRfCommConnectionListener != null) {
                mRfCommConnectionListener.onConnectedTo(client);
            }
        }
    }

    private void removeBluetoothSocket() {
        if (mRemoteDevices != null) {
            Iterator<BluetoothDevice> iterator = mRemoteDevices.keySet().iterator();
            while (iterator.hasNext()) {
                BluetoothDevice device = iterator.next();
                if (device != null) {
                    BluetoothSocket socket = mRemoteDevices.get(device) ;
                    String address = device.getAddress();
                    boolean isConnected = isConnectedDevice(address);
                    LogUtil.info(TAG,"address:" + address + " isConnected:" + isConnected);
                    if (!isConnected) {
                        closeSocket(socket);
                        mRemoteDevices.remove(device);
                        break;
                    }
                }
            }
        }
    }

    private boolean isConnectedDevice(String address) {
        boolean isConnected = false ;
        LinkController linkController = LinkController.getInstance();
        List<DeviceMirrorDevice> deviceList = linkController.getCurrConnectedDevice();
        if (deviceList != null) {
            for (DeviceMirrorDevice device : deviceList) {
                if (device != null && device.isWireLessLink() && device.isAapMode()
                        && device.getBluetoothDevice() != null) {
                    String btAddress = device.getBluetoothDevice().getAddress();
                    if (!TextUtils.isEmpty(address) && address.equals(btAddress)) {
                        isConnected = true;
                        break;
                    }
                }
            }
        }
        return isConnected;
    }

    /**
     * remove Rfcomm connetion from Map.
     *
     * @param device The bluetooth device.
     */
    public void removeRfcommMap(BluetoothDevice device) {
        if (mRemoteDevices != null && device != null && mRemoteDevices.containsKey(device)) {
            BluetoothSocket bluetoothSocket = mRemoteDevices.get(device) ;
            if (bluetoothSocket != null) {
                try {
                    LogUtil.info(TAG, "bluetoothSocket close start:"
                            + bluetoothSocket.isConnected());
                    bluetoothSocket.close();
                    LogUtil.info(TAG, "bluetoothSocket close end:"
                            + bluetoothSocket.isConnected());
                } catch (IOException exception) {
                    LogUtil.info(TAG, "removeRfcommMap close exception:" + exception);
                    exception.printStackTrace();
                }
            }
            mRemoteDevices.remove(device);
        }
    }

    /**
     * Check if Rfcomm connected.
     *
     * @param device The bluetooth device.
     */
    public boolean isRfcommConnected(BluetoothDevice device) {
        LogUtil.info(TAG,"isRfcommConnected device :" + device);
        if (mRemoteDevices != null && device != null && mRemoteDevices.containsKey(device)) {
            BluetoothSocket bluetoothSocket = mRemoteDevices.get(device) ;
            if (bluetoothSocket != null && bluetoothSocket.isConnected()) {
                LogUtil.info(TAG, "bluetoothSocket is connected");
                return true;
            } else {
                LogUtil.info(TAG, "bluetoothSocket is not connected");
                closeSocket(bluetoothSocket);
                mRemoteDevices.remove(device);
                return false;
            }
        } else {
            LogUtil.info(TAG, "bluetoothSocket is not in rfcomm list");
            return false;
        }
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
     * The init method .
     */
    public void init(Context context) {
        mExecutorService = MoreExecutors.listeningDecorator(Executors.newCachedThreadPool());
        mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

        mCarPlayRfCommController = new CarPlayRfCommController();
    }

    /**
     * The method of start RFCOMM server.
     */
    public void startRfCommServer() {
        LogUtil.info(TAG, "startRfCommServer");
        startRfcommServerThread();
    }

    /**
     * Begins connecting to remote bluetooth sockeet.
     *
     * @param bluetoothSocket The remote bluetooth socket.
     */
    private void startRfCommConnection(final BluetoothSocket bluetoothSocket) {
        LogUtil.info(TAG, "startRfCommConnection bluetoothSocket:" + bluetoothSocket);
        if (mExecutorService != null && bluetoothSocket != null) {
            //ListenableFuture object,first parameter.
            ListenableFuture future = mExecutorService.submit(() -> {
                RfCommInfo rfCommInfo = createRfCommInfo(bluetoothSocket);
                RfCommConnection rfCommConnection = new RfCommConnection(rfCommInfo);
                ListenableFuture rfCommFuture = null;
                try {
                    LogUtil.info(TAG, "startRfCommConnection rfCommConnection.start() :");
                    rfCommFuture = rfCommConnection.start();
                    handleConnectionLifecycle(rfCommConnection, rfCommFuture, bluetoothSocket);
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            });

            //FutureCallback object,second parameter.
            FutureCallback callback = new FutureCallback() {
                @Override
                public void onSuccess(@Nullable Object o) {
                }

                @Override
                public void onFailure(Throwable throwable) {

                }
            };
            LogUtil.info(TAG, "startRfCommConnection addCallback:");
            Futures.addCallback(future, callback, mExecutorService);
        }
    }


    private void handleConnectionLifecycle(final RfCommConnection connection,
                                           ListenableFuture<ListenableFuture<?>> lifecycle,
                                           final BluetoothSocket bluetoothSocket) {
        LogUtil.info(TAG, "handleConnectionLifecycle connection:" + connection);
        if (connection != null) {
            final BluetoothDevice device = connection.getDevice();
            // First callback tracks version exchange.  If this fails, the MD is not supported.
            Futures.addCallback(lifecycle, new FutureCallback<ListenableFuture<?>>() {
                @Override
                public void onSuccess(ListenableFuture<?> connectionLife) {
                    LogUtil.info(TAG, "Usable connection established with " + device);
                    mConnectedDevices.put(device, connection);
                    mRfCommConnectionListener.onConnectedTo(bluetoothSocket);
                    // Second callback returns failure when RFCOMM has exited to this MD
                    Futures.addCallback(connectionLife, new FutureCallback<Object>() {
                        @Override
                        public void onSuccess(Object o) {
                            // Never called
                        }

                        @Override
                        public void onFailure(Throwable e) {
                            LogUtil.info(TAG, "Disconnected from " + device);
                            mConnectedDevices.remove(device);
                            // TODO Compilation exception 
                            // mRfCommConnectionListener.onDisconnectedFrom(device);
                            mRfCommConnectionListener.onDisconnectedFrom(bluetoothSocket);
                        }
                    }, mExecutorService);
                }

                @Override
                public void onFailure(Throwable ex) {
                    LogUtil.error(TAG, "Failed to execute connection with " + device, ex);
                }
            }, mExecutorService);
        }
    }


    private RfCommInfo createRfCommInfo(BluetoothSocket bluetoothSocket) {
        LogUtil.info(TAG, "createRfCommInfo");
        RfCommInfo rfCommInfo = new RfCommInfo();
        if (bluetoothSocket != null) {
            rfCommInfo.setExecutorService(mExecutorService);
            rfCommInfo.setBluetoothSocket(bluetoothSocket);
        }
        return rfCommInfo;
    }

    public void registRfCommListener(RfCommConnectionListener rfCommConnectionListener) {
        mRfCommConnectionListener = rfCommConnectionListener;
    }

    public void unRegistRfCommListener() {
        mRfCommConnectionListener = null;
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
        if (mCarPlayRfCommController != null) {
            return mCarPlayRfCommController.getCarPlayBluetoothSocket(device, isAutoReConnect);
        } else {
            return null;
        }
    }

    /**
     * CarPlay connection failed because of timeout.
     */
    public void connectTimeOut() {
        if (mCarPlayRfCommController != null) {
            mCarPlayRfCommController.connectTimeOut();
        }
    }

    /**
     * set cancel connect CarPlay flag.
     */
    public void setCancelCarplayRfcomm(boolean isCancel) {
        if (mCarPlayRfCommController != null) {
            mCarPlayRfCommController.setCancelCarplayRfcomm(isCancel);
        }
    }

    /**
     * Stop CarPlay Rfcomm retry when cp/cl/aap connection starting.
     */
    public void stopCarplayRfcommRetry() {
        if (mCarPlayRfCommController != null) {
            mCarPlayRfCommController.stopCarplayRfcommRetry();
        }
    }

    /**
     * get CarPlay Bluetooth Connect flag.
     */
    public boolean isCarPlayBluetoothConnect() {
        boolean ret = false;
        if (mCarPlayRfCommController != null) {
            ret = mCarPlayRfCommController.isCarPlayBluetoothConnect();
        }
        return ret;
    }

}
