package com.mitsubishielectric.ahu.efw.audiomanagement;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;

public interface AmmService {

    boolean requestAudioSettingFromVCPU();

    AudioModeManager.AudioSettings getAudioSettings();

    void runRequest(int audioSourceId, int requestType, Object parameter, String clientId);

    boolean isAudioModeManagerStarted();

    void registerAudioCallback(int audioSourceId, IAudioModeServiceEntertainmentCallback callback);

    void registerAudioCallback(int audioSourceId, IAudioModeServiceInformationCallback callback);

    boolean unregisterAudioCallback(int audioSourceId,
            IAudioModeServiceInformationCallback callback);

    void registerAudioCallback(int audioSourceId, IAudioModeServiceTACallback callback);

    boolean unregisterAudioCallback(int audioSourceId, IAudioModeServiceTACallback callback);
}
