/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.homepage.page;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.mitsubishielectric.ahu.launcher.R;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.PageLayoutType;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetFactory;
import com.mitsubishielectric.ahu.launcher.presentation.view.homepage.widget.WidgetFragmentFactory;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 14.03.20
 */
final class HomePageViewMvc25X25X25X25 extends HomePageViewMvcBase {

    private static final PageLayoutType LAYOUT_TYPE = PageLayoutType.LAYOUT_25x25x25x25;

    HomePageViewMvc25X25X25X25(@NonNull final LayoutInflater inflater, @Nullable ViewGroup parent,
                               WidgetFactory widgetFactory,
                               WidgetFragmentFactory widgetFragmentFactory) {
        super(inflater, parent, widgetFactory, widgetFragmentFactory, R.layout.fragment_home_page_25x25x25x25);
    }

    @Override
    protected View[] getViews() {
        View rootView = getRootView();
        return new View[]{
                rootView.findViewById(R.id.widget_wrapper_content_0),
                rootView.findViewById(R.id.widget_wrapper_content_1),
                rootView.findViewById(R.id.widget_wrapper_content_2),
                rootView.findViewById(R.id.widget_wrapper_content_3)
        };
    }

    @Override
    public PageLayoutType getLayoutType() {
        return LAYOUT_TYPE;
    }
}
