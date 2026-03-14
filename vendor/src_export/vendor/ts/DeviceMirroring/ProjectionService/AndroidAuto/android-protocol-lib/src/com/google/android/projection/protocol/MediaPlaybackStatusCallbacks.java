package com.google.android.projection.protocol;

/** Java perspective of the {@code IMediaPlaybackStatusCallbacks} native interface. */
/* package private */ interface MediaPlaybackStatusCallbacks extends NativeCallback {
  void mediaPlaybackStatusCallback(
      int state,
      String source,
      int playbackSeconds,
      boolean shuffle,
      boolean repeat,
      boolean repeatOne);

  void mediaPlaybackMetadataCallback(
      String song,
      String album,
      String artist,
      byte[] albumArt,
      String playlist,
      int durationSeconds,
      int ratings);
}
