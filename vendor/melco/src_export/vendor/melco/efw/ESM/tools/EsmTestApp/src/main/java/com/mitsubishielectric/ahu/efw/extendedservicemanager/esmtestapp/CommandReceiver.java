package com.mitsubishielectric.ahu.efw.extendedservicemanager.esmtestapp;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import java.lang.reflect.Method;

public class CommandReceiver extends BroadcastReceiver {
    private static final String TAG = "EsmTestApp.CommandReceiver";

    private static final String ADD_ACTION =
            "com.mitsubishielectric.ahu.efw.extendedservicemanager.esmtestapp.addService";
    private static final String GET_ACTION =
            "com.mitsubishielectric.ahu.efw.extendedservicemanager.esmtestapp.getService";

    private ExtSrvManager mEsm;

    public CommandReceiver(Context context) {
        setupReceivers(context);
    }

    public void setEsm(ExtSrvManager esm) {
        mEsm = esm;
    }

    private void setupReceivers(Context context) {
        IntentFilter filter = new IntentFilter();

        filter.addAction(ADD_ACTION);
        filter.addAction(GET_ACTION);

        context.registerReceiver(this, filter);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        final String action = intent.getAction();
        Log.i(TAG, "Received intent, action " + action);

        final Bundle bundle = intent.getExtras();

        if (bundle == null) {
            Log.i(TAG, "Got command intent, but bundle is null!");
            return;
        }

        switch (action) {
            case ADD_ACTION:
                onAddService(bundle);
                break;
            case GET_ACTION:
                onGetService(bundle);
                break;
            default:
                Log.w(TAG, "Unknown action received!");
                break;
        }
    }

    private void onAddService(Bundle bundle) {
        try {
            final Method addServiceMethod =
                    mEsm.getClass().getDeclaredMethod("addService", String.class, IBinder.class);
            final String serviceName = bundle.getString("name");
            addServiceMethod.invoke(mEsm, serviceName, null);
        } catch (Exception e) {
            Log.w(TAG, e.toString());
            e.printStackTrace();
        }
    }

    private void onGetService(Bundle bundle) {
        try {
            final Method getServiceMethod =
                    mEsm.getClass().getDeclaredMethod("getService", String.class);
            final String serviceName = bundle.getString("name");
            final IBinder serviceBinder = (IBinder) getServiceMethod.invoke(mEsm, serviceName);
            if (serviceBinder != null) {
                Log.i(TAG, "Got valid binder for service " + serviceName);
            } else {
                Log.w(TAG, "Binder for " + serviceName + " is null");
            }
        } catch (Exception e) {
            Log.w(TAG, e.toString());
            e.printStackTrace();
        }
    }
}
