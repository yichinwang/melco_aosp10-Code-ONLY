package com.siriusxm.audio.player;

import android.media.AudioTrack;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaCodecList;
import android.media.MediaFormat;
import androidx.annotation.NonNull;
import androidx.annotation.VisibleForTesting;

import com.siriusxm.audio.chunk.ChunkDetail;
import com.siriusxm.audio.chunk.NullChunkDetail;
import com.siriusxm.audio.player.adts.AdtsReader;
import com.siriusxm.audio.player.adts.ParsableByteArray;
import com.siriusxm.audio.utils.AudioLogging;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import static android.media.MediaCodec.BUFFER_FLAG_END_OF_STREAM;
import static com.siriusxm.audio.player.ChunkPlayer.BYTE_MUTLIPLIER_PER_CHUNK;

public class Decoder {

    // common constants
    public static final String TAG = "[DEC]";
    public static final int AUDIO_SLEEP_TO_FINISH_DELAY = 2000;
    public static final int MAX_DECODER_ERRORS = 10;
    private static final long mTimeOutUs = 5000;

    // common variables
    private final Lock pauseLock = new ReentrantLock();
    private final Condition notPaused = pauseLock.newCondition();
    private AudioLogging audioLogging;
    private boolean mAlive = true;
    private boolean mNeedToReconfigure = true;
    private int curSample = 0;

    // aac variables
    private ByteBuffer[] codecInputBuffers;
    private ByteBuffer[] codecOutputBuffers;
    private int mDecoderErrorCount = 0;
    private byte[] chunk = new byte[0];
    private AtomicReference<DecoderState> mDecoderState = new AtomicReference<>(new DecoderState(DecoderState.WAITING_FOR_DATA, false));
    private MediaCodec mMediaCodec;
    private AdtsReader mAdtsReader;

    private long totalBytesWritten = 0;
    private int offset = 0;

    public Decoder() {
        audioLogging = AudioLogging.getInstance();
    }

    /**
     * Begin decoding AAC or (MP4 support was removed from original package) data and writing PCM data to the input audio track.
     *
     * @param audioTrack  The audio track to write to / control
     * @param chunkPlayer ChunkPlayer source to retrieve AAC or MP4 chunks from
     */
    public void decode(@NonNull AudioTrack audioTrack, @NonNull ChunkPlayer chunkPlayer, DecoderType decoderType) {
        audioLogging.logD(TAG, "Decode starting...");

        totalBytesWritten = 0;

        try {
            ChunkDetail chunkDetail = null;
            while (mAlive) {
                try {
                    chunkDetail = nextChunk(chunkPlayer);
                    if (!chunkIsValid(chunkDetail)) {
                        continue;
                    }

                    switch (decoderType) {
                        case AAC:
                            initReaderIfNeeded();
                            resetDecoderForNextChunk(chunkDetail);
                            decodeChunk(audioTrack, chunkPlayer, chunkDetail);
                            break;
                    }

                    chunkPlayer.decoderConsumedChunk(chunkDetail);
                    if (chunkDetail.isLastChunk()) {
                        audioLogging.logI(TAG, "last chunk reached, stopping decoder");
                        chunkPlayer.setLastChunkReached();
                        break;
                    }
                    // Reset our error count if we are successful
                    mDecoderErrorCount = 0;
                } catch (Exception e) {
                    // Post our fault for a decoder error
                    audioLogging.logE(TAG, "Decoder error encountered", e);
                    chunkPlayer.decoderFailedDecode(chunkDetail == null ? new NullChunkDetail() : chunkDetail);
                    mDecoderErrorCount++;
                    if (mDecoderErrorCount >= MAX_DECODER_ERRORS) {
                        audioLogging.logE(TAG, "Max decoder errors reached, breaking the decode loop");
                        break;
                    }
                }
            }

            clearMediaCodec();
            shutdownAdtsReader();
        } catch (Exception e) {
            audioLogging.logE(TAG, "Exception while decoding audio", e);
            chunkPlayer.decoderThrewException(e);
            if (audioTrack.getState() != AudioTrack.STATE_UNINITIALIZED) {
                audioLogging.logD(TAG, "ChunkChunkPlayer -- Decoder -- pausing audio track from exception");
                audioTrack.pause();
                audioTrack.flush();
                audioTrack.release();
            }
        }
        audioLogging.logD(TAG, "Decode returning...");
    }

    private void clearMediaCodec() {
        if (mMediaCodec != null) {
            audioLogging.logD(TAG, "clearMediaCodec()");
            mMediaCodec.flush();
            mMediaCodec.stop();
            mMediaCodec.release();
        }
    }

