// Copyright 2014 Google Inc. All Rights Reserved.

package com.google.android.projection.transport;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.os.Parcelable;
import android.util.ArrayMap;
import androidx.annotation.Nullable;
import com.google.android.projection.logging.Log;
import com.google.android.projection.protocol.AndroidHeadUnitLogging;
import com.google.android.projection.transport.TransportFactory.FactoryHandle;
import com.google.android.projection.transport.TransportFactory.TransportFactoryDelegate;
import com.google.android.projection.transport.usb.UsbHostTransport;
import java.io.IOException;
import java.util.Map;

/** Manages a USB connection and various things associated with it. */
public final class UsbHostDelegate implements TransportFactoryDelegate {
  private static final String TAG = AndroidHeadUnitLogging.TAG_USB_HOST_CONNECTION;

  private final Map<UsbDevice, TransportFactory.Callback> mCallbacks = new ArrayMap<>();

  private final Context mAppContext;
  private final BroadcastReceiver mReceiver =
      new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
          if (!UsbManager.ACTION_USB_DEVICE_DETACHED.equals(intent.getAction())) {
            return;
          }
          UsbDevice device = (UsbDevice) intent.getParcelableExtra(UsbManager.EXTRA_DEVICE);
          if (device == null) {
            return;
          }

          TransportFactory.Callback callback = mCallbacks.remove(device);
          if (callback != null) {
            Log.i(TAG, "Disconnected, finishing");
            callback.onDisconnected(mFactoryId);
          }
        }
      };

  private boolean mIsReceiverRegistered;
  private int mFactoryId = -1;

  /** Construct & connect. */
  public UsbHostDelegate(Context context, int factoryId) {
    mAppContext = context.getApplicationContext();
    mAppContext.registerReceiver(
        mReceiver, new IntentFilter(UsbManager.ACTION_USB_DEVICE_DETACHED));
    mIsReceiverRegistered = true;
    mFactoryId = factoryId;
  }

  @Override
  public void shutdown(Parcelable device) {
    Log.d(TAG, "USB host shutdown device:" + device);
    if (mIsReceiverRegistered) {
      mAppContext.unregisterReceiver(mReceiver);
      mIsReceiverRegistered = false;
    }
  }

  @Override
  @Nullable
  public FactoryHandle tryOpen(Parcelable device, TransportFactory.Callback callback)
      throws IOException {
    if (!(device instanceof UsbDevice)) {
      return null;
    }

    UsbManager manager = (UsbManager) mAppContext.getSystemService(Context.USB_SERVICE);
    if (manager == null) {
      throw new IOException("Unable to get USB manager");
    }
    UsbDevice usbDevice = (UsbDevice) device;
    UsbHostTransport transport = new UsbHostTransport(manager, usbDevice);
    Log.d(TAG, "Started USB host connection");
    mCallbacks.put(usbDevice, callback);
    callback.onConnected(mFactoryId, transport);
    return TransportFactory.DO_NOTHING_HANDLE;
  }
}
