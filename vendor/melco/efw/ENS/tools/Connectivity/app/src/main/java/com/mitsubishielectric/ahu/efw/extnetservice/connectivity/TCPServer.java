package com.mitsubishielectric.ahu.efw.extnetservice.connectivity;

import android.app.Activity;
import android.widget.Toast;
import com.mitsubishielectric.ahu.efw.extnetservice.connectivity.interfaces.ITCPConnect;
import com.mitsubishielectric.ahu.efw.extnetservice.connectivity.interfaces.OnMessageReceived;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;

public class TCPServer implements ITCPConnect {

    private static final String TAG = Utils.getTag(TCPServer.class.getSimpleName());
    private static Logger mLog = new Logger(TAG);
    private Activity mActivity;
    private ServerSocket mServerSocket;
    private boolean isConnected = false;
    private boolean flag = true;

    TCPServer(Activity activity) {
        mActivity = activity;
    }

    @Override
    public void connect(String ip, int port) {
        if (!isConnected) {
            new Thread() {
                public void run() {
                    try {
                        mServerSocket = new ServerSocket(port);
                        mLog.d("ServerSocket: " + mServerSocket.toString());
                    } catch (IOException e) {
                        e.printStackTrace();
                        mLog.d(e.toString());
                        Toast.makeText(mActivity, e.toString(), Toast.LENGTH_LONG).show();
                        isConnected = false;
                        ((OnMessageReceived) mActivity).changeTcpConnect(isConnected);
                    }

                    Socket socket = null;
                    try {
                        if (mServerSocket != null) {
                            isConnected = true;
                            mActivity.runOnUiThread(
                                    () ->
                                            ((OnMessageReceived) mActivity)
                                                    .changeTcpConnect(isConnected));
                            socket = mServerSocket.accept();
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }

                    while (flag) {
                        try {
                            assert socket != null;
                            BufferedReader inFromClient =
                                    new BufferedReader(
                                            new InputStreamReader(socket.getInputStream()));
                            DataOutputStream outToClient =
                                    new DataOutputStream(socket.getOutputStream());
                            String text = inFromClient.readLine();
                            mActivity.runOnUiThread(
                                    () -> ((OnMessageReceived) mActivity).messageReceived(text));
                            String reverseTex = text.toUpperCase() + '\n';
                            outToClient.writeBytes(reverseTex);
                        } catch (IOException e) {
                            mLog.d(e.toString());
                            mActivity.runOnUiThread(
                                    () ->
                                            Toast.makeText(
                                                            mActivity,
                                                            e.toString(),
                                                            Toast.LENGTH_LONG)
                                                    .show());
                        }
                    }
                }
            }.start();
        }
    }

    @Override
    public void stopTCP() {
        flag = false;
        try {
            if (mServerSocket != null) {
                mServerSocket.close();
                isConnected = false;
            }
        } catch (IOException e) {
            mLog.d(e.getMessage());
        }
    }

    @Override
    public void sendMessage(String mess) {
        // not used
    }
}
