/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcatbmcontrolservice;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.ICallStateChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IDeviceListChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IErrorCallBack;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IResetCallBack;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IFcaTbmControlService;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.ISignalStatusChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.ISubscriptionChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IWiFiStateChangeCallback;

import com.mitsubishielectric.ahu.appservice.tbm.IFcaWiFiStateChange;
import com.mitsubishielectric.ahu.appservice.tbm.EBUBFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.EWifiStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ELTEStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.EResetType;
import com.mitsubishielectric.ahu.appservice.tbm.ESignalStrength;
import com.mitsubishielectric.ahu.appservice.tbm.IFcaCallStateChange;
import com.mitsubishielectric.ahu.appservice.tbm.IFcaDeviceListChange;
import com.mitsubishielectric.ahu.appservice.tbm.IFcaResetCallback;
import com.mitsubishielectric.ahu.appservice.tbm.IFcaSignalStatusChange;
import com.mitsubishielectric.ahu.appservice.tbm.IFcaSubscriptionChange;
import com.mitsubishielectric.ahu.appservice.tbm.IFcaWiFiStateChange;

import com.mitsubishielectric.ahu.efw.lib.common.Const;

import com.fca.uconnect.managers.ITBMController;

import android.app.Service;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.annotation.Nullable;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;

public class TbmServiceAdapterTest {

