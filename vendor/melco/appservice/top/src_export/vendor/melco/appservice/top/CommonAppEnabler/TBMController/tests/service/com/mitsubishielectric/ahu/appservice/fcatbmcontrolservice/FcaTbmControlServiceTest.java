/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcatbmcontrolservice;

import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IFcaTbmControlService;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.ICallStateChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IDeviceListChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IErrorCallBack;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IResetCallBack;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IFcaTbmControlService;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IPrivacyModeChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.ISignalStatusChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.ISubscriptionChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IWiFiStateChangeCallback;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertFalse;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.RemoteException;

import java.lang.reflect.Field;

class FcaTbmControlServiceTest {

    @Test
    void MRL_8824_UT_001_test_onBind() throws NoSuchFieldException, IllegalAccessException {
        FcaTbmControlService service = new FcaTbmControlService();
        Intent intent = new Intent();

        service.onBind(intent);

        Field mSamStatusR = service.getClass().getDeclaredField("mSamStatusReceived");
        mSamStatusR.setAccessible(true);
        mSamStatusR.setBoolean(service, true);

        service.onBind(intent);

        Field mContext = service.getClass().getDeclaredField("mContext");
        mContext.setAccessible(true);
        mContext.set(service, (Context)null);
        mSamStatusR.setBoolean(service, false);

        service.onBind(intent);

        mContext.set(service, new Context());

        service.onBind(intent);
    }

    @Test
    void MRL_8824_UT_002_test_onCreate() {
        FcaTbmControlService service = new FcaTbmControlService();
        service.onCreate();
    }

    @Test
    void MRL_8824_UT_003_test_onDestroy() {
        FcaTbmControlService service = new FcaTbmControlService();
        service.onDestroy();
    }

    @Test
    void MRL_8824_UT_004_test_onStartCommand() {
        FcaTbmControlService service = new FcaTbmControlService();
        Intent intent = new Intent();
        service.onStartCommand(intent, 1, 2);
    }

    @Test
    void MRL_8824_UT_005_test_mBinder() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        FcaTbmControlService service = new FcaTbmControlService();

        android.content.Context.doThrow = false;

        Field mBinder = service.getClass().getDeclaredField("mBinder");
        mBinder.setAccessible(true);
        IFcaTbmControlService.Stub binder =
            (IFcaTbmControlService.Stub)mBinder.get(service);

        Field mSamStatus = service.getClass().getDeclaredField("mSamStatus");
        mSamStatus.setAccessible(true);
        mSamStatus.setBoolean(service, true);

        binder.setWiFiOnOff(true);

        mSamStatus.setBoolean(service, false);

        binder.setWiFiOnOff(true);
        binder.getPrivacyMode();
        binder.setPrivacyMode(true);
        binder.getWiFiSSID();
        binder.setWiFiSSID("SSID");
        binder.getWiFiPassword();
        binder.setWiFiPassword("PASSWORD");
        binder.getWiFiConnectedDeviceList();
        binder.tbmReset(1);
        binder.tbmReset(2);
        binder.makeAssistCall(0);
        binder.makeEcall();
        binder.makeIVAcall();
        binder.startAssistCall();
        binder.startIVACall();
        binder.cancelECall();
        binder.cancelAssistCall();
        binder.cancelIVACall();
        binder.terminateECall();
        binder.terminateAssistCall();
        binder.terminateIVACall();
        binder.getCallState();
        binder.getCallType();
        binder.getWiFiSts();
        binder.getLTESts();
        binder.getSigStat();
        binder.getConciergeEnabled();
        binder.getCallProvisioningEnabled(0);
        binder.getWiFiFailSts();
        binder.getBUBFailSts();
        binder.getGPSFailSts();
        binder.getEcallFailSts();
        binder.getSystemFailSts();

        IWiFiStateChangeCallback iWiFiStateChangeCallback =
            new IWiFiStateChangeCallback.Stub();
        binder.registerWiFiStateChange(iWiFiStateChangeCallback);
        binder.unregisterWiFiStateChange(iWiFiStateChangeCallback);

        IPrivacyModeChangeCallback iPrivacyModeChangeCallback =
            new IPrivacyModeChangeCallback.Stub();
        binder.registerPrivacyModeChange(iPrivacyModeChangeCallback);
        binder.unregisterPrivacyModeChange(iPrivacyModeChangeCallback);

        ISignalStatusChangeCallback iSignalStatusChangeCallback =
            new ISignalStatusChangeCallback.Stub();
        binder.registerSignalStatusChange(iSignalStatusChangeCallback);
        binder.unregisterSignalStatusChange(iSignalStatusChangeCallback);

