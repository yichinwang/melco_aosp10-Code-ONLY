/**
 * @file       RadioB8SettingRequestTest.java
 * @brief      This file contains the Junit test cases for RadioB8SettingRequest class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Merlin Thomas
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice;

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
 * Test for RadioB8SettingRequest class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({AbstractCommand.class})
@PowerMockIgnore({"java.lang.*", "java.library.*"})
public class RadioB8SettingRequestTest {

    /**
     * Variable to store object of RadioB8Request
     */
    @Mock
    RadioB8Request mRadioB8Request;

    /**
     * Variable to store object of RadioB8SettingRequest
     */
    RadioB8SettingRequest mRadioB8SettingRequest;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(AbstractCommand.class,new Class[0]));
        suppress(methodsDeclaredIn(AbstractCommand.class));
        mRadioB8SettingRequest = new RadioB8SettingRequest(mRadioB8Request);
        mRadioB8SettingRequest = new RadioB8SettingRequest();
    }

    /**
     * @brief Method to test fillData
     */
    @Test
    public void testFillData() throws Exception {
        RadioB8Request radioB8Request = mock(RadioB8Request.class);
        Method privateMethod = mRadioB8SettingRequest.getClass().
                getDeclaredMethod("fillData", RadioB8Request.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mRadioB8SettingRequest,radioB8Request);
    }
}
