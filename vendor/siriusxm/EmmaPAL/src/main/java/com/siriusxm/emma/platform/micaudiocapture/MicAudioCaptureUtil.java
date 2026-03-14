package com.siriusxm.emma.platform.micaudiocapture;

import android.content.Context;
import android.util.Log;

public class MicAudioCaptureUtil {
    private final IMicAudioCapture mMicAudioCapture;

    public MicAudioCaptureUtil(Context context,
                               boolean isLittleEndian,
                               boolean isInterleaved,
                               int numChannels,
                               int sampleRate,
                               int bytesPerSample,
                               boolean enableSilenceDetection,
                               byte[] deviceName) {
        Log.d("MicAudioCaptureUtil", "constructor called");
        mMicAudioCapture = new MicAudioCapture(context, isLittleEndian, isInterleaved, numChannels, sampleRate,
                                                  bytesPerSample, enableSilenceDetection, deviceName);
    }

    public void teardown() {
        Log.d("MicAudioCaptureUtil", "teardown called");
        mMicAudioCapture.teardown();
    }

    public void setListener(long nativePtr) {
        Log.d("MicAudioCaptureUtil", "setListener called");
        mMicAudioCapture.setListener(nativePtr);
    }

    public boolean startAudioCapture() {
        Log.d("MicAudioCaptureUtil", "startAudioCapture called");
        return mMicAudioCapture.startAudioCapture();
    }

    public void stopAudioCapture() {
        Log.d("MicAudioCaptureUtil", "stopAudioCapture called");
        mMicAudioCapture.stopAudioCapture();
    }

    public boolean isSilenceDetectionEnabled() {
        Log.d("MicAudioCaptureUtil", "isSilenceDetectionEnabled called");
        return mMicAudioCapture.isSilenceDetectionEnabled();
    }
}