    private void initReaderIfNeeded() {
        if (mAdtsReader == null) {
            mAdtsReader = new AdtsReader();
        }
    }

    private void shutdownAdtsReader() {
        if (mAdtsReader != null) {
            audioLogging.logD(TAG, "shutdownAdtsReader()");
            mAdtsReader.shutdown();
        }
    }

    boolean chunkIsValid(ChunkDetail chunkDetail) {
        return chunkDetail != null
                && chunkDetail.getData() != null
                && chunkDetail.getData().length > 0;
    }

    void resetDecoderForNextChunk(ChunkDetail chunkDetail) {
        // Reset our data before parsing new data
        mAdtsReader.clearData();
        curSample = 0;
        ParsableByteArray parsableByteArray = new ParsableByteArray(chunkDetail.getData());
        mAdtsReader.consume(parsableByteArray);
        try {
            initCodecIfNeeded();
        } catch (IOException e) {
            audioLogging.logE(TAG, "initCodecIfNeeded failed", e);
        }
        if (mNeedToReconfigure) {
            mMediaCodec.stop();
            MediaFormat format = mAdtsReader.getMediaFormat().getFrameworkMediaFormatV16();
            mMediaCodec.configure(format, null, null, 0);
            mMediaCodec.start();

            mNeedToReconfigure = false;
        }
    }

    void initCodecIfNeeded() throws IOException {
        if (mMediaCodec == null) {
            // Read track header
            MediaFormat format = mAdtsReader.getMediaFormat().getFrameworkMediaFormatV16();
            String mime = format.getString(MediaFormat.KEY_MIME);
            String decoderName = getDecoderName(mime);
            audioLogging.logD(TAG, "initCodecIfNeeded(): decoderName=" + decoderName + "    mimeType=" + mime);
            mMediaCodec = createCodec(decoderName);
            mMediaCodec.configure(format, null, null, 0);
            mMediaCodec.start();
            mNeedToReconfigure = false;
        }
    }

    void decodeChunk(AudioTrack audioTrack, ChunkPlayer chunkPlayer, ChunkDetail chunkDetail) {
        final List<byte[]> samples = mAdtsReader.getDataOutput();
        decodeSamples(samples, audioTrack, chunkPlayer, chunkDetail);
    }

    private void decodeSamples(List<byte[]> samples, AudioTrack audioTrack, ChunkPlayer chunkPlayer, ChunkDetail chunkDetail) {
        MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
        audioLogging.logD(TAG, "decodeChunk(): got samples=%d, mChunk.length=%d", samples.size(), chunk.length);
        codecInputBuffers = mMediaCodec.getInputBuffers();
        codecOutputBuffers = mMediaCodec.getOutputBuffers();

        offset = chunkDetail.getOffsetInBytes();
        audioLogging.logD(TAG, "decodeChunk(): offset for current ChunkDetail is %d", offset);
        int samplesSize = samples.size();

        while (mAlive && curSample < samplesSize) {

            boolean isLastSampleInLastChunk = (curSample >= samplesSize - 1) && chunkDetail.isLastChunk();

            // Input
            fillInput(samples, isLastSampleInLastChunk);

            // Output
            int infoFlag = getOutput(info, audioTrack, chunkPlayer);

            if (isLastSampleInLastChunk) {
                audioLogging.logD(TAG, "decodeSamples(): isLastSampleInLastChunk = true, waiting for the last buffer");
                while (infoFlag != BUFFER_FLAG_END_OF_STREAM) {
                    infoFlag = getOutput(info, audioTrack, chunkPlayer);
                }
                setMarkerPosition(audioTrack);
            }
        }
    }

