// Copyright 2014 Google Inc. All Rights Reserved.

package com.google.android.projection.transport.net;

import android.util.Log;

import com.google.android.projection.protocol.AndroidHeadUnitLogging;
import com.google.android.projection.transport.StreamTransport;

import java.io.IOException;
import java.net.Socket;
import java.net.SocketException;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;

/**
 * GalReceiver.Transport implementation based on TCP socket.
 */
public class TcpTransport extends StreamTransport {
    private static final String TAG = AndroidHeadUnitLogging.TAG_TCP_CONNECTION;
    private final Socket mSocket;

    public TcpTransport(Socket socket) throws IOException {
        super(socket.getInputStream(), socket.getOutputStream());
        mSocket = socket;
    }

    @Override
    public void stopTransport(StopReason reason) {
        super.stopTransport(reason);
        try {
            mSocket.close();
        } catch (IOException e) {
            LogUtil.debug(TAG, "stopTransport Can't close socket: " + e);
        }
    }

    @Override
    public int onRetrieveTcpReceiveBufferSize() throws SocketException {
        int receiveBufferSize = mSocket.getReceiveBufferSize();
        LogUtil.debug(TAG, "onRetrieveTcpReceiveBufferSize receiveBufferSize:" + receiveBufferSize);
        return receiveBufferSize;
    }

    @Override
    public int onRetrieveTcpReadTimeout() throws SocketException {
        int socketTimeout = mSocket.getSoTimeout();
        LogUtil.debug(TAG, "onRetrieveTcpReadTimeout socketTimeout:" + socketTimeout);
        return socketTimeout;
    }

    @Override
    public int onRetrieveTcpSendBufferSize() throws SocketException {
        int sendBufferSize = mSocket.getSendBufferSize();
        LogUtil.debug(TAG, "onRetrieveTcpSendBufferSize sendBufferSize:" + sendBufferSize);
        return sendBufferSize;
    }

    @Override
    public void onApplyTcpReadTimout(int readTimeout) throws SocketException {
        LogUtil.debug(TAG, "onApplyTcpReadTimout  readTimeout:" + readTimeout);
        mSocket.setSoTimeout(readTimeout);
    }

    @Override
    public void onApplyTcpSendBufferSize(int sendBufferSize) throws SocketException {
        LogUtil.debug(TAG, "onApplyTcpSendBufferSize sendBufferSize:" + sendBufferSize);
        mSocket.setSendBufferSize(sendBufferSize);
    }

    @Override
    public void onApplyTcpReceiveBufferSize(int receiveBufferSize) throws SocketException {
        LogUtil.debug(TAG, "onApplyTcpSendBufferSize receiveBufferSize:" + receiveBufferSize);
        mSocket.setReceiveBufferSize(receiveBufferSize);
    }
}
