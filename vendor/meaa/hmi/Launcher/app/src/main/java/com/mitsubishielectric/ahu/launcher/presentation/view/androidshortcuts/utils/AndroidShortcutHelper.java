/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.utils;

import android.content.pm.ShortcutInfo;
import android.graphics.drawable.Drawable;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model.Shortcut;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com) on 05.05.2021
 */

public interface AndroidShortcutHelper {
    String ANDROID_SHORTCUTS = "_android_shortcuts_";
    String ANDROID_TYPE = "_android_type_";
    String ANDROID_PACKAGE_SHORTCUTS = "_android_package_shortcuts_";

    Drawable loadShortcutIcon(ShortcutInfo shortcutInfo);
    void startShortcut(Shortcut shortcut);
}
