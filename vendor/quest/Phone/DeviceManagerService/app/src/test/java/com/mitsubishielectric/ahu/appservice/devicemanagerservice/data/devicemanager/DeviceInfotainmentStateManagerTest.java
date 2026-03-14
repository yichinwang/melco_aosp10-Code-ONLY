/**
 * @file        DeviceInfotainmentStateManagerTest.java
 * @brief       This file is for JUNIT testcases of DeviceInfotainmentStateManager
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sumesh S S
 */
package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.ConnectionPolicyManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.LastModeTimer;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EACallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IACallStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest({DeviceInfotainmentStateManager.class,
        IInfotainmentStateManagerService.Stub.class, IACallStatusListener.Stub.class})
/**
 * @brief This class is for JUNIT testcases of DeviceInfotainmentStateManager
 */
public class DeviceInfotainmentStateManagerTest {

    @Rule
    public PowerMockRule powerMockRule = new PowerMockRule();

    /**
     * Instance of DeviceInfotainmentStateManager
     */
    @Mock
    DeviceInfotainmentStateManager sInstance;

    /**
     * Instance of LogUtility
     */
    @Mock
    LogUtility sLoggerInstance;

    /**
     * Instance of ConnectionPolicyManager
     */
    @Mock
    ConnectionPolicyManager mConnectionPolicyManager;

    /**
     * Instance of Context
     */
    Context mContext;

    /**
     * Instance of IInfotainmentStateManagerService
     */
    @Mock
    IInfotainmentStateManagerService mInfotainmentStateManagerService;

    /**
     * Instance of DeviceInfotainmentStateManager
     */

    DeviceInfotainmentStateManager mDeviceInfotainmentStateManager;

    LastModeTimer mLastModeTimer;


    /**
     * @brief This method will run to
     *         initialise the member variables berfore running test
     */
    @Before
    public void setUp() throws Exception{
        Field privateFiled = DeviceInfotainmentStateManager.class.getDeclaredField("mSystemStateListener");
        privateFiled.setAccessible(true);
        Class<?> SystemStateListener = privateFiled.getType();
        MockitoAnnotations.initMocks(this);
        Field field = DeviceInfotainmentStateManager.class.getDeclaredField("sLoggerInstance");
        field.setAccessible(true);
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(field, field.getModifiers() & ~Modifier.FINAL);
        field.set(null, sLoggerInstance);
        mLastModeTimer = mock(LastModeTimer.class);
        mDeviceInfotainmentStateManager = new DeviceInfotainmentStateManager(mContext,mConnectionPolicyManager);
        setPrivateField("mLastModeTimer",mLastModeTimer);
    }

    /**
     * @brief Method to set value to private fields in {@link DeviceInfotainmentStateManager}
     * @param fieldName: Name of the field
     * @param value: Value for the field
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mDeviceInfotainmentStateManager.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mDeviceInfotainmentStateManager, value);
    }

    /**
     * @brief Method to test IsSystemSleepOrStandby()
     */
    @Test
    public void test_IsSystemSleepOrStandby() throws Exception {
        boolean result = mDeviceInfotainmentStateManager.isSystemSleepOrStandby();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to test bindInfotainmentService()
     */
    @Test
    public void test_bindInfotainmentService() throws Exception {
        Method method = mDeviceInfotainmentStateManager.getClass().getDeclaredMethod
                ("bindInfotainmentService");
        method.setAccessible(true);
        method.invoke(mDeviceInfotainmentStateManager);
    }

    /**
     * @brief Method to test IsSystemSleepOrStandby()
     */
    @Test
    public void test_bindInfotainmentServiceContextNotNull() throws Exception {
        Method method = mDeviceInfotainmentStateManager.getClass().getDeclaredMethod
                ("bindInfotainmentService");
        method.setAccessible(true);
        Context context = mock(Context.class);
        setPrivateField("mContext", context);
        method.invoke(mDeviceInfotainmentStateManager);
    }

    /**
     * @brief   inner class creation for DeviceInfotainmentStateManager
     */

    private Object innerClassCreation() throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.DeviceInfotainmentStateManager$DeviceInfotainmentServiceConnection");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(mDeviceInfotainmentStateManager.getClass());
        constructor.setAccessible(true);
        Object obj = constructor.newInstance(mDeviceInfotainmentStateManager);
        return obj;
    }

