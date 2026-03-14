/**
 * @file WifiClientSettingsDrawableConstant.java
 * @brief This file contains the constants used for wifi client settings.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Nimitha
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.common;

import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

public class WifiClientSettingsDrawableConstants {

    /**
     * Constants for drawable Wifi signal strength.
     */
    @StringDef({WifiSignalStrength.IC_WIFI_SIGNAL1,
            WifiSignalStrength.IC_WIFI_SIGNAL2,
            WifiSignalStrength.IC_WIFI_SIGNAL3,
            WifiSignalStrength.IC_WIFI_SIGNAL4,
            WifiSignalStrength.IC_WIFI_SIGNAL5})
    @Retention(RetentionPolicy.SOURCE)
    public @interface WifiSignalStrength {
        String IC_WIFI_SIGNAL1 = "ic_wifi_signal1";
        String IC_WIFI_SIGNAL2 = "ic_wifi_signal2";
        String IC_WIFI_SIGNAL3 = "ic_wifi_signal3";
        String IC_WIFI_SIGNAL4 = "ic_wifi_signal4";
        String IC_WIFI_SIGNAL5 = "ic_wifi_signal5";
    }

    /**
     * Constants for drawable Wifi settings.
     */
    public static final String IC_SETTINGS_ACTIVE = "ic_settings_active";

    /**
     * Constants for drawable close button.
     */
    public static final String CLOSE_SIGN = "close_sign";

    /**
     * Constants for drawable white close icon.
     */
    public static final String ICON_CLOSE = "icon_close";
}