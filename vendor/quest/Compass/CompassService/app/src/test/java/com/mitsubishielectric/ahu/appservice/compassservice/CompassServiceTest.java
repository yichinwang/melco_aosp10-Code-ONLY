/**
 * @file       CompassServiceTest.java
 * @brief      This file contains the Junit test cases for CompassService class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddare
 */

package com.mitsubishielectric.ahu.appservice.compassservice;


import android.app.Application;
import android.app.Service;
import android.content.ComponentName;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.location.LocationManager;
import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.LocaleList;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.compassservice.data.compass.CompassManager;
import com.mitsubishielectric.ahu.appservice.compassservice.data.compass.LocationTracker;
import com.mitsubishielectric.ahu.appservice.compassservice.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.compassservice.data.constants.CompassServiceConstants;
import com.mitsubishielectric.ahu.appservice.compassservice.data.cpucom.CompassCpuComManager;
import com.mitsubishielectric.ahu.appservice.compassservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.compassservice.data.power.VehiclePwrManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.lib.compassserviceinterface.ICompassServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.exceptions.misusing.NullInsteadOfMockException;
import org.mockito.internal.matchers.Null;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Locale;

import javassist.runtime.Inner;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.verifyPrivate;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;

/** 
 * @brief Class contains the JUnit test cases for CompassService class.
 * All the test cases for methods in the CompassService is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ CompassService.class,
        CompassManager.class, Locale.class,
        LogUtility.class, ExtSrvManager.class,
        VehiclePwrManager.class, VehicleCfgManager.class,
        VCString.class, IVehiclePowerServiceListener.Stub.class,
        ServiceConnection.class, Context.class,
        ContextWrapper.class, TraceLog.class,
        CompassCpuComManager.class, Configuration.class,
        LocaleList.class, Resources.class, ComponentName.class, StatusBarSupport.class})

public class CompassServiceTest {

    /**
     * Variable to store mocked object of LocationTracker.
     */
    @Mock
    private LocationTracker mLocationTracker;



    @Mock
    private LocationManager mLocationManager;

    @Mock
    private CompassCpuComManager mCompassCpuComManager;

    /**
     * Variable to store mocked object of Intent.
     */
    @Mock
    protected Intent mIntent;

    /**
     * Variable to store mocked object of CompassService.
     */
    private CompassService mCompassService;

    /**
     * Variable contains reference of CompassManager
     */
    private CompassManager mCompassManager;

    @Mock
    Binder mBinder;

    @Mock
    LogUtility mLogUtility;

    @Mock
    Context mContext;

    ExtSrvManager mExtSrvManager;

    @Mock
    VehiclePwrManager mVehiclePwrManager;

    @Mock
    VehicleCfgManager mVehicleCfgManager;


    @Mock
    ServiceConnection mSyncConnection;

    @Mock
    private FeatureSetServiceManager mFeatureSetServiceManager;


    /**
     * Method to be called before a test case.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * Method to verify initiateExtSrv method
     * @throws Exception
     */
    @Test
    public void test_initiateExtSrv() throws Exception {

        PowerMockito.suppress(MemberMatcher.constructor(CompassService.class));
        Field field = mCompassService.getClass().getDeclaredField("mLogUtility");
        field.setAccessible(true);
        field.set(mCompassService, mLogUtility);
        PowerMockito.suppress(PowerMockito.method(ExtSrvManager.class, "setBinder", IBinder.class));
        PowerMockito.mockStatic(ExtSrvManager.class);
        mExtSrvManager = mock(ExtSrvManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        Field field1 = mCompassService.getClass().getDeclaredField("mVehiclePwrManager");
        field1.setAccessible(true);
        field1.set(mCompassService, mVehiclePwrManager);
        Field vehicleCfgManager = mCompassService.getClass().getDeclaredField("mVehicleCfgManager");
        vehicleCfgManager.setAccessible(true);
        vehicleCfgManager.set(mCompassService, mVehicleCfgManager);

        PowerMockito.suppress(PowerMockito.constructor(CompassManager.class));
        mCompassManager = mock(CompassManager.class);
        Field compassManager = mCompassService.getClass().getDeclaredField("mCompassManager");
        compassManager.setAccessible(true);
        compassManager.set(mCompassService, mCompassManager);
        Field field2 = mCompassService.getClass().getDeclaredField("mCompassCpuComManager");
        field2.setAccessible(true);
        field2.set(mCompassService, mCompassCpuComManager);
        Field field3 = mCompassService.getClass().getDeclaredField("mFeatureSetServiceManager");
        field3.setAccessible(true);
        field3.set(mCompassService, mFeatureSetServiceManager);

        Whitebox.invokeMethod(mCompassService, "initiateExtSrv", mBinder);
        verify(mExtSrvManager, times(1)).getService("com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerService");
        verify(mCompassManager, times(1)).bindIpcService();
    }


    @Test
    public void test_initiateVehiclePowerServiceBinder() throws Exception {
        try {
            Field field = mCompassService.getClass().getDeclaredField("mLogUtility");
            field.setAccessible(true);
            field.set(mCompassService, mLogUtility);
            Field field1 = mCompassService.getClass().getDeclaredField("mVehiclePwrManager");
            field1.setAccessible(true);
            field1.set(mCompassService, mVehiclePwrManager);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        Whitebox.invokeMethod(mCompassService, "initiateVehiclePowerServiceBinder", mBinder);
        verify(mVehiclePwrManager, times(1)).setVehiclePowerServiceBinder(mBinder);
    }

    @Test
    public void test_initiateVehicleCfgSrv() throws Exception {
        mCompassService = new CompassService();
        try {
            Field field = mCompassService.getClass().getDeclaredField("mLogUtility");
            field.setAccessible(true);
            field.set(mCompassService, mLogUtility);
            Field field1 = mCompassService.getClass().getDeclaredField("mVehicleCfgManager");
            field1.setAccessible(true);
            field1.set(mCompassService, mVehicleCfgManager);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        Whitebox.invokeMethod(mCompassService, "initiateVehicleCfgSrv", mBinder);
        verify(mVehicleCfgManager, times(1)).setVehicleConfigBinder(mBinder);

    }

    @Test
    public void test_initiateCpuComSrv() throws Exception {
        mCompassService = new CompassService();
        PowerMockito.suppress(MemberMatcher.constructor(CompassManager.class));
        mCompassManager = mock(CompassManager.class);

        try {
            Field field = mCompassService.getClass().getDeclaredField("mLogUtility");
            field.setAccessible(true);
            field.set(mCompassService, mLogUtility);
            Field field1 = mCompassService.getClass().getDeclaredField("mCompassCpuComManager");
            field1.setAccessible(true);
            field1.set(mCompassService, mCompassCpuComManager);
            Field field2 = mCompassService.getClass().getDeclaredField("mCompassManager");
            field2.setAccessible(true);
            field2.set(mCompassService, mCompassManager);

        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        when(mCompassManager.getVehicleModelName()).thenReturn(CompassServiceConstants.VehicleModel.CHEROKEE);
        Whitebox.invokeMethod(mCompassService, "initiateCpuComSrv", mBinder);
        verify(mCompassCpuComManager, times(1)).setCpuComBinder(mBinder);

    }

    @Test
    public void test_registerToExtendedServiceManager() throws Exception {
        mCompassService = new CompassService();
        try {
            Field field = mCompassService.getClass().getDeclaredField("mLogUtility");
            field.setAccessible(true);
            field.set(mCompassService, mLogUtility);
            } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }

        PowerMockito.suppress(PowerMockito.method(ExtSrvManager.class, "setBinder"));
        Whitebox.invokeMethod(mCompassService, "registerToExtendedServiceManager", mBinder);
    }


    /**
     * Method to test onStartCommand() method.
     */
    @Test
    public void test_onStartCommand() throws Exception {
        Intent in = new Intent();
        PowerMockito.suppress(MemberMatcher.constructor(CompassManager.class));
        mCompassManager = mock(CompassManager.class);
        mCompassService = spy(CompassService.class);
        PowerMockito.suppress(PowerMockito.method(CompassService.class, "bindExtendedService"));
        when(mCompassService.getApplicationContext()).thenReturn(mContext);
        mCompassService.onStartCommand(in, 1, 1);
    }

    @Test
    public void test_bindExtendedService() throws Exception {
        mCompassService = mock(CompassService.class);
        when(mCompassService.getApplicationContext()).thenReturn(mContext);
        Whitebox.invokeMethod(mCompassService, "bindExtendedService");
    }

    /**
     * Method to test onCreate
     */
    @Test
    public void test_onCreate() {
        mCompassService = mock(CompassService.class);
        mCompassService.onCreate();
    }

    /**
     * Method to test onBind() method.
     */
    @Test
    public void test_onBind() {
        mCompassService = new CompassService();
        IBinder result = mCompassService.onBind(mIntent);
        Assert.assertNotNull( result);
    }

    /**
     * Method to test onDestroy() method.
     */
    @Test
    public void test_onDestroy(){
        mCompassService = new CompassService();
        PowerMockito.suppress(MemberMatcher.constructor(CompassManager.class));
        mCompassManager = mock(CompassManager.class);

        try {
            Field field = mCompassService.getClass().getDeclaredField("mCompassManager");
            field.setAccessible(true);
            field.set(mCompassService, mCompassManager);
            Field field1 = mCompassService.getClass().getDeclaredField("mLogUtility");
            field1.setAccessible(true);
            field1.set(mCompassService, mLogUtility);

        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        mCompassService.onDestroy();
        verify(mCompassManager, times(1)).unRegisterLocationListener();
        verify(mCompassManager, times(1)).unBindIpcService();

        verify(mLogUtility, times(1)).terminate();

    }

    /**
     * Method to test onConfigurationChanged() method.
     */
    @Test
    public void test_onConfigurationChanged() {
        PowerMockito.suppress(PowerMockito.constructor(CompassManager.class));
        mCompassManager = mock(CompassManager.class);
        mCompassService = new CompassService();

        try {
            Field field = mCompassService.getClass().getDeclaredField("mCompassManager");
            field.setAccessible(true);
            field.set(mCompassService, mCompassManager);
            Locale locale = mock(Locale.class);
            Field currentLocale = mCompassService.getClass().getDeclaredField("mCurrentLocale");
            currentLocale.setAccessible(true);
            currentLocale.set(mCompassService, locale);
            Field logUtility = mCompassService.getClass().getDeclaredField("mLogUtility");
            logUtility.setAccessible(true);
            logUtility.set(mCompassService, mLogUtility);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }

        Configuration configuration = mock(Configuration.class);
        LocaleList list = mock(LocaleList.class);
        Locale locale = mock(Locale.class);
        when(configuration.getLocales()).thenReturn(list);
        when(configuration.getLocales().get(anyInt())).thenReturn(locale);
        mCompassService.onConfigurationChanged(configuration);
        verify(mCompassManager, times(1)).resetDirections();
    }

    /**
     * Method to test onServiceConnected method.
     * @throws Exception
     */
    @Test
    public void testonServiceConnected() throws Exception{
        mCompassService = new CompassService();
        Field mServiceConnection= mCompassService.getClass().getDeclaredField("mSyncConnection");
        mServiceConnection.setAccessible(true);
        try {
            Field field1 = mCompassService.getClass().getDeclaredField("mLogUtility");
            field1.setAccessible(true);
            field1.set(mCompassService, mLogUtility);

        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        PowerMockito.suppress(PowerMockito.method(ExtSrvManager.class, "setBinder"));
        PowerMockito.mockStatic(ExtSrvManager.class);
        mExtSrvManager = mock(ExtSrvManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        try {
            Field field1 = mCompassService.getClass().getDeclaredField("mVehiclePwrManager");
            field1.setAccessible(true);
            field1.set(mCompassService, mVehiclePwrManager);
            Field field = mCompassService.getClass().getDeclaredField("mVehicleCfgManager");
            field.setAccessible(true);
            field.set(mCompassService, mVehicleCfgManager);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        PowerMockito.suppress(PowerMockito.constructor(CompassManager.class));
        mCompassManager = mock(CompassManager.class);
        try {
            Field field1 = mCompassService.getClass().getDeclaredField("mCompassManager");
            field1.setAccessible(true);
            field1.set(mCompassService, mCompassManager);
            Field field2 = mCompassService.getClass().getDeclaredField("mCompassCpuComManager");
            field2.setAccessible(true);
            field2.set(mCompassService, mCompassCpuComManager);
            Field field3 = mCompassService.getClass().getDeclaredField("mFeatureSetServiceManager");
            field3.setAccessible(true);
            field3.set(mCompassService, mFeatureSetServiceManager);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        Object obj=  mServiceConnection.get(mCompassService);
        Method onServiceConnected = obj.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        IBinder iBinder= Mockito.mock(IBinder.class);
        onServiceConnected.setAccessible(true);
        onServiceConnected.invoke(obj,null, iBinder);
    }

    /**
     * Method to test onServiceDisconnected method.
     * @throws Exception
     */
    @Test
    public void testonServiceDisconnected() throws Exception{
        mCompassService = new CompassService();
        Field mServiceConnection= mCompassService.getClass().getDeclaredField("mSyncConnection");
        mServiceConnection.setAccessible(true);
        try {
            Field field1 = mCompassService.getClass().getDeclaredField("mLogUtility");
            field1.setAccessible(true);
            field1.set(mCompassService, mLogUtility);

        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        Object obj=  mServiceConnection.get(mCompassService);
        Method onServiceConnected = obj.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        onServiceConnected.setAccessible(true);
        ComponentName com = mock(ComponentName.class);
        onServiceConnected.invoke(obj, com);
    }

    /**
     * Method to verify subscribe method
     * @throws Exception
     */
    @Test
    public void testSubscribe() throws Exception {
        mCompassService = new CompassService();
        Field mCallbackBinder = mCompassService.getClass().getDeclaredField("mCallbackBinder");
        mCallbackBinder.setAccessible(true);
        PowerMockito.suppress(PowerMockito.constructor(CompassManager.class));
        mCompassManager = mock(CompassManager.class);
        try {
            Field field1 = mCompassService.getClass().getDeclaredField("mCompassManager");
            field1.setAccessible(true);
            field1.set(mCompassService, mCompassManager);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        Object obj = mCallbackBinder.get(mCompassService);
        Method subscribe = obj.getClass().getDeclaredMethod("subscribe", ICompassServiceListener.class);
        subscribe.setAccessible(true);
        ICompassServiceListener comServiceListener = mock(ICompassServiceListener.class);
        subscribe.invoke(obj, comServiceListener);
    }

    /**
     * Method to verify unSubscribe method
     * @throws Exception
     */
    @Test
    public void testUnsubscribe() throws Exception {
        mCompassService = new CompassService();
        Field mCallbackBinder = mCompassService.getClass().getDeclaredField("mCallbackBinder");
        mCallbackBinder.setAccessible(true);
        PowerMockito.suppress(PowerMockito.constructor(CompassManager.class));
        mCompassManager = mock(CompassManager.class);
        try {
            Field field1 = mCompassService.getClass().getDeclaredField("mCompassManager");
            field1.setAccessible(true);
            field1.set(mCompassService, mCompassManager);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        Object obj = mCallbackBinder.get(mCompassService);
        Method subscribe = obj.getClass().getDeclaredMethod("unsubscribe", ICompassServiceListener.class);
        subscribe.setAccessible(true);
        ICompassServiceListener comServiceListener = mock(ICompassServiceListener.class);
        subscribe.invoke(obj, comServiceListener);
    }

    /**
     * Method to verify getCompassDetails method
     * @throws Exception
     */
    @Test
    public void test_getCompassDetails() throws Exception {
        mCompassService = new CompassService();
        Field mCallbackBinder = mCompassService.getClass().getDeclaredField("mCallbackBinder");
        mCallbackBinder.setAccessible(true);
        PowerMockito.suppress(PowerMockito.constructor(CompassManager.class));
        mCompassManager = mock(CompassManager.class);
        try {
            Field field1 = mCompassService.getClass().getDeclaredField("mCompassManager");
            field1.setAccessible(true);
            field1.set(mCompassService, mCompassManager);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        Object obj = mCallbackBinder.get(mCompassService);
        Method subscribe = obj.getClass().getDeclaredMethod("getCompassDetails");
        subscribe.setAccessible(true);
        subscribe.invoke(obj);
    }

    /**
     * Method to verify FwRebootBroadcastReceiver method
     * @throws Exception
     */
    @Test
    public void test_FwRebootBroadcastReceiver() throws Exception {
        mCompassService = new CompassService();
        Field mCallbackBinder = mCompassService.getClass().getDeclaredField("mFwRebootBroadcastReceiver");
        mCallbackBinder.setAccessible(true);
        try {
            Field field1 = mCompassService.getClass().getDeclaredField("mLogUtility");
            field1.setAccessible(true);
            field1.set(mCompassService, mLogUtility);

        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        Object obj = mCallbackBinder.get(mCompassService);
        Method subscribe = obj.getClass().getDeclaredMethod("onReceive", Context.class, Intent.class);
        subscribe.setAccessible(true);
        subscribe.invoke(obj, mContext, mIntent);
    }

    /**
     * Method to verify EsmBroadcastReceiver method
     * @throws Exception
     */
    @Test
    public void test_EsmBroadcastReceiver() throws Exception {
        mCompassService = new CompassService();
        Field mCallbackBinder = mCompassService.getClass().getDeclaredField("mEsmBroadcastReceiver");
        mCallbackBinder.setAccessible(true);
        try {
            Field field1 = mCompassService.getClass().getDeclaredField("mLogUtility");
            field1.setAccessible(true);
            field1.set(mCompassService, mLogUtility);

        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        Object obj = mCallbackBinder.get(mCompassService);
        Method subscribe = obj.getClass().getDeclaredMethod("onReceive", Context.class, Intent.class);
        subscribe.setAccessible(true);
        subscribe.invoke(obj, mContext, mIntent);
    }


}