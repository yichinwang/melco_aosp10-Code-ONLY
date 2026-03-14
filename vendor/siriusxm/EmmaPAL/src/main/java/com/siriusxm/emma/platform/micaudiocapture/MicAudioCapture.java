package com.siriusxm.emma.platform.micaudiocapture;

import android.content.Context;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Environment;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.util.Log;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicLong;

public class MicAudioCapture implements IMicAudioCapture {
    private static final String TAG = MicAudioCapture.class.getSimpleName();
    
    private static final long INVALID_PTR = -1L;
    private Context mContext;
    private static final String SXM_DIR = "/sirius-xm/emma-refclient/";
    private static final String mAudioCaptureFile = "audio_capture.pcm";
    private final AtomicLong mListenerPtr = new AtomicLong(INVALID_PTR);
    private FileOutputStream mOutputStream;
    private AudioRecord mRecorder = null;
    private int mSampleRate;
    private int mChannelConfig;
    private int mFormat;
    private HandlerThread mHandlerThread = null;
    private Looper mlooper = null;
    private Handler mhandler = null;
    private boolean mRecording = false;

    private native void notifyAudioCaptureEvent(long listenerPtr, int eventId);
    private native void notifyNewSampleFound(long listenerPtr, byte[] buffer, int frameCount);

    public MicAudioCapture(Context context,
                           boolean isLittleEndian,
                           boolean isInterleaved,
                           int numChannels,
                           int sampleRate,
                           int bytesPerSample,
                           boolean enableSilenceDetection,
                           byte[] deviceName) {
        Log.i(TAG, "constructor called with params: sampleRate = " + sampleRate + " numChannels = " +
                                     numChannels + " bytesPerSample = " + bytesPerSample);

        mContext = context;

        mSampleRate = sampleRate;
        mChannelConfig = numChannels == 1 ? AudioFormat.CHANNEL_IN_MONO : AudioFormat.CHANNEL_IN_STEREO;
        if (bytesPerSample == 1) {
            mFormat = AudioFormat.ENCODING_PCM_8BIT;
        } else {
            mFormat = AudioFormat.ENCODING_PCM_16BIT;
        }
    }

    @Override
    public void teardown() {
        mListenerPtr.set(INVALID_PTR);
    }

    @Override
    public void setListener(long nativePtr) {
        Log.d(TAG, "setListener called, pointer = " + nativePtr);
        mListenerPtr.set(nativePtr);
    }

    @Override
    public boolean startAudioCapture() {
        Log.i(TAG, "startAudioCapture called, pointer = " + mListenerPtr.get());


        int framePeriod = mSampleRate / 1000;
        final int bufferSize = AudioRecord.getMinBufferSize(mSampleRate, mChannelConfig, mFormat);

        mRecorder = new AudioRecord(MediaRecorder.AudioSource.MIC, mSampleRate, mChannelConfig, mFormat, bufferSize);

        int recorderState = mRecorder.getState();
        if (recorderState != AudioRecord.STATE_INITIALIZED) {
            Log.e(TAG, "audioRecorder did not initNative properly. Current state = " + recorderState);
            return false;
        } else {
            Log.d(TAG, "audioRecorder initialized. Current state = " + recorderState);
        }

        String sxmPath = mContext.getExternalFilesDir(null).getAbsolutePath() + SXM_DIR;
        File sxmDir = new File(sxmPath);
        if (!sxmDir.exists()) {
            boolean status = sxmDir.mkdirs();
            Log.d("JniMicAudioCapture", "sxmDir = " + SXM_DIR + " was created: " + status);
        }
        String filePath = sxmPath + mAudioCaptureFile;
        Log.i(TAG, "saving to filePath = " + filePath);

        File audioFile = new File(filePath);

        try {
            //will reach filenotfoundexception
            mOutputStream = new FileOutputStream(audioFile);
        } catch (FileNotFoundException e) {
            Log.e(TAG, "filePath = " + filePath + " not found");
            return false;
        }




        AudioRecord.OnRecordPositionUpdateListener updateListener = new AudioRecord.OnRecordPositionUpdateListener() {
            public void onMarkerReached(AudioRecord recorder) {
                // NOT USED
            }

            public void onPeriodicNotification(AudioRecord recorder) {
                if (recorder.getState() != AudioRecord.STATE_INITIALIZED && mRecording) {
                    // Recorder no longer initialized
                    return;
                }

                Log.v(TAG, "startAudioCapture onPeriodicNotification fired");

                byte[] buffer = new byte[bufferSize];

                int numBytesRead = recorder.read(buffer, 0, buffer.length);

                if (numBytesRead < 0) {
                    Log.e(TAG, "startAudioCapture read error: " + numBytesRead);
                    notifyAudioCaptureEvent(IMicAudioCapture.MicAudioCaptureEvent.ABORTED.get());
                    return;
                } else {
                    Log.v(TAG, "startAudioCapture read " + numBytesRead + " bytes");
                }

                if (isListenerValid()) {
                    notifyNewSampleFound(mListenerPtr.get(), buffer, numBytesRead);
                }

                try {
                    mOutputStream.write(buffer, 0, numBytesRead);
                    mOutputStream.flush();
                } catch (IOException e) {
                    Log.e(TAG, "Error writing to file: " + e.getMessage());
                }
            }
        };

        if (mHandlerThread == null) {
            mHandlerThread = new HandlerThread("MicAudioCaptureHandlerThread");
            mHandlerThread.start();
            mlooper = mHandlerThread.getLooper();
            mhandler = new Handler(mlooper);
        }

        mRecording = true;
        mRecorder.setRecordPositionUpdateListener(updateListener, mhandler);
        mRecorder.setPositionNotificationPeriod(framePeriod);
        mRecorder.startRecording();

        // Notify of start
        notifyAudioCaptureEvent(IMicAudioCapture.MicAudioCaptureEvent.STARTED.get());

        return true;
    }

    @Override
    public void stopAudioCapture() {
        Log.i(TAG, "stopAudioCapture called");

        mRecording = false;

        if (mRecorder != null) {
            mRecorder.stop();
            mRecorder.setRecordPositionUpdateListener(null);
            mRecorder.release();
            mRecorder = null;
        }
        try {
            mOutputStream.close();
        } catch (IOException e) {
            Log.e(TAG, "Failed to close" + e.getMessage());
        } catch (NullPointerException e) {
            Log.e(TAG, "OutputStream was null" + e.getMessage());
        }

        if (mHandlerThread != null) {
            mHandlerThread.quitSafely();
            mHandlerThread = null;
        }

        // Notify of stop
        notifyAudioCaptureEvent(IMicAudioCapture.MicAudioCaptureEvent.COMPLETED.get());
    }

    @Override
    public boolean isSilenceDetectionEnabled() {
        Log.d(TAG, "isSilenceDetectionEnabled called");
        return false;
    }

    private boolean isListenerValid() {
        return mListenerPtr.get() != INVALID_PTR;
    }

    private void notifyAudioCaptureEvent(final int eventId) {
        if (isListenerValid()) {
            notifyAudioCaptureEvent(mListenerPtr.get(), eventId);
        }
    }

}

