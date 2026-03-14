/**
 * @file        AntiTheftResponseStructureTest.java
 * @brief       Test case for AntiTheftResponseStructure.class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Ashwini suresh k
 */
package com.mitsubishielectric.ahu.app.antitheft.data.cpucom;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
/**
 * @brief Test class for AntiTheftResponseStructure.class
 */
public class AntiTheftResponseStructureTest {

    /**
     * Instance of AntiTheftResponseStructure
     */
    @InjectMocks
    AntiTheftResponseStructure mAntiTheftResponseStructure;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        byte[] data = {(byte) 0x30, (byte) 0x31, (byte) 0x32, (byte) 0x33};

        MockitoAnnotations.initMocks(this);
        mAntiTheftResponseStructure = new AntiTheftResponseStructure(data);
    }

    /**
     * @brief Method to test getResult
     */
    @Test
    public void test_getResult() {
        mAntiTheftResponseStructure.getResult();
    }

    /**
     * @brief Method to test getRemainingTime
     */
    @Test
    public void test_getRemainingTime() {
        mAntiTheftResponseStructure.getRemainingTime();
    }

    /**
     * @brief Method to test getStatus
     */
    @Test
    public void test_getStatus() {
        mAntiTheftResponseStructure.getStatus();
    }

}
