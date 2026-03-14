/**
 * @file       HvacCacheTest.java
 * @brief      This file contains the Junit test cases for HvacCache class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suvindas E
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant;

import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.HvacFormatter;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Test for HvacService class.
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "android.*","androidx.*", "org.powermock.*"})
@PrepareForTest({HvacFormatter.class})
public class HvacCacheTest {

    @Rule
    public PowerMockRule powerMockRule = new PowerMockRule();

    /**
     * Variable to store object of HvacCache
     */
    HvacCache hvacCache;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        hvacCache =  HvacCache.getInstance();
    }

    /**
     * @brief Method to test getInstance
     */
    @Test
    public void testGetInstance() throws Exception {
        HvacCache result = HvacCache.getInstance();
        Assert.assertEquals(hvacCache, result);
    }

    /**
     * @brief Method to test hvacFeatureMapConstant
     */
    @Test
    public void testHvacFeatureMapConstant() throws Exception {
        LinkedHashMap<Integer, Integer> mCacheMap = new LinkedHashMap<>();
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.AIR_CONDITION, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.MAX_AIR_CONDITION, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.SYNC, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.FRONT_DEFROST, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_DEFROST, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.MAX_DEFROST, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.RECIRCULATION, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_WINDSHIELD, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_PANEL, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_FLOOR, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.FT_HVAC_MD_STAT, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.TEMP_UNIT, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_MODE_PRESS_FRONT, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_MODE_PRESS_REAR, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_PANEL, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_FLOOR, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_BILVI, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_MIX, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_DEFROST, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_WINDSHIELD, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_CONTROL, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_INCREASE, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_DECREASE, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_SELECT, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_CONTROL, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_INCREASE, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_DECREASE, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_SELECT, HvacServiceConstants
                .INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.FRONT_TEMPERATURE,
                HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.FRONT_TEMPERATURE_INCREASE,
                HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.FRONT_TEMPERATURE_DECREASE,
                HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.FRONT_TEMPERATURE_SELECT,
                HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_TEMPERATURE,
                HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_TEMPERATURE_INCREASE,
                HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_TEMPERATURE_DECREASE,
                HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_TEMPERATURE_SELECT,
                HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_MODE,
                HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_LEFT_TEMP_CTRL,
                HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_RIGHT_TEMP_CTRL,
                HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.TEMP_WORKING_CONDITION,
                HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_MODE_PANEL,
                HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_MODE_FLOOR,
                HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_LOCK,
                HvacServiceConstants.INITIAL_VALUE);
        mCacheMap.put(HvacServiceInterfaceConstants.FeatureKind.REAR_SYNC,
                HvacServiceConstants.INITIAL_VALUE);
        Method method=hvacCache.getClass().getDeclaredMethod("hvacFeatureMapConstant");
        method.setAccessible(true);

        method.invoke(hvacCache);

    }
}

