/**
 * @file       MediaHmiSettingsServiceInterfaceTest.java
 * @brief      This file contains test implementation of MediaHmiServiceInterface class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Kiran
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.media;

import android.os.Handler;
import android.os.Message;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.TestUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaSettingsInterface;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.MediaSettingsValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SoundSettingAdjust;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VolumeData;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

/**
 * @brief Test for MediaHmiSettingsServiceInterface class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MediaHmiSettingsServiceInterface.class})

public class MediaHmiSettingsServiceInterfaceTest {

    /**
     * Variable to store object of negative boundary
     */
    private static final int NEGATIVE_BOUNDARY = -10;
    /**
     * Variable to store object of positive boundary
     */
    private static final int POSITIVE_BOUNDARY = 10;
    /**
     * Variable to store mock object of MediaHmiSettingsServiceInterface
     */
    @InjectMocks
    MediaHmiSettingsServiceInterface mMediaHmiSettingsServiceInterface;

    /**
     * Variable to store mock object of IMediaSettingsInterface.
     */
    @Mock
    private IMediaSettingsInterface mMediaSettingsInterface;

    /**
     * Variable to store mock object of IMediaSettingsInterface
     */
    @Mock
    IMediaSettingsInterface mMediaSettingsServiceInterface;

    /**
     * Variable to store the mock object of MediaHmiData.
     */
    @Mock
    MediaHmiData mMediaHmiData;

    /**
     * Variable to store mock object of balance/Fade values.
     */
    @Mock
    BalanceFadeValues mBalanceFadeValues;

    /**
     * Variable to store mock object of SoundSettingAdjust
     */
    @Mock
    SoundSettingAdjust mSoundSettingAdjest;

    /**
     * Variable to store mock object of EqualizerValues
     */
    @Mock
    EqualizerValues mEqualizerValues;

    /**
     * Variable to store mock object of Handler
     */
    @Mock
    Handler mHandler;

    /**
     * @brief Method to be called before a test case
     * @throws Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        mMediaHmiSettingsServiceInterface = new MediaHmiSettingsServiceInterface(mMediaHmiData);
        mMediaHmiSettingsServiceInterface.initialize(mMediaSettingsServiceInterface);
        TestUtils.setFieldValue("mAsyncTaskHandler", mMediaHmiSettingsServiceInterface, mHandler);
        TestUtils.setMethod("obtainMessage", mHandler);
    }

    /**
     * @brief Method to test initialize()
     * @throws Exception: Handle unhandled exception
     */
    @Test
    public void test_initialize () throws Exception {
        mMediaHmiSettingsServiceInterface.initialize(mMediaSettingsServiceInterface);
        Field mMediaServiceInterfaceField = mMediaHmiSettingsServiceInterface.getClass()
                .getDeclaredField("mMediaSettingsInterface");
        mMediaServiceInterfaceField.setAccessible(true);
        IMediaSettingsInterface mIMediaServiceInterface = (IMediaSettingsInterface)
                mMediaServiceInterfaceField.get(mMediaHmiSettingsServiceInterface);
        assertEquals(mMediaSettingsServiceInterface, mIMediaServiceInterface);
    }

    /**
     * @brief Method to test getBalanceFadeSettings() with Remote exception
     * @throws RemoteException: Handle RemoteException
     */
    @Test
    public void test_getBalanceFadeSettings_throw_exception() throws RemoteException {
        BalanceFadeValues balanceFadeValues = null;
        Mockito.when(mMediaSettingsServiceInterface.getBalanceFadeSettings())
                .thenThrow(new RemoteException());
        assertEquals(balanceFadeValues, mMediaHmiSettingsServiceInterface.getBalanceFadeSettings());
    }

    /**
     * @brief Method to test setBalanceFadeSettings()
     * @throws Exception: Handle Exception
     */
    @Test
    public void test_setBalanceFadeSettings() throws Exception {
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass()
                .getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);
        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_SET_BALANCE_FADE, mBalanceFadeValues);
        Method reflectionMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectionMethod.setAccessible(true);
        reflectionMethod.invoke(mHandler);
        mMediaHmiSettingsServiceInterface.setBalanceFadeSettings(mBalanceFadeValues);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setBalanceFadeSettings() with null
     * @throws Exception: Handle Exception
     */
    @Test
    public void test_setBalanceFadeSettings_null() throws Exception {
        BalanceFadeValues balanceFadeValues = null;
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass()
                .getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);
        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_SET_BALANCE_FADE, mBalanceFadeValues);
        Method reflectionMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectionMethod.setAccessible(true);
        reflectionMethod.invoke(mHandler);
        mMediaHmiSettingsServiceInterface.setBalanceFadeSettings(balanceFadeValues);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test getBalanceFadeSettings()
     * @throws RemoteException: Handle RemoteException
     */
    @Test
    public void test_getBalanceFadeSettings() throws RemoteException {
        when(mMediaSettingsServiceInterface.getBalanceFadeSettings())
                .thenReturn(mBalanceFadeValues);
        assertEquals(mBalanceFadeValues, mMediaHmiSettingsServiceInterface
                .getBalanceFadeSettings());
    }

    /**
     * @brief Method to test getBalanceFadeSettings() with null
     * @throws RemoteException: Handle RemoteException
     */
    @Test
    public void test_getBalanceFadeSettings_null() throws RemoteException {
        BalanceFadeValues balanceFadeValues = null;
        when(mMediaSettingsServiceInterface.getBalanceFadeSettings()).thenReturn(balanceFadeValues);
        assertEquals(balanceFadeValues, mMediaHmiSettingsServiceInterface.getBalanceFadeSettings());
    }

    /**
     * @brief Method to test getSurroundSoundSettings() with available
     */
    @Test
    public void test_getSurroundSoundSettings_available() throws RemoteException {
        when(mMediaSettingsServiceInterface.getSurroundSoundSettings())
                .thenReturn(Constants.SurroundStatus.AVAILABLE);
        assertEquals(Constants.SurroundStatus.AVAILABLE, mMediaHmiSettingsServiceInterface
                .getSurroundSoundSetting());
    }

    /**
     * @brief Method to test getSurroundSoundSettings() with not available
     * @throws RemoteException: Handle RemoteException
     */
    @Test
    public void test_getSurroundSoundSettings_notAvailable() throws RemoteException {
        when(mMediaSettingsServiceInterface.getSurroundSoundSettings())
                .thenReturn(Constants.SurroundStatus.NOT_AVAILABLE);
        assertEquals(Constants.SurroundStatus.NOT_AVAILABLE, mMediaHmiSettingsServiceInterface
                .getSurroundSoundSetting());
    }

    /**
     * @brief Method to test getSurroundSoundSettings() with negative boundary
     * @throws RemoteException: Handle RemoteException
     */
    @Test
    public void test_getSurroundSoundSettings_negativeBoundary() throws RemoteException {
        when(mMediaSettingsServiceInterface.getSurroundSoundSettings())
                .thenReturn(NEGATIVE_BOUNDARY);
        assertEquals(NEGATIVE_BOUNDARY, mMediaHmiSettingsServiceInterface
                .getSurroundSoundSetting());
    }

    /**
     * @brief Method to test getSurroundSoundSettings() with positive boundary
     * @throws RemoteException: Handle RemoteException
     */
    @Test
    public void test_getSurroundSoundSettings_positiveBoundary() throws RemoteException {
        when(mMediaSettingsServiceInterface.getSurroundSoundSettings())
                .thenReturn(POSITIVE_BOUNDARY);
        assertEquals(POSITIVE_BOUNDARY, mMediaHmiSettingsServiceInterface
                .getSurroundSoundSetting());
    }

    /**
     *@brief Method to test getSpeedAdjustedVolSetting() with vol off
     * @throws RemoteException: Handle RemoteException
     */
    @Test
    public void test_getSpeedAdjustedVolSetting_volOff() throws RemoteException {
        when(mMediaSettingsServiceInterface.getSpeedAdjustedVolumeSettings())
                .thenReturn(Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_OFF);
        assertEquals(Constants.SpeedAdjustedVol
                .SPEED_ADJUSTED_VOL_OFF, mMediaHmiSettingsServiceInterface
                .getSpeedAdjustVolSettings());
    }

    /**
     *@brief Method to test getSpeedAdjustedVolSetting() with vol one
     * @throws RemoteException: Handle RemoteException
     */
    @Test
    public void test_getSpeedAdjustedVolSetting_volOne() throws RemoteException {
        when(mMediaSettingsServiceInterface.getSpeedAdjustedVolumeSettings())
                .thenReturn(Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_ONE);
        assertEquals(Constants.SpeedAdjustedVol
                .SPEED_ADJUSTED_VOL_ONE, mMediaHmiSettingsServiceInterface
                .getSpeedAdjustVolSettings());
    }

    /**
     *@brief Method to test getSpeedAdjustedVolSetting() with vol two
     * @throws RemoteException: Handle RemoteException
     */
    @Test
    public void test_getSpeedAdjustedVolSetting_volTwo() throws RemoteException {
        when(mMediaSettingsServiceInterface.getSpeedAdjustedVolumeSettings())
                .thenReturn(Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_TWO);
        assertEquals(Constants.SpeedAdjustedVol
                .SPEED_ADJUSTED_VOL_TWO, mMediaHmiSettingsServiceInterface
                .getSpeedAdjustVolSettings());
    }

    /**
     *@brief Method to test getSpeedAdjustedVolSetting() with vol three
     * @throws RemoteException: Handle RemoteException
     */
    @Test
    public void test_getSpeedAdjustedVolSetting_volThree() throws RemoteException {
        when(mMediaSettingsServiceInterface.getSpeedAdjustedVolumeSettings())
                .thenReturn(Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_THREE);
        assertEquals(Constants.SpeedAdjustedVol
                .SPEED_ADJUSTED_VOL_THREE, mMediaHmiSettingsServiceInterface
                .getSpeedAdjustVolSettings());
    }

    /**
     *@brief Method to test getSpeedAdjustedVolSetting() with negative boundary
     * @throws RemoteException: Handle RemoteException
     */
    @Test
    public void test_getSpeedAdjustedVolSetting_negativeBoundary() throws RemoteException {
        when(mMediaSettingsServiceInterface.getSpeedAdjustedVolumeSettings())
                .thenReturn(NEGATIVE_BOUNDARY);
        assertEquals(NEGATIVE_BOUNDARY, mMediaHmiSettingsServiceInterface
                .getSpeedAdjustVolSettings());
    }

    /**
     *@brief Method to test getSpeedAdjustedVolSetting() with positive boundary
     * @throws RemoteException: Handle RemoteException
     */
    @Test
    public void test_getSpeedAdjustedVolSetting_positiveBoundary() throws RemoteException {
        when(mMediaSettingsServiceInterface.getSpeedAdjustedVolumeSettings())
                .thenReturn(POSITIVE_BOUNDARY);
        assertEquals(POSITIVE_BOUNDARY, mMediaHmiSettingsServiceInterface
                .getSpeedAdjustVolSettings());
    }

    /**
     * @brief Method to test getSurroundSoundSetting() with Remote exception
     * @throws RemoteException: Handle RemoteException
     */
    @Test
    public void test_getSurroundSoundSetting_throw_exception() throws RemoteException {
        Mockito.when(mMediaSettingsServiceInterface.getBalanceFadeSettings())
                .thenThrow(new RemoteException());
        assertEquals(Constants.SurroundStatus.NOT_AVAILABLE, mMediaHmiSettingsServiceInterface
                .getSurroundSoundSetting());
    }

    /**
     * @brief Method to test setSurroundSoundSettings() with not Available
     * @throws Exception: Handle Exception
     */
    @Test
    public void test_setSurroundSoundSettings_notAvailable() throws Exception {
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass()
                .getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);
        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_SURROUND_SOUND_SETTINGS, Constants.SurroundStatus.NOT_AVAILABLE);
        Method reflectionMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectionMethod.setAccessible(true);
        reflectionMethod.invoke(mHandler);
        mMediaHmiSettingsServiceInterface
                .setSurroundSoundSettings(Constants.SurroundStatus.NOT_AVAILABLE);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setSurroundSoundSettings() with available
     * @throws Exception: Handle Exception
     */
    @Test
    public void test_setSurroundSoundSettings_available() throws Exception {
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass()
                .getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);
        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_SURROUND_SOUND_SETTINGS, Constants.SurroundStatus.AVAILABLE);
        Method reflectionMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectionMethod.setAccessible(true);
        reflectionMethod.invoke(mHandler);

        mMediaHmiSettingsServiceInterface
                .setSurroundSoundSettings(Constants.SurroundStatus.AVAILABLE);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setSurroundSoundSettings() with negative boundary
     * @throws Exception: Handle Exception
     */
    @Test
    public void test_setSurroundSoundSettings_negativeBoundary() throws Exception {
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass()
                .getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);
        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_SURROUND_SOUND_SETTINGS, NEGATIVE_BOUNDARY);
        Method reflectionMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectionMethod.setAccessible(true);
        reflectionMethod.invoke(mHandler);

        mMediaHmiSettingsServiceInterface
                .setSurroundSoundSettings(Constants.SurroundStatus.NOT_AVAILABLE);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setSurroundSoundSettings() with positive boundary
     * @throws Exception: Handle Exception
     */
    @Test
    public void test_setSurroundSoundSettings_positiveBoundary() throws Exception {
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass()
                .getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);
        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_SURROUND_SOUND_SETTINGS, POSITIVE_BOUNDARY);
        Method reflectionMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectionMethod.setAccessible(true);
        reflectionMethod.invoke(mHandler);

        mMediaHmiSettingsServiceInterface
                .setSurroundSoundSettings(POSITIVE_BOUNDARY);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test getSpeedAdjustVolSettings() with Remote exception
     * @throws RemoteException: Handle RemoteException
     */
    @Test
    public void test_getSpeedAdjustVolSettings_throw_exception() throws RemoteException {
        Mockito.when(mMediaSettingsServiceInterface.getBalanceFadeSettings())
                .thenThrow(new RemoteException());
        assertEquals(Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_OFF,
                mMediaHmiSettingsServiceInterface.getSpeedAdjustVolSettings());
    }
    /**
     * @brief Method to test setSpeedAdjustedVolSetting() with vol off
     * @throws Exception: Handle Exception
     */
    @Test
    public void test_setSpeedAdjustedVolSetting_volOff() throws Exception {
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass()
                .getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);

        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest
                        .HMI_REQUEST_SPEED_ADJUST_VOLUME_SETTINGS,
                Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_OFF);
        Method reflectionMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectionMethod.setAccessible(true);
        reflectionMethod.invoke(mHandler);
        mMediaHmiSettingsServiceInterface
                .setSpeedAdjustVolSettings(Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_OFF);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setSpeedAdjustedVolSetting() with vol one
     * @throws Exception: Handle Exception
     */
    @Test
    public void test_setSpeedAdjustedVolSetting_volOne() throws Exception {
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass()
                .getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);
        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest
                        .HMI_REQUEST_SPEED_ADJUST_VOLUME_SETTINGS,
                Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_ONE);
        Method reflectionMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectionMethod.setAccessible(true);
        reflectionMethod.invoke(mHandler);
        mMediaHmiSettingsServiceInterface
                .setSpeedAdjustVolSettings(Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_ONE);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setSpeedAdjustedVolSetting() with vol two
     * @throws Exception: Handle Exception
     */
    @Test
    public void test_setSpeedAdjustedVolSetting_volTwo() throws Exception {
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass()
                .getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);

        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest
                        .HMI_REQUEST_SPEED_ADJUST_VOLUME_SETTINGS,
                Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_TWO);
        Method reflectionMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectionMethod.setAccessible(true);
        reflectionMethod.invoke(mHandler);
        mMediaHmiSettingsServiceInterface
                .setSpeedAdjustVolSettings(Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_TWO);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setSpeedAdjustedVolSetting() with vol three
     * @throws Exception: Handle Exception
     */
    @Test
    public void test_setSpeedAdjustedVolSetting_volThree() throws Exception {
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass()
                .getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);
        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest
                        .HMI_REQUEST_SPEED_ADJUST_VOLUME_SETTINGS,
                Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_THREE);
        Method reflectionMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectionMethod.setAccessible(true);
        reflectionMethod.invoke(mHandler);

        mMediaHmiSettingsServiceInterface
                .setSpeedAdjustVolSettings(Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_THREE);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setSpeedAdjustedVolSetting() with negative boundary
     * @throws Exception: Handle Exception
     */
    @Test
    public void test_setSpeedAdjustedVolSetting_negativeBoundary() throws Exception {
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass()
                .getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);
        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_SPEED_ADJUST_VOLUME_SETTINGS, NEGATIVE_BOUNDARY);
        Method reflectionMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectionMethod.setAccessible(true);
        reflectionMethod.invoke(mHandler);
        mMediaHmiSettingsServiceInterface.setSpeedAdjustVolSettings(NEGATIVE_BOUNDARY);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setSpeedAdjustedVolSetting() with positive boundary
     * @throws Exception: Handle Exception
     */
    @Test
    public void test_setSpeedAdjustedVolSetting_positiveBoundary() throws Exception {
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass()
                .getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);
        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_SPEED_ADJUST_VOLUME_SETTINGS, POSITIVE_BOUNDARY);
        Method reflectionMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectionMethod.setAccessible(true);
        reflectionMethod.invoke(mHandler);
        mMediaHmiSettingsServiceInterface.setSpeedAdjustVolSettings(POSITIVE_BOUNDARY);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setRadioOffWithDoorSettings() with positive boundry
     */
    @Test
    public void test_setRadioOffWithDoorSettings_positive_boundry() throws Exception {
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass()
                .getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);
        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_RADIO_OFF_WITH_DOOR_SETTINGS, POSITIVE_BOUNDARY);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_RADIO_OFF_WITH_DOOR_SETTINGS, POSITIVE_BOUNDARY))
                .thenReturn(msg);
        Method reflectionMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectionMethod.setAccessible(true);
        reflectionMethod.invoke(mHandler);
        mMediaHmiSettingsServiceInterface.setRadioOffWithDoorSettings(POSITIVE_BOUNDARY);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setRadioOffWithDoorSettings() with negative boundry
     */
    @Test
    public void test_setRadioOffWithDoorSettings_negative_boundry() throws Exception {
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass()
                .getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);
        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_RADIO_OFF_WITH_DOOR_SETTINGS, NEGATIVE_BOUNDARY);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_RADIO_OFF_WITH_DOOR_SETTINGS, NEGATIVE_BOUNDARY))
                .thenReturn(msg);
        Method reflectionMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectionMethod.setAccessible(true);
        reflectionMethod.invoke(mHandler);
        mMediaHmiSettingsServiceInterface.setRadioOffWithDoorSettings(NEGATIVE_BOUNDARY);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test getRadioOffWithDoorSettings() with negative boundry
     */
    @Test
    public void test_getRadioOffWithDoorSettings_negative_boundry() throws RemoteException {
        when(mMediaSettingsServiceInterface.getRadioOffWithDoorSettings())
                .thenReturn(NEGATIVE_BOUNDARY);
        assertEquals(NEGATIVE_BOUNDARY, mMediaHmiSettingsServiceInterface
                .getRadioOffWithDoorSettings());
    }

    /**
     * @brief Method to test setAutoRadioSettings() with positive boundry
     */
    @Test
    public void test_setAutoRadioSettings_positive_boundry() throws Exception {
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass()
                .getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);

        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_AUTO_RADIO_ON_SETTINGS, POSITIVE_BOUNDARY);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_AUTO_RADIO_ON_SETTINGS, POSITIVE_BOUNDARY))
                .thenReturn(msg);

        Method reflectionMethod = mHandler.getClass()
                .getDeclaredMethod("obtainMessage");
        reflectionMethod.setAccessible(true);
        reflectionMethod.invoke(mHandler);

        mMediaHmiSettingsServiceInterface.setAutoRadioSettings(POSITIVE_BOUNDARY);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setAutoRadioSettings() with negative boundry
     */
    @Test
    public void test_setAutoRadioSettings_negative_boundry() throws Exception {
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass()
                .getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);

        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_AUTO_RADIO_ON_SETTINGS, NEGATIVE_BOUNDARY);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_AUTO_RADIO_ON_SETTINGS, NEGATIVE_BOUNDARY))
                .thenReturn(msg);

        Method reflectionMethod = mHandler.getClass()
                .getDeclaredMethod("obtainMessage");
        reflectionMethod.setAccessible(true);
        reflectionMethod.invoke(mHandler);

        mMediaHmiSettingsServiceInterface.setAutoRadioSettings(NEGATIVE_BOUNDARY);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test getAutoPlaySettings() with negative boundry
     */
    @Test
    public void test_getAutoPlaySettings_negative_boundry() throws RemoteException {
        when(mMediaSettingsServiceInterface.getAutoPlaySettings())
                .thenReturn(NEGATIVE_BOUNDARY);
        assertEquals(NEGATIVE_BOUNDARY, mMediaHmiSettingsServiceInterface
                .getAutoPlaySettings());
    }

    /**
     * @brief Method to test setAutoPlaySettings() with positive boundry
     */
    @Test
    public void test_setAutoPlaySettings_positive_boundry() throws Exception {
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass()
                .getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);
        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_AUTO_PLAY_SETTINGS, POSITIVE_BOUNDARY);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_AUTO_PLAY_SETTINGS, POSITIVE_BOUNDARY)).thenReturn(msg);
        Method reflectionMethod = mHandler.getClass()
                .getDeclaredMethod("obtainMessage");
        reflectionMethod.setAccessible(true);
        reflectionMethod.invoke(mHandler);
        mMediaHmiSettingsServiceInterface.setAutoPlaySettings(POSITIVE_BOUNDARY);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setAutoPlaySettings() with negative boundry
     */
    @Test
    public void test_setAutoPlaySettings_negative_boundry()throws Exception {
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass()
                .getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);
        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_AUTO_PLAY_SETTINGS, NEGATIVE_BOUNDARY);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_AUTO_PLAY_SETTINGS, NEGATIVE_BOUNDARY)).thenReturn(msg);
        Method reflectionMethod = mHandler.getClass()
                .getDeclaredMethod("obtainMessage");
        reflectionMethod.setAccessible(true);
        reflectionMethod.invoke(mHandler);
        mMediaHmiSettingsServiceInterface.setAutoPlaySettings(NEGATIVE_BOUNDARY);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test getAutoRadioSettings() with negative boundry
     */
    @Test
    public void test_getAutoRadioSettings_negative_boundry()throws RemoteException {
        when(mMediaSettingsServiceInterface.getAutoOnRadioSettings())
                .thenReturn(NEGATIVE_BOUNDARY);
        assertEquals(NEGATIVE_BOUNDARY, mMediaHmiSettingsServiceInterface
                .getAutoRadioSettings());
    }


    /**
     * @brief Method to test Method to test getEqualizerSettings()
     */
    @Test
    public void test_getEqualizerSettings() throws RemoteException {
        when(mMediaSettingsServiceInterface.getEqualizerSettings()).thenReturn(mEqualizerValues);
        assertEquals(mEqualizerValues, mMediaHmiSettingsServiceInterface.getEqualizerSettings());
    }

    /**
     * @brief Method to test getEqualizerSettings() with null
     */
    @Test
    public void test_getEqualizerSettings_null() throws RemoteException {
        EqualizerValues equalizerValues = null;
        when(mMediaSettingsServiceInterface.getEqualizerSettings()).thenReturn(equalizerValues);
        assertEquals(equalizerValues, mMediaHmiSettingsServiceInterface.getEqualizerSettings());
    }

    /**
     * @brief Method to test setEqualizerTrebleSettings()
     */
    @Test
    public void test_setEqualizerTrebleSettings() throws Exception {
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass().getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);

        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_EQUALIZER_TREBLE, mSoundSettingAdjest);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_EQUALIZER_TREBLE, mSoundSettingAdjest)).thenReturn(msg);

        Method reflectiomMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectiomMethod.setAccessible(true);
        reflectiomMethod.invoke(mHandler);

        mMediaHmiSettingsServiceInterface.setEqualizerTrebleSettings(mSoundSettingAdjest);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setEqualizerTrebleSettings() with null
     */
    @Test
    public void test_setEqualizerTrebleSettings_null() throws Exception {
        SoundSettingAdjust equalizerValues = null;
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass().getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);

        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_EQUALIZER_TREBLE, equalizerValues);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_EQUALIZER_TREBLE, equalizerValues)).thenReturn(msg);

        Method reflectiomMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectiomMethod.setAccessible(true);
        reflectiomMethod.invoke(mHandler);

        mMediaHmiSettingsServiceInterface.setEqualizerTrebleSettings(equalizerValues);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setEqualizerTrebleSettings() with valid value
     */
    @Test
    public void test_setEqualizerTrebleSettings_valid() throws Exception {
        SoundSettingAdjust equalizerValues = new SoundSettingAdjust(MediaConstants.KeyEvents.UP_EVENT, POSITIVE_BOUNDARY);
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass().getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);

        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_EQUALIZER_TREBLE, equalizerValues);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_EQUALIZER_TREBLE, equalizerValues)).thenReturn(msg);

        Method reflectiomMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectiomMethod.setAccessible(true);
        reflectiomMethod.invoke(mHandler);

        mMediaHmiSettingsServiceInterface.setEqualizerTrebleSettings(equalizerValues);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setEqualizerTrebleSettings() with invalid value
     */
    @Test
    public void test_setEqualizerTrebleSettings_invalid() throws Exception {
        SoundSettingAdjust equalizerValues = new SoundSettingAdjust(MediaConstants.KeyEvents.UP_EVENT, NEGATIVE_BOUNDARY);
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass().getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);

        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_EQUALIZER_TREBLE, equalizerValues);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_EQUALIZER_TREBLE, equalizerValues)).thenReturn(msg);

        Method reflectiomMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectiomMethod.setAccessible(true);
        reflectiomMethod.invoke(mHandler);

        mMediaHmiSettingsServiceInterface.setEqualizerTrebleSettings(equalizerValues);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setEqualizerMiddleSettings()
     */
    @Test
    public void test_setEqualizerMiddleSettings() throws Exception {
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass().getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);

        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_EQUALIZER_MIDDLE, mSoundSettingAdjest);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_EQUALIZER_MIDDLE, mSoundSettingAdjest)).thenReturn(msg);

        Method reflectiomMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectiomMethod.setAccessible(true);
        reflectiomMethod.invoke(mHandler);

        mMediaHmiSettingsServiceInterface.setEqualizerMiddleSettings(mSoundSettingAdjest);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setEqualizerMiddleSettings() with null
     */
    @Test
    public void test_setEqualizerMiddleSettings_null() throws Exception {
        SoundSettingAdjust equalizerValues = null;
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass().getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);

        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_EQUALIZER_MIDDLE, equalizerValues);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_EQUALIZER_MIDDLE, equalizerValues)).thenReturn(msg);

        Method reflectiomMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectiomMethod.setAccessible(true);
        reflectiomMethod.invoke(mHandler);

        mMediaHmiSettingsServiceInterface.setEqualizerMiddleSettings(equalizerValues);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setEqualizerMiddleSettings() with valid value
     */
    @Test
    public void test_setEqualizerMiddleSettings_valid() throws Exception {
        SoundSettingAdjust equalizerValues = new SoundSettingAdjust(MediaConstants.KeyEvents.UP_EVENT, POSITIVE_BOUNDARY);
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass().getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);

        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_EQUALIZER_MIDDLE, equalizerValues);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_EQUALIZER_MIDDLE, equalizerValues)).thenReturn(msg);

        Method reflectiomMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectiomMethod.setAccessible(true);
        reflectiomMethod.invoke(mHandler);

        mMediaHmiSettingsServiceInterface.setEqualizerMiddleSettings(equalizerValues);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setEqualizerMiddleSettings() with invalid value negative value
     */
    @Test
    public void test_setEqualizerMiddleSettings_negative_boundary() throws Exception {
        SoundSettingAdjust equalizerValues = new SoundSettingAdjust(MediaConstants.KeyEvents.UP_EVENT, NEGATIVE_BOUNDARY);
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass().getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);

        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_EQUALIZER_MIDDLE, equalizerValues);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_EQUALIZER_TREBLE, equalizerValues)).thenReturn(msg);

        Method reflectiomMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectiomMethod.setAccessible(true);
        reflectiomMethod.invoke(mHandler);

        mMediaHmiSettingsServiceInterface.setEqualizerMiddleSettings(equalizerValues);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setEqualizerMiddleSettings() with invalid value postive value
     */
    @Test
    public void test_setEqualizerMiddleSettings_positive_boundary() throws Exception {
        SoundSettingAdjust equalizerValues = new SoundSettingAdjust(MediaConstants.KeyEvents.
                UP_EVENT, POSITIVE_BOUNDARY);
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass().getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);

        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest.
                HMI_REQUEST_EQUALIZER_MIDDLE, equalizerValues);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_EQUALIZER_MIDDLE,
                equalizerValues)).thenReturn(msg);

        Method reflectiomMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectiomMethod.setAccessible(true);
        reflectiomMethod.invoke(mHandler);

        mMediaHmiSettingsServiceInterface.setEqualizerMiddleSettings(equalizerValues);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setEqualizerBassSettings()
     */
    @Test
    public void test_setEqualizerBassSettings() throws Exception {
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass().
                getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);

        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_EQUALIZER_BASS,
                mSoundSettingAdjest);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_EQUALIZER_BASS,
                mSoundSettingAdjest)).thenReturn(msg);

        Method reflectiomMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectiomMethod.setAccessible(true);
        reflectiomMethod.invoke(mHandler);

        mMediaHmiSettingsServiceInterface.setEqualizerBassSettings(mSoundSettingAdjest);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setEqualizerBassSettings() with null
     */
    @Test
    public void test_setEqualizerBassSettings_null() throws Exception {
        SoundSettingAdjust equalizerValues = null;
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass().
                getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);

        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_EQUALIZER_BASS,
                equalizerValues);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_EQUALIZER_BASS,
                equalizerValues)).thenReturn(msg);

        Method reflectiomMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectiomMethod.setAccessible(true);
        reflectiomMethod.invoke(mHandler);

        mMediaHmiSettingsServiceInterface.setEqualizerBassSettings(equalizerValues);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setEqualizerBassSettings() with valid value
     */
    @Test
    public void test_setEqualizerBassSettings_valid() throws Exception {
        SoundSettingAdjust equalizerValues = new SoundSettingAdjust(MediaConstants.
                KeyEvents.UP_EVENT, POSITIVE_BOUNDARY);
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass().
                getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);

        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_EQUALIZER_BASS,
                equalizerValues);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_EQUALIZER_BASS,
                equalizerValues)).thenReturn(msg);

        Method reflectiomMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectiomMethod.setAccessible(true);
        reflectiomMethod.invoke(mHandler);

        mMediaHmiSettingsServiceInterface.setEqualizerBassSettings(equalizerValues);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setEqualizerMiddleSettings() with invalid value negative boundary
     */
    @Test
    public void test_setEqualizerBassSettings_negative_boundary() throws Exception {
        SoundSettingAdjust equalizerValues = new SoundSettingAdjust(MediaConstants.
                KeyEvents.UP_EVENT, NEGATIVE_BOUNDARY);
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass().
                getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);

        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_EQUALIZER_BASS,
                equalizerValues);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_EQUALIZER_BASS,
                equalizerValues)).thenReturn(msg);

        Method reflectiomMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectiomMethod.setAccessible(true);
        reflectiomMethod.invoke(mHandler);

        mMediaHmiSettingsServiceInterface.setEqualizerBassSettings(equalizerValues);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setEqualizerMiddleSettings() with invalid value positive boundary
     */
    @Test
    public void test_setEqualizerBassSettings_positive_boundary() throws Exception {
        SoundSettingAdjust equalizerValues = new SoundSettingAdjust(MediaConstants.
                KeyEvents.UP_EVENT, POSITIVE_BOUNDARY);
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass().
                getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);

        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_EQUALIZER_BASS,
                equalizerValues);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_EQUALIZER_BASS,
                equalizerValues)).thenReturn(msg);

        Method reflectiomMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectiomMethod.setAccessible(true);
        reflectiomMethod.invoke(mHandler);

        mMediaHmiSettingsServiceInterface.setEqualizerBassSettings(equalizerValues);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test getAuxVolOffsetSettings()
     */
    @Test
    public void test_getAuxVolOffsetSettings() throws RemoteException {
        when(mMediaSettingsServiceInterface.getAuxVolumeOffsetSettings())
                .thenReturn(MediaConstants.CONST_ZERO);
        assertEquals(MediaConstants.CONST_ZERO, mMediaHmiSettingsServiceInterface.
                getAuxVolOffsetSettings());
    }

    /**
     * @brief Method to test getAuxVolOffsetSettings() with invalid
     */
    @Test
    public void test_getAuxVolOffsetSettings_invalid() throws RemoteException {
        when(mMediaSettingsServiceInterface.getAuxVolumeOffsetSettings())
                .thenReturn(NEGATIVE_BOUNDARY);
        assertEquals(NEGATIVE_BOUNDARY, mMediaHmiSettingsServiceInterface.
                getAuxVolOffsetSettings());

    }

    /**
     * @brief Method to test setAuxVolOffsetSettings()
     */
    @Test
    public void test_setAuxVolOffsetSettings() throws Exception {
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass().
                getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);

        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest.
                HMI_REQUEST_AUX_VOLUME_OFFSET, mSoundSettingAdjest);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_AUX_VOLUME_OFFSET,
                mSoundSettingAdjest)).thenReturn(msg);

        Method reflectiomMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectiomMethod.setAccessible(true);
        reflectiomMethod.invoke(mHandler);

        mMediaHmiSettingsServiceInterface.setAuxVolOffsetSettings(mSoundSettingAdjest);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setAuxVolOffsetSettings()with null
     */
    @Test
    public void test_setAuxVolOffsetSettings_null() throws Exception {
        SoundSettingAdjust soundSettingAdjust = null;
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass().getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);

        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_AUX_VOLUME_OFFSET,
                soundSettingAdjust);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_AUX_VOLUME_OFFSET,
                soundSettingAdjust)).thenReturn(msg);

        Method reflectiomMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectiomMethod.setAccessible(true);
        reflectiomMethod.invoke(mHandler);

        mMediaHmiSettingsServiceInterface.setAuxVolOffsetSettings(soundSettingAdjust);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }
    /**
     * @brief Method to test setEqualizerBassSettings() with valid value
     */
    @Test
    public void test_setAuxVolOffsetSettings_valid() throws Exception {
        SoundSettingAdjust auxVolumeValues = new SoundSettingAdjust(MediaConstants.KeyEvents.
                UP_EVENT, POSITIVE_BOUNDARY);
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass().
                getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);

        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest.
                HMI_REQUEST_AUX_VOLUME_OFFSET, auxVolumeValues);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest.
                HMI_REQUEST_AUX_VOLUME_OFFSET, auxVolumeValues)).thenReturn(msg);

        Method reflectiomMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectiomMethod.setAccessible(true);
        reflectiomMethod.invoke(mHandler);

        mMediaHmiSettingsServiceInterface.setAuxVolOffsetSettings(auxVolumeValues);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setAuxVolOffsetSettings() with invalid value
     */
    @Test
    public void test_setAuxVolOffsetSettings_invalid() throws Exception {
        SoundSettingAdjust auxVolumeValues = new SoundSettingAdjust(MediaConstants.KeyEvents.
                UP_EVENT, NEGATIVE_BOUNDARY);
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass().
                getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);

        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest.
                HMI_REQUEST_AUX_VOLUME_OFFSET, auxVolumeValues);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest.HMI_REQUEST_AUX_VOLUME_OFFSET,
                auxVolumeValues)).thenReturn(msg);

        Method reflectiomMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectiomMethod.setAccessible(true);
        reflectiomMethod.invoke(mHandler);

        mMediaHmiSettingsServiceInterface.setAuxVolOffsetSettings(auxVolumeValues);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setAutoPlaySettings() with ON
     * @throws Exception: Handle Exception
     */
    @Test
    public void test_setAutoPlaySettings_on() throws Exception {
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass()
                .getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);
        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_AUTO_PLAY_SETTINGS, Constants.AutoPlayStatus.AUTO_PLAY_ON);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_AUTO_PLAY_SETTINGS, Constants.AutoPlayStatus.AUTO_PLAY_ON))
                .thenReturn(msg);
        Method reflectionMethod = mHandler.getClass()
                .getDeclaredMethod("obtainMessage");
        reflectionMethod.setAccessible(true);
        reflectionMethod.invoke(mHandler);

        mMediaHmiSettingsServiceInterface.setAutoPlaySettings(Constants
                .AutoPlayStatus.AUTO_PLAY_ON);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setAutoPlaySettings() with OFF
     * @throws Exception: Handle Exception
     */
    @Test
    public void test_setAutoPlaySettings_off() throws Exception {
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass()
                .getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);
        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_AUTO_PLAY_SETTINGS, Constants.AutoPlayStatus.AUTO_PLAY_OFF);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_AUTO_PLAY_SETTINGS, Constants.AutoPlayStatus.AUTO_PLAY_OFF))
                .thenReturn(msg);
        Method refAutoPlayOffMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        refAutoPlayOffMethod.setAccessible(true);
        refAutoPlayOffMethod.invoke(mHandler);
        mMediaHmiSettingsServiceInterface
                .setAutoPlaySettings(Constants.AutoPlayStatus.AUTO_PLAY_OFF);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setAutoPlaySettings() with Recall Last
     * @throws Exception: Handle Exception
     */
    @Test
    public void test_setAutoPlaySettings_recall() throws Exception {
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass()
                .getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);
        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_AUTO_PLAY_SETTINGS, Constants.AutoRadioStatus.AUTO_RADIO_ON);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_AUTO_PLAY_SETTINGS, Constants.AutoRadioStatus.AUTO_RADIO_ON))
                .thenReturn(msg);
        Method reflectionMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectionMethod.setAccessible(true);
        reflectionMethod.invoke(mHandler);
        mMediaHmiSettingsServiceInterface
                .setAutoPlaySettings(Constants.AutoRadioStatus.AUTO_RADIO_ON);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setLoudnessSettings() with ON
     * @throws Exception: Handle Exception
     */
    @Test
    public void test_setLoudnessSettings_on () throws Exception {
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass()
                .getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);
        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_LOUDNESS_ON_SETTINGS, Constants.LoudnessStatus.LOUDNESS_SETTING_OFF);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_LOUDNESS_ON_SETTINGS, Constants.LoudnessStatus.LOUDNESS_SETTING_ON))
                .thenReturn(msg);
        Method reflectionMethod = mHandler.getClass()
                .getDeclaredMethod("obtainMessage");
        reflectionMethod.setAccessible(true);
        reflectionMethod.invoke(mHandler);

        mMediaHmiSettingsServiceInterface.setLoudnessSettings(Constants
                .LoudnessStatus.LOUDNESS_SETTING_ON);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setLoudnessSettings() with OFF
     * @throws Exception: Handle Exception
     */
    @Test
    public void test_setLoudnessSettings_off() throws Exception {
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass()
                .getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);
        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_LOUDNESS_ON_SETTINGS, Constants.LoudnessStatus.LOUDNESS_SETTING_OFF);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_LOUDNESS_ON_SETTINGS, Constants.LoudnessStatus.LOUDNESS_SETTING_ON))
                .thenReturn(msg);
        Method refLoudnessOffMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        refLoudnessOffMethod.setAccessible(true);
        refLoudnessOffMethod.invoke(mHandler);
        mMediaHmiSettingsServiceInterface
                .setLoudnessSettings(Constants.LoudnessStatus.LOUDNESS_SETTING_OFF);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }


    /**
     * @brief Method to test setRadioOffWithDoorSettings() with ON
     * @throws Exception: Handle Exception
     */
    @Test
    public void test_setRadioOffWithDoorSettings_on() throws Exception {
        Field reflectionField = mMediaHmiSettingsServiceInterface.getClass()
                .getDeclaredField("mAsyncTaskHandler");
        reflectionField.setAccessible(true);
        reflectionField.set(mMediaHmiSettingsServiceInterface, mHandler);
        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_AUTO_PLAY_SETTINGS, Constants
                .RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_ON);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_AUTO_PLAY_SETTINGS, Constants
                .RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_ON))
                .thenReturn(msg);
        Method reflectionMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectionMethod.setAccessible(true);
        reflectionMethod.invoke(mHandler);
        mMediaHmiSettingsServiceInterface
                .setRadioOffWithDoorSettings(Constants
                        .RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_ON);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setRadioOffWithDoorSettings() with OFF
     * @throws Exception: Handle Exception
     */
    @Test
    public void test_setRadioOffWithDoorSettings_off() throws Exception {
        Field refField = mMediaHmiSettingsServiceInterface.getClass()
                .getDeclaredField("mAsyncTaskHandler");
        refField.setAccessible(true);
        refField.set(mMediaHmiSettingsServiceInterface, mHandler);
        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_AUTO_PLAY_SETTINGS, Constants
                .RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_OFF);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_AUTO_PLAY_SETTINGS, Constants
                .RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_OFF))
                .thenReturn(msg);
        Method reflectionMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectionMethod.setAccessible(true);
        reflectionMethod.invoke(mHandler);
        mMediaHmiSettingsServiceInterface
                .setRadioOffWithDoorSettings(Constants.RadioOffWithDoorStatus
                        .RADIO_OFF_WITH_DOOR_OFF);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setAutoRadioSettings() with OFF
     * @throws Exception: Handle Exception
     */
    @Test
    public void test_setAutoRadioSettings_off() throws Exception {
        Field refField = mMediaHmiSettingsServiceInterface.getClass()
                .getDeclaredField("mAsyncTaskHandler");
        refField.setAccessible(true);
        refField.set(mMediaHmiSettingsServiceInterface, mHandler);
        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_AUTO_PLAY_SETTINGS, Constants.AutoRadioStatus.AUTO_RADIO_OFF);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_AUTO_PLAY_SETTINGS, Constants.AutoRadioStatus.AUTO_RADIO_OFF))
                .thenReturn(msg);
        Method reflectionMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectionMethod.setAccessible(true);
        reflectionMethod.invoke(mHandler);
        mMediaHmiSettingsServiceInterface
                .setAutoRadioSettings(Constants.AutoRadioStatus.AUTO_RADIO_OFF);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setAutoRadioSettings() with ON
     * @throws Exception: Handle Exception
     */
    @Test
    public void test_setAutoRadioSettings_on() throws Exception {
        Field refField = mMediaHmiSettingsServiceInterface.getClass()
                .getDeclaredField("mAsyncTaskHandler");
        refField.setAccessible(true);
        refField.set(mMediaHmiSettingsServiceInterface, mHandler);
        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_AUTO_PLAY_SETTINGS, Constants.AutoRadioStatus.AUTO_RADIO_ON);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_AUTO_PLAY_SETTINGS, Constants.AutoRadioStatus.AUTO_RADIO_ON))
                .thenReturn(msg);
        Method reflectionMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectionMethod.setAccessible(true);
        reflectionMethod.invoke(mHandler);
        mMediaHmiSettingsServiceInterface
                .setAutoRadioSettings(Constants.AutoRadioStatus.AUTO_RADIO_ON);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test setAutoRadioSettings() with Recall Last
     * @throws Exception: Handle Exception
     */
    @Test
    public void test_setAutoRadioSettings_recall() throws Exception {
        Field refField = mMediaHmiSettingsServiceInterface.getClass()
                .getDeclaredField("mAsyncTaskHandler");
        refField.setAccessible(true);
        refField.set(mMediaHmiSettingsServiceInterface, mHandler);
        Message msg = mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_AUTO_PLAY_SETTINGS, Constants.AutoRadioStatus.AUTO_RADIO_RECALL_LAST);
        when(mHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_AUTO_PLAY_SETTINGS, Constants.AutoRadioStatus.AUTO_RADIO_RECALL_LAST))
                .thenReturn(msg);
        Method reflectionMethod = mHandler.getClass().getDeclaredMethod("obtainMessage");
        reflectionMethod.setAccessible(true);
        reflectionMethod.invoke(mHandler);
        mMediaHmiSettingsServiceInterface
                .setAutoRadioSettings(Constants.AutoRadioStatus.AUTO_RADIO_RECALL_LAST);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(msg);
    }

    /**
     * @brief Method to test getAutoPlaySettings() with OFF
     * @throws RemoteException: Handle RemoteException
     */
    @Test
    public void test_getAutoPlaySettings_on() throws RemoteException {
        when(mMediaSettingsServiceInterface.getAutoPlaySettings())
                .thenReturn(Constants.AutoPlayStatus.AUTO_PLAY_OFF);
        assertEquals(Constants.AutoPlayStatus.AUTO_PLAY_OFF, mMediaHmiSettingsServiceInterface
                .getAutoPlaySettings());
    }

    /**
     * @brief Method to test getAutoPlaySettings() with ON
     * @throws RemoteException: Handle RemoteException
     */
    @Test
    public void test_getAutoPlaySettings_off() throws RemoteException {
        when(mMediaSettingsServiceInterface.getAutoPlaySettings())
                .thenReturn(Constants.AutoPlayStatus.AUTO_PLAY_ON);
        assertEquals(Constants.AutoPlayStatus.AUTO_PLAY_ON, mMediaHmiSettingsServiceInterface
                .getAutoPlaySettings());
    }

    /**
     * @brief Method to test getAutoPlaySettings() with Recall
     * @throws RemoteException: Handle RemoteException
     */
    @Test
    public void test_getAutoPlaySettings_recall() throws RemoteException {
        when(mMediaSettingsServiceInterface.getAutoPlaySettings())
                .thenReturn(Constants.AutoRadioStatus.AUTO_RADIO_ON);
        assertEquals(Constants.AutoRadioStatus.AUTO_RADIO_ON,
                mMediaHmiSettingsServiceInterface.getAutoPlaySettings());
    }

    /**
     * @brief Method to test getAutoPlaySettings() with OFF
     * @throws RemoteException: Handle RemoteException
     */
    @Test
    public void test_getLoudnessSettings_on () throws RemoteException {
        when(mMediaSettingsServiceInterface.getLoudnessSettings())
                .thenReturn(Constants.LoudnessStatus.LOUDNESS_SETTING_OFF);
        assertEquals(Constants.LoudnessStatus.LOUDNESS_SETTING_OFF, mMediaHmiSettingsServiceInterface
                .getLoudnessSettings());
    }

    /**
     * @brief Method to test getAutoPlaySettings() with ON
     * @throws RemoteException: Handle RemoteException
     */
    @Test
    public void test_getLoudnessSettings_off () throws RemoteException {
        when(mMediaSettingsServiceInterface.getLoudnessSettings())
                .thenReturn(Constants.AutoPlayStatus.AUTO_PLAY_ON);
        assertEquals(Constants.LoudnessStatus.LOUDNESS_SETTING_ON, mMediaHmiSettingsServiceInterface
                .getLoudnessSettings());
    }


    /**
     * @brief Method to test getAutoRadioSettings() with OFF
     * @throws RemoteException: Handle RemoteException
     */
    @Test
    public void test_getAutoRadioSettings_on() throws RemoteException {
        when(mMediaSettingsServiceInterface.getAutoPlaySettings())
                .thenReturn(Constants.AutoRadioStatus.AUTO_RADIO_OFF);
        assertEquals(Constants.AutoRadioStatus.AUTO_RADIO_OFF, mMediaHmiSettingsServiceInterface
                .getAutoPlaySettings());
    }

    /**
     * @brief Method to test getAutoRadioSettings() with ON
     * @throws RemoteException: Handle RemoteException
     */
    @Test
    public void test_getAutoRadioSettings_off() throws RemoteException {
        when(mMediaSettingsServiceInterface.getAutoPlaySettings())
                .thenReturn(Constants.AutoRadioStatus.AUTO_RADIO_OFF);
        assertEquals(Constants.AutoRadioStatus.AUTO_RADIO_OFF, mMediaHmiSettingsServiceInterface
                .getAutoPlaySettings());
    }

    /**
     * @brief Method to test getAutoRadioSettings() with Recall
     * @throws RemoteException: Handle RemoteException
     */
    @Test
    public void test_getAutoRadioSettings_recall() throws RemoteException {
        when(mMediaSettingsServiceInterface.getAutoPlaySettings())
                .thenReturn(Constants.AutoRadioStatus.AUTO_RADIO_OFF);
        assertEquals(Constants.AutoRadioStatus.AUTO_RADIO_OFF, mMediaHmiSettingsServiceInterface
                .getAutoPlaySettings());
    }

    /**
     * @brief Method to test getRadioOffWithDoorSettings() with OFF
     * @throws RemoteException: Handle RemoteException
     */
    @Test
    public void test_getRadioOffWithDoorSettings_off() throws RemoteException {
        when(mMediaSettingsServiceInterface.getRadioOffWithDoorSettings())
                .thenReturn(Constants.RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_OFF);
        assertEquals(Constants.RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_OFF,
                mMediaHmiSettingsServiceInterface.getRadioOffWithDoorSettings());
    }

    /**
     * @brief Method to test getRadioOffWithDoorSettings() with ON
     * @throws RemoteException: Handle RemoteException
     */
    @Test
    public void test_getRadioOffWithDoorSettings_on() throws RemoteException {
        when(mMediaSettingsServiceInterface.getRadioOffWithDoorSettings())
                .thenReturn(Constants.RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_ON);
        assertEquals(Constants.RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_ON,
                mMediaHmiSettingsServiceInterface.getRadioOffWithDoorSettings());
    }

    /**
     * @brief Method to test getAllVolumeLevel() with ON
     * @throws RemoteException: Handle RemoteException
     */
    @Test
    public void test_getAllVolumeLevel() throws RemoteException {
        mMediaHmiSettingsServiceInterface.getAllVolumeLevel(5);
    }

    /**
     * @brief Method to test setVolumeGroupVolLevel()
     * @throws RemoteException: Handle RemoteException
     */
    @Test
    public void test_setVolumeGroupVolLevel() throws RemoteException {
        VolumeData volumeData=mock(VolumeData.class);
        mMediaHmiSettingsServiceInterface.setVolumeGroupVolLevel(volumeData);
    }

    /**
     * @brief Method to test isSettingAbsent()
     * @throws RemoteException: Handle RemoteException
     */
    @Test
    public void test_isSettingAbsent() throws RemoteException {
        Map map = Mockito.spy(Map.class);
        when(mMediaSettingsInterface.getSettingsPresence()).thenReturn(map);
        assertEquals(true, mMediaHmiSettingsServiceInterface.isSettingAbsent(1));
    }

    /**
     * @brief Method to test isSettingAbsent()
     * @throws RemoteException: Handle RemoteException
     */
    @Test
    public void test_getCurrentSettings() throws RemoteException {
        MediaSettingsValues mediaSettingsValues=mock(MediaSettingsValues.class);

        mMediaHmiSettingsServiceInterface.getCurrentSettings();
    }



    /**
     * @brief Method to test startAsyncTaskHandler()
     * @throws RemoteException: Handle Exception
     */
    @Test
    public void test_startAsyncTaskHandler() throws Exception {

        Method startAsyncTaskHandler =mMediaHmiSettingsServiceInterface.getClass().getDeclaredMethod("startAsyncTaskHandler");

        startAsyncTaskHandler.setAccessible(true);
        startAsyncTaskHandler.invoke(mMediaHmiSettingsServiceInterface);

        Field mAsyncTaskHandler=mMediaHmiSettingsServiceInterface.getClass().getDeclaredField("mAsyncTaskHandler");
        mAsyncTaskHandler.setAccessible(true);

        Object obj=mAsyncTaskHandler.get(mMediaHmiSettingsServiceInterface);

        Method handleMessage=obj.getClass().getDeclaredMethod("handleMessage",Message.class);
        handleMessage.setAccessible(true);
        Message msg=new Message();
        IMediaSettingsInterface  mMediaSettingsInterface=mock(IMediaSettingsInterface.class);
        Field field =mMediaHmiSettingsServiceInterface.getClass().getDeclaredField("mMediaSettingsInterface");
        field.setAccessible(true);
        field.set(mMediaHmiSettingsServiceInterface,mMediaSettingsInterface);

        MediaHmiData mediaHmiData=mock(MediaHmiData.class);

        Field hmiData =mMediaHmiSettingsServiceInterface.getClass().getDeclaredField("mMediaHmiData");
        hmiData.setAccessible(true);
        hmiData.set(mMediaHmiSettingsServiceInterface,mediaHmiData);
        when(mediaHmiData.isServiceReady()).thenReturn(true);

        SoundSettingAdjust soundSettingAdjust =mock(SoundSettingAdjust.class);
        VolumeData volumeData=mock(VolumeData.class);
        BalanceFadeValues balanceFadeValues=mock(BalanceFadeValues.class);
        msg.obj=balanceFadeValues;
        msg.what=10;
        handleMessage.invoke(obj,msg);

        for(int i=11;i<40;i++)
        {
            msg.obj=i;
            if(i>15 && i<20){

                msg.obj=soundSettingAdjust;
            }
            else if(i==28){
                msg.obj=volumeData;
            }


            msg.what=i;
            handleMessage.invoke(obj,msg);
        }

    }
}