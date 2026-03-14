/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.IdGenerator;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetFactory;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.Widget;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class PageFactory {
    private final IdGenerator mIdGenerator;
    private final WidgetFactory mWidgetFactory;

    public PageFactory(IdGenerator idGenerator, WidgetFactory widgetFactory) {
        mIdGenerator = idGenerator;
        mWidgetFactory = widgetFactory;
    }

    public Page create(PageLayoutType pageLayoutType) {
        return createNewPage(mIdGenerator.generateId(), pageLayoutType);
    }

    public Page create(String pageId, PageLayoutType pageLayoutType) {
        return new Page(pageId, pageLayoutType);
    }

    private Page createNewPage(String pageId, PageLayoutType pageLayoutType) {
        Page result = new Page(pageId, pageLayoutType);
        initEmptyWidgets(result);
        return result;
    }

    private void initEmptyWidgets(Page page) {
        PageLayoutType layoutType = page.getLayoutType();

        for (int i = 0; i < layoutType.getWidgetsCount(); i++) {
            WidgetSize widgetSize = layoutType.getWidgetSizes().get(i);
            Widget widget = mWidgetFactory.createEmptyWidget(i, widgetSize);
            page.insertWidget(widget);
        }
    }
}
