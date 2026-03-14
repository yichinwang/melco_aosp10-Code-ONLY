/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.model.favouriteshortcuts;

import com.android.systemui.R;

/**
 * Created by Volodymyr Maifet (volodymyr.maifet@globallogic.com)
 */
public class ShortcutInfoProviderDefaultAlexaComfort extends ShortcutInfoProvider{

    public ShortcutInfoProviderDefaultAlexaComfort() {
        super();
    }

    @Override
    protected int getDefaultFavouriteIds() {
        return R.array.favorite_shortcuts_default_alexa_comfort;
    }

    @Override
    protected int getShortcutInitialSetXml() {
        return R.xml.expanded_status_bar_shortcuts_default;
    }
}
