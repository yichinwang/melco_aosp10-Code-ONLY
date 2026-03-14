
package com.mitsubishielectric.ahu.appservice.fcatbmcontrolservice;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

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

import com.fca.uconnect.managers.ITBMController;

import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceInterface;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;

import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IPrivacyModeChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IResetCallBack;

public class SystemSettingServiceAdapterTest {

    @Test
    void MRL_8824_UT_000_test_ConnectToSSService_exception()
            throws NoSuchFieldException, IllegalAccessException{
        SystemSettingServiceAdapter adapter = new SystemSettingServiceAdapter();
        Context context = new Context();

        Field mService = adapter.getClass().getDeclaredField("mService");
        mService.setAccessible(true);

        ISystemSettingServiceInterface srv =
            (ISystemSettingServiceInterface)mService.get(adapter);
        srv.setExceptionMode(true);

        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToSystemSettingService(context);
    }

    @Test
    void MRL_8824_UT_001_test_ConnectToSSService() {
        SystemSettingServiceAdapter adapter = new SystemSettingServiceAdapter();
        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToSystemSettingService(context);
        context.bindType = Context.BIND_DEBUG_UNBIND;
        adapter.ConnectToSystemSettingService(context);
    }

    @Test
    void MRL_8824_UT_002_test_Reset() {
        SystemSettingServiceAdapter adapter = new SystemSettingServiceAdapter();
        assertFalse(adapter.Reset(0));

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToSystemSettingService(context);
        assertFalse(adapter.Reset(0));
        assertTrue(adapter.Reset(
            ITBMController.TYPE_RESET_RESTORE_APP));
        assertTrue(adapter.Reset(
            ITBMController.TYPE_RESET_CLEAR_PERSONAL_DATA));
        assertTrue(adapter.Reset(
            ITBMController.TYPE_RESET_RESTORE_DEFAULT_SETTING));

    }

    @Test
    void MRL_8824_UT_003_test_Reset_false()
          throws NoSuchFieldException, IllegalAccessException{
        SystemSettingServiceAdapter adapter = new SystemSettingServiceAdapter();
        assertFalse(adapter.Reset(0));

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToSystemSettingService(context);

        Field mService = adapter.getClass().getDeclaredField("mService");
        mService.setAccessible(true);

        ISystemSettingServiceInterface srv =
            (ISystemSettingServiceInterface)mService.get(adapter);
        srv.setRetMode(ISystemSettingServiceInterface.TST_RETMODE_FALSE);

        assertFalse(adapter.Reset(
            ITBMController.TYPE_RESET_RESTORE_APP));
    }

    @Test
    void MRL_8824_UT_004_test_Reset_exception()
          throws NoSuchFieldException, IllegalAccessException{
        SystemSettingServiceAdapter adapter = new SystemSettingServiceAdapter();
        assertFalse(adapter.Reset(0));

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToSystemSettingService(context);

        Field mService = adapter.getClass().getDeclaredField("mService");
        mService.setAccessible(true);

        ISystemSettingServiceInterface srv =
            (ISystemSettingServiceInterface)mService.get(adapter);
        srv.setRetMode(ISystemSettingServiceInterface.TST_RETMODE_EXCEPTION);

        assertFalse(adapter.Reset(
            ITBMController.TYPE_RESET_RESTORE_APP));
    }

    @Test
    void MRL_8824_UT_005_test_mServiceConnection() throws NoSuchFieldException, IllegalAccessException, RemoteException {

        SystemSettingServiceAdapter adapter = new SystemSettingServiceAdapter();
        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToSystemSettingService(context);

        Field field = adapter.getClass().
                                getDeclaredField("mSystemSettingServiceConnection");
        field.setAccessible(true);
        ServiceConnection connection = (ServiceConnection)field.get(adapter);

        IBinder binder = new IBinder(){};

        connection.onServiceConnected(null, null);
        connection.onServiceConnected(null, binder);

        Field mService = adapter.getClass().getDeclaredField("mService");
        mService.setAccessible(true);

        ISystemSettingServiceInterface srv =
            (ISystemSettingServiceInterface)mService.get(adapter);
        srv.setExceptionMode(true);

        connection.onServiceConnected(null, binder);
        connection.onServiceDisconnected(null);
    }

    @Test
    void MRL_8824_UT_006_test_getPrivacyMode() {
        SystemSettingServiceAdapter adapter = new SystemSettingServiceAdapter();
        assertFalse(adapter.getPrivacyMode());

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToSystemSettingService(context);
        assertTrue(adapter.getPrivacyMode());
    }

    @Test
    void MRL_8824_UT_007_test_getPrivacyMode_false()
          throws NoSuchFieldException, IllegalAccessException{
        SystemSettingServiceAdapter adapter = new SystemSettingServiceAdapter();
        assertFalse(adapter.getPrivacyMode());

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToSystemSettingService(context);

        Field mService = adapter.getClass().getDeclaredField("mService");
        mService.setAccessible(true);

        ISystemSettingServiceInterface srv =
            (ISystemSettingServiceInterface)mService.get(adapter);
        srv.setRetMode(ISystemSettingServiceInterface.TST_RETMODE_FALSE);

        assertFalse(adapter.getPrivacyMode());
    }

    @Test
    void MRL_8824_UT_008_test_getPrivacyMode_exception()
          throws NoSuchFieldException, IllegalAccessException{
        SystemSettingServiceAdapter adapter = new SystemSettingServiceAdapter();
        assertFalse(adapter.getPrivacyMode());

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToSystemSettingService(context);

        Field mService = adapter.getClass().getDeclaredField("mService");
        mService.setAccessible(true);

        ISystemSettingServiceInterface srv =
            (ISystemSettingServiceInterface)mService.get(adapter);
        srv.setRetMode(ISystemSettingServiceInterface.TST_RETMODE_EXCEPTION);

        assertFalse(adapter.getPrivacyMode());
    }


