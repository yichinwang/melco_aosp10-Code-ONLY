/**
 * @file VsmServiceManagerTest.java
 * @brief Test class for VsmServiceManagerTest.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Devaraju B S
 */
package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.vsm;

import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.vsmserviceinterface.IVsmServiceInterface;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;

import static org.mockito.Mockito.*;

/**
 * @breif junit test class for the ComfortSeatServiceManagerTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({IVsmServiceInterface.class, VsmServiceManager.class})
public class VsmServiceManagerTest {

    /**
     * Variable to store mock object of IVsmServiceInterface
     */
    @Mock
    IVsmServiceInterface mVsmServiceInterface;

    /**
     * Variable to store mock object of VsmServiceManager
     */
    @Mock
    VsmServiceManager vsmServiceManager;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() throws NoSuchFieldException, IllegalAccessException {
        MockitoAnnotations.initMocks(this);
        vsmServiceManager = VsmServiceManager.getInstance();
    }


    /**
     * @brief Method to test BindService() method.
     */
    @Test
    public void test_bindService() throws Exception {
        Field privateFeild = vsmServiceManager.getClass().getDeclaredField("mVsmServiceInterface");
        privateFeild.setAccessible(true);
        privateFeild.set(vsmServiceManager, mVsmServiceInterface);
        Context context = mock(Context.class);
        when(context.bindService(any(Intent.class), any(ServiceConnection.class), anyInt())).thenReturn(true);
        vsmServiceManager.bindService(context);
        when(context.bindService(any(Intent.class), any(ServiceConnection.class), anyInt())).thenReturn(false);
        vsmServiceManager.bindService(context);
    }

    /**
     * @brief Method to test BindService() else case method.
     */
    @Test
    public void test_bindService_else() throws Exception {
        Context context = mock(Context.class);
        Whitebox.setInternalState(vsmServiceManager, "mVsmServiceInterface", (Object[]) null);
        when(context.bindService(any(Intent.class), any(ServiceConnection.class), anyInt())).thenReturn(true);
        vsmServiceManager.bindService(context);
    }

    /**
     * @brief Method to test GetStatus() method.
     */
    @Test
    public void test_getStatus() throws Exception {
        Whitebox.setInternalState(vsmServiceManager, "mVsmServiceInterface", mVsmServiceInterface);
        when(mVsmServiceInterface.getStatus(anyInt())).thenReturn(1);
        int result = vsmServiceManager.getStatus(0);
        Assert.assertEquals(1, result);
        doThrow(RemoteException.class).when(mVsmServiceInterface).getStatus(0);
        int result1 = vsmServiceManager.getStatus(0);
        Assert.assertEquals(0, result1);
    }

    /**
     * @brief Method to test GetStatus() method.
     */
    @Test
    public void test_getStatus_else() throws Exception {
        Whitebox.setInternalState(vsmServiceManager, "mVsmServiceInterface", (Object[]) null);
        when(mVsmServiceInterface.getStatus(anyInt())).thenReturn(1);
        int result = vsmServiceManager.getStatus(0);
        Assert.assertEquals(1, result);
        doThrow(RemoteException.class).when(mVsmServiceInterface).getStatus(0);
        int result1 = vsmServiceManager.getStatus(0);
        Assert.assertEquals(0, result1);

    }

    /**
     * @brief Method to test GetStatus() method.
     */
    @Test
    public void test_getStatusOne() throws Exception {
        when(mVsmServiceInterface.getStatus(anyInt())).thenReturn(1);
        int result = vsmServiceManager.getStatus(1);
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Method to test OnServiceConnected() method.
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        vsmServiceManager.onServiceConnected(null, null);
        Field privateFeild = vsmServiceManager.getClass().getDeclaredField("mContext");
        privateFeild.setAccessible(true);
        privateFeild.set(vsmServiceManager, mock(Context.class));
        vsmServiceManager.onServiceConnected(null, null);
    }

    /**
     * @brief Method to test OnServiceDisconnected() method.
     */
    @Test
    public void test_onServiceDisconnected() throws Exception {
        vsmServiceManager.onServiceDisconnected(null);
    }
}
