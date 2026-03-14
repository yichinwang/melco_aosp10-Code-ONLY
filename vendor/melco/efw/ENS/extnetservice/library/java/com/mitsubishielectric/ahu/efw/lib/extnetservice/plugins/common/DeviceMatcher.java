/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common;

import android.support.annotation.Nullable;
import android.text.TextUtils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetworkDeviceInformation;
import java.util.EnumMap;

public final class DeviceMatcher {

    private static final ExtNetworkManager sManager = ExtNetworkManager.getInstance();

    private DeviceMatcher() {}

    @Nullable
    public static NetworkDeviceInformation matchDevice(Entity link) {
        EnumMap<DeviceProperty, String> configuredDeviceProperties =
                new EnumMap<>(DeviceProperty.class);
        for (DeviceProperty property : DeviceProperty.values()) {
            String propValue = link.getExtraData(property.getPropName());
            if (!TextUtils.isEmpty(propValue)) {
                configuredDeviceProperties.put(property, propValue);
            }
        }
        NetworkDeviceInformation targetDevice = null;
        if (!configuredDeviceProperties.isEmpty()) {
            for (NetworkDeviceInformation device : sManager.getAllNetworksDeviceInformation()) {
                boolean comparisonResult =
                        configuredDeviceProperties.entrySet().stream()
                                .allMatch(e -> e.getKey().compare(device, e.getValue()));
                if (comparisonResult) {
                    targetDevice = device;
                    break;
                }
            }
        }
        return targetDevice;
    }
}
