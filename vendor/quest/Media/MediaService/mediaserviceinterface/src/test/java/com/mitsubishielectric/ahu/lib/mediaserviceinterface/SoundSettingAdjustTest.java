/**
 * @file      SoundSettingAdjustTest.java
 * @brief     This file contains the Junit test cases for SoundSettingAdjust class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Lincy Babu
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
 * @brief Class contains the JUnit test cases for SoundSettingAdjust class.
 * All the test cases for methods in the SoundSettingAdjust is included in this class.
 */
@RunWith(MockitoJUnitRunner.class)
public class SoundSettingAdjustTest {

    private SoundSettingAdjust mSoundSettingAdjust;

    @Mock
    private Parcel mParcel;

    /**
     * @brief Method for set up testing
     */
    @Before
    public void test_setup(){
        mSoundSettingAdjust = new SoundSettingAdjust(0,0);
    }

    /**
     * @brief Method for testing describe content
     */
    @Test
    public void test_describeContents() {
        int result = mSoundSettingAdjust.describeContents();
        assertEquals(0, result);
    }

    /**
     * @brief Method for testing writing to mParcel.
     */
    @Test
    public void test_writeToParcel() {
        mSoundSettingAdjust.writeToParcel(mParcel, 1);
        Mockito.verify(mParcel, Mockito.atLeastOnce()).writeInt(anyInt());
    }

    /**
     * @brief Method for testing reading from mParcel.
     */
    @Test
    public void test_readFromParcel() {
        mSoundSettingAdjust.readFromParcel(mParcel);
        Mockito.verify(mParcel, Mockito.atLeastOnce()).readInt();
    }

    /**
     * @brief Method for get KeyEvent
     */
    @Test
    public void test_getKeyEvent() {
        mSoundSettingAdjust.setKeyEvent(1);
        int result = mSoundSettingAdjust.getKeyEvent();
        assertEquals(1, result);
    }

    /**
     * @brief Method for set KeyEvent
     */
    @Test
    public void test_setKeyEvent() {
        mSoundSettingAdjust.setKeyEvent(2);
        assertEquals(2, mSoundSettingAdjust.getKeyEvent());
    }

    /**
     * @brief Method for get Value
     */
    @Test
    public void test_getValue() {
        mSoundSettingAdjust.setValue(1);
        int result = mSoundSettingAdjust.getValue();
        assertEquals(1, result);
    }

    /**
     * @brief Method for set Value
     */
    @Test
    public void test_setValue() {
        mSoundSettingAdjust.setValue(2);
        assertEquals(2, mSoundSettingAdjust.getValue());
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mSoundSettingAdjust = null;
    }
}