/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.pageparam.widgetparam;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.DefinedWidgetName;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */
public class WidgetParams {

    private final DefinedWidgetName mDefinedWidgetName;

    public WidgetParams(DefinedWidgetName definedWidgetName) {
        mDefinedWidgetName = definedWidgetName;
    }

    public DefinedWidgetName getDefinedWidgetName() {
        return mDefinedWidgetName;
    }
}
