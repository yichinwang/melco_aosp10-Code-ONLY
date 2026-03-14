/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.navigationbar.apps.model;

import android.graphics.drawable.Icon;
import androidx.annotation.Nullable;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */

public final class DynamicInfo {

    private String mResName;
    private Icon mIcon;

    public DynamicInfo(@Nullable String resName, @Nullable Icon icon) {
        mResName = resName;
        mIcon = icon;
    }

    public String getResName() {
        return mResName;
    }

    public Icon getIcon() {
        return mIcon;
    }

}
