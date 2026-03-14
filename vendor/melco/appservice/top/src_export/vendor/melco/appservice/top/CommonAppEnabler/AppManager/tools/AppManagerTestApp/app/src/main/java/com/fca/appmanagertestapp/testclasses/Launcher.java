package com.fca.appmanagertestapp.testclasses;

import android.content.Intent;
import android.os.Messenger;
import android.util.Log;
import android.widget.Switch;

import com.fca.appmanagertestapp.Callbacks;
import com.fca.appmanagertestapp.MainActivity;
import com.fca.appmanagertestapp.JsonUtils;

import static com.fca.appmanagertestapp.MainActivity.TAG;
import static com.fca.uconnect.appmanager.AppManager.EXTRA_CALLBACK;
import static com.fca.uconnect.appmanager.AppManager.EXTRA_PACKAGE_NAME;
import static com.fca.uconnect.appmanager.AppManager.EXTRA_REQUEST_CODE;

public class Launcher extends BaseTestClass {

    public static void sendShutdownTimerRequestOff() {
        final String ALL_APP_SUSPENDED =
                "com.fca.Uconnect.CommonApp.ACTION_ALL_APP_SUSPENDED";
        Intent intent = new Intent(ALL_APP_SUSPENDED);
        intent.setPackage(UCONNECT_SERVICE);
        MainActivity.getContext().sendBroadcast(intent);
        JsonUtils.setJsonResult("true");
        JsonUtils.sendJsonResponse();
    }

    public static void sendCheckAvailability(String packageName) {
        final String CHECK_AVAILABILITY_ACTION =
                "com.fca.Uconnect.CommonApp.CHECK_APP_AVAILABILITY";
        Intent intent = new Intent(CHECK_AVAILABILITY_ACTION);
        intent.setPackage(UCONNECT_SERVICE);
        intent.putExtra(EXTRA_REQUEST_CODE, requestCode++);
        intent.putExtra(EXTRA_CALLBACK, new Messenger(new Callbacks.CheckAvailability()));
        intent.putExtra(EXTRA_PACKAGE_NAME, packageName);
        Log.i(TAG, "SEND CHECK INTENT");
        MainActivity.getContext().sendBroadcast(intent);

        if (MainActivity.getTerminateAfterMessengerSent()) {
            Log.i(TAG, "sendCheckAvailability: System.exit(0)");
            System.exit(0);
        }
    }
}
