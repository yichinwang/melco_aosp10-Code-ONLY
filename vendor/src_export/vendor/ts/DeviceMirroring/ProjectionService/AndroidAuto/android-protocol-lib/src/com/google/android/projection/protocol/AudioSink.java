// Copyright 2014 Google Inc. All Rights Reserved.

package com.google.android.projection.protocol;

import com.google.android.projection.common.UsedByNative;
import com.google.android.projection.proto.Protos.AudioStreamType;
import com.google.android.projection.proto.Protos.MediaCodecType;

public class AudioSink implements CarServiceProvider, AudioSinkCallbacks {

  public interface AudioListener {
    /** Audio source from phone side has sent setup message. */
    void onSetUp(int mediaCodecType);

    void onStart(int sessionId);

    void onStop(int sessionId);

    void onShutdown();

    void onAudioData(int sessionId, long timestamp, byte[] data);

    void onCodecConfig(byte[] data);
  }

  private static final int MAX_UNACKED_FRAMES = 50;

  @UsedByNative private long mNativeAudioSink;
  private final AudioListener mAudioListener;

  public AudioSink(AudioListener listener) {
    mAudioListener = listener;
  }

  @Override
  public boolean create(int serviceId, long nativeGalReceiver) {
    boolean result = nativeInit(serviceId, nativeGalReceiver) == 0;
    nativeSetMaxUnackedFrames(MAX_UNACKED_FRAMES);
    return result;
  }

  @Override
  public long getNativeInstance() {
    return mNativeAudioSink;
  }

  @Override
  public void destroy() {
    mAudioListener.onShutdown();
    nativeShutdown();
  }

  public void ackFrames(int sessionId, int numFrames) {
    nativeAckFrames(sessionId, numFrames);
  }

  public void ackFrames(int sessionId, long[] receiveTimestampNs) {
    nativeAckFramesNew(sessionId, receiveTimestampNs);
  }

  public void sendUnderflowNotification(int sessionId) {
    nativeSendUnderflowNotification(sessionId);
  }

  /** Must be called after init and before start. */
  public void addSupportedConfiguration(int samplingRate, int numberOfBits, int numberOfChannels) {
    nativeAddSupportedConfiguration(samplingRate, numberOfBits, numberOfChannels);
  }

  public void setCodecType(MediaCodecType codecType) {
    nativeSetCodecType(codecType.getNumber());
  }

  public void setAudioType(AudioStreamType audioType) {
    nativeSetAudioType(audioType.getNumber());
  }

  // The methods below get called from native code. Please make sure no exceptions are thrown
  // from these methods, bad things will happen.

  /**
   * This method is called by the native code when new data is available.
   *
   * @param sessionId The session id that should be used when acknowledging this frame.
   * @param timestamp The timestamp of this frame.
   * @param data The frame data.
   */
  @Override
  public void dataAvailableCallback(int sessionId, long timestamp, byte[] data) {
    mAudioListener.onAudioData(sessionId, timestamp, data);
  }

  /**
   * This method is called by the native code when new codec configuration data is available.
   *
   * @param data The new codec configuration data.
   * @return 0 on success, an error code otherwise.
   */
  @Override
  public int codecConfigCallback(byte[] data) {
    mAudioListener.onCodecConfig(data);
    return 0;
  }

  /**
   * Called when a setup message is received by the native layer. This callback informs the java
   * layer about the codec to use.
   *
   * @param mediaCodecType The codec to use.
   * @return 0 on success, an error code otherwise.
   */
  @Override
  public int setupCallback(int mediaCodecType) {
    mAudioListener.onSetUp(mediaCodecType);
    return 0;
  }

  @Override
  public void playbackStartCallback(int sessionId) {
    mAudioListener.onStart(sessionId);
  }

  @Override
  public void playbackStopCallback(int sessionId) {
    mAudioListener.onStop(sessionId);
  }

  private native int nativeInit(int id, long nativeGalReceiver) throws IllegalStateException;

  private native void nativeShutdown();

  private native void nativeSetMaxUnackedFrames(int maxUnackedFrames);

  private native void nativeAckFrames(int sessionId, int numFrames);

  private native void nativeAckFramesNew(int sessionId, long[] receiveTimestampNs);

  private native void nativeSendUnderflowNotification(int sessionId);

  private native void nativeAddSupportedConfiguration(
      int samplingRate, int numberOfBits, int numberOfChannels);

  private native void nativeSetCodecType(int codecType);

  private native void nativeSetAudioType(int audioType);
}
