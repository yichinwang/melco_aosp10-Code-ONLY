/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.model.favouriteshortcuts;


/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com> on 04/06/20.
 */
public abstract class ShortcutInfoProvider {
    protected static final String TAG = ShortcutInfoProvider.class.getSimpleName();


    public ShortcutInfoProvider() {
    }

    public int getFavouriteShortcutsIds() {
        return getDefaultFavouriteIds();
    }

    public int getShortcutsSetXml() {
        return getShortcutInitialSetXml();
    }

    protected abstract int getDefaultFavouriteIds();

    protected abstract int getShortcutInitialSetXml();
}
