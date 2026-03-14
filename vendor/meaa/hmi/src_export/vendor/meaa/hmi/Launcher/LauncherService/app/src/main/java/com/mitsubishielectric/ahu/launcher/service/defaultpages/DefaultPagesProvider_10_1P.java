/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.service.defaultpages;

import com.mitsubishielectric.ahu.launcher.lib.common.data.widget.widgettype.appwidgettype.AppWidgetTypeRepository;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.PageFactory;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.PageLayoutType;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetFactory;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.DefinedWidgetType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 08.04.20
 */
public class DefaultPagesProvider_10_1P extends DefaultPagesProvider {

    DefaultPagesProvider_10_1P(PageFactory pageFactory, WidgetFactory widgetFactory,
                               AppWidgetTypeRepository appWidgetTypeRepository) {
        super(pageFactory, widgetFactory, appWidgetTypeRepository);
    }

    @Override
    protected PageLayoutType getPageLayoutType() {
        return PageLayoutType.LAYOUT_50x25x25;
    }

    @Override
    protected List<DefinedWidgetType> getWidgetTypesWithNavi() {
        return new ArrayList<>(Arrays.asList(DefinedWidgetType.NAVI, DefinedWidgetType.MEDIA, DefinedWidgetType.PHONE_RECENTS));
    }

    @Override
    protected List<DefinedWidgetType> getWidgetTypesFallback() {
        return new ArrayList<>(Arrays.asList(DefinedWidgetType.MEDIA, DefinedWidgetType.PHONE_RECENTS, DefinedWidgetType.COMFORT));
    }
}
