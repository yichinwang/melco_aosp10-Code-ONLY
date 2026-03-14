// Copyright 2014 Google Inc. All Rights Reserved.

package com.google.android.projection.transport;

import android.os.Parcelable;
import androidx.annotation.Nullable;
import com.google.android.projection.logging.Log;
import android.os.SystemClock;
import com.google.android.projection.protocol.AndroidHeadUnitLogging;
import com.google.android.projection.transport.TransportFactory.Callback;
import com.google.android.projection.transport.TransportFactory.FactoryHandle;
import com.google.android.projection.transport.TransportFactory.TransportFactoryDelegate;
import com.google.android.projection.transport.net.TcpTransport;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.tcp.TcpServer;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;

/**
 * TCP server implementation of TransportFactory.
 */
class TcpDelegate implements TransportFactoryDelegate {
    private static final String TAG = AndroidHeadUnitLogging.TAG_TCP_CONNECTION;
    private static final int SOCKET_ACCEPT_TIMEOUT_MILLIS = 1000;
    private static final int RETRY_COUNT = 45;

    private static final TransportFactory.TcpConnectionSocketOptions DEFAULT_SOCKET_OPTIONS =
            new TransportFactory.TcpConnectionSocketOptions();

    private final int mListenPort;
    private ServerSocket mServerSocket;
    private final TransportFactory.TcpConnectionSocketOptions mConnectionSocketOptions;
    private int mFactoryId = -1;
    private TcpServer mTcpServer = null;

    TcpDelegate(int listenPort, int factoryId,
        TransportFactory.TcpConnectionSocketOptions options) {
        mListenPort = listenPort;
        mConnectionSocketOptions = options;
        mFactoryId = factoryId;
        LogUtil.debug(TAG, "TcpDelegate  mFactoryId:" + mFactoryId);
        mTcpServer = TcpServer.getInstance();
    }

    @Override
    public void shutdown(Parcelable device) {
        LogUtil.debug(TAG, "Tcp shutdown device:" + device);
    }

    @Override
    public FactoryHandle tryOpen(Parcelable device, final Callback callback) throws IOException {
        if (device != null) {
            // This listens for incoming connection; doesn't operate on a particular device
            return null;
        }
        final Thread thread = new Thread("TCP server") {
            @Override
            public void run() {
                LogUtil.debug(TAG, "Start try to get socket ");
                int count = 0;
                for (count = 0; count < RETRY_COUNT && !isInterrupted(); count++) {
                    try {
                        if (mTcpServer != null) {
                            Socket socket = mTcpServer.getSocketConnection();
                            if (socket != null) {
                                applySocketOptions(socket);
                                TcpTransport transport = new TcpTransport(socket);
                                callback.onConnected(mFactoryId, transport);
                                break;
                            }
                        }
                        SystemClock.sleep(SOCKET_ACCEPT_TIMEOUT_MILLIS);
                    } catch (IOException ex) {
                        if (!isInterrupted()) {
                            LogUtil.error(TAG, "Can't get socket: " + ex.toString());
                        }
                        break;
                    }
                }
                if (count == RETRY_COUNT || isInterrupted()) {
                    LogUtil.debug(TAG, "Get socket timeout or interrupted, transport onDisconnected");
                    callback.onDisconnected(mFactoryId);
                }
            }
        };
        thread.start();
        return new FactoryHandle() {
            @Override
            public void interrupt() throws Exception {
                LogUtil.debug(TAG, "interrupt thread: " + thread);
                thread.interrupt();
                thread.join();
            }
        };
    }

    private void applySocketOptions(Socket socket) throws SocketException {
        if (mConnectionSocketOptions.readTimeoutInMillis > 0) {
            LogUtil.debug(TAG, "Set read timeout "
                    + mConnectionSocketOptions.readTimeoutInMillis);
            socket.setSoTimeout(mConnectionSocketOptions.readTimeoutInMillis);
        }
        if (mConnectionSocketOptions.readSocketBufferSize > 0) {
            LogUtil.debug(TAG, "Set receive buffer size "
                    + mConnectionSocketOptions.readSocketBufferSize);
            socket.setReceiveBufferSize(mConnectionSocketOptions.readSocketBufferSize);
        }
        if (mConnectionSocketOptions.enableSendNoDelay) {
            LogUtil.debug(TAG, "Enable tcp no delay");
            socket.setTcpNoDelay(mConnectionSocketOptions.enableSendNoDelay);
        }
    }
}
