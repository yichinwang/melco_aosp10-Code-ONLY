package com.siriusxm.emma.platform.audio;

import com.siriusxm.audio.player.DecoderState;

public enum AudioPlayerFactory implements IAudioPlayerFactory {
    INSTANCE;

    // region native methods
    private native void initNative();
    private native void teardownNative();
    // endregion

    public void init() {
        initNative();
    }
    public void teardown() {
        teardownNative();
    }

    // region testing
    public interface AudioPlayerCallback {
        void resetCalled(long position);
        void decoderStateChanged(DecoderState decoderState);
    }

    private static AudioPlayerCallback audioPlayerCallback;

    public static void setAudioPlayerCallback(AudioPlayerCallback audioPlayerCallback) {
        AudioPlayerFactory.audioPlayerCallback = audioPlayerCallback;
    }

    public static AudioPlayerCallback getAudioPlayerCallback() {
        return audioPlayerCallback;
    }

    public static boolean hasCallback() {
        return audioPlayerCallback != null;
    }
    // endregion

    // region factory
    @Override
    public IAudioPlayer create() {
        return new AudioPlayer();
    }
    // endregion
}
