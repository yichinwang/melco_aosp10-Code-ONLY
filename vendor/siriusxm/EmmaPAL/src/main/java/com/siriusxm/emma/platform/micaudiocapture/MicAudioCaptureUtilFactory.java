package com.siriusxm.emma.platform.micaudiocapture;

import android.content.Context;
import android.util.Log;

public enum MicAudioCaptureUtilFactory {
    INSTANCE;

    private native void initNative();
    private native void teardownNative();

    public void init() {
        Log.d("MicAudioCapture", "factory init called");
        initNative();
    }

    public void teardown() {
        context = null;
        teardownNative();
    }

    private Context context;
    public void setContext(Context context) {
        this.context = context;
    }

    public MicAudioCaptureUtil create(boolean isLittleEndian,
                                      boolean isInterleaved,
                                      int numChannels,
                                      int sampleRate,
                                      int bytesPerSample,
                                      boolean enableSilenceDetection,
                                      byte[] deviceName) {
        Log.d("MicAudioCaptureUtilFtry", "create called");
        return new MicAudioCaptureUtil(context, isLittleEndian, isInterleaved, numChannels, sampleRate,
                                       bytesPerSample, enableSilenceDetection, deviceName);
    }
}