    @Test
    void MRL_8824_UT_009_test_setPrivacyMode()
            throws NoSuchFieldException, IllegalAccessException{
        SystemSettingServiceAdapter adapter = new SystemSettingServiceAdapter();
        assertFalse(adapter.setPrivacyMode(true));

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToSystemSettingService(context);

        Field mService = adapter.getClass().getDeclaredField("mService");
        mService.setAccessible(true);

        ISystemSettingServiceInterface srv =
            (ISystemSettingServiceInterface)mService.get(adapter);

        assertTrue(adapter.setPrivacyMode(false));

        srv.setRetMode(ISystemSettingServiceInterface.TST_RETMODE_FALSE);

        assertFalse(adapter.setPrivacyMode(true));
    }

    @Test
    void MRL_8824_UT_010_test_setPrivacyMode_exception()
            throws NoSuchFieldException, IllegalAccessException{
        SystemSettingServiceAdapter adapter = new SystemSettingServiceAdapter();

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToSystemSettingService(context);

        Field mService = adapter.getClass().getDeclaredField("mService");
        mService.setAccessible(true);

        ISystemSettingServiceInterface srv =
            (ISystemSettingServiceInterface)mService.get(adapter);

        srv.setRetMode(ISystemSettingServiceInterface.TST_RETMODE_EXCEPTION);

        assertFalse(adapter.setPrivacyMode(true));
    }

    @Test
    void MRL_8824_UT_011_test_registerPrivacyModeChange() {
        SystemSettingServiceAdapter adapter = new SystemSettingServiceAdapter();
        IPrivacyModeChangeCallback callback =
            new IPrivacyModeChangeCallback.Stub();
        assertFalse(adapter.registerPrivacyModeChange(callback));

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToSystemSettingService(context);
        assertTrue(adapter.registerPrivacyModeChange(callback));
    }

    @Test
    void MRL_8824_UT_012_test_unregisterPrivacyModeChange() {
        SystemSettingServiceAdapter adapter = new SystemSettingServiceAdapter();
        IPrivacyModeChangeCallback callback =
            new IPrivacyModeChangeCallback.Stub();
        assertFalse(adapter.unregisterPrivacyModeChange(callback));

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToSystemSettingService(context);
        assertTrue(adapter.unregisterPrivacyModeChange(callback));
    }

    @Test
    void MRL_8824_UT_013_test_Callback()
            throws NoSuchFieldException, IllegalAccessException, RemoteException {
        SystemSettingServiceAdapter adapter = new SystemSettingServiceAdapter();
        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToSystemSettingService(context);

        IPrivacyModeChangeCallback iPrivacyCallback =
            new IPrivacyModeChangeCallback.Stub();
        adapter.registerPrivacyModeChange(iPrivacyCallback);

        Field callBackField = adapter.getClass().
                                getDeclaredField("mPrivacyModeCallbacklistener");
        callBackField.setAccessible(true);
        ISystemSettingServiceListener callback =
            (ISystemSettingServiceListener)callBackField.get(adapter);
        callback.notifyStatus(1,1);
        callback.notifyStatus(1,0);
        callback.notifyStatus(1,0);
    }

    @Test
    void MRL_8824_UT_011_test_registerReset() {
        SystemSettingServiceAdapter adapter = new SystemSettingServiceAdapter();
        IResetCallBack callback = new IResetCallBack.Stub();
        assertFalse(adapter.registerResetCallback(callback));

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToSystemSettingService(context);
        assertTrue(adapter.registerResetCallback(callback));
    }

    @Test
    void MRL_8824_UT_012_test_unregisterReset() {
        SystemSettingServiceAdapter adapter = new SystemSettingServiceAdapter();
        IResetCallBack callback = new IResetCallBack.Stub();
        assertFalse(adapter.unregisterResetCallback(callback));

        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToSystemSettingService(context);
        assertTrue(adapter.unregisterResetCallback(callback));
    }

    @Test
    void MRL_8824_UT_013_test_ResetCallback()
            throws NoSuchFieldException, IllegalAccessException, RemoteException {
        SystemSettingServiceAdapter adapter = new SystemSettingServiceAdapter();
        Context context = new Context();
        context.bindType = Context.BIND_AUTO_CREATE;
        adapter.ConnectToSystemSettingService(context);

        IResetCallBack iResetCallback = new IResetCallBack.Stub();
        adapter.registerResetCallback(iResetCallback);

        Field callBackField = adapter.getClass().
                                getDeclaredField("mResetCallbacklistener");
        callBackField.setAccessible(true);
        ISystemSettingServiceListener callback =
            (ISystemSettingServiceListener)callBackField.get(adapter);
        callback.notifyStatus(0, 0);
        callback.notifyStatus(SysInterfaceConstant.Kind.RESET_RESTORE_APPS_ACK, 0);
        callback.notifyStatus(SysInterfaceConstant.Kind.RESET_CLEAR_PERSONAL_DATA_ACK, 0);
        callback.notifyStatus(SysInterfaceConstant.Kind.RESET_RESTORE_APPS_ERR, 0);
        callback.notifyStatus(SysInterfaceConstant.Kind.RESET_CLEAR_PERSONAL_DATA_ERR, 0);
        callback.notifyStatus(SysInterfaceConstant.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT_ACK, 0);
        iResetCallback.setThrowException(true);
        callback.notifyStatus(SysInterfaceConstant.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT_ERR, 0);
    }
}
