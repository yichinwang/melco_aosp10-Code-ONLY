/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.rules;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model.Shortcut;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.AndroidShortcutCategory;

import java.util.List;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com) on 05.22.2021
 */

public class AllowAllStrategy implements AndroidShortcutAddStrategy {
    @Override
    public List<AndroidShortcutCategory> collectShortcuts(List<Shortcut> shortcuts,
                                                          List<AndroidShortcutCategory> sCategories) {
        return sCategories;
    }
}
