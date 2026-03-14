/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model;

import java.util.List;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class SystemWidget extends Widget {
    private final int mSystemId;
    private final List<WidgetSize> mSupportedSizes;

    SystemWidget(String id, int widgetIndex, WidgetSize widgetSize, String type, int systemId,
                 List<WidgetSize> supportedSizes) {
        super(id, widgetIndex, widgetSize, type);
        mSystemId = systemId;
        mSupportedSizes = supportedSizes;
    }

    public int getSystemId() {
        return mSystemId;
    }

    public List<WidgetSize> getSupportedSizes() {
        return mSupportedSizes;
    }
}
