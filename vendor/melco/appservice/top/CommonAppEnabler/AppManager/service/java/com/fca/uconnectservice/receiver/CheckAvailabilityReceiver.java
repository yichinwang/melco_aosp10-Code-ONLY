/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.receiver;

import com.fca.uconnectservice.availabilitycheck.CheckAvailabilityAsyncTask;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.AsyncTask;

public final class CheckAvailabilityReceiver extends AppManagerReceiver {

    private final String ACCESS_MELCO_APPS_PERMISSION =
            "com.mitsubishielectric.ahu.efw.common.permission.ACCESS_MELCO_APPS";

    private final String CHECK_AVAILABILITY_ACTION =
            "com.fca.Uconnect.CommonApp.CHECK_APP_AVAILABILITY";

    @Override
    public void initDebugReceivers(Context context) {
        initReceivers(context);
    }

    @Override
    public void initReceivers(Context context) {
        context.registerReceiver(this,
                new IntentFilter(CHECK_AVAILABILITY_ACTION),
                ACCESS_MELCO_APPS_PERMISSION, null);
    }

    @Override
    public void termReceivers(Context context) {
        context.unregisterReceiver(this);
    }

    /**
     * BroadcastReceiver for "com.fca.Uconnect.CommonApp.CHECK_APP_AVAILABILITY" action<p>
     * Checks if the app of a specific package name meets the startup conditions and returns
     * the decision of whether it can be started or not.
     * If all of the following conditions are met, an app is determined to be able to start:<p>
     * 1. Generates an APK Hash that is identical to the one generated when the app was
     *    installed.<p>
     * 2. Has FCA signature (Will be implemented soon!)<p>
     * Parameters:<p>
     * Action: "com.fca.Uconnect.CommonApp.CHECK_APP_AVAILABILITY"<p>
     * Extras: {@link android.content.Intent#putExtra}<p>
     * 1. {@link #EXTRA_REQUEST_CODE}: int type, similar meaning of
     * requestCode in {@link android.app.Activity#startActivityForResult}, AppManager will
     * set this code as message id in response Message {@link android.os.Message}<p>
     * 2. {@link #EXTRA_CALLBACK}: {@link android.os.Messenger}object,
     * AppManager sends back result over it<p>
     * 3. {@link android.content.Intent#EXTRA_PACKAGE_NAME}: (Optional) String type, the package
     * name of the app needs to be uninstalled, this is more convenient if only uninstall one
     * package with single request<p>
     * Callback:<p>
     * Message object, which includes:<p>
     * message id: request code that included in request Intent<p>
     * message.arg1: int type, Result, value is either {@link #RESULT_OK}<p>
     * {@link #RESULT_NOK},{@link #RESULT_UNKNOWN}
     * message.arg2: int type, Error code if RESULT is {@link #RESULT_NOK}<p>
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        new CheckAvailabilityAsyncTask().
                executeOnExecutor(AsyncTask.SERIAL_EXECUTOR, intent);
    }

}
