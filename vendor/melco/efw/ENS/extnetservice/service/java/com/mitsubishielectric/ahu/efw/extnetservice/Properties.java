package com.mitsubishielectric.ahu.efw.extnetservice;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.NATIVE_IF_EXTRA_DATA_LOCK_TIMEOUT;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.PROP_NATIVE_IF_EXTRA_DATA_LOCK_TIMEOUT;

import android.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import java.util.HashMap;
import java.util.Map;

public final class Properties {

    private static final Map<String, String> STRING_PROPERTY_MAP = new HashMap<>();
    private static final Map<String, Integer> INTEGER_PROPERTY_MAP = new HashMap<>();

    static {
        // Set pre-defined String values here
        STRING_PROPERTY_MAP.put(
                Constants.PROP_NATIVE_IF_PLUGIN_DEBUG_CONFIG_PATH,
                Constants.NATIVE_IF_PLUGIN_DEBUG_CONFIG_PATH);
        STRING_PROPERTY_MAP.put(
                Constants.PROP_VLAN_PLUGIN_DEBUG_CONFIG_PATH,
                Constants.VLAN_PLUGIN_DEBUG_CONFIG_PATH);

        // Set pre-defined Integer values here
        INTEGER_PROPERTY_MAP.put(Constants.PROP_SET_POLL_DELAY, Constants.SET_POLL_DELAY);
        INTEGER_PROPERTY_MAP.put(
                Constants.PROP_NATIVE_IF_CHAIN_LOCK_TIMEOUT,
                Constants.NATIVE_IF_CHAIN_LOCK_TIMEOUT);
        INTEGER_PROPERTY_MAP.put(
                PROP_NATIVE_IF_EXTRA_DATA_LOCK_TIMEOUT, NATIVE_IF_EXTRA_DATA_LOCK_TIMEOUT);
    }

    private Properties() {}

    public static void set(String key, String value) {
        STRING_PROPERTY_MAP.put(key, value);
    }

    public static void set(String key, int value) {
        INTEGER_PROPERTY_MAP.put(key, value);
    }

    @Nullable
    public static String get(String key) {
        return STRING_PROPERTY_MAP.get(key);
    }

    public static Integer getOrDefault(String key, int defVal) {
        return INTEGER_PROPERTY_MAP.getOrDefault(key, defVal);
    }
}
