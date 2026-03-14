package com.siriusxm.emma.platform.audio;

import android.media.AudioTrack;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import android.util.Log;

import com.siriusxm.audio.chunk.ChunkDetail;
import com.siriusxm.audio.player.ChunkPlayer;
import com.siriusxm.audio.player.ChunkPlayerCallback;
import com.siriusxm.audio.player.DecoderState;
import com.siriusxm.audio.utils.AudioLogging;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

import static com.siriusxm.audio.player.ChunkPlayer.BYTE_MUTLIPLIER_PER_CHUNK;

public class AudioPlayer implements IAudioPlayer, ChunkPlayerCallback {

    public static final String TAG = AudioPlayer.class.getSimpleName();
    public static final long INVALID_PTR = -1L;

    //we get a stop from cсl at the same time when the audio track ends, so we have to notify cсl earlier
    private static final int ADDITIONAL_OFFSET = 80;

    // region native methods
    public native ChunkDetail getNextChunk(long streamPtr);

    public native void playerStarted(long callbackPtr);

    public native void playerPaused(long callbackPtr);

    public native void playerStopped(long callbackPtr, boolean wasLastChunk);

    public native void playerReset(long callbackPtr);

    public native void markerReached(long callbackPtr);

    public native void decoderError(long callbackPtr);
    // endregion

    // region aacplayer impl
    private ChunkPlayer mChunkPlayer;
    // endregion

    // region AudioFocus related
    // TODO: Any classes needed to manage audio focus should be provided and called when we need
    // TODO: to obtain and relinquish focus
    // endregion

    // region native management
    private final AtomicLong mStreamPtr = new AtomicLong(INVALID_PTR);
    private final AtomicLong mCallbackPtr = new AtomicLong(INVALID_PTR);
    // endregion

    // region CCL event state management
    private final AtomicLong mCurrentPosition = new AtomicLong(0);
    private final AtomicBoolean mSentPlayerClose = new AtomicBoolean(false);
    private final AtomicBoolean mSentPlayerStopped = new AtomicBoolean(false);
    // endregion

    // region logging
    private AudioLogging audioLogging;
    // endregion

    public AudioPlayer() {
        audioLogging = audioLogging.getInstance();
        audioLogging.logD(TAG, "constructor");
    }

    void teardown() {
        mStreamPtr.set(INVALID_PTR);
        mCallbackPtr.set(INVALID_PTR);
        mChunkPlayer = null;
    }

    @Override
    public void init(long nativePtr, int decoderType) {
        audioLogging.logD(TAG, "initNative(%d)", nativePtr);
        mStreamPtr.set(nativePtr);
        mChunkPlayer = new ChunkPlayer(mStreamPtr.get(), decoderType, this);
    }

    @Override
    public void setCallback(long nativePtr) {
        audioLogging.logD(TAG, "setCallback(%d)", nativePtr);
        mCallbackPtr.set(nativePtr);
    }

    @Override
    public void reset(long position) {
        audioLogging.logD(TAG, "reset(%d)", position);
        if (AudioPlayerFactory.hasCallback()) {
            AudioPlayerFactory.getAudioPlayerCallback().resetCalled(position);
        }

        if (mChunkPlayer != null) {
            mChunkPlayer.reset(position, false);
            setPosition(position);
            if (isCallbackValid()) {
                playerReset(mCallbackPtr.get());
            }
        }
    }

    @Override
    public void play() {
        audioLogging.logD(TAG, "play");
        if (mChunkPlayer != null) {
            mChunkPlayer.play();
            // TODO: Request audio focus if necessary
        }
    }

    @Override
    public void pause() {
        audioLogging.logD(TAG, "pause");
        if (mChunkPlayer != null) {
            mChunkPlayer.pause();
            if (isCallbackValid()) {
                playerPaused(mCallbackPtr.get());
            }
            // TODO: Relinquish focus if necessary
        }
    }

    @Override
    public void close() {
        audioLogging.logD(TAG, "close");
        if (mChunkPlayer != null) {
            mSentPlayerClose.set(true);
            mChunkPlayer.stop();

            if (isCallbackValid() && !mSentPlayerStopped.get()) {
                mSentPlayerStopped.set(true);
                playerStopped(mCallbackPtr.get(), false);
            }
        }

        teardown();
        // TODO: Relinquish focus if necessary
    }

    @Override
    public void cleanup() {
        audioLogging.logD(TAG, "cleanup");
        if (mChunkPlayer != null) {
            mChunkPlayer.stopAudioPlayback(true);
            // TODO: Relinquish focus if necessary
        }
        teardown();
    }

    @Override
    public void setVolume(double volume) {
        audioLogging.logD(TAG, "setVolume(%.2f)", volume);
        if (mChunkPlayer != null) {
            mChunkPlayer.setVolume(volume);
        }
    }

    @Override
    public double getVolume() {
        audioLogging.logD(TAG, "getVolume");
        return mChunkPlayer != null ? mChunkPlayer.volume() : 0;
    }

