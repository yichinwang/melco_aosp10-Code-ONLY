package com.google.android.projection.protocol;

/** Java perspective of the {@code IMediaBrowserCallbacks} native interface. */
/* package private */ interface MediaBrowserCallbacks extends NativeCallback {
  int rootNodeCallback(
      String path, String[] sourcePaths, String[] sourceNames, byte[][] sourceAlbumArts);

  int sourceNodeCallback(
      String path,
      String name,
      byte[] albumArt,
      int start,
      int total,
      String[] listPaths,
      String[] listNames,
      byte[][] listAlbumArts,
      int[] types);

  int listNodeCallback(
      String path,
      String name,
      byte[] albumArt,
      int type,
      int start,
      int total,
      String[] songPaths,
      String[] songNames,
      String[] songArtists,
      String[] songAlbums);

  int songNodeCallback(
      String path, String name, String album, String artist, byte[] albumArt, int durationSeconds);
}
