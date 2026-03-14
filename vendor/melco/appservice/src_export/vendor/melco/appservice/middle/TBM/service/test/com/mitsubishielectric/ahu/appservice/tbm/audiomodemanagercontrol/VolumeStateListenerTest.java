/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.tbm.audiomodemanagercontrol;

import static junit.framework.TestCase.assertEquals;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class VolumeStateListenerTest {
    private static final int DEFAULT_VOLUME = 19;
    private static final int UNKNOWN_VOLUME = 0;
    private VolumeStateListener mVolumeStateListener;

    @Before
    public void setUp() {
        mVolumeStateListener = new VolumeStateListener();
    }

    @Test
    public void testGetNewVolume() {
        final int volume = 42;
        mVolumeStateListener.onVolumeStateChanged(AudioModeManager.VOLUME_GROUP_PHONE, volume, true);

        final int value = mVolumeStateListener.getVolume(AudioModeManager.VOLUME_GROUP_PHONE);
        assertEquals(value, volume);
    }

    @Test
    public void testGetDefaultVolume() {
        final int value = mVolumeStateListener.getVolume(AudioModeManager.VOLUME_GROUP_PHONE);
        assertEquals(value, UNKNOWN_VOLUME);
    }

    @Test
    public void testSetNewVolume() {
        final int volume = 42;
        mVolumeStateListener.onVolumeStateChanged(AudioModeManager.VOLUME_GROUP_PHONE,
                                                  12, true);
        mVolumeStateListener.onVolumeStateChanged(AudioModeManager.VOLUME_GROUP_PHONE, volume, false);
        final int value = mVolumeStateListener.getVolume(AudioModeManager.VOLUME_GROUP_PHONE);
        assertEquals(value, volume);
    }

    @Test
    public void testNonDefaultVolumeGroupNotification() {
        int navigationGroupVolume = 24;
        mVolumeStateListener.onVolumeStateChanged(AudioModeManager.VOLUME_GROUP_NAVIGATION,
                navigationGroupVolume, true);
        assertEquals(navigationGroupVolume, mVolumeStateListener
                .getVolume(AudioModeManager.VOLUME_GROUP_NAVIGATION));
    }

    @Test
    public void testDefaultVolumeNotChangedByUserNotification() {
        mVolumeStateListener.onVolumeStateChanged(AudioModeManager.VOLUME_GROUP_PHONE,
                DEFAULT_VOLUME, false);
        assertEquals(DEFAULT_VOLUME, mVolumeStateListener
                .getVolume(AudioModeManager.VOLUME_GROUP_PHONE));
    }
}
