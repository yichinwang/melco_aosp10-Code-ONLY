/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.shortcutcategory;

import android.content.ComponentName;
import android.graphics.drawable.Drawable;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */
public class ShortcutCategory {
    private final Drawable mIcon;
    private final String mLabel;
    private final String mName;
    private final ComponentName mComponentName;

    public ShortcutCategory(Drawable icon, String label, String name, ComponentName componentName) {
        mIcon = icon;
        mLabel = label;
        mName = name;
        mComponentName = componentName;
    }

    public Drawable getIcon() {
        return mIcon;
    }

    public String getLabel() {
        return mLabel;
    }

    public String getName() {
        return mName;
    }

    public ComponentName getComponentName() {
        return mComponentName;
    }

    @Override
    public String toString() {
        return "ShortcutCategory{" +
                "mIcon=" + mIcon +
                ", mLabel='" + mLabel + '\'' +
                ", mName='" + mName + '\'' +
                ", mComponentName=" + mComponentName +
                '}';
    }
}
