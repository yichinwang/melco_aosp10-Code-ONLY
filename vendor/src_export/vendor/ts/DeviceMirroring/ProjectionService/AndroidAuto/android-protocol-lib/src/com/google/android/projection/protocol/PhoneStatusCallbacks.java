package com.google.android.projection.protocol;

/** Java perspective of the {@code IPhoneStatusCallbacks} native interface. */
interface PhoneStatusCallbacks extends NativeCallback {
  int phoneStatusCallback(byte[] status);
}
