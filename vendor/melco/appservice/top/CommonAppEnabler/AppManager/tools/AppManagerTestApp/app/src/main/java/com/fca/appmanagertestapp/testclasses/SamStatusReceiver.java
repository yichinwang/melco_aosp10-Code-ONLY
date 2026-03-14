/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.appmanagertestapp.testclasses;

import static com.fca.appmanagertestapp.JsonUtils.addJsonResult;
import static com.fca.appmanagertestapp.JsonUtils.sendJsonResponse;
import static com.fca.appmanagertestapp.MainActivity.TAG;
import static com.fca.uconnectservice.AppManagerConstants.ACTION_CHECK_SAM;
import static com.fca.uconnectservice.AppManagerConstants.ACTION_SEND_SAM;
import static com.fca.uconnectservice.AppManagerConstants.EXTRA_PACKAGE_NAME;
import static com.fca.uconnectservice.AppManagerConstants.EXTRA_SAM;
import static com.fca.uconnectservice.AppManagerConstants.PACKAGE_APP_MANAGER;
import static com.fca.uconnectservice.AppManagerConstants.PERMISSION_SAM_STATUS;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.util.Log;

import java.util.Objects;

public class SamStatusReceiver {

    private static final String SAM_STATUS_KEY = "SAM_Status";

    private final Context mContext;

    public SamStatusReceiver(Context context) {
        mContext = context;
    }

    private BroadcastReceiver mSamStatusReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String samStatuString = "empty";

            if (intent.hasExtra(EXTRA_SAM)) {
                samStatuString = Objects.toString(intent.getBooleanExtra(EXTRA_SAM, false));
            }

            addJsonResult(SAM_STATUS_KEY, samStatuString);
            sendJsonResponse();
            Log.i(TAG, "SamStatusReceiver#onReceive:" + SAM_STATUS_KEY + ": " + samStatuString);
        }
    };

    public void registerSamReceiver() {
        mContext.registerReceiver(mSamStatusReceiver, new IntentFilter(ACTION_SEND_SAM),
                PERMISSION_SAM_STATUS, null);
        Log.i(TAG, "registerSamReceiver: registered");
    }

    public void unregisterSamReceiver() {
        mContext.unregisterReceiver(mSamStatusReceiver);
        Log.i(TAG, "unregisterSamReceiver: unregistered");
    }

    public void requestSamStatus() {
        Intent intent = new Intent(ACTION_CHECK_SAM)
                .setPackage(PACKAGE_APP_MANAGER)
                .putExtra(EXTRA_PACKAGE_NAME, mContext.getPackageName());
        mContext.sendBroadcast(intent);
        Log.i(TAG, "requestSamStatus: intent sent: " + intent);
    }

}
