package com.siriusxm.emma.platform.audiostatus;

public class NullAudioStreamSelectCoordinator implements IAudioStreamSelectCoordinator {

    @Override
    public void updateSelectedAudioStream(int selectedStreamId) {}

    @Override
    public void onAudioStreamSelectGranted(AudioStreamId grantedStreamId) {}
}
