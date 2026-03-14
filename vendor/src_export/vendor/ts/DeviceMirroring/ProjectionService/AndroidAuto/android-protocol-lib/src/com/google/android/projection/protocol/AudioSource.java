// Copyright 2014 Google Inc. All Rights Reserved.

package com.google.android.projection.protocol;

import com.google.android.projection.common.UsedByNative;
import com.google.android.projection.proto.Protos.MediaCodecType;

public class AudioSource implements CarServiceProvider, AudioSourceCallbacks {

  public interface AudioSourceListener {
    void ackCallback(int sessionId, int ack);

    int microphoneRequestCallback(
        boolean open, boolean ancEnabled, boolean ecEnabled, int maxUnacked);
  }

  @UsedByNative private long mNativeAudioSource;
  private final AudioSourceListener mAudioSourceListener;
  private final MediaCodecType mMediaCodecType;

  private volatile boolean mShuttingDown = false;

  public AudioSource(MediaCodecType mediaCodecType, AudioSourceListener audioSourceListener) {
    mMediaCodecType = mediaCodecType;
    mAudioSourceListener = audioSourceListener;
  }

  @Override
  public long getNativeInstance() {
    return mNativeAudioSource;
  }

  @Override
  public void destroy() {
    mShuttingDown = true;
    nativeShutdown();
  }

  @Override
  public boolean create(int serviceId, long nativeGalReceiver) {
    return nativeInit(serviceId, nativeGalReceiver, mMediaCodecType.getNumber()) == 0;
  }

  public void send(long timestamp, byte[] data) {
    if (mShuttingDown) {
      return;
    }
    nativeSend(timestamp, data);
  }

  @Override
  public void ackCallback(int sessionId, int ack) {
    mAudioSourceListener.ackCallback(sessionId, ack);
  }

  @Override
  public int microphoneRequestCallback(
      boolean open, boolean ancEnabled, boolean ecEnabled, int maxUnacked) {
    return mAudioSourceListener.microphoneRequestCallback(open, ancEnabled, ecEnabled, maxUnacked);
  }

  public void setConfig(int samplingRate, int numberOfBits, int numberOfChannels) {
    nativeSetConfig(samplingRate, numberOfBits, numberOfChannels);
  }

  private native int nativeInit(int id, long nativeGalReceiver, int mediaType)
      throws IllegalStateException;

  private native void nativeShutdown();

  private native void nativeSend(long timestamp, byte[] data);

  private native void nativeSetConfig(int samplingRate, int numberOfBits, int numberOfChannels);
}
