/**
 * @file PhoneHMIManagerTest.java
 * @brief Test class for PhoneHMIManager
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Subin Suresh
 */
package com.mitsubishielectric.ahu.app.phone.presentation;

import android.content.ComponentName;
import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Looper;

import com.mitsubishielectric.ahu.app.phone.IWidgetLoadingScreenObserver;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

import junit.framework.TestCase;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;

@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic", "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData", "android.os.Bundle"})
@RunWith(PowerMockRunner.class)
@PrepareForTest({Looper.class,ComponentName.class, Handler.class,HandlerThread.class,Looper.class, ExtSrvManager.class, VehiclePowerServiceManager.class})
public class PhoneHMIManagerTest {



    @Mock
    PhoneHMIManager phoneHMIManager;

    @Mock
    Context context;

    @Mock
    HandlerThread handlerThread;


    @Mock
    Handler mVpsStatusHandler = mock(Handler.class);

    @Mock
    ExtSrvManager extSrvManager;

    @Mock
    VehiclePowerServiceManager vehiclePowerServiceManager;


    private void setPrivateField(String fieldName, Object value) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = PhoneHMIManager.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(phoneHMIManager, value);
    }

    @Before
    public void setUp() throws Exception {

        MockitoAnnotations.initMocks(this);
//        PowerMockito.suppress(constructor(PhoneHMIManager.class));
        PowerMockito.suppress(constructor(Looper.class));

        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(VehiclePowerServiceManager.class);

        when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        when(extSrvManager.getService(Const.VEHICLE_POWER_SERVICE)).thenReturn(mock(IBinder.class));
        when(VehiclePowerServiceManager.getInstance()).thenReturn(vehiclePowerServiceManager);
//        PowerMockito.suppress(Handler.class.getConstructor(Looper.class));

        phoneHMIManager = PhoneHMIManager.getInstance(context);

        setPrivateField("mVpsStatusHandler", mVpsStatusHandler);

    }

    @Test
    public void test_isAppEarlyStarted() throws Exception{
        phoneHMIManager.isAppEarlyStarted();
    }

    @Test
    public void test_notifyEarlyAppBindStatus() throws Exception{
        mVpsStatusHandler = mock(Handler.class);

//        Mockito.doNothing().when(mVpsStatusHandler).removeCallbacks(mock(Runnable.class));


        Method method = phoneHMIManager.getClass().getDeclaredMethod("notifyEarlyAppBindStatus");
        method.setAccessible(true);
        method.invoke(phoneHMIManager);
    }

    @Test
    public void test_isInstanceAvailable() throws Exception{
        phoneHMIManager.isInstanceAvailable();
    }

    @Test
    public void test_resetOnAppStop() throws Exception{
        phoneHMIManager.resetOnAppStop();
    }

    @Test
    public void test_getEarlyAppStatusFromVehicle_ifIfIf() throws Exception{
        setPrivateField("mExtServiceBindStatus",true);
        phoneHMIManager.getEarlyAppStatusFromVehicle();
    }

    @Test
    public void test_getEarlyAppStatusFromVehicle_ifIfElse() throws Exception{
        when(ExtSrvManager.getInstance()).thenReturn(null);
        setPrivateField("mExtServiceBindStatus",true);
        phoneHMIManager.getEarlyAppStatusFromVehicle();
    }

    @Test
    public void test_getEarlyAppStatusFromVehicle_ifIf_Else() throws Exception{
        when(ExtSrvManager.getInstance()).thenReturn(null);
        when(VehiclePowerServiceManager.getInstance()).thenReturn(null);
        setPrivateField("mExtServiceBindStatus",true);
        phoneHMIManager.getEarlyAppStatusFromVehicle();
    }

    @Test
    public void test_unRegister() throws Exception{
        phoneHMIManager.unRegister(mock(IWidgetLoadingScreenObserver.class));
    }

    @Test
    public void test_register() throws Exception{
        phoneHMIManager.register(mock(IWidgetLoadingScreenObserver.class));
    }

    @Test
    public void test_earlyAppStartedCheck() throws Exception{
        Method method = phoneHMIManager.getClass().getDeclaredMethod("earlyAppStartedCheck", int.class);
        method.setAccessible(true);
        method.invoke(phoneHMIManager,1);
    }

    @Test
    public void test_connectToVehiclePowerService_ifIf() throws Exception{
        Method method = phoneHMIManager.getClass().getDeclaredMethod("connectToVehiclePowerService", ExtSrvManager.class);
        method.setAccessible(true);
        method.invoke(phoneHMIManager,extSrvManager);
    }

    @Test
    public void test_connectToVehiclePowerService_ifElse() throws Exception{
        Method method = phoneHMIManager.getClass().getDeclaredMethod("connectToVehiclePowerService", ExtSrvManager.class);
        method.setAccessible(true);
        when(extSrvManager.getService(Const.VEHICLE_POWER_SERVICE)).thenReturn(null);
        method.invoke(phoneHMIManager,extSrvManager);
    }

    @Test
    public void test_connectToVehiclePowerService_else() throws Exception{
        Method method = phoneHMIManager.getClass().getDeclaredMethod("connectToVehiclePowerService", ExtSrvManager.class);
        method.setAccessible(true);
        extSrvManager = null;
        method.invoke(phoneHMIManager,extSrvManager);
    }

    @Test
    public void test_onExtendedServiceConnected_if() throws Exception{
        setPrivateField("mVpsStatusHandler", mock(Handler.class));
        Method method = phoneHMIManager.getClass().getDeclaredMethod("onExtendedServiceConnected", IBinder.class);
        method.setAccessible(true);
        method.invoke(phoneHMIManager,mock(IBinder.class));
    }

    @Test
    public void test_onExtendedServiceConnected_else() throws Exception{
        Method method = phoneHMIManager.getClass().getDeclaredMethod("onExtendedServiceConnected", IBinder.class);
        method.setAccessible(true);
        IBinder binder = null;
        method.invoke(phoneHMIManager, binder);
    }

    @Test
    public void test_onServiceConnected() throws Exception{
        Field field = phoneHMIManager.getClass().getDeclaredField("mExtSrvMgrConnection");
        field.setAccessible(true);
        Object object = field.get(phoneHMIManager);

        Method method = object.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class,IBinder.class);
        method.setAccessible(true);
        method.invoke(object,mock(ComponentName.class), null);
    }

    @Test
    public void test_onServiceDisconnected() throws Exception{
        Field field = phoneHMIManager.getClass().getDeclaredField("mExtSrvMgrConnection");
        field.setAccessible(true);
        Object object = field.get(phoneHMIManager);

        Method method = object.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        method.setAccessible(true);
        method.invoke(object,mock(ComponentName.class));
    }
}