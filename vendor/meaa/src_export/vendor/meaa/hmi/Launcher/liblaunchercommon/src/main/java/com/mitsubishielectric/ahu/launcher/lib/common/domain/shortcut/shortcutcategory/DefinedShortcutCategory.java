/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.shortcutcategory;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */
public enum DefinedShortcutCategory {
    MEDIA("com.mitsubishielectric.ahu.app.media.ShortcutProvider"),
    CONTROLS("com.mitsubishielectric.ahu.app.vehicle.ControlShortCutProvider"),
    MAKE_A_CALL("com.mitsubishielectric.ahu.app.phone.ShortcutProvider"),
    COMFORT("com.mitsubishielectric.ahu.app.climate.ComfortShortCutProvider"),
    APPS("com.mitsubishielectric.ahu.app.appdrawerservice.ShortcutProvider"),
    NAVI("com.tomtom.r1navapp.R1PickLocation.R1ShortcutProvider");
    private final String mCategoryName;

    DefinedShortcutCategory(String categoryName) {
        mCategoryName = categoryName;
    }

    public String getCategoryName() {
        return mCategoryName;
    }
}