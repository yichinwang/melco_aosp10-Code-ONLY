package com.google.android.projection.protocol;

/** Java perspective of the {@code IWifiProjectionCallbacks} native interface. */
interface WifiProjectionCallbacks extends NativeCallback {
  // Return car wifi credentials
  CarWifi.CarWifiCredentials onWifiCredentialsRequest();
}
