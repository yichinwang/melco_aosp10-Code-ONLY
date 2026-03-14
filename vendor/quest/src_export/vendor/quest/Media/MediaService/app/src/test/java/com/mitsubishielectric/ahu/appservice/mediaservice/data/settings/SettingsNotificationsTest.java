/**
 * @file        SettingsNotificationsTest.java
 * @brief       This file contains the Junit test cases for SettingsNotifications class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Shaik Adeem Farhan
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.settings;

import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VolumeData;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.runners.MockitoJUnitRunner;

import android.os.Handler;
import android.os.Message;

import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;

/**
 * @brief Class contains the JUnit test cases for SettingsNotifications class.
 */
@RunWith(MockitoJUnitRunner.class)
public class SettingsNotificationsTest {

    /**
     * Member variable for keeping the instance of SettingsNotifications
     */
    private SettingsNotifications mSettingsNotifications;

    /**
     * Mock for handler
     */
    @Mock
    private Handler mHandler;

    /**
     * Mock for message
     */
    @Mock
    private Message mMessage;

    /**
     * Mock for Volume data
     */
    @Mock
    VolumeData mVolumeData;

    /**
     * @brief Method that sets up mSettingsNotification class for test
     */
    @Before
    public void setUp(){
        mSettingsNotifications = new SettingsNotifications(mHandler);
    }

    /**
     * @brief Method that tests notifyBalanceFadeStatus method
     */
    @Test
    public void notifyBalanceFadeStatus() {
        BalanceFadeValues balanceFadeValues =
                new BalanceFadeValues(1, 1, 1, 1f, 1f);
        Mockito.when(mHandler.obtainMessage(anyInt(), any(BalanceFadeValues.class))).
                thenReturn(mMessage);
        mSettingsNotifications.notifyBalanceFadeStatus(balanceFadeValues);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(any(Message.class));
    }

    /**
     * @brief Method to test notifySurroundSoundStatus method
     */
    @Test
    public void test_notifySurroundSoundStatus() {
        mSettingsNotifications.notifySurroundSoundStatus(
                Constants.SettingsStatus.SETTINGS_STATUS_OFF);
        Mockito.verify(mHandler, atLeastOnce()).sendMessage(mHandler.obtainMessage(Constants.SettingsAidlTags.SURROUND_SOUND_STATUS,
                Constants.SettingsStatus.SETTINGS_STATUS_OFF));
    }

    /**
     * @brief Method to test notifySpeedAdjustedVolStatus method
     */
    @Test
    public void test_notifySpeedAdjustedVolStatus() {
        mSettingsNotifications.notifySpeedAdjustedVolStatus(
                Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_OFF);
        Mockito.verify(mHandler, atLeastOnce()).sendMessage(mHandler.obtainMessage(Constants.SettingsAidlTags.SPEED_ADJUSTED_VOL_STATUS,
                Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_OFF));
    }

    /**
     * @brief Method that tests notifyEqualizerStatus method
     */
    @Test
    public void notifyEqualizerStatus() {
        EqualizerValues equalizerValues = new EqualizerValues(1, 1,  1);
        mSettingsNotifications.notifyEqualizerStatus(equalizerValues);
        Mockito.verify(mHandler, atLeastOnce()).sendMessage(mHandler.obtainMessage(Constants.SettingsAidlTags.EQUALIZER_STATUS, equalizerValues));
    }

    /**
     * @brief Method that tests notifyAuxVolOffsetStatus method
     */
    @Test
    public void notifyAuxVolOffsetStatus() {
        mSettingsNotifications.notifyAuxVolOffsetStatus(1);
        Mockito.verify(mHandler, atLeastOnce()).sendMessage(mHandler.obtainMessage(Constants.SettingsAidlTags.AUX_VOLUME_OFFSET_STATUS,
                Constants.SettingsStatus.SETTINGS_STATUS_ON));
    }

    /**
     * @brief Method to test notifyAutoPlayStatus method
     */
    @Test
    public void test_notifyAutoPlayStatus(){
        mSettingsNotifications.notifyAutoPlayStatus(1);
        Mockito.verify(mHandler, atLeastOnce()).sendMessage(mHandler.obtainMessage(Constants.SettingsAidlTags.AUTO_PLAY_STATUS, Constants.AutoPlayStatus.AUTO_PLAY_ON));
    }

    /**
     * @brief Method to test notifyAutoRadioStatus method
     */
    @Test
    public void test_notifyAutoRadioStatus(){
        mSettingsNotifications.notifyAutoOnRadioStatus(Constants.AutoRadioStatus.AUTO_RADIO_ON);
        Mockito.verify(mHandler, atLeastOnce()).sendMessage(mHandler.obtainMessage(Constants.SettingsAidlTags.AUTO_ON_RADIO_STATUS, Constants.AutoRadioStatus.AUTO_RADIO_ON));
    }

    /**
     * @brief Method to test notifyLoudnessStatus method
     */
    @Test
    public void test_notifyLoudnessStatus() {
        mSettingsNotifications.notifyLoudnessStatus(Constants.LoudnessStatus.LOUDNESS_SETTING_ON);
        Mockito.verify(mHandler, atLeastOnce()).sendMessage(mHandler.obtainMessage(Constants.SettingsAidlTags.LOUDNESS_SETTINGS, Constants.LoudnessStatus.LOUDNESS_SETTING_ON));
    }

    /**
     * @brief Method to test notifyRadioOffWithDoorStatus method
     */
    @Test
    public void test_notifyRadioOffWithDoorStatus(){
        mSettingsNotifications.notifyRadioOffWithDoorStatus(1);
        Mockito.verify(mHandler, atLeastOnce()).sendMessage(mHandler.obtainMessage(Constants.SettingsAidlTags.RADIO_OFF_DOOR_STATUS,
                Constants.RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_ON));
    }

    /**
     * @brief Method to test notifyAllVolumeData method
     */
    @Test
    public void test_notifyAllVolumeData(){
        mSettingsNotifications.notifyAllVolumeData(mVolumeData);
        Mockito.verify(mHandler, atLeastOnce()).sendMessage(mHandler.obtainMessage(Constants.SettingsAidlTags.ALL_VOLUME_LEVEL,
                mVolumeData));
    }

    /**
     * @brief Method to test notifyAllVolumeData method
     */
    @Test
    public void test_onSurroundSoundAvailabilityChange(){
        mSettingsNotifications.onSurroundSoundAvailabilityChange(true);
        Mockito.verify(mHandler, atLeastOnce()).sendMessage(
                mHandler.obtainMessage(Constants.SettingsAidlTags.SURROUND_SOUND_AVAILABILITY_CHANGE,
                true));
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mSettingsNotifications = null;
    }
}