    @Override
    public void setPosition(long position) {
        audioLogging.logD(TAG, "setPosition(%d)", position);
        if (mChunkPlayer != null) {
            mChunkPlayer.resetCurrentProgress();
            mCurrentPosition.set(position);
        }
    }

    @Override
    public long getPosition() {
        return mChunkPlayer != null ? mCurrentPosition.get()
                + ((long) (mChunkPlayer.getCurrentProgress() * 1000)) : 0;
    }

    @Override
    public void setPlayPositionMarker(long positionMarker) {
        audioLogging.logD(TAG, "setPlayPositionMarker(%d)", positionMarker);
        if (positionMarker <= mCurrentPosition.get()) {
            audioLogging.logD(TAG, "Marker was less than current position, markerReached()");
            markerReached();
        } else {
            if (mChunkPlayer != null) {
                mChunkPlayer.setPlayPositionMarker(positionMarker);
            }
        }
    }

    @Override
    public void flush() {
        audioLogging.logD(TAG, "flush");
        if(mChunkPlayer != null) {
            mChunkPlayer.flush();
        }
    }

    // region ChunkPlayerCallback
    @Override
    public ChunkDetail nextChunk(AudioTrack audioTrack) {
        audioLogging.logD(TAG, "nextChunk");
        ChunkDetail chunkDetail = null;
        if (isStreamValid()) {
            chunkDetail = getNextChunk(mStreamPtr.get());
            if (audioTrack != null && chunkDetail.getOffsetInMilliseconds() > 0) {
                // Offset in bytes = sampleRate * BYTE_MULTIPLIER_PER_CHUNK * seconds to offset
                float offsetInBytes = audioTrack.getSampleRate() *
                        BYTE_MUTLIPLIER_PER_CHUNK *
                        (((float) chunkDetail.getOffsetInMilliseconds() + ADDITIONAL_OFFSET) / 1000);
                //the last digits must be = 0, otherwise the bytes will not be written to the audio track.
                chunkDetail.setOffsetInBytes((int) (Math.ceil(offsetInBytes / 100) * 100));
                audioLogging.logSuperFine(TAG, "offset - offsetForChunkDetail set to %d",
                        chunkDetail.getOffsetInBytes());
            }
        }
        return chunkDetail;
    }

    @Override
    public void decoderStateChanged(DecoderState decoderState) {
        audioLogging.logD(TAG, "decoderStateChanged: %s", decoderState.name());

        if (AudioPlayerFactory.hasCallback()) {
            AudioPlayerFactory.getAudioPlayerCallback().decoderStateChanged(decoderState);
        }

        if (isCallbackValid() && !mSentPlayerClose.get()) {
            if (decoderState.val() == DecoderState.FINISHED && !mChunkPlayer.getResetting()) {
                if (!mSentPlayerStopped.get()) {
                    mSentPlayerStopped.set(true);
                    playerStopped(mCallbackPtr.get(), decoderState.isLastChunk());
                }
            } else if (decoderState.val() == DecoderState.DECODING) {
                Log.d(TAG, "TUNE PERFORMANCE, end time: " + System.currentTimeMillis());
                playerStarted(mCallbackPtr.get());
            } else if (decoderState.val() == DecoderState.PAUSED) {
                playerPaused(mCallbackPtr.get());
            }
        }
    }

    @Override
    public void decoderThrewException(Exception exception) {
        audioLogging.logE(TAG, "decoderThrewException", exception);
    }

    @Override
    public void markerReached() {
        if (isCallbackValid()) {
            markerReached(mCallbackPtr.get());
        }
    }

    @Override
    public void chunkConsumed(ChunkDetail chunkDetail) {
        audioLogging.logI(TAG, "chunkConsumed: %s", chunkDetail.toString());
    }

    @Override
    public void decoderFailedDecode(@NonNull ChunkDetail chunkDetail) {
        audioLogging.logW(TAG, "decoderFailedDecode: %s", chunkDetail.toString());
    }
    // endregion

    // region utility
    boolean isStreamValid() {
        return mStreamPtr.get() != INVALID_PTR;
    }

    boolean isCallbackValid() {
        return mCallbackPtr.get() != INVALID_PTR;
    }
    // endregion

    // region testing
    @VisibleForTesting
    AtomicLong getCallbackPtr() {
        return mCallbackPtr;
    }

    @VisibleForTesting
    AtomicLong getStreamPtr() {
        return mStreamPtr;
    }

    @VisibleForTesting
    ChunkPlayer getChunkPlayer() {
        return mChunkPlayer;
    }

    @VisibleForTesting
    AtomicBoolean getSentPlayerClose() {
        return mSentPlayerClose;
    }

    @VisibleForTesting
    AtomicBoolean getSentPlayerStopped() {
        return mSentPlayerStopped;
    }

    @VisibleForTesting
    AtomicLong getCurrentPosition() {
        return mCurrentPosition;
    }

    @VisibleForTesting
    void setChunkPlayer(@Nullable ChunkPlayer chunkPlayer) {
        mChunkPlayer = chunkPlayer;
    }
    // endregion
}
