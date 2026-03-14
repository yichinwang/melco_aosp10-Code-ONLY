/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google;

import android.app.Service;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.bootcontrol.BootControl;
import com.mitsubishielectric.ahu.appservice.ota.common.cpucom.CpuComHelper;
import com.mitsubishielectric.ahu.appservice.ota.common.cpucom.VcpuInfoManager;
import com.mitsubishielectric.ahu.appservice.ota.common.cpucom.IVCPUModeListener;
import com.mitsubishielectric.ahu.appservice.ota.common.esm.EsmServiceConnection;
import com.mitsubishielectric.ahu.appservice.ota.common.esm.IEsmConnectionListener;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.SharedPersistentStore;
import com.mitsubishielectric.ahu.appservice.ota.common.services.FeatureSet;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.mcpu.UAHelper;
import com.mitsubishielectric.ahu.appservice.ota.common.vps.IVpsManagerListener;
import com.mitsubishielectric.ahu.appservice.ota.common.vps.VpsManagerListener;
import com.mitsubishielectric.ahu.appservice.ota.google.sm.USBUpdateStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.google.status.UPDATE_STATUS;
import com.mitsubishielectric.ahu.appservice.ota.google.status.UpdateStatusServiceImpl;
import com.mitsubishielectric.ahu.appservice.ota.google.status.UpdateStatusServiceIF;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

public final class UsbUpdateService extends Service implements IVCPUModeListener, IEsmConnectionListener {

    private PBLModeMediator mPBLModeMediator;
    private VpsManagerListener mVpsManagerListener;
    private VcpuInfoManager mVcpuInfoManager;
    private USBUpdateStateMachine mStateMachine;
    private UpdateStatusServiceImpl mUpdateStatusService = null;
    private UpdateStatusServiceIF mIUpdateStatusService = null;

    private EsmServiceConnection mEsmServiceConnection = new EsmServiceConnection(this);

    private static Intent makeEsmIntent(IBinder esmBinder) {
        Bundle bundle = new Bundle();
        bundle.putBinder(Const.ESM_SERVICE, esmBinder);

        Intent intent = new Intent();
        intent.putExtras(bundle);
        return intent;
    }

    @Override
    public void onCreate() {
        MLog.initialize(MLog.OTA_USB_UPDATE_FUNCTION_ID, OtaUsbUpdateLog.logMessageFormats);
        UAHelper.setUAType(UAHelper.UAType.USB);
        super.onCreate();
        initUpdateStatusInterface();
    }

    @Override
    public IBinder onBind(Intent intent) {
        UsbOtaLog.d(OtaUsbUpdateLog.LogID.UsbUpdateGeneral, "UsbUpdateService: onBind, mIUpdateStatusService = " + mIUpdateStatusService);
        return mIUpdateStatusService;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        UsbOtaLog.d(OtaUsbUpdateLog.LogID.OnStartCommandEnter);
        super.onStartCommand(intent, flags, startId);

        if (intent != null) {
            initUsbUpdateService(intent);
        } else {
            connectToEsm();
        }

        return START_STICKY;
    }

    private void initUpdateStatusInterface() {
        mUpdateStatusService = new UpdateStatusServiceImpl(this, SharedPersistentStore.getInstance());
        mIUpdateStatusService = new UpdateStatusServiceIF(mUpdateStatusService);
    }

    private void initUsbUpdateService(Intent intent) {
        UsbOtaLog.d(OtaUsbUpdateLog.LogID.UsbUpdateGeneral, "UsbUpdateService: initUsbUpdateService");
        MelcoPL.init(intent, this);
        connectToFeatureSet(this);
        new BootControl().printBootControlInfo();
        mVpsManagerListener = new VpsManagerListener(UsbUpdateService.class);
        mVcpuInfoManager = new VcpuInfoManager(new CpuComHelper());
        mVcpuInfoManager.vcpuModeRequest(this);
        mVpsManagerListener.setListener(new IVpsManagerListener() {
            @Override
            public void onAppStop() {
                mVpsManagerListener.stopProcessingComplete();
            }

            @Override
            public void onAppResume() {
                mVcpuInfoManager.vcpuModeRequest(UsbUpdateService.this);
                mVpsManagerListener.resumeProcessingComplete();
            }

            @Override
            public void onAppRestart() {
                mVcpuInfoManager.vcpuModeRequest(UsbUpdateService.this);
                mVpsManagerListener.restartProcessingComplete();
            }

            @Override
            public void onAppStart() {
                mVcpuInfoManager.vcpuModeRequest(UsbUpdateService.this);
                mVpsManagerListener.startProcessingComplete();
            }
        });
    }

    private void connectToEsm() {
        Intent intent = new Intent();
        ComponentName componentName = new ComponentName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
        intent.setComponent(componentName);

        bindService(intent, mEsmServiceConnection, Context.BIND_AUTO_CREATE);
    }

    private void connectToFeatureSet(Context context) {
        if (!FeatureSet.getInstance().init(context)) {
            UsbOtaLog.w(OtaUsbUpdateLog.LogID.UsbUpdateGeneral, "UsbUpdateService:  FeatureSet is not available\n");
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        MLog.terminate(MLog.LIB_OTA_COMMON_FUNCTION_ID);
        MLog.terminate(MLog.OTA_USB_UPDATE_FUNCTION_ID);
    }

    public synchronized void onVCPUModeResolved(int mode) {
        UsbOtaLog.d(OtaUsbUpdateLog.LogID.CurrentVCPUMode, VcpuInfoManager.convertVCPUMode(mode));
        switch (mode) {
        case VcpuInfoManager.VCPU_ACTIVATION_TYPE_SWDL:
            if (mPBLModeMediator == null) {
                mUpdateStatusService.setStatus(UPDATE_STATUS.UPDATE_FAILED_DURING_INSTALL);
                mVpsManagerListener.setListener(null);
                mPBLModeMediator = new PBLModeMediator(this);
                mPBLModeMediator.startUnattendedVCPUUpdate();
            }
            break;
        case VcpuInfoManager.VCPU_ACTIVATION_TYPE_OFFICIAL:
            if (mStateMachine == null) {
                mStateMachine = new USBUpdateStateMachine("USBStateMachine",
                        this, mVpsManagerListener, mUpdateStatusService);
                mStateMachine.start();
            }
            break;
        default:
            UsbOtaLog.d(OtaUsbUpdateLog.LogID.OnVCPUModeRequestError);
        }
    }

    @Override
    public void onEsmConnected(IBinder esmBinder) {
        initUsbUpdateService(makeEsmIntent(esmBinder));
    }
}
