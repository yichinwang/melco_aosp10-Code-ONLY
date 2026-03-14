package com.mitsubishielectric.ahu.app.ismtest;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;

public class MainActivity extends Activity {
    public static final String INTENT_ACTION =
            "com.mitsubishielectric.ahu.app.ismtest.CALL_API_METHOD";
    private static final String TAG = "ISM. IsmTester";
    private IBinder mIsmBinder;
    private IsmReceiver mReceiver;
    private SubscriptionHandler mSubscriptionHandler;
    private Activity mActivityReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        mActivityReference = this;
        Log.d(TAG, "On start");
        Intent ismIntent = new Intent();
        ismIntent.setClassName(
                "com.mitsubishielectric.ahu.appservice.infotainmentstatemanager",
                "com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InfotainmentStateService");
        if (bindService(ismIntent, mIsmConnection, BIND_AUTO_CREATE)) {
            Log.d(TAG, "Connected to ISM");
        } else {
            Log.w(TAG, "Failed to connect to ISM!");
        }

        IntentFilter filter = new IntentFilter();
        filter.addAction(INTENT_ACTION);
        mReceiver = new IsmReceiver();
        registerReceiver(mReceiver, filter);
    }

    private ServiceConnection mIsmConnection =
            new ServiceConnection() {

                @Override
                public void onServiceConnected(ComponentName name, IBinder service) {
                    Log.d(TAG, "Service Connected!");
                    mIsmBinder = service;
                    IInfotainmentStateManagerService ismService =
                            IInfotainmentStateManagerService.Stub.asInterface(mIsmBinder);
                    mReceiver.setIsmService(ismService);
                    mSubscriptionHandler = new SubscriptionHandler(mActivityReference, ismService);
                    mReceiver.setSubscriptionHandler(mSubscriptionHandler);
                }

                @Override
                public void onServiceDisconnected(ComponentName name) {
                    Log.d(TAG, "Service Disconnected!");
                }
            };
}
