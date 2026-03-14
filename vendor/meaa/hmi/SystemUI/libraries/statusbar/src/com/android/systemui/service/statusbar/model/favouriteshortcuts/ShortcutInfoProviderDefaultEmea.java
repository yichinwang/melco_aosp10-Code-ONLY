/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.model.favouriteshortcuts;


import com.android.systemui.R;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

class ShortcutInfoProviderDefaultEmea extends ShortcutInfoProvider {
    private static final String TAG = ShortcutInfoProviderDefaultEmea.class.getSimpleName();

    ShortcutInfoProviderDefaultEmea() {
        super();
        GLog.d(TAG, "Emea Default ShortcutInfoProvider created");
    }

    @Override
    protected int getDefaultFavouriteIds() {
        return R.array.favorite_shortcuts_emea_default;
    }

    @Override
    protected int getShortcutInitialSetXml() {
        return R.xml.expanded_status_bar_shortcuts_default;
    }
}
