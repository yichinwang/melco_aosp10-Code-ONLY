/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.data.shortcut.shortcutcategory.vehiclecategory;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.shortcutcategory.DefinedShortcutCategory;

import java.util.EnumSet;


public class PnetExcludedCategories implements VehicleExcludedCategories {

    @Override
    public EnumSet<DefinedShortcutCategory> getExcludedCategories() {
        return EnumSet.noneOf(DefinedShortcutCategory.class);
    }
}
