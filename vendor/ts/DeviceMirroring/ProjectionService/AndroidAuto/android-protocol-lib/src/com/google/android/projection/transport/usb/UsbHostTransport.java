// Copyright 2014 Google Inc. All Rights Reserved.

package com.google.android.projection.transport.usb;

import android.hardware.usb.UsbConstants;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbEndpoint;
import android.hardware.usb.UsbInterface;
import android.hardware.usb.UsbManager;
import android.util.Log;
import com.google.android.projection.common.UsbInputReader;
import com.google.android.projection.common.UsbInputReader.RawUsbInputReader;
import com.google.android.projection.protocol.AndroidHeadUnitLogging;
import com.google.android.projection.protocol.Transport;
import java.io.IOException;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;

/** USB host implementation of GalReceiver.Transport. */
public class UsbHostTransport extends Transport {
  private static final String TAG = AndroidHeadUnitLogging.TAG_USB_HOST_CONNECTION;
  private static final int TIMEOUT_MILLIS = 36000000;
  private static final int SCRATCH_SIZE = 1024 * 16;

  private UsbDeviceConnection mAccessoryConnection;
  private final UsbInterface mAccessoryInterface;
  private final UsbEndpoint mBulkInEndpoint;
  private final UsbEndpoint mBulkOutEndpoint;
  private final UsbInputReader mUsbInputReader;
  private boolean mIsOpened;

  public UsbHostTransport(UsbManager manager, UsbDevice device) throws IOException {
    mAccessoryConnection = manager.openDevice(device);
    if (mAccessoryConnection == null) {
      throw new IOException("connection failed to open");
    }
    mAccessoryInterface = device.getInterface(0);
    if (mAccessoryInterface == null) {
      throw new IOException("interface not available");
    }
    if (!mAccessoryConnection.claimInterface(mAccessoryInterface, true)) {
      throw new IOException("interface could not be claimed");
    }
    UsbEndpoint in = null;
    UsbEndpoint out = null;
    for (int i = 0; i < mAccessoryInterface.getEndpointCount(); ++i) {
      UsbEndpoint ep = mAccessoryInterface.getEndpoint(i);
      if (ep.getType() == UsbConstants.USB_ENDPOINT_XFER_BULK) {
        if (ep.getDirection() == UsbConstants.USB_DIR_IN) {
          Log.d(TAG, String.format("Found bulk IN endpoint at %d", i));
          in = ep;
        } else if (ep.getDirection() == UsbConstants.USB_DIR_OUT) {
          Log.d(TAG, String.format("Found bulk OUT endpoint at %d", i));
          out = ep;
        }
      }
    }
    if (in == null) {
      throw new IOException("Could not find USB bulk in endpoint");
    }
    if (out == null) {
      throw new IOException("Could not find USB bulk out endpoint");
    }
    mBulkInEndpoint = in;
    mBulkOutEndpoint = out;

    RawUsbInputReader rawUsbInputReader =
        new RawUsbInputReader() {
          @Override
          public int read(byte[] buffer, int byteOffset, int byteCount) throws IOException {
            if (!mIsOpened) {
              throw new IOException("USB device is closed");
            }
            int bytes = 0;
            try {
              bytes =
                  mAccessoryConnection.bulkTransfer(
                      mBulkInEndpoint, buffer, byteOffset, byteCount, TIMEOUT_MILLIS);
            } catch (NullPointerException e) {
              throw new IOException(e);
            }
            return bytes;
          }
        };
    mUsbInputReader = new UsbInputReader(rawUsbInputReader, SCRATCH_SIZE);

    LogUtil.info(TAG, "Endpoint Address:" + mBulkOutEndpoint.getAddress()
        + " EndpointNumber:" + mBulkOutEndpoint.getEndpointNumber());
    mIsOpened = true;
  }

  @Override
  public void stopTransport(StopReason reason) {
    if (mAccessoryConnection == null) {
      LogUtil.info(TAG, "mAccessoryConnection is null");
      return;
    }
    mAccessoryConnection.releaseInterface(mAccessoryInterface);
    /*
    if (reason != StopReason.MD_BYEBYE) {
      try {
        mAccessoryConnection
            .getClass()
            .getDeclaredMethod("resetDevice")
            .invoke(mAccessoryConnection);
      } catch (Exception e) {
        Log.w(TAG, "Unable to reset USB - restarting projection will not work", e);
      }
    }
    */
    mAccessoryConnection.close();
    mIsOpened = false;
    mAccessoryConnection = null;
  }

  @Override
  public int read(byte[] buffer, int offset, int count) throws IOException {
    if (!mIsOpened) {
      throw new IOException("Connection was closed.");
    }
    return mUsbInputReader.read(buffer, offset, count);
  }

  @Override
  public void write(byte[] b, int off, int len) throws IOException {
    if (!mIsOpened) {
      throw new IOException("Connection was closed.");
    }
    // LogUtil.info(TAG, "write Endpoint Address:" + mBulkOutEndpoint.getAddress()
    //     + " EndpointNumber:" + mBulkOutEndpoint.getEndpointNumber());
    // LogUtil.info(TAG, "write start len: " + len);
    int result = mAccessoryConnection.bulkTransfer(mBulkOutEndpoint, b, off, len, TIMEOUT_MILLIS);
    // LogUtil.info(TAG, "write end len:" + len + " write result:" + result);
    if (result < 0) {
      throw new IOException("Bulk transfer failed.");
    }
  }
}
