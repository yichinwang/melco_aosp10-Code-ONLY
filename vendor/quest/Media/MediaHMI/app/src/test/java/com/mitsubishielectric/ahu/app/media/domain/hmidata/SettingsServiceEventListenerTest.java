/**
 * @file       SettingsServiceEventListenerTest.java
 * @brief      This file contains test implementation of SettingsServiceEventListener class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Kiran
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata;


import android.content.Context;

import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaSettingsListener;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VolumeData;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.configuration.IMockitoConfiguration;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief Test for SettingsServiceEventListener class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({SettingsServiceEventListener.class})

public class SettingsServiceEventListenerTest extends MediaBaseTest {

    /**
     * Variable to store mock object of SettingsServiceEventListener
     */
    SettingsServiceEventListener mMediaSettingsServiceEventListener;

    /**
     * Variable to store mock object of mServiceEventHandler
     */
    @Mock
    ServiceEventHandler mServiceEventHandler;

    /**
     * Variable to store mock object of mMediaSettingsListener
     */
    IMediaSettingsListener mMediaSettingsListener;

    /**
     * Variable to store mock object of BalanceFadeValues
     */
    @Mock
    BalanceFadeValues mBalanceFadeValues;

    /**
     * Variable to store mock object of EqualizerValues
     */
    @Mock
    EqualizerValues EqualizerValues;


    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        mMediaSettingsServiceEventListener = new SettingsServiceEventListener(mServiceEventHandler);
        mMediaSettingsListener = Whitebox.getInternalState(mMediaSettingsServiceEventListener,
                "mMediaSettingsListener");
    }

    /**
     * @brief Method to test getMediaSettingsListener()
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getMediaSettingsListener() throws Exception {
        Field mMediaSettingsServiceListenerField = mMediaSettingsServiceEventListener.getClass().
                getDeclaredField("mMediaSettingsListener");
        mMediaSettingsServiceListenerField.setAccessible(true);
        IMediaSettingsListener iMediaListener = (IMediaSettingsListener) mMediaSettingsServiceListenerField.
                get(mMediaSettingsServiceEventListener);
        assertEquals(iMediaListener, mMediaSettingsServiceEventListener.getMediaSettingsListener());
    }


    /**
     * @brief Method to test notifyBalanceFadeStatus()
     */
    @Test
    public void test_notifyBalanceFadeStatus() throws Exception {
        FieldSetter.setField(mMediaSettingsServiceEventListener,
                SettingsServiceEventListener.class.getDeclaredField("mServiceEventHandler"),
                mServiceEventHandler);
        FieldSetter.setField(mMediaSettingsServiceEventListener,
                SettingsServiceEventListener.class.getDeclaredField("mMediaSettingsListener"),
                mMediaSettingsListener);
        mMediaSettingsListener.notifyBalanceFadeStatus(mBalanceFadeValues);
    }


    /**
     * @brief Method to test notifyEqualizerStatus()
     */
    @Test
    public void test_notifyEqualizerStatus() throws Exception {
        mMediaSettingsListener.notifyEqualizerStatus(EqualizerValues);
    }

    /**
     * @brief Method to test notifySpeedAdjustedVolStatus()
     */
    @Test
    public void test_notifySpeedAdjustedVolStatus() throws Exception {
        mMediaSettingsListener.notifySpeedAdjustedVolStatus(1);
    }

    /**
     * @brief Method to test notifyAuxVolOffsetStatus()
     */
    @Test
    public void test_notifyAuxVolOffsetStatus() throws Exception {
        mMediaSettingsListener.notifyAuxVolOffsetStatus(1);
    }

    /**
     * @brief Method to test notifySurroundSoundStatus()
     */
    @Test
    public void test_notifySurroundSoundStatus() throws Exception {
        mMediaSettingsListener.notifySurroundSoundStatus(1);
    }

    /**
     * @brief Method to test notifyAutoPlayStatus()
     */
    @Test
    public void test_notifyAutoPlayStatus() throws Exception {
        mMediaSettingsListener.notifyAutoPlayStatus(1);
    }

    /**
     * @brief Method to test notifyRadioOffWithDoorStatus()
     */
    @Test
    public void test_notifyRadioOffWithDoorStatus() throws Exception {
        mMediaSettingsListener.notifyRadioOffWithDoorStatus(1);
    }

    /**
     * @brief Method to test notifyAutoOnRadioStatus()
     */
    @Test
    public void test_notifyAutoOnRadioStatus() throws Exception {
        mMediaSettingsListener.notifyAutoOnRadioStatus(1);
    }

    /**
     * @brief Method to test notifyLoudnessStatus()
     */
    @Test
    public void test_notifyLoudnessStatus() throws Exception {
        mMediaSettingsListener.notifyLoudnessStatus(1);
    }

    /**
     * @brief Method to test notifyVolumeAdjustment()
     */
    @Test
    public void test_notifyVolumeAdjustment() throws Exception {
        mMediaSettingsListener.notifyVolumeAdjustment(1,1);
    }

    /**
     * @brief Method to test notifyAllVolumeLevel()
     */
    @Test
    public void test_notifyAllVolumeLevel() throws Exception {
        mMediaSettingsListener.notifyAllVolumeLevel(mock(VolumeData.class));
    }

    /**
     * @brief Method to test onSurroundSoundAvailabilityChange()
     */
    @Test
    public void test_onSurroundSoundAvailabilityChange() throws Exception {
        mMediaSettingsListener.onSurroundSoundAvailabilityChange(true);

        when(ServiceInterfaceManager.getInstance().getMediaHmiData().isServiceReady()).thenReturn(true);
        mMediaSettingsListener.onSurroundSoundAvailabilityChange(true);
    }

    /**
     * @brief Method to test notifySourceChange()
     */
    @Test
    public void test_notifySourceChange() throws Exception {
        mMediaSettingsListener.notifySourceChange(1);
    }


}
