package com.google.android.projection.protocol;

/** Java perspective of the {@code IBluetoothCallbacks} native interface. */
/* package private */ interface BluetoothCallbacks extends NativeCallback {
  void onPairingRequest(String phoneAddress, int pairingMethod);

  void onAuthenticationResult(int status);
}
