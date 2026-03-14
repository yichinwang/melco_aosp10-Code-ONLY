/**
 * @file        AudioBufferManager.java
 * Class used to write audio buffer information.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

import static com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.Constants.KEY_HEAD_INDEX;
import static com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.Constants.KEY_TAIL_INDEX;
import static com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.Constants.RECORDER_SAMPLERATE;
import static com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.Constants.SHM_AUDIO_BUFFER_SIZE;

import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.SharedMemory;
import android.system.ErrnoException;

import java.nio.ByteBuffer;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Implementation for AudioBufferManager.java class.
 * Class used to write the alexa audio buffer.
 */
public class AudioBufferManager {

    /**
     * variable to store the object of audio buffer manager.
     */
    private static AudioBufferManager sAudioBufferManager;

    /**
     * variable to store the object of shared memory.
     */
    private SharedMemory mSharedMemory;

    /**
     * variable to store the object of recorder object.
     */
    private AudioRecord mRecorder = null;

    /**
     * variable to store to lock a synchronized object.
     */
    private final Object mMutexLockWrite = new Object();

    /**
     * variable to store to lock a synchronized object.
     */
    private final Object mRecordingObjectLock = new Object();

    /**
     * Variable to store the object of thread pool.
     */
    private ScheduledExecutorService mScheduledExecutorService;

    /**
     * Variable to store the status of recording.
     */
    private boolean mIsRecording = false;

    /**
     * Variable to store the value of read buffer size in short data.
     */
    private int mReadBufferSizeInShort = Constants.AUDIO_BUFFER_MIN_SIZE_640_SAMPLE_IN_SHORT;

    /**
     * Variable to store the variable of byte buffer.
     */
    private ByteBuffer mBuffer;

    /**
     * Variable to store the variable of AlexaAdapterLog.
     */
    private final AlexaAdapterLog mLogUtility;

    /**
     * Variable to store the object of read thread.
     */
    private final Object mReadWait = new Object();

    /**
     * Variable to store the object of Runnable.
     */
    private final Runnable mReadSharedMemoryAction = new Runnable() {

        /**
         * Method to handle read shared memory action.
         */
        @Override
        public void run() {
            if (mIsRecording) {
                synchronized (mMutexLockWrite) {
                    readFromMicAndUpdateToSharedMemory();
                }
            } else {
                AlexaAdapterLog.log(Constants.TAG, "Write thread exit!!!");
            }
        }

        /**
         * Method to handle read data from mic and update the same in shared memory.
         */
        private void readFromMicAndUpdateToSharedMemory() {
            // gets the voice output from microphone to byte format
            short[] readData = new short[mReadBufferSizeInShort];
            mRecorder.read(readData, 0, mReadBufferSizeInShort);
            int tail = mBuffer.getInt(KEY_TAIL_INDEX);
            int head;
            for (int i = 0; i < readData.length; i++) {
                //Current write position of sample
                int writePos = (tail * 2);

                //write sample to buffer
                byte[] byteData = AlexaUtils.short2byte(readData[i]);
                for (int j = 0; j < byteData.length; j++) {
                    writePos = writePos % SHM_AUDIO_BUFFER_SIZE;
                    mBuffer.put(writePos, byteData[j]);
                    writePos++;
                }
                //advance tail position to next index.
                tail++;
                tail = tail % (SHM_AUDIO_BUFFER_SIZE / 2);
                mBuffer.putInt(KEY_TAIL_INDEX, tail);
                // Checks write overflow
                head = mBuffer.getInt(KEY_HEAD_INDEX);
                if (isWriteOverFlow(head, tail)) {
                    readWait();
                }
            }
        }

        /**
         * Method to check if shared memory write is in overflow.
         * @param head : head.
         * @param tail : tail.
         * @return true if overflow.
         */
        private boolean isWriteOverFlow(int head, int tail) {
            return (head == 0 && tail == 0)
                    || (tail == head - 1);
        }

        /**
         * Method to read data
         */
        private void readWait() {
            synchronized (mReadWait) {
                int tail;
                int head;
                do {
                    tail = mBuffer.getInt(KEY_TAIL_INDEX);
                    head = mBuffer.getInt(KEY_HEAD_INDEX);
                    try {
                        mReadWait.wait(10);
                    } catch (InterruptedException e) {
                        AlexaAdapterLog.getLogInstance().warn(AlexaAdapterServiceLogId.AAS_EXCEPTION_LOG,
                                "startHeadAdvanceThread handler", e);
                        Thread.currentThread().interrupt();
                    }
                } while (isWriteOverFlow(head, tail));
                mReadWait.notifyAll();
            }
        }
    };

