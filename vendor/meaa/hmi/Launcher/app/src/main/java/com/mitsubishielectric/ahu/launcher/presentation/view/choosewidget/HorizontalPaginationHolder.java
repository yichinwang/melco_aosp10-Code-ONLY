/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.choosewidget;

import android.graphics.drawable.Drawable;
import com.google.android.material.tabs.TabLayout;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import com.mitsubishielectric.ahu.launcher.R;

import java.util.Objects;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com> on 13/05/20.
 */
class HorizontalPaginationHolder {
    private TabLayout mTabLayout;

    HorizontalPaginationHolder(View view, int pageCount) {
        mTabLayout = view.findViewById(R.id.choose_widget_pagination);
        addTabs(pageCount);
    }

    void setSelected(int position) {
        TabLayout.Tab tab = mTabLayout.getTabAt(position);
        tab.select();
    }

    int getSelected() {
        return mTabLayout.getSelectedTabPosition();
    }

    void updatePaginationVisibility(boolean isListScrollable) {
        mTabLayout.setVisibility(isListScrollable ? View.VISIBLE : View.GONE);
    }

    void setPageIndicators() {
        for (int i = 0; i < mTabLayout.getTabCount(); i++) {
            TabLayout.Tab tab = mTabLayout.getTabAt(i);
            if (tab != null) {
                setTabIcon(tab);
                setTabPadding(tab, i);
                setTabDisabled(tab);
            }
        }
    }

    private void addTabs(int pageCount) {
        for (int i = 0; i < pageCount; i++) {
            mTabLayout.addTab(mTabLayout.newTab());
        }
    }

    private void setTabIcon(TabLayout.Tab tab) {
        if (tab != null) {
            int iconResourceId = hmi.common.resources.R.drawable.pagination_dot_bg;
            setIconView(tab, iconResourceId);
        }
    }

    private void setIconView(TabLayout.Tab tab, int drawableId) {
        tab.setCustomView(R.layout.item_pagination);
        ImageView imageView = Objects.requireNonNull(tab.getCustomView()).findViewById(R.id.icon);
        Drawable drawable = mTabLayout.getContext().getDrawable(drawableId);
        imageView.setImageDrawable(drawable);
    }

    private void setTabPadding(TabLayout.Tab tab, int currentIndex) {
        View view = tab.getCustomView();
        if (view != null) {
            ViewGroup viewParent = (ViewGroup) view.getParent();
            if (currentIndex != 0) {
                int padding =
                        view.getContext().getResources()
                                .getDimensionPixelSize(R.dimen.home_choose_widget_page_list_pagination_space_between_items);
                viewParent.setPaddingRelative(padding, 0, 0, 0);
            }
        }
    }

    private void setTabDisabled(TabLayout.Tab tab) {
        View view = tab.getCustomView();
        ViewGroup viewParent = (ViewGroup) view.getParent();
        viewParent.setEnabled(false);
    }
}
