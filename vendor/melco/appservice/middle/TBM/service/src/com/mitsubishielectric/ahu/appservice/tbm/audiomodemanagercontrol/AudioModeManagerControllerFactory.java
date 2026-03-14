/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.audiomodemanagercontrol;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.ITBMConfigurationProvider;

import java.util.Objects;

/**
 * This class creates appropriated object of AudioModeManagerController
 * depends on the value of PROXI_USB_CONNECTION
 */
public final class AudioModeManagerControllerFactory implements IAudioModeManagerControllerFactory {

    private final AudioModeManagerAdapter mAudioModeManagerAdapter;
    private final ITBMConfigurationProvider mTbmConfigurationProvider;

    public AudioModeManagerControllerFactory(AudioModeManagerAdapter audioModeManagerAdapter,
            ITBMConfigurationProvider itbmConfigurationProvider) {
        mAudioModeManagerAdapter = Objects.requireNonNull(audioModeManagerAdapter, "TBM." +
                "AudioModeManagerControllerFactory: AudioModeManagerAdapter should be not null");
        mTbmConfigurationProvider = Objects.requireNonNull(itbmConfigurationProvider, "TBM." +
                "AudioModeManagerControllerFactory: ITBMConfigurationProvider should be not null");
    }

    @Override
    public IAudioModeManagerController create() {
        if (mTbmConfigurationProvider.getUsbConnectionPresent()) {
            return new AudioModeManagerController(mAudioModeManagerAdapter);
        } else {
            return new DummyAudioModeManagerController();
        }
    }

}
