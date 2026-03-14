/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    AudioPlayer.java
/// @brief    AudioPlayer.
/// @details  Audio player.
/// @version 1.0
/// @author  guoxin
/// @date    2018-06-08
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-08               zhangshuo         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.aap.audio;

import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.media.MediaCodec;
import android.media.MediaFormat;
import android.media.MediaCodecInfo;
import android.media.AudioAttributes;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.Process;
import android.os.Trace;
import android.os.SystemClock;
import android.util.Log;
import android.util.Pair;
import android.content.Context;

import com.google.android.projection.proto.Protos.MediaCodecType;
import com.google.android.projection.protocol.AudioSink;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.common.AapConfig;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.audiofocus.AapAudioFocusManager;

import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.io.File;
import java.io.RandomAccessFile;
import java.io.FileNotFoundException;
import java.io.IOException;

/**
 * This is an example of playing audio coming from the phone and managing audio
 * focus.
 */
public class AudioPlayer implements
        AudioTrack.OnPlaybackPositionUpdateListener {
    private static final String TAG = AudioPlayer.class.getSimpleName();
    private static final boolean DBG = false;
    private static final boolean DBG_TRACE = false;

    private static final long POLLING_INTERVAL_MS = 200;
    private static final long CACHE_POLLING_INTERVAL_MS = 20;
    private static final long DEQUEUE_INPUT_BUFFER_TIMEOUT_US = 64000;
    private static final long DEQUEUE_OUTPUT_BUFFER_TIMEOUT_US = 64000;
    private static final int DECODED_BUFFER_SIZE = 8192;
    private static final int NUMBER_2 = 2;
    private static final int NUMBER_4 = 4;
    private static final int SAMPLES_FRAME_SIZE_1024 = 1024;
    private static final int SAMPLES_FRAME_SIZE_2048 = 2048;
    private static final int SAMPLES_FRAME_SIZE_3072 = 3072;
    private static final int QUEUE_BUFFER_SIZE = 32;

    private static final long MAX_STOP_WAIT_MS = 1000;
    private static final long AAC_OUTPUT_WAIT_MS = 10;

    private static final int SAMPLING_RATE_48KHZ = 48000;
    private static final int NUM_AUDIO_BUFFERS_TO_START_PLAY_PCM = 3;
    private static final int NUM_AUDIO_BUFFERS_TO_START_PLAY_AAC = 2;
    private static final int NUM_AUDIO_TRACK_WAIT_MEDIA_AAC = 1;
    private static final int NUM_AUDIO_TRACK_WAIT_AAC = 3;
    private static final int NUM_AUDIO_TRACK_WAIT_PCM = 1;
    private static final int NUM_AUDIO_CACHE_AAC_MEDIA = 10;
    private static final int NUM_AUDIO_CACHE_AAC_VR = 5;
    private static final int NUM_AUDIO_SKIP_AAC_MEDIA_AAC = 2;

    private static final int CACHE_WAIT_WRITE_TIME_MS = 5;
    private static final int CACHE_EACH_WRITE_TIME_MS = 15;

    private static final int SAMPLING_RATE_96000 = 96000;
    private static final int SAMPLING_RATE_88200 = 88200;
    private static final int SAMPLING_RATE_64000 = 64000;
    private static final int SAMPLING_RATE_48000 = 48000;
    private static final int SAMPLING_RATE_44100 = 44100;
    private static final int SAMPLING_RATE_32000 = 32000;
    private static final int SAMPLING_RATE_24000 = 24000;
    private static final int SAMPLING_RATE_22050 = 22050;
    private static final int SAMPLING_RATE_16000 = 16000;
    private static final int SAMPLING_RATE_12000 = 12000;
    private static final int SAMPLING_RATE_11025 = 11025;
    private static final int SAMPLING_RATE_8000 = 8000;

    private static final int AUDIO_PROFILE_SHIFT_LEFT_3 = 3;
    private static final int SAMPLE_INDEX_SHIFT_LEFT_7 = 7;
    private static final int SAMPLE_INDEX_MASK = 0x80;
    private static final int CHANNEL_CONFIG_SHIFT_LEFT_3 = 3;

    private boolean mIsEncoded;
    private int mStreamType;
    private int mSamplingRate;
    private int mChannelConfig;
    private int mAudioFormat;
    private AudioSink mAudioSink;
    private int mCurrentSessionId;

    private final ConcurrentLinkedQueue<AudioBuffer> mQ
        = new ConcurrentLinkedQueue<AudioBuffer>();
    private final LinkedBlockingQueue<CacheAudioBuffer> mCacheQueue
        = new LinkedBlockingQueue<CacheAudioBuffer>();
    private AudioTrack mAudioTrack;
    public AudioPlayThread mAudioPlayThread;
    private AacOutputHandlingThread mOutputHandingThread;
    // for aac, codec config is passed as null payload in AudioBuffer and actual
    // data is set here.
    private byte[] mCodecConfig;
    private AudioReceptionThread mReceptionThread;
    // Pair first: session id, second : frames to ACK in that session
    // access to this should be synchronized
    private final LinkedList<Pair<Integer, AtomicInteger>> mFramesToAckForSession
        = new LinkedList<Pair<Integer, AtomicInteger>>();
    private final Handler mMainThreadHandler;
    private int mNumAudioByffersToStartPlay;
    private int mNumDataReceive = 0;
    private int mMediaCodecType = -1;
    private int mAudioType = 0;
    private int mStream = 0;
    private boolean mIsStopAudio = false;
    private int mReceiveDataCount = 0;
    private boolean mIsStopAudioTrack = false;
    private boolean mIsOnStart = false;
    private boolean mIsNeedWaitStart = false;
    private boolean mIsDumpAudio = false;
    private boolean mIsDebugAudio = false;
    private boolean mIsWriteLastData = false;
    private boolean mIsCacheStartPlay = false;
    private boolean mIsStartCheckAudioData = false;
    private RandomAccessFile mRandomFile = null;
    private FileChannel mFileChannel = null;
    public static final String PCM_MEDIA_PATH
        = "/sdcard/dumpAapAudio/pcmMedia_stream.pcm";
    public static final String PCM_MEDIA_NAVI_PATH
        = "/sdcard/dumpAapAudio/pcmMediaNavi_stream.pcm";
    public static final String PCM_MEDIA_VR_PATH =
        "/sdcard/dumpAapAudio/pcmMediaVr_stream.pcm";
    public static final String PCM_GUIDANCE_NAVI_PATH
        = "/sdcard/dumpAapAudio/pcmGuidanceNavi_stream.pcm";
    public static final String PCM_GUIDANCE_VR_PATH
        = "/sdcard/dumpAapAudio/pcmGuidanceVr_stream.pcm";
    public static final String AAC_MEDIA_PATH
        = "/sdcard/dumpAapAudio/aacMedia_stream.pcm";
    public static final String AAC_MEDIA_NAVI_PATH
        = "/sdcard/dumpAapAudio/aacMediaNavi_stream.pcm";
    public static final String AAC_MEDIA_VR_PATH
        = "/sdcard/dumpAapAudio/aacMediaVr_stream.pcm";
    public static final String AAC_GUIDANCE_NAVI_PATH
        = "/sdcard/dumpAapAudio/aacGuidanceNavi_stream.pcm";
    public static final String AAC_GUIDANCE_VR_PATH
        = "/sdcard/dumpAapAudio/aacGuidanceVr_stream.pcm";

    private AapConfig.ValidAudioFocusType mValidFocusType
        = AapConfig.ValidAudioFocusType.VALID_AUDIO_FOCUS_INVALID;

    private Object mCodecFlushLock = new Object();
    private Object mAudioTrackLock = new Object();

    private static final int AUDIO_UNDERFLOW_NOTIFICATION = 1;
    private static final int AUDIO_UNDERFLOW_WAIT_TIME_MS = 500;

    /**
     * Params as in
     * {@link android.media.AudioTrack#AudioTrack(int, int, int, int, int, int)}
     * except missing last two arguments.
     *
     * @param stream the channel of audio.
     * @param audioType the type of audio.
     */
    public AudioPlayer(int stream, int audioType) {
        File debugAudioFile = new File("/sdcard/debugaudio");
        if (debugAudioFile.exists()) {
            mIsDebugAudio = true;
        }
        File audioFile = new File("/sdcard/dumpaudio");
        if (audioFile.exists()) {
            LogUtil.debug(TAG, "Enable dumping audio sink data");
            mIsDumpAudio = true;
            File fileDir = new File("/sdcard/dumpAapAudio");
            if (!fileDir.exists()) {
                fileDir.mkdir();
            }
        }
        mStream = stream;
        mAudioType = audioType;
        if (stream == AapConfig.AUDIO_CHANNEL_MEDIA) {
            if (audioType == AapConfig.AUDIO_TYPE_MEDIA) {
                mStreamType = AapConfig.STREAM_TYPE_MUSIC;
                mSamplingRate = AapConfig.SAMPLING_RATE_MEDIA;
                mChannelConfig = AapConfig.AUDIO_CHANNEL_STEREO;
                mAudioFormat = AapConfig.AUDIO_FORMAT_PCM_16BIT;
                mValidFocusType = AapConfig.ValidAudioFocusType
                    .VALID_AUDIO_FOCUS_MEDIA;
            } else if (audioType == AapConfig.AUDIO_TYPE_GUIDANCE) {
                mStreamType = AapConfig.STREAM_TYPE_NOTIFICATION;
                mSamplingRate = AapConfig.SAMPLING_RATE_MEDIA;
                mChannelConfig = AapConfig.AUDIO_CHANNEL_STEREO;
                mAudioFormat = AapConfig.AUDIO_FORMAT_PCM_16BIT;
                mValidFocusType = AapConfig.ValidAudioFocusType
                    .VALID_AUDIO_FOCUS_NAVI;
            } else if (audioType == AapConfig.AUDIO_TYPE_ASR) {
                mStreamType = AapConfig.STREAM_TYPE_NOTIFICATION;
                mSamplingRate = AapConfig.SAMPLING_RATE_MEDIA;
                mChannelConfig = AapConfig.AUDIO_CHANNEL_STEREO;
                mAudioFormat = AapConfig.AUDIO_FORMAT_PCM_16BIT;
                LogUtil.info(TAG, "audioType " + audioType
                    + " mStreamType" + mStreamType
                    + " mSamplingRate" + mSamplingRate
                    + " mChannelConfig" + mChannelConfig
                    + " mAudioFormat" + mAudioFormat);
                mValidFocusType = AapConfig.ValidAudioFocusType
                    .VALID_AUDIO_FOCUS_VR;
            }
        } else if (stream == AapConfig.AUDIO_CHANNEL_GUIDANCE) {
            if (audioType == AapConfig.AUDIO_TYPE_GUIDANCE) {
                mStreamType = AapConfig.STREAM_TYPE_NOTIFICATION;
                mSamplingRate = AapConfig.SAMPLING_RATE_TTS_48K;
                mChannelConfig = AapConfig.AUDIO_CHANNEL_MONO;
                mAudioFormat = AapConfig.AUDIO_FORMAT_PCM_16BIT;
                mValidFocusType = AapConfig.ValidAudioFocusType
                    .VALID_AUDIO_FOCUS_NAVI;
            } else if (audioType == AapConfig.AUDIO_TYPE_ASR) {
                mStreamType = AapConfig.STREAM_TYPE_NOTIFICATION;
                mSamplingRate = AapConfig.SAMPLING_RATE_TTS_48K;
                mChannelConfig = AapConfig.AUDIO_CHANNEL_MONO;
                mAudioFormat = AapConfig.AUDIO_FORMAT_PCM_16BIT;
                mValidFocusType = AapConfig.ValidAudioFocusType
                    .VALID_AUDIO_FOCUS_VR;
            }
        }
        mMainThreadHandler = new Handler(Looper.getMainLooper());
    }

    public synchronized void registerAudioSink(AudioSink audioSink) {
        mAudioSink = audioSink;
    }

    /**
     * Set up the audio and prepare to play.
     */
    public synchronized void setUp(int mediaCodecType,
        AudioAttributes attributes, Context context) {
        mIsOnStart = false;
        mIsNeedWaitStart = false;
        mMediaCodecType = mediaCodecType;
        mNumDataReceive = 0;
        LogUtil.info(TAG, "audio onSetUp " + mediaCodecType + " start");
        if (mediaCodecType == MediaCodecType.MEDIA_CODEC_AUDIO_PCM.getNumber()) {
            mIsEncoded = false;
            mAudioPlayThread = new PcmPlayThread();
            mNumAudioByffersToStartPlay = NUM_AUDIO_BUFFERS_TO_START_PLAY_PCM;
            LogUtil.info(TAG, "audio onSetUp PCM wait buffer:" + mNumAudioByffersToStartPlay);
        } else if (mediaCodecType == MediaCodecType.MEDIA_CODEC_AUDIO_AAC_LC.getNumber()) {
            mIsEncoded = true;
            mAudioPlayThread = new AacPlayThread();
            mNumAudioByffersToStartPlay = NUM_AUDIO_BUFFERS_TO_START_PLAY_AAC;
            LogUtil.info(TAG, "audio onSetUp AAC wait buffer:" + mNumAudioByffersToStartPlay);
            mOutputHandingThread = new AacOutputHandlingThread();
            mOutputHandingThread.start();

        } else {
            LogUtil.info(TAG, "Unsupported media codec type: " + mediaCodecType);
        }
        createAudioTrack(attributes, context);
        mAudioPlayThread.start();
        mReceptionThread = new AudioReceptionThread();
        mReceptionThread.init();
        LogUtil.info(TAG, "audio onSetUp " + mediaCodecType + " end");
    }

    private void createAudioTrack() {
        int frameSize = getFrameSizeInSamples();
        int minBufferSize = Math.max(
                AudioTrack.getMinBufferSize(mSamplingRate, mChannelConfig, mAudioFormat), frameSize
                * 2 * ((mChannelConfig == AudioFormat.CHANNEL_OUT_STEREO) ? 2 : 1)
                * mNumAudioByffersToStartPlay);
        LogUtil.info(TAG, "createAudioTrack "
            + " mStreamType" + mStreamType
            + " mSamplingRate" + mSamplingRate
            + " mChannelConfig" + mChannelConfig
            + " mAudioFormat" + mAudioFormat
            + " minBufferSize" + minBufferSize);
        mAudioTrack = new AudioTrack(
                mStreamType,
                mSamplingRate,
                mChannelConfig,
                mAudioFormat,
                minBufferSize,
                AudioTrack.MODE_STREAM);
        LogUtil.info(TAG, "AudioTrack minbuffer " + minBufferSize);
        mAudioTrack.setPlaybackPositionUpdateListener(AudioPlayer.this, mMainThreadHandler);
        mAudioTrack.setPositionNotificationPeriod(getFrameSizeInSamples());
    }

    private void createAudioTrack(AudioAttributes attributes, Context context) {
        AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        int frameSize = getFrameSizeInSamples();
        int minBufferSize = Math.max(
                AudioTrack.getMinBufferSize(mSamplingRate, mChannelConfig, mAudioFormat), frameSize
                * NUMBER_4 * ((mChannelConfig == AudioFormat.CHANNEL_OUT_STEREO) ? 2 : 1)
                /** mNumAudioByffersToStartPlay*/);
        LogUtil.info(TAG, "createAudioTrack attributes" + attributes
            + " mStreamType" + mStreamType
            + " mSamplingRate" + mSamplingRate
            + " mChannelConfig" + mChannelConfig
            + " mAudioFormat" + mAudioFormat
            + " minBufferSize" + minBufferSize);
        mAudioTrack = new AudioTrack.Builder()
            .setAudioAttributes(attributes)
            .setAudioFormat(new AudioFormat.Builder()
            .setEncoding(mAudioFormat)
            .setSampleRate(mSamplingRate)
            .setChannelMask(mChannelConfig)
            .build())
            .setBufferSizeInBytes(minBufferSize)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .setSessionId(audioManager.generateAudioSessionId())
            .setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
            .build();

        LogUtil.info(TAG, "AudioTrack minbuffer " + minBufferSize);
    }

    /**
     * Start the audio play.
     */
    public synchronized void onStart(int sessionId) {
        LogUtil.info(TAG, "audio onStart mStreamType:"
            + " audioType:" + mAudioType
            + " StreamType:" + mStreamType
            + " mCacheQueue.isEmpty():" + mCacheQueue.isEmpty());
        mIsStartCheckAudioData = true;
        mCurrentSessionId = sessionId;

        // CACDF-170074 Does not clear audio data for A118
        if (mIsOnStart) {
            LogUtil.info(TAG, "onStart is already play audioType is "
                + mAudioType);
            return;
        }
        mReceiveDataCount = 0;
        mNumDataReceive = 0;
        mIsOnStart = true;
        boolean isPlaying = mAudioPlayThread.isPlaying();
        LogUtil.info(TAG, "onStart isPlaying:" + isPlaying);
        if (!isPlaying) {
            mIsNeedWaitStart = true;
        } else {
            mIsNeedWaitStart = false;
        }
        LogUtil.info(TAG, "audio onStart end mIsNeedWaitStart:"
            + mIsNeedWaitStart);
    }

    /**
     * Stop the audio play.
     */
    public synchronized void onStop(int sessionId) {
        LogUtil.info(TAG, "audio onStop " + " audioType:" + mAudioType
            + " StreamType:" + mStreamType
            + " mIsEncoded:" + mIsEncoded);
        mIsStartCheckAudioData = false;
        if (mAudioPlayThread != null) {
            if (!mIsOnStart) {
                LogUtil.info(TAG, "Media is already pause return");
                return;
            }
            mIsOnStart = false;
            boolean isPlaying = mAudioPlayThread.isPlaying();
            LogUtil.info(TAG, "onStop isPlaying: " + isPlaying);
            if (isPlaying) {
                mReceptionThread.stopAudio();
            }
            LogUtil.info(TAG, "audio onStop end ");
        }
    }

    /**
     * continue Audio Data.
     */
    /* public void continueAudioData() {
        LogUtil.info(TAG, "continueAudioData unack data size "
            + mFramesToAckForSession.size()
            + " audioType:" + mAudioType
            + " StreamType:" + mStreamType);
        int numFrames = mFramesToAckForSession.size();
        if (numFrames > 0) {
            ackAllSavedFrames();
            mFramesToAckForSession.clear();
        }
    } */

    /**
     * Flush and stop Audiotrack.
     */
    public void stopAudioTrack() {
        // synchronized (mAudioTrackLock) {
        if (mAudioTrack != null) {
            LogUtil.debug(TAG, "Flush and stop audio track");
            mIsStopAudioTrack = true;
            mAudioTrack.pause();
            mAudioTrack.flush();
            mAudioTrack.stop();
        }
        // }
    }

    /**
     * Stop the audio play and release.
     */
    public synchronized void onShutdown() {
        if (mReceptionThread != null) {
            LogUtil.debug(TAG, "onShutdown onStop audio and release");
            mReceptionThread.stopAudio();
            mReceptionThread.release();
        }
    }

    /**
     * Handle the audio data.
     */
    public synchronized void feedAudioData(int sessionId, long timestamp, final byte[] data) {
        if (mIsDebugAudio) {
            LogUtil.info(TAG, "feedAudioData is invoke!");
        }
        AudioBuffer audioBuffer = new AudioBuffer();
        audioBuffer.presentationTimeUs = timestamp;
        audioBuffer.payload = data;
        mReceptionThread.receiveAudio(sessionId, audioBuffer);
        // R08-385 && R08-386 && R08-387 && R08-388 && R08-389.
        long [] timestamps = {System.nanoTime()};
        mAudioSink.ackFrames(sessionId, timestamps);
        checkAudioDataValidity(audioBuffer);
    }

    /**
     * Check of the audio valid data.
     * when the data invalid, the "audioBuffer.payload" is all 0,
     * but the "audioBuffer.payload" has actual length, is not 0.
     * *
     * byte[] compareBuff = new byte[audioBuffer.payload.length].
     * The compareBuff is an all 0 empty array.
     * *
     * Arrays. equals (audioBuffer. payload, compareBuff),
     * This operation can check whether the audio data is all zero data.
     *
     * @param audioBuffer audio data from MD.
     */
    private void checkAudioDataValidity(AudioBuffer audioBuffer) {
        if (mIsStartCheckAudioData) {
            if (audioBuffer != null && audioBuffer.payload != null
                && audioBuffer.payload.length > 0) {
                byte[] compareBuff = new byte[audioBuffer.payload.length];
                if (Arrays.equals(audioBuffer.payload, compareBuff)) {
                    LogUtil.info(TAG, "checkAudioDataValidity AudioData is invalid,mAudioType:"
                            + mAudioType + " mStream:" + mStream);
                } else {
                    mIsStartCheckAudioData = false;
                    LogUtil.info(TAG, "checkAudioDataValidity AudioData is valid,mAudioType:"
                        + mAudioType + " mStream:" + mStream);
                }
            } else {
                LogUtil.info(TAG, "checkAudioDataValidity length is 0!,mAudioType:"
                    + mAudioType + " mStream:" + mStream);
            }
        }
    }

    /**
     * Handle codec config.
     */
    public synchronized void onCodecConfig(byte[] data) {
        LogUtil.info(TAG, "onCodecConfig " + data.length + " "
            + (data.length >= 1 ? data[0] : -1) + " "
            + (data.length >= 2 ? data[1] : -1));
        AudioBuffer audioBuffer = new AudioBuffer();
        mCodecConfig = data;
        audioBuffer.presentationTimeUs = 0;
        audioBuffer.payload = null;
        mReceptionThread.receiveAudio(0, audioBuffer);
        // mAudioSink.ackFrames(0, 1);
    }

    /**
     * Stop and tear down.
     */
    public synchronized void tearDown() {
        LogUtil.info(TAG, "tearDown is invoke");
        if (mFramesToAckForSession != null
            && mFramesToAckForSession.size() > 0) {
            LogUtil.info(TAG, "tearDown clear ack list");
            mFramesToAckForSession.clear();
        }
        if (!mQ.isEmpty()) {
            LogUtil.debug(TAG, "tearDown clear mQ size " + mQ.size());
            mQ.clear();
        }
        if (!mCacheQueue.isEmpty()) {
            LogUtil.debug(TAG, "tearDown clear mCacheQueue size " + mQ.size());
            mCacheQueue.clear();
        }
        mIsOnStart = false;
        safeStop(true);
        onShutdown();
        if (mAudioPlayThread != null) {
            LogUtil.info(TAG, "tearDown is release mAudioPlayThread");
            mAudioPlayThread.release();
            mAudioPlayThread = null;
        }
        synchronized (mAudioTrackLock) {
            if (mAudioTrack != null) {
                LogUtil.info(TAG, "tearDown is release mAudioTrack");
                mAudioTrack.release();
                mAudioTrack = null;
            }
        }
        LogUtil.info(TAG, "tearDown is end");
    }

    /**
     * Check AAC AA playing state.
     */
    public boolean isAacStartPlaying() {
        return mIsCacheStartPlay;
    }

    /**
     * Check AAC AA write last data state.
     */
    public boolean isAacWriteLastData() {
        return mIsWriteLastData;
    }

    /**
     * set AAC AA write last data state.
     */
    public void setAacWriteLastData(boolean isWriteLast) {
        LogUtil.info(TAG, "setAacWriteLastData isWriteLast:" + isWriteLast);
        mIsWriteLastData = isWriteLast;
    }

    /**
     * Safe start play audio.
     */
    private void safePlay() {
        LogUtil.info(TAG, "safePlay start");
        if (mAudioPlayThread != null && !mAudioPlayThread.isPlaying()) {
            mAudioPlayThread.startPlaying();
        }
        LogUtil.info(TAG, "safePlay end");
    }

    /**
     * stop audio playing.
     *
     * @param flush
     *            if true, flush all queued data. Otherwise, finish playing and
     *            stop.
     */
    private void safeStop(boolean flush) {
        if (mAudioPlayThread != null && mAudioPlayThread.isPlaying()) {
            LogUtil.debug(TAG, "stop for stream " + mStreamType
                + " flush:" + flush);
            mAudioPlayThread.stopPlaying();
            if (flush) {
                mQ.clear();
            }
        }
    }

    @Override
    public void onMarkerReached(AudioTrack track) {
        // ignore
    }

    @Override
    public void onPeriodicNotification(AudioTrack track) {
        //ackAFrame();
    }

    /* private synchronized void ackAFrame() {
        Pair<Integer, AtomicInteger> pair = getSessionPairForFirstSession();
        if (pair == null) {
            LogUtil.warning(TAG, "pair is null return");
            return;
        }
        AtomicInteger framesToAck = pair.second;
        int ackOld = framesToAck.getAndDecrement();
        // LogUtil.info(TAG, "ackAFrame ackOld:" + ackOld
        //      + " pair.first:" + pair.first);
        if (ackOld >= 0) {
            mAudioSink.ackFrames(pair.first, 1);
        } else {
            LogUtil.warning(TAG, "try to ack frame while ack < 0");
        }
    }

    private synchronized void ackAllFrames(int sessionId, AtomicInteger framesToAck) {
        // LogUtil.warning(TAG, "ackAllFrames is invoke!");
        int ackOld = framesToAck.get();
        while (!framesToAck.compareAndSet(ackOld, 0)) {
            ackOld = framesToAck.get();
            // LogUtil.warning(TAG, "ackAllFrames is ackOld11:" + ackOld);
        }
        LogUtil.warning(TAG, "ackAllFrames is ackOld22:" + ackOld
            + " sessionId:" + sessionId);
        if (ackOld > 0) {
            mAudioSink.ackFrames(sessionId, ackOld);
        }
    }

    private synchronized void ackAllSavedFrames() {
        Pair<Integer, AtomicInteger> pair = removeFirstSession();
        // LogUtil.warning(TAG, "ackAllSavedFrames is invoke:" + pair);
        while (pair != null) {
            int sessionId = pair.first.intValue();
            AtomicInteger framesToAck = pair.second;
            LogUtil.warning(TAG, "ackAllSavedFrames is sessionId:" + sessionId
                + " framesToAck:" + framesToAck.get());
            if (framesToAck.get() > 1) {
                for (int ackOld = 1; ackOld <= framesToAck.get(); ackOld++) {
                    // LogUtil.warning(TAG, "ackAllSavedFrames ack sessionId:" + sessionId
                    //     + " ackOld:" + ackOld);
                    if (ackOld > 0) {
                        mAudioSink.ackFrames(sessionId, ackOld);
                    }
                }
            } else {
                ackAllFrames(sessionId, framesToAck);
            }
            pair = removeFirstSession();
            // LogUtil.warning(TAG, "ackAllSavedFrames is pair:" + pair);
        }
        if (pair == null) {
            LogUtil.error(TAG, "no first session");
        }
    }

    private int getFrameSizeInBytes() {
        int multiplier;
        if (mStreamType == AudioManager.STREAM_MUSIC) {
            multiplier = NUMBER_4;
        } else {
            multiplier = NUMBER_2;
        }
        return multiplier * getFrameSizeInSamples();
    } */

    private int getFrameSizeInSamples() {
        if (mStreamType == AudioManager.STREAM_MUSIC) {
            if (mIsEncoded) {
                return SAMPLES_FRAME_SIZE_2048;
            } else {
                return SAMPLES_FRAME_SIZE_2048;
            }
        } else {
            return SAMPLES_FRAME_SIZE_1024;
        }
    }

    /**
     * Save data file.
     */
    public void saveAudioData(String path, byte[] dataToWrite, int size) {
        // LogUtil.info(TAG, "Test: saveAudioDataToFile  path:" + path);
        if (path != null) {
            try {
                if (mRandomFile == null) {
                    LogUtil.warning(TAG, "Test: new file");
                    mRandomFile = new RandomAccessFile(path, "rw");
                    mFileChannel = mRandomFile.getChannel();
                    mFileChannel.truncate(0);
                }
                mRandomFile.write(dataToWrite, 0, size);
            } catch (FileNotFoundException exception) {
                LogUtil.warning(TAG, "Test: Save meida File FileNotFoundException:"
                        + exception.getMessage());
            } catch (IOException exception) {
                LogUtil.warning(TAG, "Test: Save meida File IOException:" + exception.getMessage());
            } catch (Exception exception) {
                LogUtil.warning(TAG, "Test: Save meida File Exception:" + exception.getMessage());
            }
        }
    }

    /**
     * Close audio data file.
     */
    public void closeAudioFile() {
        try {
            if (mRandomFile != null) {
                mRandomFile.close();
                LogUtil.info(TAG, "closeAudioFile mRandomFile");
                mRandomFile = null;
            }
            if (mFileChannel != null) {
                mFileChannel.close();
                mFileChannel = null;
            }
        } catch (IOException exception) {
            LogUtil.warning(TAG, "closeAudioFile IOException:"
                + exception.getMessage());
            exception.printStackTrace();
        } catch (Exception exception) {
            LogUtil.warning(TAG, "closeAudioFile Exception:"
                + exception.getMessage());
            exception.printStackTrace();
        }
    }

    /* private AtomicInteger getFramesToAck(int sessionId) {
        AtomicInteger framesToAck = null;
        synchronized (mFramesToAckForSession) {
            for (Pair<Integer, AtomicInteger> pair : mFramesToAckForSession) {
                if (pair.first.intValue() == sessionId) {
                    framesToAck = pair.second;
                    break;
                }
            }
            if (framesToAck == null) {
                framesToAck = new AtomicInteger(0);
                mFramesToAckForSession.addLast(
                        new Pair<Integer, AtomicInteger>(
                                new Integer(sessionId), framesToAck));
            }
        }
        return framesToAck;
    }

    private Pair<Integer, AtomicInteger> getSessionPairForFirstSession() {
        synchronized (mFramesToAckForSession) {
            return mFramesToAckForSession.peek();
        }
    }

    private Pair<Integer, AtomicInteger> removeFirstSession() {
        synchronized (mFramesToAckForSession) {
            return mFramesToAckForSession.pollFirst();
        }
    } */

    private class AudioBuffer {
        public long presentationTimeUs = 0;
        public byte[] payload;
    }


    private class CacheAudioBuffer {
        public int bufferSize = 0;
        public byte[] payload;
    }

    private abstract class AudioPlayThread extends Thread {
        private static final int WAIT_TIME_MS = 50;
        private boolean mIsPlaying = false;
        private boolean mIsStartInStopingTimeout = false;
        private boolean mIsInStopPlaying = false;
        private boolean mShouldQuit = false;
        protected final Semaphore mStopWait = new Semaphore(0);
        protected final Semaphore mWaitStopEnd = new Semaphore(0);

        public AudioPlayThread(String threadName) {
            super(threadName);
        }

        public synchronized void startPlaying() {
            LogUtil.info(TAG, "AudioPlayThread startPlaying "
                + " StreamType:" + mStreamType
                + " audioType:" + mAudioType);
            LogUtil.info(TAG, "AudioPlayThread mIsInStopPlaying: " + mIsInStopPlaying
                + " mIsPlaying: " + mIsPlaying
                + " thread id :" + Thread.currentThread().getId());
            if (mIsInStopPlaying) {
                try {
                    boolean isAcquire = mWaitStopEnd.tryAcquire(MAX_STOP_WAIT_MS,
                        TimeUnit.MILLISECONDS);
                    LogUtil.info(TAG, "AudioPlayThread startPlaying wait stop end isAcquire:" + isAcquire);
                    if (isAcquire) {
                        mIsPlaying = true;
                        notifyAll();
                    } else {
                        mIsStartInStopingTimeout = true;
                    }
                } catch (InterruptedException exception) {
                    exception.printStackTrace();
                    LogUtil.info(TAG, "startPlaying InterruptedException");
                    Thread.currentThread().interrupt();
                }
            } else {
                mIsPlaying = true;
                notifyAll();
            }
        }

        public synchronized void stopPlaying() {
            LogUtil.debug(TAG, "AudioPlayThread stopPlaying mStreamType:" + mStreamType
                + " mIsStartInStopingTimeout:" + mIsStartInStopingTimeout);
            LogUtil.debug(TAG, "AudioPlayThread stopPlaying mIsOnStart:" + mIsOnStart
                + " mIsPlaying:" + mIsPlaying
                + " thread id :" + Thread.currentThread().getId());
            mNumDataReceive = 0;
            if (mIsOnStart && mIsPlaying) {
                mIsNeedWaitStart = true;
            }
            synchronized (this) {
                if (!mIsPlaying) {
                    LogUtil.debug(TAG, "AudioPlayThread stopPlaying not start return, "
                        + " mStreamType:" + mStreamType);
                    mIsInStopPlaying = false;
                    mWaitStopEnd.release();
                    return;
                }
                mIsInStopPlaying = true;
                LogUtil.debug(TAG, "AudioPlayThread stopPlaying start"
                    + " mStreamType:" + mStreamType);
                mStopWait.drainPermits();
                mIsPlaying = false;
                notifyAll();
            }
            try {
                mStopWait.tryAcquire(MAX_STOP_WAIT_MS, TimeUnit.MILLISECONDS);
            } catch (InterruptedException exception) {
                exception.printStackTrace();
                LogUtil.info(TAG, "stopPlaying InterruptedException");
                Thread.currentThread().interrupt();
            }
            LogUtil.debug(TAG, "AudioPlayThread stopPlaying after mStopWait"
                + " mStreamType:" + mStreamType
                + " mIsStartInStopingTimeout: " + mIsStartInStopingTimeout);
            mIsInStopPlaying = false;
            mWaitStopEnd.release();
            if (mIsStartInStopingTimeout) {
                mIsStartInStopingTimeout = false;
                mIsPlaying = true;
                notifyAll();
            }
            LogUtil.debug(TAG, "AudioPlayThread stopPlaying end :"
                + " mStreamType:" + mStreamType
                + " mIsPlaying:" + mIsPlaying
                + " thread id :" + Thread.currentThread().getId());
        }

        public void release() {
            synchronized (this) {
                mIsPlaying = false;
                mShouldQuit = true;
                LogUtil.info(TAG, "AudioPlayThread release mShouldQuit " + mShouldQuit);
                notifyAll();
            }
            SystemClock.sleep(WAIT_TIME_MS);
            synchronized (this) {
                try {
                    notifyAll();
                } catch (IllegalMonitorStateException exception) {
                    LogUtil.info(TAG, "AudioPlayThread release notify exception:" + exception.toString());
                    exception.printStackTrace();
                }
            }
            try {
                join();
            } catch (InterruptedException exception) {
                exception.printStackTrace();
                LogUtil.info(TAG, "release InterruptedException");
                Thread.currentThread().interrupt();
            }
            LogUtil.info(TAG, "AudioPlayThread release end join");
        }

        protected  boolean isPlaying() {
            //LogUtil.info(TAG, "isPlaying mIsPlaying " + mIsPlaying);
            return mIsPlaying;
        }

        protected  boolean shouldQuit() {
            return mShouldQuit;
        }

        protected synchronized void waitForEvent() {
            try {
                wait();
            } catch (InterruptedException exception) {
                exception.printStackTrace();
                LogUtil.info(TAG, "waitForEvent InterruptedException");
                Thread.currentThread().interrupt();
            }
        }
    }

    private class PcmPlayThread extends AudioPlayThread {
        public PcmPlayThread() {
            super("Pcm-" + mStreamType);
        }

        @Override
        public void run() {
            Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO);
            LogUtil.info(TAG, "PcmPlayThread starts " + mStreamType + " " + this);
            while (true) {
                synchronized (this) {
                    if (shouldQuit()) {
                        break;
                    }
                    LogUtil.info(TAG, "PcmPlayThread waitForEvent start");
                    waitForEvent();
                    LogUtil.info(TAG, "PcmPlayThread waitForEvent end");
                }
                boolean started = false;
                int buffersWritten = 0;
                // LogUtil.info(TAG, "PCM waitForEvent end isPlaying() " + isPlaying()
                //    + " mQ.size()" + mQ.size());
                while (!shouldQuit() && (isPlaying() || mQ.peek() != null)) {
                    // LogUtil.info(TAG, "PCM thread is running isPlaying() " + isPlaying()
                    //     + " mQ.size()" + mQ.size());
                    AudioBuffer audioBuffer = mQ.poll();
                    if (audioBuffer != null) {
                        if (mIsDumpAudio) {
                            if (mStream == AapConfig.AUDIO_CHANNEL_MEDIA) {
                                if (mAudioType == AapConfig.AUDIO_TYPE_MEDIA) {
                                    saveAudioData(PCM_MEDIA_PATH,
                                        audioBuffer.payload, audioBuffer.payload.length);
                                } else if (mAudioType == AapConfig.AUDIO_TYPE_GUIDANCE) {
                                    saveAudioData(PCM_MEDIA_NAVI_PATH,
                                        audioBuffer.payload,  audioBuffer.payload.length);
                                } else if (mAudioType == AapConfig.AUDIO_TYPE_ASR) {
                                    saveAudioData(PCM_MEDIA_VR_PATH,
                                        audioBuffer.payload,  audioBuffer.payload.length);
                                }
                            } else if (mStream == AapConfig.AUDIO_CHANNEL_GUIDANCE) {
                                if (mAudioType == AapConfig.AUDIO_TYPE_GUIDANCE) {
                                    saveAudioData(PCM_GUIDANCE_NAVI_PATH,
                                        audioBuffer.payload, audioBuffer.payload.length);
                                } else if (mAudioType == AapConfig.AUDIO_TYPE_ASR) {
                                    saveAudioData(PCM_GUIDANCE_VR_PATH,
                                        audioBuffer.payload, audioBuffer.payload.length);
                                }
                            }
                        }
                        synchronized (mAudioTrackLock) {
                            if (mAudioTrack != null) {
                                buffersWritten++;
                                if (!started && buffersWritten == NUM_AUDIO_TRACK_WAIT_PCM) {
                                    LogUtil.info(TAG, "PcmPlayThread start play mStreamType:" + mStreamType);
                                    mAudioTrack.play();
                                    LogUtil.info(TAG, "PcmPlayThread end play mStreamType:" + mStreamType);
                                    started = true;
                                    mIsStopAudioTrack = false;
                                }
                                if (mIsStopAudioTrack && mStream == AapConfig.AUDIO_CHANNEL_MEDIA) {
                                    // LogUtil.info(TAG, "PCM Media audiotrack is stop continue, mStreamType:"
                                    //     + mStreamType);
                                    continue;
                                }
                                if (mIsDebugAudio) {
                                    LogUtil.info(TAG, "PcmPlayThread pcm start write size:"
                                                    + audioBuffer.payload.length);
                                }
                                mAudioTrack.write(audioBuffer.payload, 0, audioBuffer.payload.length);
                                if (mIsDebugAudio) {
                                    LogUtil.info(TAG, "PcmPlayThread pcm end write size:" + audioBuffer.payload.length);
                                }
                            }
                        }
                    }
                }
                synchronized (mAudioTrackLock) {
                    if (mAudioTrack != null) {
                        if (!started) { // only for very short clip. So do noe need notification
                            mAudioTrack.play();
                        }
                        LogUtil.info(TAG, "PcmPlayThread pcm stop audiotrack");
                        mIsStopAudioTrack = false;
                        mAudioTrack.stop();
                    }
                }
                mStopWait.release();
                if (!mQ.isEmpty()) {
                    LogUtil.warning(TAG, "PcmPlayThread data still left in Q, clearing " + mQ.size());
                    mQ.clear();
                }
            }
            LogUtil.info(TAG, "PcmPlayThread ends " + mStreamType + " " + this);
        }
    }

    private class AacPlayThread extends AudioPlayThread {
        private MediaCodec mAacDecoder;
        private MediaFormat audioFormat;
        ByteBuffer[] decoderInputBuffers;

        public AacPlayThread() {
            super("Aac-" + mStreamType);
        }

        private MediaFormat makeAacCodecSpecificData(
            int audioProfile, int sampleRate, int channelConfig) {
            final int[] samplingFreq = {
                SAMPLING_RATE_96000, SAMPLING_RATE_88200,
                SAMPLING_RATE_64000, SAMPLING_RATE_48000,
                SAMPLING_RATE_44100, SAMPLING_RATE_32000,
                SAMPLING_RATE_24000, SAMPLING_RATE_22050,
                SAMPLING_RATE_16000, SAMPLING_RATE_12000,
                SAMPLING_RATE_11025, SAMPLING_RATE_8000
            };

            MediaFormat format = new MediaFormat();
            format.setString(MediaFormat.KEY_MIME, "audio/mp4a-latm");
            format.setInteger(MediaFormat.KEY_SAMPLE_RATE, sampleRate);
            format.setInteger(MediaFormat.KEY_CHANNEL_COUNT, channelConfig);
            // Search the Sampling Frequencies
            int sampleIndex = -1;
            for (int i = 0; i < samplingFreq.length; ++i) {
                if (samplingFreq[i] == sampleRate) {
                    LogUtil.info("TAG", "AacPlayThread kSamplingFreq " + samplingFreq[i] + " i : " + i);
                    sampleIndex = i;
                }
            }

            if (sampleIndex == -1) {
                return null;
            }

            ByteBuffer csd = ByteBuffer.allocate(2);
            csd.put((byte) ((audioProfile << AUDIO_PROFILE_SHIFT_LEFT_3)
                | (sampleIndex >> 1)));

            csd.position(1);
            csd.put((byte) ((byte) ((sampleIndex << SAMPLE_INDEX_SHIFT_LEFT_7)
                & SAMPLE_INDEX_MASK)
                | (byte) (channelConfig << CHANNEL_CONFIG_SHIFT_LEFT_3)));
            csd.flip();
            format.setByteBuffer("csd-0", csd); // add csd-0

            for (int k = 0; k < csd.capacity(); ++k) {
                LogUtil.info("TAG", "AacPlayThread csd : " + csd.array()[k]);
            }
            return format;
        }

        @Override
        public void run() {
            Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO);
            LogUtil.info(TAG, "AacPlayThread starts " + mStreamType + " " + this);
            audioFormat = makeAacCodecSpecificData(
                MediaCodecInfo.CodecProfileLevel.AACObjectLC, mSamplingRate,
                (mChannelConfig == AudioFormat.CHANNEL_OUT_STEREO) ? 2 : 1);
            try {
                mAacDecoder = MediaCodec.createDecoderByType("audio/mp4a-latm");
            } catch (Exception exception) {
                LogUtil.error(TAG, "AacPlayThread create exception " + exception.toString());
            }
            mAacDecoder.configure(audioFormat, null, null, 0);
            mAacDecoder.start();
            decoderInputBuffers = mAacDecoder.getInputBuffers();
            boolean codecConfigSet = false;
            boolean isOutputThreadStart = false;
            while (true) {
                synchronized (this) {
                    if (shouldQuit()) {
                        break;
                    }
                    LogUtil.info(TAG, "AacPlayThread waitForEvent start");
                    waitForEvent();
                    LogUtil.info(TAG, "AacPlayThread waitForEvent end");
                }
                if (isPlaying() && !isOutputThreadStart) {
                    LogUtil.warning(TAG, "AacPlayThread thread start first "
                        + isOutputThreadStart);
                    mOutputHandingThread.setMediaCodec(mAacDecoder);
                    mOutputHandingThread.startPlaying();
                    isOutputThreadStart = true;
                }
                synchronized (mCodecFlushLock) {
                    mOutputHandingThread.setCodecFlushState(false);
                }
                while (!shouldQuit() && (isPlaying() || mQ.peek() != null)) {
                    AudioBuffer audioBuffer = null;
                    /*try {
                        // audioBuffer = mQ.poll(POLLING_INTERVAL_MS, TimeUnit.MICROSECONDS);
                    } catch (InterruptedException exception) {
                        continue;
                    }*/
                    if (isPlaying() && !isOutputThreadStart) {
                        LogUtil.warning(TAG, "AacPlayThread thread start second "
                            + isOutputThreadStart);
                        mOutputHandingThread.setMediaCodec(mAacDecoder);
                        mOutputHandingThread.startPlaying();
                        isOutputThreadStart = true;
                    }
                    audioBuffer = mQ.poll();
                    if (audioBuffer == null) {
                        continue;
                    }
                    byte[] payload = audioBuffer.payload;
                    boolean isCodecConfig = false;
                    if (payload == null) {
                        if (!codecConfigSet && mCodecConfig != null) {
                            payload = mCodecConfig;
                            codecConfigSet = true;
                            isCodecConfig = true;
                        } else {
                            LogUtil.info(TAG, "AacPlayThread payload null, codecconfigset:" + codecConfigSet
                                    + " codecConfig:" + Arrays.toString(mCodecConfig));
                            continue;
                        }
                    }
                    if (Log.isLoggable(TAG, Log.VERBOSE)) {
                        LogUtil.verbose(TAG, "AacPlayThread payload " + Arrays.toString(payload)
                                + " isCodecConfig:" + isCodecConfig);
                    }
                    int inputBufferIndex = -1;
                    try {
                        inputBufferIndex = mAacDecoder.dequeueInputBuffer(
                                DEQUEUE_INPUT_BUFFER_TIMEOUT_US);
                    } catch (IllegalStateException exception) {
                        exception.printStackTrace();
                    }
                    // LogUtil.warning(TAG, "dequeueInputBuffer inputBufferIndex "
                    //     + inputBufferIndex);
                    if (inputBufferIndex < 0) {
                        LogUtil.warning(TAG, "AacPlayThread No input buffer available " + mStreamType);
                        continue;
                    }
                    decoderInputBuffers[inputBufferIndex].clear();
                    decoderInputBuffers[inputBufferIndex].put(payload);
                    synchronized (mCodecFlushLock) {
                        if (!mOutputHandingThread.getCodecFlushState()) {
                            try {
                                mAacDecoder.queueInputBuffer(inputBufferIndex,
                                    0, payload.length, audioBuffer.presentationTimeUs,
                                    isCodecConfig ? MediaCodec.BUFFER_FLAG_CODEC_CONFIG : 0);
                            } catch (IllegalStateException ilException) {
                                LogUtil.warning(TAG, "AacPlayThread queueInputBuffer exception: "
                                    + ilException.toString());
                                continue;
                            }
                        }
                    }
                }

                /*
                if (mOutputHandingThread.isPlaying()) {
                    mOutputHandingThread.stopPlaying();
                    isOutputThreadStart = false;
                }
                try {
                    LogUtil.debug(TAG, "AAC flush codec isOutputThreadStart:"
                        + isOutputThreadStart
                        + " mStreamType:" + mStreamType);
                    mAacDecoder.flush();
                } catch (IllegalStateException exception) {
                    exception.printStackTrace();
                }
                */
                mOutputHandingThread.setOutputPlayingState(false);
                LogUtil.info(TAG, "AacPlayThread mStopWait.release.");
                mStopWait.release();
                if (mQ.size() != 0) {
                    LogUtil.warning(TAG, "AacPlayThread data still left in Q, clearing " + mQ.size());
                    mQ.clear();
                }
            }
            LogUtil.info(TAG, "AacPlayThread quit start");
            mOutputHandingThread.release();
            mAacDecoder.stop();
            mAacDecoder.release();
            LogUtil.info(TAG, "AacPlayThread quit ends " + mStreamType + " " + this);
        }
    }

    private class AacOutputHandlingThread extends AudioPlayThread {
        private static final int NUM_DELAY_STOP_PLAY = 3;
        private MediaCodec mAacDecoder;
        private AacCacheQueueThread mAacCacheQueueThread;
        private final byte[] mDecodedBuffer = new byte[DECODED_BUFFER_SIZE];
        private ByteBuffer[] decoderOutputBuffers;
        private boolean mOutputPlaying = true;
        private boolean mIsCodecFlush = true;
        private int maxWaitNumber = (mStream == AapConfig.AUDIO_CHANNEL_MEDIA)
            ? NUM_AUDIO_CACHE_AAC_MEDIA : NUM_AUDIO_CACHE_AAC_VR;
        private boolean mIsMedia = (mStream == AapConfig.AUDIO_CHANNEL_MEDIA)
            ? true : false;

        public AacOutputHandlingThread() {
            super("AacOutput-" + mStreamType);
            mAacCacheQueueThread = new AacCacheQueueThread();
            mAacCacheQueueThread.start();
        }

        public synchronized void setMediaCodec(MediaCodec aacDecoder) {
            LogUtil.info(TAG, "AacOutputHandlingThread setMediaCodec aacDecoder is null:"
                + (aacDecoder == null));
            mAacDecoder = aacDecoder;
            if (mAacDecoder != null) {
                decoderOutputBuffers = mAacDecoder.getOutputBuffers();
            }
        }

        public synchronized void setCodecFlushState(boolean isCodecFlush) {
            LogUtil.info(TAG, "AacOutputHandlingThread setCodecFlushState-"
                + " isCodecFlush:" + isCodecFlush);
            mIsCodecFlush = isCodecFlush;
        }

        public synchronized boolean getCodecFlushState() {
            // LogUtil.info(TAG,"getCodecFlushState-"
            //     + " mIsCodecFlush:" + mIsCodecFlush);
            return mIsCodecFlush;
        }

        public synchronized void setOutputPlayingState(boolean playing) {
            mOutputPlaying = playing;
            LogUtil.info(TAG, "AacOutputHandlingThread msetOutputPlayingState"
                + " mOutputPlaying:" + mOutputPlaying);
        }

        @Override
        public void run() {
            Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO);
            LogUtil.info(TAG, "AacOutputHandlingThread starts " + mStreamType + " " + this);
            while (true) {
                synchronized (this) {
                    if (shouldQuit()) {
                        break;
                    }
                    LogUtil.info(TAG, "AacOutputHandlingThread waitForEvent start");
                    waitForEvent();
                    LogUtil.info(TAG, "AacOutputHandlingThread waitForEvent end");
                }
                int bytesWritten = 0;
                int outputBufferIndex = 0;
                int buffersWritten = 0;
                boolean started = false;
                int delayStopCount = 0;
                MediaCodec.BufferInfo bufferInfo = new MediaCodec.BufferInfo();
                //mAacCacheQueueThread.startPlaying();
                LogUtil.info(TAG, "AacOutputHandlingThread outputBufferIndex:"
                    + outputBufferIndex + " for audio track stop in thread.");
                while (!shouldQuit()/*isPlaying() || outputBufferIndex >= 0*/) {
                    if (mIsCodecFlush) {
                        SystemClock.sleep(AAC_OUTPUT_WAIT_MS);
                        continue;
                    }
                    if (mAacDecoder == null) {
                        SystemClock.sleep(AAC_OUTPUT_WAIT_MS);
                        continue;
                    }
                    try {
                        outputBufferIndex = mAacDecoder.dequeueOutputBuffer(
                                bufferInfo, DEQUEUE_OUTPUT_BUFFER_TIMEOUT_US);
                    } catch (IllegalStateException exception) {
                        LogUtil.info(TAG, "AacOutputHandlingThread exception " + exception.toString());
                        exception.printStackTrace();
                        break;
                    }
                    if (outputBufferIndex == MediaCodec.INFO_OUTPUT_BUFFERS_CHANGED) {
                        decoderOutputBuffers = mAacDecoder.getOutputBuffers();
                        continue;
                    } else if (outputBufferIndex < 0) {
                        // This can happen often when there comes data exceeding
                        // number of buffers.
                        // So this should not need any special attention.
                        // LogUtil.debug(TAG, "buffer change outputBufferIndex:"
                        //      + outputBufferIndex + " isPlaying(): " + isPlaying()
                        //      + " mStreamType:" + mStreamType
                        //      + " started:" + started
                        //      + " thread id :" + Thread.currentThread().getId());
                        if (!mOutputPlaying || shouldQuit()) {
                            delayStopCount++;
                            LogUtil.info(TAG, "AacOutputHandlingThread stop cache thread is:"
                                + (mAacCacheQueueThread == null)
                                + " mStreamType:" + mStreamType
                                + " delayStopCount:" + delayStopCount
                                + " mAudioPlayThread.isPlaying:" + mAudioPlayThread.isPlaying());
                            if (mStreamType == AapConfig.STREAM_TYPE_MUSIC) {
                                LogUtil.debug(TAG, "AacOutputHandlingThread music does not wait count");
                                delayStopCount = NUM_DELAY_STOP_PLAY;
                            }
                            if (delayStopCount >= NUM_DELAY_STOP_PLAY && !mAudioPlayThread.isPlaying()) {
                                delayStopCount = 0;
                                setOutputPlayingState(true);
                                if (mAacCacheQueueThread != null) {
                                    mAacCacheQueueThread.stopPlaying();
                                }
                                synchronized (mCodecFlushLock) {
                                    if (mAudioPlayThread != null) {
                                        LogUtil.debug(TAG, "AacOutputHandlingThread input thread isPlaying:"
                                            + mAudioPlayThread.isPlaying());
                                        if (!mAudioPlayThread.isPlaying()) {
                                            try {
                                                LogUtil.debug(TAG, "AacOutputHandlingThread flush codec"
                                                    + " mStreamType:" + mStreamType);
                                                mAacDecoder.flush();
                                                setCodecFlushState(true);
                                            } catch (IllegalStateException exception) {
                                                exception.printStackTrace();
                                            }
                                        }
                                    }
                                }
                                buffersWritten = 0;
                                started = false;
                            }
                        }
                        continue;
                    }
                    ByteBuffer decodedData = decoderOutputBuffers[outputBufferIndex];
                    decodedData.position(bufferInfo.offset);
                    decodedData.limit(bufferInfo.offset + bufferInfo.size);
                    if ((bufferInfo.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) {
                        LogUtil.debug(TAG, "AacOutputHandlingThread config from AAC decoder outputBufferIndex:"
                            + outputBufferIndex);
                        // ignore
                        mAacDecoder.releaseOutputBuffer(outputBufferIndex, false);
                    } else if ((bufferInfo.flags & MediaCodec.INFO_OUTPUT_BUFFERS_CHANGED) != 0) {
                        LogUtil.debug(TAG, "AacOutputHandlingThread buffer change from AAC decoder outputBufferIndex:"
                            + outputBufferIndex);
                        decoderOutputBuffers = mAacDecoder.getOutputBuffers();
                    } else if ((bufferInfo.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        LogUtil.debug(TAG, "AacOutputHandlingThread EOS from AAC decoder outputBufferIndex:"
                            + outputBufferIndex);
                    } else {
                        // if (getFrameSizeInBytes() != bufferInfo.size) {
                            // LogUtil.warning(TAG, " protocol buffer size " + getFrameSizeInBytes()
                            //        + " while actual size " + bufferInfo.size);
                        // }
                        // LogUtil.debug(TAG, "handle data bufferInfo.size:" + bufferInfo.size
                        //     + " outputBufferIndex: " + outputBufferIndex);
                        decodedData.get(mDecodedBuffer, 0, bufferInfo.size);
                        mAacDecoder.releaseOutputBuffer(outputBufferIndex, false);
                        if (mIsDebugAudio) {
                            LogUtil.info(TAG, "AacOutputHandlingThread Aac Thread out put offer start size:"
                                 + bufferInfo.size);
                        }
                        CacheAudioBuffer cacheAudioBuffer = new CacheAudioBuffer();
                        cacheAudioBuffer.bufferSize = bufferInfo.size;
                        cacheAudioBuffer.payload = Arrays.copyOf(mDecodedBuffer,bufferInfo.size);
                        if (mIsMedia) {
                            if (mReceiveDataCount < NUM_AUDIO_SKIP_AAC_MEDIA_AAC) {
                                mReceiveDataCount ++;
                                LogUtil.info(TAG, "AacOutputHandlingThread Aac Thread media output offer skip "
                                     + bufferInfo.size);
                            } else {
                                mCacheQueue.offer(cacheAudioBuffer);
                            }
                        } else {
                            mCacheQueue.offer(cacheAudioBuffer);
                        }
                        if (mIsDebugAudio) {
                            LogUtil.info(TAG, "AacOutputHandlingThread Aac Thread out put offer end size:"
                                 + bufferInfo.size
                                 + " started:" + started
                                 + " buffersWritten:" + buffersWritten);
                        }
                        buffersWritten++;
                        if (!started && buffersWritten == maxWaitNumber) {
                            LogUtil.info(TAG, "AacOutputHandlingThread startPlaying Cache Thread start buffersWritten:"
                                + buffersWritten);
                            mWaitStopEnd.release();
                            mAacCacheQueueThread.startPlaying();
                            started = true;
                            LogUtil.info(TAG, "AacOutputHandlingThread startPlaying Cache Thread end mStreamType:"
                                + mStreamType);
                        }
                        bytesWritten += bufferInfo.size;
                    }
                }
                mStopWait.release();
                LogUtil.info(TAG, "AacOutputHandlingThread bytes written:" + bytesWritten
                    + " mStreamType:" + mStreamType);
            }
            mAacCacheQueueThread.release();
            LogUtil.info(TAG, "AacOutputHandlingThread ends " + mStreamType + " " + this);
        }
    }

    private class AacCacheQueueThread extends AudioPlayThread  {
        public AacCacheQueueThread() {
            super("AacCache-" + mStreamType);
        }

        @Override
        public void run() {
            Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO);
            LogUtil.info(TAG, "AacCacheQueueThread start");
            while (true) {
                synchronized (this) {
                    if (shouldQuit()) {
                        break;
                    }
                    LogUtil.info(TAG, "AacCacheQueueThread waitForEvent start");
                    waitForEvent();
                    LogUtil.info(TAG, "AacCacheQueueThread waitForEvent end");
                }
                CacheAudioBuffer cacheAudioBuffer = null;
                boolean started = false;
                int buffersWritten = 0;
                long curWriteTime = SystemClock.elapsedRealtime();
                long lastWriteTime = SystemClock.elapsedRealtime();
                while (!shouldQuit() && (isPlaying() || mCacheQueue.peek() != null)) {
                    curWriteTime = SystemClock.elapsedRealtime();
                    /*
                    if (buffersWritten >= NUM_AUDIO_TRACK_WAIT_AAC) {
                        if ((curWriteTime - lastWriteTime) < CACHE_EACH_WRITE_TIME_MS) {
                            if (mIsDebugAudio) {
                                LogUtil.info(TAG, "Aac cache write too fast, wait 5ms");
                            }
                            SystemClock.sleep(CACHE_WAIT_WRITE_TIME_MS);
                            continue;
                        }
                    }
                    */
                    try {
                        cacheAudioBuffer = mCacheQueue.poll(CACHE_POLLING_INTERVAL_MS,
                            TimeUnit.MICROSECONDS);
                    } catch (InterruptedException exception) {
                        LogUtil.info(TAG, "AacCacheQueueThread InterruptedException");
                        Thread.currentThread().interrupt();
                        continue;
                    }
                    if (cacheAudioBuffer == null) {
                        if (mIsDebugAudio) {
                            LogUtil.info(TAG, "AacCacheQueueThread cacheAudioBuffer null, continue");
                        }
                        SystemClock.sleep(1);
                        continue;
                    }
                    byte[] payload = cacheAudioBuffer.payload;
                    if (payload == null) {
                        if (mIsDebugAudio) {
                            LogUtil.info(TAG, "AacCacheQueueThread payload null, continue");
                        }
                        SystemClock.sleep(1);
                        continue;
                    }
                    if (buffersWritten < NUM_AUDIO_TRACK_WAIT_AAC) {
                        buffersWritten++;
                    }
                    synchronized (mAudioTrackLock) {
                        if (mAudioTrack != null) {
                            if (mIsDebugAudio) {
                                LogUtil.info(TAG, "AacCacheQueueThread media write start size:"
                                    + cacheAudioBuffer.bufferSize);
                            }
                            if (!started && buffersWritten == NUM_AUDIO_TRACK_WAIT_MEDIA_AAC) {
                                LogUtil.info(TAG, "AacCacheQueueThread Cache start play media mStreamType:"
                                    + mStreamType);
                                mAudioTrack.play();
                                started = true;
                                mIsCacheStartPlay = true;
                                mIsWriteLastData = false;
                                mIsStopAudioTrack = false;
                                LogUtil.info(TAG, "AacCacheQueueThread Cache end play media mStreamType:"
                                    + mStreamType);
                            }
                            if (mIsStopAudioTrack && mStream == AapConfig.AUDIO_CHANNEL_MEDIA) {
                                // LogUtil.info(TAG, "AAC Media audiotrack is stop continue, mStreamType:"
                                //     + mStreamType);
                                continue;
                            }
                            /*
                            int totalWrite = 0;
                            int writeNumber = 0;
                            do {
                                writeNumber = mAudioTrack.write(cacheAudioBuffer.payload, totalWrite,
                                    cacheAudioBuffer.bufferSize - totalWrite, AudioTrack.WRITE_NON_BLOCKING);
                                LogUtil.info(TAG, "Aac Cache Thread media write size:" + writeNumber);
                                totalWrite = totalWrite + writeNumber;
                            } while (totalWrite < cacheAudioBuffer.bufferSize);
                            */
                            if (mIsDumpAudio) {
                                if (mStream == AapConfig.AUDIO_CHANNEL_MEDIA) {
                                    if (mAudioType == AapConfig.AUDIO_TYPE_MEDIA) {
                                        saveAudioData(AAC_MEDIA_PATH,
                                            cacheAudioBuffer.payload, cacheAudioBuffer.bufferSize);
                                    } else if (mAudioType == AapConfig.AUDIO_TYPE_GUIDANCE) {
                                        saveAudioData(AAC_MEDIA_NAVI_PATH,
                                            cacheAudioBuffer.payload, cacheAudioBuffer.bufferSize);
                                    } else if (mAudioType == AapConfig.AUDIO_TYPE_ASR) {
                                        saveAudioData(AAC_MEDIA_VR_PATH,
                                            cacheAudioBuffer.payload, cacheAudioBuffer.bufferSize);
                                    }
                                } else if (mStream == AapConfig.AUDIO_CHANNEL_GUIDANCE) {
                                    if (mAudioType == AapConfig.AUDIO_TYPE_GUIDANCE) {
                                        saveAudioData(AAC_GUIDANCE_NAVI_PATH,
                                            cacheAudioBuffer.payload, cacheAudioBuffer.bufferSize);
                                    } else if (mAudioType == AapConfig.AUDIO_TYPE_ASR) {
                                        saveAudioData(AAC_GUIDANCE_VR_PATH,
                                            cacheAudioBuffer.payload, cacheAudioBuffer.bufferSize);
                                    }
                                }
                            }
                            mAudioTrack.write(cacheAudioBuffer.payload, 0,cacheAudioBuffer.bufferSize);
                            lastWriteTime = SystemClock.elapsedRealtime();
                            if (mIsDebugAudio) {
                                LogUtil.info(TAG, "AacCacheQueueThread media write end size:"
                                    + cacheAudioBuffer.bufferSize);
                            }
                        }
                    }
                }
                mStopWait.release();
                if (started) {
                    mIsWriteLastData = true;
                    mIsCacheStartPlay = false;
                    LogUtil.info(TAG, "AacCacheQueueThread mAudioTrack stop start");
                    synchronized (mAudioTrackLock) {
                        if (mAudioTrack != null) {
                            mIsStopAudioTrack = false;
                            mAudioTrack.stop();
                        }
                    }
                    started = false;
                    buffersWritten = 0;
                    LogUtil.info(TAG, "AacCacheQueueThread mAudioTrack stop end");
                }
                if (!mQ.isEmpty()) {
                    LogUtil.info(TAG, "AacCacheQueueThread mQ clear buffer");
                    mQ.clear();
                }
                if (!mCacheQueue.isEmpty()) {
                    LogUtil.info(TAG, "AacCacheQueueThread Cache clear buffer");
                    mCacheQueue.clear();
                }
            }
            LogUtil.info(TAG, "AacCacheQueueThread ends " + mStreamType + " " + this);
        }
    }

    private class AudioReceptionThread {
        private static final long INIT_WAIT_TIME_MS = 5000;
        private final Semaphore mInitSemaphore = new Semaphore(0);
        private Looper mLooper;
        private ReceptionHandler mHandler;
        private AudioUnderflowHandler mAudioUnderflowHandler;
        private volatile boolean mReleased = false;

        private final Thread mThread = new Thread() {
            @Override
            public void run() {
                Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO);
                Looper.prepare();
                mLooper = Looper.myLooper();
                mHandler = new ReceptionHandler();
                mAudioUnderflowHandler = new AudioUnderflowHandler();
                mInitSemaphore.release();
                Looper.loop();
            }
        };

        public void init() {
            mThread.start();
            try {
                mInitSemaphore.tryAcquire(INIT_WAIT_TIME_MS, TimeUnit.MILLISECONDS);
            } catch (InterruptedException exception) {
                LogUtil.error(TAG, "audio init exception:" + exception.toString());
                Thread.currentThread().interrupt();
            }
        }

        public void release() {
            mReleased = true;
            if (mLooper != null) {
                mLooper.quit();
            }
        }

        public void receiveAudio(int sessionId, AudioBuffer buffer) {
            if (mReleased) {
                return;
            }
            if (mHandler != null) {
                mHandler.sendMessage(
                        mHandler.obtainMessage(ReceptionHandler.DO_RECEIVE, sessionId, 0, buffer));
            }
        }

        public void startAudio() {
            if (mReleased) {
                return;
            }
            if (mHandler != null) {
                mHandler.sendMessage(
                        mHandler.obtainMessage(ReceptionHandler.DO_START));
            }
        }

        public void stopAudio() {
            if (mReleased) {
                return;
            }
            if (mHandler != null) {
                mHandler.sendMessage(
                        mHandler.obtainMessage(ReceptionHandler.DO_STOP));
            }
        }

        /**
         * This can be improved by adjusting timeout based on audio config, but
         * for simplicity, use big enough value now. The value is set to
         * somewhat big as latency can be bigger during initial start-up.
         */
        private static final long BUFFER_ADD_TIMEOUT_MS = 200;

        private void doReceive(int sessionId, AudioBuffer buffer) {
            // still a hack to handle codecconfig through normal data
            // codecconfig should not be ACKed
            if (buffer != null && buffer.payload != null) {
                // AtomicInteger frameToAck = getFramesToAck(sessionId);
                // frameToAck.incrementAndGet();
                mNumDataReceive++;
                // ackAFrame();
                mQ.offer(buffer);
                if (AapAudioFocusManager.getInstance().hasValidAudioFocus(mValidFocusType)) {
                    if (mIsNeedWaitStart
                        && mNumDataReceive >= mNumAudioByffersToStartPlay) {
                        if (mReceptionThread != null) {
                            LogUtil.info(TAG, "doReceive need start audio"
                                + " audioType:" + mAudioType
                                + " StreamType:" + mStreamType
                                + " mNumDataReceive:" + mNumDataReceive);
                            mIsWriteLastData = false;
                            mIsCacheStartPlay = false;
                            mReceptionThread.startAudio();
                        }
                        mIsNeedWaitStart = false;
                    }
                }
                if (mIsDebugAudio) {
                    LogUtil.info(TAG, "doReceive mNumDataReceive"
                        + " mNumDataReceive:" + mNumDataReceive);
                }
            }
        }

        private class ReceptionHandler extends Handler {
            private static final int DO_RECEIVE = 1;
            private static final int DO_START = 2;
            private static final int DO_STOP = 3;
            private boolean mStarted = false;

            @Override
            public void handleMessage(Message msg) {
                switch (msg.what) {
                    case DO_RECEIVE: {
                        if (DBG_TRACE) {
                            Trace.beginSection("audioData");
                        }
                        doReceive(msg.arg1, (AudioBuffer) msg.obj);
                        resetTime();
                        if (DBG_TRACE) {
                            Trace.endSection();
                        }
                        break;
                    }
                    case DO_START: {
                        mStarted = true;
                        mIsStopAudio = false;
                        if (DBG_TRACE) {
                            Trace.beginSection("audioStart");
                        }
                        AudioPlayer.this.safePlay();
                        if (DBG_TRACE) {
                            Trace.endSection();
                        }
                        break;
                    }
                    case DO_STOP: {
                        mIsStopAudio = true;
                        if (!mStarted) {
                            return;
                        }
                        mStarted = false;
                        if (DBG_TRACE) {
                            Trace.beginSection("audioStop");
                        }
                        AudioPlayer.this.safeStop(false);
                        LogUtil.info(TAG, "stream stopped type:" + mStreamType);
                        // ackAllSavedFrames();
                        if (DBG_TRACE) {
                            Trace.endSection();
                        }
                        break;
                    }
                    default:
                        break;
                }
            }
        }

        private class AudioUnderflowHandler extends Handler {
            @Override
            public void handleMessage(Message msg) {
                switch (msg.what) {
                    case AUDIO_UNDERFLOW_NOTIFICATION: {
                        // R08-406
                        LogUtil.debug(TAG, "mIsStopAudio:" + mIsStopAudio
                            + ", mQ is empty " + mQ.isEmpty());
                        if (!mIsStopAudio && mQ.isEmpty()) {
                            mAudioSink.sendUnderflowNotification(mCurrentSessionId);
                        } else {
                            this.removeMessages(AUDIO_UNDERFLOW_NOTIFICATION);
                        }
                        break;
                    }
                    default:
                        break;
                }
            }
        }

        private void resetTime() {
            if (mAudioUnderflowHandler != null) {
                mAudioUnderflowHandler.removeMessages(AUDIO_UNDERFLOW_NOTIFICATION);
                mAudioUnderflowHandler
                        .sendEmptyMessageDelayed(AUDIO_UNDERFLOW_NOTIFICATION, AUDIO_UNDERFLOW_WAIT_TIME_MS);
            }
        }
    }
}
