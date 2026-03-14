/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib.genresolver;

import android.annotation.NonNull;

import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter;
import com.mitsubishielectric.ahu.lib.utillib.genresolver.IGenResolver.IGenSwitchCallback;

public class GenResolverFactory {

    /**
     * Produces the dynamic GenResolver. Unique for each call.
     * @param vcm - adapter of VehicleConfigManager reader. Should be fully initialized by the caller
     *           (binder to the Reader is provided)
     * @param callback - to notify the caller about Generation switch. It is guaranteed that the
     *                 callback will be triggered when the real switch happens. Also it is possible
     *                 that callback never will be triggered in case if the final Generation was
     *                 defined on the moment of request.
     */
    public static IGenResolver createDynamicResolver(@NonNull VehicleConfigManagerAdapter vcm,
                                                     @NonNull IGenSwitchCallback callback) {
        return new DynamicGenResolver(vcm, callback);
    }
}
