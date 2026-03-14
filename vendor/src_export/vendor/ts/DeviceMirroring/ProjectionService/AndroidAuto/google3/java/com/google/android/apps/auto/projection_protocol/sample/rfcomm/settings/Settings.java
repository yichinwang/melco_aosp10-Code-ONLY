package com.google.android.embedded.projection.settings;

import javax.inject.Singleton;

/**
 * A source of global application settings.  This will initially be provided by an in-app settings
 * activity backed by SharedPreferences, but will eventually move to the AAE settings application.
 */
@Singleton
public interface Settings {
    /**
     * Returns the DPI that should be advertised to the MD.  If 0, the DPI should not be overridden
     * and should be derived from the Android system's DPI.
     */
    int getAdvertisedDpi();

    /**
     * Returns the TCP port that wireless projection should listen on for connections from the MD.
     */
    int getListenTcpPort();

    /**
     * Returns true if the HU's WiFi access point is provided externally to the HU.
     */
    boolean isCarWifiExternal();

    /**
     * Returns the WiFi AP's SSID, which should be set if an external AP is connected to this HU for
     * wireless projection.
     */
    String getCarWifiSsid();

    /**
     * Returns the WiFi AP's password, which should be set if an external AP is connected to this HU
     * for wireless projection.
     */
    String getCarWifiPassword();

    /**
     * Returns the WiFi AP's security mode, which should be set if an external AP is connected to
     * this HU for wireless projection.
     * This corresponds to the number of the enum
     * com.google.android.projection.proto.WifiDiscoveryProtos.WifiSecurityMode.
     */
    int getCarWifiSecurity();
}
