/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.callbackmanager;

import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceEvent;

public interface IInternalEventListener {

    default void onCapabilityChanged(@NonNull CapabilityChangedEvent event) {}

    default void onCapabilityStateChanged(@NonNull CapabilityStateChangedEvent event) {}

    default void onDeviceListChanged(@NonNull DeviceEvent event) {}
}