    /**
     * @brief Test case  for onServiceConnected method  in a inner class  DeviceInfotainmentServiceConnection .
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        Object obj = innerClassCreation();
        Method privateMethod = null;
        privateMethod = obj.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj, null,null);

        IBinder binder=mock(IBinder.class);
        IInfotainmentStateManagerService.Stub stub=mock(IInfotainmentStateManagerService.Stub.class);
        PowerMockito.mockStatic(IInfotainmentStateManagerService.Stub.class);
        when(IInfotainmentStateManagerService.Stub.asInterface(binder)).thenReturn(stub);
        privateMethod.invoke(obj, null,binder);
        privateMethod.invoke(obj, null,binder);
    }

    /**
     * @brief Test case  for onServiceDisonnected method  in a inner class  DeviceInfotainmentServiceConnection .
     */
    @Test
    public void test_onServiceDisconnected() throws Exception {
        Object obj = innerClassCreation();
        Method privateMethod = null;
        privateMethod = obj.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        privateMethod.setAccessible(true);
        ComponentName componentName=mock(ComponentName.class);
        privateMethod.invoke(obj, componentName);
    }

    /**
     * @brief Method to test getECallStatus()
     */
    @Test
    public void test_getECallStatus() throws NoSuchFieldException, IllegalAccessException {
        mInfotainmentStateManagerService = mock(IInfotainmentStateManagerService.class);
        setPrivateField("mInfotainmentStateManagerService", mInfotainmentStateManagerService);
        mDeviceInfotainmentStateManager.getECallStatus();
    }

    /**
     * @brief Method to test getECallStatus() with manager null
     */
    @Test
    public void test_getECallStatusWithManagerNull() throws NoSuchFieldException, IllegalAccessException {
        mInfotainmentStateManagerService = mock(IInfotainmentStateManagerService.class);
        setPrivateField("mInfotainmentStateManagerService", null);
        mDeviceInfotainmentStateManager.getECallStatus();
    }

