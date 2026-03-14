/**
 * @file EqualizerValuesTest.java
 * @brief This file contains the Junit test cases for EqualizerValues class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Lincy Babu
 */

package com.mitsubishielectric.ahu.lib.mediaserviceinterface;

import android.os.Parcel;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.runners.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;

/** 
 * @brief Class contains the JUnit test cases for EqualizerValues class.
 * All the test cases for methods in the EqualizerValues is included in this class.
 */
@RunWith(MockitoJUnitRunner.class)
public class EqualizerValuesTest {

    /**
     * Member variable for keeping the instance of EqualizerValues
     */
    private EqualizerValues mEqualizerValues;

    /**
     * Variable for holding mock instance of Parcel
     */
    @Mock
    private Parcel mParcel;

    /**
     * @brief Method for set up testing
     */
    @Before
    public void setup() {
        mEqualizerValues = new EqualizerValues(0, 0, 0);
    }

    /**
     * @brief Method for testing describe content
     */
    @Test
    public void test_describeContents() {
        int result = mEqualizerValues.describeContents();
        assertEquals(0, result);
    }

    /**
     * @brief Method for testing writing to mParcel.
     */
    @Test
    public void test_writeToParcel() {
        mEqualizerValues.writeToParcel(mParcel, 1);
        Mockito.verify(mParcel, Mockito.atLeastOnce()).writeInt(anyInt());
    }

    /**
     * @brief Method for testing reading from mParcel.
     */
    @Test
    public void test_readFromParcel() {
        mEqualizerValues.readFromParcel(mParcel);
        Mockito.verify(mParcel, Mockito.atLeastOnce()).readInt();
    }

    /**
     * @brief Method for get Bass
     */
    @Test
    public void test_getBass() {
        mEqualizerValues.setBass(1);
        int result = mEqualizerValues.getBass();
        assertEquals(1, result);
    }

    /**
     * @brief Method for set Bass
     */
    @Test
    public void test_setBass() {
        mEqualizerValues.setBass(2);
        assertEquals(2, mEqualizerValues.getBass());
    }

    /**
     * @brief Method for get Middle
     */
    @Test
    public void test_getMiddle() {
        mEqualizerValues.setMiddle(1);
        int result = mEqualizerValues.getMiddle();
        assertEquals(1, result);
    }

    /**
     * @brief Method for set Middle
     */
    @Test
    public void test_setMiddle() {
        mEqualizerValues.setMiddle(2);
        assertEquals(2, mEqualizerValues.getMiddle());
    }

    /**
     * @brief Method for get Treble
     */
    @Test
    public void test_getTreble() {
        mEqualizerValues.setTreble(1);
        int result = mEqualizerValues.getTreble();
        assertEquals(1, result);
    }

    /**
     * @brief Method for set Treble
     */
    @Test
    public void test_setTreble() {
        mEqualizerValues.setTreble(2);
        assertEquals(2, mEqualizerValues.getTreble());
    }

    /**
     * @brief Method called when releasing an object.
     */
    @After
    public void releaseObj() {
        mEqualizerValues = null;
    }
}