    /**
     * Method to create the object of audio buffer manager object.
     */
    private AudioBufferManager() {
        mLogUtility = AlexaAdapterLog.getLogInstance();
    }

    /**
     * Method to init the objects of audio buffer manager.
     * @param sharedMemory : shared memory object.
     */
    public void init(SharedMemory sharedMemory) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_AUD_BUFFER_MGR_INIT);
        mSharedMemory = sharedMemory;
    }

    /**
     * Method to get the instance of audio buffer manager.
     * @return AudioBufferManager object.
     */
    public static AudioBufferManager getInstance() {
        if (sAudioBufferManager == null) {
            sAudioBufferManager = new AudioBufferManager();
        }
        return sAudioBufferManager;
    }

    /**
     * Method to start the audio buffer.
     */
    public void startRecording() {
        synchronized (mRecordingObjectLock) {
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_AUD_BUFFER_MGR_START_RECORDING, mIsRecording);
            if (!mIsRecording) {
                // Calculating minimum buffer size.
                int size = Math.max(Constants.AUDIO_BUFFER_MIN_SIZE_1280_SAMPLE_IN_BYTES,
                        AudioRecord.getMinBufferSize(RECORDER_SAMPLERATE, AudioFormat.CHANNEL_IN_MONO,
                                AudioFormat.ENCODING_PCM_16BIT));
                // Minimum the size is in bytes, Here we are converting the byte size to it's short size.
                mReadBufferSizeInShort = size / 2;
                // Recorder is created with (size * 10) byte buffer.
                mRecorder = new AudioRecord(MediaRecorder.AudioSource.MIC,
                        RECORDER_SAMPLERATE, AudioFormat.CHANNEL_IN_MONO,
                        AudioFormat.ENCODING_PCM_16BIT, size * 10);
                mRecorder.startRecording();
                mIsRecording = true;
                if (mScheduledExecutorService == null) {
                    mScheduledExecutorService = Executors.newScheduledThreadPool(
                            Runtime.getRuntime().availableProcessors());
                }
                mScheduledExecutorService.submit(this::scheduleStartWritingThread);
            }
        }
    }

    /**
     * Method to stop the current audio buffer.
     */
    public void stopRecording() {
        synchronized (mRecordingObjectLock) {
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_AUD_BUFFER_MGR_STOP_RECORDING, mIsRecording);
            // stops the recording activity
            if (null != mRecorder) {
                mIsRecording = false;
                mRecorder.stop();
                mRecorder.release();
                mRecorder = null;
                if (mScheduledExecutorService != null) {
                    mScheduledExecutorService.shutdown();
                    mScheduledExecutorService = null;
                }
            } else {
                mLogUtility.info(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                        "AudioBufferManager stopRecording mRecorder");
            }
        }
    }

    /**
     * Method to stop the current audio buffer.
     */
    public void stopRecordingAndClearBuffer() {
        stopRecording();
        synchronized (mRecordingObjectLock) {
            if (mBuffer != null) {
                mBuffer.putInt(KEY_TAIL_INDEX, 0);
                mBuffer.putInt(KEY_HEAD_INDEX, 0);
            } else {
                mLogUtility.info(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                        "AudioBufferManager stopRecordingAndClearBuffer mBuffer");
            }
        }
    }

    /**
     * Method to the data to the shared memory start.
     */
    private void scheduleStartWritingThread() {
        try {
            mBuffer = mSharedMemory.mapReadWrite();
            mScheduledExecutorService.scheduleWithFixedDelay(mReadSharedMemoryAction,
                    0, 20, TimeUnit.MILLISECONDS);
        } catch (ErrnoException e) {
            AlexaAdapterLog.getLogInstance().warn(AlexaAdapterServiceLogId.AAS_EXCEPTION_LOG,
                    "scheduleStartWritingThread", e);
        }
    }
}
