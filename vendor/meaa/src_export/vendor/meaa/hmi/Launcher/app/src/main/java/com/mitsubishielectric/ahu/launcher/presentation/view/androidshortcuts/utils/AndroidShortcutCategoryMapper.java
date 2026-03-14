/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.utils;

import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.AndroidShortcutCategory;

import java.util.List;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com) on 05.05.2021
 */

public interface AndroidShortcutCategoryMapper {
    List<AndroidShortcutCategory> loadAndMapShortcutsCategory();
}
