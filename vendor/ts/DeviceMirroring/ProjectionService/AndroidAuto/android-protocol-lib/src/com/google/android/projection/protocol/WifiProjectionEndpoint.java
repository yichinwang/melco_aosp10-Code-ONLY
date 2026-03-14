package com.google.android.projection.protocol;

import com.google.android.projection.common.UsedByNative;
import com.google.android.projection.protocol.CarWifi.CarWifiCredentials;

/** Endpoint for car wifi projection. */
public class WifiProjectionEndpoint implements CarServiceProvider, WifiProjectionCallbacks {

  @UsedByNative private long mNativeWifiProjectionEndpoint;
  private String mCarWifiBssid;
  private CarWifi mCarWifi;

  public WifiProjectionEndpoint(String carWifiBssid, CarWifi carWifi) {
    mCarWifiBssid = carWifiBssid;
    mCarWifi = carWifi;
    if (mCarWifiBssid == null) {
      throw new NullPointerException("Null car wifi BSSID");
    }
  }

  @Override
  public boolean create(int serviceId, long nativeGalReceiver) {
    return nativeInit(serviceId, nativeGalReceiver, mCarWifiBssid) == 0;
  }

  @Override
  public void destroy() {
    nativeShutdown();
  }

  @Override
  public long getNativeInstance() {
    return mNativeWifiProjectionEndpoint;
  }

  @Override
  public CarWifiCredentials onWifiCredentialsRequest() {
    return mCarWifi.getCarWifiCredentials();
  }

  private native int nativeInit(int id, long nativeGalReceiver, String carWifiBssid)
      throws IllegalStateException;

  private native void nativeShutdown();
}
