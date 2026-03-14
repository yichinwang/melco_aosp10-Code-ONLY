package com.siriusxm.emma.platform.audiostatus;

public interface IAudioStreamSelectCoordinator {

    enum AudioStreamId {
        SXM_SAT_STREAM,
        SXM_IP_STREAM,
        SXM_UNKNOWN_STREAM
    }

    void updateSelectedAudioStream(int selectedStreamId);

    void onAudioStreamSelectGranted(AudioStreamId grantedStreamId);
}
