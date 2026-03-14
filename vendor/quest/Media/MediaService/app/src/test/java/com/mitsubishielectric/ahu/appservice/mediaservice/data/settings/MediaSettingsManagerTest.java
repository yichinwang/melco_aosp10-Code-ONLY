/**
 * @file        MediaSettingsManagerTest.java
 * @brief       This file contains the Junit test cases for MediaSettingsManagerTest class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Shaik Adeem Farhan
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.settings;

import android.content.Context;
import android.os.RemoteCallbackList;
import android.view.KeyEvent;

import com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaAudioManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.vehiclefunction.VehicleFuncServiceManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaSettingsListener;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.MediaSettingsValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SoundSettingAdjust;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VolumeData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Assert;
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
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Timer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Matchers.anyFloat;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Class contains the JUnit test cases for MediaSettingsManager class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, AudioModeManager.VolumeInfo.class, AudioModeManager.AudioSettings.class, PersonalAccountManager.class})
public class MediaSettingsManagerTest {

    /**
     * Variable store mock object of MediaSettingsManager
     */
    private MediaSettingsManager mMediaSettingsManager;

    /**
     * Variable store mock object of IMediaSettingsListener
     */
    @Mock
    private IMediaSettingsListener mHmiAidlObj;

    /**
     * Variable store mock object of LogUtility
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Variable store mock object of RemoteCallbackList
     */
    @Mock
    private RemoteCallbackList<IMediaSettingsListener> mSettingsCallbackList;

    /**
     * Variable store mock object of EqualizerValues
     */
    @Mock
    private EqualizerValues mEqualizerValues;

    /**
     * Variable store mock object of SettingsNotifications
     */
    @Mock
    private SettingsNotifications mSettingsNotifications;

    /**
     * Variable store mock object of  MediaSettingsValues
     */
    @Mock
    private MediaSettingsValues mMediaSettingValues;

    /**
     * Variable store mock object of PersonalAccountManager
     */
    @Mock
    PersonalAccountManager mPersonalAccountManager;

    /**
     * Variable store mock object of MediaSettingsValues
     */
    @Mock
    MediaSettingsValues mMediaSettingsValues;

    /**
     * Member variable for keeping the instance of VehicleFuncServiceManager
     */
    @Mock
    private VehicleFuncServiceManager mVehicleFuncServiceManager;

    /**
     * Instance of MediaAudioManager
     */
    @Mock
    MediaAudioManager mMediaAudioManager;

    /**
     * Variable to keep the audio settings status
     */
    @Mock
    AudioModeManager.AudioSettings mAudioSettings;


    /**
     * Instance of MediaAudioManager
     */
    @Mock
    Context mContext;

    /**
     * Instance of AudioModeManager.Callback
     */
    @Mock
    AudioModeManager.Callback<AudioModeManager.VolumeInfo> mAudioVolumeInfoCallback;

    /**
     * @throws Exception: Handles unhandled exception.
     * @brief This method is similar to constructor used for initializations required.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(PersonalAccountManager.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
        when(PersonalAccountManager.getInstance()).thenReturn(mPersonalAccountManager);
        mMediaSettingsManager = MediaSettingsManager.getMediaSettingsManager();
        setReflectPrivateFinalField("mPersonalAccountManager").set(mMediaSettingsManager, mPersonalAccountManager);
        setReflectPrivateFinalField("mMediaAudioManager").set(mMediaSettingsManager, mMediaAudioManager);
        setReflectPrivateFinalField("mMediaSettingsValues").set(mMediaSettingsManager, mMediaSettingsValues);
    }

    /**
     * @brief Method that tests getMediaSettingsManager method
     */
    @Test
    public void test_getMediaSettingsManager() {
        MediaSettingsManager mediaSettingsManager = MediaSettingsManager.getMediaSettingsManager();
        assertNotNull(mediaSettingsManager);
    }

    /**
     * @brief Method that tests init method
     */
    @Test
    public void test_init() throws Exception {
        setReflectPrivateFinalField("mPersonalAccountManager").set(mMediaSettingsManager, mPersonalAccountManager);
        setReflectPrivateFinalField("mVehicleFuncServiceManager").set(mMediaSettingsManager, mVehicleFuncServiceManager);
        mMediaSettingsManager.init(mContext);
    }

    /**
     * @brief Method that tests getVolumeAdjustmentFeatures method
     */
    @Test
    public void test_getVolumeAdjustmentFeatures() throws Exception {
        setReflectPrivateFinalField("mMediaSettingsValues").set(mMediaSettingsManager, mMediaSettingsValues);
        setReflectPrivateFinalField("mVehicleFuncServiceManager").set(mMediaSettingsManager, mVehicleFuncServiceManager);
        mMediaSettingsManager.getVolumeAdjustmentFeatures(0);
        mMediaSettingsManager.getVolumeAdjustmentFeatures(1);
        mMediaSettingsManager.getVolumeAdjustmentFeatures(2);
        mMediaSettingsManager.getVolumeAdjustmentFeatures(3);
        mMediaSettingsManager.getVolumeAdjustmentFeatures(4);
        mMediaSettingsManager.getVolumeAdjustmentFeatures(10);
    }

    /**
     * @brief Method that tests initAudioSettings method
     */
    @Test
    public void test_initAudioSettings() throws Exception {
        setReflectPrivateFinalField("mPersonalAccountManager").set(mMediaSettingsManager, mPersonalAccountManager);
        setReflectPrivateFinalField("mMediaAudioManager").set(mMediaSettingsManager, mMediaAudioManager);
        setReflectPrivateFinalField("mMediaSettingsValues").set(mMediaSettingsManager, mMediaSettingsValues);
        mMediaSettingsManager.initAudioSettings();
    }

    /**
     * @brief Method that tests onRequestChangeVolumeSetting method
     */
    @Test
    public void test_onRequestChangeVolumeSetting() {
        mMediaSettingsManager.onRequestChangeVolumeSetting(1, 1, null);
    }

    /**
     * @brief Method that tests getMediaSettingsManager method
     */
    @Test
    public void test_registerSettingsSyncConnection() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateFinalField("mSettingsCallbackList").set(mMediaSettingsManager, mSettingsCallbackList);
        Mockito.when(mSettingsCallbackList.register(mHmiAidlObj)).thenReturn(true);
        mMediaSettingsManager.registerSettingsSyncConnection(mHmiAidlObj);
        Mockito.verify(mSettingsCallbackList, Mockito.atLeastOnce()).register(mHmiAidlObj);
    }

    /**
     * @brief Method that tests unRegisterSettingsSyncConnection method
     */
    @Test
    public void test_unRegisterSettingsSyncConnection() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateFinalField("mSettingsCallbackList").set(mMediaSettingsManager, mSettingsCallbackList);
        mMediaSettingsManager.unRegisterSettingsSyncConnection(mHmiAidlObj);
        Mockito.verify(mSettingsCallbackList, Mockito.atLeastOnce()).unregister(mHmiAidlObj);
    }

    /**
     * @brief Method that tests unRegisterSettingsSyncConnection method with null input
     */
    @Test
    public void test_unRegisterSettingsSyncConnection_NullInput() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateFinalField("mSettingsCallbackList").set(mMediaSettingsManager, mSettingsCallbackList);
        mMediaSettingsManager.unRegisterSettingsSyncConnection(null);
        Mockito.verify(mSettingsCallbackList, Mockito.atLeastOnce()).kill();
    }

    /**
     * @brief Method that tests beginBroadcast method
     */
    @Test
    public void test_beginBroadcast() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateFinalField("mSettingsCallbackList").set(mMediaSettingsManager, mSettingsCallbackList);
        mMediaSettingsManager.beginBroadcast();
        Mockito.verify(mSettingsCallbackList, Mockito.atLeastOnce()).beginBroadcast();
    }

    /**
     * @brief Method that tests finishBroadcast method
     */
    @Test
    public void test_finishBroadcast() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mBroadCastConnection").set(mMediaSettingsManager, true);
        setReflectPrivateFinalField("mSettingsCallbackList").set(mMediaSettingsManager, mSettingsCallbackList);
        mMediaSettingsManager.finishBroadcast();
        Mockito.verify(mSettingsCallbackList, Mockito.atLeastOnce()).finishBroadcast();
    }

    /**
     * @brief Method that tests getCallbackList method
     */
    @Test
    public void test_getCallbackList() {
        mMediaSettingsManager.getCallbackList();
    }

    /**
     * @brief Method that tests getCurrentSettings method
     */
    @Test
    public void test_getCurrentSettings() throws Exception {
        setReflectPrivateField("mMediaSettingsValues").set(mMediaSettingsManager, mMediaSettingsValues);
        assertEquals(mMediaSettingsValues, mMediaSettingsManager.getCurrentSettings());
    }

    /**
     * @brief Method that tests setBalanceFadeValues method
     */
    @Test
    public void test_setBalanceFadeValues() throws Exception {
        setReflectPrivateFinalField("mPersonalAccountManager").set(mMediaSettingsManager, mPersonalAccountManager);
        BalanceFadeValues balanceFadeValues = mock(BalanceFadeValues.class);
        when(balanceFadeValues.getBalance()).thenReturn(1);
        when(balanceFadeValues.getFade()).thenReturn(1);
        mMediaSettingsManager.setBalanceFadeValues(balanceFadeValues);
    }

    /**
     * @brief Method that tests getBalanceFadeValues method
     */
    @Test
    public void test_getBalanceFadeValues() {
        mMediaSettingsManager.getBalanceFadeValues();
        assertNotNull(mMediaSettingsManager.getBalanceFadeValues());
    }

    /**
     * @brief Method to test setEqualizerBass while release moving equalizer .
     */
    @Test
    public void test_setEqualizerBass_release() throws Exception {
        setReflectPrivateFinalField("mPersonalAccountManager").set(mMediaSettingsManager, mPersonalAccountManager);
        SoundSettingAdjust level = new SoundSettingAdjust(KeyEvent.ACTION_UP, 1);
        mMediaSettingsManager.setEqualizerBass(level);
        mMediaSettingsManager.setEqualizerBass(null);
    }

    /**
     * @brief Method to test setEqualizerBass while moving equalizer .
     */
    @Test
    public void test_setEqualizerBass_move() throws Exception {
        setReflectPrivateFinalField("mPersonalAccountManager").set(mMediaSettingsManager, mPersonalAccountManager);
        Whitebox.setInternalState(mMediaSettingsManager, "mEqualizerBassTimer",
                (Object) null);
        SoundSettingAdjust level = new SoundSettingAdjust(KeyEvent.ACTION_DOWN, 1);
        mMediaSettingsManager.setEqualizerBass(level);
    }

    /**
     * @brief Method to test setEqualizerMiddle while release moving equalizer .
     */
    @Test
    public void test_setEqualizerMiddle_release() throws Exception {
        setReflectPrivateFinalField("mPersonalAccountManager").set(mMediaSettingsManager, mPersonalAccountManager);
        Whitebox.setInternalState(mMediaSettingsManager, "mEqualizerMidTimer",
                (Object) null);
        SoundSettingAdjust level = new SoundSettingAdjust(KeyEvent.ACTION_UP, 1);
        Whitebox.setInternalState(mMediaSettingsManager, "mEqualizerMidTimer", (Object) null);
        mMediaSettingsManager.setEqualizerMiddle(level);
        Mockito.verify(mPersonalAccountManager, Mockito.atLeastOnce()).
                setLastMiddleValue(anyInt());
        mMediaSettingsManager.setEqualizerMiddle(null);
    }

    /**
     * @brief Method to test setEqualizerMiddle while moving equalizer .
     */
    @Test
    public void test_setEqualizerMiddle_move() throws Exception {
        setReflectPrivateFinalField("mPersonalAccountManager").set(mMediaSettingsManager, mPersonalAccountManager);
        Whitebox.setInternalState(mMediaSettingsManager, "mEqualizerMidTimer",
                (Object) null);
        SoundSettingAdjust level = new SoundSettingAdjust(KeyEvent.ACTION_DOWN, 1);
        mMediaSettingsManager.setEqualizerMiddle(level);
    }

    /**
     * @brief Method to test setEqualizerTreble while release moving equalizer .
     */
    @Test
    public void test_setEqualizerTreble_release() throws Exception {
        setReflectPrivateFinalField("mPersonalAccountManager").set(mMediaSettingsManager, mPersonalAccountManager);
        SoundSettingAdjust level = new SoundSettingAdjust(KeyEvent.ACTION_UP, 1);
        mMediaSettingsManager.setEqualizerTreble(level);
        Mockito.verify(mPersonalAccountManager, Mockito.atLeastOnce()).
                setLastTrebleValue(anyInt());
        mMediaSettingsManager.setEqualizerTreble(null);
    }

    /**
     * @brief Method to test setEqualizerTreble while moving equalizer .
     */
    @Test
    public void test_setEqualizerTreble_move() throws Exception {
        setReflectPrivateFinalField("mPersonalAccountManager").set(mMediaSettingsManager, mPersonalAccountManager);
        Whitebox.setInternalState(mMediaSettingsManager, "mEqualizerTrebleTimer",
                (Object) null);
        SoundSettingAdjust level = new SoundSettingAdjust(KeyEvent.ACTION_DOWN, 1);
        mMediaSettingsManager.setEqualizerTreble(level);
    }

    /**
     * @brief Method to test setAuxVolumeOffset.
     */
    @Test
    public void test_setAuxVolumeOffset() throws Exception {
        setReflectPrivateFinalField("mPersonalAccountManager").set(mMediaSettingsManager, mPersonalAccountManager);
        SoundSettingAdjust level = new SoundSettingAdjust(KeyEvent.ACTION_UP, 2);
        mMediaSettingsManager.setAuxVolumeOffset(level);
        Mockito.verify(mPersonalAccountManager, Mockito.atLeastOnce()).setLastAuxVolumeOffset(anyInt());
        mMediaSettingsManager.setAuxVolumeOffset(null);
    }

    /**
     * @brief Method to test get AuxVolumeOffset
     */
    @Test
    public void test_getAuxVolumeOffset() {
        assertEquals(0, mMediaSettingsManager.getAuxVolumeOffset());
    }

    /**
     * @brief Method to test get MuteState
     */
    @Test
    public void test_getMuteState() {
        assertEquals(0, mMediaSettingsManager.getMuteState());
    }

    /**
     * @brief Method to test getSettingsPresence
     */
    @Test
    public void test_getSettingsPresence() {
        Whitebox.setInternalState(mMediaSettingsManager, "mAudioSettings", mAudioSettings);
        mMediaSettingsManager.getSettingsPresence();
    }

    /**
     * @brief Method to test get EqualizerValues
     */
    @Test
    public void test_getEqualizerValues() {
        int bass = 2;
        int mid = 2;
        int treble = 2;
        mEqualizerValues.setBass(bass);
        mEqualizerValues.setMiddle(mid);
        mEqualizerValues.setTreble(treble);
        assertNotNull(mMediaSettingsManager.getEqualizerValues());
    }

    /**
     * @brief Method that tests setSpeedAdjustedVolumeSettings method.
     */
    @Test
    public void test_setSpeedAdjustedVolumeSettings() throws Exception {
        setReflectPrivateFinalField("mPersonalAccountManager").set(mMediaSettingsManager, mPersonalAccountManager);
        mMediaSettingsManager.setSpeedAdjustedVolumeSettings(
                Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_OFF);
        Mockito.verify(mPersonalAccountManager, Mockito.atLeastOnce()).setSpeedAdjustedVolume(anyInt());
    }

    /**
     * @brief Method that tests getSpeedAdjustedVolumeSettings method.
     */
    @Test
    public void test_getSpeedAdjustedVolume() {
        assertEquals(Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_OFF,
                mMediaSettingsManager.getSpeedAdjustedVolumeSettings());
    }

    /**
     * @brief Method that tests setSurroundSoundSettings method.
     */
    @Test
    public void test_setSurroundSoundSettings() throws Exception {
        setReflectPrivateFinalField("mPersonalAccountManager").set(mMediaSettingsManager, mPersonalAccountManager);
        mMediaSettingsManager.setSurroundSoundSettings(
                Constants.SettingsStatus.SETTINGS_STATUS_OFF);
        Mockito.verify(mPersonalAccountManager, Mockito.atLeastOnce()).setSurroundSound(anyInt());
    }

    /**
     * @brief Method that tests setAutoPlaySettings method.
     */
    @Test
    public void test_setAutoPlaySettings() throws Exception {
        setReflectPrivateFinalField("mPersonalAccountManager").set(mMediaSettingsManager, mPersonalAccountManager);
        mMediaSettingsManager.setAutoPlaySettings(Constants.AutoPlayStatus.AUTO_PLAY_ON);
    }

    /**
     * @brief Method that tests getAutoPlaySettings method
     */
    @Test
    public void test_getAutoPlaySettings() throws Exception {
        setReflectPrivateFinalField("mMediaSettingsValues").set(mMediaSettingsManager, mMediaSettingsValues);
        when(mMediaSettingsValues.getAutoPlay()).thenReturn(Constants.AutoPlayStatus.AUTO_PLAY_OFF);
        assertEquals(Constants.AutoPlayStatus.AUTO_PLAY_OFF,
                mMediaSettingsManager.getAutoPlaySettings());
    }

    /**
     * @brief Method that tests setRadioOffWithDoorSettings method.
     */
    @Test
    public void test_setRadioOffWithDoorSettings() throws Exception {
        setReflectPrivateFinalField("mVehicleFuncServiceManager").set(mMediaSettingsManager, mVehicleFuncServiceManager);
        mMediaSettingsManager.setRadioOffWithDoorSettings(Constants.
                RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_OFF);
    }

    /**
     * @brief Method that tests getRadioOffWithDoorSettings method
     */
    @Test
    public void test_getRadioOffWithDoorSettings() {
        mMediaSettingsManager.setRadioOffWithDoorSettings(Constants.
                RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_OFF);
        assertEquals(Constants.RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_OFF,
                mMediaSettingsManager.getRadioOffWithDoorSettings());
    }

    /**
     * @brief Method that tests setAutoOnRadioSettings method.
     */
    @Test
    public void test_setAutoOnRadioSettings() {
        mMediaSettingsManager.setAutoOnRadioSettings(Constants.AutoRadioStatus.AUTO_RADIO_ON);
    }

    /**
     * @brief Method that tests getAutoOnRadioSettings method
     */
    @Test
    public void test_getAutoOnRadioSettings() {
        mMediaSettingsManager.getAutoOnRadioSettings();
    }

    /**
     * @brief Method that tests getSurroundSoundSettings method.
     */
    @Test
    public void test_getSurroundSoundSettings() {
        assertEquals(Constants.SettingsStatus.SETTINGS_STATUS_OFF,
                mMediaSettingsManager.getSurroundSoundSettings());
    }

    /**
     * @brief Method that tests getLoudnessSettings() method.
     */
    @Test
    public void test_getLoudnessSettings() {
        assertEquals(Constants.SettingsStatus.SETTINGS_STATUS_OFF,
                mMediaSettingsManager.getLoudnessSettings());
    }

    /**
     * @brief Method that tests unregisterElementsOnStop method.
     */
    @Test
    public void test_unregisterElementsOnStop() {
        mMediaSettingsManager.unregisterElementsOnStop();
    }

    /**
     * @brief Method that tests unregisterMuteListener method.
     */
    @Test
    public void test_unregisterMuteListener() {
        mMediaSettingsManager.unregisterMuteListener();
    }

    /**
     * @brief Method that tests notifySourceChange method.
     */
    @Test
    public void test_notifySourceChange() {
        mMediaSettingsManager.notifySourceChange(1);
    }

    /**
     * @brief Method that tests setLastEntertainmentVolumeValue
     */
    @Test
    public void test_setLastEntertainmentVolumeValue() {
        mMediaSettingsManager.setLastEntertainmentVolumeValue(1);
    }

    /**
     * @brief Method that tests getAllVolumeLevel method.
     */
    @Test
    public void test_getAllVolumeLevel() {
        mMediaSettingsManager.getAllVolumeLevel(1);
    }

    /**
     * @brief Method that tests registerMuteListener method.
     */
    @Test
    public void test_registerMuteListener() {
        mMediaSettingsManager.registerMuteListener();
    }

    /**
     * @brief Method that tests setVolumeGroupVolLevel entertainment method
     */
    @Test
    public void test_setVolumeGroupVolLevel_Entertainment() {
        int[] volumeLevel = {Constants.INVALID_VALUE, Constants.INVALID_VALUE, Constants.INVALID_VALUE,
                Constants.INVALID_VALUE, Constants.INVALID_VALUE};
        VolumeData volumeData = new VolumeData(0, volumeLevel, 1);
        mMediaSettingsManager.setVolumeGroupVolLevel(volumeData);
    }

    /**
     * @brief Method that tests setVolumeGroupVolLevel navigation method
     */
    @Test
    public void test_setVolumeGroupVolLevel_Navigation() {
        int[] volumeLevel = {Constants.INVALID_VALUE, Constants.INVALID_VALUE, Constants.INVALID_VALUE,
                Constants.INVALID_VALUE, Constants.INVALID_VALUE};
        VolumeData volumeData = new VolumeData(1, volumeLevel, 1);
        mMediaSettingsManager.setVolumeGroupVolLevel(volumeData);
    }

    /**
     * @brief Method that tests setVolumeGroupVolLevel phone method
     */
    @Test
    public void test_setVolumeGroupVolLevel_Phone() {
        int[] volumeLevel = {Constants.INVALID_VALUE, Constants.INVALID_VALUE, Constants.INVALID_VALUE,
                Constants.INVALID_VALUE, Constants.INVALID_VALUE};
        VolumeData volumeData = new VolumeData(2, volumeLevel, 1);
        mMediaSettingsManager.setVolumeGroupVolLevel(volumeData);
    }

    /**
     * @brief Method that tests setVolumeGroupVolLevel vr method
     */
    @Test
    public void test_setVolumeGroupVolLevel_Vr() {
        int[] volumeLevel = {Constants.INVALID_VALUE, Constants.INVALID_VALUE, Constants.INVALID_VALUE,
                Constants.INVALID_VALUE, Constants.INVALID_VALUE};
        VolumeData volumeData = new VolumeData(3, volumeLevel, 1);
        mMediaSettingsManager.setVolumeGroupVolLevel(volumeData);
    }

    /**
     * @brief Method that tests setVolumeGroupVolLevel phone ring method
     */
    @Test
    public void test_setVolumeGroupVolLevel_PhoneRing() {
        int[] volumeLevel = {Constants.INVALID_VALUE, Constants.INVALID_VALUE, Constants.INVALID_VALUE,
                Constants.INVALID_VALUE, Constants.INVALID_VALUE};
        VolumeData volumeData = new VolumeData(4, volumeLevel, 1);
        mMediaSettingsManager.setVolumeGroupVolLevel(volumeData);
    }

    /**
     * @brief Method that tests setVolumeGroupVolLevel default case
     */
    @Test
    public void test_setVolumeGroupVolLevel_Default() {
        int[] volumeLevel = {Constants.INVALID_VALUE, Constants.INVALID_VALUE, Constants.INVALID_VALUE,
                Constants.INVALID_VALUE, Constants.INVALID_VALUE, Constants.INVALID_VALUE};
        VolumeData volumeData = new VolumeData(5, volumeLevel, 1);
        mMediaSettingsManager.setVolumeGroupVolLevel(volumeData);
    }

    /**
     * @brief Method that tests setVolumeGroupVolLevel null case
     */
    @Test
    public void test_setVolumeGroupVolLevel_NullCase() {
        mMediaSettingsManager.setVolumeGroupVolLevel(null);
    }

    /**
     * @brief Method that tests getLastVolumes method.
     */
    @Test
    public void test_getLastVolumes() {
        mMediaSettingsManager.getLastVolumes();
    }

    /**
     * @brief Method that tests setFadeValues method.
     */
    @Test
    public void test_setFadeValues() {
        mMediaSettingsManager.setFadeValues(1);
    }

    /**
     * @brief Method that tests onRequestChangeAudioSetting method.
     */
    @Test
    public void test_onRequestChangeAudioSetting() throws Exception {

        setReflectPrivateField("mPersonalAccountManager").set(mMediaSettingsManager, mPersonalAccountManager);

        setReflectPrivateField("mSettingsNotifications").set(mMediaSettingsManager, mSettingsNotifications);
        for (int i = 0; i < 11; i++)
            mMediaSettingsManager.onRequestChangeAudioSetting(i, 1);
    }

    /**
     * @brief Method that tests isSettingAbsent method.
     */
    @Test
    public void test_isSettingAbsent() throws Exception {
        AudioModeManager.AudioSettings mAudioSettings = mock(AudioModeManager.AudioSettings.class);
        setReflectPrivateField("mAudioSettings").set(mMediaSettingsManager, mAudioSettings);
        for (int i = 0; i < 11; i++) {
            mMediaSettingsManager.isSettingAbsent(i);
        }
        Whitebox.setInternalState(mMediaSettingsManager, "mAudioSettings", (Object[]) null);
        mMediaSettingsManager.isSettingAbsent(0);
    }

    /**
     * @brief Method that tests onResponse method.
     */
    @Test
    public void test_onResponse() throws Exception {
        AudioModeManager.AudioSettings mAudioSettings = mock(AudioModeManager.AudioSettings.class);
        setReflectPrivateField("mPersonalAccountManager").set(mMediaSettingsManager, mPersonalAccountManager);
        setReflectPrivateField("mSettingsNotifications").set(mMediaSettingsManager, mSettingsNotifications);
        setReflectPrivateField("mAudioSettings").set(mMediaSettingsManager, mAudioSettings);
        Object obj = setReflectPrivateField("mAudioSettingsCallback").get(mMediaSettingsManager);
        Method privateMethod = obj.getClass().getDeclaredMethod("onResponse", Throwable.class, AudioModeManager.AudioSettings.class);
        privateMethod.setAccessible(true);
        for (int i = 0; i < 11; i++)
            privateMethod.invoke(obj, null, mAudioSettings);
    }

    /**
     * @brief Method that tests mAudioVolumeInfoCallback method.
     */
    @Test
    public void test_mAudioVolumeInfoCallback_onResponse() throws Exception {
        AudioModeManager.VolumeInfo volumeInfo = mock(AudioModeManager.VolumeInfo.class);
        PowerMockito.mockStatic(AudioModeManager.VolumeInfo.class);
        int[] arr = new int[]{0, 1, 2, 3, 4};
        volumeInfo.volume = arr;
        Object obj = setReflectPrivateField("mAudioVolumeInfoCallback").get(mMediaSettingsManager);
        Method privateMethod = obj.getClass().getDeclaredMethod("onResponse", Throwable.class, AudioModeManager.VolumeInfo.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj, null, volumeInfo);
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mMediaSettingsManager = null;
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable : name of the declared variable
     * @return Field : object of the reflection field
     * @throws NoSuchFieldException : Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mMediaSettingsManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * @brief Method for reflection of private final variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     */
    private Field setReflectPrivateFinalField(String declarable)
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mMediaSettingsManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.set(field, field.getModifiers() & ~Modifier.FINAL);
        return field;
    }
}