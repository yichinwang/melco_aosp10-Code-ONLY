/**
 * @file      VehiclePowerServiceListenerTest.java
 * @brief     This class contains the Junit test case for VehiclePowerServiceListener.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Adhithya
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief Junit Test class for SiriusxmServiceHandler.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({
        LogUtility.class,
        VehiclePowerServiceListener.class
 })
@PowerMockListener(AnnotationEnabler.class)
public class VehiclePowerServiceListenerTest {

    /**
     * Member variable for keeping the VehiclePowerServiceListener instance
     */
    @Mock
    VehiclePowerServiceListener mVehiclePowerServiceListener;

    /**
     * Member variable for keeping the IVehiclePowerServiceListener instance
     */
    @Mock
    VehiclePowerServiceListener.IVehiclePowerServiceListener mListener;

    /**
     * @brief The setup method which will be invoked before all test cases.
     * @exception Exception : Throws Exceptions.
     */
    @Before
    public void setUp() throws Exception {
     MockitoAnnotations.initMocks(this);
     PowerMockito.mockStatic(VehiclePowerServiceListener.class);
     mVehiclePowerServiceListener = new VehiclePowerServiceListener();
    }

    /**
     * @brief Method to test onAppStart.
     */
    @Test
    public void onAppStart() throws Exception {
     TestUtils.setFieldValue("mListener",mVehiclePowerServiceListener,mListener);
     mVehiclePowerServiceListener.onAppStart();
    }

    /**
     * @brief Method to test onAppRestart.
     */
    @Test
    public void onAppRestart() throws Exception {
     TestUtils.setFieldValue("mListener",mVehiclePowerServiceListener,mListener);
     mVehiclePowerServiceListener.onAppRestart();
    }

    /**
     * @brief Method to test onAppStop.
     */
    @Test
    public void onAppStop() throws Exception {
    TestUtils.setFieldValue("mListener",mVehiclePowerServiceListener,mListener);
    mVehiclePowerServiceListener.onAppStop();
    }

    /**
     * @brief Method to test onAppResume.
     */
    @Test
    public void onAppResume() throws Exception {
     TestUtils.setFieldValue("mListener",mVehiclePowerServiceListener,mListener);
     mVehiclePowerServiceListener.onAppResume();
    }

    /**
     * @brief Method to test register.
     */
    @Test
    public void testregister() {
        mVehiclePowerServiceListener.register(mListener);
    }
}