    @Test
    void MRL_8824_UT_000_test_ConnectToTbmService_exception()
            throws NoSuchFieldException, IllegalAccessException{
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        Context context = new Context();

        Field mService = adapter.getClass().getDeclaredField("mService");
        mService.setAccessible(true);

        com.mitsubishielectric.ahu.appservice.tbm.ITbmService srv =
            (com.mitsubishielectric.ahu.appservice.tbm.ITbmService)
                mService.get(adapter);
        srv.setExceptionMode(true);

        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);
    }

    @Test
    void MRL_8824_UT_001_test_ConnectToTbmService() {
        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setRegCallbackMode(true);
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);
        context.bindType = Context.BIND_DEBUG_UNBIND;
        adapter.ConnectToTbmService(context);
        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setRegCallbackMode(false);
    }

    @Test
    void MRL_8824_UT_002_test_getCallState() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        assertEquals(adapter.getCallState(),
            ITBMController.STATE_CALL_NOT_AVAILABLE);

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);
        assertEquals(adapter.getCallState(),
            ITBMController.STATE_CALL_NOT_AVAILABLE);
        assertEquals(adapter.getCallState(),
            ITBMController.STATE_CALL_IDLE);
        assertEquals(adapter.getCallState(),
            ITBMController.STATE_CALL_DIALING);
        assertEquals(adapter.getCallState(),
            ITBMController.STATE_CALL_ATTEMPT_FAIL);
        assertEquals(adapter.getCallState(),
            ITBMController.STATE_CALL_CALL_ESTABLISHED);
        assertEquals(adapter.getCallState(),
            ITBMController.STATE_CALL_FAIL);
        assertEquals(adapter.getCallState(),
            ITBMController.STATE_CALL_ENDED);
        assertEquals(adapter.getCallState(),
            ITBMController.STATE_CALL_CALLBACK_WAIT);
        assertEquals(adapter.getCallState(),
            ITBMController.STATE_CALL_INCOMING_CALL);
        assertEquals(adapter.getCallState(),
            ITBMController.STATE_CALL_LOADING);
        assertEquals(adapter.getCallState(),
            ITBMController.STATE_CALL_MENU);
        assertEquals(adapter.getCallState(),
            ITBMController.STATE_CALL_AUTO_BCALL_LOADING);
        assertEquals(adapter.getCallState(),
            ITBMController.STATE_CALL_CALL_UPGRADE);
        assertEquals(adapter.getCallState(),
            ITBMController.STATE_CALL_SNA);
        assertEquals(adapter.getCallState(),
            ITBMController.STATE_CALL_NOT_AVAILABLE);
        assertEquals(adapter.getCallState(),
            ITBMController.STATE_CALL_NOT_AVAILABLE);
        assertEquals(adapter.getCallState(),
            ITBMController.STATE_CALL_NOT_AVAILABLE);
    }

    @Test
    void MRL_8824_UT_003_test_getLTESts() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        adapter.getLTESts();

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);
        adapter.getLTESts();
        adapter.getLTESts();

    }

    @Test
    void MRL_8824_UT_004_test_getSigStat() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        adapter.getSigStat();

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);
        adapter.getSigStat();
        adapter.getSigStat();

    }

    @Test
    void MRL_8824_UT_005_test_getWiFiConnectedDeviceList() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        adapter.getWiFiConnectedDeviceList();

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);
        adapter.getWiFiConnectedDeviceList();
        adapter.getWiFiConnectedDeviceList();

    }

    @Test
    void MRL_8824_UT_006_test_setgetWiFiPassword() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        String value = "PASSWORD";
        adapter.setWiFiPassword(value);
        String result = adapter.getWiFiPassword();

        assertFalse(result.equals(value));

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);

        adapter.setWiFiPassword(value);
        result = adapter.getWiFiPassword();

        assertTrue(result.equals(value));

        adapter.setWiFiPassword(value);
        adapter.getWiFiPassword();

        adapter.setWiFiPassword(value);
        adapter.getWiFiPassword();

        adapter.setWiFiPassword(value);
        adapter.getWiFiPassword();

        adapter.setWiFiPassword(value);
        adapter.getWiFiPassword();
    }

    @Test
    void MRL_8824_UT_007_test_getWiFiPassword() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        String result = adapter.getWiFiPassword();

        assertTrue(result.equals(""));
    }

    @Test
    void MRL_8824_UT_008_test_setgetWiFiSSID() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        String value = "SSID";
        adapter.setWiFiSSID(value);
        String result = adapter.getWiFiSSID();

        assertFalse(result.equals(value));

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);

        adapter.setWiFiSSID(value);
        result = adapter.getWiFiSSID();

        assertTrue(result.equals(value));

        adapter.setWiFiSSID(value);
        adapter.getWiFiSSID();
    }

    @Test
    void MRL_8824_UT_009_test_getWiFiSSID() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        String result = adapter.getWiFiSSID();

        assertTrue(result.equals(""));
    }

    @Test
    void MRL_8824_UT_010_test_setWiFiOnOff() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        assertFalse(adapter.setWiFiOnOff(true));
        assertFalse(adapter.setWiFiOnOff(false));

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);

        assertFalse(adapter.setWiFiOnOff(false));
        assertTrue(adapter.setWiFiOnOff(false));
        assertFalse(adapter.setWiFiOnOff(false));
    }

    @Test
    void MRL_8824_UT_011_test_getCallType() {
        //Can not enter the RemoteException
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        assertEquals(adapter.getCallType(),
            IFcaTbmControlService.TYPE_CALL_NO_CALL);

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);
        assertEquals(adapter.getCallType(),
            IFcaTbmControlService.TYPE_CALL_NO_CALL);
        assertEquals(adapter.getCallType(),
            IFcaTbmControlService.TYPE_CALL_ASSIST);
        assertEquals(adapter.getCallType(),
            IFcaTbmControlService.TYPE_CALL_CONCIERGE);
        assertEquals(adapter.getCallType(),
            IFcaTbmControlService.TYPE_CALL_ECALL);
        assertEquals(adapter.getCallType(),
            IFcaTbmControlService.TYPE_CALL_CALLBACK);
        assertEquals(adapter.getCallType(),
            IFcaTbmControlService.TYPE_CALL_ACNCALL);
        assertEquals(adapter.getCallType(),
            IFcaTbmControlService.TYPE_CALL_ASSIST_1);
        assertEquals(adapter.getCallType(),
            IFcaTbmControlService.TYPE_CALL_ASSIST_2);
        assertEquals(adapter.getCallType(),
            IFcaTbmControlService.TYPE_CALL_ASSIST_3);
        assertEquals(adapter.getCallType(),
            IFcaTbmControlService.TYPE_CALL_ASSIST_4);
        assertEquals(adapter.getCallType(),
            IFcaTbmControlService.TYPE_CALL_SNA);
        assertEquals(adapter.getCallType(),
            IFcaTbmControlService.TYPE_CALL_IVA);
        assertEquals(adapter.getCallType(),
            IFcaTbmControlService.TYPE_CALL_NO_CALL);
        assertEquals(adapter.getCallType(),
            IFcaTbmControlService.TYPE_CALL_NO_CALL);
        assertEquals(adapter.getCallType(),
            IFcaTbmControlService.TYPE_CALL_NO_CALL);
    }

    @Test
    void MRL_8824_UT_012_test_makeEcall() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        assertFalse(adapter.makeEcall());

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);
        adapter.makeEcall();
        adapter.makeEcall();
    }

    @Test
    void MRL_8824_UT_013_test_makeIVAcall() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        assertFalse(adapter.makeIVAcall());

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);
        adapter.makeIVAcall();
        adapter.makeIVAcall();
    }

    @Test
    void MRL_8824_UT_014_test_startAssistCall() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        assertFalse(adapter.startAssistCall());

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);
        adapter.startAssistCall();
        adapter.startAssistCall();
    }

    @Test
    void MRL_8824_UT_015_test_startIVACall() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        assertFalse(adapter.startIVACall());

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);
        adapter.startIVACall();
        adapter.startIVACall();
    }

    @Test
    void MRL_8824_UT_016_test_cancelECall() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        assertFalse(adapter.cancelECall());

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);
        adapter.cancelECall();
        adapter.cancelECall();
    }

    @Test
    void MRL_8824_UT_017_test_cancelAssistCall() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        assertFalse(adapter.cancelAssistCall());

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);
        adapter.cancelAssistCall();
        adapter.cancelAssistCall();
    }

    @Test
    void MRL_8824_UT_018_test_cancelIVACall() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        assertFalse(adapter.cancelIVACall());

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);
        adapter.cancelIVACall();
        adapter.cancelIVACall();
    }

    @Test
    void MRL_8824_UT_019_test_terminateECall() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        assertFalse(adapter.terminateECall());

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);
        adapter.terminateECall();
        adapter.terminateECall();
    }

    @Test
    void MRL_8824_UT_020_test_terminateAssistCall() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        assertFalse(adapter.terminateAssistCall());

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);
        adapter.terminateAssistCall();
        adapter.terminateAssistCall();
    }

    @Test
    void MRL_8824_UT_021_test_terminateIVACall() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        assertFalse(adapter.terminateIVACall());

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);
        adapter.terminateIVACall();
        adapter.terminateIVACall();
    }

    @Test
    void MRL_8824_UT_022_test_makeAssistCall() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();

        assertFalse(adapter.makeAssistCall(
            IFcaTbmControlService.TYPE_CALL_NO_CALL));

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);

        assertFalse(adapter.makeAssistCall(
            IFcaTbmControlService.TYPE_CALL_NO_CALL));
        assertTrue(adapter.makeAssistCall(
            IFcaTbmControlService.TYPE_CALL_ASSIST));
        assertTrue(adapter.makeAssistCall(
            IFcaTbmControlService.TYPE_CALL_CONCIERGE));
        assertTrue(adapter.makeAssistCall(
            IFcaTbmControlService.TYPE_CALL_ECALL));
        assertTrue(adapter.makeAssistCall(
            IFcaTbmControlService.TYPE_CALL_CALLBACK));
        assertTrue(adapter.makeAssistCall(
            IFcaTbmControlService.TYPE_CALL_ACNCALL));
        assertTrue(adapter.makeAssistCall(
            IFcaTbmControlService.TYPE_CALL_ASSIST_1));
        assertTrue(adapter.makeAssistCall(
            IFcaTbmControlService.TYPE_CALL_ASSIST_2));
        assertTrue(adapter.makeAssistCall(
            IFcaTbmControlService.TYPE_CALL_ASSIST_3));
        assertTrue(adapter.makeAssistCall(
            IFcaTbmControlService.TYPE_CALL_ASSIST_4));

        assertTrue(adapter.makeAssistCall(
            IFcaTbmControlService.TYPE_CALL_SNA));
        assertFalse(adapter.makeAssistCall(
            IFcaTbmControlService.TYPE_CALL_SNA + 1));
    }

    @Test
    void MRL_8824_UT_023_test_getWiFiSts() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        assertEquals(ITBMController.WIFI_STS_SNA , adapter.getWiFiSts());

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);

        assertEquals(adapter.getWiFiSts(), ITBMController.WIFI_STS_OFF);
        assertEquals(adapter.getWiFiSts(), ITBMController.WIFI_STS_ON);
        assertEquals(adapter.getWiFiSts(), ITBMController.WIFI_STS_SNA);
        assertEquals(adapter.getWiFiSts(), ITBMController.WIFI_STS_SNA);
        assertEquals(adapter.getWiFiSts(), ITBMController.WIFI_STS_SNA);
        assertEquals(adapter.getWiFiSts(), ITBMController.WIFI_STS_SNA);
    }

    @Test
    void MRL_8824_UT_024_ELTEStatusToInt() {
        assertEquals(ITBMController.STATE_LTE_NONE,
            TbmServiceAdapter.ELTEStatusToInt(
                ELTEStatus.STATE_LTE_NONE));
        assertEquals(ITBMController.STATE_LTE_2G,
            TbmServiceAdapter.ELTEStatusToInt(
                ELTEStatus.STATE_LTE_2G));
        assertEquals(ITBMController.STATE_LTE_3G,
            TbmServiceAdapter.ELTEStatusToInt(
                ELTEStatus.STATE_LTE_3G));
        assertEquals(ITBMController.STATE_LTE_4G,
            TbmServiceAdapter.ELTEStatusToInt(
                ELTEStatus.STATE_LTE_4G));
        assertEquals(ITBMController.STATE_LTE_E,
            TbmServiceAdapter.ELTEStatusToInt(
                ELTEStatus.STATE_LTE_E));
        assertEquals(ITBMController.STATE_LTE_H_PLUS,
            TbmServiceAdapter.ELTEStatusToInt(
                ELTEStatus.STATE_LTE_H_PLUS));
        assertEquals(ITBMController.STATE_LTE_UNKNOWN,
            TbmServiceAdapter.ELTEStatusToInt(
                ELTEStatus.STATE_LTE_UNKNOWN));
        assertEquals(ITBMController.STATE_LTE_UNKNOWN,
            TbmServiceAdapter.ELTEStatusToInt(
                ELTEStatus.STATE_LTE_DEFAULT));
    }

    @Test
    void MRL_8824_UT_025_test_getConciergeEnabled() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        assertFalse(adapter.getConciergeEnabled());
    }

    @Test
    void MRL_8824_UT_026_ESignalStrengthToInt() {
        assertEquals(ITBMController.SIGNAL_STRENGTH_LEVEL_0,
            TbmServiceAdapter.ESignalStrengthToInt(
                ESignalStrength.SIGNAL_STRENGTH_LEVEL_0));
        assertEquals(ITBMController.SIGNAL_STRENGTH_LEVEL_1,
            TbmServiceAdapter.ESignalStrengthToInt(
                ESignalStrength.SIGNAL_STRENGTH_LEVEL_1));
        assertEquals(ITBMController.SIGNAL_STRENGTH_LEVEL_2,
            TbmServiceAdapter.ESignalStrengthToInt(
                ESignalStrength.SIGNAL_STRENGTH_LEVEL_2));
        assertEquals(ITBMController.SIGNAL_STRENGTH_LEVEL_3,
            TbmServiceAdapter.ESignalStrengthToInt(
                ESignalStrength.SIGNAL_STRENGTH_LEVEL_3));
        assertEquals(ITBMController.SIGNAL_STRENGTH_LEVEL_4,
            TbmServiceAdapter.ESignalStrengthToInt(
                ESignalStrength.SIGNAL_STRENGTH_LEVEL_4));
        assertEquals(ITBMController.SIGNAL_STRENGTH_LEVEL_5,
            TbmServiceAdapter.ESignalStrengthToInt(
                ESignalStrength.SIGNAL_STRENGTH_LEVEL_5));
        assertEquals(ITBMController.SIGNAL_STRENGTH_LEVEL_SNA,
            TbmServiceAdapter.ESignalStrengthToInt(
                ESignalStrength.SIGNAL_STRENGTH_LEVEL_SNA));
        assertEquals(ITBMController.SIGNAL_STRENGTH_LEVEL_SNA,
            TbmServiceAdapter.ESignalStrengthToInt(
                ESignalStrength.SIGNAL_STRENGTH_DEFAULT));
    }


    @Test
    void MRL_8824_UT_027_test_getCallProvisioningEnabled() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        assertFalse(adapter.getCallProvisioningEnabled(0));

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);
        assertFalse(adapter.getCallProvisioningEnabled(0));
        assertTrue(adapter.getCallProvisioningEnabled(0));
        assertFalse(adapter.getCallProvisioningEnabled(0));
        assertFalse(adapter.getCallProvisioningEnabled(ITBMController.TYPE_CALL_SNA + 1));
    }

    @Test
    void MRL_8824_UT_028_test_registerWiFiStateChange() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setRegCallbackMode(false);
        IWiFiStateChangeCallback callback =
            new IWiFiStateChangeCallback.Stub();
        assertTrue(adapter.registerWiFiStateChange(callback));

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);

        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setExceptionMode(true);
        assertTrue(adapter.registerWiFiStateChange(callback));
        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setExceptionMode(false);

        assertTrue(adapter.registerWiFiStateChange(callback));

        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setRegCallbackMode(true);
        assertTrue(adapter.registerWiFiStateChange(callback));

        assertTrue(adapter.registerWiFiStateChange(callback));

        IWiFiStateChangeCallback.Stub stub = new IWiFiStateChangeCallback.Stub();

        stub.setDoNotThrowAtAll(true);
        assertTrue(adapter.registerWiFiStateChange(stub));
    }

    @Test
    void MRL_8824_UT_029_test_unregisterWiFiStateChange() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        IWiFiStateChangeCallback callback =
            new IWiFiStateChangeCallback.Stub();
        assertTrue(adapter.unregisterWiFiStateChange(callback));

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);
        assertTrue(adapter.unregisterWiFiStateChange(callback));
    }

    @Test
    void MRL_8824_UT_030_test_registerSignalStatusChange() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setRegCallbackMode(false);
        ISignalStatusChangeCallback callback =
            new ISignalStatusChangeCallback.Stub();
        assertTrue(adapter.registerSignalStatusChange(callback));

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);

        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setExceptionMode(true);
        assertTrue(adapter.registerSignalStatusChange(callback));
        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setExceptionMode(false);

        assertTrue(adapter.registerSignalStatusChange(callback));

        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setRegCallbackMode(true);
        assertTrue(adapter.registerSignalStatusChange(callback));

        assertTrue(adapter.registerSignalStatusChange(callback));

        ISignalStatusChangeCallback.Stub stub = new ISignalStatusChangeCallback.Stub();
        stub.setThrowOnSigStatChanged(true);
        assertTrue(adapter.registerSignalStatusChange(stub));
    }

    @Test
    void MRL_8824_UT_031_test_unregisterSignalStatusChange() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        ISignalStatusChangeCallback callback =
            new ISignalStatusChangeCallback.Stub();
        assertTrue(adapter.unregisterSignalStatusChange(callback));

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);
        assertTrue(adapter.unregisterSignalStatusChange(callback));
    }

    @Test
    void MRL_8824_UT_032_test_registerDeviceListChange() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setRegCallbackMode(false);
        IDeviceListChangeCallback callback =
            new IDeviceListChangeCallback.Stub();
        assertTrue(adapter.registerDeviceListChange(callback));

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);

        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setExceptionMode(true);
        assertTrue(adapter.registerDeviceListChange(callback));
        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setExceptionMode(false);

        assertTrue(adapter.registerDeviceListChange(callback));

        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setRegCallbackMode(true);
        assertTrue(adapter.registerDeviceListChange(callback));

        assertTrue(adapter.registerDeviceListChange(callback));

        IDeviceListChangeCallback.Stub stub = new IDeviceListChangeCallback.Stub();
        stub.setThrowOnDeviceListChanged(true);
        assertTrue(adapter.registerDeviceListChange(stub));
    }

    @Test
    void MRL_8824_UT_033_test_unregisterDeviceListChange() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        IDeviceListChangeCallback callback =
            new IDeviceListChangeCallback.Stub();
        assertTrue(adapter.unregisterDeviceListChange(callback));

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);
        assertTrue(adapter.unregisterDeviceListChange(callback));
    }

    @Test
    void MRL_8824_UT_034_test_registerCallChange() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setRegCallbackMode(false);
        ICallStateChangeCallback callback =
            new ICallStateChangeCallback.Stub();
        assertTrue(adapter.registerCallChange(callback));

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);

        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setExceptionMode(true);
        assertTrue(adapter.registerCallChange(callback));
        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setExceptionMode(false);

        assertTrue(adapter.registerCallChange(callback));

        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setRegCallbackMode(true);
        assertTrue(adapter.registerCallChange(callback));

        assertTrue(adapter.registerCallChange(callback));

        ICallStateChangeCallback.Stub stub = new ICallStateChangeCallback.Stub();
        stub.setThrowOnCallStateChanged(true);
        assertTrue(adapter.registerCallChange(stub));
    }

    @Test
    void MRL_8824_UT_035_test_unregisterCallChange() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        ICallStateChangeCallback callback =
            new ICallStateChangeCallback.Stub();
        assertTrue(adapter.unregisterCallChange(callback));

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);
        assertTrue(adapter.unregisterCallChange(callback));
    }

    @Test
    void MRL_8824_UT_036_test_registerSubscriptionChange() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setRegCallbackMode(false);
        ISubscriptionChangeCallback callback =
            new ISubscriptionChangeCallback.Stub();
        assertTrue(adapter.registerSubscriptionChange(callback));

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);

        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setExceptionMode(true);
        assertTrue(adapter.registerSubscriptionChange(callback));
        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setExceptionMode(false);

        assertTrue(adapter.registerSubscriptionChange(callback));

        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setRegCallbackMode(true);
        assertTrue(adapter.registerSubscriptionChange(callback));

        assertTrue(adapter.registerSubscriptionChange(callback));

        ISubscriptionChangeCallback.Stub stub = new ISubscriptionChangeCallback.Stub();
        stub.setDoNotThrowAtAll(true);
        assertTrue(adapter.registerSubscriptionChange(stub));
    }

    @Test
    void MRL_8824_UT_037_test_unregisterSubscriptionChange() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        ISubscriptionChangeCallback callback =
            new ISubscriptionChangeCallback.Stub();
        assertTrue(adapter.unregisterSubscriptionChange(callback));

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);
        assertTrue(adapter.unregisterSubscriptionChange(callback));
    }

    @Test
    void MRL_8824_UT_038_test_registerErrorChange() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setRegCallbackMode(false);
        IErrorCallBack callback = new IErrorCallBack.Stub();
        assertTrue(adapter.registerErrorChange(callback));

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);

        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setExceptionMode(true);
        assertTrue(adapter.registerErrorChange(callback));
        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setExceptionMode(false);

        assertTrue(adapter.registerErrorChange(callback));

        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setRegCallbackMode(true);
        assertTrue(adapter.registerErrorChange(callback));

        assertTrue(adapter.registerErrorChange(callback));

        IErrorCallBack.Stub stub = new IErrorCallBack.Stub();
        stub.setDoNotThrowAtAll(true);
        assertTrue(adapter.registerErrorChange(stub));
    }

    @Test
    void MRL_8824_UT_039_test_unregisterErrorChange() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        IErrorCallBack callback = new IErrorCallBack.Stub();
        assertTrue(adapter.unregisterErrorChange(callback));

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);
        assertTrue(adapter.unregisterErrorChange(callback));
    }

    @Test
    void MRL_8824_UT_040_test_mErrorCallback() throws NoSuchFieldException, IllegalAccessException {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);

        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setRegCallbackMode(true);
        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setExceptionMode(false);

        IErrorCallBack iErrorCallBack = new IErrorCallBack.Stub();
        adapter.registerErrorChange(iErrorCallBack);

        Field mErrorCallback = adapter.getClass().
                                getDeclaredField("mErrorCallback");
        mErrorCallback.setAccessible(true);
        com.mitsubishielectric.ahu.appservice.tbm.IErrorCallBack callback =
            (com.mitsubishielectric.ahu.appservice.tbm.IErrorCallBack)
                mErrorCallback.get(adapter);

        callback.onBubFailStsChanged(
            EBUBFailStatus.BUB_FAIL_STATUS_NO_FAIL);
        callback.onBubFailStsChanged(
            EBUBFailStatus.BUB_FAIL_STATUS_MAINTENANCE_FAIL);
        callback.onBubFailStsChanged(
            EBUBFailStatus.BUB_FAIL_STATUS_DOWN_FAIL);
        callback.onBubFailStsChanged(
            EBUBFailStatus.BUB_FAIL_STATUS_DEFAULT);
        callback.onBubFailStsChanged(null);

        callback.onGpsFailStsChanged(
            EFailStatus.FAIL_STATUS_NOT_PRESENT);
        callback.onGpsFailStsChanged(
            EFailStatus.FAIL_STATUS_PRESENT);

        callback.onWifiFailStsChanged(
            EFailStatus.FAIL_STATUS_NOT_PRESENT);
        callback.onWifiFailStsChanged(
            EFailStatus.FAIL_STATUS_PRESENT);

        callback.onSystemFailStsChanged(
            EFailStatus.FAIL_STATUS_NOT_PRESENT);
        callback.onSystemFailStsChanged(
            EFailStatus.FAIL_STATUS_PRESENT);

        callback.onEcallFailStsChanged(
            EFailStatus.FAIL_STATUS_NOT_PRESENT);
        callback.onEcallFailStsChanged(
            EFailStatus.FAIL_STATUS_PRESENT);
    }

    @Test
    void MRL_8824_UT_041_test_mCallStateChangeCallback() throws Exception {

        TbmServiceAdapter adapter = new TbmServiceAdapter();
        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);

        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setRegCallbackMode(true);
        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setExceptionMode(false);

        ICallStateChangeCallback iCallStateChangeCallback =
            new ICallStateChangeCallback.Stub();
        adapter.registerCallChange(iCallStateChangeCallback);
        adapter.registerCallChange(iCallStateChangeCallback);

        Field callBackField = TbmServiceAdapter.class.
                                getDeclaredField("mCallStateChangeCallback");
        callBackField.setAccessible(true);
        IFcaCallStateChange callback = (IFcaCallStateChange)callBackField.get(adapter);

        callback.onCallStateChanged(ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE);
        callback.onCallStateChanged(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE);
        callback.onCallStateChanged(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_IDLE);

        Field callTypeMapField = TbmServiceAdapter.class.getDeclaredField("callTypeMap");
        callTypeMapField.setAccessible(true);
        Map<Integer, ECallType> typeMap = (Map<Integer, ECallType>)callTypeMapField.get(adapter);

        typeMap.remove(ITBMController.TYPE_CALL_ASSIST);
        callback.onCallStateChanged(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_IDLE);
        typeMap.put(ITBMController.TYPE_CALL_ASSIST, ECallType.TYPE_CALL_ASSIST);

        Field callStatusMapField = TbmServiceAdapter.class.getDeclaredField("callStatusMap");
        callStatusMapField.setAccessible(true);
        Map<Integer, ECallStatus> stateMap = (Map<Integer, ECallStatus>)callStatusMapField.get(adapter);

        stateMap.remove(ITBMController.STATE_CALL_IDLE);
        callback.onCallStateChanged(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_IDLE);
        stateMap.put(ITBMController.STATE_CALL_IDLE, ECallStatus.STATE_CALL_IDLE);
    }

    @Test
    void MRL_8824_UT_042_test_mWiFiStateChangeCallback() throws Exception {

        TbmServiceAdapter adapter = new TbmServiceAdapter();
        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);

        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setRegCallbackMode(true);
        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setExceptionMode(false);

        IWiFiStateChangeCallback iWiFiStateChangeCallback =
            new IWiFiStateChangeCallback.Stub();
        adapter.registerWiFiStateChange(iWiFiStateChangeCallback);

        Field callBackField = adapter.getClass().
                                getDeclaredField("mWiFiStateChangeCallback");
        callBackField.setAccessible(true);
        IFcaWiFiStateChange callback =
            (IFcaWiFiStateChange)callBackField.get(adapter);

        callback.onWiFiSSIDChanged("SSID");
        callback.onWiFiSSIDChanged("SSID1");
        callback.onWiFiPasswordChanged("Password");
        callback.onWiFiPasswordChanged("Password1");
        callback.onWiFiStsChanged(EWifiStatus.WIFI_STS_OFF);
        callback.onWiFiStsChanged(EWifiStatus.WIFI_STS_ON);
        callback.onWiFiStsChanged(EWifiStatus.WIFI_STS_SNA);
        callback.onWiFiStsChanged(EWifiStatus.WIFI_STS_DEFAULT);
        callback.onWiFiStsChanged(null);
    }

    @Test
    void MRL_8824_UT_043_test_mDeviceListChangeCallback() throws Exception {

        TbmServiceAdapter adapter = new TbmServiceAdapter();
        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);

        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setRegCallbackMode(true);
        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setExceptionMode(false);

        IDeviceListChangeCallback iDeviceListChangeCallback =
            new IDeviceListChangeCallback.Stub();
        adapter.registerDeviceListChange(iDeviceListChangeCallback);

        Field callBackField = adapter.getClass().
                                getDeclaredField("mDeviceListChangeCallback");
        callBackField.setAccessible(true);
        IFcaDeviceListChange callback =
            (IFcaDeviceListChange)callBackField.get(adapter);
        String string[] = {"device" , "device1"};
        callback.onDeviceListChanged(string);
        callback.onDeviceListChanged(null);
    }

    @Test
    void MRL_8824_UT_044_test_mSignalStatusChangeCallback() throws Exception {

        TbmServiceAdapter adapter = new TbmServiceAdapter();
        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);

        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setRegCallbackMode(true);
        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setExceptionMode(false);

        ISignalStatusChangeCallback iSignalStatusChangeCallback =
            new ISignalStatusChangeCallback.Stub();
        adapter.registerSignalStatusChange(iSignalStatusChangeCallback);

        Field callBackField = adapter.getClass().
                                getDeclaredField("mSignalStatusChangeCallback");
        callBackField.setAccessible(true);
        IFcaSignalStatusChange callback =
            (IFcaSignalStatusChange)callBackField.get(adapter);

        callback.onLTEStatusChanged(ELTEStatus.STATE_LTE_NONE);
        callback.onLTEStatusChanged(ELTEStatus.STATE_LTE_2G);
        callback.onLTEStatusChanged(null);
        callback.onSigStatChanged(ESignalStrength.SIGNAL_STRENGTH_LEVEL_0);
        callback.onSigStatChanged(ESignalStrength.SIGNAL_STRENGTH_LEVEL_1);
        callback.onSigStatChanged(null);
    }

    @Test
    void MRL_8824_UT_045_test_mSubscriptionChangeCallback() throws Exception {

        TbmServiceAdapter adapter = new TbmServiceAdapter();
        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);

        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setRegCallbackMode(true);
        com.mitsubishielectric.ahu.appservice.tbm.ITbmService.setExceptionMode(false);

        ISubscriptionChangeCallback iSubscriptionChangeCallback =
            new ISubscriptionChangeCallback.Stub();
        adapter.registerSubscriptionChange(iSubscriptionChangeCallback);

        Field callBackField = adapter.getClass().
                                getDeclaredField("mSubscriptionChangeCallback");
        callBackField.setAccessible(true);
        IFcaSubscriptionChange callback =
                        (IFcaSubscriptionChange)callBackField.get(adapter);

        callback.onCallProvisioningChanged(true);
        callback.onCallProvisioningChanged(false);
    }

    @Test
    void MRL_8824_UT_046_test_mServiceConnection() throws Exception {

        TbmServiceAdapter adapter = new TbmServiceAdapter();
        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);

        Field field = adapter.getClass().
                                getDeclaredField("mServiceConnection");
        field.setAccessible(true);
        ServiceConnection connection = (ServiceConnection)field.get(adapter);

        IBinder binder = new IBinder(){};

        connection.onServiceConnected(null, null);
        connection.onServiceConnected(null, binder);
        connection.onServiceConnected(null, binder);
        connection.onServiceDisconnected(null);
    }

    @Test
    void MRL_8824_UT_047_test_FcaTbmControlServiceLog() {
        FcaTbmControlServiceLog log = new FcaTbmControlServiceLog();
    }

    @Test
    void MRL_8824_UT_048_test_getWiFiFailSts() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        assertFalse(adapter.getWiFiFailSts());

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);
        assertFalse(adapter.getWiFiFailSts());
        assertTrue(adapter.getWiFiFailSts());
        assertFalse(adapter.getWiFiFailSts());
    }

    @Test
    void MRL_8824_UT_049_test_getEcallFailSts() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        assertFalse(adapter.getEcallFailSts());

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);
        assertFalse(adapter.getEcallFailSts());
        assertTrue(adapter.getEcallFailSts());
        assertFalse(adapter.getEcallFailSts());
    }

    @Test
    void MRL_8824_UT_050_test_getBUBFailSts() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        assertEquals(adapter.getBUBFailSts(), 0);

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);
        assertEquals(adapter.getBUBFailSts(), 0);
        assertEquals(adapter.getBUBFailSts(), 1);
        assertEquals(adapter.getBUBFailSts(), 0);
    }

    @Test
    void MRL_8824_UT_051_test_getGPSFailSts() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        assertFalse(adapter.getGPSFailSts());

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);
        assertFalse(adapter.getGPSFailSts());
        assertTrue(adapter.getGPSFailSts());
        assertFalse(adapter.getGPSFailSts());
    }

    @Test
    void MRL_8824_UT_052_test_getSystemFailSts() {
        TbmServiceAdapter adapter = new TbmServiceAdapter();
        assertFalse(adapter.getSystemFailSts());

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToTbmService(context);
        assertFalse(adapter.getSystemFailSts());
        assertTrue(adapter.getSystemFailSts());
        assertFalse(adapter.getSystemFailSts());
    }
}
