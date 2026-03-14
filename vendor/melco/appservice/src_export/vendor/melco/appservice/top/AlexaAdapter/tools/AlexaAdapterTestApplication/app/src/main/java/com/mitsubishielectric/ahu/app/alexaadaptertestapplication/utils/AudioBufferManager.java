/**
 * @file        AudioBufferManager.java
 * Class used to write audio buffer information.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils;

import static com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.Const.AUDIO_BUFFER_MIN_SIZE_16K_SAMPLE;
import static com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.Const.AUDIO_RECORDER_FILE_EXT_WAV;
import static com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.Const.AUDIO_RECORDER_FOLDER;
import static com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.Const.AUDIO_RECORDER_TEMP_FILE;
import static com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.Const.KEY_HEAD_INDEX;
import static com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.Const.KEY_TAIL_INDEX;
import static com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.Const.RECORDER_BPP;
import static com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.Const.RECORDER_SAMPLERATE;
import static com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.Const.SHM_AUDIO_BUFFER_SIZE;

import android.content.Context;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.os.SharedMemory;
import android.system.ErrnoException;
import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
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
    private static AudioBufferManager sAudioBufferManager = new AudioBufferManager();

    /**
     * variable to store the object of shared memory.
     */
    private SharedMemory mSharedMemory;

    /**
     * Variable to store the object of context object.
     */
    private Context mContext;

    /**
     * Variable to store the audio record buffer.
     */
    private final byte[] mAudioRecordBuffer = new byte[SHM_AUDIO_BUFFER_SIZE];

    /**
     * Variable to store the read wait task.
     */
    private final Object mReadWait = new Object();

    /**
     * Variable to store the object of thread pool.
     */
    private ScheduledExecutorService mScheduledExecutorService;

    /**
     * Variable to store the value of file output stream.
     */
    private FileOutputStream mFileOutputStream;

    /**
     * Variable to check if recording status.
     */
    private boolean mIsRecording = false;

    /**
     * Variable to store the value of byte buffer.
     */
    private ByteBuffer mByteBuffer;

    /**
     * Variable to store the object of read task.
     */
    private final Runnable mReadTask = new Runnable() {
        @Override
        public void run() {
            if (mIsRecording) {
                synchronized (mReadWait) {
                    int head = mByteBuffer.getInt(KEY_HEAD_INDEX);
                    int tail = mByteBuffer.getInt(KEY_TAIL_INDEX);
                    Log.w("TEST", "Read thread : headValue : " + head);
                    Log.w("TEST", "Read thread : tailValue : " + tail);
                    int readPos = head * 2;
                    int endPos = tail * 2;
                    int maxReadSize = (endPos - readPos);
                    //Invalid read size when head is greater than tail
                    if (maxReadSize < 0) {
                        maxReadSize = Math.abs(SHM_AUDIO_BUFFER_SIZE - readPos) + endPos;
                    }
                    Log.w("TEST", "Read thread : maxReadSize: " + maxReadSize);

                    if (maxReadSize > 0) {
                        // Reads the data from only in 0.02s
                        int readSize = Math.min(maxReadSize, Const.AUDIO_BUFFER_MIN_SIZE_320_SAMPLE);

                        Log.w("TEST", "Read thread : Shm Buffer read start!!!");
                        Log.w("TEST", "Read thread : readSize: " + readSize + " head " + head + " tail " + tail);
                        int size = getSize(readPos, readSize);
                        while (size != 0) {
                            readDataFromSharedMemory(readPos, size);
                            readPos = (readPos + size) % SHM_AUDIO_BUFFER_SIZE;
                            readSize = readSize - size;
                            size = getSize(readPos, readSize);
                        }
                    } else {
                        Log.w("TEST", "Read thread : Buffer not ready!!!");
                        readWait();
                    }
                }
            } else {
                Log.w("TEST", "Read thread exit!!!");
                closeFile(mFileOutputStream);
                if (mScheduledExecutorService != null) {
                    mScheduledExecutorService.shutdown();
                    mScheduledExecutorService = null;
                }
            }
        }


        private int getSize(int readPos, int readSize) {
            int size;
            // Sample exceeds 0.02s data then resets sample to 0.02s
            readSize = Math.min(readSize, Const.AUDIO_BUFFER_MIN_SIZE_320_SAMPLE);
            int finalSize = readPos + readSize;
            if (finalSize <= SHM_AUDIO_BUFFER_SIZE) {
                size = readSize;
            } else {
                size = SHM_AUDIO_BUFFER_SIZE - readPos;
            }
            return size;
        }
    };

    /**
     * Method to create the object of audio buffer manager object.
     */
    private AudioBufferManager() {

    }

    /**
     * Method to init the objects of audio buffer manager.
     * @param context : context.
     * @param sharedMemory : shared memory object.
     */
    public void init(Context context, SharedMemory sharedMemory) {
        mContext = context;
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
     * Method to start start the playback.
     */
    public void startPlay() {
        new Thread(() -> {
            int buffsize = AudioTrack.getMinBufferSize(RECORDER_SAMPLERATE,
                    AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT);
            AudioTrack audioTrack = new AudioTrack(AudioManager.STREAM_MUSIC,
                    RECORDER_SAMPLERATE, AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT, buffsize,
                    AudioTrack.MODE_STREAM);
            audioTrack.play();

            int buffNr = 0;
            while (mAudioRecordBuffer.length >= buffNr) {
                audioTrack.write(mAudioRecordBuffer, buffNr, buffsize);
                buffNr += buffsize;
            }
        }, "AudioPlay Thread").start();
    }

    /**
     * Method to handle read shared memory data.
     */
    public void readAudioDataFromShm() {
        if (mScheduledExecutorService == null) {
            mScheduledExecutorService = Executors.newScheduledThreadPool(
                    Runtime.getRuntime().availableProcessors());
        }
        mScheduledExecutorService.submit(() -> {
            try {
                mIsRecording = true;
                mFileOutputStream = openFile();
                mByteBuffer = mSharedMemory.mapReadWrite();
                mScheduledExecutorService.scheduleWithFixedDelay(mReadTask,
                        20, 20, TimeUnit.MILLISECONDS);
                Log.w("TEST", "Read thread start!!!");
            } catch (ErrnoException e) {
                e.printStackTrace();
            }
        });
    }

    public void stopRecording() {
        mIsRecording = false;
    }

    private FileOutputStream openFile() {
        // Write the output audio in byte

        String filePath = getTempFilename();
        FileOutputStream os = null;
        try {
            os = new FileOutputStream(filePath);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        return os;
    }

    private void writeAudioDataToFile(FileOutputStream os, byte[] bytes) {
        if (os != null) {
            try {
                os.write(bytes);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void closeFile(FileOutputStream os) {
        if (os != null) {
            copyWaveFile(getTempFilename(), getFilename());
            deleteTempFile();
            try {
                os.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }


    /**
     * Method to read the data from the shared memory.
     * @param readPos : read position.
     * @param readSize : read size.
     */
    private void readDataFromSharedMemory(int readPos, int readSize) {
        int head;
        byte[] bytes = new byte[readSize];
        mByteBuffer.position(readPos);
        mByteBuffer.get(bytes, 0, readSize);

        head = ((readPos + readSize) / 2) % (SHM_AUDIO_BUFFER_SIZE / 2);
        Log.w("TEST", "Read thread : head change: " + head);
        mByteBuffer.putInt(KEY_HEAD_INDEX, head);
        //Log.w("TEST", "Read thread : Buffer read end!!!");
        writeAudioDataToFile(mFileOutputStream, bytes);
    }

    private String getFilename() {
        String filepath = mContext.getCacheDir().getPath();
        File file = new File(filepath, AUDIO_RECORDER_FOLDER);

        if (!file.exists()) {
            file.mkdirs();
        }

        return (file.getAbsolutePath() + "/" + System.currentTimeMillis() + AUDIO_RECORDER_FILE_EXT_WAV);
    }


    private String getTempFilename() {
        String filepath = mContext.getCacheDir().getPath();
        File file = new File(filepath, AUDIO_RECORDER_FOLDER);

        if (!file.exists()) {
            file.mkdirs();
        }

        File tempFile = new File(filepath, AUDIO_RECORDER_TEMP_FILE);

        if (tempFile.exists()) {
            tempFile.delete();
        }

        return file.getAbsolutePath() + "/" + AUDIO_RECORDER_TEMP_FILE;
    }

    private void deleteTempFile() {
        File file = new File(getTempFilename());

        file.delete();
    }

    private void copyWaveFile(String inFilename, String outFilename) {
        FileInputStream in = null;
        FileOutputStream out = null;
        long totalAudioLen = 0;
        long totalDataLen = totalAudioLen + 36;
        long longSampleRate = RECORDER_SAMPLERATE;
        int channels = 1;
        long byteRate = RECORDER_BPP * RECORDER_SAMPLERATE * channels  / 8;

        byte[] data = new byte[AUDIO_BUFFER_MIN_SIZE_16K_SAMPLE];

        try {
            in = new FileInputStream(inFilename);
            out = new FileOutputStream(outFilename);
            totalAudioLen = in.getChannel().size();
            totalDataLen = totalAudioLen + 36;


            writeWaveFileHeader(out, totalAudioLen, totalDataLen,
                    longSampleRate, channels, byteRate);

            while (in.read(data) != -1) {
                out.write(data);
            }

            in.close();
            out.close();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void readWait() {
        synchronized (mReadWait) {
            int tail = 0;
            int head = 0;
            do {
                tail = mByteBuffer.getInt(KEY_TAIL_INDEX);
                head = mByteBuffer.getInt(KEY_HEAD_INDEX);
                try {
                    mReadWait.wait(10);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            } while (tail == head && mIsRecording);
            mReadWait.notifyAll();
        }
    }

    private void writeWaveFileHeader(
            FileOutputStream out, long totalAudioLen,
            long totalDataLen, long longSampleRate, int channels,
            long byteRate) throws IOException {

        byte[] header = new byte[44];

        header[0] = 'R';  // RIFF/WAVE header
        header[1] = 'I';
        header[2] = 'F';
        header[3] = 'F';
        header[4] = (byte) (totalDataLen & 0xff);
        header[5] = (byte) ((totalDataLen >> 8) & 0xff);
        header[6] = (byte) ((totalDataLen >> 16) & 0xff);
        header[7] = (byte) ((totalDataLen >> 24) & 0xff);
        header[8] = 'W';
        header[9] = 'A';
        header[10] = 'V';
        header[11] = 'E';
        header[12] = 'f';  // 'fmt ' chunk
        header[13] = 'm';
        header[14] = 't';
        header[15] = ' ';
        header[16] = 16;  // 4 bytes: size of 'fmt ' chunk
        header[17] = 0;
        header[18] = 0;
        header[19] = 0;
        header[20] = 1;  // format = 1
        header[21] = 0;
        header[22] = (byte) channels;
        header[23] = 0;
        header[24] = (byte) (longSampleRate & 0xff);
        header[25] = (byte) ((longSampleRate >> 8) & 0xff);
        header[26] = (byte) ((longSampleRate >> 16) & 0xff);
        header[27] = (byte) ((longSampleRate >> 24) & 0xff);
        header[28] = (byte) (byteRate & 0xff);
        header[29] = (byte) ((byteRate >> 8) & 0xff);
        header[30] = (byte) ((byteRate >> 16) & 0xff);
        header[31] = (byte) ((byteRate >> 24) & 0xff);
        header[32] = (byte) (channels * 16 / 8);  // block align
        header[33] = 0;
        header[34] = RECORDER_BPP;  // bits per sample
        header[35] = 0;
        header[36] = 'd';
        header[37] = 'a';
        header[38] = 't';
        header[39] = 'a';
        header[40] = (byte) (totalAudioLen & 0xff);
        header[41] = (byte) ((totalAudioLen >> 8) & 0xff);
        header[42] = (byte) ((totalAudioLen >> 16) & 0xff);
        header[43] = (byte) ((totalAudioLen >> 24) & 0xff);

        out.write(header, 0, 44);
    }


}
