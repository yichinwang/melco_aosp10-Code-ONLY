/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.model.favouriteshortcuts;


import com.android.systemui.R;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

class ShortcutInfoProviderDefaultPortrait extends ShortcutInfoProvider {
    private static final String TAG = ShortcutInfoProviderDefaultPortrait.class.getSimpleName();

    ShortcutInfoProviderDefaultPortrait() {
        super();
        GLog.d(TAG, "Portrait ShortcutInfoProvider created");
    }

    @Override
    protected int getDefaultFavouriteIds() {
        return R.array.favorite_shortcuts_default_portrait;
    }

    @Override
    protected int getShortcutInitialSetXml() {
        return R.xml.expanded_status_bar_shortcuts_default;
    }
}
