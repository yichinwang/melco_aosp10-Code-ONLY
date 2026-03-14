package com.siriusxm.audio.player;

import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.os.Build;
import androidx.annotation.NonNull;
import androidx.annotation.VisibleForTesting;

import com.siriusxm.audio.chunk.ChunkDetail;
import com.siriusxm.audio.utils.AudioLogging;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public class ChunkPlayer implements AudioThreadCallback {

    public static final String TAG = "[CKP]";

    public static final String QUEUE_ACTION_PLAY = "Play";
    public static final String QUEUE_ACTION_PAUSE = "Pause";
    public static final String QUEUE_ACTION_SET_PLAY_POSITION_MARKER = "setPlayPositionMarker";
    public static final String QUEUE_ACTION_SET_VOLUME = "setVolume";

    /**
     * Our audio is 16 bit, so 2 bytes per sample.
     */
    public static final int BYTES_PER_SAMPLE = 2;
    /**
     * We have stereo audio, so 2 channels per chunk.
     */
    public static final int CHANNELS_PER_CHUNK = 2;
    /**
     * In order to properly traverse our chunks, we need to multiply the {@link
     * ChunkPlayer#BYTES_PER_SAMPLE} by the {@link ChunkPlayer#CHANNELS_PER_CHUNK}.
     * For example, to get X seconds into a chunk, we multiply {@link AudioTrack#getSampleRate()} *
     * {@link ChunkPlayer#BYTE_MUTLIPLIER_PER_CHUNK} * X
     */
    public static final int BYTE_MUTLIPLIER_PER_CHUNK = BYTES_PER_SAMPLE * CHANNELS_PER_CHUNK;
    public static final int AUDIO_STOP_DELAY = 2000;
    static final int PERIOD_IN_FRAMES = 10;
    static final int SAMPLE_RATE_IN_HZ = 44100;
    static final int SAMPLE_RATE_UPDATE_FACTOR = 20;
    // Rough approx. of a good frame size for play position updates
    private final AtomicDouble mCurrentProgress = new AtomicDouble(0);
    private final AtomicReference<Double> mCurrentVolume = new AtomicReference<>(0.0);
    private final AtomicBoolean mResetting = new AtomicBoolean(false);
    private final AtomicBoolean mFlushed = new AtomicBoolean(false);
    private final long mPlayerId;
    private final AudioLogging audioLogging;
    private final Queue<Integer> mPlayPositionMarkers = new ConcurrentLinkedQueue<>();
    private final Queue<PlayerAction> mPlayerActions = new ConcurrentLinkedQueue<>();
    private final Object mLockObject = new Object();
    private int mOffsetFrames = 2096;
    private AudioThread mAudioThread;
    private Decoder mDecoder;
    private AudioTrack mAudioTrack;
    private AudioTrack.OnPlaybackPositionUpdateListener mPlaybackPositionUpdateListener;
    private ChunkPlayerCallback mPlayerCallback;
    private DecoderType mDecoderType;

    //getPlaybackHeadPosition
    private long mLastRawPlaybackHeadPosition;
    private long mRawPlaybackHeadWrapCount;

    public ChunkPlayer(long playerId, int decoderType, @NonNull ChunkPlayerCallback playerCallback) {
        mPlayerId = playerId;
        mPlayerCallback = playerCallback;
        audioLogging = AudioLogging.getInstance();
        mDecoderType = DecoderType.fromInt(decoderType);
    }

    // region AudioThreadCallback
    @Override
    public void performQueuedActions() {
        while (!mPlayerActions.isEmpty()) {
            PlayerAction playerAction = mPlayerActions.poll();

            audioLogging.logD(TAG, "performing queued action: %s", playerAction.toString());

            if (QUEUE_ACTION_PLAY.equalsIgnoreCase(playerAction.getAction())) {
                play();
            } else if (QUEUE_ACTION_PAUSE.equalsIgnoreCase(playerAction.getAction())) {
                pause();
            } else if (QUEUE_ACTION_SET_PLAY_POSITION_MARKER.equalsIgnoreCase(
                    playerAction.getAction())) {
                setPlayPositionMarker(playerAction.getLongValue());
            } else if (QUEUE_ACTION_SET_VOLUME.equalsIgnoreCase(playerAction.getAction())) {
                setVolume(playerAction.getDoubleValue());
            }
        }
    }

    @Override
    public boolean isTrackReady() {
        return mAudioTrack != null && mAudioTrack.getState() != AudioTrack.STATE_UNINITIALIZED && mAudioTrack.getPlayState() != AudioTrack.PLAYSTATE_STOPPED;
    }

    @Override
    public void decode() {
        mDecoder.decode(mAudioTrack, ChunkPlayer.this, mDecoderType);
    }

    @Override
    public void releaseAfterDecode() {
        audioLogging.logI(TAG, "releaseAfterDecode -- audioTrack null?: %s", Boolean.toString(mAudioTrack == null));
        if (mAudioTrack != null) {
            try {
                mAudioTrack.pause();
            } catch (IllegalStateException ignored) {
                // We expect this when stopping decoding as it doesn't pay attention to the audio
                // track's state
            }

            try {
                mAudioTrack.flush();
                mAudioTrack.release();
            } catch (IllegalStateException ignored) {

            }
            // FIXME: Do we need to set to null here? (mAudioTrack = null)
        }
    }

    @Override
    public void initDecoder() {

        synchronized (mLockObject) {

            if (mDecoder == null) {
                mDecoder = new Decoder();
            }
        }
    }

    @Override
    public void initAudioTrack() {
        setAudioTrackPriority();

        synchronized (mLockObject) {
            if (mAudioTrack != null) {
                return;
            }

            int minBufferSize =
                    AudioTrack.getMinBufferSize(SAMPLE_RATE_IN_HZ, AudioFormat.CHANNEL_OUT_STEREO,
                            AudioFormat.ENCODING_PCM_16BIT);
            audioLogging.logD(TAG, "#initAudioTrack(): instantiating new AudioTrack {"
                    + "sampleRate: %d, "
                    + "bufferSize: %d }", SAMPLE_RATE_IN_HZ, minBufferSize);

            mAudioTrack = new AudioTrack(AudioManager.STREAM_MUSIC,
                    SAMPLE_RATE_IN_HZ,                          // sample rate
                    AudioFormat.CHANNEL_OUT_STEREO, // as opposed to mono
                    AudioFormat.ENCODING_PCM_16BIT, // as opposed to 8-bit
                    minBufferSize * 2,               // buffer size in bytes (* 2 to double-buffer)
                    AudioTrack.MODE_STREAM);        // as opposed to STATIC

            mLastRawPlaybackHeadPosition = 0;
            mRawPlaybackHeadWrapCount = 0;
        }
    }

    @Override
    public void setupPositionUpdate() {
        if (mAudioTrack == null || mPlaybackPositionUpdateListener != null) {
            return;
        }

        mAudioTrack.setPositionNotificationPeriod(PERIOD_IN_FRAMES);
        mPlaybackPositionUpdateListener = new AudioTrack.OnPlaybackPositionUpdateListener() {
            @Override
            public void onMarkerReached(AudioTrack track) {
                audioLogging.logD(TAG, "onMarkerReached(): stop playing");
                decoderStateChanged(new DecoderState(DecoderState.FINISHED, true));
            }

            @Override
            public void onPeriodicNotification(AudioTrack track) {
                onPeriodicNotificationUpdate(track);
            }
        };

        mAudioTrack.setPlaybackPositionUpdateListener(mPlaybackPositionUpdateListener);
    }

    // endregion

    private void onPositionMarkerReached(AudioTrack audioTrack, boolean useSuperFine) {
        synchronized (mPlayPositionMarkers) {
            try {
                long playbackHeadPosition = getPlaybackHeadPosition(audioTrack);

                Integer playPositionMarker = mPlayPositionMarkers.peek();
                if (playPositionMarker != null) {
                    if (hasPlayPosition() && playPositionMarker <= playbackHeadPosition) {
                        if (useSuperFine) {
                            audioLogging.logSuperFine(TAG,
                                    "onPositionMarkerReached(): frames vs position marker: %d vs %d",
                                    playbackHeadPosition, playPositionMarker);
                        } else {
                            audioLogging.logD(TAG, "onPositionMarkerReached(): progress: %d", playbackHeadPosition);
                        }
                        mPlayPositionMarkers.poll();
                        mPlayerCallback.markerReached();
                    }
                }
            } catch (Exception e) {
                audioLogging.logE(TAG, "Exception attempting to retrieve audio progress", e);
            }
        }
    }

    private long getPlaybackHeadPosition(@NonNull AudioTrack audioTrack) {
        //signed int to an unsigned value
        long rawPlaybackHeadPosition = 0xFFFFFFFFL & audioTrack.getPlaybackHeadPosition();
        if (mLastRawPlaybackHeadPosition > rawPlaybackHeadPosition) {
            // The value must have wrapped around.
            mRawPlaybackHeadWrapCount++;
        }
        mLastRawPlaybackHeadPosition = rawPlaybackHeadPosition;

        //left bit shift allows us to keep max unsigned int+1
        //for example 1<<32 = 100000000000000000000000000000000 = 4294967296
        return rawPlaybackHeadPosition + (mRawPlaybackHeadWrapCount << 32);
    }

    private void onPeriodicNotificationUpdate(AudioTrack track) {
        try {
            if (track == null) {
                return;
            }

            try {
                if (track.getState() != AudioTrack.STATE_UNINITIALIZED
                        && track.getPlayState() != AudioTrack.PLAYSTATE_STOPPED) {
                    long playbackHeadPosition = getPlaybackHeadPosition(track);
                    final float progress = computeProgress(playbackHeadPosition);
                    setCurrentProgress(progress);

                    onPositionMarkerReached(track, true);
                }
            } catch (Exception e) {
                audioLogging.logE(TAG, "Exception attempting to retrieve audio progress", e);
            }

            track.setPositionNotificationPeriod(SAMPLE_RATE_IN_HZ / SAMPLE_RATE_UPDATE_FACTOR);
        } catch (Exception e) {
            audioLogging.logE(TAG, "Exception attempting to update via periodic notification", e);
        }
    }

    /**
     * Creates the audio thread and begins the decode loop.
     */
    public void beginAudioThread() {
        audioLogging.logD(TAG, "beginAudioThread");
        synchronized (mLockObject) {

            if (mAudioThread != null) {
                audioLogging.logD(TAG, "beginAudioThread -- thread already exists, returning...");
                return;
            }

            mAudioThread = new AudioThread("AudioThread-" + getPlayerId(), this);
            mAudioThread.start();
        }
    }

    /**
     * Interrupts the audio thread and stops playback.
     */
    public void stopAudioPlayback(boolean waitForStop) {
        long startTime = System.currentTimeMillis();
        audioLogging.logD(TAG, "stopAudioPlayback(%s)", Boolean.toString(waitForStop));

        synchronized (mLockObject) {

            if (mAudioThread != null) {
                mAudioThread.interrupt();
            }

            if (waitForStop) {
                if (mDecoder != null) {
                    mDecoder.stop();
                    mDecoder = null;
                }

                // Timeout after waiting to make sure we don't block forever (thread should still
                // die)
                if (mAudioThread != null) {
                    try {
                        mAudioThread.joinThread(AUDIO_STOP_DELAY);
                    } catch (Exception e) {
                        audioLogging.logE(TAG, "Failed to wait for audio thread to join!", e);
                    }
                }

                // Pause now to stop the audio track's write from blocking
                if (mAudioTrack != null) {
                    try {
                        mAudioTrack.pause();
                    } catch (IllegalStateException e) {
                        audioLogging.logW(TAG, "Failed to pause audio, state is not STATE_INITIALIZE: %s", e.getMessage());
                    }
                    clearPositionUpdate();
                }
            }
            mAudioThread = null;
        }

        mAudioTrack = null;
        audioLogging.logD(TAG, "stopAudioPlayback measured time: %d",
                (System.currentTimeMillis() - startTime));
    }

    boolean hasPlayPosition() {
        return !mPlayPositionMarkers.isEmpty();
    }

    float computeProgress(long playbackHeadPosition) {
        final float progress = ((playbackHeadPosition) / (float) SAMPLE_RATE_IN_HZ);
        audioLogging.logSuperFine(TAG, "computeProgress: %d / %d = %.2f", playbackHeadPosition,
                SAMPLE_RATE_IN_HZ, progress);
        return progress;
    }

    void clearPositionUpdate() {
        mPlaybackPositionUpdateListener = null;

        if (mAudioTrack != null) {
            mAudioTrack.setPlaybackPositionUpdateListener(null);
        }
    }

    public void flush() {

        // Change our volume instead I guess
        setVolume(0);

        audioLogging.logD(TAG, "flush");
        mFlushed.set(true);

        // Reset our decoder but don't tell CCL we did this (since JniAudioPlayer->reset wasn't called, this should be fine)
//        reset(-1, false);
    }

    public void reset(long position, boolean isAudioRestricted) {
        audioLogging.logD(TAG, "reset(%d, %s)", position, Boolean.toString(isAudioRestricted));

        boolean shouldPlay = shouldPlayAfterReset();
        audioLogging.logD(TAG, "reset -- shouldPlay?: %s", Boolean.toString(shouldPlay));
        if (!isAudioRestricted && shouldPlay) {
            mPlayerActions.add(new PlayerAction(QUEUE_ACTION_PLAY, 0, 0));
        }

        resetAudioPlayback();
    }

    private void resetAudioPlayback() {
        // Make sure we let the system know we are resetting so we don't send unnecessary events
        // to CCL (the events affect the process)
        setResetting(true);

        stopAudioPlayback(true);
        beginAudioThread();

        setResetting(false);

        // We are no longer flushed once we reset our playback
        mFlushed.set(false);
        setVolume(1);
    }

    public boolean shouldPlayAfterReset() {
        return mAudioTrack != null && (mAudioTrack.getPlayState() == AudioTrack.PLAYSTATE_PLAYING || mFlushed.get());
    }

    public void play() {

        if (mAudioTrack == null) {
            // This depends on init() being called as expected to create the thread
            audioLogging.logD(TAG, "play() called without an active audio track. Queueing PLAY action!");
            mPlayerActions.add(new PlayerAction(QUEUE_ACTION_PLAY, 0, 0));
        } else {
            if (mAudioTrack.getState() != AudioTrack.STATE_INITIALIZED) {
                audioLogging.logW(TAG, "Attempted to play AudioTrack after it was released");
                return;
            }

            audioLogging.logD(TAG, "play() -- calling play on audio track and sending AudioStateChangedEvent");
            try {
                mAudioTrack.play();
            } catch (Exception e) {
                audioLogging.logE(TAG, "Failed to call AudioTrack.play() -- audio is in an unknown state", e);
                return;
            }

            if (mDecoder != null) {
                mDecoder.play();
            }
        }
    }

    public void stop() {
        if (mAudioTrack != null) {

            if (mAudioTrack.getState() != AudioTrack.STATE_INITIALIZED) {
                audioLogging.logW(TAG, "Attempted to stop AudioTrack after it was released");
                return;
            }

            stopAudioPlayback(true);
        }
    }

    public void pause() {
        if (mAudioTrack == null) {
            audioLogging.logW(TAG, "Attempted to pause AudioTrack before it was initialized");
            mPlayerActions.add(new PlayerAction(QUEUE_ACTION_PAUSE, 0, 0));
            return;
        }
        if (mAudioTrack.getState() != AudioTrack.STATE_INITIALIZED) {
            audioLogging.logW(TAG, "Attempted to pause AudioTrack after it was released");
            return;
        }

        audioLogging.logD(TAG, "pause() -- calling pause on audio track and sending AudioStateChangedEvent");
        mAudioTrack.pause();
    }

    public void setVolume(double volume) {

        audioLogging.logD(TAG, "setVolume: %.2f", volume);
        mCurrentVolume.set(volume);

        if (mAudioTrack == null) {
            mPlayerActions.add(new PlayerAction(QUEUE_ACTION_SET_VOLUME, volume, 0));
        } else {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    mAudioTrack.setVolume((float) volume);
                } else {
                    mAudioTrack.setStereoVolume((float) volume, (float) volume);
                }
            } catch (Exception e) {
                audioLogging.logE(TAG, "exception while setting volume", e);
            }
        }
    }

    public double volume() {
        return mCurrentVolume.get();
    }

    public void setPlayPositionMarker(long marker) {

        if (mAudioTrack == null) {
            mPlayerActions.add(new PlayerAction(QUEUE_ACTION_SET_PLAY_POSITION_MARKER, 0, marker));
        } else {
            // time = numFrames / sampleRate;
            final float progress = ((marker) * (float) SAMPLE_RATE_IN_HZ);
            int frames = (int) (progress / 1000);

            // Adjust for an offset of our playback buffer to ensure we hit our markers
            if (frames > mOffsetFrames) {
                frames -= mOffsetFrames;
            }
            audioLogging.logD(TAG, "setPlayPositionMarker with frames: %d -- id: %d", frames,
                    getPlayerId());

            try {
                synchronized (mPlayPositionMarkers) {
                    mPlayPositionMarkers.add(frames);
                }
            } catch (IllegalStateException e) {
                audioLogging.logE(TAG,
                        "setPlayPositionMarker threw exception when setting the notification "
                                + "marker position: %d",
                        e, frames);
            }
        }
    }

    public long getPlayerId() {
        return mPlayerId;
    }

    public double getCurrentProgress() {
        return mCurrentProgress.get();
    }

    @VisibleForTesting
    void setCurrentProgress(double progress) {
        mCurrentProgress.set(progress);
    }

    public void resetCurrentProgress() {
        setCurrentProgress(0.0);
    }

    public ChunkDetail nextChunk() {
        ChunkDetail chunkDetail = null;
        if (mAudioTrack != null) {
            chunkDetail = mPlayerCallback.nextChunk(mAudioTrack);
        }
        return chunkDetail;
    }

    public void decoderStateChanged(DecoderState decoderState) {
        mPlayerCallback.decoderStateChanged(decoderState);
    }

    public void setLastChunkReached() {
        if (mAudioThread != null) {
            mAudioThread.setLastChunkReached();
        }
    }

    public void decoderThrewException(Exception exception) {
        mPlayerCallback.decoderThrewException(exception);
    }

    public void decoderConsumedChunk(@NonNull ChunkDetail chunkDetail) {
        mPlayerCallback.chunkConsumed(chunkDetail);
    }

    public void decoderFailedDecode(@NonNull ChunkDetail chunkDetail) {
        mPlayerCallback.decoderFailedDecode(chunkDetail);
    }

    public boolean getResetting() {
        return mResetting.get();
    }

    void setResetting(boolean resetting) {
        mResetting.set(resetting);
    }

    @VisibleForTesting
    public void setAudioTrackPriority() {
        android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_AUDIO);
    }

    @VisibleForTesting
    AudioTrack getAudioTrack() {
        return mAudioTrack;
    }

    // region testing
    @VisibleForTesting
    void setAudioTrack(AudioTrack audioTrack) {
        mAudioTrack = audioTrack;
    }

    @VisibleForTesting
    Decoder getDecoder() {
        return mDecoder;
    }

    @VisibleForTesting
    void setDecoder(Decoder decoder) {
        this.mDecoder = decoder;
    }

    @VisibleForTesting
    AudioTrack.OnPlaybackPositionUpdateListener getPlaybackPositionUpdateListener() {
        return mPlaybackPositionUpdateListener;
    }

    @VisibleForTesting
    AudioThread getAudioThread() {
        return mAudioThread;
    }

    @VisibleForTesting
    void setAudioThread(AudioThread audioThread) {
        this.mAudioThread = audioThread;
    }

    @VisibleForTesting
    Queue<PlayerAction> getPlayerActions() {
        return mPlayerActions;
    }

    @VisibleForTesting
    Queue<Integer> getPlayPositionMarkers() {
        return mPlayPositionMarkers;
    }

    // region Actions to consume
    public class PlayerAction {
        private final String mAction;
        private final double mDoubleValue;
        private final long mLongValue;

        public PlayerAction(String action, double doubleValue, long longValue) {
            mAction = action;
            mDoubleValue = doubleValue;
            mLongValue = longValue;
        }

        public String getAction() {
            return mAction;
        }

        public double getDoubleValue() {
            return mDoubleValue;
        }

        public long getLongValue() {
            return mLongValue;
        }

        @Override
        public String toString() {
            return "PlayerAction{"
                    + "mAction='" + mAction + '\''
                    + ", mDoubleValue=" + mDoubleValue
                    + ", mLongValue=" + mLongValue
                    + '}';
        }
    }
    // endregion
}