        IDeviceListChangeCallback iDeviceListChangeCallback =
            new IDeviceListChangeCallback.Stub();
        binder.registerDeviceListChange(iDeviceListChangeCallback);
        binder.unregisterDeviceListChange(iDeviceListChangeCallback);

        ICallStateChangeCallback iCallStateChangeCallback =
            new ICallStateChangeCallback.Stub();
        binder.registerCallChange(iCallStateChangeCallback);
        binder.unregisterCallChange(iCallStateChangeCallback);

        ISubscriptionChangeCallback iSubscriptionChangeCallback =
            new ISubscriptionChangeCallback.Stub();
        binder.registerSubscriptionChange(iSubscriptionChangeCallback);
        binder.unregisterSubscriptionChange(iSubscriptionChangeCallback);

        IErrorCallBack iErrorCallBack =
            new IErrorCallBack.Stub();
        binder.registerErrorChange(iErrorCallBack);
        binder.unregisterErrorChange(iErrorCallBack);

        IResetCallBack iResetCallBack =
            new IResetCallBack.Stub();
        binder.registerResetCallback(iResetCallBack);
        binder.unregisterResetCallback(iResetCallBack);
    }

    @Test
    void MRL_8824_UT_006_test_mBinder_SecurityException()
            throws NoSuchFieldException, IllegalAccessException, RemoteException {
        FcaTbmControlService service = new FcaTbmControlService();

        android.content.Context.doThrow = true;

        Field mBinder = service.getClass().getDeclaredField("mBinder");
        mBinder.setAccessible(true);
        IFcaTbmControlService.Stub binder =
            (IFcaTbmControlService.Stub)mBinder.get(service);

        Field mSamStatus = service.getClass().getDeclaredField("mSamStatus");
        mSamStatus.setAccessible(true);
        mSamStatus.setBoolean(service, false);

        assertThrows(SecurityException.class, () -> {
            binder.setWiFiOnOff(true);
        });
        assertThrows(SecurityException.class, () -> {
            binder.getPrivacyMode();
        });
        assertThrows(SecurityException.class, () -> {
            binder.setPrivacyMode(true);
        });
        assertThrows(SecurityException.class, () -> {
            binder.getWiFiSSID();
        });
        assertThrows(SecurityException.class, () -> {
            binder.setWiFiSSID("SSID");
        });
        assertThrows(SecurityException.class, () -> {
            binder.getWiFiPassword();
        });
        assertThrows(SecurityException.class, () -> {
            binder.setWiFiPassword("PASSWORD");
        });
        assertThrows(SecurityException.class, () -> {
            binder.getWiFiConnectedDeviceList();
        });
        assertThrows(SecurityException.class, () -> {
            binder.tbmReset(1);
        });
        assertThrows(SecurityException.class, () -> {
            binder.makeAssistCall(0);
        });
        assertThrows(SecurityException.class, () -> {
            binder.makeEcall();
        });
        assertThrows(SecurityException.class, () -> {
            binder.makeIVAcall();
        });
        assertThrows(SecurityException.class, () -> {
            binder.startAssistCall();
        });
        assertThrows(SecurityException.class, () -> {
            binder.startIVACall();
        });
        assertThrows(SecurityException.class, () -> {
            binder.cancelECall();
        });
        assertThrows(SecurityException.class, () -> {
            binder.cancelAssistCall();
        });
        assertThrows(SecurityException.class, () -> {
            binder.cancelIVACall();
        });
        assertThrows(SecurityException.class, () -> {
            binder.terminateECall();
        });
        assertThrows(SecurityException.class, () -> {
            binder.terminateAssistCall();
        });
        assertThrows(SecurityException.class, () -> {
            binder.terminateIVACall();
        });
        assertThrows(SecurityException.class, () -> {
            binder.getCallState();
        });
        assertThrows(SecurityException.class, () -> {
            binder.getCallType();
        });
        assertThrows(SecurityException.class, () -> {
            binder.getWiFiSts();
        });
        assertThrows(SecurityException.class, () -> {
            binder.getLTESts();
        });
        assertThrows(SecurityException.class, () -> {
            binder.getSigStat();
        });
        assertThrows(SecurityException.class, () -> {
            binder.getConciergeEnabled();
        });
        assertThrows(SecurityException.class, () -> {
            binder.getCallProvisioningEnabled(0);
        });
        assertThrows(SecurityException.class, () -> {
            binder.getWiFiFailSts();
        });
        assertThrows(SecurityException.class, () -> {
            binder.getBUBFailSts();
        });
        assertThrows(SecurityException.class, () -> {
            binder.getGPSFailSts();
        });
        assertThrows(SecurityException.class, () -> {
            binder.getEcallFailSts();
        });
        assertThrows(SecurityException.class, () -> {
            binder.getSystemFailSts();
        });

        IWiFiStateChangeCallback iWiFiStateChangeCallback =
            new IWiFiStateChangeCallback.Stub();
        assertThrows(SecurityException.class, () -> {
            binder.registerWiFiStateChange(iWiFiStateChangeCallback);
        });
        assertThrows(SecurityException.class, () -> {
            binder.unregisterWiFiStateChange(iWiFiStateChangeCallback);
        });

        IPrivacyModeChangeCallback iPrivacyModeChangeCallback =
            new IPrivacyModeChangeCallback.Stub();
        assertThrows(SecurityException.class, () -> {
            binder.registerPrivacyModeChange(iPrivacyModeChangeCallback);
        });
        assertThrows(SecurityException.class, () -> {
            binder.unregisterPrivacyModeChange(iPrivacyModeChangeCallback);
        });

        ISignalStatusChangeCallback iSignalStatusChangeCallback =
            new ISignalStatusChangeCallback.Stub();
        assertThrows(SecurityException.class, () -> {
            binder.registerSignalStatusChange(iSignalStatusChangeCallback);
        });
        assertThrows(SecurityException.class, () -> {
            binder.unregisterSignalStatusChange(iSignalStatusChangeCallback);
        });

        IDeviceListChangeCallback iDeviceListChangeCallback =
            new IDeviceListChangeCallback.Stub();
        assertThrows(SecurityException.class, () -> {
            binder.registerDeviceListChange(iDeviceListChangeCallback);
        });
        assertThrows(SecurityException.class, () -> {
            binder.unregisterDeviceListChange(iDeviceListChangeCallback);
        });

        ICallStateChangeCallback iCallStateChangeCallback =
            new ICallStateChangeCallback.Stub();
        assertThrows(SecurityException.class, () -> {
            binder.registerCallChange(iCallStateChangeCallback);
        });
        assertThrows(SecurityException.class, () -> {
            binder.unregisterCallChange(iCallStateChangeCallback);
        });

        ISubscriptionChangeCallback iSubscriptionChangeCallback =
            new ISubscriptionChangeCallback.Stub();
        assertThrows(SecurityException.class, () -> {
            binder.registerSubscriptionChange(iSubscriptionChangeCallback);
        });
        assertThrows(SecurityException.class, () -> {
            binder.unregisterSubscriptionChange(iSubscriptionChangeCallback);
        });

        IErrorCallBack iErrorCallBack =
            new IErrorCallBack.Stub();
        assertThrows(SecurityException.class, () -> {
            binder.registerErrorChange(iErrorCallBack);
        });
        assertThrows(SecurityException.class, () -> {
            binder.unregisterErrorChange(iErrorCallBack);
        });

        IResetCallBack iResetCallBack =
            new IResetCallBack.Stub();
        assertThrows(SecurityException.class, () -> {
            binder.registerResetCallback(iResetCallBack);
        });
        assertThrows(SecurityException.class, () -> {
            binder.unregisterResetCallback(iResetCallBack);
        });
    }

    @Test
    void MRL_8824_UT_046_test_onReceive() throws NoSuchFieldException,
            IllegalAccessException, RemoteException {
        FcaTbmControlService service = new FcaTbmControlService();
        Field field = service.getClass().
                        getDeclaredField("mSamStatusReceiver");
        field.setAccessible(true);

        BroadcastReceiver Receiver = (BroadcastReceiver)field.get(service);

        Intent intent = new Intent();
        Receiver.onReceive(new Context(), intent);
        Receiver.onReceive(new Context(), null);
        Receiver.onReceive(null, intent);
        Receiver.onReceive(null, null);

        Field mSamStatus = service.getClass().getDeclaredField("mSamStatus");
        mSamStatus.setAccessible(true);

        Intent.m_ret = true;
        Intent.m_hasextra = true;
        Receiver.onReceive(new Context(), intent);
        boolean SamStatus = (boolean)mSamStatus.get(service);
        assertTrue(SamStatus);
        Intent.m_ret = false;
        Receiver.onReceive(new Context(), intent);
        SamStatus = (boolean)mSamStatus.get(service);
        assertFalse(SamStatus);
    }
}
