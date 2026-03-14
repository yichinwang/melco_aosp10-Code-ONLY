package com.fca.appmanagertestapp.testclasses;

import android.content.ClipData;
import android.content.Intent;
import android.net.Uri;
import android.os.Messenger;
import android.util.Log;

import com.fca.appmanagertestapp.Callbacks;
import com.fca.appmanagertestapp.JsonUtils;
import com.fca.appmanagertestapp.MainActivity;
import com.fca.uconnect.appmanager.AppManager;

import static com.fca.appmanagertestapp.MainActivity.TAG;
import static com.fca.appmanagertestapp.MainActivity.TAG_CLI;

public class Install extends BaseTestClass {

    static final String ACTION_INSTALL_APPS = "com.fca.Uconnect.CommonApp.INSTALL_APPS";

    /**
     * Send INSTALL Intent with a list of packages via ClipData when the Continue on Fail flag is
     * set explicitly
     *
     * @param clipData               list of packages to install packed to ClipData
     * @param EXTRA_CONTINUE_ON_FAIL Continue on Fail
     */
    public static void sendInstall(ClipData clipData, boolean EXTRA_CONTINUE_ON_FAIL) {
        Intent intent = new Intent();
        intent.setClipData(clipData);
        intent.putExtra(AppManager.EXTRA_CONTINUE_ON_FAIL, EXTRA_CONTINUE_ON_FAIL);
        sendInstallIntent(intent);
    }

    /**
     * Send INSTALL Intent with a list of packages via ClipData when the Continue on Fail flag
     * isn't set
     *
     * @param clipData list of packages to install packed to ClipData
     */
    public static void sendInstall(ClipData clipData) {
        Intent intent = new Intent();
        intent.setClipData(clipData);
        sendInstallIntent(intent);
    }

    /**
     * Send INSTALL Intent with a single name of a package via a string extra data when
     * the Continue on Fail flag isn't set
     *
     * @param uri a single name of a package to uninstall packed
     */
    public static void sendInstall(Uri uri) {
        Intent intent = new Intent();
        intent.setData(uri);
        sendInstallIntent(intent);
    }

    /**
     * Send the prepared intent to INSTALL
     *
     * @param intent the prepared intent to install
     */
    private static void sendInstallIntent(Intent intent) {
        intent.setAction(ACTION_INSTALL_APPS);
        intent.setPackage(UCONNECT_SERVICE);
        intent.putExtra(AppManager.EXTRA_REQUEST_CODE, requestCode++);
        intent.putExtra(AppManager.EXTRA_CALLBACK, new Messenger(new Callbacks.InstallCallback()));
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        Log.d(TAG, "SEND INSTALL INTENT");
        MainActivity.getContext().sendBroadcast(intent);
        JsonUtils.printIntentExtra(intent);
        if (intent.getClipData() != null) {
            Log.d(TAG_CLI, "INTENT.CLIPDATA :" + intent.getClipData().toString());
        }
        if (intent.getData() != null) {
            Log.d(TAG_CLI, "INTENT.DATA : " + intent.getData().toString());
        }
        Log.d(TAG, "INSTALL INTENT IS SEND");

        if (MainActivity.getTerminateAfterMessengerSent()) {
            Log.i(TAG, "sendInstallIntent: System.exit(0)");
            System.exit(0);
        }
    }
}
