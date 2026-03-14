package com.google.android.projection.protocol;

import java.nio.ByteBuffer;

/** Java perspective of the {@code IVideoSinkCallbacks} native interface. */
interface VideoSinkCallbacks extends NativeCallback {
  /**
   * This method is called by the native code when new data is available.
   *
   * @param sessionId The session id that should be used when acknowledging this frame.
   * @param timestamp The timestamp of this frame.
   * @param data The frame data.
   */
  void dataAvailableCallback(int sessionId, long timestamp, ByteBuffer data);

  /**
   * This method is called by the native code when new codec configuration data is available.
   *
   * @param data The new codec configuration data.
   * @return 0 on success, an error code otherwise.
   */
  int codecConfigCallback(byte[] data);

  /**
   * Called when a setup message is received by the native layer. This call signals that the other
   * side wants to set up a video stream and informs about the codec to use.
   *
   * @param mediaCodecType The codec to use.
   * @return 0 on success, an error code otherwise.
   */
  int setupCallback(int mediaCodecType);

  /**
   * Called when playback is going to start. The implementation should be fully prepared to accept
   * video frames once this method returns.
   *
   * @param sessionId The session id associated with this playback.
   */
  void playbackStartCallback(int sessionId);

  /**
   * Called when playback of this session has ended.
   *
   * @param sessionId The session that is stopping.
   */
  void playbackStopCallback(int sessionId);

  /**
   * Called when source sends video configuration. Note that configuration can be different from
   * what is originally set by sink.
   *
   * @param index The index of the video configuration selected.
   */
  void sourceVideoConfigCallback(int index);

  /**
   * Called when the source wishes to change the video focus. You must call {@code setVideoFocus()}
   * with the appropriate focus mode to deny or grant the request.
   *
   * @param focusMode The focus mode request by the other end.
   * @param reason The reason for this video focus request. One of VideoFocusReason.
   */
  void videoFocusCallback(int focusMode, int reason);

  /**
   * Called when receiving an UpdateUiConfigReply.
   *
   * @param uiConfig the UiConfig proto in byte format
   */
  void updateUiConfigReplyCallback(byte[] uiConfig);
}
