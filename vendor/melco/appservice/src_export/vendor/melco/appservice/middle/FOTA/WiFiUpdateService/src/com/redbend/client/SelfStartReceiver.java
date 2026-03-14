package com.redbend.client;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;

import com.redbend.app.Event;
import com.redbend.app.SmmReceive;
import com.redbend.app.SmmService;

public class SelfStartReceiver extends SmmReceive {
    protected final String LOG_TAG = getClass().getSimpleName();
    public static final String ACTION_SELF_START = "com.redbend.client.selfstart";

    public SelfStartReceiver() {
    }

    @TargetApi(Build.VERSION_CODES.O)
    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d(LOG_TAG, "+onReceive");

        if (intent == null) {
            return;
        }

        String action = intent.getAction();
        if (action == null) {
            Log.d(LOG_TAG, "action is null.");
            return;
        }

        if (!action.equals(ACTION_SELF_START)) {
            Log.d(LOG_TAG, "action is not target.");
            return;
        }

        try {
            Log.d(LOG_TAG, "start service begin");
            Intent userInitIntent = new Intent(context, ClientService.class);
            byte[] eventBuffer = new Event("D2B_CLIENT_STARTED").toByteArray();

            userInitIntent.putExtra(ClientService.flowIdExtra, 1);
            userInitIntent.putExtra(ClientService.startServiceMsgExtra, eventBuffer);
            context.startForegroundService(userInitIntent);

            Log.d(LOG_TAG, "start service end");
        } catch (Exception e) {
            Log.e(LOG_TAG, "start service exception: " + e.toString());
            e.printStackTrace();
        }

        Log.d(LOG_TAG, "-onReceive");
    }
}
