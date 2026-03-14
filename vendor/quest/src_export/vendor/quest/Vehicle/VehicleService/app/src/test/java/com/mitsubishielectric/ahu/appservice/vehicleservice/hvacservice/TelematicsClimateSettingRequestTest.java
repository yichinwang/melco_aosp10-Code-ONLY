/**
 * @file       TelematicsClimateSettingRequest.java
 * @brief      This file contains the Junit test cases for TelematicsClimateSettingRequest class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suvindas E
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Method;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * Test for TelematicsClimateSettingRequest class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({AbstractCommand.class})
@PowerMockIgnore({"java.lang.*", "java.library.*"})
public class TelematicsClimateSettingRequestTest {

    /**
     * Variable to store object of TelematicsClimateReq
     */
    @Mock
    TelematicsClimateReq mTelematicsClimateReq;

    /**
     * Variable to store object of TelematicsClimateSettingRequest
     */
    TelematicsClimateSettingRequest telematicsClimateSettingRequest;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(AbstractCommand.class,new Class[0]));
        suppress(methodsDeclaredIn(AbstractCommand.class));
        telematicsClimateSettingRequest = new TelematicsClimateSettingRequest(0,0,
                mTelematicsClimateReq);
        telematicsClimateSettingRequest = new TelematicsClimateSettingRequest();
    }

    /**
     * @brief Method to test fillData
     */
    @Test
    public void testFilltData() throws Exception {
        TelematicsClimateReq telematicClimateReq = mock(TelematicsClimateReq.class);
        Method privateMethod = telematicsClimateSettingRequest.getClass().
                getDeclaredMethod("fillData",int.class,int.class, TelematicsClimateReq.class);
        privateMethod.setAccessible(true);
        for (int i = 1; i <= 34; i++) {
            privateMethod.invoke(telematicsClimateSettingRequest,i,0, telematicClimateReq);
        }

    }

    /**
     * @brief Method to test setRequestData
     */
    @Test
    public void testSetRequestData() throws Exception {
        TelematicsClimateReq telematicClimateReq = mock(TelematicsClimateReq.class);
        Method privateMethod = telematicsClimateSettingRequest.getClass().
                getDeclaredMethod("setRequestData", TelematicsClimateReq.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(telematicsClimateSettingRequest, telematicClimateReq);
    }

}

