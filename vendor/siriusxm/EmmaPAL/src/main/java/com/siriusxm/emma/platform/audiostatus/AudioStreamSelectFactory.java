package com.siriusxm.emma.platform.audiostatus;

import android.util.Log;

import static com.siriusxm.emma.platform.audiostatus.IAudioStreamSelectCoordinator.AudioStreamId.SXM_UNKNOWN_STREAM;

public enum AudioStreamSelectFactory implements AudioStreamSelectPermissionCallback {
    INSTANCE;

    private static final String TAG = AudioStreamSelectFactory.class.getSimpleName();

    private native void nativeInit();

    private native void nativeTeardown();

    private native void nativeUpdate(long ptr);

    private IAudioStreamSelectCoordinator audioStreamSelectCoordinator = AudioStreamSelectCoordinator.INSTANCE;

    private static long INVALID_PTR = -1L;
    private long listenerPtr = -1L;
    private IAudioStreamSelectCoordinator.AudioStreamId lastRequestedFocus = SXM_UNKNOWN_STREAM;

    public void init() {
        nativeInit();
    }

    public void shutdown() {
        teardown();
    }

    @Override
    public void streamPermissionGranted(IAudioStreamSelectCoordinator audioStreamSelectCoordinator) {
        if (isValidNative()) {
            nativeUpdate(listenerPtr);
        }
    }

    private boolean isValidNative() {
        return listenerPtr != INVALID_PTR;
    }

    public void teardown() {
        listenerPtr = INVALID_PTR;
        nativeTeardown();
    }

    // Region JNI Methods
    public void updateSelectedAudioStream(int audioStreamId) {
        audioStreamSelectCoordinator.updateSelectedAudioStream(audioStreamId);
    }

    public void setListener(long ptr) {
        listenerPtr = ptr;
    }

    public void onAudioStreamSelectGranted(IAudioStreamSelectCoordinator.AudioStreamId audioStreamId) {
        this.lastRequestedFocus = audioStreamId;
        if(isValidNative()) {
            Log.d(TAG, "onAudioStreamSelectGranted: " + audioStreamId.name() + " - calling to native");
            nativeUpdate(listenerPtr);
        }
    }

    public int getLastAudioStreamSelectGranted() {
        return lastRequestedFocus.ordinal();
    }
}
