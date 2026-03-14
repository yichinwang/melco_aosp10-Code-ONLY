/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.model.favouriteshortcuts;

import com.android.systemui.R;

/**
 * Created by Volodymyr Maifet (volodymyr.maifet@globallogic.com)
 */
public class ShortcutInfoProviderDefaultAlexaEmea extends ShortcutInfoProvider{

    ShortcutInfoProviderDefaultAlexaEmea() {
        super();
    }

    @Override
    protected int getDefaultFavouriteIds() {
        return R.array.favorite_shortcuts_default_alexa_emea;
    }

    @Override
    protected int getShortcutInitialSetXml() {
        return R.xml.expanded_status_bar_shortcuts_default;
    }
}
