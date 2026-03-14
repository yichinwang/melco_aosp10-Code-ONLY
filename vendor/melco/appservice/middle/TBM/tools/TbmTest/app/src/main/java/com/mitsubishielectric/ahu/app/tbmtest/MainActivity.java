package com.mitsubishielectric.ahu.app.tbmtest;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.Bundle;
import android.util.Log;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.TBM_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.TBM_PACKAGE;

import com.mitsubishielectric.ahu.appservice.tbm.ITbmService;

public class MainActivity extends Activity {

    public static final String TBM_NETWORK_ACTION = "com.mitsubishielectric.ahu.appservice.tbm.autotest.TBM_NETWORK";
    public static final String API_INTENT_ACTION = "com.mitsubishielectric.ahu.appservice.tbm.autotest.GET_PARAM";
    private static final String TAG = "TBM.TbmTester";
    private IBinder mTbmBinder;
    private TbmReceiver mReceiver;
    private SubscriptionHandler mSubscriptionHandler;
    private Activity mThisReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        mThisReference = this;
        Log.d(TAG, "On start");
        Intent tbmIntent = new Intent();

        tbmIntent.setClassName(TBM_PACKAGE, TBM_SERVICE);

        if (bindService(tbmIntent, mTbmConnection, BIND_AUTO_CREATE)) {
            Log.d(TAG, "Connected to TBM");
        } else {
            Log.w(TAG, "Failed to connect to TBM!");
        }

        IntentFilter filter = new IntentFilter();
        filter.addAction(API_INTENT_ACTION);
        filter.addAction(TBM_NETWORK_ACTION);
        mReceiver = new TbmReceiver(getApplicationContext());
        registerReceiver(mReceiver, filter);
    }

    private ServiceConnection mTbmConnection = new ServiceConnection() {

        @Override
        public void onServiceConnected(ComponentName className, IBinder service) {
            Log.d(TAG,"Service Connected!");
            mTbmBinder = service;
            ITbmService tbm = ITbmService.Stub.asInterface(mTbmBinder);
            mReceiver.setTbmService(tbm);
            mSubscriptionHandler = new SubscriptionHandler(mThisReference, tbm);
        }

        @Override
        public void onServiceDisconnected(ComponentName arg0) {
        }
    };
}
