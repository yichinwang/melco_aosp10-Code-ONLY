/**
 * @file      MtpServiceTest.java
 * @brief     This file contains the Junit test cases for MtpService class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Resmi T M
 */
package com.mitsubishielectric.ahu.appservice.mtpservice;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;


import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief Class contains the JUnit test cases for MtpService class.
 * All the test cases for methods in the MtpService is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, ExtSrvManager.class})
public class MtpServiceTest {

    /**
     * Variable for holding instance of MtpService.
     */
    private MtpService mMtpService;

    /**
     * Variable for holding instance of MtpMServiceManager.
     */
    private MtpServiceManager mMtpServiceManager;

    /**
     * Variable for holding mock object of Intent.
     */
    @Mock
    private Intent mIntent;

    /**
     * Variable for holding instance of Context.
     */
    @Mock
    private Context mContext;

    /**
     * Instance of ExtSrvManager.
     */
    @Mock
    private ExtSrvManager mExtSrvManager;

    /**
     * Variable to store the object of LogUtility
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * @brief Method which imLogUtilitynitialize mocks
     */
    @Before
    public void setup() throws Exception{
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        mMtpServiceManager = mock(MtpServiceManager.class);
        mMtpService = new MtpService();
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
        setReflectPrivateFinalField("mMtpServiceManager").set(mMtpService,mMtpServiceManager);
        setReflectPrivateFinalField("mLogUtility").set(mMtpService, logUtility);
        PowerMockito.mockStatic(ExtSrvManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
    }

    /**
     * @brief Method for testing onCreate method.
     */
    @Test
    public void test_onCreate() {
        mMtpService.onCreate();
        Mockito.verify(mMtpServiceManager, Mockito.atLeastOnce()).init(null);
    }

    /**
     * @brief Method for testing onStartCommand.
     */
    @Test
    public void test_onStartCommand() {
        int flags = 3;
        int startId = 4;
        assertEquals(1, mMtpService.onStartCommand(mIntent, flags, startId));
    }

    /**
     * @brief Method for testing onBind
     */
    @Test(expected = NullPointerException.class)
    public void test_onBind() {
        assertNotNull(mMtpService.onBind(mIntent));
    }

    /**
     * @brief Method for testing onDestroy.
     */
    @Test
    public void test_onDestroy() {
        mMtpService.onDestroy();
        Mockito.verify(mMtpServiceManager, Mockito.atLeastOnce()).onDestroy();
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mMtpService = null;
    }

    /**
     * @brief Test case for onServiceConnected method
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        setReflectPrivateFinalField("mLogUtility").set(mMtpService, mLogUtility);
        Field mServiceConnection=mMtpService.getClass().getDeclaredField("mExtSrvMgrConnection");
        mServiceConnection.setAccessible(true);
        Object obj=  mServiceConnection.get(mMtpService);
        Method onServiceConnected=obj.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        IBinder iBinder=mock(IBinder.class);
        onServiceConnected.setAccessible(true);
        onServiceConnected.invoke(obj,null,iBinder);
    }

    /**
     * @brief Test case for onServiceDisConnected method
     */
    @Test
    public void test_onServiceDisConnected() throws Exception {
        mLogUtility = LogUtility.getLogInstance();
        setReflectPrivateFinalField("mLogUtility").set(mMtpService, mLogUtility);
        Field mServiceConnection=mMtpService.getClass().getDeclaredField("mExtSrvMgrConnection");
        mServiceConnection.setAccessible(true);
        Object obj=  mServiceConnection.get(mMtpService);
        Method onServiceConnected=obj.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        IBinder iBinder=mock(IBinder.class);
        onServiceConnected.setAccessible(true);
        ComponentName componentName=mock(ComponentName.class);
        onServiceConnected.invoke(obj,componentName);
    }

    /**
     * @brief Test case for onReceive method
     */
    @Test
    public void test_onReceive() throws Exception {
        BroadcastReceiver receiver1 = Whitebox.getInternalState(mMtpService, "mEsmBroadcastReceiver");
        receiver1.onReceive(mContext, mIntent);
        BroadcastReceiver receiver2 = Whitebox.getInternalState(mMtpService, "mExtSrvMgnBroadcastReceiver");
        receiver2.onReceive(mContext, mIntent);
    }

    /**
     * @brief Test case for registerToExtendedServiceManager method
     */
    @Test
    public void test_registerToExtendedServiceManager() throws NoSuchFieldException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        setReflectPrivateFinalField("mLogUtility").set(mMtpService, mLogUtility);
        Bundle bundle=mock(Bundle.class);
        when(mIntent.getExtras()).thenReturn(bundle);
        String methodName = "registerToExtendedServiceManager";
        setReflectPrivateMethod_withParam(methodName, Intent.class).invoke(mMtpService, mIntent);
    }

