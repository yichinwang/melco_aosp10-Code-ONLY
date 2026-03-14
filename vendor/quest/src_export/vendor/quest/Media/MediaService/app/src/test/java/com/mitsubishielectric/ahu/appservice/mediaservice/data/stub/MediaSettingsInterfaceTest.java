/**
 * @file        MediaSettingsInterfaceTest.java
 * @brief       This file contains the Junit test cases for MediaSettingsInterface class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Shaik Adeem Farhan
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.stub;

import android.os.RemoteException;

import androidx.annotation.IntRange;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.settings.MediaSettingsManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.MediaSettingsValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SoundSettingAdjust;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VolumeData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.util.HashMap;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Class contains the JUnit test cases for MediaSettingsInterface class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class MediaSettingsInterfaceTest {

    /**
     * Variable to hold MediaSettingsInterface object
     */
    private MediaSettingsInterface mMediaSettingsInterface;

    /**
     * Mock for MediaSettingsManager
     */
    @Mock
    private MediaSettingsManager mMediaSettingsManager;

    /**
     * Mock for EqualizerValues
     */
    @Mock
    private EqualizerValues mEqualizerValues;

    /**
     * Mock for BalanceFadeValues
     */
    @Mock
    private BalanceFadeValues mBalanceFadeValues;

    /**
     * Mock for VolumeData
     */
    @Mock
    private VolumeData mVolumeData;

    /**
     * Member variable to store media settings value used in interface
     */
    @Mock
    private MediaSettingsValues mMediaSettingsValues;

    /**
     * @brief Method to be called before a test case
     * @throws Exception: Handle unhandled exception
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mMediaSettingsInterface = new MediaSettingsInterface();
        Field mediaSettingsManagerField = mMediaSettingsInterface.getClass().getDeclaredField("mMediaSettingsManager");
        mediaSettingsManagerField.setAccessible(true);
        mediaSettingsManagerField.set(mMediaSettingsInterface, mMediaSettingsManager);
    }

    /**
     * @brief Method to test setBalanceFadeSettings call.
     */
    @Test
    public void test_setBalanceFadeSettings() throws RemoteException {
        BalanceFadeValues balanceFadeValues = new BalanceFadeValues(1, 1, 1, 1f, 1f);
        mMediaSettingsInterface.setBalanceFadeSettings(balanceFadeValues);
        Mockito.verify(mMediaSettingsManager, Mockito.atLeastOnce()).
                setBalanceFadeValues(any(BalanceFadeValues.class));
    }

    /**
     * @brief Method to test getBalanceFadeSettings call.
     */
    @Test
    public void test_getBalanceFadeSettings() throws RemoteException {
        Mockito.when(mMediaSettingsManager.getBalanceFadeValues()).thenReturn(mBalanceFadeValues);
        assertEquals(mBalanceFadeValues, mMediaSettingsInterface.getBalanceFadeSettings());
    }

    /**
     * @brief Method to test setSurroundSoundSettings.
     * @return RemoteException: Handles unHandled RemoteException
     */
    @Test
    public void test_setSurroundSoundSettings() throws RemoteException {
        mMediaSettingsInterface.setSurroundSoundSettings(
                Constants.SettingsStatus.SETTINGS_STATUS_OFF);
        Mockito.verify(mMediaSettingsManager, atLeastOnce()).setSurroundSoundSettings
                (Constants.SettingsStatus.SETTINGS_STATUS_OFF);
    }

    /**
     * @brief Method to test getSurroundSoundSettings.
     * @return RemoteException: Handles unhandled RemoteException
     */
    @Test
    public void test_getSurroundSoundSettings() throws RemoteException {
        Mockito.when(mMediaSettingsManager.getSurroundSoundSettings()).thenReturn(
                Constants.SettingsStatus.SETTINGS_STATUS_OFF);
        assertEquals(Constants.SettingsStatus.SETTINGS_STATUS_OFF,
                mMediaSettingsInterface.getSurroundSoundSettings());
    }

    /**
     * @brief Method to test setSpeedAdjustedVolumeSettings
     * @return RemoteException: Handles unHandled RemoteException
     */
    @Test
    public void test_setSpeedAdjustedVolumeSettings() throws Exception {
        mMediaSettingsInterface.setSpeedAdjustedVolumeSettings(
                Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_OFF);
        verify(mMediaSettingsManager, atLeastOnce()).setSpeedAdjustedVolumeSettings
                (Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_OFF);
    }

    /**
     * @brief Method to test getSpeedAdjustedVolumeSettings
     * @return RemoteException: Handles unhandled RemoteException
     */
    @Test
    public void test_getSpeedAdjustedVolumeSettings() throws RemoteException {
        Mockito.when(mMediaSettingsManager.getSpeedAdjustedVolumeSettings()).thenReturn(
                Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_OFF);
        assertEquals(Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_OFF,
                mMediaSettingsInterface.getSpeedAdjustedVolumeSettings());
    }

    /**
     * @brief Method to test setEqualizerBassSettings
     * @return RemoteException: Handles unHandled RemoteException
     */
    @Test
    public void test_setEqualizerBassSettings() throws RemoteException {
        SoundSettingAdjust soundSettingAdjust = new SoundSettingAdjust(2, 3);
        mMediaSettingsInterface.setEqualizerBassSettings(soundSettingAdjust);
        Mockito.verify(mMediaSettingsManager, atLeastOnce()).
                setEqualizerBass(any(SoundSettingAdjust.class));
    }

    /**
     * @brief Method to test setEqualizerMiddleSettings
     * @return RemoteException: Handles unHandled RemoteException
     */
    @Test
    public void test_setEqualizerMiddleSettings() throws RemoteException {
        SoundSettingAdjust soundSettingAdjust = new SoundSettingAdjust(2, 3);
        mMediaSettingsInterface.setEqualizerMiddleSettings(soundSettingAdjust);
        Mockito.verify(mMediaSettingsManager, atLeastOnce()).
                setEqualizerMiddle(any(SoundSettingAdjust.class));
    }

    /**
     * @brief Method to test setEqualizerTrebleSettings
     * @return RemoteException: Handles unHandled RemoteException
     */
    @Test
    public void test_setEqualizerTrebleSettings() throws RemoteException {
        SoundSettingAdjust soundSettingAdjust = new SoundSettingAdjust(2, 3);
        mMediaSettingsInterface.setEqualizerTrebleSettings(soundSettingAdjust);
        Mockito.verify(mMediaSettingsManager, atLeastOnce()).
                setEqualizerTreble(any(SoundSettingAdjust.class));
    }

    /**
     * @brief Method to test getEqualizerSettings
     * @return RemoteException: Handles unhandled RemoteException
     */
    @Test
    public void test_getEqualizerSettings() throws RemoteException {
        Mockito.when(mMediaSettingsManager.getEqualizerValues()).thenReturn(mEqualizerValues);
        assertEquals(mEqualizerValues, mMediaSettingsInterface.getEqualizerSettings());
    }

    /**
     * @brief Method to test setAuxVolumeOffsetSettings
     * @return RemoteException: Handles unHandled RemoteException
     */
    @Test
    public void test_setAuxVolumeOffsetSettings() throws RemoteException {
        SoundSettingAdjust soundSettingAdjust = new SoundSettingAdjust(2, 3);
        mMediaSettingsInterface.setAuxVolumeOffsetSettings(soundSettingAdjust);
        Mockito.verify(mMediaSettingsManager, atLeastOnce()).
                setAuxVolumeOffset(any(SoundSettingAdjust.class));
    }

    /**
     * @brief Method to test getAuxVolumeOffsetSettings
     * @return RemoteException: Handles unhandled RemoteException
     */
    @Test
    public void test_getAuxVolumeOffsetSettings() throws RemoteException {
        Mockito.when(mMediaSettingsManager.getAuxVolumeOffset()).thenReturn(1);
        assertEquals(1, mMediaSettingsInterface.getAuxVolumeOffsetSettings());
    }

    /**
     * @brief Method to test setAutoPlaySettings
     * @return RemoteException: Handles unHandled RemoteException
     */
    @Test
    public void test_setAutoPlaySettings() throws RemoteException {
        mMediaSettingsInterface.setAutoPlaySettings(
                Constants.AutoPlayStatus.AUTO_PLAY_ON);
        Mockito.verify(mMediaSettingsManager, atLeastOnce()).setAutoPlaySettings(
                Constants.AutoPlayStatus.AUTO_PLAY_ON);
    }

    /**
     * @brief Method to test getAutoPlaySettings
     * @return RemoteException: Handles unhandled RemoteException
     */
    @Test
    public void test_getAutoPlaySettings() throws RemoteException {
        Mockito.when(mMediaSettingsManager.getAutoPlaySettings()).thenReturn(
                Constants.AutoPlayStatus.AUTO_PLAY_ON);
        assertEquals(Constants.AutoPlayStatus.AUTO_PLAY_ON,
                mMediaSettingsInterface.getAutoPlaySettings());
    }

    /**
     * @brief Method to test setAutoOnRadioSettings
     * @return RemoteException: Handles unHandled RemoteException
     */
    @Test
    public void test_setAutoOnRadioSettings() throws RemoteException {
        mMediaSettingsInterface.setAutoOnRadioSettings(
                Constants.AutoRadioStatus.AUTO_RADIO_ON);
        Mockito.verify(mMediaSettingsManager, atLeastOnce()).setAutoOnRadioSettings(
                Constants.AutoRadioStatus.AUTO_RADIO_ON);
    }

    /**
     * @brief Method to test getAutoOnRadioSettings
     * @return RemoteException: Handles unhandled RemoteException
     */
    @Test
    public void test_getAutoOnRadioSettings() throws RemoteException {
        Mockito.when(mMediaSettingsManager.getAutoOnRadioSettings()).thenReturn(
                Constants.AutoRadioStatus.AUTO_RADIO_ON);
        assertEquals(Constants.AutoRadioStatus.AUTO_RADIO_ON,
                mMediaSettingsInterface.getAutoOnRadioSettings());
    }

    /**
     * @brief Testcase for test_getLoudnessSettings method
     */
    @Test
    public void test_getLoudnessSettings() throws RemoteException {
        Mockito.when(mMediaSettingsManager.getLoudnessSettings()).thenReturn(1);
        assertEquals(1,
                mMediaSettingsInterface.getLoudnessSettings());
    }

    /**
     * @brief Testcase for test_getCurrentSettings method
     */
    @Test
    public void test_getCurrentSettings() throws RemoteException {
        Mockito.when(mMediaSettingsManager.getCurrentSettings()).thenReturn(
                mMediaSettingsValues);
        assertEquals(mMediaSettingsValues,
                mMediaSettingsInterface.getCurrentSettings());
    }

    /**
     * @brief Testcase for test_getVolumeAdjustmentFeatures method
     */
    @Test
    public void test_getVolumeAdjustmentFeatures() throws RemoteException {
        Mockito.when(mMediaSettingsManager.getVolumeAdjustmentFeatures(AudioModeManager.VOLUME_GROUP_ENTERTAINMENT)).thenReturn(
                10);
        assertEquals(10,
                mMediaSettingsInterface.getVolumeAdjustmentFeatures(AudioModeManager.VOLUME_GROUP_ENTERTAINMENT));
    }

    /**
     * @brief Method to test setRadioOffWithDoorSettings
     * @return RemoteException: Handles unHandled RemoteException
     */
    @Test
    public void test_setRadioOffWithDoorSettings() throws RemoteException {
        mMediaSettingsInterface.setRadioOffWithDoorSettings(
                Constants.RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_OFF);
        Mockito.verify(mMediaSettingsManager, atLeastOnce()).setRadioOffWithDoorSettings(
                Constants.RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_OFF);
    }

    /**
     * @brief Testcase for test_setLoudnessSettings_ON method
     */
    @Test
    public void test_setLoudnessSettings_ON() {
        mMediaSettingsManager.setLoudnessSettings(Constants.LoudnessStatus.LOUDNESS_SETTING_ON);
        verify(mMediaSettingsManager, atLeastOnce())
                .setLoudnessSettings(Constants.LoudnessStatus.LOUDNESS_SETTING_ON);
    }

    /**
     * @brief Testcase for test_setLoudnessSettings_OFF method
     */
    @Test
    public void test_setLoudnessSettings_OFF() {
        mMediaSettingsManager.setLoudnessSettings(Constants.LoudnessStatus.LOUDNESS_SETTING_OFF);
        verify(mMediaSettingsManager, atLeastOnce())
                .setLoudnessSettings(Constants.LoudnessStatus.LOUDNESS_SETTING_OFF);
    }


    /**
     * @brief Method to test getRadioOffWithDoorSettings
     * @return RemoteException: Handles unhandled RemoteException
     */
    @Test
    public void test_getRadioOffWithDoorSettings() throws RemoteException {
        Mockito.when(mMediaSettingsManager.getRadioOffWithDoorSettings()).thenReturn(
                Constants.RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_OFF);
        assertEquals(Constants.RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_OFF,
                mMediaSettingsInterface.getRadioOffWithDoorSettings());
    }

    /**
     * @brief Method to test getAllVolumeLevel
     * @exception RemoteException: Handles unhandled RemoteException
     */
    @Test
    public void test_getAllVolumeLevel() throws RemoteException {
        mMediaSettingsInterface.getAllVolumeLevel(Constants.VolumeRequest.REQ_KNOB_VOL_CHANGE);
        Mockito.verify(mMediaSettingsManager, atLeastOnce()).getAllVolumeLevel(Constants.VolumeRequest.REQ_KNOB_VOL_CHANGE);
    }

    /**
     * @brief Method to test setVolumeGroupVolLevel
     * @exception RemoteException: Handles unhandled RemoteException
     */
    @Test
    public void test_setVolumeGroupVolLevel() throws RemoteException {
        mMediaSettingsInterface.setVolumeGroupVolLevel(mVolumeData);
        Mockito.verify(mMediaSettingsManager, atLeastOnce()).setVolumeGroupVolLevel(mVolumeData);
    }

    /**
     * @brief Testcase for test_getSettingsPresence method
     */
    @Test
    public void test_getSettingsPresence() throws RemoteException {
        mMediaSettingsInterface.getSettingsPresence();
        Mockito.verify(mMediaSettingsManager, atLeastOnce()).getSettingsPresence();
    }

    /**
     * @brief Testcase for test_getSettingsConfig method
     */
    @Test
    public void test_getSettingsConfig() throws RemoteException {
        Mockito.when(mMediaSettingsInterface.getSettingsConfig()).thenReturn(null);
    }

    /**
     * @brief Testcase for test_isSettingAbsent method
     */
    @Test
    public void test_isSettingAbsent() throws RemoteException {
        mMediaSettingsInterface.isSettingAbsent(1);
    }

    /**
     * @brief Testcase for test_setFadePixelPosition method
     */
    @Test
    public void test_setFadePixelPosition() throws RemoteException {
        mMediaSettingsInterface.setFadePixelPosition(1);
    }

    /**
     * @brief Testcase for test_setBalancePixelPosition method
     */
    @Test
    public void test_setBalancePixelPosition() throws RemoteException {
        mMediaSettingsInterface.setBalancePixelPosition(1);
    }

    /**
     * @brief Testcase for test_setFadeSettings method
     */
    @Test
    public void test_setFadeSettings() throws RemoteException {
        mMediaSettingsInterface.setFadeSettings(1);
    }

    /**
     * @brief Testcase for test_setBalanceSettings method
     */
    @Test
    public void test_setBalanceSettings() throws RemoteException {
        mMediaSettingsInterface.setBalanceSettings(1);
    }

    /**
     * @brief Testcase for test_setLoudnessSettings method
     */
    @Test
    public void test_setLoudnessSettings() throws Exception {
        mMediaSettingsInterface.setLoudnessSettings(1);
    }

    /**
     * @brief Testcase for test_setVolumeAdjustmentFeatures method
     */
    @Test
    public void test_setVolumeAdjustmentFeatures() throws Exception {
        int[] list = {1, 2, 3};
        when(mMediaSettingsManager.getLastVolumes()).thenReturn(list);
        mMediaSettingsInterface.setVolumeAdjustmentFeatures(2, 1);
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mMediaSettingsInterface = null;
    }
}