// Copyright 2014 Google Inc. All Rights Reserved.

package com.google.android.projection.protocol;

import com.google.android.projection.common.UsedByNative;
import com.google.android.projection.proto.Protos.MessageStatus;

public class MediaBrowser implements CarServiceProvider, MediaBrowserCallbacks {
  private static final boolean DBG = true;
  private static final String TAG = AndroidHeadUnitLogging.TAG_MEDIA_BROWSER;

  @UsedByNative private long mNativeMediaBrowser;
  private final MediaBrowserListener mListener;

  public class MediaSource {
    public String path;
    public String name;
    public byte[] albumArt;
  }

  public class MediaList {
    public String path;
    public String name;
    public byte[] albumArt;
    public int type;
  }

  public class MediaSong {
    public String path;
    public String name;
    public String artist;
    public String album;
  }

  public interface MediaBrowserListener {
    public void onMediaRootNode(String path, MediaSource[] sources);

    public void onMediaSourceNode(MediaSource source, int start, int total, MediaList[] lists);

    public void onMediaListNode(MediaList list, int start, int total, MediaSong[] songs);

    public void onMediaSongNode(MediaSong song, byte[] album_art, int durationSeconds);
  }

  public MediaBrowser(MediaBrowserListener listener) {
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
    return mNativeMediaBrowser;
  }

  public int getNode(String path, int start, boolean getAlbumArt) {
    return nativeGetNode(path, start, getAlbumArt);
  }

  public int input(String path, int action) {
    return nativeReportAction(path, action);
  }

  @Override
  public int rootNodeCallback(
      String path, String[] sourcePaths, String[] sourceNames, byte[][] sourceAlbumArts) {
    if (sourcePaths == null || sourceNames == null || sourcePaths.length != sourceNames.length) {
      return MessageStatus.STATUS_INVALID_INPUT.getNumber();
    }
    if (mListener != null) {
      MediaSource[] sources = new MediaSource[sourcePaths.length];
      for (int i = 0; i < sourcePaths.length; ++i) {
        sources[i] = new MediaSource();
        sources[i].path = sourcePaths[i];
        sources[i].name = sourceNames[i];
        if (sourceAlbumArts != null && i < sourceAlbumArts.length) {
          sources[i].albumArt = sourceAlbumArts[i];
        }
      }
      mListener.onMediaRootNode(path, sources);
    }
    return MessageStatus.STATUS_SUCCESS.getNumber();
  }

  @Override
  public int sourceNodeCallback(
      String path,
      String name,
      byte[] albumArt,
      int start,
      int total,
      String[] listPaths,
      String[] listNames,
      byte[][] listAlbumArts,
      int[] types) {
    if (listPaths == null
        || listNames == null
        || types == null
        || listPaths.length != listNames.length
        || listPaths.length != types.length) {
      return MessageStatus.STATUS_INVALID_INPUT.getNumber();
    }
    if (mListener != null) {
      MediaList[] lists = new MediaList[listPaths.length];
      for (int i = 0; i < listPaths.length; ++i) {
        lists[i] = new MediaList();
        lists[i].path = listPaths[i];
        lists[i].name = listNames[i];
        lists[i].type = types[i];
        if (listAlbumArts != null && i < listAlbumArts.length) {
          lists[i].albumArt = listAlbumArts[i];
        }
      }
      MediaSource source = new MediaSource();
      source.name = name;
      source.path = path;
      source.albumArt = albumArt;
      mListener.onMediaSourceNode(source, start, total, lists);
    }
    return MessageStatus.STATUS_SUCCESS.getNumber();
  }

  @Override
  public int listNodeCallback(
      String path,
      String name,
      byte[] albumArt,
      int type,
      int start,
      int total,
      String[] songPaths,
      String[] songNames,
      String[] songArtists,
      String[] songAlbums) {
    if (songPaths == null
        || songNames == null
        || songArtists == null
        || songAlbums == null
        || songPaths.length != songNames.length
        || songPaths.length != songArtists.length
        || songPaths.length != songAlbums.length) {
      return MessageStatus.STATUS_INVALID_INPUT.getNumber();
    }
    if (mListener != null) {
      MediaSong[] songs = new MediaSong[songPaths.length];
      for (int i = 0; i < songPaths.length; ++i) {
        songs[i] = new MediaSong();
        songs[i].path = songPaths[i];
        songs[i].name = songNames[i];
        songs[i].album = songAlbums[i];
        songs[i].artist = songArtists[i];
      }
      MediaList list = new MediaList();
      list.path = path;
      list.name = name;
      list.albumArt = albumArt;
      list.type = type;
      mListener.onMediaListNode(list, start, total, songs);
    }
    return MessageStatus.STATUS_SUCCESS.getNumber();
  }

  @Override
  public int songNodeCallback(
      String path, String name, String album, String artist, byte[] albumArt, int durationSeconds) {
    if (mListener != null) {
      MediaSong song = new MediaSong();
      song.path = path;
      song.name = name;
      song.album = album;
      song.artist = artist;
      mListener.onMediaSongNode(song, albumArt, durationSeconds);
    }
    return MessageStatus.STATUS_SUCCESS.getNumber();
  }

  private native int nativeInit(int id, long nativeGalReceiver) throws IllegalStateException;

  private native void nativeShutdown();

  private native int nativeGetNode(String path, int start, boolean getAlbumArt);

  private native int nativeReportAction(String path, int action);
}
