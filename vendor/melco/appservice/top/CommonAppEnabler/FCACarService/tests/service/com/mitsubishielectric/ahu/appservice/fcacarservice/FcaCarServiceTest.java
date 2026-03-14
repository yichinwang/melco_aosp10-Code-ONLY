/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcacarservice;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.InvocationTargetException;

import android.content.Intent;
import android.content.Context;
import android.os.RemoteException;
import android.os.RemoteCallbackList;
import android.util.SparseArray;

import com.fca.uconnectservice.AppManagerConstants;

import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.ErrNo;
import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.IFcaCarServiceInterface;
import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.IFcaCarServiceCallback;
import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.CAEStatic;

import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.IComfortSeatServiceInterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.Iipcmanagerserviceinterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcManagerTelematicRequestInterface;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.api.Assertions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class BooleanWrap {
    public boolean result;

    BooleanWrap(boolean _result) {
        result = _result;
    }
};

class FcaCarServiceTest {

    @Test
    void test_secutity() throws NoSuchFieldException, IllegalAccessException {
        FcaCarServiceLog log = new FcaCarServiceLog();

        FcaCarService service = new FcaCarService();

        service.onCreate();
        service.onStartCommand(new Intent(), 0, 0);
        IFcaCarServiceInterface.Stub binder = (IFcaCarServiceInterface.Stub) service.onBind(new Intent());

        ErrNo errNo = new ErrNo();
        IFcaCarServiceCallback cb = new IFcaCarServiceCallback() {

        };

        new FcaCarServicePermissions();

        Field mSamStatus = service.getClass().getDeclaredField("mSamStatus");
        mSamStatus.setAccessible(true);
        mSamStatus.setBoolean(service, false);

        // setInt
        Assertions.assertThrows(SecurityException.class, () -> {
            binder.setInt(-1, 0, cb, errNo);
        });
        Assertions.assertThrows(SecurityException.class, () -> {
            binder.setInt(FcaCarServicePermissions.COUNT, 0, cb, errNo);
        });
        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.SET] = null;
        Assertions.assertThrows(SecurityException.class, () -> {
            binder.setInt(1, 0, cb, errNo);
        });
        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.SET] = "";

        // setLong
        Assertions.assertThrows(SecurityException.class, () -> {
            binder.setLong(-1, 0, cb, errNo);
        });
        Assertions.assertThrows(SecurityException.class, () -> {
            binder.setLong(FcaCarServicePermissions.COUNT, 0, cb, errNo);
        });
        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.SET] = null;
        Assertions.assertThrows(SecurityException.class, () -> {
            binder.setLong(1, 0, cb, errNo);
        });
        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.SET] = "";

        // setFloat
        Assertions.assertThrows(SecurityException.class, () -> {
            binder.setFloat(-1, 0.0f, cb, errNo);
        });
        Assertions.assertThrows(SecurityException.class, () -> {
            binder.setFloat(FcaCarServicePermissions.COUNT, 0.0f, cb, errNo);
        });
        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.SET] = null;
        Assertions.assertThrows(SecurityException.class, () -> {
            binder.setFloat(1, 0.0f, cb, errNo);
        });
        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.SET] = "";

        // getInt
        Assertions.assertThrows(SecurityException.class, () -> {
            binder.getInt(-1, errNo);
        });
        Assertions.assertThrows(SecurityException.class, () -> {
            binder.getInt(FcaCarServicePermissions.COUNT, errNo);
        });
        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.GET] = null;
        Assertions.assertThrows(SecurityException.class, () -> {
            binder.getInt(1, errNo);
        });
        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.GET] = "";

        // getLong
        Assertions.assertThrows(SecurityException.class, () -> {
            binder.getLong(-1, errNo);
        });
        Assertions.assertThrows(SecurityException.class, () -> {
            binder.getLong(FcaCarServicePermissions.COUNT, errNo);
        });
        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.GET] = null;
        Assertions.assertThrows(SecurityException.class, () -> {
            binder.getLong(1, errNo);
        });
        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.GET] = "";

        // getFloat
        Assertions.assertThrows(SecurityException.class, () -> {
            binder.getFloat(-1, errNo);
        });
        Assertions.assertThrows(SecurityException.class, () -> {
            binder.getFloat(FcaCarServicePermissions.COUNT, errNo);
        });
        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.GET] = null;
        Assertions.assertThrows(SecurityException.class, () -> {
            binder.getFloat(1, errNo);
        });
        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.GET] = "";

        // registerChange
        Assertions.assertThrows(SecurityException.class, () -> {
            binder.registerChange(-1, cb, errNo);
        });
        Assertions.assertThrows(SecurityException.class, () -> {
            binder.registerChange(FcaCarServicePermissions.COUNT, cb, errNo);
        });
        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.REGISTER] = null;
        Assertions.assertThrows(SecurityException.class, () -> {
            binder.registerChange(1, cb, errNo);
        });
        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.REGISTER] = "";

        // unregisterChange
        Assertions.assertThrows(SecurityException.class, () -> {
            binder.unregisterChange(-1, cb, errNo);
        });
        Assertions.assertThrows(SecurityException.class, () -> {
            binder.unregisterChange(FcaCarServicePermissions.COUNT, cb, errNo);
        });
        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.UNREGISTER] = null;
        Assertions.assertThrows(SecurityException.class, () -> {
            binder.unregisterChange(1, cb, errNo);
        });
        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.UNREGISTER] = "";
    }

    @Test
    void test_life_cycle() throws NoSuchFieldException, IllegalAccessException {
        FcaCarServiceLog log = new FcaCarServiceLog();

        FcaCarService service = new FcaCarService();

        service.onCreate();

        Intent samStatusIntent = new Intent(AppManagerConstants.ACTION_SEND_SAM);
        service.sendBroadcast(samStatusIntent);

        service.onStartCommand(new Intent(), 0, 0);
        IFcaCarServiceInterface.Stub binder = (IFcaCarServiceInterface.Stub) service.onBind(new Intent());

        ErrNo errNo = new ErrNo();
        IFcaCarServiceCallback cb = new IFcaCarServiceCallback() {

        };

        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.GET] = "";
        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.SET] = "";
        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.REGISTER] = "";
        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.UNREGISTER] = "";

        binder.setInt(1, 0, cb, errNo);
        binder.setLong(1, 0, cb, errNo);
        binder.setFloat(1, 0.0f, cb, errNo);
        binder.registerChange(1, cb, errNo);

        service.onDestroy();

        assertTrue(service != null);

        Field _FailCallbacks = service.getClass().getDeclaredField("mFailCallbacks");
        _FailCallbacks.setAccessible(true);
        assertEquals(0, ((SparseArray<RemoteCallbackList<IFcaCarServiceCallback>>) _FailCallbacks.get(service)).size());
    }

    @Test
    void test_bind_IComfortSeatServiceInterface_failed() throws NoSuchFieldException, IllegalAccessException {
        FcaCarServiceLog log = new FcaCarServiceLog();

        FcaCarService service = new FcaCarService();

        Context.mBind = false;

        service.onCreate();
        service.onDestroy();

        Context.mBind = true;

        assertTrue(service != null);
    }

    @Test
    void test_setAvoidConflicts() throws NoSuchFieldException, IllegalAccessException, InvocationTargetException, NoSuchMethodException {
        FcaCarService service = new FcaCarService();

        Context.mComfortSeatServiceInterface = new IComfortSeatServiceInterface();
        Context.mIipcmanagerserviceinterface = new Iipcmanagerserviceinterface();
        Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface = new IipcManagerTelematicRequestInterface();

        Context.mBind = true;
        service.onCreate();

        Intent samStatusIntent = new Intent(AppManagerConstants.ACTION_SEND_SAM);
        samStatusIntent.putExtra(AppManagerConstants.EXTRA_SAM, true);
        service.sendBroadcast(samStatusIntent);

        final int idCanArchiUnknown = -1;
        final int idCanArchiAtlH = 3;
        final int idCanArchiAtlM = 2;


        Field _FailCarLine = service.getClass().getDeclaredField("mCanArchi");
        _FailCarLine.setAccessible(true);

        Method _MethodAvoidSetConflict = service.getClass().getDeclaredMethod("avoidSetConflict", int.class, Number.class);
        _MethodAvoidSetConflict.setAccessible(true);

        _FailCarLine.set(service, idCanArchiUnknown);
        Context.mComfortSeatServiceInterface.mSeatZone = 0;
        Context.mComfortSeatServiceInterface.mHeatedSeatStatus = 0;
        Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mKind = 0;
        Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mValue = 0;
        // E_SAVE
        _MethodAvoidSetConflict.invoke(service, CAEStatic.ESaveReq, 1);
        assertNotEquals(IpcManagerConstants.Kind.E_SAVE, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mKind);
        assertEquals(0, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mValue);
        // FL_HS_RQ_TGW
        _MethodAvoidSetConflict.invoke(service, CAEStatic.FL_HS_RQ_TGW, 2);
        assertNotEquals(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT, Context.mComfortSeatServiceInterface.mSeatZone);
        assertEquals(0, Context.mComfortSeatServiceInterface.mHeatedSeatStatus);
        assertNotEquals(IpcManagerConstants.Kind.FL_HS_TLM, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mKind);
        assertEquals(0, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mValue);
        // FL_VS_RQ_TGW
        _MethodAvoidSetConflict.invoke(service, CAEStatic.FL_VS_RQ_TGW, 3);
        assertNotEquals(IpcManagerConstants.Kind.FL_VS_TLM, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mKind);
        assertEquals(0, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mValue);
        // FR_HS_RQ_TGW
        _MethodAvoidSetConflict.invoke(service, CAEStatic.FR_HS_RQ_TGW, 4);
        assertNotEquals(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT, Context.mComfortSeatServiceInterface.mSeatZone);
        assertEquals(0, Context.mComfortSeatServiceInterface.mHeatedSeatStatus);
        assertNotEquals(IpcManagerConstants.Kind.FR_HS_TLM, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mKind);
        assertEquals(0, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mValue);
        // FR_VS_RQ_TGW
        _MethodAvoidSetConflict.invoke(service, CAEStatic.FR_VS_RQ_TGW, 5);
        assertNotEquals(IpcManagerConstants.Kind.FR_VS_TLM, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mKind);
        assertEquals(0, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mValue);
        // HSW_RQ_TGW
        _MethodAvoidSetConflict.invoke(service, CAEStatic.HSW_RQ_TGW, 6);
        assertNotEquals(IpcManagerConstants.Kind.HSW_TLM, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mKind);
        assertEquals(0, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mValue);
        // PowerLevelReq
        _MethodAvoidSetConflict.invoke(service, CAEStatic.PowerLevelReq, 7);
        assertNotEquals(IpcManagerConstants.Kind.POWER_LEVEL, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mKind);
        assertEquals(0, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mValue);
        // EV_ConsumptionUnit_Req
        _MethodAvoidSetConflict.invoke(service, CAEStatic.EV_ConsumptionUnit_Req, 8);
        assertNotEquals(IpcManagerConstants.Kind.UNITS_EV_CONSUMPTION, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mKind);
        assertNotEquals(IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mKind);
        assertEquals(0, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mValue);

        // RemoteException
        Context.mComfortSeatServiceInterface.mThrow = true;
        Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mThrow = true;

        _FailCarLine.set(service, idCanArchiUnknown);
        Context.mComfortSeatServiceInterface.mSeatZone = 0;
        Context.mComfortSeatServiceInterface.mHeatedSeatStatus = 0;
        Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mKind = 0;
        Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mValue = 0;
        // FL_HS_RQ_TGW
        _MethodAvoidSetConflict.invoke(service, CAEStatic.FL_HS_RQ_TGW, 1);
        assertNotEquals(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT, Context.mComfortSeatServiceInterface.mSeatZone);
        assertEquals(0, Context.mComfortSeatServiceInterface.mHeatedSeatStatus);
        // FR_HS_RQ_TGW
        _MethodAvoidSetConflict.invoke(service, CAEStatic.FR_HS_RQ_TGW, 2);
        assertNotEquals(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT, Context.mComfortSeatServiceInterface.mSeatZone);
        assertEquals(0, Context.mComfortSeatServiceInterface.mHeatedSeatStatus);
        // PowerLevelReq
        _MethodAvoidSetConflict.invoke(service, CAEStatic.PowerLevelReq, 3);
        assertNotEquals(IpcManagerConstants.Kind.POWER_LEVEL, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mKind);
        assertEquals(0, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mValue);
        // EV_ConsumptionUnit_Req
        _MethodAvoidSetConflict.invoke(service, CAEStatic.EV_ConsumptionUnit_Req, 4);
        assertNotEquals(IpcManagerConstants.Kind.UNITS_EV_CONSUMPTION, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mKind);
        assertEquals(0, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mValue);

        // ok
        Context.mComfortSeatServiceInterface.mThrow = false;
        Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mThrow = false;

        _FailCarLine.set(service, idCanArchiUnknown);
        Context.mComfortSeatServiceInterface.mSeatZone = 0;
        Context.mComfortSeatServiceInterface.mHeatedSeatStatus = 0;
        Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mKind = 0;
        Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mValue = 0;
        // FL_HS_RQ_TGW
        _MethodAvoidSetConflict.invoke(service, CAEStatic.FL_HS_RQ_TGW, 1);
        // assertEquals(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT, Context.mComfortSeatServiceInterface.mSeatZone);
        // assertEquals(1, Context.mComfortSeatServiceInterface.mHeatedSeatStatus);
        // FR_HS_RQ_TGW
        _MethodAvoidSetConflict.invoke(service, CAEStatic.FR_HS_RQ_TGW, 2);
        // assertEquals(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT, Context.mComfortSeatServiceInterface.mSeatZone);
        // assertEquals(2, Context.mComfortSeatServiceInterface.mHeatedSeatStatus);
        // PowerLevelReq
        _MethodAvoidSetConflict.invoke(service, CAEStatic.PowerLevelReq, 3);
        // assertEquals(IpcManagerConstants.Kind.POWER_LEVEL, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mKind);
        // assertEquals(3, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mValue);
        // EV_ConsumptionUnit_Req
        _MethodAvoidSetConflict.invoke(service, CAEStatic.EV_ConsumptionUnit_Req, 4);
        // assertEquals(IpcManagerConstants.Kind.UNITS_EV_CONSUMPTION, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mKind);
        // assertEquals(4, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mValue);

        // RemoteException
        Context.mComfortSeatServiceInterface.mThrow = true;
        Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mThrow = true;

        _FailCarLine.set(service, idCanArchiAtlH);
        Context.mComfortSeatServiceInterface.mSeatZone = 0;
        Context.mComfortSeatServiceInterface.mHeatedSeatStatus = 0;
        Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mKind = 0;
        Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mValue = 0;
        // E_SAVE
        _MethodAvoidSetConflict.invoke(service, CAEStatic.ESaveReq, 1);
        assertNotEquals(IpcManagerConstants.Kind.E_SAVE, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mKind);
        assertEquals(0, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mValue);
        // FL_HS_RQ_TGW
        _MethodAvoidSetConflict.invoke(service, CAEStatic.FL_HS_RQ_TGW, 2);
        assertNotEquals(IpcManagerConstants.Kind.FL_HS_TLM, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mKind);
        assertEquals(0, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mValue);
        // FL_VS_RQ_TGW
        _MethodAvoidSetConflict.invoke(service, CAEStatic.FL_VS_RQ_TGW, 3);
        assertNotEquals(IpcManagerConstants.Kind.FL_VS_TLM, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mKind);
        assertEquals(0, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mValue);
        // FR_HS_RQ_TGW
        _MethodAvoidSetConflict.invoke(service, CAEStatic.FR_HS_RQ_TGW, 4);
        assertNotEquals(IpcManagerConstants.Kind.FR_HS_TLM, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mKind);
        assertEquals(0, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mValue);
        // FR_VS_RQ_TGW
        _MethodAvoidSetConflict.invoke(service, CAEStatic.FR_VS_RQ_TGW, 5);
        assertNotEquals(IpcManagerConstants.Kind.FR_VS_TLM, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mKind);
        assertEquals(0, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mValue);
        // HSW_RQ_TGW
        _MethodAvoidSetConflict.invoke(service, CAEStatic.HSW_RQ_TGW, 6);
        assertNotEquals(IpcManagerConstants.Kind.HSW_TLM, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mKind);
        assertEquals(0, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mValue);
        // PowerLevelReq
        _MethodAvoidSetConflict.invoke(service, CAEStatic.PowerLevelReq, 7);
        assertNotEquals(IpcManagerConstants.Kind.POWER_LEVEL, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mKind);
        assertEquals(0, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mValue);
        // EV_ConsumptionUnit_Req
        _MethodAvoidSetConflict.invoke(service, CAEStatic.EV_ConsumptionUnit_Req, 8);
        assertNotEquals(IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mKind);
        assertEquals(0, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mValue);

        // ok
        Context.mComfortSeatServiceInterface.mThrow = false;
        Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mThrow = false;

        _FailCarLine.set(service, idCanArchiAtlM);
        Context.mComfortSeatServiceInterface.mSeatZone = 0;
        Context.mComfortSeatServiceInterface.mHeatedSeatStatus = 0;
        Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mKind = 0;
        Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mValue = 0;
        // E_SAVE
        _MethodAvoidSetConflict.invoke(service, CAEStatic.ESaveReq, 1);
        assertEquals(IpcManagerConstants.Kind.E_SAVE, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mKind);
        assertEquals(1, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mValue);
        // FL_HS_RQ_TGW
        _MethodAvoidSetConflict.invoke(service, CAEStatic.FL_HS_RQ_TGW, 2);
        assertEquals(IpcManagerConstants.Kind.FL_HS_TLM, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mKind);
        assertEquals(2, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mValue);
        // FL_VS_RQ_TGW
        _MethodAvoidSetConflict.invoke(service, CAEStatic.FL_VS_RQ_TGW, 3);
        assertEquals(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT,
                Context.mComfortSeatServiceInterface.mSeatZone_2);
        assertEquals(3, Context.mComfortSeatServiceInterface.mVentedSeatStatus);
        // FR_HS_RQ_TGW
        _MethodAvoidSetConflict.invoke(service, CAEStatic.FR_HS_RQ_TGW, 4);
        assertEquals(IpcManagerConstants.Kind.FR_HS_TLM, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mKind);
        assertEquals(4, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mValue);
        // FR_VS_RQ_TGW
        _MethodAvoidSetConflict.invoke(service, CAEStatic.FR_VS_RQ_TGW, 5);
        assertEquals(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT,
                Context.mComfortSeatServiceInterface.mSeatZone_2);
        assertEquals(5, Context.mComfortSeatServiceInterface.mVentedSeatStatus);
        // HSW_RQ_TGW
        _MethodAvoidSetConflict.invoke(service, CAEStatic.HSW_RQ_TGW, 6);
        assertEquals(IpcManagerConstants.Kind.HSW_TLM, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mKind);
        assertEquals(6, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mValue);
        // PowerLevelReq
        _MethodAvoidSetConflict.invoke(service, CAEStatic.PowerLevelReq, 7);
        assertEquals(IpcManagerConstants.Kind.POWER_LEVEL, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mKind);
        assertEquals(7, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mValue);
        // EV_ConsumptionUnit_Req
        _MethodAvoidSetConflict.invoke(service, CAEStatic.EV_ConsumptionUnit_Req, 8);
        assertEquals(IpcManagerConstants.Kind.UNITS_EV_CONSUMPTION,
                Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mKind);
        assertEquals(8, Context.mIipcmanagerserviceinterface.mIipcManagerTelematicRequestInterface.mValue);
    }

    @Test
    void test_setInt() throws NoSuchFieldException, IllegalAccessException {
        FcaCarService service = new FcaCarService();
        service.onCreate();

        Intent samStatusIntent = new Intent(AppManagerConstants.ACTION_SEND_SAM);
        samStatusIntent.putExtra(AppManagerConstants.EXTRA_SAM, true);
        service.sendBroadcast(samStatusIntent);

        IFcaCarServiceInterface.Stub binder = (IFcaCarServiceInterface.Stub) service.onBind(new Intent());

        ErrNo errNo = new ErrNo();

        final BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceCallback cb = new IFcaCarServiceCallback() {
            @Override
            public void onSetFailed(int lid) throws RemoteException {
                onSetFailed.result = true;
            }
        };
        IFcaCarServiceCallback cbThrow = new IFcaCarServiceCallback() {
            @Override
            public void onSetFailed(int lid) throws RemoteException {
                throw new RemoteException();
            }
        };

        FcaCarServicePermissions.PERMISSIONS[0][FcaCarServicePermissions.GET] = "";
        FcaCarServicePermissions.PERMISSIONS[0][FcaCarServicePermissions.SET] = "";
        FcaCarServicePermissions.PERMISSIONS[0][FcaCarServicePermissions.REGISTER] = "";
        FcaCarServicePermissions.PERMISSIONS[0][FcaCarServicePermissions.UNREGISTER] = "";
        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.GET] = "";
        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.SET] = "";
        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.REGISTER] = "";
        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.UNREGISTER] = "";

        assertTrue(binder != null);

        binder.setInt(1, 0, null, errNo);

        binder.setInt(1, 0, cb, errNo);
        assertEquals(false, onSetFailed.result);

        binder.setInt(0, 0, null, errNo);
        errNo.code = ErrNo.ERR_OK;

        binder.setInt(0, 0, cbThrow, errNo);
        binder.setInt(0, 0, cb, errNo);
        assertEquals(true, onSetFailed.result);

        Field _FailCallbacks = service.getClass().getDeclaredField("mFailCallbacks");
        _FailCallbacks.setAccessible(true);
        for (int i = 0, nsize = ((SparseArray<RemoteCallbackList<IFcaCarServiceCallback>>) _FailCallbacks.get(service)).size(); i < nsize; i++) {
            RemoteCallbackList<IFcaCarServiceCallback> callbackList = ((SparseArray<RemoteCallbackList<IFcaCarServiceCallback>>) _FailCallbacks.get(service)).valueAt(i);
            callbackList.kill();
        }
        binder.setInt(1, 0, cb, errNo);
        assertEquals(ErrNo.ERR_GENERIC, errNo.code);
    }

    @Test
    void test_setLong() throws NoSuchFieldException, IllegalAccessException {
        FcaCarService service = new FcaCarService();
        service.onCreate();

        Intent samStatusIntent = new Intent(AppManagerConstants.ACTION_SEND_SAM);
        samStatusIntent.putExtra(AppManagerConstants.EXTRA_SAM, true);
        service.sendBroadcast(samStatusIntent);

        IFcaCarServiceInterface.Stub binder = (IFcaCarServiceInterface.Stub) service.onBind(new Intent());

        ErrNo errNo = new ErrNo();

        final BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceCallback cb = new IFcaCarServiceCallback() {
            @Override
            public void onSetFailed(int lid) throws RemoteException {
                onSetFailed.result = true;
            }
        };
        IFcaCarServiceCallback cbThrow = new IFcaCarServiceCallback() {
            @Override
            public void onSetFailed(int lid) throws RemoteException {
                throw new RemoteException();
            }
        };

        FcaCarServicePermissions.PERMISSIONS[0][FcaCarServicePermissions.GET] = "";
        FcaCarServicePermissions.PERMISSIONS[0][FcaCarServicePermissions.SET] = "";
        FcaCarServicePermissions.PERMISSIONS[0][FcaCarServicePermissions.REGISTER] = "";
        FcaCarServicePermissions.PERMISSIONS[0][FcaCarServicePermissions.UNREGISTER] = "";
        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.GET] = "";
        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.SET] = "";
        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.REGISTER] = "";
        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.UNREGISTER] = "";

        assertTrue(binder != null);

        binder.setLong(1, 0, null, errNo);

        binder.setLong(1, 0, cb, errNo);
        assertEquals(false, onSetFailed.result);

        binder.setLong(0, 0, null, errNo);
        errNo.code = ErrNo.ERR_OK;

        binder.setLong(0, 0, cbThrow, errNo);
        binder.setLong(0, 0, cb, errNo);
        assertEquals(true, onSetFailed.result);

        Field _FailCallbacks = service.getClass().getDeclaredField("mFailCallbacks");
        _FailCallbacks.setAccessible(true);
        for (int i = 0, nsize = ((SparseArray<RemoteCallbackList<IFcaCarServiceCallback>>) _FailCallbacks.get(service)).size(); i < nsize; i++) {
            RemoteCallbackList<IFcaCarServiceCallback> callbackList = ((SparseArray<RemoteCallbackList<IFcaCarServiceCallback>>) _FailCallbacks.get(service)).valueAt(i);
            callbackList.kill();
        }
        binder.setLong(1, 0, cb, errNo);
        assertEquals(ErrNo.ERR_GENERIC, errNo.code);
    }

    @Test
    void test_setFloat() throws NoSuchFieldException, IllegalAccessException {
        FcaCarService service = new FcaCarService();
        service.onCreate();

        Intent samStatusIntent = new Intent(AppManagerConstants.ACTION_SEND_SAM);
        samStatusIntent.putExtra(AppManagerConstants.EXTRA_SAM, true);
        service.sendBroadcast(samStatusIntent);

        IFcaCarServiceInterface.Stub binder = (IFcaCarServiceInterface.Stub) service.onBind(new Intent());

        ErrNo errNo = new ErrNo();

        final BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceCallback cb = new IFcaCarServiceCallback() {
            @Override
            public void onSetFailed(int lid) throws RemoteException {
                onSetFailed.result = true;
            }
        };
        IFcaCarServiceCallback cbThrow = new IFcaCarServiceCallback() {
            @Override
            public void onSetFailed(int lid) throws RemoteException {
                throw new RemoteException();
            }
        };

        FcaCarServicePermissions.PERMISSIONS[0][FcaCarServicePermissions.GET] = "";
        FcaCarServicePermissions.PERMISSIONS[0][FcaCarServicePermissions.SET] = "";
        FcaCarServicePermissions.PERMISSIONS[0][FcaCarServicePermissions.REGISTER] = "";
        FcaCarServicePermissions.PERMISSIONS[0][FcaCarServicePermissions.UNREGISTER] = "";
        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.GET] = "";
        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.SET] = "";
        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.REGISTER] = "";
        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.UNREGISTER] = "";

        assertTrue(binder != null);

        binder.setFloat(1, 0.0f, null, errNo);

        binder.setFloat(1, 0.0f, cb, errNo);
        assertEquals(false, onSetFailed.result);

        binder.setFloat(0, 0.0f, null, errNo);
        errNo.code = ErrNo.ERR_OK;

        binder.setFloat(0, 0.0f, cbThrow, errNo);
        binder.setFloat(0, 0.0f, cb, errNo);
        assertEquals(true, onSetFailed.result);

        Field _FailCallbacks = service.getClass().getDeclaredField("mFailCallbacks");
        _FailCallbacks.setAccessible(true);
        for (int i = 0, nsize = ((SparseArray<RemoteCallbackList<IFcaCarServiceCallback>>) _FailCallbacks.get(service)).size(); i < nsize; i++) {
            RemoteCallbackList<IFcaCarServiceCallback> callbackList = ((SparseArray<RemoteCallbackList<IFcaCarServiceCallback>>) _FailCallbacks.get(service)).valueAt(i);
            callbackList.kill();
        }
        binder.setFloat(1, 0.0f, cb, errNo);
        assertEquals(ErrNo.ERR_GENERIC, errNo.code);
    }

    @Test
    void test_getInt() {
        FcaCarService service = new FcaCarService();
        service.onCreate();

        Intent samStatusIntent = new Intent(AppManagerConstants.ACTION_SEND_SAM);
        samStatusIntent.putExtra(AppManagerConstants.EXTRA_SAM, true);
        service.sendBroadcast(samStatusIntent);

        IFcaCarServiceInterface.Stub binder = (IFcaCarServiceInterface.Stub) service.onBind(new Intent());

        ErrNo errNo = new ErrNo();

        assertTrue(binder != null);

        assertEquals(0, binder.getInt(1, errNo));
    }

    @Test
    void test_getLong() {
        FcaCarService service = new FcaCarService();
        service.onCreate();

        Intent samStatusIntent = new Intent(AppManagerConstants.ACTION_SEND_SAM);
        samStatusIntent.putExtra(AppManagerConstants.EXTRA_SAM, true);
        service.sendBroadcast(samStatusIntent);

        IFcaCarServiceInterface.Stub binder = (IFcaCarServiceInterface.Stub) service.onBind(new Intent());

        ErrNo errNo = new ErrNo();

        assertTrue(binder != null);

        assertEquals(0, binder.getLong(1, errNo));
    }

    @Test
    void test_getFloat() {
        FcaCarService service = new FcaCarService();
        service.onCreate();

        Intent samStatusIntent = new Intent(AppManagerConstants.ACTION_SEND_SAM);
        samStatusIntent.putExtra(AppManagerConstants.EXTRA_SAM, true);
        service.sendBroadcast(samStatusIntent);

        IFcaCarServiceInterface.Stub binder = (IFcaCarServiceInterface.Stub) service.onBind(new Intent());

        ErrNo errNo = new ErrNo();

        assertTrue(binder != null);

        assertEquals(0.0f, binder.getFloat(1, errNo));
    }

    @Test
    void test_change() throws NoSuchFieldException, IllegalAccessException {
        FcaCarService service = new FcaCarService();
        service.onCreate();
        IFcaCarServiceInterface.Stub binder = (IFcaCarServiceInterface.Stub) service.onBind(new Intent());

        ErrNo errNo = new ErrNo();

        final BooleanWrap onIntChange = new BooleanWrap(false);
        final BooleanWrap onLongChange = new BooleanWrap(false);
        final BooleanWrap onFloatChange = new BooleanWrap(false);
        IFcaCarServiceCallback cb = new IFcaCarServiceCallback() {
            @Override
            public void onIntChange(int lid, int value, ErrNo errno) throws RemoteException {
                onIntChange.result = errno.code == ErrNo.ERR_OK;
            }

            @Override
            public void onLongChange(int lid, long value, ErrNo errno) throws RemoteException {
                onLongChange.result = errno.code == ErrNo.ERR_OK;
            }

            @Override
            public void onFloatChange(int lid, float value, ErrNo errno) throws RemoteException {
                onFloatChange.result = errno.code == ErrNo.ERR_OK;
            }
        };

        IFcaCarServiceCallback cbThrow = new IFcaCarServiceCallback() {
            @Override
            public void onIntChange(int lid, int value, ErrNo errno) throws RemoteException {
                throw new RemoteException();
            }

            @Override
            public void onLongChange(int lid, long value, ErrNo errno) throws RemoteException {
                throw new RemoteException();
            }

            @Override
            public void onFloatChange(int lid, float value, ErrNo errno) throws RemoteException {
                throw new RemoteException();
            }
        };

        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.GET] = "";
        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.SET] = "";
        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.REGISTER] = "";
        FcaCarServicePermissions.PERMISSIONS[1][FcaCarServicePermissions.UNREGISTER] = "";

        binder.registerChange(1, null, errNo);
        binder.registerChange(0, cb, errNo);
        assertEquals(ErrNo.ERR_NOSUPPORT, errNo.code);
        errNo.code = ErrNo.ERR_OK;

        binder.registerChange(1, cb, errNo);
        binder.registerChange(1, cbThrow, errNo);

        binder.setInt(1, 0, cb, errNo);
        assertEquals(true, onIntChange.result);

        binder.setLong(1, 0, cb, errNo);
        assertEquals(true, onLongChange.result);

        binder.setFloat(1, 0.0f, cb, errNo);
        assertEquals(true, onFloatChange.result);

        errNo.code = ErrNo.ERR_INVALID;

        binder.setInt(1, 0, cb, errNo);
        assertEquals(false, onIntChange.result);

        binder.setLong(1, 0, cb, errNo);
        assertEquals(false, onLongChange.result);

        binder.setFloat(1, 0.0f, cb, errNo);
        assertEquals(false, onFloatChange.result);

        errNo.code = ErrNo.ERR_OK;

        binder.unregisterChange(1, null, errNo);
        binder.unregisterChange(0, cb, errNo);
        errNo.code = ErrNo.ERR_OK;

        binder.unregisterChange(1, cb, errNo);

        binder.registerChange(1, cb, errNo);
        Field _FailCallbacks = service.getClass().getDeclaredField("mChangeCallbacks");
        _FailCallbacks.setAccessible(true);
        ((SparseArray<RemoteCallbackList<IFcaCarServiceCallback>>) _FailCallbacks.get(service)).get(1).kill();
        binder.registerChange(1, cb, errNo);
        binder.unregisterChange(1, cb, errNo);
        binder.registerChange(1, cb, errNo);
        assertEquals(1, ((SparseArray<RemoteCallbackList<IFcaCarServiceCallback>>) _FailCallbacks.get(service)).get(1).getRegisteredCallbackCount());
        ((SparseArray<RemoteCallbackList<IFcaCarServiceCallback>>) _FailCallbacks.get(service)).clear();
        binder.unregisterChange(1, cb, errNo);
        assertEquals(null, ((SparseArray<RemoteCallbackList<IFcaCarServiceCallback>>) _FailCallbacks.get(service)).get(1));
    }

}
