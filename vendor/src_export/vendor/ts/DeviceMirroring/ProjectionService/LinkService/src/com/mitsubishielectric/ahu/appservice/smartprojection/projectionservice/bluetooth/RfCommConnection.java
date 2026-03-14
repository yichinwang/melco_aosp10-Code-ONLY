///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    RfCommConnection.java
/// @brief   The class of RFCOMM connection.
/// @details The class of RFCOMM connection.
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

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.os.RemoteException;
import android.util.Pair;

import static com.google.android.projection.proto.WifiDiscoveryProtos.WifiMessageType.MESSAGE_WIFI_CONNECT_STATUS_BT_VALUE;
import static com.google.android.projection.proto.WifiDiscoveryProtos.WifiMessageType.MESSAGE_WIFI_REQUEST_INFO_BT_VALUE;
import static com.google.android.projection.proto.WifiDiscoveryProtos.WifiMessageType.MESSAGE_WIFI_REQUEST_START_BT_VALUE;
import static com.google.android.projection.proto.WifiDiscoveryProtos.WifiMessageType.MESSAGE_WIFI_RESPONSE_INFO_BT_VALUE;
import static com.google.android.projection.proto.WifiDiscoveryProtos.WifiMessageType.MESSAGE_WIFI_RESPONSE_START_BT_VALUE;
import static com.google.android.projection.proto.WifiDiscoveryProtos.WifiMessageType.MESSAGE_WIFI_VERSION_REQUEST_BT_VALUE;
import static com.google.android.projection.proto.WifiDiscoveryProtos.WifiMessageType.MESSAGE_WIFI_VERSION_RESPONSE_BT_VALUE;

import com.google.android.projection.proto.WifiDiscoveryProtos.MessageStatus;
import com.google.android.projection.proto.WifiDiscoveryProtos.WifiConnectStatus;
import com.google.android.projection.proto.WifiDiscoveryProtos.WifiConstants;
import com.google.android.projection.proto.WifiDiscoveryProtos.WifiInfoResponse;
import com.google.android.projection.proto.WifiDiscoveryProtos.WifiSecurityMode;
import com.google.android.projection.proto.WifiDiscoveryProtos.WifiStartRequest;
import com.google.android.projection.proto.WifiDiscoveryProtos.WifiStartResponse;
import com.google.android.projection.proto.WifiDiscoveryProtos.WifiVersionRequest;
import com.google.android.projection.proto.WifiDiscoveryProtos.WifiVersionResponse;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListeningExecutorService;
import com.google.common.util.concurrent.SettableFuture;
import com.google.protobuf.InvalidProtocolBufferException;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.util.concurrent.atomic.AtomicReference;

import javax.annotation.Nullable;

import static com.google.common.util.concurrent.MoreExecutors.directExecutor;

/**
 * The class of RFCOMM connection.
 */

public class RfCommConnection {

    private static final String TAG = "RfCommConnection";

    private static final int LENGTH_SIZE = 2;
    private static final int TYPE_SIZE = 2;
    private static final int HEADER_SIZE = LENGTH_SIZE + TYPE_SIZE;

    private static final byte[] VERSION_REQUEST_MESSAGE = WifiVersionRequest.newBuilder()
            .setMajorVersion(WifiConstants.PROTOCOL_MAJOR_VERSION_VALUE)
            .setMinorVersion(WifiConstants.PROTOCOL_MINOR_VERSION_VALUE)
            .build()
            .toByteArray();


    private RfCommInfo mRfCommInfo;
    private ListeningExecutorService mExecutorService;
    private BluetoothSocket mBluetoothSocket;
    private RfCommConnectionListener mRfCommConnectionListener;

    private final AtomicReference<SettableFuture<ListenableFuture<?>>>
            mConnectionInitializationFuture = new AtomicReference<>();
    private final SettableFuture<?> mConnectionFuture = SettableFuture.create();
    private final AtomicReference<SettableFuture<Void>> mStartProjectionFuture =
            new AtomicReference<>();


