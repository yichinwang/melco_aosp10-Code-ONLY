/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.rules;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model.Shortcut;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.AndroidShortcutCategory;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com) on 05.22.2021
 */

public class AllowOnePerWidget implements AndroidShortcutAddStrategy {
    @Override
    public List<AndroidShortcutCategory> collectShortcuts(List<Shortcut> shortcuts,
                                                          List<AndroidShortcutCategory> categories) {
        return categories.stream()
                .filter(category -> shortcuts.stream()
                .noneMatch(shortcut ->
                        category.getId().equals(shortcut.getAndroidShortcutId())))
                .collect(Collectors.toList());
    }
}
