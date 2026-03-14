/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.common.wireless;

import android.support.annotation.NonNull;
import java.util.Objects;

public class WirelessModeConfig {
    public static final String IGNORE_VALUE = "ignore";
    public static final String ALLOWED_VALUE = "allowed";
    public static final String DENIED_VALUE = "denied";
    public static final String ENABLED_VALUE = "enabled";
    public static final String DISABLED_VALUE = "disabled";
    private final String mPermission;
    private final String mAdapterState;

    public WirelessModeConfig(@NonNull String permissionState, @NonNull String adapterState) {
        mPermission = Objects.requireNonNull(permissionState);
        mAdapterState = Objects.requireNonNull(adapterState);
    }

    @NonNull
    public String getAdapterState() {
        return mAdapterState;
    }

    @NonNull
    public String getPropState() {
        return mPermission;
    }

    @Override
    @NonNull
    public String toString() {
        return "WMC[p:" + mPermission + ",a:" + mAdapterState + "]";
    }
}
