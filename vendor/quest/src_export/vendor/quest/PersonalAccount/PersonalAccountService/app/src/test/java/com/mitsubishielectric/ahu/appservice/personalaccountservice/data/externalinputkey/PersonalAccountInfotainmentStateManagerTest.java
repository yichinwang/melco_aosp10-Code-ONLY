/**
 * @file PersonalAccountInfotainmentStateManagerTest.java
 * @brief Class for communicating with the PersonalAccountInfotainmentStateManager.
 * Provides the external input keys events.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Sandeep CG
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.externalinputkey;

import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISStateChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import junit.framework.Assert;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(PowerMockRunner.class)
@PrepareForTest({PersonalAccountInfotainmentStateManager.class, IAvailabilityChangeListener.class, ISStateChangeListener.class
        , IInfotainmentStateManagerService.class, PersonalAccountInfotainmentStateManager.IPersonalAccountInfotainmentStateManagerListener.class,
        IExternalInputKeyServiceListener.class,/*IInfotainmentStateManagerService.Stub.class,*/
        IAvailabilityChangeListener.class, ExternalInputKeyEventListener.class,
        PersonalAccountManager.class, LogUtility.class})
public class PersonalAccountInfotainmentStateManagerTest {

    /**
     * instance of PersonalAccountInfotainmentStateManager
     */
    PersonalAccountInfotainmentStateManager mPersonalAccountInfotainmentStateManager;

    /**
     * instance of PersonalAccountInfotainmentStateManager
     */
    @Mock
    PersonalAccountInfotainmentStateManager.IPersonalAccountInfotainmentStateManagerListener mIPersonalAccountInfotainmentStateManagerListener;

    /**
     * instance of Context
     */
    @Mock
    Context mContext;

    /**
     * instance of IAvailabilityChangeListener
     */
    @Mock
    IAvailabilityChangeListener mIAvailabilityChangeListener;

    /**
     * instance of ISStateChangeListener
     */
    @Mock
    ISStateChangeListener mIsStateChangeListener;

    /**
     * instance of ISystemUiWindowsListener
     */
    @Mock
    ISystemUiWindowsListener mISystemUiWindowsListener;

    /**
     * instance of IInfotainmentStateManagerService
     */
    @Mock
    IInfotainmentStateManagerService mIInfotainmentStateManagerService;

    /**
     * Instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * @brief Method to set up the instances
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(IInfotainmentStateManagerService.Stub.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID)).thenReturn(mLogUtility);

    }

    /**
     * @brief Method to test getInstance
     */
    @Test
    public void test_instance() {
        mPersonalAccountInfotainmentStateManager = PersonalAccountInfotainmentStateManager.getInstance();
        Assert.assertNotNull(mPersonalAccountInfotainmentStateManager);
    }

    /**
     * @brief Method to test getInstance
     */
    @Test
    public void test_init() {
        mPersonalAccountInfotainmentStateManager = PersonalAccountInfotainmentStateManager.getInstance();
        mPersonalAccountInfotainmentStateManager.init(mContext, mIPersonalAccountInfotainmentStateManagerListener);
    }

    /**
     * @brief Method to test init
     */
    @Test
    public void test_init_null() {
        mPersonalAccountInfotainmentStateManager = PersonalAccountInfotainmentStateManager.getInstance();
        mPersonalAccountInfotainmentStateManager.init(null, mIPersonalAccountInfotainmentStateManagerListener);
    }


