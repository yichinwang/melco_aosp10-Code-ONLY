///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    TcpServer.java
/// @brief   The class of RFCOMM controller.
/// @details Managers establishing TCP connection and listens for connected
/// @version 1.0
/// @author  shuo-zhang
/// @date    2019-11-15
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2019-11-15                  shuo-zhang                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.tcp;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;

import java.util.Set;
import java.util.HashSet;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.util.Iterator;

import android.os.SystemClock;

/**
 * The class of tcp controller.
 */

public class TcpServer {

    private static final String TAG = "TcpServer";
    private static final int PORT = 9998;
    private static final int RETRY_WAIT_TIME = 100;
    private TcpServerThread mTcpServerThread = null;
    private Set<Socket> mConnectSocketSet = new HashSet<Socket>();
    private ServerSocket mServerSocket;

    private boolean mRunTcpServer = false;

    private static class TcpServerInner {
        private static TcpServer tcpServer = new TcpServer();
    }

    /**
     * Start TcpServerThread.
     */
    public void startTcpServerThread() {
        LogUtil.verbose(TAG, "startTcpServerThread is invoke!");
        if (mTcpServerThread != null) {
            stopTcpServerThread();
        }
        mRunTcpServer = true;
        mTcpServerThread = new TcpServerThread();
        mTcpServerThread.start();
    }

    /**
     * Stop TcpServerThread.
     */
    public void stopTcpServerThread() {
        LogUtil.verbose(TAG, "stopTcpServerThread is invoke!");
        mRunTcpServer = false;
        if (mTcpServerThread != null) {
            mTcpServerThread.interrupted();
            mTcpServerThread.stopThread();
            mTcpServerThread = null;
        }
    }

    private class TcpServerThread extends Thread {

        public void stopThread() {
            closeServerSocket();
        }

        private void createServerSocket() {
            try {
                if (mServerSocket == null) {
                    mServerSocket = new ServerSocket(PORT);
                    mServerSocket.setReuseAddress(true);
                }
            } catch (IOException exception) {
                LogUtil.error(TAG, "Failed to start tcp " +  exception.toString());
            }
        }

        public boolean checkServerSocket() {
            //CACDF-166910 Add this function only for modify SonarQube check.
            return ((mServerSocket != null) ? true : false);
        }

        @Override
        public void run() {
            LogUtil.verbose(TAG, "TcpServerThread start");
            createServerSocket();
            while (mRunTcpServer && !isInterrupted()) {
                if (mServerSocket == null) {
                    LogUtil.verbose(TAG, "mServerSocket is null retry");
                    SystemClock.sleep(RETRY_WAIT_TIME);
                    createServerSocket();
                    continue;
                }
                try {
                    Socket socket = null;
                    if (checkServerSocket()) {
                        LogUtil.debug(TAG, "Socket start accept");
                        socket = mServerSocket.accept();
                    } else {
                        LogUtil.verbose(TAG, "mServerSocket is null need recreate again");
                        continue;
                    }
                    receiveNewClient(socket);
                } catch (SocketTimeoutException ex) {
                    if (isInterrupted()) {
                        continue;
                    }
                    LogUtil.debug(TAG, "Socket accept timed out; retrying");
                } catch (IOException ex) {
                    if (!isInterrupted()) {
                        LogUtil.error(TAG, "Can't listen to socket: " + ex);
                    }
                    continue;
                }
            }
        }
    }

    public static TcpServer getInstance() {
        return TcpServerInner.tcpServer;
    }


    /**
     * close Tcp server socket.
     */
    private synchronized void closeServerSocket() {
        if (mServerSocket != null) {
            try {
                LogUtil.debug(TAG, "Tcp close server socket");
                mServerSocket.close();
            } catch (IOException ex) {
                LogUtil.debug(TAG, "Can't close server socket: " + ex);
            }
            mServerSocket = null;
        }
    }

    /**
     * receive new Tcp connection.
     */
    private void receiveNewClient(Socket socket) {
        LogUtil.debug(TAG, "receiveNewClient socket:" + socket);
        if (mConnectSocketSet != null) {
            mConnectSocketSet.add(socket);
        }
    }

    /**
     * get Tcp connection.
     */
    public Socket getSocketConnection() {
        Socket socket = null;
        Iterator<Socket> it = mConnectSocketSet.iterator();
        while (it.hasNext()) {
            socket = (Socket) it.next();
        }
        if (socket != null) {
            mConnectSocketSet.remove(socket);
        }
        LogUtil.debug(TAG, "getSocketConnection socket:" + socket);
        return socket;
    }

    /**
     * get Tcp connection.
     */
    public void clearSocketConnection() {
        LogUtil.debug(TAG, "clearSocketConnection is invoke!");
        if (mConnectSocketSet != null) {
            Socket socket = null;
            Iterator<Socket> it = mConnectSocketSet.iterator();
            while (it.hasNext()) {
                socket = (Socket) it.next();
                try {
                    if (socket != null) {
                        LogUtil.debug(TAG, "close socket:" + socket);
                        socket.close();
                    }
                } catch (IOException ioEx) {
                    LogUtil.debug(TAG, "clear close ioEx:" + ioEx);
                }
            }
            mConnectSocketSet.clear();
        }
    }
}
