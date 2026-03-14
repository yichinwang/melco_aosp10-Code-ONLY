package com.google.android.projection.protocol;

/** Java perspective of the {@code IAudioSinkCallbacks} native interface. */
/* package private */ interface AudioSinkCallbacks extends NativeCallback {
  /** Gets invoked when new data is available from the phone. */
  void dataAvailableCallback(int sessionId, long timestamp, byte[] data);

  /** Gets invoked when there is new codec configuration data. */
  int codecConfigCallback(byte[] data);

  /**
   * Called when a setup message is received.
   *
   * @param mediaCodecType Can be one of MEDIA_CODEC_AUDIO_PCM, MEDIA_CODEC_AUDIO_AAC_LC.
   * @return STATUS_SUCCESS on success, an error code otherwise.
   */
  int setupCallback(int mediaCodecType);

  /**
   * Called when playback is going to start. The implementation should be fully prepared to accept
   * video frames once this method returns.
   */
  void playbackStartCallback(int sessionId);

  /** Called when playback of this session has ended. */
  void playbackStopCallback(int sessionId);
}
