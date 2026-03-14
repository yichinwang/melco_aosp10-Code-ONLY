/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.vehiclepageparam;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.pageparam.PageParams;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.pageparam.widgetparam.WidgetParams;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.PageLayoutType;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.DefinedSysWidgetType;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */
public class JeepBrandPageParams implements VehicleBrandPageParams {

    @Override
    public PageParams[] createPageParams() {
        WidgetParams widgetParams1 = new WidgetParams(DefinedSysWidgetType.PITCH_ROLL);
        WidgetParams widgetParams2 = new WidgetParams(DefinedSysWidgetType.WHEEL_ARTICULATION);
        WidgetParams[] widgetParamsArray = new WidgetParams[]{widgetParams1, widgetParams2};
        PageParams pageParams = new PageParams(PageLayoutType.LAYOUT_50x50, widgetParamsArray);
        return new PageParams[]{pageParams};
    }
}
