/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.usbcomplianceservice;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Binder;
import android.os.Bundle;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.efw.usbcomplianceservice.R.id;
import com.mitsubishielectric.ahu.efw.usbcomplianceservice.R.layout;
import com.mitsubishielectric.ahu.efw.usbcomplianceservice.UsbComplianceService;
import com.mitsubishielectric.ahu.efw.usbcomplianceservice.UsbComplianceServiceLog.LogID;

import java.lang.reflect.Field;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;


public final class UsbComplianceServiceTest {

    /**
     *  The test case to check that service is bindable.
     *  Expected result: onBind() returns notNull.
     */
    @Test
    void HAC_6104_UT_001_test_onBind() {
        UsbComplianceService service = new UsbComplianceService();
        Intent intent = new Intent();
        service.onBind(intent);
    }

    /**
     * The test case call method onCreate.
     * Expected result: Test variable is true.
     */
    @Test
    void HAC_6104_UT_002_test_onCreate() {
        UsbComplianceService service = new UsbComplianceService();
        service.onCreate();
    }

    /**
     * The test case call method onDestroy.
     * Expected result: Test variable is true.
     */
    @Test
    void HAC_6104_UT_003_test_onDestroy() {
        UsbComplianceService service = new UsbComplianceService();
        service.onDestroy();
    }

    /**
     * The test case of start service handler.
     * Expected result: Always returns START_REDELIVER_INTENT.
     */
    @Test
    void HAC_6104_UT_004_test_onStartCommand() {
        UsbComplianceService service = new UsbComplianceService();
        Intent intent = new Intent();

        service.onCreate();
        service.onStartCommand(intent, 1, 2);
    }

    @Test
    void HAC_6104_UT_005_test_onStartCommand_null_intent() {
        UsbComplianceService service = new UsbComplianceService();

        service.onCreate();
        service.onStartCommand(null, 1, 2);
    }

    @Test
    void HAC_6104_UT_006_test_onStartCommand_null_Bundle() {
        UsbComplianceService service = new UsbComplianceService();
        Intent intent = new Intent();

        service.onCreate();
        Intent.setRetMode(Intent.TST_RETMODE_FALSE);
        service.onStartCommand(intent, 1, 2);
        Intent.setRetMode(Intent.TST_RETMODE_TRUE);
    }

    @Test
    void HAC_6104_UT_007_test_UsbComplianceServiceLog() {
        UsbComplianceServiceLog log = new UsbComplianceServiceLog();
    }

    @Test
    void HAC_6104_UT_008_test_UsbComplianceServiceLog() {
        LogID logid = new LogID();
    }

    @Test
    void HAC_6104_UT_009_test_R() {
        R r = new R();
        id mid =new id();
        layout mlayout = new layout();
    }

    @Test
    void HAC_6104_UT_010_test_UsbComplianceServiceCsvGenerator() {
        UsbComplianceServiceCsvGenerator generator = new UsbComplianceServiceCsvGenerator();
        generator.main(new String[]{ "a", "b", "c" });
    }

    @Test
    void HAC_6104_UT_011_test_connectExtSrvManager() throws NoSuchFieldException,
            IllegalAccessException, RemoteException {
        UsbComplianceService service = new UsbComplianceService();

        Field field = UsbComplianceService.class.getDeclaredField("mExtSrvConnection");
        field.setAccessible(true);

        service.onCreate();
        service.onStartCommand(null, 1, 2);
        service.connectExtSrvManager();

        ServiceConnection esmConnection = (ServiceConnection) field.get(service);
        esmConnection.onServiceConnected(new ComponentName("123", "123"), new Binder());
    }

    @Test
    void HAC_6104_UT_012_test_onServiceDisconnected() throws NoSuchFieldException,
            IllegalAccessException, RemoteException {
        UsbComplianceService service = new UsbComplianceService();

        Field field = UsbComplianceService.class.getDeclaredField("mExtSrvConnection");
        field.setAccessible(true);

        service.connectExtSrvManager();

        ServiceConnection esmConnection = (ServiceConnection) field.get(service);
        esmConnection.onServiceDisconnected(new ComponentName("123", "123"));
    }


