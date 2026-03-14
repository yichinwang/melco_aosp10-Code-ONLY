package com.google.android.embedded.projection;

import android.bluetooth.BluetoothAdapter;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import com.google.android.embedded.projection.service.BackgroundService;

/**
 * Starts the BackgroundService when the system has finished booting.
 * This is a fail-safe in case EarlyBootServiceStarter does not trigger
 * (for example, if EarlyBootService is killed while waiting for ACTION_USER_UNLOCKED).
 */
public class BootServiceStarter extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent.getAction() == null) {
            return;
        }

        switch (intent.getAction()) {
            case Intent.ACTION_BOOT_COMPLETED:
                BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
                if (adapter == null || !adapter.isEnabled()) {
                    break;
                }
                // Fall through
            case Intent.ACTION_MY_PACKAGE_REPLACED:
                context.startService(new Intent()
                        .setComponent(new ComponentName(context, BackgroundService.class))
                        .putExtra(BackgroundService.EXTRA_START_REASON,
                                BackgroundService.EXTRA_START_REASON_RFCOMM));
                break;
            default:
                // Ignore unknown actions
        }
    }
}
