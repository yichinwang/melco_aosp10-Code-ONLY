/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    MicrophoneRecorder.java
/// @brief    MicrophoneRecorder.
/// @details  Microphone recorder.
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
import android.media.AudioRecord;
import android.media.MediaRecorder.AudioSource;
import android.util.Log;
import android.os.SystemClock;

import com.mitsubishielectric.ahu.appservice.smartprojection.aap.sink.GalIntegration;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.audiofocus.StateManager;
import com.google.android.projection.protocol.GalReceiver;


import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

public class MicrophoneRecorder implements
    com.google.android.projection.protocol.AudioSource.AudioSourceListener {
    private static final String TAG = MicrophoneRecorder.class.getSimpleName();
    private static final int SAMPLING_RATE = 16000;
    private static final int BIT_8 = 8;
    private static final int BIT_16 = 16;
    private static final int NUMBER_8 = 8;
    private static final int NUMBER_OF_BITS = AudioFormat.ENCODING_PCM_16BIT;
    private static final int NUMBER_OF_CHANNELS = AudioFormat.CHANNEL_IN_MONO;
    private static final int CAPTURE_BUFFER_SIZE = 4096; // multiple of 4KB for
    private static final int REQUEST_WAIT_TIME_MS = 500;
    private static final int DELAY_RECORD_TIME_MS = 170;
    private static final int DELAY_MIN_RECORD_TIME_MS = 10;
    private static final int DELAY_EXTRA_RECORD_TIME_MS = 100;
    private static final int DELAY_MIN_RECORD_COUNT = 0;
    private static final int DELAY_RECORD_COUNT = 70;
    private static final int WAIT_MIC_TIME = 50;
    private static final int DELAY_CLOSE_RECORDING_TIME_MS = 200;
    // AAC
    /*
    private static final int BUFFER_SIZE = Math.max(
            AudioRecord.getMinBufferSize(
                    SAMPLING_RATE, NUMBER_OF_CHANNELS,
                    NUMBER_OF_BITS) * NUMBER_4, CAPTURE_BUFFER_SIZE);
    */
    // HUIG R10-200 buffer size should be 2048
    private static final int BUFFER_SIZE = 2048;

    private AudioSourceThread mAudioThread = null;
    private int mSessionId = 0;
    private int mMaxUnacked = 0;
    private Semaphore mUnackedFrames = null;
    private com.google.android.projection.protocol.AudioSource mGalAudioSource;

    private static MicrophoneRecorder mMicrophoneRecorder = null;
    private ResourceManager mResourceManager = null;
    //for test start
    private AapAudioManager mAapAudioManager = null;
    //for test end
    private GalIntegration mGal = null;
    private Semaphore mWaitRecordRelease = new Semaphore(0);
    private boolean mIsWireConnect = false;

    /**
     * Get the MicrophoneRecorder instance.
     */
    public static synchronized MicrophoneRecorder getInstance() {
        if (mMicrophoneRecorder == null) {
            mMicrophoneRecorder = new MicrophoneRecorder();
        }
        return mMicrophoneRecorder;
    }

    private MicrophoneRecorder() {
        if (mGal != null) {
            setGalAudioSource(mGal.audioSource);
        }
    }

    /**
     * Init manager.
     */
    public void init(GalIntegration gal, ResourceManager rm, boolean isWireConnect) {
        LogUtil.info(TAG,"Init aap audio micphone recorder.");
        mIsWireConnect = isWireConnect;
        mGal = gal;
        mResourceManager = rm;
        mAudioThread = new AudioSourceThread();
        //for test start
        mAapAudioManager = AapAudioManager.getInstance();
        //for test end
    }

    public void setGalAudioSource(
            com.google.android.projection.protocol.AudioSource galAudioSource) {
        LogUtil.info(TAG,"setGalAudioSource is invoke: " + mGalAudioSource);
        mGalAudioSource = galAudioSource;
    }

    public int getSamplingRate() {
        return SAMPLING_RATE;
    }

    /**
     * Get the number of channels.
     */
    @SuppressWarnings("unused")
    public int getNumberOfChannels() {
        if (NUMBER_OF_CHANNELS == AudioFormat.CHANNEL_IN_MONO) {
            return 1;
        }
        return 2;
    }

    //for test start
    private boolean mRecorderStreamSwitcher = false;

    public void setRecorderStreamSwitcher(boolean switcher) {
        mRecorderStreamSwitcher = switcher;
    }
    //for test end
    /**
     * Get the number of bits.
     */

    public int getNumberOfBits() {
        if (NUMBER_OF_BITS == AudioFormat.ENCODING_PCM_16BIT) {
            return BIT_16;
        }
        return BIT_8;
    }

    class AudioSourceThread extends Thread {
        private static final long ACK_TIMEOUT = 200;
        private static final long JOIN_TIMEOUT = 1000;
        private final Object mPauseLock = new Object();
        private final Object mRecordReleseLock = new Object();
        private volatile boolean mPaused = true;
        private volatile boolean mCheckResult = false;
        private volatile boolean mFinished = false;
        private volatile boolean mStarting = false;
        private volatile boolean mSignalStart = false;
        private AudioRecord record = null;

        @Override
        public void run() {
            int framesSent = 0;
            LogUtil.info(TAG, "recording BUFFER_SIZE = " + BUFFER_SIZE
                + " mFinished:" + mFinished
                + " mPaused:" + mPaused
                + " record:" + record);
            int delayCount = 0;
            while (!mFinished) {
                boolean hasMicFocus = StateManager.getInstance().getMicFocusState();
                LogUtil.info(TAG, "recording hasMicFocus:" + hasMicFocus);
                if (!mPaused && record == null && hasMicFocus) {
                    LogUtil.info(TAG, "start recording mIsWireConnect:" + mIsWireConnect);
                    delayCount = 0;
                    LogUtil.info(TAG, " recording callAaEcNrProcessing:" + hasMicFocus);
                    if (mResourceManager != null) {
                        mResourceManager.callAaEcNrProcessing();
                    }
                    mStarting = false;
                    record = new AudioRecord(
                            AudioSource.MIC, SAMPLING_RATE,
                            NUMBER_OF_CHANNELS, NUMBER_OF_BITS,
                            NUMBER_8 * BUFFER_SIZE);
                    if (mIsWireConnect) {
                        SystemClock.sleep(DELAY_RECORD_TIME_MS);
                    } else {
                        if (mAapAudioManager != null) {
                            while (mAapAudioManager.isAacStartPlaying() && !mPaused) {
                                if (mAapAudioManager.isAacWriteLastData()) {
                                    break;
                                } else {
                                    delayCount ++;
                                    if (delayCount >= DELAY_RECORD_COUNT) {
                                        break;
                                    }
                                }
                                SystemClock.sleep(DELAY_MIN_RECORD_TIME_MS);
                            }
                            LogUtil.info(TAG, "start recording delayCount:" + delayCount);
                            if (delayCount == DELAY_MIN_RECORD_COUNT) {
                                SystemClock.sleep(DELAY_RECORD_TIME_MS);
                            } else {
                                SystemClock.sleep(DELAY_EXTRA_RECORD_TIME_MS);
                            }
                        }
                    }
                    LogUtil.info(TAG, "recording start to check mic status");
                    if (mAapAudioManager != null) {
                        mAapAudioManager.setAacWriteLastData(false);
                    }
                    if (mResourceManager != null) {
                        mSignalStart = mResourceManager.getSignalStartState();
                    }
                    LogUtil.info(TAG, "recording mSignalStart:" + mSignalStart);
                    if (mSignalStart) {
                        if (record != null) {
                            LogUtil.info(TAG, "recording is startRecording:" + mStarting);
                            record.startRecording();
                            mStarting = true;
                        } else {
                            LogUtil.info(TAG, "record is null break.");
                            break;
                        }
                    }
                    if (mResourceManager != null) {
                        mCheckResult = mResourceManager.inputStreamCheck();
                        LogUtil.info(TAG, "start recording inputStreamCheck:"
                            + mCheckResult);
                    }
                    framesSent = 0;
                }
                if (mResourceManager != null) {
                    mSignalStart = mResourceManager.getSignalStartState();
                }
                while (!mPaused && record != null && mCheckResult && mSignalStart) {
                    byte[] buf = new byte[BUFFER_SIZE];
                    int toRead = BUFFER_SIZE;
                    while ((toRead > 0) && !isInterrupted() && !mPaused) {
                        int len = record.read(buf, BUFFER_SIZE - toRead, toRead);
                        if (len < 0) {
                            LogUtil.info(TAG, "Error reading from AudioRecord " + len
                                    + " while trying to read " + (BUFFER_SIZE - toRead));
                            break;
                        } else {
                            toRead -= len;
                        }
                    }
                    //for test start,save recorder data
                    if (mAapAudioManager != null && mRecorderStreamSwitcher) {
                        // LogUtil.info(TAG, "Test: save recorder data");
                        mAapAudioManager.saveDataToFile(mAapAudioManager.RECORDER_PATH, buf);
                    }
                    //for test end
                    if (mFinished) {
                        break;
                    }
                    mGalAudioSource.send(0, buf);
                    framesSent++;
                    if (mFinished) {
                        break;
                    }
                    try {
                        // LogUtil.info(TAG, "mUnackedFrames:" + mUnackedFrames.availablePermits());
                        if (!mUnackedFrames.tryAcquire(ACK_TIMEOUT, TimeUnit.MILLISECONDS)) {
                            LogUtil.warning(TAG, "mic ACK timeout, move on");
                        }
                    } catch (InterruptedException exception) {
                        LogUtil.error(TAG, "Dropping audio frame.");
                        Thread.currentThread().interrupt();
                        break;
                    }
                }

                if (!mPaused && !mCheckResult && !mFinished) {
                    synchronized (mPauseLock) {
                        LogUtil.info(TAG, "MicManager check fail, pause record mCheckResult: "
                            + mCheckResult);
                        mPaused = true;
                    }
                }
                LogUtil.debug(TAG, "AudioSourceThread try get mRecordReleseLock");
                synchronized (mRecordReleseLock) {
                    LogUtil.debug(TAG, "AudioSourceThread got mRecordReleseLock");
                    if (mPaused && record != null) {
                        LogUtil.info(TAG, "stopping, sent frames :" + framesSent
                            + " mStarting:" + mStarting);
                        try {
                            if (mStarting) {
                                record.stop();
                                mStarting = false;
                            }
                            record.release();
                            LogUtil.error(TAG, "AudioSourceThread record release end.");
                        } catch (Exception ex) {
                            LogUtil.error(TAG, "stopping Exception:" + ex);
                        }
                        record = null;
                        if (mWaitRecordRelease.hasQueuedThreads()) {
                            mWaitRecordRelease.release();
                        }
                    }
                }
                synchronized (mPauseLock) {
                    while (mPaused && !mFinished) {
                        try {
                            mPauseLock.wait();
                        } catch (InterruptedException exception) {
                            LogUtil.error(TAG, "mPauseLock.wait exception:" + exception.toString());
                            Thread.currentThread().interrupt();
                            break;
                        }
                    }
                }
            }
            LogUtil.debug(TAG, "Reached end of AudioThread");
        }

        public synchronized void onPause(boolean isWait) {
            LogUtil.debug(TAG, "AudioSourceThread onPause is: " + mPaused
                + " mCheckResult:" + mCheckResult + " isWait:" + isWait);
            if (!mCheckResult && mPaused) {
                LogUtil.debug(TAG, "AudioSourceThread is already pause return ");
                return;
            }
            if (isWait) {
                LogUtil.debug(TAG, "Delay pausing mic recording for " + DELAY_CLOSE_RECORDING_TIME_MS);
                SystemClock.sleep(DELAY_CLOSE_RECORDING_TIME_MS);
            }
            synchronized (mPauseLock) {
                mPaused = true;
                mCheckResult = false;
                try {
                    LogUtil.debug(TAG, "AudioSourceThread mWaitRecordRelease tryAcquire start!");
                    if (mWaitRecordRelease.tryAcquire(
                        REQUEST_WAIT_TIME_MS, TimeUnit.MILLISECONDS)) {
                        LogUtil.debug(TAG, "AudioSourceThread record is released!");
                    } else {
                        synchronized (mRecordReleseLock) {
                            LogUtil.debug(TAG, "mWaitRecordRelease wait timeout: " + record
                                + " mStarting:" + mStarting);
                            if (record != null) {
                                if (mStarting) {
                                    record.stop();
                                    mStarting = false;
                                }
                                record.release();
                                record = null;
                                LogUtil.error(TAG, "onPause record release end.");
                            }
                        }
                    }
                } catch (InterruptedException exception) {
                    LogUtil.error(TAG, "mic record exception:" + exception.toString());
                    Thread.currentThread().interrupt();
                }
            }
        }

        public void onResume() {
            LogUtil.debug(TAG, "AudioSourceThread onResume is invoke!");
            synchronized (mPauseLock) {
                mPaused = false;
                mPauseLock.notifyAll();
                if (mWaitRecordRelease.availablePermits() > 0) {
                    mWaitRecordRelease.drainPermits();
                }
            }
        }

        public void shutdown() {
            LogUtil.debug(TAG, "AudioSourceThread shutdown is invoke!");
            mFinished = true;
            mPaused = true;
            mCheckResult = false;
            interrupt();
            // in case interrupt does not take out from wait().
            synchronized (mPauseLock) {
                mPauseLock.notifyAll();
            }
            try {
                join(JOIN_TIMEOUT);
            } catch (InterruptedException exception) {
                // ignore
                LogUtil.error(TAG, "shutdown record exception:" + exception.toString());
                Thread.currentThread().interrupt();
            }
        }
    }

    @Override
    public int microphoneRequestCallback(
            boolean open, boolean ancEnabled, boolean ecEnabled, int maxUnacked) {
        LogUtil.debug(TAG, "microphoneRequestCallback open:" + open + " maxUnacked:"
            + maxUnacked + " mAudioThread:" + mAudioThread);
        mMaxUnacked = maxUnacked;
        if (open) {
            boolean hasMicFocus = StateManager.getInstance().getMicFocusState();
            LogUtil.debug(TAG, "MicPhone hasMicFocus: " + hasMicFocus);
            if (hasMicFocus) {
                startRecord();
            } else {
                LogUtil.debug(TAG, "MicPhone request mic focus.");
                int result = -1;
                if (mResourceManager != null) {
                    result = mResourceManager.requestMicFocus(ResourceConst
                        .MicFocusRequest.MICFOCUS_REQUEST_ANDROIDAUTO_VR);
                    LogUtil.debug(TAG, "requestMicFocus request : " + result);
                }
                if (result == ResourceConst
                        .MicFocusReqResult.MICFOCUS_REQUEST_GRANTED.ordinal()) {
                    StateManager.getInstance().setMicFocusState(true);
                    startRecord();
                } else {
                    LogUtil.debug(TAG, "microphoneRequestCallback can not get mic focus.");
                    StateManager.getInstance().setMicFocusState(false);
                }
            }
        } else {
            pauseRecord(true);
            boolean hasMicFocus = StateManager.getInstance().getMicFocusState();
            int vrSessionState = StateManager.getInstance().getVoiceSessionState();
            LogUtil.debug(TAG, "releaseMicFocus hasMicFocus: " + hasMicFocus
                + " vrSessionState:" + vrSessionState);
            if (hasMicFocus && vrSessionState == GalReceiver.VOICE_RECOGNITION_STATE_ENDED) {
                if (mResourceManager != null) {
                    int ret = mResourceManager.requestMicFocus(ResourceConst
                        .MicFocusRequest.MICFOCUS_RELEASE_ANDROIDAUTO_VR);
                    LogUtil.debug(TAG, "releaseMicFocus result: " + ret);
                    if (ret == ResourceConst
                            .MicFocusReqResult.MICFOCUS_REQUEST_GRANTED.ordinal()) {
                        StateManager.getInstance().setMicFocusState(false);
                    }
                }
            }
        }
        return mSessionId++;
    }

    /**
     * start record audio.
     */
    public void startRecord() {
        if (mUnackedFrames == null) {
            LogUtil.debug(TAG, "startRecord create Semaphore with " + mMaxUnacked);
            mUnackedFrames = new Semaphore(mMaxUnacked);
        }
        if (mAudioThread != null && !mAudioThread.isAlive()) {
            LogUtil.debug(TAG, "startRecord mAudioThread start ");
            mAudioThread.start();
        }
        if (mAudioThread != null) {
            LogUtil.debug(TAG, "startRecord mAudioThread onResume ");
            mAudioThread.onResume();
        }
    }

    /**
     * Pause record audio.
     */
    public synchronized void pauseRecord(boolean isWait) {
        new Thread() {
            public void run() {
                LogUtil.debug(TAG, "pauseRecord isWait:" + isWait);
                if (mAudioThread != null) {
                    mAudioThread.onPause(isWait);
                }
                if (!isWait) {
                    boolean hasMicFocus = StateManager.getInstance().getMicFocusState();
                    LogUtil.debug(TAG, "pauseRecord hasMicFocus: " + hasMicFocus);
                    if (hasMicFocus) {
                        if (mResourceManager != null) {
                            int ret = mResourceManager.requestMicFocus(ResourceConst
                                .MicFocusRequest.MICFOCUS_RELEASE_ANDROIDAUTO_VR);
                            LogUtil.debug(TAG, "pauseRecord result: " + ret);
                            if (ret == ResourceConst
                                    .MicFocusReqResult.MICFOCUS_REQUEST_GRANTED.ordinal()) {
                                StateManager.getInstance().setMicFocusState(false);
                            }
                        }
                    }
                }
            }
        }.start();
    }

    /**
     * Stop audio.
     */
    public void stop() {
        LogUtil.debug(TAG, "stop is invoke!");
        if (mAudioThread != null) {
            mAudioThread.shutdown();
            mAudioThread = null;
        }
    }

    /**
     * Ack call back.
     */
    @Override
    public void ackCallback(int sessionId, int ack) {
        // LogUtil.debug(TAG, "ackCallback sessionId:" + sessionId
        //    + " ack:" + ack);
        mUnackedFrames.release(ack);
    }
}
