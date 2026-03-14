/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.utils;

import android.content.ComponentName;
import android.content.pm.ShortcutInfo;
import android.graphics.drawable.Drawable;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.AndroidShortcutCategory;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.reader.AndroidShortcutsReader;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.reader.AndroidShortcutsReaderImpl;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com) on 05.05.2021
 */

public final class AndroidShortcutCategoryMapperImpl implements AndroidShortcutCategoryMapper {
    private static List<String> BLOCKED_PACKAGES = Arrays.asList(
            "com.android.settings",
            "com.android.contacts",
            "com.mitsubishielectric.ahu.launcher",
            "com.android.documentsui",
            "com.android.deskclock"
            );
    private final static String TAG = AndroidShortcutsReaderImpl.class.getSimpleName();
    private final static String mTempActivityName = "MainActivity";
    private final AndroidShortcutsReader mAndroidShortcutsReader;
    private final AndroidShortcutHelper mAndroidShortcutHelper;

    public AndroidShortcutCategoryMapperImpl(AndroidShortcutsReader androidShortcutsReader,
                                             AndroidShortcutHelper androidShortcutHelper) {
        mAndroidShortcutsReader = androidShortcutsReader;
        mAndroidShortcutHelper = androidShortcutHelper;
    }


    public List<AndroidShortcutCategory> loadAndMapShortcutsCategory() {
        GLog.d(TAG, "loadAndMapShortcutsCategory");
        //TODO change to mAndroidShortcutsProvider.provideAllShortcuts() after testing
        return Stream.of(mAndroidShortcutsReader.getPinnedShortcuts(null),
                mAndroidShortcutsReader.getDynamicShortcuts(null),
                mAndroidShortcutsReader.getStaticShortcuts(null))
                .flatMap(Collection::stream)
                .filter(shortcutInfo -> !BLOCKED_PACKAGES.contains(shortcutInfo.getPackage()))
                .map(this::mapToShortcutCategory)
                .collect(Collectors.toList());
    }

    private AndroidShortcutCategory mapToShortcutCategory(ShortcutInfo shortcutInfo) {
        Drawable icon = mAndroidShortcutHelper.loadShortcutIcon(shortcutInfo);
        String categoryName = shortcutInfo.getPackage();
        String label = Objects.requireNonNull(shortcutInfo.getShortLabel()).toString();
        ComponentName componentName = new ComponentName(categoryName, mTempActivityName);
        return new AndroidShortcutCategory(icon, label, categoryName, componentName,
                shortcutInfo.getId());
    }
}
