/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.externalinputkeystabilitytestservice;

import android.app.Service;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Test extends Service {

    public static final int MESSAGE_START_TEST = 1;
    public static final int MESSAGE_TEST_RESULT = 2;

    private final Messenger mInputMessenger = new Messenger(new IncomingHandler());
    private Messenger mOutputMessenger = null;
    private ExecutorService mExecutor = Executors.newSingleThreadExecutor();

    private class IncomingHandler extends Handler {
        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case MESSAGE_START_TEST:
                    mOutputMessenger = msg.replyTo;
                    onStartTest();
                    break;
                default:
                    super.handleMessage(msg);
            }
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return mInputMessenger.getBinder();
    }

    public void run() {}

    private void onStartTest() {
        Intent intent = new Intent();
        intent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
        bindService(
                intent,
                new ServiceConnection() {
                    public void onServiceConnected(ComponentName className, IBinder service) {
                        ExtSrvManager.setBinder(service);
                        ExternalInputKeyManager.setBinder(
                                ExtSrvManager.getInstance()
                                        .getService(Const.EXTERNAL_INPUT_KEY_SERVICE));
                        unbindService(this);
                        startTest();
                    }

                    public void onServiceDisconnected(ComponentName className) {
                        ExternalInputKeyManager.setBinder(null);
                        ExtSrvManager.setBinder(null);
                    }
                },
                BIND_AUTO_CREATE);
    }

    private void startTest() {
        Instant startTime = Instant.now();
        try {
            mExecutor.submit(this::run).get();
        } catch (Exception e) {
        }
        Instant endTime = Instant.now();
        Duration elapsedTime = Duration.between(startTime, endTime);

        Bundle data = new Bundle();
        data.putString("name", this.getClass().getName());
        data.putString("elapsedTime", elapsedTime.toString());

        Message testResult = Message.obtain(null, Test.MESSAGE_TEST_RESULT);
        testResult.setData(data);
        try {
            mOutputMessenger.send(testResult);
        } catch (RemoteException e) {
        }
    }
}
