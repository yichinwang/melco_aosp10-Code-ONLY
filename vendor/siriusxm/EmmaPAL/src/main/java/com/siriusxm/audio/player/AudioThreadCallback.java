package com.siriusxm.audio.player;

import android.media.AudioTrack;

public interface AudioThreadCallback {
    /**
     * Instantiates an {@link AudioTrack} with the proper parameters.
     */
    void initAudioTrack();
    void setupPositionUpdate();
    void initDecoder();
    void performQueuedActions();
    boolean isTrackReady();
    void decode();
    void releaseAfterDecode();
}
