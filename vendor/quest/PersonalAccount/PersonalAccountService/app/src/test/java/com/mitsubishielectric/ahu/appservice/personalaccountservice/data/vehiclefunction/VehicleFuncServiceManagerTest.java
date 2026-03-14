/**
 * @file VehicleSettingsManagerTest.java
 * @brief This file contains the Junit test cases for VehicleSettingsManager class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Shimly Ramesh
 */
package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.vehiclefunction;

import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceInterface;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ONE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ONESEVEN;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Class contains the JUnit test cases for VehicleFuncServiceManager class.
 * All the test cases for methods in the VehicleFuncServiceManager is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({VehicleFuncServiceManager.class, ISystemSettingServiceInterface.class,
        ISystemSettingServiceListener.class, ISystemSettingServiceListener.Stub.class, LogUtility.class})
public class VehicleFuncServiceManagerTest {

    /**
     * Instance of ISystemSettingServiceInterface.
     */
    @Mock
    ISystemSettingServiceInterface mSystemSettingServiceInterface;

    /**
     * Instance of ISystemSettingServiceListener.
     */
    @Mock
    ISystemSettingServiceListener systemSettingServiceListener;

    /**
     * Instance of Context.
     */
    @Mock
    Context mContext;

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of VehicleFuncServiceManager.
     */
    VehicleFuncServiceManager mVehicleFuncServiceManager;

    /**
     * @brief method to set field
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mVehicleFuncServiceManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mVehicleFuncServiceManager, value);
    }

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(VehicleFuncServiceManager.class));
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ISystemSettingServiceInterface.class);
        mVehicleFuncServiceManager = VehicleFuncServiceManager.getInstance();
        setPrivateField("mLogUtility", mLogUtility);
        setPrivateField("mSystemSettingServiceInterface", mSystemSettingServiceInterface);
        setPrivateField("mSystemSettingServiceListener", systemSettingServiceListener);
    }


    /**
     * @brief Test case for getInstance method
     */
    @Test
    public void testGetInstance() throws Exception {
        mVehicleFuncServiceManager = VehicleFuncServiceManager.getInstance();
        Assert.assertNotNull(null, mVehicleFuncServiceManager);
    }

    /**
     * @brief Test case for init methodnull null
     */
    @Test
    public void testInit_null() throws Exception {
        setPrivateField("mSystemSettingServiceInterface", null);
        mVehicleFuncServiceManager.init(mContext);
    }


    /**
     * @brief Test case for init method
     */
    @Test
    public void testInit() throws Exception {
        setPrivateField("mSystemSettingServiceInterface", mSystemSettingServiceInterface);
        mVehicleFuncServiceManager.init(mContext);
    }

    /**
     * @brief Test case for bind method
     */
    @Test
    public void test_bind() throws Exception {
        Method mBind = mVehicleFuncServiceManager.getClass().getDeclaredMethod("bindService", Context.class);
        mBind.setAccessible(true);
        mBind.invoke(mVehicleFuncServiceManager, mContext);
    }

    /**
     * @brief Test case for onServiceConnected method
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        Field mServiceConnection = mVehicleFuncServiceManager.getClass().getDeclaredField("mServiceConnection");
        mServiceConnection.setAccessible(true);
        Object obj = mServiceConnection.get(mVehicleFuncServiceManager);
        Method onServiceConnected = obj.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        IBinder iBinder = mock(IBinder.class);
        onServiceConnected.setAccessible(true);
        ComponentName componentName = mock(ComponentName.class);
        onServiceConnected.invoke(obj, componentName, iBinder);
    }

    /**
     * @brief Test case for onServiceDisConnected method
     */
    @Test
    public void test_onServiceDisConnected() throws Exception {
        Field mServiceConnection = mVehicleFuncServiceManager.getClass().getDeclaredField("mServiceConnection");
        mServiceConnection.setAccessible(true);
        Object obj = mServiceConnection.get(mVehicleFuncServiceManager);
        Method onServiceConnected = obj.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        IBinder iBinder = mock(IBinder.class);
        onServiceConnected.setAccessible(true);
        ComponentName componentName = mock(ComponentName.class);
        onServiceConnected.invoke(obj, componentName);
    }

    /**
     * @brief Test case for registerListener
     */
    @Test
    public void test_registerListener() throws Exception {
        doThrow(RemoteException.class).when(mSystemSettingServiceInterface).
                subscribeSystemSettingsListener(SysInterfaceConstant.Kind.TOUCH_SCREEN_BEEP,
                        systemSettingServiceListener);
        Method registerListener = mVehicleFuncServiceManager.getClass().getDeclaredMethod("registerListener");
        registerListener.setAccessible(true);
        registerListener.invoke(mVehicleFuncServiceManager);
    }

    /**
     * @brief Test case for unSubscribeSettingsListeners method
     */
    @Test
    public void test_unregisterListener() throws Exception {
        doThrow(RemoteException.class).when(mSystemSettingServiceInterface).
                unsubscribeSystemSettingsListener(SysInterfaceConstant.Kind.TOUCH_SCREEN_BEEP,
                        systemSettingServiceListener);
        Method registerListener = mVehicleFuncServiceManager.getClass().getDeclaredMethod("unregisterListener");
        registerListener.setAccessible(true);
        registerListener.invoke(mVehicleFuncServiceManager);
    }

    /**
     * @brief Test case for notifyStatus
     */
    @Test
    public void test_notifyStatus() throws Exception {
        Field privateField = mVehicleFuncServiceManager.getClass().getDeclaredField("mSystemSettingServiceListener");
        privateField.setAccessible(true);
        Object object = privateField.get(mVehicleFuncServiceManager);

        Method method = object.getClass().getDeclaredMethod("notifyStatus", int.class, int.class);
        method.setAccessible(true);
        method.invoke(object, DATA_VALUE_ONESEVEN, DATA_VALUE_ONE);
    }

    /**
     * @brief Test case for getGeoLocation
     */
    @Test
    public void test_getGeoLocation() throws Exception {
        doThrow(RemoteException.class).when(mSystemSettingServiceInterface).
                getStatus(SysInterfaceConstant.Kind.GEOLOCATION);
        mVehicleFuncServiceManager.getGeoLocation();
    }
}
