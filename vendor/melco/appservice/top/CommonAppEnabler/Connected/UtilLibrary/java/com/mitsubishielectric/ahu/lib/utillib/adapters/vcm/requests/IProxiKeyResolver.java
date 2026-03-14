/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests;

import android.annotation.NonNull;
import android.annotation.Nullable;

import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

public interface IProxiKeyResolver {
    /**
     * @return null if the proxi key name is not available.
     * @return empty string if proxi is not supported in the current system's configuration.
     */
    @Nullable
    String resolveName(@NonNull VehicleConfigManager vcm);
}