    private MessageController mMessageController;

    /**
     * The construction method.
     *
     * @param rfCommInfo RfCommInfo object.
     */
    public RfCommConnection(RfCommInfo rfCommInfo) {
        mRfCommInfo = rfCommInfo;
        LogUtil.info(TAG, "RfCommConnection");
        if (rfCommInfo != null) {
            mExecutorService = rfCommInfo.getExecutorService();
            mBluetoothSocket = rfCommInfo.getBluetoothSocket();
            mRfCommConnectionListener = rfCommInfo.getRfCommConnectionListener();
        }
    }

    /**
     * Starts reading from the connection's <code>BluetoothSocket</code>.
     * Sends a version request message to start version negotiation.
     *
     * @return Future that tracks version negotiation;
     */
    public ListenableFuture<ListenableFuture<?>> start() throws IOException {
        LogUtil.info(TAG, "ListenableFuture");
        if (!mConnectionInitializationFuture.compareAndSet(null, SettableFuture.create())) {
            throw new IllegalStateException("Connection already attempted");
        }
        LogUtil.info(TAG, "ListenableFuture Start create MessageController");
        mMessageController = new MessageController(mBluetoothSocket, mExecutorService);
        mMessageController.startReadingMessages();
        // Start version negotiation.  Will receive a response from the MD with result.
        sendVersionRequestMessage();
        return mConnectionInitializationFuture.get();
    }


    private void sendVersionRequestMessage() {
        try {
            sendMessage(VERSION_REQUEST_MESSAGE, MESSAGE_WIFI_VERSION_REQUEST_BT_VALUE);
            LogUtil.debug(TAG, "Sent version request to MD");
        } catch (IOException ex) {
            // Connection is already being torn down
        }
    }

    private void sendStartResponse(boolean successful) {
        Futures.addCallback(mExecutorService.submit(() -> {
            WifiStartResponse.Builder message = WifiStartResponse.newBuilder();
            if (successful) {
                message.setStatus(MessageStatus.STATUS_SUCCESS);
                //TODO done it later.
                //message.setIpAddress(mHostInfoLocator.getHostIp()).setPort(mPort);
            } else {
                //message.setStatus(MessageStatus.STATUS_PROJECTION_ALREADY_STARTED);
            }
            sendMessage(message.build().toByteArray(), MESSAGE_WIFI_RESPONSE_START_BT_VALUE);
            return null;
        }), new FutureCallback<Void>() {
            @Override
            public void onSuccess(@Nullable Void aVoid) {
                // Yay!
            }

            @Override
            public void onFailure(Throwable ex) {
                LogUtil.error(TAG, "Failed to send start response" + ex);
            }
        }, directExecutor());
    }


    private void sendMessage(byte[] bytes, int type) throws IOException {
        ByteBuffer message = ByteBuffer.allocate(HEADER_SIZE + bytes.length);
        message.putShort((short) bytes.length);
        message.putShort((short) type);
        message.put(bytes);
        if (mMessageController != null) {
            mMessageController.write(message.array());
        }
    }

    /**
     * Returns the remote device.
     *
     * @return The remote device.
     */
    public BluetoothDevice getDevice() {
        if (mBluetoothSocket != null) {
            return mBluetoothSocket.getRemoteDevice();
        }
        return null;
    }

    private void raiseConnectionFailure(Throwable throwable) {
        if (!mConnectionInitializationFuture.get().setException(throwable)) {
            if (!mConnectionFuture.setException(throwable)) {
                LogUtil.warning(TAG, "Didn't signal end of connection");
            }
        }
        shutdown();
    }

    private void shutdown() {
        try {
            if (mBluetoothSocket != null) {
                mBluetoothSocket.close();
            }
        } catch (IOException ex) {
            LogUtil.warning(TAG, "Unexpected exception shutting down connection to " + getDevice());
        }
    }


