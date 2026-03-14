package com.google.android.embedded.projection.service;

import android.app.Service;
import android.bluetooth.BluetoothAdapter;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.IBinder;
import android.os.UserManager;
import android.support.annotation.Nullable;
import android.util.Log;
import com.google.android.embedded.projection.AndroidAutoHeadunitLog;

/**
 * Is started when LOCKED_BOOT_COMPLETED is received.  Registers a receiver for ACTION_USER_UNLOCKED
 * and if BT is enabled when it's received, then starts BackgroundService.
 */
public class EarlyBootService extends Service {
    private static final String TAG =
            AndroidAutoHeadunitLog.getTag(EarlyBootService.class.getSimpleName());

    private boolean initialized;
    private final BroadcastReceiver mUserUnlockedReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (!Intent.ACTION_USER_UNLOCKED.equals(intent.getAction())) {
                return;
            }

            if (!launchBackgroundServiceIfBluetoothEnabled(context)) {
                Log.d(TAG, "User unlocked, but no available BT adapter.  Skipping start.");
            }

            stopSelf();
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();

        Log.i(TAG, "Waiting for " + Intent.ACTION_USER_UNLOCKED);
        registerReceiver(mUserUnlockedReceiver, new IntentFilter(Intent.ACTION_USER_UNLOCKED));
        initialized = true;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // This service shouldn't be long running.
        // If it is killed, BackgroundService will eventually be started by BootServiceStarter.
        return START_NOT_STICKY;
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        if (!initialized) {
            return;
        }

        unregisterReceiver(mUserUnlockedReceiver);
        initialized = false;
    }

    public static boolean launchBackgroundServiceIfBluetoothEnabled(Context context) {
        UserManager userManager = context.getSystemService(UserManager.class);
        if (userManager == null || !userManager.isUserUnlocked()) {
            return false;
        }

        BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
        if (adapter != null && adapter.isEnabled()) {
            context.startService(new Intent()
                    .setComponent(new ComponentName(context, BackgroundService.class))
                    .putExtra(BackgroundService.EXTRA_START_REASON,
                            BackgroundService.EXTRA_START_REASON_RFCOMM));
            return true;
        }
        return false;
    }
}
