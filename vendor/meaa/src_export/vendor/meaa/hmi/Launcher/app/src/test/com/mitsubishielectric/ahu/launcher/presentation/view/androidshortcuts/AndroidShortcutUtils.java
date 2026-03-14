/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts;

import android.content.pm.ShortcutInfo;

import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.reader.AndroidShortcutsReader;

import org.mockito.Mockito;

import java.util.Collection;
import java.util.Collections;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com) on 05.05.2021
 */

public class AndroidShortcutUtils {
    public static final String DYNAMIC_SHORTCUT_ID = "dynamic_shortcut_id";
    public static final String DYNAMIC_SHORTCUT_LABEL = "dynamic_shortcut_label";
    public static final String DYNAMIC_PACKAGE_NAME = "dynamic_package_name";
    public static final String STATIC_SHORTCUT_ID = "static_shortcut_id";
    public static final String STATIC_SHORTCUT_LABEL = "static_shortcut_label";
    public static final String STATIC_PACKAGE_NAME = "static_package_name";
    public static final String PINNED_SHORTCUT_ID = "pinned_shortcut_id";
    public static final String PINNED_SHORTCUT_LABEL = "pinned_shortcut_label";
    public static final String PINNED_PACKAGE_NAME = "pinned_package_name";

    public static void setupAllTypesShortcut(AndroidShortcutsReader androidShortcutsReader) {
        ShortcutInfo dynamicShortcutInfo = Mockito.mock(ShortcutInfo.class);
        ShortcutInfo staticShortcutInfo = Mockito.mock(ShortcutInfo.class);
        ShortcutInfo pinnedShortcutInfo = Mockito.mock(ShortcutInfo.class);
        when(androidShortcutsReader.getAllShortcuts(any())).thenReturn(Stream.of(
                Collections.singletonList(dynamicShortcutInfo),
                Collections.singletonList(staticShortcutInfo),
                Collections.singletonList(pinnedShortcutInfo))
                .flatMap(Collection::stream)
                .collect(Collectors.toList()));
        when(androidShortcutsReader.getDynamicShortcuts(any())).thenReturn(
                Collections.singletonList(dynamicShortcutInfo));
        when(androidShortcutsReader.getStaticShortcuts(any())).thenReturn(
                Collections.singletonList(staticShortcutInfo));
        when(androidShortcutsReader.getPinnedShortcuts(any())).thenReturn(
                Collections.singletonList(pinnedShortcutInfo));
        setupShortcut(dynamicShortcutInfo, DYNAMIC_SHORTCUT_ID, DYNAMIC_SHORTCUT_LABEL,
                DYNAMIC_PACKAGE_NAME);
        setupShortcut(staticShortcutInfo, STATIC_SHORTCUT_ID, STATIC_SHORTCUT_LABEL,
                STATIC_PACKAGE_NAME);
        setupShortcut(pinnedShortcutInfo, PINNED_SHORTCUT_ID, PINNED_SHORTCUT_LABEL,
                PINNED_PACKAGE_NAME);
    }

    private static void setupShortcut(ShortcutInfo shortcutInfo, String id, String shortLabel,
                               String packageName) {
        when(shortcutInfo.getId()).thenReturn(id);
        when(shortcutInfo.getShortLabel()).thenReturn(shortLabel);
        when(shortcutInfo.getPackage()).thenReturn(packageName);
    }
}
