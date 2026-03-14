/**
 * @file       VsmServiceInterfaceManager.java
 * @brief      This file contains the Junit test cases for VsmServiceInterfaceManager class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sarita
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.vsm;

import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.SystemSettingManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.IVsmServiceInterface;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief  This file contains the Junit test cases for VsmServiceInterfaceManager class.
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*","org.robolectric.*","android.*"})
@PrepareForTest({ LogUtility.class,SystemSettingManager.class})
public class VsmServiceInterfaceManagerTest {/*
    @Rule
    public PowerMockRule powerMockRule=new PowerMockRule();*/
    /**
     * Variable to store mocked object of VsmServiceInterfaceManager.
     */
    @InjectMocks
    VsmServiceInterfaceManager vsmServiceInterfaceManager;

    /**
     * Variable to store mocked object of IVsmServiceInterface.
     */
    @Mock
    IVsmServiceInterface mVsmServiceInterface;

    @Mock
    SystemSettingManager systemSettingManager;

    /**
     * Variable to store mocked object of Context.
     */
    @Mock
    Context mContext;


    @Mock
    LogUtility mLoggerInstance;


    /**
     * Variable to store mocked object of IBinder.
     */
    @Mock
    IBinder iBinder;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() throws IllegalAccessException, NoSuchFieldException {
        vsmServiceInterfaceManager = VsmServiceInterfaceManager.getInstance();
        Field field = vsmServiceInterfaceManager.getClass().getDeclaredField("mVsmServiceInterface");
        field.setAccessible(true);
        field.set(vsmServiceInterfaceManager, mVsmServiceInterface);
    }

    /**
     * @brief Method to test getInstance method.
     */
    @Test
    public void testGetInstance() {
        vsmServiceInterfaceManager = VsmServiceInterfaceManager.getInstance();
    }

    /**
     * @brief Method to test bind the service .
     */
    @Test
    public void testBindService() {
        Context context = mock(Context.class);
        vsmServiceInterfaceManager.bindService(context);
    }

    /**
     * @brief Method to test bind the service with null data.
     */
    @Test
    public void testBindServiceInvalid(){
        Context context = mock(Context.class);
        vsmServiceInterfaceManager.bindService(context);
    }

    /**
     * @brief Method to test set and get the status .
     */
    @Test
    public void testSetStatus() throws RemoteException {
        IBinder binder = mock(IBinder.class);
        when(IVsmServiceInterface.Stub.asInterface(binder)).thenReturn(mVsmServiceInterface);

       vsmServiceInterfaceManager.setStatus(0, 0);
        when(mVsmServiceInterface.getStatus(0)).thenReturn(0);
        int result = vsmServiceInterfaceManager.getStatus(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test set and get the status with null data .
     */
    @Test
    public void testSetStatusInvalid1() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        int result = vsmServiceInterfaceManager.getStatus(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test set and get the status with invalid data .
     */
    @Test
    public void testSetStatusInvalid2() throws RemoteException {
        vsmServiceInterfaceManager.setStatus(0, 0);
        when(mVsmServiceInterface.getStatus(0)).thenThrow(RemoteException.class);
        int result = vsmServiceInterfaceManager.getStatus(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test get  status .
     */
    @Test
    public void testGetStatus() throws RemoteException {
        when(IVsmServiceInterface.Stub.asInterface(iBinder)).thenReturn(mVsmServiceInterface);
        when(vsmServiceInterfaceManager.getStatus(0)).thenThrow(RemoteException.class);
        mVsmServiceInterface.setStatus(0,0);
    }

    /**
     * @brief Method to test the service connected.
     */
    @Test
    public void onServiceConnected(){
        when(IVsmServiceInterface.Stub.asInterface(iBinder)).thenReturn(mVsmServiceInterface);
        vsmServiceInterfaceManager.onServiceConnected(null, iBinder);
        vsmServiceInterfaceManager.onServiceDisconnected(null);
    }

    /**
     * @brief Method to test get  status .
     */
    @Test
    public void testGetStatus1() throws RemoteException {
        when(IVsmServiceInterface.Stub.asInterface(iBinder)).thenReturn(mVsmServiceInterface);
        vsmServiceInterfaceManager.getStatus(0);
        vsmServiceInterfaceManager.setStatus(0,0);
    }

     /**
     * @brief Method to test get  status .
     */
    @Test
    public void testGetStatus2() throws RemoteException {
        when(IVsmServiceInterface.Stub.asInterface(iBinder)).thenReturn(null);
        vsmServiceInterfaceManager.getStatus(0);
        vsmServiceInterfaceManager.setStatus(0,0);
    }

    /**
     * @brief Method to test get  status .
     */
    @Test
    public void testOnCallPendingStatus() throws RemoteException {
        vsmServiceInterfaceManager.onCallPendingStatus();
    }

    /**
     * @brief Method to test the service disconnected.
     */
    @Test
    public void testOnServiceDisconnected(){
        when(IVsmServiceInterface.Stub.asInterface(iBinder)).thenReturn(mVsmServiceInterface);
        vsmServiceInterfaceManager.onServiceConnected(null,iBinder);
        vsmServiceInterfaceManager.onServiceDisconnected(null);
    }
    /**
     * @brief Method to test the service connected.
     */
    @Test
    public void testNotifyStatus() throws RemoteException {
    vsmServiceInterfaceManager.notifyStatus(160,0);
    }

    /**
     * @brief Method to test the service connected.
     */
    @Test
    public void testNotifyStatus1() throws RemoteException {
    vsmServiceInterfaceManager.notifyStatus(0,0);
    }

    /**
     * @brief Method to test the service connected.
     */
    @Test
    public void testNotifyStatus2() throws RemoteException {
    vsmServiceInterfaceManager.notifyStatus(0,0);
    }

    /**
     * @brief Method to test the service connected.
     */
    @Test
    public void testNotifyStatus3() throws RemoteException {
    vsmServiceInterfaceManager.notifyStatus(0,0);
    }






}

