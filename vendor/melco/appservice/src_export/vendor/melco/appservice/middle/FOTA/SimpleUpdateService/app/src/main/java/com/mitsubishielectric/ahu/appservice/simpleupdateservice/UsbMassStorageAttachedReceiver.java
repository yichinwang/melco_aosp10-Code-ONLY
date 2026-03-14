/* COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.simpleupdateservice;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Environment;

import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;

import java.io.File;

public class UsbMassStorageAttachedReceiver extends BroadcastReceiver {
    private static final String TAG = UsbMassStorageAttachedReceiver.class.getSimpleName();

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = null;
        if (intent != null) {
            action = intent.getAction();
        }

        if (action != null) {

            switch(action) {
                case Intent.ACTION_MEDIA_MOUNTED:
                    SimpleUpdateOtaLog.d(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + " ACTION_MEDIA_MOUNTED");

                    // removing 'file://' from the path
                    String pathToUsb = intent.getData().toString().substring(7);

                    if (!pathToUsb.endsWith(File.separator)) {
                        pathToUsb += File.separator;
                    }

                    if (!isExternalStorageRemovable(pathToUsb)) {
                        SimpleUpdateOtaLog.d(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + " The storage is not removable");
                        return;
                    }
                    SimpleUpdateOtaLog.d(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + " USB mass storage path: " + pathToUsb);

                    Intent mountIntent = new Intent(context, SimpleUpdateService.class);
                    mountIntent.putExtra(SimpleUpdateService.USB_ROOT_PATH, pathToUsb);
                    mountIntent.putExtra("action", action);
                    context.startService(mountIntent);

                    break;

                case Intent.ACTION_MEDIA_UNMOUNTED:
                    SimpleUpdateOtaLog.d(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + " ACTION_MEDIA_UNMOUNTED");
                    Intent unmountIntent = new Intent(context, SimpleUpdateService.class);
                    unmountIntent.putExtra("action", action);
                    context.startService(unmountIntent);

                    break;

                default:
                    break;
            }
        }
    }

    //
    // Safely check whether mounted device is removable or built in
    //
    private boolean isExternalStorageRemovable(String pathToUsb) {
        boolean result = false;
        try {
            result = Environment.isExternalStorageRemovable(new File(pathToUsb));
        } catch (IllegalArgumentException e) {
            SimpleUpdateOtaLog.e(LibOtaCommonLog.LogID.GENERAL_STRING, TAG +
                    " isExternalStorageRemovable() caused an exception:",
                    new IllegalArgumentException().initCause(e).getCause());
        }
        return result;
    }
}
