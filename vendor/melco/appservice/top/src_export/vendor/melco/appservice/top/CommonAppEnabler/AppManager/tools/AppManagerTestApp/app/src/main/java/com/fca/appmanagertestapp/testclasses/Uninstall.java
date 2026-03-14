package com.fca.appmanagertestapp.testclasses;

import android.content.ClipData;
import android.content.Intent;
import android.os.Messenger;
import android.util.Log;

import com.fca.appmanagertestapp.Callbacks;
import com.fca.appmanagertestapp.JsonUtils;
import com.fca.appmanagertestapp.MainActivity;
import com.fca.uconnect.appmanager.AppManager;

import static com.fca.appmanagertestapp.MainActivity.TAG;
import static com.fca.appmanagertestapp.MainActivity.TAG_CLI;

public class Uninstall extends BaseTestClass {

    static final String ACTION_UNINSTALL_APPS = "com.fca.Uconnect.CommonApp.UNINSTALL_APPS";

    /**
     * Send UNINSTALL Intent with a list of packages via ClipData when the Continue on Fail flag is
     * set explicitly
     *
     * @param clipData               list of packages to uninstall packed to ClipData
     * @param EXTRA_CONTINUE_ON_FAIL Continue on Fail
     */
    public static void sendUninstall(ClipData clipData, final boolean EXTRA_CONTINUE_ON_FAIL) {
        Intent intent = new Intent();
        intent.setClipData(clipData);
        intent.putExtra(AppManager.EXTRA_CONTINUE_ON_FAIL, EXTRA_CONTINUE_ON_FAIL);
        sendUninstallIntent(intent);
    }

    /**
     * Send UNINSTALL Intent with a list of packages via ClipData when the Continue on Fail flag
     * isn't set
     *
     * @param clipData list of packages to uninstall packed to ClipData
     */
    public static void sendUninstall(ClipData clipData) {
        Intent intent = new Intent();
        intent.setClipData(clipData);
        sendUninstallIntent(intent);
    }

    /**
     * Send UNINSTALL Intent with a single name of a package via a string extra data when
     * the Continue on Fail flag isn't set
     *
     * @param packageName a single name of a package to uninstall packed
     */
    public static void sendUninstall(String packageName) {
        Intent intent = new Intent();
        intent.putExtra(Intent.EXTRA_PACKAGE_NAME, packageName);
        sendUninstallIntent(intent);
    }

    /**
     * Send the prepared intent to UNINSTALL
     *
     * @param intent the prepared intent to uninstall
     */
    private static void sendUninstallIntent(Intent intent) {
        intent.setAction(ACTION_UNINSTALL_APPS);
        intent.setPackage(UCONNECT_SERVICE);
        intent.putExtra(AppManager.EXTRA_REQUEST_CODE, requestCode++);
        intent.putExtra(AppManager.EXTRA_CALLBACK, new Messenger(new Callbacks.InstallCallback()));
        Log.d(TAG, "SEND UNINSTALL INTENT");
        MainActivity.getContext().sendBroadcast(intent);
        JsonUtils.printIntentExtra(intent);
        if (intent.getClipData() != null) {
            Log.d(TAG_CLI, intent.getClipData().toString());
        }
        Log.d(TAG, "UNINSTALL INTENT IS SEND");

        if (MainActivity.getTerminateAfterMessengerSent()) {
            Log.i(TAG, "sendUninstallIntent: System.exit(0)");
            System.exit(0);
        }
    }
}