    /**
     * @brief Method to test subscribeAvailability
     */
    @Test
    public void test_subscribeAvailability() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        mPersonalAccountInfotainmentStateManager = PersonalAccountInfotainmentStateManager.getInstance();
        Field fieldContext = mPersonalAccountInfotainmentStateManager.getClass().getDeclaredField("mInfotainmentStateManagerService");
        fieldContext.setAccessible(true);
        fieldContext.set(mPersonalAccountInfotainmentStateManager, mIInfotainmentStateManagerService);
        doThrow(RemoteException.class).when(mIInfotainmentStateManagerService).subscribeAvailability(mIAvailabilityChangeListener);
        mPersonalAccountInfotainmentStateManager.subscribeAvailability(mIAvailabilityChangeListener);
        verify(mIInfotainmentStateManagerService, times(1))
                .subscribeAvailability(mIAvailabilityChangeListener);
    }

    /**
     * @brief Method to test subscribeAvailability null
     */
    @Test
    public void test_subscribeAvailability_null() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        mPersonalAccountInfotainmentStateManager = PersonalAccountInfotainmentStateManager.getInstance();
        Field fieldContext = mPersonalAccountInfotainmentStateManager.getClass().getDeclaredField("mInfotainmentStateManagerService");
        fieldContext.setAccessible(true);
        fieldContext.set(mPersonalAccountInfotainmentStateManager, mIInfotainmentStateManagerService);
        mPersonalAccountInfotainmentStateManager.subscribeAvailability(null);
    }


    /**
     * @brief Method to test subscribeStateChange
     */
    @Test
    public void test_subscribeStateChange() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        mPersonalAccountInfotainmentStateManager = PersonalAccountInfotainmentStateManager.getInstance();
        Field fieldContext = mPersonalAccountInfotainmentStateManager.getClass().getDeclaredField("mInfotainmentStateManagerService");
        fieldContext.setAccessible(true);
        fieldContext.set(mPersonalAccountInfotainmentStateManager, mIInfotainmentStateManagerService);
        doThrow(RemoteException.class).when(mIInfotainmentStateManagerService).subscribeSMState(mIsStateChangeListener);
        mPersonalAccountInfotainmentStateManager.subscribeStateChange(mIsStateChangeListener);
        verify(mIInfotainmentStateManagerService, times(1))
                .subscribeSMState(mIsStateChangeListener);
    }

    /**
     * @brief Method to test subscribeStateChange null
     */
    @Test
    public void test_subscribeStateChange_null() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        mPersonalAccountInfotainmentStateManager = PersonalAccountInfotainmentStateManager.getInstance();
        Field fieldContext = mPersonalAccountInfotainmentStateManager.getClass().getDeclaredField("mInfotainmentStateManagerService");
        fieldContext.setAccessible(true);
        fieldContext.set(mPersonalAccountInfotainmentStateManager, mIInfotainmentStateManagerService);
        mPersonalAccountInfotainmentStateManager.subscribeStateChange(null);
    }


    /**
     * @brief Method to test onServiceConnected
     */
    @Test
    public void test_serviceConnection() throws RemoteException, NoSuchFieldException, IllegalAccessException, InvocationTargetException, NoSuchMethodException {
        mPersonalAccountInfotainmentStateManager = PersonalAccountInfotainmentStateManager.getInstance();
        Field fieldContext = mPersonalAccountInfotainmentStateManager.getClass().getDeclaredField("mInfotainmentStateManagerService");
        fieldContext.setAccessible(true);
        fieldContext.set(mPersonalAccountInfotainmentStateManager, mIInfotainmentStateManagerService);
        Field mServiceConnection = mPersonalAccountInfotainmentStateManager.getClass().getDeclaredField("mIsmConnection");
        mServiceConnection.setAccessible(true);
        Object obj = mServiceConnection.get(mPersonalAccountInfotainmentStateManager);

        Method onServiceConnected = obj.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        IBinder iBinder = mock(IBinder.class);
        onServiceConnected.setAccessible(true);
        ComponentName componentName = mock(ComponentName.class);
        onServiceConnected.invoke(obj, componentName, iBinder);
    }


    /**
     * @brief Method to test onServiceDisconnected
     */
    @Test
    public void test_serviceDisConnection() throws RemoteException, NoSuchFieldException, IllegalAccessException, InvocationTargetException, NoSuchMethodException {
        mPersonalAccountInfotainmentStateManager = PersonalAccountInfotainmentStateManager.getInstance();
        Field fieldContext = mPersonalAccountInfotainmentStateManager.getClass().getDeclaredField("mInfotainmentStateManagerService");
        fieldContext.setAccessible(true);
        fieldContext.set(mPersonalAccountInfotainmentStateManager, mIInfotainmentStateManagerService);
        Field mServiceConnection = mPersonalAccountInfotainmentStateManager.getClass().getDeclaredField("mIsmConnection");
        mServiceConnection.setAccessible(true);
        Field fieldContext1 = mPersonalAccountInfotainmentStateManager.getClass().getDeclaredField("mInfotainmentStateManagerService");
        fieldContext1.setAccessible(true);
        fieldContext1.set(mPersonalAccountInfotainmentStateManager, mIInfotainmentStateManagerService);
        mPersonalAccountInfotainmentStateManager.subscribeAvailability(mIAvailabilityChangeListener);
        Object obj = mServiceConnection.get(mPersonalAccountInfotainmentStateManager);
        Method onServiceConnected = obj.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        onServiceConnected.setAccessible(true);
        ComponentName componentName = mock(ComponentName.class);
        onServiceConnected.invoke(obj, componentName);
    }

    /**
     * @brief Method to test onServiceDisconnected
     */
    @Test
    public void test_serviceDisConnections() throws RemoteException, NoSuchFieldException, IllegalAccessException, InvocationTargetException, NoSuchMethodException {
        mPersonalAccountInfotainmentStateManager = PersonalAccountInfotainmentStateManager.getInstance();
        Field fieldContext = mPersonalAccountInfotainmentStateManager.getClass().getDeclaredField("mInfotainmentStateManagerService");
        fieldContext.setAccessible(true);
        fieldContext.set(mPersonalAccountInfotainmentStateManager, mIInfotainmentStateManagerService);
        Field mServiceConnection = mPersonalAccountInfotainmentStateManager.getClass().getDeclaredField("mIsmConnection");
        mServiceConnection.setAccessible(true);
        Field fieldContext1 = mPersonalAccountInfotainmentStateManager.getClass().getDeclaredField("mInfotainmentStateManagerService");
        fieldContext1.setAccessible(true);
        fieldContext1.set(mPersonalAccountInfotainmentStateManager, mIInfotainmentStateManagerService);
        mPersonalAccountInfotainmentStateManager.subscribeAvailability(mIAvailabilityChangeListener);
        Object obj = mServiceConnection.get(mPersonalAccountInfotainmentStateManager);
        doThrow(RemoteException.class).when(mIInfotainmentStateManagerService).unsubscribeAvailability(mIAvailabilityChangeListener);
        Method onServiceConnected = obj.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        onServiceConnected.setAccessible(true);
        ComponentName componentName = mock(ComponentName.class);
        onServiceConnected.invoke(obj, componentName);
    }

    /**
     * @brief Method to test onServiceDisconnected
     */
    @Test
    public void test_serviceDisConnections_null() throws RemoteException, NoSuchFieldException, IllegalAccessException, InvocationTargetException, NoSuchMethodException {
        mPersonalAccountInfotainmentStateManager = PersonalAccountInfotainmentStateManager.getInstance();
        Field fieldContext = mPersonalAccountInfotainmentStateManager.getClass().getDeclaredField("mInfotainmentStateManagerService");
        fieldContext.setAccessible(true);
        fieldContext.set(mPersonalAccountInfotainmentStateManager, mIInfotainmentStateManagerService);
        Field mServiceConnection = mPersonalAccountInfotainmentStateManager.getClass().getDeclaredField("mIsmConnection");
        mServiceConnection.setAccessible(true);
        Field fieldContext1 = mPersonalAccountInfotainmentStateManager.getClass().getDeclaredField("mInfotainmentStateManagerService");
        fieldContext1.setAccessible(true);
        fieldContext1.set(mPersonalAccountInfotainmentStateManager, mIInfotainmentStateManagerService);
        Field fieldContexta = mPersonalAccountInfotainmentStateManager.getClass().getDeclaredField("mAvailabilityChangeListener");
        fieldContexta.setAccessible(true);
        fieldContexta.set(mPersonalAccountInfotainmentStateManager, null);
        Object obj = mServiceConnection.get(mPersonalAccountInfotainmentStateManager);
        Method onServiceConnected = obj.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        onServiceConnected.setAccessible(true);
        ComponentName componentName = mock(ComponentName.class);
        onServiceConnected.invoke(obj, componentName);
    }

    /**
     * @brief Method to test onServiceDisconnected null
     */
    @Test
    public void test_serviceDisConnection_null() throws RemoteException, NoSuchFieldException, IllegalAccessException, InvocationTargetException, NoSuchMethodException {
        mPersonalAccountInfotainmentStateManager = PersonalAccountInfotainmentStateManager.getInstance();
        Field fieldContext = mPersonalAccountInfotainmentStateManager.getClass().getDeclaredField("mInfotainmentStateManagerService");
        fieldContext.setAccessible(true);
        fieldContext.set(mPersonalAccountInfotainmentStateManager, mIInfotainmentStateManagerService);
        Field mServiceConnection = mPersonalAccountInfotainmentStateManager.getClass().getDeclaredField("mIsmConnection");
        mServiceConnection.setAccessible(true);
        Field fieldContext1 = mPersonalAccountInfotainmentStateManager.getClass().getDeclaredField("mInfotainmentStateManagerService");
        fieldContext1.setAccessible(true);
        fieldContext1.set(mPersonalAccountInfotainmentStateManager, null);
        mPersonalAccountInfotainmentStateManager.subscribeAvailability(null);
        Object obj = mServiceConnection.get(mPersonalAccountInfotainmentStateManager);


        Method onServiceConnected = obj.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        //IBinder iBinder=mock(IBinder.class);
        onServiceConnected.setAccessible(true);
        ComponentName componentName = mock(ComponentName.class);
        onServiceConnected.invoke(obj, componentName);
    }

    /**
     * @brief Method to test subscribeSystemUiWindowChange null
     */
    @Test
    public void test_subscribeSystemUiWindowChange_null() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        mPersonalAccountInfotainmentStateManager = PersonalAccountInfotainmentStateManager.getInstance();
        Field fieldContext = mPersonalAccountInfotainmentStateManager.getClass().getDeclaredField("mInfotainmentStateManagerService");
        fieldContext.setAccessible(true);
        fieldContext.set(mPersonalAccountInfotainmentStateManager, mIInfotainmentStateManagerService);
        mPersonalAccountInfotainmentStateManager.subscribeSystemUiWindowChange(null);
    }


    /**
     * @brief Method to test subscribeSystemUiWindowChange
     */
    @Test
    public void test_subscribeSystemUiWindowChange() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        mPersonalAccountInfotainmentStateManager = PersonalAccountInfotainmentStateManager.getInstance();
        Field fieldContext = mPersonalAccountInfotainmentStateManager.getClass().getDeclaredField("mInfotainmentStateManagerService");
        fieldContext.setAccessible(true);
        fieldContext.set(mPersonalAccountInfotainmentStateManager, mIInfotainmentStateManagerService);
        doThrow(RemoteException.class).when(mIInfotainmentStateManagerService).subscribeSystemUiWindowsManager(mISystemUiWindowsListener);
        mPersonalAccountInfotainmentStateManager.subscribeSystemUiWindowChange(mISystemUiWindowsListener);
    }

    /**
     * @brief Method to test unsubscribeSystemUiWindowsListener null
     */
    @Test
    public void test_unsubscribeSystemUiWindowsListener_null() throws Exception {
        mPersonalAccountInfotainmentStateManager = PersonalAccountInfotainmentStateManager.getInstance();
        doThrow(RemoteException.class).when(mIInfotainmentStateManagerService).unsubscribeSystemUiWindowsManager(mISystemUiWindowsListener);
        Method method = mPersonalAccountInfotainmentStateManager.getClass()
                .getDeclaredMethod("unsubscribeSystemUiWindowsListener", ISystemUiWindowsListener.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountInfotainmentStateManager, mISystemUiWindowsListener);
    }

    /**
     * @brief Method to test unsubscribeSystemUiWindowsListener
     */
    @Test
    public void test_unsubscribeSystemUiWindowsListener() throws Exception {
        mPersonalAccountInfotainmentStateManager = PersonalAccountInfotainmentStateManager.getInstance();
        Field fieldContext = mPersonalAccountInfotainmentStateManager.getClass().getDeclaredField("mInfotainmentStateManagerService");
        fieldContext.setAccessible(true);
        fieldContext.set(mPersonalAccountInfotainmentStateManager, mIInfotainmentStateManagerService);
        doThrow(RemoteException.class).when(mIInfotainmentStateManagerService).unsubscribeSystemUiWindowsManager(mISystemUiWindowsListener);
        Method method = mPersonalAccountInfotainmentStateManager.getClass()
                .getDeclaredMethod("unsubscribeSystemUiWindowsListener", ISystemUiWindowsListener.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountInfotainmentStateManager, mISystemUiWindowsListener);
    }
}
