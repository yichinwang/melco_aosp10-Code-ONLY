package com.siriusxm.emma.platform.audiostatus;


public enum AudioStreamSelectCoordinator implements IAudioStreamSelectCoordinator {
    INSTANCE;

    private IAudioStreamSelectCoordinator impl = new NullAudioStreamSelectCoordinator();

    public void setImpl(IAudioStreamSelectCoordinator impl) {
        this.impl = impl;
    }

    @Override
    public void updateSelectedAudioStream(int selectedStreamId) {
        impl.updateSelectedAudioStream(selectedStreamId);
    }

    @Override
    public void onAudioStreamSelectGranted(AudioStreamId grantedStreamId) {
        impl.onAudioStreamSelectGranted(grantedStreamId);
    }
}
