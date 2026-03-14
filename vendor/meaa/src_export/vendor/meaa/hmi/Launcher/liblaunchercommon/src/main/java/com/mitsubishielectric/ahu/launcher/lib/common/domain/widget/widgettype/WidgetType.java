/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype;

import android.graphics.drawable.Drawable;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public abstract class WidgetType {
    private final Drawable mIcon;
    private final String mLabel;
    private final String mName;

    WidgetType(Drawable icon, String label, String name) {
        mIcon = icon;
        mLabel = label;
        mName = name;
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
}
