/**
 * @file      PhoneCustomerStateConverterTest.java
 * @brief     Test class for PhoneCustomerStateConverter class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Prabeesh P
 */
package com.mitsubishielectric.ahu.app.phone.common;

import android.content.Context;
import android.content.res.Resources;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;

import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
public class PhoneCustomStateConverterTest {

    /**
     * Instance of PhoneCustomStateConverter class.
     */
    @InjectMocks
    private PhoneCustomStateConverter mPhoneCustomStateConverter;

    /**
     * Instance of Context class.
     */
    @Mock
    Context mContext;

    /**
     * @brief method used to set all object
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Test function used to test fetchFunctionIconAttribute with function available
     */
    @Test
    public void test_fetchFunctionIconAttribute() throws Exception {
        int[] result = mPhoneCustomStateConverter.fetchFunctionIconAttribute(null, 0);
        Assert.assertArrayEquals(new int[]{0}, result);
    }

    /**
     * @brief Test function used to test fetchFunctionIconAttribute with function active
     */
    @Test
    public void test_fetchFunctionIconAttributeFunctionActive() throws Exception {
        int[] result = mPhoneCustomStateConverter.fetchFunctionIconAttribute(null, 2);
        Assert.assertArrayEquals(new int[]{0}, result);
    }

    /**
     * @brief Test function used to test fetchFunctionIconAttribute with function disable
     */
    @Test
    public void test_fetchFunctionIconAttributeFunctionDisabled() throws Exception {
        int[] result = mPhoneCustomStateConverter.fetchFunctionIconAttribute(null, -1);
        Assert.assertArrayEquals(new int[]{0}, result);
    }

    /**
     * @brief Test function used to test fetchFunctionIconAttribute  with function charging
     */
    @Test
    public void test_fetchFunctionIconAttributeFunctionCharging() throws Exception {
        int[] result = mPhoneCustomStateConverter.fetchFunctionIconAttribute(null, 4);
        Assert.assertArrayEquals(new int[]{0}, result);
    }

    /**
     * @brief Test function used to test fetchFunctionIconAttribute with function dnd mode
     */
    @Test
    public void test_fetchFunctionIconAttributeFunctionDndMode() throws Exception {
        int[] result = mPhoneCustomStateConverter.fetchFunctionIconAttribute(null, 5);
        Assert.assertArrayEquals(new int[]{0}, result);
    }

    /**
     * @brief Test function used to test fetchFunctionIconAttribute
     */
    @Test
    public void test_fetchFunctionIconAttributeFunctionDefault() throws Exception {
        int[] result = mPhoneCustomStateConverter.fetchFunctionIconAttribute(null, 1);
        Assert.assertArrayEquals(new int[]{0}, result);
    }

    /**
     * @brief Test function used to test getFunctionIconState
     */
    @Test
    public void test_getFunctionIconStateAvilable() throws Exception {
        int result = mPhoneCustomStateConverter.getFunctionIconState(null, new int[]{0});
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test function used to test getFunctionIconState with function active
     */
    @Test
    public void test_getFunctionIconStateFuncActive() throws Exception {
        int[] intArray = new int[]{2};
        int result = mPhoneCustomStateConverter.getFunctionIconState(null, intArray);
        Assert.assertEquals(-1, result);
    }

    /**
     * @brief Test function used to test fetchFunctionIconAttribute with function state available
     */
    @Test
    public void test_fetchProjectionIconAttributeStateAvailable() throws Exception {
        int[] result = mPhoneCustomStateConverter.fetchProjectionIconAttribute(null, 0);
        Assert.assertArrayEquals(new int[]{0}, result);
    }

    /**
     * @brief Test function used to test fetchFunctionIconAttribute with function state active
     */
    @Test
    public void test_fetchProjectionIconAttributeStateActive() throws Exception {
        int[] result = mPhoneCustomStateConverter.fetchProjectionIconAttribute(null, 2);
        Assert.assertArrayEquals(new int[]{0}, result);
    }

    /**
     * @brief Test function used to test fetchFunctionIconAttribute with function state disabled
     */
    @Test
    public void test_fetchProjectionIconAttributeStateDisabled() throws Exception {
        int[] result = mPhoneCustomStateConverter.fetchProjectionIconAttribute(null, -1);
        Assert.assertArrayEquals(new int[]{0}, result);
    }

    /**
     * @brief Test function used to test fetchFunctionIconAttribute with function state self charging
     */
    @Test
    public void test_fetchProjectionIconAttributeStateSelfCharging() throws Exception {
        int[] result = mPhoneCustomStateConverter.fetchProjectionIconAttribute(null, 4);
        Assert.assertArrayEquals(new int[]{0}, result);
    }

    /**
     * @brief Test function used to test fetchFunctionIconAttribute with function default
     */
    @Test
    public void test_fetchProjectionIconAttributeStateDefault() throws Exception {
        int[] result = mPhoneCustomStateConverter.fetchProjectionIconAttribute(null, 1);
        Assert.assertArrayEquals(new int[]{0}, result);
    }

    /**
     * @brief Test function used to test getProjectionIconAttribute
     */
    @Test
    public void test_getProjectionIconAttribute() throws Exception {
        Resources resources = PowerMockito.mock(Resources.class);
        when(mContext.getResources()).thenReturn(resources);
        int result = mPhoneCustomStateConverter.getProjectionIconAttribute(mContext, new int[]{1});
        Assert.assertEquals(-1, result);
    }

    /**
     * @brief Test function used to test getProjectionIconAttribute state available
     */
    @Test
    public void test_getProjectionIconAttributeStateAvailable() throws Exception {
        Resources resources = PowerMockito.mock(Resources.class);
        when(mContext.getResources()).thenReturn(resources);
        int result = mPhoneCustomStateConverter.getProjectionIconAttribute(mContext, new int[]{0});
        Assert.assertEquals(0, result);
    }
}