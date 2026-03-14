// Copyright 2014 Google Inc. All Rights Reserved.

package com.google.android.projection.protocol;

import java.nio.ByteBuffer;

/** A simple container type to tie a session id and frame data together. */
public class VideoFrame {
  public ByteBuffer data;
  public int sessionId;
  public long timestamp;

  public VideoFrame(int sessionId, long timestamp, ByteBuffer data) {
    this.data = data;
    this.sessionId = sessionId;
    this.timestamp = timestamp;
  }
}
