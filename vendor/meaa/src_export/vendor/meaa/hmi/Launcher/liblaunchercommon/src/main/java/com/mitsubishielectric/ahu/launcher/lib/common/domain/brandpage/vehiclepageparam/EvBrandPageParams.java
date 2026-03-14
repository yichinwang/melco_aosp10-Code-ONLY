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
public class EvBrandPageParams implements VehicleBrandPageParams {

    @Override
    public PageParams[] createPageParams() {
        WidgetParams widgetParams1 = new WidgetParams(DefinedSysWidgetType.POWERFLOW);
        WidgetParams widgetParams2 = new WidgetParams(DefinedSysWidgetType.E_HYBRID);
        WidgetParams[] widgetParamsArray = new WidgetParams[]{widgetParams1, widgetParams2};
        PageParams pageParams = new PageParams(PageLayoutType.LAYOUT_50x50, widgetParamsArray);
        return new PageParams[]{pageParams};
    }
}
