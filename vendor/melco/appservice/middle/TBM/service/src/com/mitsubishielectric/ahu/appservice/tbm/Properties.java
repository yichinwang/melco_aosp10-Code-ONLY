/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import java.util.HashMap;
import java.util.Map;

public final class Properties {

    public static final String PROR_WIFI_PASSWORD_REQUEST_TIMEOUT = "prop.wifi.pass.req.timeout";
    public static final String PROR_WIFI_PASSWORD_RESPONSE_TIMEOUT = "prop.wifi.pass.resp.timeout";

    private static final int INVALID_INT_PROP_VALUE = -1;

    private static final Map<String, String> STRING_PROPERTY_MAP = new HashMap<>();
    private static final Map<String, Integer> INT_PROPERTY_MAP = new HashMap<>();

    static {
        // Set pre-defined Integer values here
        INT_PROPERTY_MAP.put(PROR_WIFI_PASSWORD_REQUEST_TIMEOUT, 4000);
        INT_PROPERTY_MAP.put(PROR_WIFI_PASSWORD_RESPONSE_TIMEOUT, 5000);
    }

    private Properties() {}

    public static void set(String key, String value) {
        STRING_PROPERTY_MAP.put(key, value);
    }

    public static void set(String key, int value) {
        INT_PROPERTY_MAP.put(key, value);
    }

    public static String getStringProp(String key) {
        return STRING_PROPERTY_MAP.get(key);
    }

    public static int getIntProp(String key) {
        return INT_PROPERTY_MAP.getOrDefault(key, INVALID_INT_PROP_VALUE);
    }
}
