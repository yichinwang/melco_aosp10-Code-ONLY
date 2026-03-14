// Copyright 2014 Google Inc. All Rights Reserved.

package com.google.android.projection.transport;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.usb.UsbAccessory;
import android.hardware.usb.UsbManager;
import android.os.Parcelable;
import android.util.ArrayMap;
import androidx.annotation.Nullable;
import com.google.android.projection.logging.Log;
import com.google.android.projection.protocol.AndroidHeadUnitLogging;
import com.google.android.projection.transport.TransportFactory.Callback;
import com.google.android.projection.transport.TransportFactory.FactoryHandle;
import com.google.android.projection.transport.TransportFactory.TransportFactoryDelegate;
import com.google.android.projection.transport.usb.UsbAccessoryTransport;
import java.io.IOException;
import java.util.Map;

/** USB accessory implementation of TransportFactory */
final class UsbAccessoryDelegate implements TransportFactoryDelegate {
  private static final String TAG = AndroidHeadUnitLogging.TAG_USB_ACC_CONNECTION;

  private final Context mAppContext;
  private final BroadcastReceiver mAccessoryDetachedReceiver =
      new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
          if (!UsbManager.ACTION_USB_ACCESSORY_DETACHED.equals(intent.getAction())) {
            return;
          }
          UsbAccessory accessory = intent.getParcelableExtra(UsbManager.EXTRA_ACCESSORY);
          if (accessory == null) {
            return;
          }

          Callback callback = mCallbacks.remove(accessory);
          if (callback != null) {
            Log.i(TAG, "Disconnected, finishing");
            callback.onDisconnected(mFactoryId);
          }
        }
      };

  private boolean mIsReceiverRegistered;
  private final Map<UsbAccessory, Callback> mCallbacks = new ArrayMap<>();
  private int mFactoryId = -1;

  UsbAccessoryDelegate(Context context, int factoryId) {
    mAppContext = context.getApplicationContext();
    mAppContext.registerReceiver(
        mAccessoryDetachedReceiver, new IntentFilter(UsbManager.ACTION_USB_ACCESSORY_DETACHED));
    mIsReceiverRegistered = true;
    mFactoryId = factoryId;
  }

  @Override
  public void shutdown(Parcelable device) {
  Log.d(TAG, "USB accessory shutdown device:" + device);
    if (mIsReceiverRegistered) {
      mAppContext.unregisterReceiver(mAccessoryDetachedReceiver);
      mIsReceiverRegistered = false;
    }
  }

  @Override
  @Nullable
  public FactoryHandle tryOpen(Parcelable device, Callback callback) throws IOException {
    if (!(device instanceof UsbAccessory)) {
      return null;
    }

    UsbManager manager = (UsbManager) mAppContext.getSystemService(Context.USB_SERVICE);
    if (manager == null) {
      throw new IOException("Unable to get USB manager");
    }
    UsbAccessory accessory = (UsbAccessory) device;
    UsbAccessoryTransport transport = new UsbAccessoryTransport(manager, accessory);
    Log.d(TAG, "Started USB accessory connection");
    mCallbacks.put(accessory, callback);
    callback.onConnected(mFactoryId, transport);
    return TransportFactory.DO_NOTHING_HANDLE;
  }
}