    private void handleMessage(ByteBuffer header, ByteBuffer payload) {
        LogUtil.info(TAG, "handleMessage");
        Futures.addCallback(mExecutorService.submit(() -> {
            short messageType = header.getShort(LENGTH_SIZE);
            LogUtil.info(TAG, "handleMessage messageType:"
                    + messageType);
            switch (messageType) {
                case MESSAGE_WIFI_REQUEST_INFO_BT_VALUE:
                    handleRequestInfo();
                    break;
                case MESSAGE_WIFI_VERSION_RESPONSE_BT_VALUE:
                    handleVersionResponse(payload);
                    break;
                case MESSAGE_WIFI_CONNECT_STATUS_BT_VALUE:
                    handleConnectStatus(payload);
                    break;
                case MESSAGE_WIFI_REQUEST_START_BT_VALUE:
                    handleStartRequest();
                    break;
                case MESSAGE_WIFI_RESPONSE_START_BT_VALUE:
                    handleStartResponse(payload);
                    break;
                default:
                    LogUtil.warning(TAG, "Received unknown message type=" + messageType);
            }
        }), new FutureCallback<Object>() {
            @Override
            public void onSuccess(Object o) {
                // Yay!
            }

            @Override
            public void onFailure(Throwable ex) {
                LogUtil.error(TAG, "Failed to handle message" + ex);
            }
        }, directExecutor());
    }

    private void handleRequestInfo() {
        LogUtil.debug(TAG, "MD requested WiFi info");
        //respond with wifi info
        WifiInfoResponse wifiResponse = WifiInfoResponse.newBuilder().build();
        //TODO:modify it later.
        //.setWifiSsid(mWifiSsid)
        //.setWifiBssid(mHostInfoLocator.getHostBssid())
        //.setWifiPassword(mWifiPassword)
        //.setWifiSecurityMode(WifiSecurityMode.valueOf(mWifiSecurityType))
        //.build();
        try {
            sendMessage(wifiResponse.toByteArray(), MESSAGE_WIFI_RESPONSE_INFO_BT_VALUE);
        } catch (IOException ex) {
            // Connection is already being torn down
        }
    }

    private void handleVersionResponse(ByteBuffer message) {
        LogUtil.debug(TAG, "MD sent version response");
        try {
            WifiVersionResponse response = WifiVersionResponse.parseFrom(toByteArray(message));
            boolean wirelessSupported =
                    response.getVersionStatus() == MessageStatus.STATUS_SUCCESS;
            if (!wirelessSupported) {
                String error = mBluetoothSocket.getRemoteDevice()
                        + " rejected our protocol version: " + response.getVersionStatus();
                mConnectionInitializationFuture.get().setException(new RemoteException(error));
            }
            if (response.hasDeviceSerial()) {
                //TODO done it later.
                // mDeviceRegistry.associate(mBluetoothSocket.getRemoteDevice(),
                //         response.getDeviceSerial(), wirelessSupported);
            } else {
                LogUtil.warning(TAG, "Version response is missing device serial");
            }
        } catch (InvalidProtocolBufferException ex) {
            mConnectionInitializationFuture.get().setException(ex);
        }

        if (!mConnectionInitializationFuture.get().set(mConnectionFuture)) {
            // This means we already set some exception
            shutdown();
        }
    }

    private void handleConnectStatus(ByteBuffer message) {
        try {
            WifiConnectStatus status = WifiConnectStatus.parseFrom(toByteArray(message));
            LogUtil.info(TAG, "MD sent connection status " + status.getConnectStatus());
        } catch (InvalidProtocolBufferException ex) {
            LogUtil.error(TAG, "Unable to parse connection status: " + ex);
        }
    }

    private void handleStartRequest() {
        LogUtil.debug(TAG, "MD sent start request");
        if (mRfCommConnectionListener != null) {
            //TODO : done it later.
        }
    }

