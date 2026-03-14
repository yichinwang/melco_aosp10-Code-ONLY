/**
 * @file      VolumeDataTest.java
 * @brief     This file contains the Junit test cases for VolumeDataTest class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Austin Renitez C
 */

package com.mitsubishielectric.ahu.lib.mediaserviceinterface;

import android.os.Parcel;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.runners.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.anyInt;

/** 
 * @brief Class contains the JUnit test cases for VolumeDataTest class.
 * All the test cases for methods in the VolumeDataTest is included in this class.
 */
@RunWith(MockitoJUnitRunner.class)
public class VolumeDataTest {

    /**
     * Variable is used for instance of VolumeData class.
     */
    private VolumeData mVolumeData;

    /**
     * Mock of Parcel class.
     */
    @Mock
    private Parcel mParcel;

    /**
     * Variable is used for instance of VolumeLevel class.
     */
    private int[] mVolumeLevel = {Constants.INVALID_VALUE, Constants.INVALID_VALUE,
            Constants.INVALID_VALUE, Constants.INVALID_VALUE};

    /**
     * @brief Method for set up testing
     */
    @Before
    public void setUp() {
        mVolumeData = new VolumeData(1, mVolumeLevel, 1);
    }

    /**
     * @brief Method for testing describe content
     */
    @Test
    public void test_describeContents() {
        int result = mVolumeData.describeContents();
        assertEquals(0, result);
    }

    /**
     * @brief Method for testing writing to mParcel.
     */
    @Test
    public void test_writeToParcel() {
        mVolumeData.writeToParcel(mParcel, 1);
        Mockito.verify(mParcel, Mockito.atLeastOnce()).writeInt(anyInt());
    }

    /**
     * @brief Method for testing reading from mParcel.
     */
    @Test
    public void test_readFromParcel() {
        mVolumeData.readFromParcel(mParcel);
        Mockito.verify(mParcel, Mockito.atLeastOnce()).readInt();
    }

    /**
     * @brief Method for testing reading from getVolume.
     */
    @Test
    public void test_getVolume() {
        mVolumeData.setVolume(mVolumeLevel);
        assertEquals(mVolumeLevel, mVolumeData.getVolume());
    }

    /**
     * @brief Method for testing reading from setVolume.
     */
    @Test
    public void test_setVolume() {
        mVolumeLevel[1] = 2;
        mVolumeData.setVolume(mVolumeLevel);
        assertEquals(mVolumeLevel, mVolumeData.getVolume());
    }

    /**
     * @brief Method for testing reading from getCurrentVolumeGroup.
     */
    @Test
    public void test_getCurrentVolumeGroup() {
        mVolumeData.setCurrentVolumeGroup(2);
        assertEquals(2, mVolumeData.getCurrentVolumeGroup());
    }

    /**
     * @brief Method for testing reading from setCurrentVolumeGroup.
     */
    @Test
    public void test_setCurrentVolumeGroup() {
        mVolumeData.setCurrentVolumeGroup(3);
        assertEquals(3, mVolumeData.getCurrentVolumeGroup());
    }

    /**
     * @brief Method for testing reading from getRequestId.
     */
    @Test
    public void test_getRequestId() {
        mVolumeData.setRequestId(2);
        assertEquals(2, mVolumeData.getRequestId());
    }

    /**
     * @brief Method for testing reading from setRequestId.
     */
    @Test
    public void test_setRequestId() {
        mVolumeData.setRequestId(3);
        assertEquals(3, mVolumeData.getRequestId());
    }

    /**
     * @brief Method for testing toString.
     */
    @Test
    public void test_toString() {
        assertNotNull(mVolumeData.toString());
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mVolumeData = null;
    }
}