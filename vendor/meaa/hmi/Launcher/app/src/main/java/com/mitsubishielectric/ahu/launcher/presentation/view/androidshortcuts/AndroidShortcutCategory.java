/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts;

import android.content.ComponentName;
import android.graphics.drawable.Drawable;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.shortcutcategory.ShortcutCategory;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com) on 05.05.2021
 */

public class AndroidShortcutCategory extends ShortcutCategory {
    private final String mId;
    private boolean mDisabled;

    public AndroidShortcutCategory(Drawable icon, String label, String name,
                                   ComponentName componentName, String id) {
        super(icon, label, name, componentName);
        mId = id;
    }

    public String getId() {
        return mId;
    }

    public boolean isDisabled() {
        return mDisabled;
    }

    public void setDisabled(boolean disabled) {
        mDisabled = disabled;
    }
}
