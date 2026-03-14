/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extnetservice;

import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.TunnelEventListener.ON_ADD_UNKNOWN_INTERFACE;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.TunnelEventListener.ON_REMOVE_UNKNOWN_INTERFACE;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.TunnelEventListener.SET_SYSTEM_PROPERTY;

import android.os.SystemProperties;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogWrapper;
import com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogWrapperImpl;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.LinkEventListenerAdapter;

public class TunnelEventListener extends LinkEventListenerAdapter {
    private final Logger mLogger =
            new Logger(TunnelEventListener.class.getSimpleName(), Constants.PumlTags.TAG_CLIENT);
    private static final LogWrapper mLogWrapper = LogWrapperImpl.getLogWrapper();

    private static final String TEST_IFACE_NAME = "testtun";
    private static final String TUNNEL_IFACE_NAME = "tun";
    private static final String RP_FILTER_PROP = "vendor.ens.rp_filter.default";
    private static final String RP_FILTER_CUSTOM_START_PROP = "vendor.ens.rp_filter.custom.start";
    private static final String RP_FILTER_CUSTOM_NAME_PROP = "vendor.ens.rp_filter.custom.name";

    @Override
    public void onAddUnknownInterface(String ifname) {
        if (ifname.contains(TEST_IFACE_NAME) || ifname.startsWith(TUNNEL_IFACE_NAME)) {
            mLogWrapper.d(ON_ADD_UNKNOWN_INTERFACE).add(ifname).write();
            mLogger.d("onAddUnknownInterface. Tunnel found. Clear rp_filter prop");
            setSystemProperty(RP_FILTER_PROP, "false");
            setSystemProperty(RP_FILTER_CUSTOM_NAME_PROP, ifname);
            setSystemProperty(RP_FILTER_CUSTOM_START_PROP, "true");
        }
    }

    @Override
    public void onRemoveUnknownInterface(String ifname) {
        if (ifname.contains(TEST_IFACE_NAME) || ifname.startsWith(TUNNEL_IFACE_NAME)) {
            mLogger.d("onRemoveUnknownInterface. Tunnel found. Set rp_filter prop");
            mLogWrapper.d(ON_REMOVE_UNKNOWN_INTERFACE).add(ifname).write();
            setSystemProperty(RP_FILTER_PROP, "true");
            setSystemProperty(RP_FILTER_CUSTOM_START_PROP, "false");
        }
    }

    private void setSystemProperty(@NonNull String key, @Nullable String val) {
        mLogger.d("setSystemProperty: " + key + ", " + val);
        mLogWrapper.d(SET_SYSTEM_PROPERTY).add(key).add(val).write();
        try {
            SystemProperties.set(key, val);
        } catch (Exception e) {
            mLogger.d("setSystemProperty. Exception: " + e);
            mLogWrapper.d(SET_SYSTEM_PROPERTY).add("Exception occurred").write();
        }
    }
}
