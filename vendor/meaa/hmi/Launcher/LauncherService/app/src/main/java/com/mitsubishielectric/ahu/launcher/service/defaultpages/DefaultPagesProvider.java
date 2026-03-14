/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.service.defaultpages;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.data.widget.widgettype.appwidgettype.AppWidgetTypeRepository;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.PageFactory;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.PageLayoutType;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.Widget;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetFactory;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.AppWidgetType;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.DefinedWidgetType;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 14.05.20
 */
public abstract class DefaultPagesProvider {
    private final PageFactory mPageFactory;
    private final AppWidgetTypeRepository mAppWidgetTypeRepository;
    private final WidgetFactory mWidgetFactory;

    DefaultPagesProvider(PageFactory pageFactory, WidgetFactory widgetFactory,
                         AppWidgetTypeRepository appWidgetTypeRepository) {
        mPageFactory = pageFactory;
        mWidgetFactory = widgetFactory;
        mAppWidgetTypeRepository = appWidgetTypeRepository;
    }

    public ArrayList<Page> getDefaultPages() {
        GLog.d(getClass().getSimpleName(), "getDefaultPages()");
        PageLayoutType layoutType = getPageLayoutType();
        Page page = mPageFactory.create(layoutType);
        List<WidgetSize> widgetSizes = layoutType.getWidgetSizes();
        List<AppWidgetType> appWidgetTypes = getWidgetTypes();
        for (int widgetIndex = 0; widgetIndex < layoutType.getWidgetsCount(); widgetIndex++) {
            WidgetSize size = widgetSizes.get(widgetIndex);
            AppWidgetType type = widgetIndex < appWidgetTypes.size()
                    ? appWidgetTypes.get(widgetIndex) : getAddWidgetType();
            Widget widget = mWidgetFactory.create(widgetIndex, size, type);
            page.insertWidget(widget);
        }

        ArrayList<Page> result = new ArrayList<>();
        result.add(page);
        return result;
    }

    protected abstract PageLayoutType getPageLayoutType();

    private List<AppWidgetType> getWidgetTypes() {
        GLog.d(getClass().getSimpleName(), "getWidgetTypes()");
        List<AppWidgetType> availableWidgets = getAvailableWidgetTypes();

        // filter by types with navi
        List<DefinedWidgetType> widgetTypesWithNavi = getWidgetTypesWithNavi();
        List<AppWidgetType> filteredWidgetTypes = filter(availableWidgets, widgetTypesWithNavi);

        // get default types
        if (filteredWidgetTypes.size() != widgetTypesWithNavi.size()) {
            List<DefinedWidgetType> widgetTypesFallback = getWidgetTypesFallback();
            filteredWidgetTypes = filter(availableWidgets, widgetTypesFallback);
        }
        return filteredWidgetTypes;
    }

    private List<AppWidgetType> filter(List<AppWidgetType> appWidgetTypes,
                                       List<DefinedWidgetType> definedWidgetTypes) {
        List<AppWidgetType> resultWidgetTypes = new ArrayList<>();
        for (DefinedWidgetType definedWidgetType : definedWidgetTypes) {
            String definedTypeName = definedWidgetType.toString();
            for (AppWidgetType appWidgetType : appWidgetTypes) {
                String widgetTypeName = appWidgetType.getName();
                if (definedTypeName.equals(widgetTypeName)) {
                    resultWidgetTypes.add(appWidgetType);
                    break;
                }
            }
        }
        return resultWidgetTypes;
    }

    private List<AppWidgetType> getAvailableWidgetTypes() {
        return mAppWidgetTypeRepository.getAppWidgetTypes();
    }

    protected abstract List<DefinedWidgetType> getWidgetTypesWithNavi();

    protected abstract List<DefinedWidgetType> getWidgetTypesFallback();

    private AppWidgetType getAddWidgetType() {
        //noinspection OptionalGetWithoutIsPresent
        return getAvailableWidgetTypes().stream()
                .filter(appWidgetType -> appWidgetType.getName()
                        .equals(DefinedWidgetType.ADD_WIDGET.toString()))
                .findFirst()
                .get();
    }
}
