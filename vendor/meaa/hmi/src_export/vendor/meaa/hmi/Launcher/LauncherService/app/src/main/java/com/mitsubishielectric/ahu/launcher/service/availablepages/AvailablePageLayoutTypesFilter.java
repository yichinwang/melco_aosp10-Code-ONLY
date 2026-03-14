/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.service.availablepages;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.PageFactory;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.PageLayoutType;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.interactor.CleanWidgetResourcesInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.Widget;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 01.05.20
 */
public class AvailablePageLayoutTypesFilter {
    private static final String TAG = AvailablePageLayoutTypesFilter.class.getSimpleName();
    private final PageFactory mPageFactory;
    private final CleanWidgetResourcesInteractor mCleanWidgetResourcesInteractor;
    private AvailablePageLayoutTypes mAvailablePageLayoutTypes;

    public AvailablePageLayoutTypesFilter(PageFactory pageFactory,
                                          CleanWidgetResourcesInteractor cleanWidgetResourcesInteractor) {
        mPageFactory = pageFactory;
        mCleanWidgetResourcesInteractor = cleanWidgetResourcesInteractor;
    }

    public List<Page> filter(List<Page> pages) {
        GLog.d(TAG, "filter()");
        List<Page> result = new ArrayList<>();
        mAvailablePageLayoutTypes = AvailablePageLayoutTypesFactory.build();
        EnumSet<PageLayoutType> availableLayoutTypes = mAvailablePageLayoutTypes.getAvailableTypes();

        GLog.d(TAG, "availableLayoutTypes = " + availableLayoutTypes.toString());

        for (Page page : pages) {
            if (availableLayoutTypes.contains(page.getLayoutType())) {
                result.add(page);
            } else {
                result.add(shrinkPage(page));
            }
        }

        return result;
    }

    private Page shrinkPage(Page page) {
        GLog.d(TAG, "shrinkPage()");
        String pageId = page.getId();
        PageLayoutType layoutType = mAvailablePageLayoutTypes.getLargestLayoutType();
        Page result = mPageFactory.create(pageId, layoutType);

        int widgetsCount = result.getLayoutType().getWidgetsCount();
        for (int widgetIndex = 0; widgetIndex < widgetsCount; widgetIndex++) {
            Widget oldWidget = page.getWidget(widgetIndex);
            result.insertWidget(oldWidget);
        }

        // Process removing widgets from the original page.
        // This may be required to free up resources like shortcuts in removed widgets.
        for (int i = widgetsCount; i < page.getLayoutType().getWidgetsCount(); i++) {
            Widget removedWidget = page.getWidget(i);
            mCleanWidgetResourcesInteractor.clean(removedWidget);
        }

        return result;
    }
}
