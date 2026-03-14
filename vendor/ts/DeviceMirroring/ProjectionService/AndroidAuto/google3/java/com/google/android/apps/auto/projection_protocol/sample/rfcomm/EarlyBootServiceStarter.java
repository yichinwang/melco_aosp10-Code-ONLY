package com.google.android.embedded.projection;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import com.google.android.embedded.projection.service.EarlyBootService;

/**
 * Starts EarlyBootService in response to ACTION_LOCKED_BOOT_COMPLETED.
 */
public class EarlyBootServiceStarter extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Intent.ACTION_LOCKED_BOOT_COMPLETED.equals(intent.getAction())) {
            return;
        }

        if (!EarlyBootService.launchBackgroundServiceIfBluetoothEnabled(context)) {
            context.startService(new Intent(context, EarlyBootService.class));
        }
    }
}
