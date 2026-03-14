/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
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
 * Created by Sergii Muzychuk (sergii.muzychuk@globallogic.com) on 11.09.19.
 */
final class HomePageViewMvc33X33X33 extends HomePageViewMvcBase {

    private static final PageLayoutType LAYOUT_TYPE = PageLayoutType.LAYOUT_33x33x33;

    HomePageViewMvc33X33X33(@NonNull final LayoutInflater inflater, @Nullable ViewGroup parent,
                            WidgetFactory widgetFactory,
                            WidgetFragmentFactory widgetFragmentFactory) {
        super(inflater, parent, widgetFactory, widgetFragmentFactory, R.layout.fragment_home_page_33x33x33);
    }

    @Override
    protected View[] getViews() {
        View rootView = getRootView();
        return new View[]{
                rootView.findViewById(R.id.widget_wrapper_content_0),
                rootView.findViewById(R.id.widget_wrapper_content_1),
                rootView.findViewById(R.id.widget_wrapper_content_2)
        };
    }

    @Override
    public PageLayoutType getLayoutType() {
        return LAYOUT_TYPE;
    }
}
