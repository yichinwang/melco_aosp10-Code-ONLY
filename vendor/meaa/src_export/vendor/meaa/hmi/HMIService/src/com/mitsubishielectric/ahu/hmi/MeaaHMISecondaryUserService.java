/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi;

import android.app.Service;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.Messenger;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.io.FileDescriptor;
import java.io.PrintWriter;

public class MeaaHMISecondaryUserService extends Service {

    private static final String TAG = MeaaHMISecondaryUserService.class.getSimpleName();
    private final Handler mHandler = new Handler(Looper.getMainLooper());
    private final Messenger mMessenger = new Messenger(new IncomingHandler());

    @Override
    public void onCreate() {
        super.onCreate();
        ((MeaaHMIApplication) getApplication()).startSecondaryUserServicesIfNeeded();
        GLog.d(TAG, "call onCreate");
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return mMessenger.getBinder();
    }

    @Override
    protected void dump(FileDescriptor fd, PrintWriter pw, String[] args) {
        MeaaHMI[] services = ((MeaaHMIApplication) getApplication()).getServices();
        if (args == null || args.length == 0) {
            for (MeaaHMI ui : services) {
                pw.println("dumping service: " + ui.getClass().getName());
                ui.dump(fd, pw, args);
            }
        } else {
            String svc = args[0];
            for (MeaaHMI ui : services) {
                String name = ui.getClass().getName();
                if (name.endsWith(svc)) {
                    ui.dump(fd, pw, args);
                }
            }
        }
    }


    // Handler of incoming messages from clients.
    private class IncomingHandler extends Handler {
        Bundle bundle = null;

        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {
                default:
                    super.handleMessage(msg);
            }
        }
    }

}

