/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.model;

import android.graphics.drawable.Icon;

/**
 * This class represents empty {@link StatusBarShortcut}.
 */
public class EmptyStatusBarShortcut extends StatusBarShortcut {

    public EmptyStatusBarShortcut() {
        super(null, null, null, null, null, null, null,false, NO_FEATURE_ID);
    }

    @Override
    public void setTitle(String title) {
    }

    @Override
    public void setIcon(Icon icon) {
    }

    @Override
    public void setPackageName(String packageName) {
    }

    @Override
    public boolean equals(Object o) {
        return this == o;
    }

    @Override
    public int hashCode() {
        return 1;
    }
}
