/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.model.favouriteshortcuts;


import com.android.systemui.R;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

class ShortcutInfoProviderDefaultComfort extends ShortcutInfoProvider {
    private static final String TAG = ShortcutInfoProviderDefaultComfort.class.getSimpleName();

    ShortcutInfoProviderDefaultComfort() {
        super();
        GLog.d(TAG, "Comfort ShortcutInfoProvider created");
    }

    @Override
    protected int getDefaultFavouriteIds() {
        return R.array.favorite_shortcuts_default_comfort;
    }

    @Override
    protected int getShortcutInitialSetXml() {
        return R.xml.expanded_status_bar_shortcuts_default;
    }
}
