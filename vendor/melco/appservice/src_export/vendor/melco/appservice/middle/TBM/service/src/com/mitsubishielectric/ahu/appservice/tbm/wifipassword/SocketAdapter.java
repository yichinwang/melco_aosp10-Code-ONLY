/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifipassword;

import static com.mitsubishielectric.ahu.appservice.tbm.Properties.PROR_WIFI_PASSWORD_REQUEST_TIMEOUT;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SOCKAD_CONNECTING_TO;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SOCKAD_DISCONNECTING_DISCONNECTED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SOCKAD_DISCONNECTING_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SOCKAD_DISCONNECTING_FROM;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SOCKAD_DISCONNECTING_SOCKET_CLOSED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SOCKAD_DISCONNECTING_SOCKET_NULL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SOCKAD_READ_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SOCKAD_SUCCESSFULLY_CONNECTED_TO;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SOCKAD_UNABLE_TO_CONNECT_TO;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SOCKAD_WRITE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.tbm.Properties;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.Arrays;
import java.util.Objects;

/**
 * This is an adapter to raw Java socket.
 */
public final class SocketAdapter implements ISocketAdapter {

    private static final int SOCKET_TIMEOUT =
            Properties.getIntProp(PROR_WIFI_PASSWORD_REQUEST_TIMEOUT);
    private static final int MAX_PACKET_SIZE = 256;

    private String mIpAddress;
    private int mPort;
    private Socket mSocket;

    public SocketAdapter(String ipAddress, int port) {
        mIpAddress = Objects.requireNonNull(ipAddress, "IP address should not be null");
        mPort = port;
    }

    @Override
    public boolean connect() {
        boolean result = false;

        try {
            MLog.i(TBM_FUNCTION_ID, SOCKAD_CONNECTING_TO, mIpAddress + ":" + mPort);
            mSocket = new Socket();
            mSocket.setSoTimeout(SOCKET_TIMEOUT);
            mSocket.connect(new InetSocketAddress(mIpAddress, mPort), SOCKET_TIMEOUT);
            MLog.i(TBM_FUNCTION_ID, SOCKAD_SUCCESSFULLY_CONNECTED_TO, mIpAddress + ":" + mPort);
            result = true;
        } catch (Exception e) {
            MLog.w(TBM_FUNCTION_ID, SOCKAD_UNABLE_TO_CONNECT_TO, mIpAddress + ":" + mPort
                    + ": " + e.getMessage());
        }

        return result;
    }

    @Override
    public void disconnect() {
        MLog.i(TBM_FUNCTION_ID, SOCKAD_DISCONNECTING_FROM, mIpAddress + ":" + mPort);

        if (mSocket == null) {
            MLog.w(TBM_FUNCTION_ID, SOCKAD_DISCONNECTING_SOCKET_NULL,
                    mIpAddress + ":" + mPort);
            return;
        }

        if (mSocket.isClosed()) {
            MLog.w(TBM_FUNCTION_ID, SOCKAD_DISCONNECTING_SOCKET_CLOSED,
                    mIpAddress + ":" + mPort);
            return;
        }

        try {
            mSocket.close();
            MLog.i(TBM_FUNCTION_ID, SOCKAD_DISCONNECTING_DISCONNECTED,
                    mIpAddress + ":" + mPort);
        } catch (Exception e) {
            MLog.w(TBM_FUNCTION_ID, SOCKAD_DISCONNECTING_EXCEPTION,
                    mIpAddress + ":" + mPort + ": " + e.getMessage());
        } finally {
            mSocket = null;
        }
    }

    @Override
    public byte[] readBytes() {
        byte[] result = new byte[0];

        if (mSocket.isClosed()) {
            return result;
        }

        try {
            byte[] buffer = new byte[MAX_PACKET_SIZE];
            InputStream is = mSocket.getInputStream();
            int bytesRead = is.read(buffer);
            result = Arrays.copyOf(buffer, bytesRead);
        } catch (Exception e) {
            MLog.w(TBM_FUNCTION_ID, SOCKAD_READ_EXCEPTION, mIpAddress + ":" + mPort + ": "
                    + e.getMessage() + ", " + e.toString());
        }

        return result;
    }

    @Override
    public void writeBytes(byte[] message) {
        try {
            OutputStream os = mSocket.getOutputStream();
            os.write(message);
            os.flush();
        } catch (Exception e) {
            MLog.w(TBM_FUNCTION_ID, SOCKAD_WRITE_EXCEPTION, mIpAddress + ":" + mPort + ": "
                    + e.getMessage() + ", " + e.toString());
        }
    }

}
