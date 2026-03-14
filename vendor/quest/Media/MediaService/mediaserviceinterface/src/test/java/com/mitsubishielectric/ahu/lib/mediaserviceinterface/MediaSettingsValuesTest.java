/**
 * @file      MediaSettingsValuesTest.java
 * @brief     This file contains the Junit test cases for MediaMetaData class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Resmi T M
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

import static org.junit.Assert.*;

/** 
 * @brief Class contains the JUnit test cases for MediaSettingsValues class.
 * All the test cases for methods in the MediaSettingsValues is included in this class.
 */
@RunWith(MockitoJUnitRunner.class)
public class MediaSettingsValuesTest {

    private MediaSettingsValues mMediaSettingsValues;

    @Mock
    private Parcel mParcel;

    /**
     * @brief Method to initialize mock
     */
    @Before
    public void setup() {
        mMediaSettingsValues = new MediaSettingsValues();
    }


    /**
     * @brief Method for testing writing to mParcel.
     */
    @Test
    public void test_writeToParcel() {
        mMediaSettingsValues.writeToParcel(mParcel,1);
        Mockito.verify(mParcel, Mockito.atLeastOnce()).writeInt(0);
    }

    /**
     * @brief Method for testing reading from mParcel.
     */
    @Test
    public void test_readFromParcel() {
        mMediaSettingsValues.readFromParcel(mParcel);
        Mockito.verify(mParcel, Mockito.atLeastOnce()).readInt();
    }

    /**
     * @brief Method for testing describe contents.
     */
    @Test
    public void test_describeContents() {
        assertEquals(0, mMediaSettingsValues.describeContents());
    }

    /**
     * @brief Method for testing getBalance method.
     */
    @Test
    public void test_getBalance() {
        assertEquals(0, mMediaSettingsValues.getBalance());
    }

    /**
     * @brief Method for testing setBalance method.
     */
    @Test
    public void test_setBalance() {
        mMediaSettingsValues.setBalance(1);
        assertEquals(1, mMediaSettingsValues.getBalance());
    }

    /**
     * @brief Method for testing getFade method.
     */
    @Test
    public void test_getFade() {
        assertEquals(0, mMediaSettingsValues.getFade());
    }

    /**
     * @brief Method for testing setFade method.
     */
    @Test
    public void test_setFade() {
        mMediaSettingsValues.setFade(1);
        assertEquals(1, mMediaSettingsValues.getFade());
    }

    /**
     * @brief Method for testing getBass method.
     */
    @Test
    public void test_getBass() {
        assertEquals(0, mMediaSettingsValues.getBass());
    }

    /**
     * @brief Method for testing setBass method.
     */
    @Test
    public void test_setBass() {
        mMediaSettingsValues.setBass(1);
        assertEquals(1, mMediaSettingsValues.getBass());
    }

    /**
     * @brief Method for testing getMiddle method.
     */
    @Test
    public void test_getMiddle() {
        assertEquals(0, mMediaSettingsValues.getMiddle());
    }

    /**
     * @brief Method for testing setMiddle method.
     */
    @Test
    public void test_setMiddle() {
        mMediaSettingsValues.setMiddle(1);
        assertEquals(1, mMediaSettingsValues.getMiddle());
    }

    /**
     * @brief Method for testing getTreble method.
     */
    @Test
    public void test_getTreble() {
        assertEquals(0, mMediaSettingsValues.getTreble());
    }

    /**
     * @brief Method for testing setTreble method.
     */
    @Test
    public void test_setTreble() {
        mMediaSettingsValues.setTreble(1);
        assertEquals(1, mMediaSettingsValues.getTreble());
    }

    /**
     * @brief Method for testing getSurroundSound method.
     */
    @Test
    public void test_getSurroundSound() {
        assertEquals(0, mMediaSettingsValues.getSurroundSound());
    }

    /**
     * @brief Method for testing setSurroundSound method.
     */
    @Test
    public void test_setSurroundSound() {
        mMediaSettingsValues.setSurroundSound(1);
        assertEquals(1, mMediaSettingsValues.getSurroundSound());
    }

