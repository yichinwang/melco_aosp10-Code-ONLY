// Copyright 2014 Google Inc. All Rights Reserved.

package com.google.android.projection.protocol;

import android.util.Log;
import com.google.android.projection.common.UsedByNative;

public abstract class VendorExtensionBase implements CarServiceProvider {
  protected final int MESSAGE_SUCCESS = 0;

  private static final String TAG = AndroidHeadUnitLogging.TAG_VE;
  private static final boolean DBG = false;

  @UsedByNative private long mNativeVendorExtensionBase;

  private native void nativeInit(int id, long nativeGalReceiver) throws IllegalStateException;

  private native void nativeShutdown();

  private native void nativeSend(byte[] data);

  public VendorExtensionBase() {
    dbgLog(VendorExtensionBase.class.getSimpleName());
  }

  @Override
  public boolean create(int serviceId, long nativeGalReceiver) {
    dbgLog("init");
    nativeInit(serviceId, nativeGalReceiver);
    return true;
  }

  @Override
  public void destroy() {
    dbgLog("shutdown");
    nativeShutdown();
  }

  @Override
  public long getNativeInstance() {
    return mNativeVendorExtensionBase;
  }

  protected void sendData(byte[] data) {
    dbgLog("sendData");
    nativeSend(data);
  }

  @UsedByNative
  protected abstract int onMessage(byte[] data);

  @UsedByNative
  protected abstract String getServiceName();

  @UsedByNative
  protected abstract String[] getPackageWhitelist();

  private static void dbgLog(String message) {
    if (DBG) {
      Log.d(TAG, message);
    }
  }
}
