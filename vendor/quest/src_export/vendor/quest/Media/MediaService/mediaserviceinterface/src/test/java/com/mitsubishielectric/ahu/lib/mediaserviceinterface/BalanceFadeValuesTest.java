/**
 * @file BalanceFadeValuesTest.java
 * @brief This file contains the Junit test cases for BalanceFadeValues class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Resmi T M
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

/**
 *  
 * @brief Class contains the JUnit test cases for BalanceFadeValues class.
 * All the test cases for methods in the BalanceFadeValues is included in this class.
 */
@RunWith(MockitoJUnitRunner.class)
public class BalanceFadeValuesTest {

    /**
     * instance of BalanceFadeValues
     */
    private BalanceFadeValues mBalanceFadeValues;

    /**
     * Member variable for storing Parcel.
     */
    @Mock
    private Parcel mParcel;

    /**
     * @brief Method to initialize mock
     */
    @Before
    public void setup() {
        mBalanceFadeValues = new BalanceFadeValues(1, 1, 1, 1f, 1f);
    }

    /**
     * @brief Method for testing writing to mParcel.
     */
    @Test
    public void test_writeToParcel() {
        mBalanceFadeValues.writeToParcel(mParcel, 1);
        Mockito.verify(mParcel, Mockito.atLeastOnce()).writeInt(1);
    }

    /**
     * @brief Method for testing reading from mParcel.
     */
    @Test
    public void test_readFromParcel() {
        mBalanceFadeValues.readFromParcel(mParcel);
        Mockito.verify(mParcel, Mockito.atLeastOnce()).readInt();
    }

    /**
     * @brief Method for testing describe contents.
     */
    @Test
    public void test_describeContents() {
        assertEquals(0, mBalanceFadeValues.describeContents());
    }

    /**
     * @brief Method for testing getKeyEvent method.
     */
    @Test
    public void test_getKeyEvent() {
        assertEquals(1, mBalanceFadeValues.getKeyEvent());
    }

    /**
     * @brief Method for testing setKeyEvent method.
     */
    @Test
    public void test_setKeyEvent() {
        mBalanceFadeValues.setKeyEvent(0);
        assertEquals(0, mBalanceFadeValues.getKeyEvent());
    }

    /**
     * @brief Method for testing getBalance method
     */
    @Test
    public void test_getBalance() {
        assertEquals(1, mBalanceFadeValues.getBalance());
    }

    /**
     * @brief Method for testing setBalance method.
     */
    @Test
    public void test_setBalance() {
        mBalanceFadeValues.setBalance(0);
        assertEquals(0, mBalanceFadeValues.getBalance());
    }

    /**
     * @brief Method for testing getFade method.
     */
    @Test
    public void test_getFade() {
        assertEquals(1, mBalanceFadeValues.getFade());
    }

    /**
     * @brief Method for testing setFade method.
     */
    @Test
    public void test_setFade() {
        mBalanceFadeValues.setFade(0);
        assertEquals(0, mBalanceFadeValues.getFade());
    }

    /**
     * @brief Method for testing getBalancePixelPosition method.
     */
    @Test
    public void test_getBalancePixelPosition() {
        assertEquals(2f, mBalanceFadeValues.getBalancePixelPosition(), 1f);
    }

    /**
     * @brief Method for testing setBalancePixelPosition method.
     */
    @Test
    public void test_setBalancePixelPosition() {
        mBalanceFadeValues.setBalancePixelPosition(2f);
        assertEquals(4f, mBalanceFadeValues.getBalancePixelPosition(), 2f);
    }

    /**
     * @brief Method for testing getFadePixelPosition method.
     */
    @Test
    public void test_getFadePixelPosition() {
        assertEquals(2, mBalanceFadeValues.getFadePixelPosition(), 1);
    }

    /**
     * @brief Method for testing setFadePixelPosition method.
     */
    @Test
    public void test_setFadePixelPosition() {
        mBalanceFadeValues.setFadePixelPosition(2);
        assertEquals(4, mBalanceFadeValues.getFadePixelPosition(), 2);
    }

    /**
     * @brief Method called when releasing an object.
     */
    @After
    public void releaseObj() {
        mBalanceFadeValues = null;
    }
}