    /**
     * @brief Test case for registerOrBindEsm method
     */
    @Test
    public void test_registerOrBindEsm() throws NoSuchFieldException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        setReflectPrivateFinalField("mLogUtility").set(mMtpService, mLogUtility);
        Field mExtSrvMgnBroadcastReceiver=mMtpService.getClass().getDeclaredField("mExtSrvMgnBroadcastReceiver");
        mExtSrvMgnBroadcastReceiver.setAccessible(true);
        Object obj=  mExtSrvMgnBroadcastReceiver.get(mMtpService);
        IBinder iBinder=mock(IBinder.class);
        Bundle bundle=mock(Bundle.class);
        when(mIntent.getExtras()).thenReturn(bundle);
        when(bundle.getBinder(Const.ESM_SERVICE)).thenReturn(iBinder);
        String methodName = "registerOrBindEsm";
        setReflectPrivateMethod_withParam(methodName, Intent.class).invoke(mMtpService, mIntent);
    }

    /**
     * @brief Test case for fwServiceCrashReceiver method
     */
    @Test
    public void test_fwServiceCrashReceiver() throws NoSuchFieldException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        mLogUtility = LogUtility.getLogInstance();
        setReflectPrivateFinalField("mLogUtility").set(mMtpService, mLogUtility);
        Field mExtSrvMgnBroadcastReceiver=mMtpService.getClass().getDeclaredField("mExtSrvMgnBroadcastReceiver");
        mExtSrvMgnBroadcastReceiver.setAccessible(true);
        Object obj=  mExtSrvMgnBroadcastReceiver.get(mMtpService);
        IBinder iBinder=mock(IBinder.class);
        Bundle bundle=mock(Bundle.class);
        when(mIntent.getExtras()).thenReturn(bundle);
        when(bundle.getBinder(Const.ESM_SERVICE)).thenReturn(iBinder);
        String methodName = "fwServiceCrashReceiver";
        setReflectPrivateMethod_withParam(methodName, Intent.class).invoke(mMtpService, mIntent);
    }

    /**
     * @brief Method for reflection of private final variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     */
    private Field setReflectPrivateFinalField(String declarable)
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mMtpService.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.set(field, field.getModifiers() & ~Modifier.FINAL);
        return field;
    }
    /**
     * @brief Method for reflection of private method.
     * @return object of the reflection field
     * @throws NoSuchMethodException: Handles unhandled NoSuchMethodException
     */
    public Method setReflectPrivateMethod(String name) throws NoSuchMethodException {
        Method method = mMtpService.getClass().getDeclaredMethod(name);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method for reflection of private method.
     * @return object of the reflection field
     * @throws NoSuchMethodException: Handles unhandled NoSuchMethodException
     */
    public Method setReflectPrivateMethod_withParam(String name, Class<?>... parameterTypes) throws NoSuchMethodException {
        Method method = mMtpService.getClass().getDeclaredMethod(name, parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mMtpService.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

}