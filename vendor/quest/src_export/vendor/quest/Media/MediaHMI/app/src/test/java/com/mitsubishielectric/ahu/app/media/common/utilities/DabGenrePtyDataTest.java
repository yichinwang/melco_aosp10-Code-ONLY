/**
 * @file       DabGenrePtyDataTest.java
 * @brief      This file contains test implementation of DabGenrePtyData class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Gokul
 */
package com.mitsubishielectric.ahu.app.media.common.utilities;

import android.os.Parcel;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.assertEquals;

/**
 * @brief Class contains the JUnit test cases for DabGenrePtyDataTest class.
 * All the test cases for methods in the DabGenrePtyDataTest is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({DabGenrePtyDataTest.class})
public class DabGenrePtyDataTest {

    /**
     * Mock of Parcel class.
     */
    private DabGenrePtyData mDabGenrePtyData;

    /**
     * @brief Method for set up testing
     */
    @Before
    public void setUp() {
        mDabGenrePtyData = new DabGenrePtyData(0, "Abc", 0);
    }


    /**
     * @brief Method for testing reading from getVolume.
     */
    @Test
    public void test_getmGenre() {
        assertEquals(0, mDabGenrePtyData.getmGenre());
    }

    /**
     * @brief Method for testing reading from setVolume.
     */
    @Test
    public void test_getmPtyId() {
        assertEquals(0, mDabGenrePtyData.getmPtyId());
    }

    /**
     * @brief Method for testing reading from getCurrentVolumeGroup.
     */
    @Test
    public void test_getmGenreName() {
        assertEquals("Abc", mDabGenrePtyData.getmGenreName());
    }

}
