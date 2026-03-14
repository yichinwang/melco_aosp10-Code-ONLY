/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.data.shortcut.shortcutcategory.vehiclecategory;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.shortcutcategory.DefinedShortcutCategory;

import java.util.EnumSet;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public interface VehicleExcludedCategories {
    default EnumSet<DefinedShortcutCategory> getExcludedCategories() {
        GLog.d(getClass().getSimpleName(), "getExcludedCategories()");
        return EnumSet.noneOf(DefinedShortcutCategory.class);
    }
}
