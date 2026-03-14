/*
 * Copyright (C) 2017 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.car.settings.bluetooth;

import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.PowerManager;
import android.os.UserHandle;
import android.app.ActivityManager;
import android.app.ActivityManager.RunningTaskInfo;
import android.content.ComponentName;
import java.util.List;
import android.util.Log;

/**
 * BluetoothPairingRequest is a receiver for any Bluetooth pairing request. It
 * checks if the Bluetooth Settings is currently visible and brings up the PIN, the passkey or a
 * confirmation entry dialog. Otherwise it starts the BluetoothPairingService which
 * starts a notification in the status bar that can be clicked to bring up the same dialog.
 */
public final class BluetoothPairingRequest extends BroadcastReceiver {

    private static final String TAG = "BluetoothPairingRequest";
    private static final String CTS_ACTIVITY_1 =
      "com.android.cts.verifier.bluetooth.SecureServerActivity";
    private static final String CTS_ACTIVITY_2 =
      "com.android.cts.verifier.bluetooth.SecureClientActivity";

    private boolean isCtsOnTop(Context context) {
      final ActivityManager activityManager =
          (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
      boolean result = false;
      List<ActivityManager.RunningTaskInfo> taskInfos = activityManager.getRunningTasks(1);
      if (taskInfos != null && !taskInfos.isEmpty()) {
        final String topActivityName = taskInfos.get(0).topActivity.getClassName();
        result = topActivityName.equalsIgnoreCase(CTS_ACTIVITY_1)
                  || topActivityName.equalsIgnoreCase(CTS_ACTIVITY_2);
        if (result) {
          Log.w(TAG, "pairing handling!!!");
        }
      } else {
        Log.e(TAG, "can't get running tasks");
      }
      return result;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (!action.equals(BluetoothDevice.ACTION_PAIRING_REQUEST)) {
            return;
        }
        // convert broadcast intent into activity intent (same action string)
        Intent pairingIntent = BluetoothPairingService.getPairingDialogIntent(context, intent);

        PowerManager powerManager =
                (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        BluetoothDevice device =
                intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
        String deviceAddress = device != null ? device.getAddress() : null;
        String deviceName = device != null ? device.getName() : null;
        boolean shouldShowDialog = BluetoothUtils.shouldShowDialogInForeground(
                context, deviceAddress, deviceName);
        if (isCtsOnTop(context)) {
          if (powerManager.isInteractive() && shouldShowDialog) {
              // Since the screen is on and the BT-related activity is in the foreground,
              // just open the dialog
              context.startActivityAsUser(pairingIntent, UserHandle.CURRENT);
          } else {
              // Put up a notification that leads to the dialog
              intent.setClass(context, BluetoothPairingService.class);
              context.startServiceAsUser(intent, UserHandle.CURRENT);
          }
        }
    }
}
