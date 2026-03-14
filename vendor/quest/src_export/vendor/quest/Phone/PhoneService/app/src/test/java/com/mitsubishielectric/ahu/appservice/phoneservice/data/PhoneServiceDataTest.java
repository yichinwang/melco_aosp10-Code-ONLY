/**
 * @file PhoneServiceDataTest.java
 * @brief This file is used get and set the callbacks related information.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *         ALL RIGHTS RESERVED
 * @author Midhun Mohan N
 */
package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.content.Intent;
import android.os.Bundle;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.configuration.IMockitoConfiguration;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief This class includes JUNIT testcase for PhoneServiceData
 *         and all its related methods
 */
@RunWith(PowerMockRunner.class)
public class PhoneServiceDataTest {
    /**
     * Instance of PhoneServiceData
     */
    @InjectMocks
    PhoneServiceData mPhoneServiceData;

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief test case to run setSendIntentToHmi method
     */
    @Test
    public void test_setSendIntentToHmi() throws Exception {
        mPhoneServiceData.setSendIntentToHmi(null, null);
    }

    /**
     * @brief test case to run setStartCommandValues method
     */
    @Test
    public void test_setStartCommandValues() throws Exception {
        mPhoneServiceData.setStartCommandValues(null, 0, 0);
    }

    /**
     * @brief test case to run setStartCommandValues method
     */
    @Test
    public void test_getIntent() throws Exception {
        Intent intent = PowerMockito.mock(Intent.class);
        mPhoneServiceData.setStartCommandValues(intent, 0, 0);
        Assert.assertEquals(intent,  mPhoneServiceData.getIntent());
    }

    /**
     * @brief test case to run getBundle method
     */
    @Test
    public void test_getBundle() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        mPhoneServiceData.setSendIntentToHmi(null, bundle);
        Assert.assertEquals(bundle,  mPhoneServiceData.getBundle());
    }

    /**
     * @brief test case to run getStartCommandFlag method
     */
    @Test
    public void test_getStartCommandFlag() throws Exception {
        mPhoneServiceData.setStartCommandValues(null, 0, 0);
        Assert.assertEquals(0,  mPhoneServiceData.getStartCommandFlag());
    }

    /**
     * @brief test case to run getStartId method
     */
    @Test
    public void test_getStartId() throws Exception {
        mPhoneServiceData.setStartCommandValues(null, 0, 0);
        Assert.assertEquals(0,  mPhoneServiceData.getStartId());
    }
}
