/*
 * COPYRIGHT (C) 2018,2019,2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.engmode;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.ota.common.persist.PersistentStoreEngMode;
import com.mitsubishielectric.ahu.appservice.ota.common.services.FeatureSet;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;

public class EngModeService extends Service {
    private EngModeServiceStubImpl mBinder;
    private EngModeSmmAdapter mEngModeSmmAdapter;
    private EngModeDatabase mEngModeDatabase;

    @Override
    public IBinder onBind(Intent intent) {
        return mBinder;
    }

    private void connectToFeatureSet(Context context) {
        if (!FeatureSet.getInstance().init(context)) {
            OtaLog.w(OtaWifiRBUpdateLog.LogID.FeatureSetNotAvailable);
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        mEngModeSmmAdapter = new EngModeSmmAdapter(this);
        mEngModeDatabase = new EngModeDatabase(new PersistentStoreEngMode(this));
        mBinder = new EngModeServiceStubImpl(new EngModeServiceImpl(mEngModeDatabase, mEngModeSmmAdapter));
        connectToFeatureSet(this);
    }

    @Override
    public void onDestroy() {
        unregisterReceiver(mEngModeSmmAdapter);
        super.onDestroy();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        super.onStartCommand(intent, flags, startId);
        return START_STICKY;
    }
}
