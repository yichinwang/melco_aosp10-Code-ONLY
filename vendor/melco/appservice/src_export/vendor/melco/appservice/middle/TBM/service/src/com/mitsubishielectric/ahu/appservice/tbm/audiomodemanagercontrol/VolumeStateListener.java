/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.audiomodemanagercontrol;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;

import java.util.HashMap;
import java.util.Map;

/**
 * Implementation of volume state events listener from AudioModeManager
 */
public final class VolumeStateListener implements AudioModeManager.OnVolumeStateListener {
    // Key is VolumeGroup, value is volume
    private final Map<Integer, Integer> mVolumes = new HashMap<>();

    @Override
    public void onVolumeStateChanged(int volumeGroup, int volumeLevel, boolean changedByUser) {
        if (mVolumes.containsKey(volumeGroup)) {
            mVolumes.replace(volumeGroup, volumeLevel);
        } else {
            mVolumes.put(volumeGroup, volumeLevel);
        }
    }

    public int getVolume(int group) {
        return (mVolumes.containsKey(group) ? mVolumes.get(group) : 0);
    }

    void initPhoneGroupVolume(int volume) {
        mVolumes.put(AudioModeManager.VOLUME_GROUP_PHONE, volume);
    }
}
