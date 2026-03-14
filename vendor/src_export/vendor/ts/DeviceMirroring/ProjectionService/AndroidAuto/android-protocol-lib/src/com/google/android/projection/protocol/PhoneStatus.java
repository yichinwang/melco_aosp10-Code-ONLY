// Copyright 2014 Google Inc. All Rights Reserved.

package com.google.android.projection.protocol;

import android.util.Log;
import com.google.android.projection.common.UsedByNative;
import com.google.android.projection.proto.Protos;
import com.google.android.projection.proto.Protos.MessageStatus;
import com.google.android.projection.proto.Protos.PhoneStatus.Call;
import com.google.protobuf.InvalidProtocolBufferException;

public class PhoneStatus implements CarServiceProvider, PhoneStatusCallbacks {
  private static final boolean DBG = true;
  private static final String TAG = AndroidHeadUnitLogging.TAG_PHONE_STATUS;

  // Set by nativeInit.
  @UsedByNative private long mNativePhoneStatus;
  private final PhoneStatusListener mListener;

  public interface PhoneStatusListener {
    public void onPhoneStatus(Call[] calls, int signalStrength);
  }

  public PhoneStatus(PhoneStatusListener listener) {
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
    return mNativePhoneStatus;
  }

  public int input(String callerNumber, String callerId, int action) {
    return nativeReportAction(callerNumber, callerId, action);
  }

  @Override
  public int phoneStatusCallback(byte[] phoneStatus) {
    Protos.PhoneStatus phoneStatusPb = null;
    try {
      phoneStatusPb = Protos.PhoneStatus.parseFrom(phoneStatus);
    } catch (InvalidProtocolBufferException e) {
      Log.w(TAG, "Error parsing protocol buffer in callback", e);
      return MessageStatus.STATUS_INVALID_INPUT.getNumber();
    }
    mListener.onPhoneStatus(
        phoneStatusPb.getCallsList().toArray(new Call[0]), phoneStatusPb.getSignalStrength());
    return MessageStatus.STATUS_SUCCESS.getNumber();
  }

  private native int nativeInit(int id, long nativeGalReceiver) throws IllegalStateException;

  private native int nativeReportAction(String callerNumber, String callerId, int action);

  private native void nativeShutdown();
}
