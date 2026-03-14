/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.callbackmanager;

import android.support.annotation.NonNull;

public interface IInternalCallbackManager {
    void registerInternalListener(@NonNull IInternalEventListener listener);

    void unregisterInternalListener(@NonNull IInternalEventListener listener);

    void onCapabilityChanged(@NonNull CapabilityChangedEvent event);

    void onCapabilityStateChanged(@NonNull CapabilityStateChangedEvent event);
}
