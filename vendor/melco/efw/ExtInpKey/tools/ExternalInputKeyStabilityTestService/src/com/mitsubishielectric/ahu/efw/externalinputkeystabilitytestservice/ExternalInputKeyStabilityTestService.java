/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.externalinputkeystabilitytestservice;

import android.app.Service;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.util.Log;
import java.util.*;

public class ExternalInputKeyStabilityTestService extends Service {
    private static final String TAG = "ExternalInputKeyStabilityTest";

    private final Messenger mInputMessenger = new Messenger(new IncomingHandler());
    private Map<String, ServiceConnection> mConnections = new HashMap<>();

    // Tests that are in this list will be run by stability test service.
    private final List<Class> mTests =
            Arrays.asList(
                    PressSubscribeTest1.class,
                    PressSubscribeTest2.class,
                    PressSubscribeTest3.class,
                    LongPressSubscribeTest1.class,
                    LongPressSubscribeTest2.class);

    private class TestServiceConnection implements ServiceConnection {
        public void onServiceConnected(ComponentName className, IBinder service) {
            Messenger outputMessenger = new Messenger(service);
            try {
                Message msg = Message.obtain(null, Test.MESSAGE_START_TEST);
                msg.replyTo = mInputMessenger;
                outputMessenger.send(msg);
                Log.i(TAG, "Started: " + className.toShortString());
            } catch (RemoteException e) {
            }
        }

        public void onServiceDisconnected(ComponentName className) {}
    }

    private class IncomingHandler extends Handler {

        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case Test.MESSAGE_TEST_RESULT:
                    String testName = msg.getData().getString("name");
                    String elapsedTime = msg.getData().getString("elapsedTime");
                    onTestResult(testName, elapsedTime);
                    break;
                default:
                    super.handleMessage(msg);
            }
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.i(TAG, "Started");
        for (Class test : mTests) {
            ServiceConnection connection = new TestServiceConnection();
            mConnections.put(test.getName(), connection);
            bindService(new Intent(this, test), connection, Context.BIND_AUTO_CREATE);
        }
        return START_REDELIVER_INTENT;
    }

    private void onTestResult(String testName, String elapsedTime) {
        Log.i(TAG, String.format("%s: elapsed time = %s", testName, elapsedTime));
        unbindService(mConnections.get(testName));
        mConnections.remove(testName);
        if (mConnections.isEmpty()) {
            Log.i(TAG, "Finished");
            stopSelf();
        }
    }
}
