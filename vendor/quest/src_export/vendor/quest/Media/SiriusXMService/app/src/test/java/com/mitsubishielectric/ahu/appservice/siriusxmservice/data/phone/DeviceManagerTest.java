/*
 * @file      DeviceManagerTest.java
 * @brief     SiriusXM testing class file for DeviceManagerTest.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandra
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.phone;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Binder;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.diagnostics.SiriusxmFactoryResetManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmNotifications;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.TestUtils;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief SiriusXM testing class file for DeviceManager.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({SiriusxmFactoryResetManager.class, Intent.class,
        IDeviceManagerService.class,ComponentName.class})
public class DeviceManagerTest {

    /**
     * Member variable to keep class context.
     */
    @Mock
    Context mContext;

    /**
     * Member variable for keeping the instance of ServiceConnection
     */
    @Mock
    private ComponentName mComponentName;

    /**
     * Member variable for keeping the instance of IBinder
     */
    @Mock
    private IBinder mIBinder;

    /**
     * Member variable for keeping the instance of ServiceConnection
     */
    @Mock
    private ServiceConnection mImsConnection;

    /**
     * Member variable to keep instance of SiriusxmServiceManager class.
     */
    @Mock
    SiriusxmServiceManager mSiriusxmServiceManager;

    /**
     * Member variable to keep instance of SiriusxmNotifications.
     */
    @Mock
    SiriusxmNotifications mSourceNotifications;

    /**
     * Member variable to keep instance of IDeviceManagerService.
     */
    @Mock
    IDeviceManagerService mDeviceManagerService;

    @Mock
    IBinder service;

    /**
     * Member variable to keep instance of DeviceManager.DeviceManagerCallback.
     */
    @Mock
    DeviceManager.DeviceManagerCallback mDeviceManagerCallback;

    /**
     * Member variable to keep instance of SiriusxmNotifications.
     */
    @Mock
    SiriusxmNotifications mSiriusxmNotifications;

    /**
     * Member variable to keep instance of DeviceManager.
     */
    DeviceManager deviceManager;

    /**
     * @brief Method which initializes mocks.
     * @throws Exception Throws exception.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(SiriusxmFactoryResetManager.class);
        PowerMockito.mockStatic(IDeviceManagerService.class);
        Class clazz = Whitebox.getInnerClassType(DeviceManager.class, "DeviceManagerConnection");
        Constructor constructor = Whitebox.getConstructor(clazz, DeviceManager.class);
        SiriusxmFactoryResetManager siriusxmFactoryResetManager = mock
                (SiriusxmFactoryResetManager.class);
        when(SiriusxmFactoryResetManager.getInstance()).thenReturn(siriusxmFactoryResetManager);
        deviceManager = new DeviceManager(mContext, mSiriusxmNotifications);
        TestUtils.setFieldValue("mDeviceManagerService", deviceManager, mDeviceManagerService);
    }

    /**
     * Method to test Service Connected in Devicemanager
     * @throws RemoteException : Throws exception.
     */
    @Test
    public void test_serviceConnected() throws RemoteException {
        mImsConnection.onServiceConnected(mComponentName, mIBinder);
    }

    /**
     * @brief Method which binds service.
     */
    @Test
    public void testBindService() throws Exception{
        deviceManager.bindService();
    }

    /**
     * @brief Method to check for active phone response.
     * @throws Exception Throws exception.
     */
    @Test
    public void testGetActivePhone() throws Exception {
        deviceManager.getActivePhone();
        Assert.assertEquals("", deviceManager.getActivePhone());
    }

    /**
     * @brief Method to get connected device list.
     * @throws Exception Throws exception.
     */
    @Test
    public void testGetConnectedDeviceList() throws Exception {
        deviceManager.getConnectedDeviceList(1);
    }

    /**
     * @brief Private method to create Object for  InnerClass of Device Manager.
     * @param innerClassName : Inner class name.
     * @return : Object of inner class.
     * @throws Exception : Exception thrown.
     */
    private Object createInnerClassobject(String innerClassName) throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.siriusxmservice.data.phone" +
                ".DeviceManager$" + innerClassName);
        Constructor<?> constructor = innerClass.getDeclaredConstructor(DeviceManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(deviceManager);
    }

    /**
     * @brief Testcase for test notifyProfileStatusChanged method.
     * @throws Exception : Exception thrown.
     */
    @Test
    public void notifyProfileStatusChanged() throws Exception {
        TestUtils.setFieldValue("mDeviceManagerService", deviceManager, mDeviceManagerService);
        Object saveCallLogDataTask=createInnerClassobject("DeviceManagerCallback");
        Method privateMethod = null;
        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("notifyProfileStatusChanged"
                , String.class, int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(saveCallLogDataTask,"ds",3,1);
        TestUtils.setFieldValue("mDeviceManagerService", deviceManager, null);
        privateMethod.invoke(saveCallLogDataTask,"ds",3,1);
    }

    /**
     * @brief Testcase for test notifyProfileStatusChangedProfile_hfp method.
     * @throws Exception : Exception thrown.
     */
    @Test
    public void notifyProfileStatusChangedProfile_hfp() throws Exception {
        TestUtils.setFieldValue("mDeviceManagerService", deviceManager, mDeviceManagerService);
        Object saveCallLogDataTask=createInnerClassobject("DeviceManagerCallback");
        Method privateMethod = null;
        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("notifyProfileStatusChanged"
                , String.class, int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(saveCallLogDataTask,"ds",DeviceConstants.PROFILE_HFP,DeviceConstants.ConnectionState.CONNECTED);
    }

    /**
     * @brief Testcase for test notifyProfileStatusChangedDISCONNECTED method.
     * @throws Exception : Exception thrown.
     */
    @Test
    public void notifyProfileStatusChangedDisconnected() throws Exception {
        TestUtils.setFieldValue("mDeviceManagerService", deviceManager, mDeviceManagerService);
        Object saveCallLogDataTask=createInnerClassobject("DeviceManagerCallback");
        Method privateMethod = null;
        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("notifyProfileStatusChanged"
                , String.class, int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(saveCallLogDataTask,"ds",DeviceConstants.PROFILE_HFP,DeviceConstants.ConnectionState.DISCONNECTED);
    }

    /**
     * @brief Testcase for test onServiceConnected method.
     * @throws Exception : Exception thrown.
     */
    @Test
    public void onServiceConnected_try() throws Exception {
        TestUtils.setFieldValue("mDeviceManagerService", deviceManager, mDeviceManagerService);
        TestUtils.setFieldValue("mDeviceManagerCallback", deviceManager, mDeviceManagerCallback);
        IDeviceManagerService iDeviceManagerService = mock(IDeviceManagerService.class);
        ComponentName name = mock(ComponentName.class);
        IBinder service = new Binder();
        Object onServiceConnected=createInnerClassobject("DeviceManagerConnection");
        Method privateMethod = null;
        privateMethod = onServiceConnected.getClass().getDeclaredMethod("onServiceConnected"
                ,ComponentName.class,IBinder.class);
        privateMethod.setAccessible(true);
        try {
            privateMethod.invoke(onServiceConnected,name, service);
        } catch (Exception e) {
            TraceLog.exceptionLog("RemoteException: ", e);
        }
    }

    /**
     * @brief Testcase for test onServiceConnected method.
     * @throws Exception : Exception thrown.
     */
    @Test
    public void onServiceConnected_catch() throws Exception {
        TestUtils.setFieldValue("mDeviceManagerService", deviceManager, mDeviceManagerService);
        IBinder service = new Binder();
        ComponentName componentName = mock(ComponentName.class);
        Object onServiceConnected=createInnerClassobject("DeviceManagerConnection");
        Method privateMethod = null;
        privateMethod = onServiceConnected.getClass().getDeclaredMethod("onServiceConnected"
                ,ComponentName.class,IBinder.class);
        privateMethod.setAccessible(true);
        try {
            privateMethod.invoke(onServiceConnected,null, null);
        } catch (Exception e) {
            TraceLog.exceptionLog("RemoteException: ", e);
        }    }

    /**
     * @brief Testcase for test onServiceDisconnected method.
     * @throws Exception : Exception thrown.
     */
    @Test
    public void onServiceDisconnected_try() throws Exception {
        TestUtils.setFieldValue("mDeviceManagerService", deviceManager, mDeviceManagerService);
        IBinder service = new Binder();
        ComponentName componentName = new ComponentName("com.mitsubishielectric.ahu.appservice."
                + "devicemanagerservice", "com.mitsubishielectric.ahu.appservice."
                + "devicemanagerservice.DeviceManagerService");
        Object onServiceConnected=createInnerClassobject("DeviceManagerConnection");
        Method privateMethod = null;
        privateMethod = onServiceConnected.getClass().getDeclaredMethod("onServiceDisconnected"
                ,ComponentName.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(onServiceConnected,componentName);
    }
}