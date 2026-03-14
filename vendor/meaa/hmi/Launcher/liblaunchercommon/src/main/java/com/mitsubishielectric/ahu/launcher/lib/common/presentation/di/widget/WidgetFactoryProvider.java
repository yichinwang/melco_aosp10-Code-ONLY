/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget;


import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetFactory;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.IdGeneratorProvider;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class WidgetFactoryProvider extends ProviderWeakReference<WidgetFactory> {
    private final IdGeneratorProvider mIdGeneratorProvider;
    private final SystemWidgetManagerProvider mSystemWidgetManagerProvider;

    public WidgetFactoryProvider(IdGeneratorProvider idGeneratorProvider,
                                 SystemWidgetManagerProvider systemWidgetManagerProvider) {
        mIdGeneratorProvider = idGeneratorProvider;
        mSystemWidgetManagerProvider = systemWidgetManagerProvider;
    }

    @Override
    protected WidgetFactory create() {
        return new WidgetFactory(mIdGeneratorProvider.get(), mSystemWidgetManagerProvider.get()
        );
    }
}
