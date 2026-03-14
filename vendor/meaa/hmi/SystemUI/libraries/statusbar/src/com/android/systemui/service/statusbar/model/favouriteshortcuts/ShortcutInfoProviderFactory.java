/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.model.favouriteshortcuts;

import android.content.res.Configuration;

import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VCConstants;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com> on 04/06/20.
 */
public class ShortcutInfoProviderFactory {
    private static final String TAG = ShortcutInfoProviderFactory.class.getSimpleName();

    //TODO check do we need to check alexa feature ?
    public static ShortcutInfoProvider create(boolean hasComfort, boolean hasAlexa,
                                              int orientation, int marketArea) {
        ShortcutInfoProvider providerResult = null;
        if (orientation != Configuration.ORIENTATION_LANDSCAPE) {
            providerResult = new ShortcutInfoProviderDefaultPortrait();
        }

        if (hasAlexa) {
            if (marketArea == VCConstants.MarketAreaProxy.EMEA) {
                providerResult =  hasComfort ? new ShortcutInfoProviderDefaultAlexaEmeaComfort() :
                        new ShortcutInfoProviderDefaultAlexaEmea();
            } else {
                providerResult = hasComfort ? new ShortcutInfoProviderDefaultAlexaComfort() :
                        new ShortcutInfoProviderDefaultAlexa();
            }
        }

        if (providerResult == null && marketArea == VCConstants.MarketAreaProxy.EMEA) {
            providerResult = hasComfort ? new ShortcutInfoProviderDefaultEmeaComfort() : new ShortcutInfoProviderDefaultEmea();
        }

        if (providerResult == null) {
            providerResult = hasComfort ? new ShortcutInfoProviderDefaultComfort() : new ShortcutInfoProviderDefault();
        }

        GLog.d(TAG, "create comfort=" + hasComfort + ", alexa=" + hasAlexa + ", orient=" +
                orientation + ", market=" + marketArea + ", provider=" + providerResult);
        return providerResult;
    }
}