    /**
     * @brief Method to test unSubscribeToSystemStateListener()
     */
    @Test
    public void test_unSubscribeToSystemStateListener() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        ISystemStateListener iSystemStateListener = Mockito.mock(ISystemStateListener.class);
        mInfotainmentStateManagerService = mock(IInfotainmentStateManagerService.class);
        setPrivateField("mInfotainmentStateManagerService", mInfotainmentStateManagerService);
        Method privateMethod = null;
        privateMethod = mDeviceInfotainmentStateManager.getClass()
                .getDeclaredMethod("unSubscribeToSystemStateListener",
                ISystemStateListener.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mDeviceInfotainmentStateManager, iSystemStateListener);
    }

    /**
     * @brief Method to test unSubscribeToSystemStateListener() null check
     */
    @Test
    public void test_unSubscribeToSystemStateListenerNullCheck() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        ISystemStateListener iSystemStateListener = Mockito.mock(ISystemStateListener.class);
        mInfotainmentStateManagerService = mock(IInfotainmentStateManagerService.class);
        setPrivateField("mInfotainmentStateManagerService", null);
        Method privateMethod = null;
        privateMethod = mDeviceInfotainmentStateManager.getClass()
                .getDeclaredMethod("unSubscribeToSystemStateListener",
                ISystemStateListener.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mDeviceInfotainmentStateManager, iSystemStateListener);
    }


    /**
     * @brief Method to test subscribeToSystemStateListener()
     */
    @Test
    public void test_subscribeToSystemStateListener() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        ISystemStateListener iSystemStateListener = Mockito.mock(ISystemStateListener.class);
        Method privateMethod = null;
        mInfotainmentStateManagerService = mock(IInfotainmentStateManagerService.class);
        setPrivateField("mInfotainmentStateManagerService", mInfotainmentStateManagerService);
        privateMethod = mDeviceInfotainmentStateManager.getClass()
                .getDeclaredMethod("subscribeToSystemStateListener",
                        ISystemStateListener.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mDeviceInfotainmentStateManager, iSystemStateListener);
    }

    /**
     * @brief Method to test subscribeToSystemStateListener() with state manager null
     */
    @Test
    public void test_subscribeToSystemStateListenerStateManagerNull() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        ISystemStateListener iSystemStateListener = Mockito.mock(ISystemStateListener.class);
        Method privateMethod = null;
        mInfotainmentStateManagerService = mock(IInfotainmentStateManagerService.class);
        setPrivateField("mInfotainmentStateManagerService", null);
        privateMethod = mDeviceInfotainmentStateManager.getClass()
                .getDeclaredMethod("subscribeToSystemStateListener",
                        ISystemStateListener.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mDeviceInfotainmentStateManager, iSystemStateListener);
    }

    /**
     * @brief Test case to check run() method in SystemFullStateTimerRunnable inner class
     */
    @Test
    public void test_systemFullStateTimerRunnable() throws Exception {
        Object systemFullStateTimerRunnable = innerClassCreation_systemFullStateTimerRunnable();
        Method mMethod = systemFullStateTimerRunnable.getClass().getDeclaredMethod("run");
        mMethod.setAccessible(true);
        mMethod.invoke(systemFullStateTimerRunnable);
    }

    /**
     * @brief   inner class creation for SystemFullStateTimerRunnable
     */
    private Object innerClassCreation_systemFullStateTimerRunnable() throws Exception {

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.DeviceInfotainmentStateManager$SystemFullStateTimerRunnable");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(DeviceInfotainmentStateManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mDeviceInfotainmentStateManager);
    }

    /**
     * @brief Test case to check onACallStatusChanged() method in ACallStatusListener inner class
     */
    @Test
    public void test_aCallStatusListenere() throws Exception {
        suppress(constructor(IACallStatusListener.Stub.class));
        Object runnable = innerClassCreation_aCallStatusListener();
        Method mMethod = runnable.getClass().getDeclaredMethod("onACallStatusChanged", EACallStatus.class);
        mMethod.setAccessible(true);
        mMethod.invoke(runnable, EACallStatus.OFF);
    }

    /**
     * @brief inner class creation for ACallStatusListener
     */
    private Object innerClassCreation_aCallStatusListener() throws Exception {

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.DeviceInfotainmentStateManager$ACallStatusListener");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(DeviceInfotainmentStateManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mDeviceInfotainmentStateManager);
    }

    /**
     * @brief Test case to check onECallStatusChanged() method in ECallStatusListener inner class
     */
    @Test
    public void test_eCallStatusListener() throws Exception {
        suppress(constructor(IACallStatusListener.Stub.class));
        Object runnable = innerClassCreation_eCallStatusListener();
        Method mMethod = runnable.getClass().getDeclaredMethod("onECallStatusChanged", EECallStatus.class);
        mMethod.setAccessible(true);
        mMethod.invoke(runnable, EECallStatus.LEGISLATIVE_ON);
    }

    /**
     * @brief inner class creation for ECallStatusListener
     */
    private Object innerClassCreation_eCallStatusListener() throws Exception {

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.DeviceInfotainmentStateManager$ECallStatusListener");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(DeviceInfotainmentStateManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mDeviceInfotainmentStateManager);
    }

    /**
     * @brief Test case to check onECallStatusChanged() method in SystemStateListener inner class
     */
    @Test
    public void test_systemStateListener() throws Exception {
        suppress(constructor(ISystemStateListener.Stub.class));
        Object runnable = innerClassCreation_systemStateListener();
        Method mMethod = runnable.getClass().getDeclaredMethod("onSystemStateChange", ESystemState.class);
        mMethod.setAccessible(true);
        ESystemState eSystemState = ESystemState.UNKNOWN;
        mMethod.invoke(runnable, eSystemState);
    }

    /**
     * @brief Test case to check onECallStatusChanged() method in SystemStateListener inner class
     */
    @Test
    public void test_systemStateListener_sleep() throws Exception {
        suppress(constructor(ISystemStateListener.Stub.class));
        Object runnable = innerClassCreation_systemStateListener();
        Method mMethod = runnable.getClass().getDeclaredMethod("onSystemStateChange", ESystemState.class);
        mMethod.setAccessible(true);
        setPrivateField("mConnectionPolicyManager", mock(ConnectionPolicyManager.class));
        ESystemState eSystemState = ESystemState.SLEEP;
        mMethod.invoke(runnable, eSystemState);
    }

    /**
     * @brief Test case to check onECallStatusChanged() method in SystemStateListener inner class
     */
    @Test
    public void test_systemStateListener_startLastMode() throws Exception {
        suppress(constructor(ISystemStateListener.Stub.class));
        Object runnable = innerClassCreation_systemStateListener();
        Method mMethod = runnable.getClass().getDeclaredMethod("onSystemStateChange", ESystemState.class);
        mMethod.setAccessible(true);
        ESystemState eSystemState = ESystemState.FULL;
        setPrivateField("mConnectionPolicyManager",mock(ConnectionPolicyManager.class));
        when(mLastModeTimer.isIsLastModeAlreadyTriggered()).thenReturn(false);
        mMethod.invoke(runnable, eSystemState);
    }

    /**
     * @brief Test case to check onECallStatusChanged() method in SystemStateListener inner class
     */
    @Test
    public void test_systemStateListener_deviceCapReceived() throws Exception {
        suppress(constructor(ISystemStateListener.Stub.class));
        Object runnable = innerClassCreation_systemStateListener();
        Method mMethod = runnable.getClass().getDeclaredMethod("onSystemStateChange", ESystemState.class);
        mMethod.setAccessible(true);
        ESystemState eSystemState = ESystemState.FULL;
        setPrivateField("mConnectionPolicyManager", mock(ConnectionPolicyManager.class));
        when(mLastModeTimer.isIsLastModeAlreadyTriggered()).thenReturn(false);
        when(mLastModeTimer.isIsLastModeDeviceCapReceived()).thenReturn(true);
        mMethod.invoke(runnable, eSystemState);
    }

    /**
     * @brief inner class creation for SystemStateListener
     */
    private Object innerClassCreation_systemStateListener() throws Exception {

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.DeviceInfotainmentStateManager$SystemStateListener");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(DeviceInfotainmentStateManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mDeviceInfotainmentStateManager);
    }
}