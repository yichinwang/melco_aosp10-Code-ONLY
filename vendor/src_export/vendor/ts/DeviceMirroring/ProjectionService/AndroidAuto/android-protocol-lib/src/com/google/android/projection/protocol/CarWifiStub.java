package com.google.android.projection.protocol;

import com.google.android.projection.proto.Protos.AccessPointType;
import com.google.android.projection.proto.Protos.WifiSecurityMode;

/** Stub class for CarWifi */
public class CarWifiStub extends CarWifi {
  private final CarWifiCredentials mWifiCreds;

  public CarWifiStub(int[] channels) {
    mWifiCreds =
        new CarWifiCredentials.Builder()
            .setWifiSsid("wifiSSID")
            .setWifiPassword("wifiPassword")
            .setWifiSecurityMode(CarWifi.WPA2_PERSONAL)
            .setAccessPointType(CarWifi.ACCESSPOINT_DYNAMIC)
            .addSupportedWifiChannels(channels)
            .build();
  }

  public CarWifiStub(String wifiSsid, String wifiPassword,
        int securityType, int accessPointType, int[] channels) {
    mWifiCreds =
        new CarWifiCredentials.Builder()
            .setWifiSsid(wifiSsid)
            .setWifiPassword(wifiPassword)
            .setWifiSecurityMode(securityType)
            .setAccessPointType(accessPointType)
            .addSupportedWifiChannels(channels)
            .build();
  }

  @Override
  public CarWifiCredentials getCarWifiCredentials() {
    return mWifiCreds;
  }
}
