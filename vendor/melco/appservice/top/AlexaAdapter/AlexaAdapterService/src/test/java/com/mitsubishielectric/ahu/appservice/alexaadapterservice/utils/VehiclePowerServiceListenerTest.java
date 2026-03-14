/**
 * @file        VehiclePowerServiceListenerTest.java
 * Class used to handle vehicle power service manager.
 * @copyright   COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */
package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;

import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

/**
 * Class used to handle vehicle power service manager.
 */
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({IVehiclePowerServiceListener.class,
        IVehiclePowerServiceListener.Stub.class})
public class VehiclePowerServiceListenerTest {

    /**
     * Variable to store the instance of IVehiclePowerServiceListener.
     */
    @Mock
    private VehiclePowerManager.IVehiclePowerServiceListener mVehiclePowerListener;

    /**
     * Variable to store the instance of VehiclePowerServiceListener.
     */
    private VehiclePowerServiceListener mVehiclePowerServiceListener;

    /**
     * Method to setup each unit tests.
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(IVehiclePowerServiceListener.class);
        PowerMockito.suppress(methodsDeclaredIn(IVehiclePowerServiceListener.class));
        mVehiclePowerServiceListener = new VehiclePowerServiceListener();
        mVehiclePowerServiceListener.registerVpsCallbackListener(mVehiclePowerListener);
    }

    /**
     * Method to test on_app_start.
     */
    @Test
    public void test_onAppStart() {
        mVehiclePowerServiceListener.onAppStart();
        verify(mVehiclePowerListener).onAppStart();
    }

    /**
     * Method to test on_app_restart.
     */
    @Test
    public void test_onAppRestart() {
        mVehiclePowerServiceListener.onAppRestart();
        verify(mVehiclePowerListener).onAppRestart();
    }

    /**
     * Method to test on_app_stop.
     */
    @Test
    public void test_onAppStop() {
        mVehiclePowerServiceListener.onAppStop();
        verify(mVehiclePowerListener).onAppStop();
    }

    /**
     * Method to test on_app_resume.
     */
    @Test
    public void test_onAppResume() {
        mVehiclePowerServiceListener.onAppResume();
        verify(mVehiclePowerListener).onAppResume();
    }

    /**
     * Method to test register vps_callback.
     */
    @Test
    public void test_registerVpsCallbackListener() {
        VehiclePowerManager.IVehiclePowerServiceListener listener
                = mock(VehiclePowerManager.IVehiclePowerServiceListener.class);
        mVehiclePowerServiceListener.registerVpsCallbackListener(listener);
        Object result = Whitebox.getInternalState(mVehiclePowerServiceListener, "mVehiclePowerListener");
        assertEquals(result, listener);
    }
}