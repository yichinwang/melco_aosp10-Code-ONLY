// Copyright 2014 Google Inc. All Rights Reserved.

package com.google.android.projection.transport.usb;

import android.hardware.usb.UsbAccessory;
import android.hardware.usb.UsbManager;
import android.os.ParcelFileDescriptor;
import android.util.Log;
import com.google.android.projection.common.UsbInputReader;
import com.google.android.projection.common.UsbInputReader.RawUsbInputReader;
import com.google.android.projection.protocol.AndroidHeadUnitLogging;
import com.google.android.projection.protocol.Transport;
import java.io.FileDescriptor;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/** USB accessory implementation of GalReceiver.Transport. */
public class UsbAccessoryTransport extends Transport {
  private static final String TAG = AndroidHeadUnitLogging.TAG_USB_ACC_CONNECTION;
  private static final int USB_ACCESSORY_BUFFER_SIZE = 16 * 1024;
  private final ParcelFileDescriptor mParcelAccessoryFd;
  private final OutputStream mOutputStream;
  private final InputStream mInputStream;
  private final UsbInputReader mUsbInputReader;
  private boolean mIsOpened;

  public UsbAccessoryTransport(UsbManager manager, UsbAccessory accessory) throws IOException {
    mParcelAccessoryFd = manager.openAccessory(accessory);
    if (mParcelAccessoryFd == null) {
      throw new IOException("Unable to open USB accessory");
    }
    FileDescriptor accessoryFd = mParcelAccessoryFd.getFileDescriptor();
    mOutputStream = new FileOutputStream(accessoryFd);
    mInputStream = new FileInputStream(accessoryFd);

    RawUsbInputReader rawUsbInputReader =
        new RawUsbInputReader() {
          @Override
          public int read(byte[] buffer, int byteOffset, int byteCount) throws IOException {
            return mInputStream.read(buffer, byteOffset, byteCount);
          }
        };
    mUsbInputReader = new UsbInputReader(rawUsbInputReader, USB_ACCESSORY_BUFFER_SIZE);

    mIsOpened = true;
  }

  @Override
  public void stopTransport(StopReason reason) {
    try {
      mInputStream.close();
      mOutputStream.close();
      mParcelAccessoryFd.close();
    } catch (IOException e) {
      Log.d(TAG, "Can't close USB accessory: " + e);
    }
    mIsOpened = false;
  }

  @Override
  public int read(byte[] b, int off, int len) throws IOException {
    if (!mIsOpened) {
      throw new IOException("Connection was closed.");
    }
    return mUsbInputReader.read(b, off, len);
  }

  @Override
  public void write(byte[] b, int off, int len) throws IOException {
    if (!mIsOpened) {
      throw new IOException("Connection was closed.");
    }
    mOutputStream.write(b, off, len);
  }
}
