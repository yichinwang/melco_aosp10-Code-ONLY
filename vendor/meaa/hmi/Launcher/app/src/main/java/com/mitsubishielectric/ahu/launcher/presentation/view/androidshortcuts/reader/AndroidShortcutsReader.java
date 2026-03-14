/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.reader;

import android.content.pm.ShortcutInfo;

import java.util.List;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com) on 05.05.2021
 */

public interface AndroidShortcutsReader {
    //VERIFIES PACKAGES TO SUPPORT
    String BATTERY_VEHICLE_PACKAGE = "com.fca.uconnect.batteryvehicle";

    List<ShortcutInfo> getShortcutsByIds(List<String> shortcutIds, String packageName);

    ShortcutInfo getShortcutById(String shortcutId, String packageName);

    List<ShortcutInfo> getDynamicShortcuts(String packageName);

    List<ShortcutInfo> getStaticShortcuts(String packageName);

    List<ShortcutInfo> getPinnedShortcuts(String packageName);

    List<ShortcutInfo> getAllShortcuts(String packageName);
}
