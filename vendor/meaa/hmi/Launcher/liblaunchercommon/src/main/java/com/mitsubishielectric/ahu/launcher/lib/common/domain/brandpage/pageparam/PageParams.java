/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.pageparam;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.pageparam.widgetparam.WidgetParams;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.PageLayoutType;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */
public class PageParams {

    private final PageLayoutType mLayoutType;
    private final WidgetParams[] mWidgetParams;

    public PageParams(PageLayoutType layoutType, WidgetParams[] widgetParams) {
        mLayoutType = layoutType;
        mWidgetParams = widgetParams;
    }

    public PageLayoutType getLayoutType() {
        return mLayoutType;
    }

    public WidgetParams[] getWidgetParams() {
        return mWidgetParams;
    }
}
