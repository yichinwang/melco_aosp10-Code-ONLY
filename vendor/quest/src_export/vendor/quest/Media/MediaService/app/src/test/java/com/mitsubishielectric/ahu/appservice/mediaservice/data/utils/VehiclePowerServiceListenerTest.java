/**
 * @file        ExternalInputKeyServiceListenerTest.java
 * @brief       This file contains the Junit test cases for ExternalInputKeyServiceListener class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi TM
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import static org.mockito.Mockito.mock;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
public class VehiclePowerServiceListenerTest {

    @Mock
    VehiclePowerServiceListener vehiclePowerServiceListener;

    @Before
    public void setUp() throws Exception {
        vehiclePowerServiceListener = new VehiclePowerServiceListener();
        Whitebox.setInternalState(vehiclePowerServiceListener, "mListener", mock(VehiclePowerServiceListener.IVehiclePowerServiceListener.class));
    }

    /**
     * @brief Testcase for test_registerVpsCallbackListener method
     */
    @Test
    public void test_registerVpsCallbackListener() throws Exception {
        vehiclePowerServiceListener.registerVpsCallbackListener(mock(VehiclePowerServiceListener.IVehiclePowerServiceListener.class));
    }

    /**
     * @brief Testcase for test_onAppStart method
     */
    @Test
    public void test_onAppStart() throws Exception {
        vehiclePowerServiceListener.onAppStart();
    }

    /**
     * @brief Testcase for test_onAppRestart method
     */
    @Test
    public void test_onAppRestart() throws Exception {
        vehiclePowerServiceListener.onAppRestart();
    }

    /**
     * @brief Testcase for test_onAppStop method
     */
    @Test
    public void test_onAppStop() throws Exception {
        vehiclePowerServiceListener.onAppStop();
    }

    /**
     * @brief Testcase for test_onAppResume method
     */
    @Test
    public void test_onAppResume() throws Exception {
        vehiclePowerServiceListener.onAppResume();
    }
}