    /**
     * @brief Method for testing getSpeedAdjVol method.
     */
    @Test
    public void test_getSpeedAdjVol() {
        assertEquals(0, mMediaSettingsValues.getSpeedAdjVol());
    }

    /**
     * @brief Method for testing setSpeedAdjVol method.
     */
    @Test
    public void test_setSpeedAdjVol() {
        mMediaSettingsValues.setSurroundSound(1);
        assertEquals(1, mMediaSettingsValues.getSurroundSound());
    }

    /**
     * @brief Method for testing getLoudness method.
     */
    @Test
    public void test_getLoudness() {
        assertEquals(0, mMediaSettingsValues.getLoudness());
    }

    /**
     * @brief Method for testing test_setLoudness method.
     */
    @Test
    public void test_setLoudness() {
        mMediaSettingsValues.setLoudness(1);
        assertEquals(1, mMediaSettingsValues.getLoudness());
    }

    /**
     * @brief Method for testing getAuxVolume method.
     */
    @Test
    public void test_getAuxVolume() {
        assertEquals(0, mMediaSettingsValues.getAuxVolume());
    }

    /**
     * @brief Method for testing setAuxVolume method.
     */
    @Test
    public void test_setAuxVolume() {
        mMediaSettingsValues.setAuxVolume(1);
        assertEquals(1, mMediaSettingsValues.getAuxVolume());
    }

    /**
     * @brief Method for testing getAutoPlay method.
     */
    @Test
    public void test_getAutoPlay() {
        assertEquals(0, mMediaSettingsValues.getAutoPlay());
    }

    /**
     * @brief Method for testing setAutoPlay method.
     */
    @Test
    public void test_setAutoPlay() {
        mMediaSettingsValues.setAutoPlay(1);
        assertEquals(1, mMediaSettingsValues.getAutoPlay());
    }

    /**
     * @brief Method for testing getRadioOffWithDoor method.
     */
    @Test
    public void test_getRadioOffWithDoor() {
        assertEquals(0, mMediaSettingsValues.getRadioOffWithDoor());
    }

    /**
     * @brief Method for testing setRadioOffWithDoor method.
     */
    @Test
    public void test_setRadioOffWithDoor() {
        mMediaSettingsValues.setRadioOffWithDoor(1);
        assertEquals(1, mMediaSettingsValues.getRadioOffWithDoor());
    }

    /**
     * @brief Method for testing getVolumeAdjustmentRingtone method.
     */
    @Test
    public void test_getVolumeAdjustmentRingtone() {
        mMediaSettingsValues.setVolumeAdjustmentRingtone(1);
        assertEquals(1, mMediaSettingsValues.getVolumeAdjustmentRingtone());
    }

    /**
     * @brief Method for testing setVolumeAdjustmentRingtone method.
     */
    @Test
    public void test_setVolumeAdjustmentRingtone() {
        mMediaSettingsValues.setVolumeAdjustmentRingtone(1);
        assertEquals(1, mMediaSettingsValues.getVolumeAdjustmentRingtone());
    }


    /**
     * @brief Method for testing getBalancePixelPosition method.
     */
    @Test
    public void test_getBalancePixelPosition() {
        assertEquals(0f, mMediaSettingsValues.getBalancePixelPosition(), 2f);
    }

    /**
     * @brief Method for testing setBalancePixelPosition method.
     */
    @Test
    public void test_setBalancePixelPosition() {
        mMediaSettingsValues.setBalancePixelPosition(2);
        assertEquals(1f, mMediaSettingsValues.getBalancePixelPosition(), 1f);
    }

    /**
     * @brief Method for testing getFadePixelPosition method.
     */
    @Test
    public void test_getFadePixelPosition() {
        assertEquals(0f, mMediaSettingsValues.getFadePixelPosition(), 2f);
    }

    /**
     * @brief Method for testing setFadePixelPosition method.
     */
    @Test
    public void test_setFadePixelPosition() {
        mMediaSettingsValues.setFadePixelPosition(2);
        assertEquals(1f, mMediaSettingsValues.getFadePixelPosition(), 1f);
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mMediaSettingsValues = null;
    }
}