    private int getOutput(MediaCodec.BufferInfo info, AudioTrack audioTrack, ChunkPlayer chunkPlayer) {
        int res = mMediaCodec.dequeueOutputBuffer(info, mTimeOutUs);
        audioLogging.logD(TAG, "decodeChunk(): dequeueOutputBuffer set MediaCodec.BufferInfo size to: " + info.size);
        if (res >= 0) {
            int outputBufIndex = res;
            int chunkLength = chunk.length;
            buildChunkBuffer(info, codecOutputBuffers[outputBufIndex]);
            audioLogging.logD(TAG, "decodeChunk(): results of buildChunkBuffer mChunk.length=%d, offset =%d", chunkLength, offset);
            if (chunkLength > 0 && chunkLength >= offset) {
                // Lock before writing if we detect that we are paused here
                pauseLockIfNecessary(audioTrack, chunkPlayer);
                audioLogging.logD(TAG, "decodeChunk(): write mChunk to audio track, mChunk size=%d, offset=%d", chunkLength, offset);
                writeToAudioTrack(audioTrack, chunkPlayer, offset);
            }
            offset = Math.max(0, offset - chunkLength);
            audioLogging.logSuperFine(TAG, "offset changed to %d (length is %d)", offset, chunkLength);

            mMediaCodec.releaseOutputBuffer(outputBufIndex, false);

        } else if (res == MediaCodec.INFO_OUTPUT_BUFFERS_CHANGED) {
            codecOutputBuffers = mMediaCodec.getOutputBuffers();
            audioLogging.logD(TAG, "decodeChunk(): output buffers have changed");
        } else if (res == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
            MediaFormat outputFormat = mMediaCodec.getOutputFormat();
            audioLogging.logD(TAG, "decodeChunk(): output format has changed to %s", outputFormat);
        } else if (res == MediaCodec.INFO_TRY_AGAIN_LATER) {
            audioLogging.logD(TAG, "decodeChunk(): ***** TRY AGAIN LATER *****");
        } else {
            audioLogging.logD(TAG, "decodeChunk(): dequeueOutputBuffer returned unknown %d", res);
        }

        return info.flags;
    }

    void releaseCodec() {
        mNeedToReconfigure = true;
        try {
            mMediaCodec.start();
        } finally {
            try {
                mMediaCodec.release();
            } finally {
                mMediaCodec = null;
            }
        }
    }

    void fillInput(List<byte[]> samples, boolean isLastSampleInLastChunk) {
        int inputBufIndex = mMediaCodec.dequeueInputBuffer(mTimeOutUs);
        if (inputBufIndex >= 0) {
            ByteBuffer dstBuf = codecInputBuffers[inputBufIndex];
            int sampleSize = 0;
            if (curSample < samples.size()) {
                sampleSize = samples.get(curSample).length;
                dstBuf.clear();
                dstBuf.put(samples.get(curSample));
            }
            if (sampleSize > 0) {
                audioLogging.logD(TAG, "fillInput(): queue input buffer, index=%d, sample size=%d, sample index=%d", inputBufIndex, sampleSize, curSample);
                mMediaCodec.queueInputBuffer(
                        inputBufIndex,
                        0 /* offset */,
                        sampleSize,
                        0, /* presentation time -- not used for us..? */
                        isLastSampleInLastChunk ? BUFFER_FLAG_END_OF_STREAM : 0 /* flags */);

                curSample++;
            }
        }
    }

    /*
     * Utility method for getting a decoder that supports a given Mime type.
     * Iterates over the codecs on the device and gets the first that supports the mime type.
     *
     * @param mimeType The mime type the decoder should support
     * @return String containing the name of a decoder that can be used with
     * MediaCodec#createByCodecName
     */
    private String getDecoderName(String mimeType) {
        int numberOfCodecs = MediaCodecList.getCodecCount();
        for (int i = 0; i < numberOfCodecs; i++) {
            MediaCodecInfo mediaCodecInfo = MediaCodecList.getCodecInfoAt(i);
            if (mediaCodecInfo.isEncoder()) {
                continue;
            }
            for (String supportedType : mediaCodecInfo.getSupportedTypes()) {
                if (supportedType.equals(mimeType)) {
                    return mediaCodecInfo.getName();
                }
            }
        }
        return "";
    }

    /*
     * Utility method for getting a decoder that supports a given Mime type.
     * Iterates over the codecs on the device and gets the first that supports the mime type.
     *
     * @param mimeType The mime type the decoder should support
     * @return String containing the name of a decoder that can be used with
     * MediaCodec#createByCodecName
     */
    MediaCodec createCodec(String decoderName) throws IOException {
        return MediaCodec.createByCodecName(decoderName);
    }

    ChunkDetail nextChunk(ChunkPlayer chunkPlayer) {
        long time = System.currentTimeMillis();
        ChunkDetail chunkDetail = chunkPlayer.nextChunk();
        audioLogging.logSuperFine(TAG, "nextChunk(): time without decode: %d", (System.currentTimeMillis() - time));
        if (!chunkIsValid(chunkDetail)) {
            // Send stopChunkPlayer to show we have ran out of data
            if (mDecoderState.get().val() == DecoderState.DECODING) {
                audioLogging.logW(TAG, "nextChunk(): Buffer underrun detected");
                updateState(chunkPlayer, new DecoderState(DecoderState.UNDERRUN));
            }
            // Lock ourselves for an underrun
            awaitPause(1);  // Still poll every ~ second
        } else {
            audioLogging.logD(TAG, "nextChunk(): Decoding new mChunk time is: %d", chunkDetail.getChunkTime());
            // If we get a mChunk, we have officially started decoding
            updateState(chunkPlayer, new DecoderState(DecoderState.DECODING));
        }
        return chunkDetail;
    }

