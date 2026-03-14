/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype;

import android.content.ComponentName;
import android.graphics.drawable.Drawable;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize;

import java.util.List;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class SystemWidgetType extends WidgetType {
    private final ComponentName mComponentName;
    private final List<WidgetSize> mSupportedSizes;

    public SystemWidgetType(Drawable icon, String label, String name, ComponentName componentName,
                            List<WidgetSize> supportedSizes) {
        super(icon, label, name);
        mComponentName = componentName;
        mSupportedSizes = supportedSizes;
    }

    public ComponentName getComponentName() {
        return mComponentName;
    }

    public List<WidgetSize> getSupportedSizes() {
        return mSupportedSizes;
    }
}
