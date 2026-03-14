/**
 * @file      SettingsConfigTest.java
 * @brief     This file contains the Junit test cases for SettingsConfig class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Resmi T M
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

/** 
 * @brief Class contains the JUnit test cases for SettingsConfig class.
 *        All the test cases for methods in the SettingsConfig is included in this class.
 */
@RunWith(MockitoJUnitRunner.class)
public class SettingsConfigTest {

    private SettingsConfig mSettingsConfig;

    @Mock
    private Parcel mParcel;

    /**
     * @brief Method to initialize mock
     */
    @Before
    public void setup() {
        mSettingsConfig = new SettingsConfig(Constants.SurroundStatus.AVAILABLE);
    }

    /**
     * @brief Method for testing writing to mParcel.
     */
    @Test
    public void test_writeToParcel() {
        mSettingsConfig.writeToParcel(mParcel, 1);
        Mockito.verify(mParcel, Mockito.atLeastOnce()).writeInt(1);
    }

    /**
     * @brief Method for testing reading from mParcel.
     */
    @Test
    public void test_readFromParcel(){
        mSettingsConfig.readFromParcel(mParcel);
        Mockito.verify(mParcel, Mockito.atLeastOnce()).readInt();
    }
    /**
     * @brief Method for testing describe contents.
     */
    @Test
    public void test_describeContents() {
        assertEquals(0, mSettingsConfig.describeContents());
    }

    /**
     * @brief Method for testing getSurroundStatus method.
     */
    @Test
    public void test_getSurroundStatus(){
        assertEquals(1, mSettingsConfig.getSurroundStatus());
    }

    /**
     * @brief Method for testing setSurroundStatus method.
     */
    @Test
    public void test_setSurroundStatus() {
        mSettingsConfig.setSurroundStatus(0);
        assertEquals(0, mSettingsConfig.getSurroundStatus());
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mSettingsConfig = null;
    }
}