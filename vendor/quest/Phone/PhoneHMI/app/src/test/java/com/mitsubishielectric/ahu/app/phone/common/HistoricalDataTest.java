/**
 * @file      HistoricalDataTest.java
 * @brief     Test class for HistoricalData class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Prabeesh P
 */
package com.mitsubishielectric.ahu.app.phone.common;

import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBaseModel;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.HashMap;

import static org.mockito.Mockito.*;
@Config(manifest = Config.NONE)
@RunWith(PowerMockRunner.class)
public class HistoricalDataTest {

    /**
     * Instance of HistoricalData class.
     */
    @InjectMocks
    private HistoricalData mHistoricalData;

    /**
     * Instance of HashMap
     */
    @Mock
    HashMap<String, Object> sHistoricalDataMap;

    /**
     * @brief method used to set all object
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Test function used to test setHistoricalDataMap
     */
    @Test
    public void test_setHistoricalDataMap() throws Exception {
        mHistoricalData.setHistoricalDataMap("hello", sHistoricalDataMap);
    }

    /**
     * @brief Test function used to test clearHistoricalDataMap
     */
    @Test
    public void test_clearHistoricalDataMap() throws Exception {
        mHistoricalData.clearHistoricalDataMap();
    }

    /**
     * @brief Test function used to test getHistoricalDataMap
     */
    @Test
    public void test_getHistoricalDataMap() throws Exception {
        mHistoricalData.getHistoricalDataMap();
    }
}