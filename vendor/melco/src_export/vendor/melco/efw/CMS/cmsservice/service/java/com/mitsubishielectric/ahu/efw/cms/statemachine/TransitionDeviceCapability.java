/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.statemachine;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability;

/** Events that can be used in state transition table. */
public enum TransitionDeviceCapability {
    CARLIFE(DeviceCapability.CAP_CARLIFE),
    CARPLAY(DeviceCapability.CAP_CARPLAY),
    ANDROID_AUTO(DeviceCapability.CAP_ANDROIDAUTO),
    WIFI_CARLIFE(DeviceCapability.CAP_WIFI_CARLIFE),
    WIFI_CARPLAY(DeviceCapability.CAP_WIFI_CARPLAY),
    WIFI_ANDROID_AUTO(DeviceCapability.CAP_WIFI_ANDROIDAUTO),
    BT_PHONE(DeviceCapability.CAP_BT_PHONE),
    BT_AUDIO(DeviceCapability.CAP_BT_AUDIO),
    USB_IPOD(DeviceCapability.CAP_USB_IPOD),
    BT_PHONE_DND(DeviceCapability.CAP_BT_PHONE_DND),
    IPOD(DeviceCapability.CAP_USB_IPOD),
    MTP(DeviceCapability.CAP_MTP);

    /** Representation in API. */
    private final String mRepresentation;

    TransitionDeviceCapability(@NonNull String representation) {
        mRepresentation = representation;
    }

    /** Get string representation in API. */
    @NonNull
    public String getRepresentation() {
        return mRepresentation;
    }

    /**
     * Find TransitionDeviceCapability by name.
     *
     * @param name
     * @return found capability or <code>null</code> if there is no value for required name.
     */
    @Nullable
    public static TransitionDeviceCapability findCapabilityByName(@Nullable String name) {

        TransitionDeviceCapability result = null;
        try {
            result = valueOf(name);
        } catch (IllegalArgumentException e) {
            // result is already null
        }
        return result;
    }

    @Nullable
    public static TransitionDeviceCapability findByOrdinal(int ordinal) {
        TransitionDeviceCapability result = null;
        TransitionDeviceCapability[] values = TransitionDeviceCapability.values();
        if (ordinal >= 0 && ordinal < values.length) {
            result = values()[ordinal];
        }
        return result;
    }
}
