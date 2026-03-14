/**
 * @file        MediaPwrManagerTest.java
 * @brief       This file contains the Junit test cases for MediaPwrManager class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sumesh S S
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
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
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;

import static org.mockito.Mockito.*;

/**
 * @brief Class contains the JUnit test cases for MediaPwrManager class.
 * All the test cases for methods in the MediaPwrManager is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MediaPwrManager.class, ExtSrvManager.class, VehiclePowerServiceManager.class, LogUtility.class,
        VehiclePowerServiceListener.IVehiclePowerServiceListener.class})
public class MediaPwrManagerTest {

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of MediaPwrManager.
     */
    @Mock
    MediaPwrManager mMediaPwrManager;

    /**
     * Instance of VehiclePowerServiceManager.
     */
    @Mock
    VehiclePowerServiceManager mVehiclePowerServiceManager;

    /**
     * Instance of VehiclePowerServiceListener.
     */
    @Mock
    VehiclePowerServiceListener mVehiclePowerServiceListener;

    /**
     * Variable to store object of ExtSrvManager.
     */
    @Mock
    ExtSrvManager extSrvManager;

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in DatabaseManager class
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mMediaPwrManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mMediaPwrManager, value);
    }

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(VehiclePowerServiceListener.IVehiclePowerServiceListener.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        extSrvManager = PowerMockito.mock(ExtSrvManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        IBinder iBinder = mock(IBinder.class);
        when(extSrvManager.getService(Const.VEHICLE_POWER_SERVICE)).thenReturn(iBinder);
        PowerMockito.mockStatic(VehiclePowerServiceManager.class);
        mVehiclePowerServiceManager = PowerMockito.mock(VehiclePowerServiceManager.class);
        when(VehiclePowerServiceManager.getInstance()).thenReturn(mVehiclePowerServiceManager);
        mVehiclePowerServiceListener = PowerMockito.mock(VehiclePowerServiceListener.class);

        mMediaPwrManager = MediaPwrManager.getInstance();

    }

    /**
     * @brief Test method to test init Method
     */
    @Test
    public void testInit_ifIf() throws Exception {
        VehiclePowerServiceListener.IVehiclePowerServiceListener vehiclePowerServiceListener = mock(VehiclePowerServiceListener.IVehiclePowerServiceListener.class);
        mMediaPwrManager.init(vehiclePowerServiceListener);
    }

    @Test
    public void testInit_ifElse() throws Exception {
        when(extSrvManager.getService(Const.VEHICLE_POWER_SERVICE)).thenReturn(null);
        VehiclePowerServiceListener.IVehiclePowerServiceListener vehiclePowerServiceListener = mock(VehiclePowerServiceListener.IVehiclePowerServiceListener.class);
        mMediaPwrManager.init(vehiclePowerServiceListener);
    }

    @Test
    public void testInit_else() throws Exception {
        when(ExtSrvManager.getInstance()).thenReturn(null);
        VehiclePowerServiceListener.IVehiclePowerServiceListener vehiclePowerServiceListener = mock(VehiclePowerServiceListener.IVehiclePowerServiceListener.class);
        mMediaPwrManager.init(vehiclePowerServiceListener);
    }

    /**
     * @brief Test method to subscribe init Method
     */
    @Test
    public void testSubscribe() throws Exception {
        mMediaPwrManager.subscribe();
    }

    @Test
    public void testSubscribe_catch() throws Exception {
        setPrivateField("mVehiclePowerServiceManager", mVehiclePowerServiceManager);
        doThrow(RemoteException.class).when(mVehiclePowerServiceManager).subscribeApp(any(), any());
        mMediaPwrManager.subscribe();
    }

    /**
     * @brief Test method to test stopProcessingComplete Method
     */
    @Test
    public void testStopProcessingComplete() throws Exception {
        mMediaPwrManager.stopProcessingComplete();
    }

    @Test
    public void testStopProcessingComplete_catch() throws Exception {
        setPrivateField("mVehiclePowerServiceManager", mVehiclePowerServiceManager);
        doThrow(RemoteException.class).when(mVehiclePowerServiceManager).stopCompleteApp(any());
        mMediaPwrManager.stopProcessingComplete();
    }

    /**
     * @brief Test method to test notifyStartComplete Method
     */
    @Test
    public void testNotifyStartComplete() throws Exception {
        mMediaPwrManager.notifyStartComplete();
    }

    /**
     * @brief Testcase for testNotifyStartComplete_catch method
     */
    @Test
    public void testNotifyStartComplete_catch() throws Exception {
        Whitebox.setInternalState(mMediaPwrManager, "mVehiclePowerServiceManager", mVehiclePowerServiceManager);
        Whitebox.setInternalState(mMediaPwrManager, "mVpsEventStatus", Constants.VehiclePowerStatus.START);
        doThrow(RemoteException.class).when(mVehiclePowerServiceManager).startComplete(any());
        mMediaPwrManager.notifyStartComplete();
    }

    /**
     * @brief Testcase for testNotifyStartComplete_Elseif method
     */
    @Test
    public void testNotifyStartComplete_Elseif() throws Exception {
        Whitebox.setInternalState(mMediaPwrManager, "mVehiclePowerServiceManager", mVehiclePowerServiceManager);
        Whitebox.setInternalState(mMediaPwrManager, "mVpsEventStatus", Constants.VehiclePowerStatus.RESUME);
        doThrow(RemoteException.class).when(mVehiclePowerServiceManager).resumeCompleteApp(any());
        mMediaPwrManager.notifyStartComplete();
    }

    /**
     * @brief Testcase for testNotifyStartComplete_Elseif2 method
     */
    @Test
    public void testNotifyStartComplete_Elseif2() throws Exception {
        Whitebox.setInternalState(mMediaPwrManager, "mVehiclePowerServiceManager", mVehiclePowerServiceManager);
        Whitebox.setInternalState(mMediaPwrManager, "mVpsEventStatus", Constants.VehiclePowerStatus.RESTART);
        doThrow(RemoteException.class).when(mVehiclePowerServiceManager).restartCompleteApp(any());
        mMediaPwrManager.notifyStartComplete();
    }
}