package com.siriusxm.audio.player;

import com.siriusxm.audio.utils.AudioLogging;

import androidx.annotation.NonNull;
import androidx.annotation.VisibleForTesting;

public class AudioThread extends Thread {

    public static final String TAG = AudioThread.class.getSimpleName();

    private boolean mStopped = false;

    private boolean mLastChunkReached = false;

    private AudioThreadCallback audioThreadCallback;

    public AudioThread(String name, @NonNull AudioThreadCallback audioThreadCallback) {
        super(name);
        this.audioThreadCallback = audioThreadCallback;
    }

    public boolean isStopped() {
        return mStopped;
    }

    public void setLastChunkReached() {
        mLastChunkReached = true;
    }

    @Override
    public void interrupt() {
        mStopped = true;
        super.interrupt();
    }

    @Override
    public void run() {
        try {
            audioThreadCallback.initAudioTrack();
            audioThreadCallback.setupPositionUpdate();
            audioThreadCallback.initDecoder();
            audioThreadCallback.performQueuedActions();

            while (!isStopped()) {
                if (!audioThreadCallback.isTrackReady()) {
                    continue;
                }

                if (!mLastChunkReached) {
                    audioThreadCallback.decode();
                }
            }
        } catch (Exception e) {
            AudioLogging.getInstance().logE(TAG, "Exception in AudioThread", e);
        } finally {
            audioThreadCallback.releaseAfterDecode();
        }

        // When the thread ends, remove our callback
        audioThreadCallback = null;
    }

    public void joinThread(long delay) throws InterruptedException {
        join(delay);
    }

    @VisibleForTesting
    AudioThreadCallback getAudioThreadCallback() {
        return audioThreadCallback;
    }
}
