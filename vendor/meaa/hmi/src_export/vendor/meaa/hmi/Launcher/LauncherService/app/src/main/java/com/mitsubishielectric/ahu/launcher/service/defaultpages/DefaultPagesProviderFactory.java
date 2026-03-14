/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.service.defaultpages;

import com.mitsubishielectric.ahu.launcher.lib.common.data.widget.widgettype.appwidgettype.AppWidgetTypeRepository;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.PageFactory;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetFactory;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.ScreenDiagonal;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 08.04.20
 */
public class DefaultPagesProviderFactory {
    private final PageFactory mPageFactory;
    private final WidgetFactory mWidgetFactory;
    private final AppWidgetTypeRepository mAppWidgetTypeRepository;

    public DefaultPagesProviderFactory(PageFactory pageFactory, WidgetFactory widgetFactory,
                                       AppWidgetTypeRepository appWidgetTypeRepository) {
        mPageFactory = pageFactory;
        mWidgetFactory = widgetFactory;
        mAppWidgetTypeRepository = appWidgetTypeRepository;
    }

    public final DefaultPagesProvider create() {
        switch (ScreenDiagonal.getInstance()) {
            case L_8_4:
                return new DefaultPagesProvider_8_4(mPageFactory, mWidgetFactory,
                        mAppWidgetTypeRepository);
            case L_10_1:
                return new DefaultPagesProvider_10_1L(mPageFactory, mWidgetFactory,
                        mAppWidgetTypeRepository);
            case P_10_1:
                return new DefaultPagesProvider_10_1P(mPageFactory, mWidgetFactory,
                        mAppWidgetTypeRepository);
            case L_10_25:
                return new DefaultPagesProvider_10_25(mPageFactory, mWidgetFactory,
                        mAppWidgetTypeRepository);
            default:
            case L_7:
                return new DefaultPagesProvider_7(mPageFactory, mWidgetFactory,
                        mAppWidgetTypeRepository);
        }
    }
}
