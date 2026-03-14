/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.PageFactory;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.IdGeneratorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget.WidgetFactoryProvider;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class PageFactoryProvider extends ProviderWeakReference<PageFactory> {
    private final IdGeneratorProvider mIdGeneratorProvider;
    private final WidgetFactoryProvider mWidgetFactoryProvider;

    public PageFactoryProvider(IdGeneratorProvider idGeneratorProvider,
                               WidgetFactoryProvider widgetFactoryProvider) {
        mWidgetFactoryProvider = widgetFactoryProvider;
        mIdGeneratorProvider = idGeneratorProvider;
    }

    @Override
    protected PageFactory create() {
        return new PageFactory(mIdGeneratorProvider.get(), mWidgetFactoryProvider.get());
    }
}
