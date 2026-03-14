package com.google.android.projection.protocol;

/** Java perspective of the {@code IAudioSourceCallbacks} native interface. */
/* package private */ interface AudioSourceCallbacks extends NativeCallback {
  /**
   * Called when an ack comes through. The ack mechanism is used for flow control and the sender
   * must maintain a counter of outstanding unacknowledged frames. If the number of unacknowledged
   * frames exceeds the maximum value set for the connection, no more frames should be sent.
   *
   * @param sessionId The id of the session to which that the frame being acknowledged belongs. You
   *     must only decrement the number of outstanding frames if the session id here is the same as
   *     the current session id.
   * @param ack The number of frames being acknowledged. The number of outstanding frames should be
   *     decremented by this value. This allows for more than one frame to be acknowledged at a
   *     time.
   */
  void ackCallback(int sessionId, int ack);
  /**
   * Called when a microphone request comes through.
   *
   * @param open True if the mic should be opened, false if it should be closed.
   * @param ancEnabled True if active noise cancellation should be enabled, false otherwise.
   * @param ecEnabled True if echo cancellation should be enabled, false otherwise.
   * @param maxUnacked The maximum number of frames that should be kept outstanding. return
   *     STATUS_SUCCESS or a positive number on success, which is used as a session id, a negative
   *     error code otherwise.
   */
  int microphoneRequestCallback(
      boolean open, boolean ancEnabled, boolean ecEnabled, int maxUnacked);
}
