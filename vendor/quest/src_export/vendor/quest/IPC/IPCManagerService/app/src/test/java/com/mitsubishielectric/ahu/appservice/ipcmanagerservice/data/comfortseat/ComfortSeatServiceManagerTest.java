/**
 * @file ComfortSeatServiceManagerTest.java
 * @brief Test class for ComfortSeatServiceManagerTest.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Devaraju B S
 */
package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.comfortseat;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.IComfortSeatServiceInterface;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;

/**
 * @breif junit test class for the ComfortSeatServiceManagerTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({IComfortSeatServiceInterface.class, ComponentName.class})
public class ComfortSeatServiceManagerTest {


    /**
     * Variable to store mock object of IComfortSeatServiceInterface
     */
    @Mock
    IComfortSeatServiceInterface mComfortSeatServiceInterface;

    /**
     * Variable to store mock object of Context
     */
    @Mock
    Context mContext;

    /**
     * Variable to store mock object of Intent
     */
    @Mock
    Intent mIntent;

    /**
     * Variable to store mock object of ComponentName
     */
    @Mock
    ComponentName mComponentName;

    /**
     * Variable to store mock object of Ibinder
     */
    @Mock
    IBinder mIBinder;


    /**
     * Variable to store mock object of ComfortSeatServiceManager
     */
    ComfortSeatServiceManager comfortSeatServiceManager;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.whenNew(Context.class).withNoArguments().thenReturn(mContext);
        PowerMockito.whenNew(Intent.class).withNoArguments().thenReturn(mIntent);
        comfortSeatServiceManager = ComfortSeatServiceManager.getInstance();
        Whitebox.setInternalState(comfortSeatServiceManager, "mComfortSeatServiceInterface", mComfortSeatServiceInterface);
    }


    /**
     * @brief Method to test getInstance() method.
     */
    @Test
    public void test_getInstance() throws Exception {
        Assert.assertNotNull(comfortSeatServiceManager);
    }

    /**
     * @brief Method to test bindService() method.
     */
    @Test
    public void test_bindService() throws Exception {
        Field privateFeild = comfortSeatServiceManager.getClass().getDeclaredField("mComfortSeatServiceInterface");
        privateFeild.setAccessible(true);
        privateFeild.set(comfortSeatServiceManager, null);
        when(mContext.bindService(any(Intent.class), any(ServiceConnection.class), anyInt())).thenReturn(true);
        comfortSeatServiceManager.bindService(mContext);
    }

    /**
     * @brief Method to test bindService() method.
     */
    @Test
    public void test_bindService_notBind() throws Exception {
        Field privateFeild = comfortSeatServiceManager.getClass().getDeclaredField("mComfortSeatServiceInterface");
        privateFeild.setAccessible(true);
        privateFeild.set(comfortSeatServiceManager, null);
        when(mContext.bindService(any(Intent.class), any(ServiceConnection.class), anyInt())).thenReturn(false);
        comfortSeatServiceManager.bindService(mContext);
    }

    /**
     * @brief Method to test GetComfortSeatFeatureValues() method.
     */
    @Test
    public void test_getComfortSeatFeatureValues() throws Exception {
        when(mComfortSeatServiceInterface.getComfortSeatFeatureValues()).thenReturn(new int[]{0, 0, 0, 0, 0});
        int[] result = comfortSeatServiceManager.getComfortSeatFeatureValues();
        doThrow(RemoteException.class).when(mComfortSeatServiceInterface).getComfortSeatFeatureValues();
        int[] result1 = comfortSeatServiceManager.getComfortSeatFeatureValues();
        Assert.assertArrayEquals(new int[]{0, 0, 0, 0, 0}, result);
        Assert.assertArrayEquals(null, result1);
    }

    /**
     * @brief Method to test OnServiceConnected() method.
     */
    @Test
    public void test_onServiceConnected() {
        Whitebox.setInternalState(comfortSeatServiceManager, "mContext", mContext);
        comfortSeatServiceManager.onServiceConnected(mComponentName, mIBinder);
    }

    /**
     * @brief Method to test OnServiceDisconnected() method.
     */
    @Test
    public void test_onServiceDisconnected() {
        comfortSeatServiceManager.onServiceDisconnected(mComponentName);
    }
}
