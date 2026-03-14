/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extendedservicemanager.esmtestapp;

import static android.content.Context.BIND_AUTO_CREATE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ACCESS_MELCO_SERVICES;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_PACKAGE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_REBOOT_ACTION_INTENT;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import java.util.Set;
import java.util.function.Consumer;

public class EsmAdapter extends BroadcastReceiver {
    private static final String TAG = "EsmTestApp.EsmAdapter";
    private final Consumer<ExtSrvManager> mConnectionCallback;

    public EsmAdapter(Consumer<ExtSrvManager> connectionCallback) {
        mConnectionCallback = connectionCallback;
    }

    public void connectToEsm(Context context) {
        ServiceConnection sConn;
        Intent intent;
        intent = new Intent();
        intent.setClassName(ESM_PACKAGE, ESM_SERVICE);
        sConn =
                new ServiceConnection() {
                    public void onServiceConnected(ComponentName name, IBinder binder) {
                        Log.i(TAG, "onServiceConnected for ESM");
                        if (binder == null) {
                            Log.e(TAG, "ESM binder is null!");
                        } else {
                            Log.i(TAG, "Got ESM binder!");
                            ExtSrvManager.setBinder(binder);
                            ExtSrvManager mInstance = ExtSrvManager.getInstance();
                            if (mInstance != null) {
                                Log.i(TAG, "Successfully connected to ESM!");
                                mConnectionCallback.accept(mInstance);
                            } else {
                                Log.e(TAG, "ExtSrvManager instance is null, even Binder is set!");
                            }
                        }
                    }

                    public void onServiceDisconnected(ComponentName name) {
                        Log.i(TAG, "ESM disconnected");
                    }
                };

        try {
            context.bindService(intent, sConn, BIND_AUTO_CREATE);
        } catch (SecurityException e) {
            Log.e(TAG, "Not allowed to bind to ESM: " + e.getMessage());
        }

        setupEsmReceivers(context);
    }

    private void setupEsmReceivers(Context context) {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ESM_REBOOT_ACTION_INTENT);
        intentFilter.addAction(ESM_FW_SERVICE_REBOOT_ACTION_INTENT);
        context.registerReceiver(this, intentFilter, ACCESS_MELCO_SERVICES, null);
    }

    private void onEsmReboot(Intent intent) {
        Log.i(TAG, "ESM restarted, updating binder...");
        final IBinder esmBinder = intent.getExtras().getBinder(ESM_SERVICE);
        ExtSrvManager.setBinder(esmBinder);
        mConnectionCallback.accept(ExtSrvManager.getInstance());
    }

    private void onFwReboot(Intent intent) {
        final Bundle bundle = intent.getExtras();

        if (bundle != null) {
            Set<String> services = bundle.keySet();

            for (final String sv : services) {
                Log.i(TAG, sv + " restarted!");
            }
        } else {
            Log.w(TAG, "Got FW reboot broadcast, but bundle is null!");
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        switch (intent.getAction()) {
            case ESM_REBOOT_ACTION_INTENT:
                onEsmReboot(intent);
                break;
            case ESM_FW_SERVICE_REBOOT_ACTION_INTENT:
                onFwReboot(intent);
                break;
            default:
                Log.w(TAG, "Got unknown intent action!");
                break;
        }
    }
}
