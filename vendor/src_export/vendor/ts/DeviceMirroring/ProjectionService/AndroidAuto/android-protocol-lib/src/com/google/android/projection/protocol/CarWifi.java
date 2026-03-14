package com.google.android.projection.protocol;

import com.google.android.projection.common.UsedByNative;
import com.google.android.projection.proto.Protos.AccessPointType;
import com.google.android.projection.proto.Protos.WifiSecurityMode;

/** Car wifi related information. */
public abstract class CarWifi {
  public static final int UNKNOWN_SECURITY_MODE = WifiSecurityMode.UNKNOWN_SECURITY_MODE_VALUE;
  public static final int OPEN = WifiSecurityMode.OPEN_VALUE;
  public static final int WEP_64 = WifiSecurityMode.WEP_64_VALUE;
  public static final int WEP_128 = WifiSecurityMode.WEP_128_VALUE;
  public static final int WPA_PERSONAL = WifiSecurityMode.WPA_PERSONAL_VALUE;
  public static final int WPA2_PERSONAL = WifiSecurityMode.WPA2_PERSONAL_VALUE;
  public static final int WPA_WPA2_PERSONAL = WifiSecurityMode.WPA_WPA2_PERSONAL_VALUE;
  public static final int WPA_ENTERPRISE = WifiSecurityMode.WPA_ENTERPRISE_VALUE;
  public static final int WPA2_ENTERPRISE = WifiSecurityMode.WPA2_ENTERPRISE_VALUE;
  public static final int WPA_WPA2_ENTERPRISE = WifiSecurityMode.WPA_WPA2_ENTERPRISE_VALUE;
  public static final int ACCESSPOINT_STATIC = AccessPointType.STATIC_VALUE;
  public static final int ACCESSPOINT_DYNAMIC = AccessPointType.DYNAMIC_VALUE;

  /** Car wifi credentials(wifi SSID, wifi password and encryption type) */
  public static class CarWifiCredentials {
    @UsedByNative public final String wifiSsid;
    @UsedByNative public final String wifiPassword;
    public final int wifiSecurityMode;
    public final int accessPointType;
    @UsedByNative public final int[] supportedWifiChannels;

    private CarWifiCredentials(
        String wifiSsid,
        String wifiPassword,
        int wifiSecurityMode,
        int accessPointType,
        int[] supportedWifiChannels) {
      this.wifiSsid = wifiSsid;
      this.wifiPassword = wifiPassword;
      this.wifiSecurityMode = wifiSecurityMode;
      this.accessPointType = accessPointType;
      this.supportedWifiChannels = supportedWifiChannels;
    }

    @SuppressWarnings("unused")
    @UsedByNative
    private int getWifiSecurityModeNumber() {
      return wifiSecurityMode;
    }

    @SuppressWarnings("unused")
    @UsedByNative
    private int getAccessPointType() {
      return accessPointType;
    }

    /** Builder for CarWifiCredentials */
    public static class Builder {
      private String wifiSsid = "";
      private String wifiPassword = "";
      private int wifiSecurityMode = -1;
      private int accessPointType = -1;
      private int[] supportedWifiChannels = new int[0];

      public Builder() {}

      public Builder setWifiSsid(String wifiSsid) {
        this.wifiSsid = wifiSsid;
        return this;
      }

      public Builder setWifiPassword(String wifiPassword) {
        this.wifiPassword = wifiPassword;
        return this;
      }

      public Builder setWifiSecurityMode(int wifiSecurityMode) {
        this.wifiSecurityMode = wifiSecurityMode;
        return this;
      }

      public Builder setAccessPointType(int accessPointType) {
        this.accessPointType = accessPointType;
        return this;
      }

      public Builder addSupportedWifiChannels(int[] supportedWifiChannels) {
        this.supportedWifiChannels = supportedWifiChannels;
        return this;
      }

      public CarWifiCredentials build() {
        return new CarWifiCredentials(
            wifiSsid, wifiPassword, wifiSecurityMode, accessPointType, supportedWifiChannels);
      }
    }
  }

  public abstract CarWifiCredentials getCarWifiCredentials();
}
