/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb;

import android.app.Service;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;
import android.support.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoSecurityPL;
import com.mitsubishielectric.ahu.appservice.ota.common.esm.EsmServiceConnection;
import com.mitsubishielectric.ahu.appservice.ota.common.esm.IEsmConnectionListener;
import com.mitsubishielectric.ahu.appservice.ota.common.services.FeatureSet;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.mcpu.UAHelper;
import com.mitsubishielectric.ahu.appservice.ota.common.vps.IVpsManagerListener;
import com.mitsubishielectric.ahu.appservice.ota.common.vps.VpsManagerListener;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAClassFactory;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.redbend.app.Event;
import com.redbend.client.ClientService;

/**
 * WifiUpdateService extends a RB ClientService
 * to be able to inherit full functionality of the RB framework
 */
public final class WifiUpdateService extends ClientService implements IEsmConnectionListener {

    private FOTAStateMachine mStateMachine;
    private VpsManagerListener mVpsManagerListener;
    private EsmServiceConnection mEsmServiceConnection = new EsmServiceConnection(this);

    private static Intent makeEsmIntent(IBinder esmBinder) {
        Bundle bundle = new Bundle();
        bundle.putBinder(Const.ESM_SERVICE, esmBinder);

        Intent intent = new Intent();
        intent.putExtras(bundle);
        return intent;
    }

    public void stopWifiUpdateService() {
        android.os.Process.killProcess(android.os.Process.myPid());
    }

    @Override
    public void onCreate() {
        UAHelper.setUAType(UAHelper.UAType.WIFI);
        super.onCreate();
    }

    private void connectToFeatureSet(Context context) {
        if (!FeatureSet.getInstance().init(context)) {
            OtaLog.w(OtaWifiRBUpdateLog.LogID.FeatureSetNotAvailable);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        OtaLog.d(OtaWifiRBUpdateLog.LogID.OnStartCommandEnter);
        super.onStartCommand(intent, flags, startId);

        if (intent != null) {
            initWifiUpdateService(intent);
        } else {
            connectToEsm();
        }

        OtaLog.d(OtaWifiRBUpdateLog.LogID.OnStartCommandExit);
        return START_STICKY;
    }

    @Override
    public void onEsmConnected(IBinder esmBinder) {
        initWifiUpdateService(makeEsmIntent(esmBinder));
    }


    private void initWifiUpdateService(Intent intent) {
        OtaLog.i(OtaWifiRBUpdateLog.LogID.InitServiceEnter);
        MelcoPL.init(intent, this);
        MelcoSecurityPL.init();
        connectToFeatureSet(this);

        mStateMachine = FOTAClassFactory.getStateMachineInstance(this);
        if (mStateMachine != null) {
            mStateMachine.start();
        } else {
            OtaLog.w(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL,
                    "InitService: mStateMachine == null, service may not be correctly initialized");
            return;
        }

        mVpsManagerListener = new VpsManagerListener(WifiUpdateService.class);
        mVpsManagerListener.setListener(new IVpsManagerListener() {
            @Override
            public void onAppStop() {
                mVpsManagerListener.stopProcessingComplete();
            }

            @Override
            public void onAppResume() {
                mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_VPS_EVENT_APP_RESUME);
                mVpsManagerListener.resumeProcessingComplete();
            }

            @Override
            public void onAppRestart() {
                mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_VPS_EVENT_APP_RESTART);
                mVpsManagerListener.restartProcessingComplete();
            }

            @Override
            public void onAppStart() {
                mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_VPS_EVENT_APP_START);
                mVpsManagerListener.startProcessingComplete();
            }
        });
        sendEvent(new Event("D2B_STS_POWERED"));
        OtaLog.i(OtaWifiRBUpdateLog.LogID.InitServiceExit);
    }

    private void connectToEsm() {
        OtaLog.i(OtaWifiRBUpdateLog.LogID.ConnectToEsm);
        Intent intent = new Intent();
        ComponentName componentName = new ComponentName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
        intent.setComponent(componentName);

        bindService(intent, mEsmServiceConnection, Context.BIND_AUTO_CREATE);
    }

}
