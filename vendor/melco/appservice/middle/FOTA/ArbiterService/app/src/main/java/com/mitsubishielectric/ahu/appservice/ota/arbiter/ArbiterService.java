/* COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.arbiter;

import android.app.Service;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog.LogID;
import com.mitsubishielectric.ahu.appservice.ota.common.esm.EsmServiceConnection;
import com.mitsubishielectric.ahu.appservice.ota.common.esm.IEsmConnectionListener;
import com.mitsubishielectric.ahu.appservice.ota.common.vps.IVpsManagerListener;
import com.mitsubishielectric.ahu.appservice.ota.common.vps.VpsManagerListener;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_PACKAGE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;

 public class ArbiterService extends Service implements IEsmConnectionListener {
    private final static String TAG = "ArbiterService";
    private ArbiterServiceImpl mArbiterServiceImpl;
    private VpsManagerListener mVpsManagerListener;
    private EsmServiceConnection mEsmServiceConnection;

    @Override
    public IBinder onBind(Intent intent) {
        return (IBinder) mArbiterServiceImpl;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        CommonLog.i(LogID.ARBITER_SERVICE_EVENT_MESSAGE, "onCreate");
        mEsmServiceConnection = new EsmServiceConnection(this);
        mArbiterServiceImpl = new ArbiterServiceImpl();
        mArbiterServiceImpl.initialize(this);
    }

    @Override
    public void onDestroy() {
        CommonLog.i(LogID.ARBITER_SERVICE_EVENT_MESSAGE, "onDestroy");
        mArbiterServiceImpl.deinitialize();
        super.onDestroy();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        super.onStartCommand(intent, flags, startId);
        CommonLog.i(LogID.ARBITER_SERVICE_EVENT_MESSAGE, "onStartCommand");
        bindToExtSrvManager(intent);
        return START_STICKY;
    }

    private void bindToExtSrvManager(Intent startIntent) {
        if (startIntent != null && startIntent.getExtras() != null) {
            IBinder esmBinder = startIntent.getExtras().getBinder(ESM_SERVICE);
            if (esmBinder != null) {
                onEsmConnected(esmBinder);
                return;
            }
        }

        CommonLog.w(LogID.ARBITER_SERVICE_EVENT_MESSAGE,
                "startIntent is null or ESM binder is missed, init binding to ESM");

        Intent intent = new Intent();
        ComponentName componentName = new ComponentName(ESM_PACKAGE, ESM_SERVICE);
        intent.setComponent(componentName);

        bindService(intent, mEsmServiceConnection, Context.BIND_AUTO_CREATE);
    }

    private static Intent makeEsmIntent(IBinder esmBinder) {
        Bundle bundle = new Bundle();
        bundle.putBinder(ESM_SERVICE, esmBinder);

        Intent intent = new Intent();
        intent.putExtras(bundle);
        return intent;
    }

    @Override
    public void onEsmConnected(IBinder esmBinder) {
        CommonLog.i(LogID.ARBITER_SERVICE_EVENT_MESSAGE, "onEsmConnected");
        ExtSrvManager.setBinder(esmBinder);

        MelcoPL.initVCManager(makeEsmIntent(esmBinder), this);
        mArbiterServiceImpl.onESMConnectionStateChanged(true);

        mVpsManagerListener = new VpsManagerListener(ArbiterService.class);
        mVpsManagerListener.setListener(
                new IVpsManagerListener() {
                    @Override
                    public void onAppStop() {
                        mVpsManagerListener.stopProcessingComplete();
                    }

                    @Override
                    public void onAppResume() {
                        mVpsManagerListener.resumeProcessingComplete();
                    }

                    @Override
                    public void onAppStart() {
                        mVpsManagerListener.startProcessingComplete();
                    }

                    @Override
                    public void onAppRestart() {
                        mVpsManagerListener.restartProcessingComplete();
                    }
                });
    }
}