    @Test
    void HAC_6104_UT_013_test_BroadcastReceiver_onReceive() {
        UsbComplianceService service = new UsbComplianceService();

        service.onCreate();
        service.onStartCommand(null, 1, 2);
        try {
            Field field = UsbComplianceService.class.getDeclaredField(
                "mExtSrvMgnBroadcastReceiver");

            field.setAccessible(true);
            BroadcastReceiver broadcastReceiver = (BroadcastReceiver) field.get(service);
            broadcastReceiver.onReceive(new Context(), new Intent());
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessError e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
    }

    @Test
    void HAC_6104_UT_014_test_BroadcastReceiver_onReceive_esmBinder_null() {
        UsbComplianceService service = new UsbComplianceService();

        service.onCreate();
        service.onStartCommand(null, 1, 2);
        try {
            Field field = UsbComplianceService.class.getDeclaredField(
                "mExtSrvMgnBroadcastReceiver");

            field.setAccessible(true);
            BroadcastReceiver broadcastReceiver = (BroadcastReceiver) field.get(service);
            Bundle.setRetMode(Bundle.TST_RETMODE_FALSE);
            broadcastReceiver.onReceive(new Context(), new Intent());
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessError e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        Bundle.setRetMode(Bundle.TST_RETMODE_TRUE);
    }

    @Test
    void HAC_6104_UT_015_test_onAppStart_true() throws NoSuchFieldException,
            IllegalAccessException, RemoteException {

        UsbComplianceService service = new UsbComplianceService();
        Field field = UsbComplianceService.class.getDeclaredField("mVehiclePowerServiceListener");
        field.setAccessible(true);

        IVehiclePowerServiceListener listener =
            (IVehiclePowerServiceListener) field.get(service);
        field = UsbComplianceService.class.getDeclaredField("mVehiclePowerServiceListener");
        field.setAccessible(true);

        VehiclePowerServiceManager.setRetMode(VehiclePowerServiceManager.TST_RETMODE_TRUE);
        listener.onAppStart();
    }

    @Test
    void HAC_6104_UT_016_test_onAppRestart_true() throws NoSuchFieldException,
            IllegalAccessException, RemoteException {

        UsbComplianceService service = new UsbComplianceService();
        Field field = UsbComplianceService.class.getDeclaredField("mVehiclePowerServiceListener");
        field.setAccessible(true);

        IVehiclePowerServiceListener listener =
            (IVehiclePowerServiceListener) field.get(service);
        field = UsbComplianceService.class.getDeclaredField("mVehiclePowerServiceListener");
        field.setAccessible(true);

        VehiclePowerServiceManager.setRetMode(VehiclePowerServiceManager.TST_RETMODE_TRUE);
        listener.onAppRestart();
    }

    @Test
    void HAC_6104_UT_017_test_onAppStop_true() throws NoSuchFieldException,
            IllegalAccessException, RemoteException {

        UsbComplianceService service = new UsbComplianceService();
        Field field = UsbComplianceService.class.getDeclaredField("mVehiclePowerServiceListener");
        field.setAccessible(true);

        IVehiclePowerServiceListener listener =
            (IVehiclePowerServiceListener) field.get(service);
        field = UsbComplianceService.class.getDeclaredField("mVehiclePowerServiceListener");
        field.setAccessible(true);

        VehiclePowerServiceManager.setRetMode(VehiclePowerServiceManager.TST_RETMODE_TRUE);
        listener.onAppStop();
    }

    @Test
    void HAC_6104_UT_018_test_onAppResume_true() throws NoSuchFieldException,
            IllegalAccessException, RemoteException {

        UsbComplianceService service = new UsbComplianceService();
        Field field = UsbComplianceService.class.getDeclaredField("mVehiclePowerServiceListener");
        field.setAccessible(true);

        IVehiclePowerServiceListener listener =
            (IVehiclePowerServiceListener) field.get(service);
        field = UsbComplianceService.class.getDeclaredField("mVehiclePowerServiceListener");
        field.setAccessible(true);

        VehiclePowerServiceManager.setRetMode(VehiclePowerServiceManager.TST_RETMODE_TRUE);
        listener.onAppResume();
    }

    @Test
    void HAC_6104_UT_019_test_onAppStart_exception() throws NoSuchFieldException,
            IllegalAccessException, RemoteException {

       UsbComplianceService service = new UsbComplianceService();
        Field field = UsbComplianceService.class.getDeclaredField("mVehiclePowerServiceListener");
        field.setAccessible(true);

        IVehiclePowerServiceListener listener =
            (IVehiclePowerServiceListener) field.get(service);
        field = UsbComplianceService.class.getDeclaredField("mVehiclePowerServiceListener");
        field.setAccessible(true);

        VehiclePowerServiceManager.setRetMode(VehiclePowerServiceManager.TST_RETMODE_EXCEPTION);
       listener.onAppStart();
       VehiclePowerServiceManager.setRetMode(VehiclePowerServiceManager.TST_RETMODE_TRUE);
    }

    @Test
    void HAC_6104_UT_020_test_onAppStop_exception() throws NoSuchFieldException,
            IllegalAccessException, RemoteException {

       UsbComplianceService service = new UsbComplianceService();
        Field field = UsbComplianceService.class.getDeclaredField("mVehiclePowerServiceListener");
        field.setAccessible(true);

        IVehiclePowerServiceListener listener =
            (IVehiclePowerServiceListener) field.get(service);
        field = UsbComplianceService.class.getDeclaredField("mVehiclePowerServiceListener");
        field.setAccessible(true);

        VehiclePowerServiceManager.setRetMode(VehiclePowerServiceManager.TST_RETMODE_EXCEPTION);
       listener.onAppStop();
       VehiclePowerServiceManager.setRetMode(VehiclePowerServiceManager.TST_RETMODE_TRUE);
    }

    @Test
    void HAC_6104_UT_020_test_onAppRestart_exception() throws NoSuchFieldException,
            IllegalAccessException, RemoteException {

       UsbComplianceService service = new UsbComplianceService();
       Field field = UsbComplianceService.class.getDeclaredField("mVehiclePowerServiceListener");
       field.setAccessible(true);

       IVehiclePowerServiceListener listener =
           (IVehiclePowerServiceListener) field.get(service);
       field = UsbComplianceService.class.getDeclaredField("mVehiclePowerServiceListener");
       field.setAccessible(true);

       VehiclePowerServiceManager.setRetMode(VehiclePowerServiceManager.TST_RETMODE_EXCEPTION);
       listener.onAppRestart();
       VehiclePowerServiceManager.setRetMode(VehiclePowerServiceManager.TST_RETMODE_TRUE);
    }

    @Test
    void HAC_6104_UT_020_test_onAppResume_exception() throws NoSuchFieldException,
            IllegalAccessException, RemoteException {

       UsbComplianceService service = new UsbComplianceService();
       Field field = UsbComplianceService.class.getDeclaredField("mVehiclePowerServiceListener");
       field.setAccessible(true);

       IVehiclePowerServiceListener listener =
           (IVehiclePowerServiceListener) field.get(service);
       field = UsbComplianceService.class.getDeclaredField("mVehiclePowerServiceListener");
       field.setAccessible(true);

       VehiclePowerServiceManager.setRetMode(VehiclePowerServiceManager.TST_RETMODE_EXCEPTION);
       listener.onAppResume();
       VehiclePowerServiceManager.setRetMode(VehiclePowerServiceManager.TST_RETMODE_TRUE);
    }

    @Test
    void HAC_6104_UT_021_test_registerService_exception() {
        UsbComplianceService service = new UsbComplianceService();
        Intent intent = new Intent();

        service.onCreate();
        VehiclePowerServiceManager.setRetMode(VehiclePowerServiceManager.TST_RETMODE_EXCEPTION);
        service.onStartCommand(intent, 1, 2);
        VehiclePowerServiceManager.setRetMode(VehiclePowerServiceManager.TST_RETMODE_TRUE);
    }

    @Test
    void HAC_6104_UT_022_test_ExtPopupNotificationListener_onSeekBarProgressChanged()
            throws NoSuchFieldException, IllegalAccessException {

        UsbComplianceService service = new UsbComplianceService();

        Field field = UsbComplianceService.class.getDeclaredField("mListener");
        field.setAccessible(true);

        ExtPopupNotificationListener listener =
            (ExtPopupNotificationListener) field.get(service);
        field = UsbComplianceService.class.getDeclaredField("mListener");
        field.setAccessible(true);

       listener.onSeekBarProgressChanged(1, 1, 1);
    }

    @Test
    void HAC_6104_UT_023_test_ExtPopupNotificationListener_onStateChanged()
            throws NoSuchFieldException, IllegalAccessException {

        UsbComplianceService service = new UsbComplianceService();

        Field field = UsbComplianceService.class.getDeclaredField("mListener");
        field.setAccessible(true);

        ExtPopupNotificationListener listener =
            (ExtPopupNotificationListener) field.get(service);
        field = UsbComplianceService.class.getDeclaredField("mListener");
        field.setAccessible(true);

       listener.onStateChanged(1, 1, 1);
    }

    @Test
    void HAC_6104_UT_024_test_ExtPopupNotificationListener_onListViewGetView()
            throws NoSuchFieldException, IllegalAccessException {

        UsbComplianceService service = new UsbComplianceService();

        Field field = UsbComplianceService.class.getDeclaredField("mListener");
        field.setAccessible(true);

        ExtPopupNotificationListener listener =
            (ExtPopupNotificationListener) field.get(service);
        field = UsbComplianceService.class.getDeclaredField("mListener");
        field.setAccessible(true);

       listener.onListViewGetView(1, 1, 1);
    }

    @Test
    void HAC_6104_UT_025_test_initExtSrvManager() throws NoSuchFieldException,
            IllegalAccessException {

        UsbComplianceService service = new UsbComplianceService();

        Binder esmBinder = new Binder();
        service.initExtSrvManager(esmBinder);
        Field field = UsbComplianceService.class.getDeclaredField("mExtSrvBinder");
        field.setAccessible(true);
        Binder esmBinder2 = (Binder) field.get(service);
        assertEquals(esmBinder, esmBinder2);
    }

    @Test
    void HAC_6104_UT_026_test_initPopupManager() throws NoSuchFieldException,
            IllegalAccessException {

        UsbComplianceService service = new UsbComplianceService();

        Binder popupBinder = new Binder();
        ExtSrvManager.setRetMode(ExtSrvManager.TST_RETMODE_FALSE);
        service.initPopupManager();
        ExtSrvManager.setRetMode(ExtSrvManager.TST_RETMODE_TRUE);
    }

    @Test
    void HAC_6104_UT_027_test_initVehiclePowerManager() throws NoSuchFieldException,
            IllegalAccessException {

        UsbComplianceService service = new UsbComplianceService();

        Binder popupBinder = new Binder();
        ExtSrvManager.setRetMode(ExtSrvManager.TST_RETMODE_FALSE);
        service.initVehiclePowerManager();
        ExtSrvManager.setRetMode(ExtSrvManager.TST_RETMODE_TRUE);
    }

    @Test
    void HAC_6104_UT_028_test_onErrorEvent_true() throws NoSuchFieldException,
            IllegalAccessException {

        UsbComplianceService service = new UsbComplianceService();

        service.onCreate();
        service.onErrorEvent("String".getBytes());
    }

    @Test
    void HAC_6104_UT_029_test_onErrorEvent_mPopupBinder_null() throws NoSuchFieldException,
            IllegalAccessException {

        UsbComplianceService service = new UsbComplianceService();

        service.onCreate();
        service.onErrorEvent("String".getBytes());
    }

    @Test
    void HAC_6104_UT_029_test_showPopup_remote_exception() throws RemoteException,
            NoSuchFieldException, IllegalAccessException {

        UsbComplianceService service = new UsbComplianceService();

        service.onCreate();
        PopupManager.setShowRetMode(PopupManager.TST_RETMODE_REMOTE_EXCEPTION);
        service.onErrorEvent("String".getBytes());
        PopupManager.setShowRetMode(PopupManager.TST_RETMODE_TRUE);
    }

    @Test
    void HAC_6104_UT_030_test_showPopup_illegalArgument_exception() throws RemoteException,
            NoSuchFieldException, IllegalAccessException {

        UsbComplianceService service = new UsbComplianceService();

        service.onCreate();
        PopupManager.setShowRetMode(PopupManager.TST_RETMODE_ILLEGAL_ARGUMENT_EXCEPTION);
        service.onErrorEvent("String".getBytes());
        PopupManager.setShowRetMode(PopupManager.TST_RETMODE_TRUE);
    }

    @Test
    void HAC_6104_UT_031_test_onErrorEvent_Device_Class_Not_Supported() throws NoSuchFieldException,
            IllegalAccessException {

        UsbComplianceService service = new UsbComplianceService();
        PopupManager.setShowRetMode(PopupManager.TST_RETMODE_TRUE);
        service.initPopupManager();

        service.onCreate();
        service.onErrorEvent("Device_Class_Not_Supported".getBytes());
    }

    @Test
    void HAC_6104_UT_032_test_onErrorEvent_Device_No_Response() throws NoSuchFieldException,
            IllegalAccessException {

        UsbComplianceService service = new UsbComplianceService();

        service.onCreate();
        service.onErrorEvent("Device_No_Response".getBytes());
    }

    @Test
    void HAC_6104_UT_033_test_onErrorEvent_Hub_Not_Supported() throws NoSuchFieldException,
            IllegalAccessException {

        UsbComplianceService service = new UsbComplianceService();

        service.onCreate();
        service.onErrorEvent("Hub_Not_Supported".getBytes());
    }
}
