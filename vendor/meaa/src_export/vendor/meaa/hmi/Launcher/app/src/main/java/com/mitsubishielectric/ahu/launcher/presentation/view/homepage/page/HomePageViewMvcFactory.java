/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.homepage.page;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.PageLayoutType;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetFactory;
import com.mitsubishielectric.ahu.launcher.presentation.view.homepage.widget.WidgetFragmentFactory;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 15.04.20
 */
public final class HomePageViewMvcFactory {

    public static HomePageViewMvc build(@NonNull final PageLayoutType layoutType,
                                        @NonNull final LayoutInflater inflater,
                                        @Nullable ViewGroup parent, WidgetFactory widgetFactory,
                                        WidgetFragmentFactory widgetFragmentFactory) {
        switch (layoutType) {
            default:
            case LAYOUT_UNDEFINED:
            case LAYOUT_50x50:
                return new HomePageViewMvc50X50(inflater, parent, widgetFactory,
                        widgetFragmentFactory);
            case LAYOUT_33x33x33:
                return new HomePageViewMvc33X33X33(inflater, parent, widgetFactory,
                        widgetFragmentFactory);
            case LAYOUT_50x25x25:
                return new HomePageViewMvc50X25X25(inflater, parent, widgetFactory,
                        widgetFragmentFactory);
            case LAYOUT_25x25x50:
                return new HomePageViewMvc25X25X50(inflater, parent, widgetFactory,
                        widgetFragmentFactory);
            case LAYOUT_25x25x25x25:
                return new HomePageViewMvc25X25X25X25(inflater, parent, widgetFactory,
                        widgetFragmentFactory);
        }
    }
}
