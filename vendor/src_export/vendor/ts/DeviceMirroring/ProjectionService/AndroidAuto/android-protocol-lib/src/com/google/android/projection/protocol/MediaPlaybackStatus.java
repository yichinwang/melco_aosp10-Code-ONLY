// Copyright 2014 Google Inc. All Rights Reserved.

package com.google.android.projection.protocol;

import android.util.Log;
import com.google.android.projection.common.UsedByNative;

public class MediaPlaybackStatus implements CarServiceProvider, MediaPlaybackStatusCallbacks {
  private static final boolean DBG = true;
  private static final String TAG = AndroidHeadUnitLogging.TAG_MEDIA_PLAYBACK;

  // Set by nativeInit.
  @UsedByNative private long mNativeMediaPlaybackStatus;
  private final MediaPlaybackStatusListener mListener;

  public interface MediaPlaybackStatusListener {
    public void onMediaStatus(
        int state,
        String source,
        int playback_seconds,
        boolean shuffle,
        boolean repeat,
        boolean repeat_one);

    public void onMediaMetadata(
        String song,
        String album,
        String artist,
        byte[] album_art,
        String playlist,
        int duration_seconds,
        int ratings);
  }

  public MediaPlaybackStatus(MediaPlaybackStatusListener listener) {
    mListener = listener;
  }

  @Override
  public boolean create(int id, long nativeGalReceiver) {
    return nativeInit(id, nativeGalReceiver) == 0;
  }

  @Override
  public void destroy() {
    nativeShutdown();
  }

  @Override
  public long getNativeInstance() {
    return mNativeMediaPlaybackStatus;
  }

  public int reportAction(int action) {
    return nativeReportAction(action);
  }

  @Override
  public void mediaPlaybackStatusCallback(
      int state,
      String source,
      int playback_seconds,
      boolean shuffle,
      boolean repeat,
      boolean repeat_one) {
    if (DBG) {
      Log.i(TAG, "State: " + state);
      Log.i(TAG, "Source: " + source);
      Log.i(TAG, "Playback: " + playback_seconds);
      Log.i(TAG, "Shuffle: " + shuffle);
      Log.i(TAG, "Repeat: " + repeat);
      Log.i(TAG, "Repeat One: " + repeat_one);
    }
    mListener.onMediaStatus(state, source, playback_seconds, shuffle, repeat, repeat_one);
  }

  @Override
  public void mediaPlaybackMetadataCallback(
      String song,
      String album,
      String artist,
      byte[] album_art,
      String playlist,
      int duration_seconds,
      int ratings) {
    if (DBG) {
      Log.i(TAG, "Song: " + song);
      Log.i(TAG, "Album: " + album);
      Log.i(TAG, "Artist: " + artist);
      Log.i(TAG, "Playlist: " + playlist);
      Log.i(TAG, "Duration: " + duration_seconds);
      Log.i(TAG, "Ratings: " + ratings);
    }
    mListener.onMediaMetadata(song, album, artist, album_art, playlist, duration_seconds, ratings);
  }

  private native int nativeInit(int id, long nativeGalReceiver) throws IllegalStateException;

  private native void nativeShutdown();

  private native int nativeReportAction(int action);
}
