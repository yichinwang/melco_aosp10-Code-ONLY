/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.popupservice;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.IBinder.DeathRecipient;
import android.os.RemoteException;
import android.util.SparseArray;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceLog;
import com.mitsubishielectric.ahu.efw.lib.popupservice.BaseExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.IPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.IPopupObserver;
import com.mitsubishielectric.ahu.efw.lib.popupservice.IPopupService;
import com.mitsubishielectric.ahu.efw.lib.popupservice.LogConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupStatus;
import com.mitsubishielectric.ahu.efw.popupservice.utils.Logger;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

public final class PopupServiceTest {

    private PopupService service = null;

    @Test
    void UT_001_onCreate() {
        service.onCreate();
    }

    @BeforeEach
    void init() {
        service = new PopupService();
        service.onCreate();
    }

    @Test
    void UT_002_onDestroy() {
        service.onDestroy();
    }

    @Test
    void UT_003_onStartCommand() {
        Intent intent = new Intent();
        Bundle bundle = new Bundle();
        IBinder binder = new Binder();
        Context context = new ContextWrapper();
        ExtSrvManager extSrvManager = new ExtSrvManager();
        IBinder binder2 = new Binder();
        VehiclePowerServiceManager vehiclePowerSrvManager = new VehiclePowerServiceManager();
        Intent.TEST_getExtras_ret = bundle;
        Bundle.TEST_getBinder_ret = binder;
        ContextWrapper.TEST_getApplicationContext_ret = context;
        ExtSrvManager.TEST_getInstance_ret = extSrvManager;
        ExtSrvManager.TEST_getService_ret = binder2;
        VehiclePowerServiceManager.TEST_getInstance_ret = vehiclePowerSrvManager;
        service.onStartCommand(intent, 0, 0);
        ComponentName componentName = new ComponentName();
        ContextWrapper.TEST_bindService_conn.onServiceConnected(componentName, binder);
        ContextWrapper.TEST_bindService_conn.onServiceDisconnected(componentName);
    }

    @Test
    void UT_004_onStartCommand() {
        Intent intent = new Intent();
        Context context = new ContextWrapper();

        ContextWrapper.TEST_getApplicationContext_ret = context;
        Intent.TEST_getExtras_ret = null;
        service.onStartCommand(intent, 0, 0);
    }

    @Test
    void UT_005_onBind() {
        Intent intent = new Intent();
        service.onBind(intent);
    }

    @Test
    void UT_006_IPopupServiceReceive() {
        Intent intent = new Intent();
        Bundle bundle = new Bundle();
        IBinder binder = new Binder();
        Context context = new ContextWrapper();
        ExtSrvManager extSrvManager = new ExtSrvManager();
        IBinder binder2 = new Binder();
        VehiclePowerServiceManager vehiclePowerSrvManager = new VehiclePowerServiceManager();

        Intent.TEST_getExtras_ret = bundle;
        Bundle.TEST_getBinder_ret = binder;
        ContextWrapper.TEST_getApplicationContext_ret = context;
        ExtSrvManager.TEST_getInstance_ret = extSrvManager;
        ExtSrvManager.TEST_getService_ret = binder2;
        VehiclePowerServiceManager.TEST_getInstance_ret = vehiclePowerSrvManager;

        service.onStartCommand(intent, 0, 0);

        IPopupService.Stub service_receive = (IPopupService.Stub) ExtSrvManager.TEST_addService_service;
        IPopupNotificationListener.Stub listener = new IPopupNotificationListener.Stub();
        IPopupNotificationListener.TEST_asBinder_ret = new Binder();
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();

        Bundle bundle1 = new Bundle();
        Bundle bundle2 = new Bundle();
        ExtPopupUpdateInfo info = new ExtPopupUpdateInfo();
        IPopupObserver observer = new IPopupObserver() {
            public void onChange(PopupStatus popupStatus) throws RemoteException {

            }

            public IBinder asBinder() {
                return null;
            }
        };

        try {
            service_receive.showExt(null, listener);
        } catch (NullPointerException | RemoteException e) {

        }

        try {
            service_receive.updateExt(0, null);
        } catch (NullPointerException | RemoteException e) {

        }

        try {
            service_receive.cancel(0, false);
            service_receive.showExt(reqInfo, listener);
            service_receive.update(0, false, bundle1, bundle2);
            service_receive.updateExt(0, info);
            service_receive.addObserver(observer);
            service_receive.removeObserver(observer);
            service_receive.getStackInfo();
            service_receive.isChecked(0);
        } catch (RemoteException e) {

        }
    }

    @Test
    void UT_007_changeReceiver() {
        Intent intent = new Intent();
        service.onCreate();
        ContextWrapper.TEST_registerReceiver_change_receiver.onReceive(service, intent);
    }

    @Test
    void UT_008_extSrvManagerReceiver() {
        Intent intent = new Intent();
        service.onCreate();
        ContextWrapper.TEST_registerReceiver_ext_receiver.onReceive(service, intent);
    }

    @Test
    void UT_009_vehiclePowerListener() {
        Intent intent = new Intent();
        Bundle bundle = new Bundle();
        IBinder binder = new Binder();
        Context context = new ContextWrapper();
        ExtSrvManager extSrvManager = new ExtSrvManager();
        IBinder binder2 = new Binder();
        VehiclePowerServiceManager vehiclePowerSrvManager = new VehiclePowerServiceManager();

        Intent.TEST_getExtras_ret = bundle;
        Bundle.TEST_getBinder_ret = binder;
        ContextWrapper.TEST_getApplicationContext_ret = context;
        ExtSrvManager.TEST_getInstance_ret = extSrvManager;
        ExtSrvManager.TEST_getService_ret = binder2;
        VehiclePowerServiceManager.TEST_getInstance_ret = vehiclePowerSrvManager;

        service.onStartCommand(intent, 0, 0);

        IVehiclePowerServiceListener powerSrvListener =
            VehiclePowerServiceManager.TEST_subscribeFWService_vehiclePowerSrvListener;

        powerSrvListener.onAppStart();
        powerSrvListener.onAppRestart();
        powerSrvListener.onAppStop();
        powerSrvListener.onAppResume();
    }
}