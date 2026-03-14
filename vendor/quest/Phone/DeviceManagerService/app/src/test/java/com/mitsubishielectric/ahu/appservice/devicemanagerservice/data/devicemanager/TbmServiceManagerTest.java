/**
 * @file TbmServiceManagerTest.java
 * @brief This file is for JUNIT testcases of TbmServiceManager
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Jaison Peter
 */
package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

import android.bluetooth.BluetoothDevice;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.ConnectionPolicyManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.ProjectionProxy;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IACallStatusListener;
import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.IFcaCallStateChange;
import com.mitsubishielectric.ahu.appservice.tbm.ITbmService;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief This class is for JUNIT testcases of TbmServiceManager
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest({TbmServiceManager.class, IFcaCallStateChange.Stub.class, ITbmService.Stub.class})
public class TbmServiceManagerTest {

    /**
     * Instance of  LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Application context instance
     */
    Context mContext;


    /**
     *Instance of ConnectionPolicyManager
     */
    @Mock
    ConnectionPolicyManager mConnectionPolicyManager;

    /**
     * Instance of TbmServiceManager
     */
    @InjectMocks
    TbmServiceManager mTbmServiceManager;


    /**
     * Instance of ITbmService
     */
    @Mock
    private ITbmService mTbmService;

    /**
     * @brief This method will run to initialise the member variables before running test
     */
    @Before
    public void setUp() throws NoSuchFieldException, IllegalAccessException {

        MockitoAnnotations.initMocks(this);
        suppress(constructor(IFcaCallStateChange.Stub.class));
        suppress(constructor(ITbmService.Stub.class));
        mTbmServiceManager = new TbmServiceManager(null,null);
        mContext = mock(Context.class);
        mConnectionPolicyManager = mock(ConnectionPolicyManager.class);
        setPrivateField("mConnectionPolicyManager",mConnectionPolicyManager);
        setPrivateField("mContext",mContext);
        PowerMockito.suppress(methodsDeclaredIn(IFcaCallStateChange.Stub.class));
        PowerMockito.suppress(methodsDeclaredIn(ITbmService.Stub.class));

    }

    /**
     * @brief Method to set value to private fields in {@link TbmServiceManager}
     * @param fieldName: Name of the field
     * @param value: Value for the field
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mTbmServiceManager.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mTbmServiceManager, value);
    }

    /**
     * @brief test case for GetECallStatus
     */
    @Test
    public void test_getECallStatus() throws Exception {
        setPrivateField("mTbmService",mTbmService);
        ECallStatus eCallStatus = ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE;
        when(mTbmService.getCallState()).thenReturn(eCallStatus);
        ECallStatus result = mTbmServiceManager.getECallStatus();
        Assert.assertEquals(ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE, result);
    }

   /**
    * @brief test case for GetECallType
    */
    @Test
    public void test_getECallType() throws Exception {
        setPrivateField("mTbmService",mTbmService);
        ECallType eCallStatus = ECallType.TYPE_CALL_NO_CALL;
        when(mTbmService.getCallType()).thenReturn(eCallStatus);
        ECallType result = mTbmServiceManager.getECallType();
        Assert.assertEquals(ECallType.TYPE_CALL_NO_CALL, result);
    }

    /**
     * @brief test case for bindTbmService
     */
    @Test
    public void test_bindTbmService() throws Exception {
        Context context = Mockito.mock(Context.class);
        setPrivateField("mContext",context);
        mTbmServiceManager.bindTbmService();
    }

   /* *//**
     * @brief Test case for handleAssistCall method
     *//*
    @Test
    public void test_handleAssistCall() throws Exception {

        suppress(constructor(IFcaCallStateChange.Stub.class));
        Object tbmServiceConnection = innerClassCreation_fcaCallStateChangeListener();
        Method mMethod = tbmServiceConnection.getClass().getDeclaredMethod("handleAssistCall", ECallType.class, ECallStatus.class);
        mMethod.setAccessible(true);

        mMethod.invoke(mTbmServiceManager, ECallType.TYPE_CALL_IVA, ECallStatus.STATE_CALL_DIALING);
        mMethod.invoke(mTbmServiceManager, ECallType.TYPE_CALL_IVA, ECallStatus.STATE_CALL_LOADING);
        mMethod.invoke(mTbmServiceManager, ECallType.TYPE_CALL_IVA, ECallStatus.STATE_CALL_AUTO_BCALL_LOADING);
    }*/

   /* *//**
     * @brief   Test case to check onServiceConnected() method in TbmServiceConnection inner class
     *//*
    @Test
    public void test_tbmServiceConnectionOnServiceConnected() throws Exception{
        Object tbmServiceConnection = innerClassCreation_tbmServiceConnection();
        Method mMethod = tbmServiceConnection.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        mMethod.setAccessible(true);
        IBinder binder = mock(IBinder.class);
       // when(ITbmService.Stub.asInterface(binder)).thenReturn(mTbmService);
        PowerMockito.suppress(methodsDeclaredIn(IFcaCallStateChange.Stub.class));
        PowerMockito.suppress(methodsDeclaredIn(ITbmService.Stub.class));
        mMethod.invoke(tbmServiceConnection,null, binder);
    }*/

    /**
     * @brief   Test case to check onServiceDisconnected() method in TbmServiceConnection inner class
     */
    @Test
    public void test_tbmServiceConnectionOnServiceDisconnected() throws Exception{
        Object tbmServiceConnection = innerClassCreation_tbmServiceConnection();
        Method mMethod = tbmServiceConnection.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        mMethod.setAccessible(true);
        mMethod.invoke(tbmServiceConnection, mock(ComponentName.class));
    }


    /**
     * @brief Private method to create innerclass object for TbmServiceConnection
     */

    public Object innerClassCreation_tbmServiceConnection() throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.TbmServiceManager$TbmServiceConnection");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(TbmServiceManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mTbmServiceManager);

    }

    /**
     * @brief Test case to check onCallStateChanged() method in FcaCallStateChangeListener inner class
     */
    /*@Test
    public void test_faceOnCallStateChanged() throws Exception {
        suppress(constructor(IFcaCallStateChange.Stub.class));
        Object tbmServiceConnection = innerClassCreation_fcaCallStateChangeListener();
        Method mMethod = tbmServiceConnection.getClass().getDeclaredMethod("onCallStateChanged", ECallType.class, ECallStatus.class);
        mMethod.setAccessible(true);

        mMethod.invoke(tbmServiceConnection, ECallType.TYPE_CALL_ACNCALL, ECallStatus.STATE_CALL_ATTEMPT_FAIL);
    }*/

    /**
     * @brief Private method to create innerclass object for FcaCallStateChangeListener
     */

    public Object innerClassCreation_fcaCallStateChangeListener() throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.TbmServiceManager$FcaCallStateChangeListener");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(TbmServiceManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mTbmServiceManager);

    }

}