    private void handleStartResponse(ByteBuffer message) {
        try {
            WifiStartResponse response = WifiStartResponse.parseFrom(toByteArray(message));
            MessageStatus status;
            if (!response.hasStatus()) {
                LogUtil.warning(TAG, "Received start response without status");
                status = null;
            } else {
                status = response.getStatus();
            }
            SettableFuture<Void> start = mStartProjectionFuture.getAndSet(null);
            if (start == null) {
                String warning =
                        "Received start response " + status + " without making a start request";
                LogUtil.warning(TAG, warning);
            } else if (status == null || status == MessageStatus.STATUS_SUCCESS) {
                start.set(null);
            } else {
                start.setException(
                        new RemoteException("Non success status received: " + status));
            }
        } catch (InvalidProtocolBufferException ex) {
            LogUtil.error(TAG, "Unable to parse start response: " + ex);
        }
    }

    private byte[] toByteArray(ByteBuffer byteBuffer) {
        if (byteBuffer != null) {
            return byteBuffer.array();
        }
        return null;
    }


    /**
     * Send message or receive message.
     */
    private class MessageController {

        private static final String TAG = "MessageController";
        private final BluetoothSocket mBluetoothSocket;
        private final ListeningExecutorService mExecutorService;
        private InputStream mInputStream;
        private OutputStream mOutputStream;


        /**
         * The construction method.
         *
         * @param bluetoothSocket The client bluetooth socket object.
         */
        public MessageController(BluetoothSocket bluetoothSocket,
                                 ListeningExecutorService executorService) throws IOException {
            mBluetoothSocket = bluetoothSocket;
            mExecutorService = executorService;
            if (mBluetoothSocket != null) {
                mInputStream = mBluetoothSocket.getInputStream();
                mOutputStream = mBluetoothSocket.getOutputStream();
            }
        }

        public void init() {

        }

        void startReadingMessages() {
            LogUtil.info(TAG, "startReadingMessages");
            Futures.addCallback(readMessage(), new FutureCallback<Pair<ByteBuffer, ByteBuffer>>() {
                @Override
                public void onSuccess(Pair<ByteBuffer, ByteBuffer> headerAndMessage) {
                    handleMessage(headerAndMessage.first, headerAndMessage.second);
                    startReadingMessages();
                }

                @Override
                public void onFailure(Throwable e) {
                    LogUtil.debug(TAG, "Error reading over Bluetooth");
                    raiseConnectionFailure(e);
                }
            }, directExecutor());
        }

        private ListenableFuture<Pair<ByteBuffer, ByteBuffer>> readMessage() {
            return mExecutorService.submit(() -> {
                ByteBuffer header = readHeader();
                return Pair.create(header, readPayload(header));
            });
        }

        private ByteBuffer readHeader() throws IOException {
            return readBytes(RfCommConnection.HEADER_SIZE);
        }

        private ByteBuffer readPayload(ByteBuffer header) throws IOException {
            return readBytes(header.getShort(0));
        }

        private ByteBuffer readBytes(int size) throws IOException {
            ByteBuffer buffer = ByteBuffer.allocate(size);
            while (buffer.hasRemaining()) {
                int bytesRead =
                        mInputStream.read(buffer.array(), buffer.position(), buffer.remaining());
                if (bytesRead == -1) {
                    LogUtil.debug(TAG, "Read EOF for RFCOMM to ");
                    throw new EOFException();
                }
                buffer.position(buffer.position() + bytesRead);
            }
            buffer.position(0);
            return buffer;
        }

        void write(byte[] bytes) throws IOException {
            try {
                mOutputStream.write(bytes);
            } catch (IOException ex) {
                LogUtil.debug(TAG, "Couldn't write over Bluetooth");
                raiseConnectionFailure(ex);
                throw ex;
            }
        }
    }

}
