/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.pppconservice;

import static com.mitsubishielectric.ahu.efw.pppconservice.Constants.INVALID_INT_PROP_VALUE;
import static com.mitsubishielectric.ahu.efw.pppconservice.Constants.PROP_DEFAULT_CHAT_SCRIPT_PATH;
import static com.mitsubishielectric.ahu.efw.pppconservice.Constants.PROP_DEFAULT_PPP_OPTIONS_PATH;
import static com.mitsubishielectric.ahu.efw.pppconservice.Constants.PROP_PLUGIN_CONF_PATH;
import static com.mitsubishielectric.ahu.efw.pppconservice.Constants.PROP_PPP_ESTABLISHMENT_TIMEOUT_MS;
import static com.mitsubishielectric.ahu.efw.pppconservice.Constants.PROP_PPP_MODEM_FLAG_OP_TIMEOUT_MS;
import static com.mitsubishielectric.ahu.efw.pppconservice.Constants.PROP_PPP_ON_OFF_ACTION_TIMEOUT_MS;
import static com.mitsubishielectric.ahu.efw.pppconservice.Constants.PROP_SYS_FS_TTY_DEV_TEMPLATE;

import android.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;

public final class Properties {

    private static final Map<String, String> STRING_PROPERTY_MAP = new HashMap<>();
    private static final Map<String, Integer> INT_PROPERTY_MAP = new HashMap<>();

    static {
        // Set pre-defined String values here
        STRING_PROPERTY_MAP.put(PROP_PLUGIN_CONF_PATH, "/data/vendor/extnetsrv/pppconfig.xml");
        STRING_PROPERTY_MAP.put(PROP_DEFAULT_CHAT_SCRIPT_PATH, "chat.txt");
        STRING_PROPERTY_MAP.put(PROP_DEFAULT_PPP_OPTIONS_PATH, "options.txt");
        STRING_PROPERTY_MAP.put(PROP_SYS_FS_TTY_DEV_TEMPLATE, "/sys/bus/usb/devices/%s/%s/tty");

        // Set pre-defined Integer values here
        INT_PROPERTY_MAP.put(PROP_PPP_ESTABLISHMENT_TIMEOUT_MS, 10000);
        INT_PROPERTY_MAP.put(PROP_PPP_MODEM_FLAG_OP_TIMEOUT_MS, 1000);
        INT_PROPERTY_MAP.put(PROP_PPP_ON_OFF_ACTION_TIMEOUT_MS, 1000);
    }

    private Properties() {}

    public static void set(String key, String value) {
        STRING_PROPERTY_MAP.put(key, value);
    }

    public static void set(String key, int value) {
        INT_PROPERTY_MAP.put(key, value);
    }

    @Nullable
    public static String getStringProp(String key) {
        return STRING_PROPERTY_MAP.get(key);
    }

    public static int getIntProp(String key) {
        return INT_PROPERTY_MAP.getOrDefault(key, INVALID_INT_PROP_VALUE);
    }
}
