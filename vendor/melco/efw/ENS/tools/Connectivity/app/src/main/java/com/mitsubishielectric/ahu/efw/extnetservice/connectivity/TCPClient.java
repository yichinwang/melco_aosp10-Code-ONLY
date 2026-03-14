package com.mitsubishielectric.ahu.efw.extnetservice.connectivity;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.os.Handler;
import android.os.Message;
import android.widget.Toast;
import com.mitsubishielectric.ahu.efw.extnetservice.connectivity.interfaces.ITCPConnect;
import com.mitsubishielectric.ahu.efw.extnetservice.connectivity.interfaces.OnMessageReceived;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;

public class TCPClient extends Thread implements ITCPConnect {

    private static final String TAG = Utils.getTag(TCPClient.class.getSimpleName());
    private static Logger mLog = new Logger(TAG);
    private boolean isConnected = false;
    private Socket mSocket = null;
    private BufferedWriter mWriterBuffer = null;
    private BufferedReader mReaderBuffer = null;
    private String line;
    private Activity mActivity;

    TCPClient(Activity activity) {
        mActivity = activity;
    }

    @SuppressLint("HandlerLeak")
    private Handler handler =
            new Handler() {
                @Override
                public void handleMessage(Message msg) {
                    super.handleMessage(msg);
                    mLog.d("Return: " + line);
                    ((OnMessageReceived) mActivity).messageReceived(line);
                }
            };

    @Override
    public void connect(String ip, int port) {
        if (!isConnected) {
            new Thread() {
                public void run() {
                    try {
                        mSocket = new Socket(ip, port);
                        mWriterBuffer =
                                new BufferedWriter(
                                        new OutputStreamWriter(mSocket.getOutputStream()));
                        mReaderBuffer =
                                new BufferedReader(new InputStreamReader(mSocket.getInputStream()));
                        isConnected = true;
                        ((OnMessageReceived) mActivity).changeTcpConnect(isConnected);

                        char[] buf = new char[2048];
                        int i;
                        while ((i = mReaderBuffer.read(buf, 0, 100)) != -1) {
                            line = new String(buf, 0, i);
                            Message msg = handler.obtainMessage();
                            msg.obj = line;
                            handler.sendMessage(msg);
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                        isConnected = false;
                        mLog.d(e.toString());
                        mActivity.runOnUiThread(
                                () ->
                                        Toast.makeText(
                                                        mActivity,
                                                        "Error: " + e.toString(),
                                                        Toast.LENGTH_LONG)
                                                .show());
                        ((OnMessageReceived) mActivity).changeTcpConnect(isConnected);
                    }
                }
            }.start();
        } else {
            isConnected = false;
            ((OnMessageReceived) mActivity).changeTcpConnect(isConnected);
        }
    }

    @Override
    public void sendMessage(final String message) {
        if (isConnected) {
            new Thread(
                            () -> {
                                try {
                                    mLog.d("send mess=" + message);
                                    mWriterBuffer.write(message);
                                    mWriterBuffer.flush();
                                } catch (IOException e) {
                                    e.printStackTrace();
                                }
                            })
                    .start();
        } else {
            mLog.d("No connect!");
        }
    }

    @Override
    public void stopTCP() {
        try {
            if (mSocket != null) {
                mSocket.shutdownInput();
                mSocket.shutdownOutput();
                mSocket.getInputStream().close();
                mSocket.getOutputStream().close();
                mSocket.close();
                isConnected = false;
            }
        } catch (IOException e) {
            mLog.d(e.getMessage());
        }
    }
}