    void updateState(@NonNull ChunkPlayer chunkPlayer, @NonNull DecoderState decoderState) {
        if (!decoderState.equals(mDecoderState.get())) {
            mDecoderState.set(decoderState);
            chunkPlayer.decoderStateChanged(mDecoderState.get());
            if (mDecoderState.get().val() == DecoderState.DECODER_ERROR) {
                // Update back to decoding but don't notify
                mDecoderState.set(new DecoderState(DecoderState.DECODING));
            }
        }
    }

    void buildChunkBuffer(MediaCodec.BufferInfo info, ByteBuffer codecOutputBuffer) {
        ByteBuffer buf = codecOutputBuffer;
        if (chunk.length != info.size) {
            chunk = new byte[info.size];
        }
        buf.get(chunk);
        buf.clear();
        audioLogging.logD(TAG, "(): exit   info.size==%d    mChunk.length==%d)", info.size, chunk.length);
    }

    void writeToAudioTrack(AudioTrack audioTrack, ChunkPlayer chunkPlayer, int offset) {
        int bytesWritten = audioTrack.write(chunk, offset, chunk.length - offset);
        audioLogging.logD(TAG, "writeToAudioTrack(): ********** AUDIOTRACK.WRITE(mChunk.length=%d, offset=%d (mChunk.length - offset)=%d) -> bytesWritten=%d)", chunk.length, offset, (chunk.length - offset), bytesWritten);
        if (bytesWritten < 0) {
            // The write failed for some reason, just break
            audioLogging.logW(TAG, "writeToAudioTrack(): writing to the audio track failed -- skipping this " + "sample -- error: %d", bytesWritten);
            bytesWritten = chunk.length;
        }
        int toWrite = (chunk.length - offset) - bytesWritten;
        audioLogging.logD(TAG, "writeToAudioTrack(): toWrite for current mChunk is %d (mChunk.length is %d, offset is %d)", toWrite, chunk.length, offset);
        while (mAlive && toWrite > 0) {
            try {
                pauseLock.lock();
                printAudioTrackStats(audioTrack);
                if (audioTrack.getPlayState() == AudioTrack.PLAYSTATE_PAUSED) {
                    updateState(chunkPlayer, new DecoderState(DecoderState.PAUSED));
                    notPaused.await();
                } else if (audioTrack.getPlayState() == AudioTrack.PLAYSTATE_STOPPED) {
                    mAlive = false;
                }
                int writeRet = audioTrack.write(chunk, offset + bytesWritten, chunk.length - offset - bytesWritten);
                audioLogging.logD(TAG, "writeToAudioTrack(): ********** AUDIOTRACK.WRITE(mChunk.length=%d, (offset + bytesWritten)=%d (mChunk.length - offset - bytesWritten)=%d) -> writeRet=%d)", chunk.length, (offset + bytesWritten), (chunk.length - offset - bytesWritten), writeRet);
                if (writeRet >= 0) {
                    if (writeRet == 0) {
                        audioLogging.logW(TAG, "writeToAudioTrack(): writing to the audio track returned 0 (SUCCESS, no bytes written)");
                    }
                    bytesWritten += writeRet;
                } else {
                    // The write failed for some reason, just break
                    audioLogging.logW(TAG, "writeToAudioTrack(): writing to the audio track failed -- skipping the rest of this sample -- error: %d", writeRet);
                    bytesWritten = chunk.length;
                }
                audioLogging.logD(TAG, "writeToAudioTrack(): toWrite=%d", toWrite);
                toWrite = (chunk.length - offset) - bytesWritten;
            } catch (Exception e) {
                audioLogging.logE(TAG, "writeToAudioTrack(): main loop exception", e);
            } finally {
                if (mAlive) {
                    updateState(chunkPlayer, new DecoderState(DecoderState.DECODING));
                }
                pauseLock.unlock();
            }
        }

        // If we couldn't write the full bytes at the end of the method, report a decoding error
        if (bytesWritten < ((chunk.length - offset))) {
            audioLogging.logW(TAG, "writeToAudioTrack(): DECODING ERROR (bytesWritten < ((mChunk.length - offset)))");
            updateState(chunkPlayer, new DecoderState(DecoderState.DECODER_ERROR));
        }

        totalBytesWritten += bytesWritten;
    }

