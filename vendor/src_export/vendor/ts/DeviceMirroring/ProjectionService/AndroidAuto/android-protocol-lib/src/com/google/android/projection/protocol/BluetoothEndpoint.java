// Copyright 2014 Google Inc. All Rights Reserved.

package com.google.android.projection.protocol;

import com.google.android.projection.common.UsedByNative;

public class BluetoothEndpoint implements CarServiceProvider, BluetoothCallbacks {
  public interface BluetoothEventListener {
    void onPairingRequest(String phoneAddress, int pairingMethod);

    void onAuthenticationResult(int status);
  }

  private final BluetoothEventListener mListener;
  private final String mCarBluetoothAddress;
  private final int[] mSupportedBluetoothPairingMethods;
  @UsedByNative private long mNativeBluetoothEndpoint;

  public BluetoothEndpoint(
      BluetoothEventListener listener,
      String carBluetoothAddress,
      int[] supportedBluetoothPairingMethods) {
    mListener = listener;
    mCarBluetoothAddress = carBluetoothAddress;
    mSupportedBluetoothPairingMethods = supportedBluetoothPairingMethods;
  }

  @Override
  public boolean create(int serviceId, long nativeGalReceiver) {
    if (nativeInit(serviceId, nativeGalReceiver) == 0) {
      nativeSetDeviceInfo(mCarBluetoothAddress, mSupportedBluetoothPairingMethods);
      return true;
    }
    return false;
  }

  @Override
  public void destroy() {
    nativeShutdown();
  }

  @Override
  public long getNativeInstance() {
    return mNativeBluetoothEndpoint;
  }

  @Override
  public void onPairingRequest(String phoneAddress, int pairingMethod) {
    mListener.onPairingRequest(phoneAddress, pairingMethod);
  }

  @Override
  public void onAuthenticationResult(int status) {
    mListener.onAuthenticationResult(status);
  }

  public void requestDelayedPairing() {
    nativeRequestDelayedPairing();
  }

  public void onReadyForPairing(boolean alreadyPaired) {
    nativeOnReadyForPairing(alreadyPaired);
  }

  public void sendAuthData(String authData, int pairingMethod) {
    nativeSendAuthData(authData, pairingMethod);
  }

  /**
   * Request delayed pairing.
   */
  public void onRequestDelayedPairing() {
      nativeRequestDelayedPairing();
  }

  private native int nativeInit(int id, long nativeGalReceiver) throws IllegalStateException;

  private native void nativeShutdown();

  private native void nativeSetDeviceInfo(String address, int[] supportedPairingMethods);

  private native void nativeRequestDelayedPairing();

  private native void nativeOnReadyForPairing(boolean alreadyPaired);

  private native void nativeSendAuthData(String authData, int pairingMethod);
}
