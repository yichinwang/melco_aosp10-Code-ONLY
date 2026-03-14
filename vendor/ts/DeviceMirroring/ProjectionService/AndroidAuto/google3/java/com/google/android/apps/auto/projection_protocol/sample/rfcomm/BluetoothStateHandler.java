package com.google.android.embedded.projection;

import android.bluetooth.BluetoothAdapter;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import com.google.android.embedded.projection.service.BackgroundService;

/**
 * Starts BackgroundService if the Bluetooth adapter is turning on.
 */
public class BluetoothStateHandler extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (BluetoothAdapter.ACTION_STATE_CHANGED.equals(intent.getAction())) {
            int state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR);
            if (state == BluetoothAdapter.STATE_TURNING_ON || state == BluetoothAdapter.STATE_ON) {
                context.startService(new Intent()
                        .setComponent(new ComponentName(context, BackgroundService.class))
                        .putExtra(BackgroundService.EXTRA_START_REASON,
                                BackgroundService.EXTRA_START_REASON_RFCOMM));
            }
        }
    }
}
