// Copyright 2014 Google Inc. All Rights Reserved.

package com.google.android.projection.transport;

import android.util.Log;
import com.google.android.projection.protocol.AndroidHeadUnitLogging;
import com.google.android.projection.protocol.Transport;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/** Generic stream-based transport. */
public class StreamTransport extends Transport {
  private static final String TAG = AndroidHeadUnitLogging.TAG_TRANSPORT;
  private final InputStream mInputStream;
  private final OutputStream mOutputStream;

  public StreamTransport(InputStream input, OutputStream output) {
    mInputStream = input;
    mOutputStream = output;
  }

  @Override
  public void stopTransport(StopReason reason) {
    try {
      mInputStream.close();
      mOutputStream.close();
    } catch (IOException e) {
      Log.w(TAG, "Failed to close streams: " + e);
    }
  }

  @Override
  public int read(byte[] b, int off, int len) throws IOException {
    return mInputStream.read(b, off, len);
  }

  @Override
  public void write(byte[] b, int off, int len) throws IOException {
    mOutputStream.write(b, off, len);
  }
}
