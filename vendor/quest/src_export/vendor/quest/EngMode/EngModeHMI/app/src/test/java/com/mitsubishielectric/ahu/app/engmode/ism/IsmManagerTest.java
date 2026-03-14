/**
 * @file IsmManager.java
 * @brief Test class for IsmManager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Anagha PV
 * */
package com.mitsubishielectric.ahu.app.engmode.ism;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.powermock.api.mockito.PowerMockito.mock;

import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.engmode.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.app.engmode.data.ddcontrols.DdControlManager;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;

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

import java.lang.reflect.Field;

@RunWith(PowerMockRunner.class)
@PrepareForTest({IsmManager.class})
public class IsmManagerTest {

    /**
     * Variable to store instance of IsmManager .
     */
    IsmManager mIsmManager;

    /**
     * Instance of IInfotainmentStateManagerService.
     */
    @Mock
    IInfotainmentStateManagerService mInfotainmentStateManagerService;

    /**
     * variable to store object of GetDabTunerInfo
     */
    Object mIsmConnectionObject;

    /**
     * instance of ComponentName
     */
    ComponentName mComponentName;

    /**
     * instance of IBinder
     */
    IBinder mIBinder;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);
        mIsmManager= IsmManager.getInstance();
        mIsmConnectionObject = setField("mIsmConnection");
    }

    /**
     * Method to setField
     */
    private Object setField(String fieldName) throws Exception {
        Field privateField = mIsmManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        return privateField.get(mIsmManager);
    }

    /**
     * @brief Method to check bindService.
     */
    @Test
    public void test_bindService() throws Exception {
        Context context = mock(Context.class);
        mIsmManager.bindService(context);
    }

    /**
     * @brief Method to check unBindService.
     */
    @Test
    public void test_unBindService() throws Exception {
        Context context = mock(Context.class);
        mIsmManager.unBindService(context);
    }

    /**
     * @brief Method to check subscribeScreenOff.
     */
    @Test
    public void test_subscribeScreenOff() throws Exception {
        Whitebox.setInternalState(mIsmManager,"mInfotainmentStateManagerService",mInfotainmentStateManagerService);
        IAvailabilityChangeListener availabilityChangeListener= mock(IAvailabilityChangeListener.class);
        mIsmManager.subscribeScreenOff(availabilityChangeListener);
        doThrow(RemoteException.class).when(mInfotainmentStateManagerService).subscribeAvailability(any(IAvailabilityChangeListener.class));
        mIsmManager.subscribeScreenOff(availabilityChangeListener);
    }

    /**
     * @brief Method to check unSubscribeScreenOff.
     */
    @Test
    public void test_unSubscribeScreenOff() throws Exception {
        Whitebox.setInternalState(mIsmManager,"mInfotainmentStateManagerService",mInfotainmentStateManagerService);
        IAvailabilityChangeListener availabilityChangeListener= mock(IAvailabilityChangeListener.class);
        mIsmManager.unSubscribeScreenOff(availabilityChangeListener);
        doThrow(RemoteException.class).when(mInfotainmentStateManagerService).unsubscribeAvailability(any(IAvailabilityChangeListener.class));
        mIsmManager.unSubscribeScreenOff(availabilityChangeListener);
    }

    /**
     * Method to test onServiceConnected.
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        Whitebox.invokeMethod(mIsmConnectionObject, "onServiceConnected",mComponentName,mIBinder);
    }

    /**
     * Method to test onServiceDisconnected.
     */
    @Test
    public void test_onServiceDisconnected() throws Exception {
        Whitebox.invokeMethod(mIsmConnectionObject, "onServiceDisconnected",mComponentName);
    }

}