    private void setMarkerPosition(AudioTrack audioTrack) {
        Long framesWritten = totalBytesWritten / BYTE_MUTLIPLIER_PER_CHUNK;
        int framesWrittenInt = framesWritten.intValue();
        audioLogging.logD(TAG,
                "setMarkerPosition(): this is last chunk, frames written long=%d, frames written int=%d",
                framesWritten, framesWrittenInt);

        //0 disables marker, so set position close to 0.
        audioTrack.setNotificationMarkerPosition(framesWrittenInt != 0 ? framesWrittenInt : -1);
    }

    // region controls (for locking)

    void pauseLockIfNecessary(AudioTrack audioTrack, ChunkPlayer chunkPlayer) {
        try {
            pauseLock.lock();
            printAudioTrackStats(audioTrack);
            if (audioTrack.getPlayState() == AudioTrack.PLAYSTATE_PAUSED) {
                updateState(chunkPlayer, new DecoderState(DecoderState.PAUSED));
                notPaused.await();
            } else if (audioTrack.getPlayState() == AudioTrack.PLAYSTATE_STOPPED) {
                mAlive = false;
            }
        } catch (Exception ignored) {
        } finally {
            if (mAlive) {
                updateState(chunkPlayer, new DecoderState(DecoderState.DECODING));
            }
            pauseLock.unlock();
        }
    }

    void printAudioTrackStats(AudioTrack audioTrack) {
        int state = audioTrack.getState();
        int playState = audioTrack.getPlayState();
        int audioSessionId = audioTrack.getAudioSessionId();
        audioLogging.logSuperFine(TAG, "AudioTrack Stats: {state: %s, playState: %s, audioSessionId: %d}", atStateToString(state), atPlayStateToString(playState), audioSessionId);
    }

    String atStateToString(int in) {
        if (in == AudioTrack.STATE_INITIALIZED) {
            return "STATE_INITIALIZED";
        } else if (in == AudioTrack.STATE_UNINITIALIZED) {
            return "STATE_UNINITIALIZED";
        } else if (in == AudioTrack.STATE_NO_STATIC_DATA) {
            return "STATE_NO_STATIC_DATA";
        }
        return "UNKNOWN";
    }

    String atPlayStateToString(int in) {
        if (in == AudioTrack.PLAYSTATE_PAUSED) {
            return "PLAYSTATE_PAUSED";
        } else if (in == AudioTrack.PLAYSTATE_PLAYING) {
            return "PLAYSTATE_PLAYING";
        } else if (in == AudioTrack.PLAYSTATE_STOPPED) {
            return "PLAYSTATE_STOPPED";
        }
        return "UNKNOWN";
    }

    /**
     * Stop the decoding loop when possible (it should clean-up nicely).
     */
    public void stop() {
        audioLogging.logI(TAG, "stop");
        mAlive = false;
        signalThePauseLock();
    }

    // endregion

    public void play() {
        signalThePauseLock();
    }

    // region testing
    void awaitPause(int seconds) {
        try {
            pauseLock.lock();
            if (seconds > 0) {
                notPaused.await(seconds, TimeUnit.SECONDS);
            } else {
                notPaused.await();
            }
        } catch (Exception ignored) {
        } finally {
            pauseLock.unlock();
        }
    }

    void signalThePauseLock() {
        try {
            pauseLock.lock();
            notPaused.signalAll();
        } catch (Exception ignored) {
        } finally {
            pauseLock.unlock();
        }
    }

    void sleepForAudioToFinish() {
        try {
            Thread.sleep(AUDIO_SLEEP_TO_FINISH_DELAY);
        } catch (InterruptedException e) {
            audioLogging.logE(TAG, "sleepForAudioToFinish interrupted", e);
        }
    }

    @VisibleForTesting
    void setMediaCodec(MediaCodec mediaCodec) {
        mMediaCodec = mediaCodec;
    }

    @VisibleForTesting
    void setAdtsReader(AdtsReader adtsReader) {
        mAdtsReader = adtsReader;
    }

    @VisibleForTesting
    void setNeedToReconfigure(boolean needToReconfigure) {
        this.mNeedToReconfigure = needToReconfigure;
    }

    @VisibleForTesting
    void setChunk(byte[] chunk) {
        this.chunk = chunk;
    }

    @VisibleForTesting
    void incrementCurSample() {
        curSample++;
    }

    @VisibleForTesting
    boolean isAlive() {
        return mAlive;
    }

    @VisibleForTesting
    int getDecoderErrorCount() {
        return mDecoderErrorCount;
    }
}
