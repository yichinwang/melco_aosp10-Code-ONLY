/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */


package com.android.systemui.service.statusbar.view;

import com.android.systemui.service.statusbar.Constants;
import com.google.android.material.tabs.TabLayout;

import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.graphics.drawable.Drawable;

import androidx.recyclerview.widget.RecyclerView;

import com.android.systemui.R;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.Objects;

/**
 * Created by Artem Zaiats (artem.zaiats@globallogic.com)
 */

public class TabLayoutViewHandler {

    public static final String TAG = TabLayoutViewHandler.class.getSimpleName();
    private final TabLayout mTabLayout;
    private final RecyclerView mRecyclerView;
    private final int mMaxShowItem;

    public TabLayoutViewHandler(View view, RecyclerView recyclerView, int maxShowItem) {
        mRecyclerView = recyclerView;
        mTabLayout = view.findViewById(R.id.shortcuts_tab_layout);
        mMaxShowItem = maxShowItem;
    }

    public void updatePagination() {
        int tabCount = getTabCount();
        updateTabs(tabCount);
        String displayType = mRecyclerView.getResources().getString(R.string.display_type);
        if (TextUtils.equals(displayType, Constants.DISPLAY_TYPE_7_INCH)) {
            mTabLayout.setVisibility(View.GONE);
        } else {
            mTabLayout.setVisibility(tabCount == 1 ? View.INVISIBLE : View.VISIBLE);
        }

        if (tabCount > 1) {
            for (int i = 0; i < tabCount; i++) {
                TabLayout.Tab tab = mTabLayout.getTabAt(i);
                if (tab != null) {
                    setTabIcon(tab, tabCount, i);
                    setTabPadding(tab, i);
                    setTabDisabled(tab);
                }
            }
        }
    }

    public int getTabCount() {
        int mTabsCount = 1; //default tab count
        int shortcutsCount = mRecyclerView.getAdapter().getItemCount();
        GLog.d(TAG, "shortcutsCount: " + shortcutsCount);
        for (int i = 1; i <= shortcutsCount; i++) {
            if (i % (mMaxShowItem + 1) == 0) {
                mTabsCount++;
            }
        }
        GLog.d(TAG, "getTabCount(): " + mTabsCount);
        return mTabsCount;
    }

    private void updateTabs(int tabCount) {
        if (mTabLayout.getTabCount() != 0) {
            mTabLayout.removeAllTabs();
        }
        for (int i = 0; i < tabCount; i++) {
            mTabLayout.addTab(mTabLayout.newTab());
        }
    }


    private void setTabIcon(TabLayout.Tab tab, int tabCount, int currentIndex) {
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
                                .getDimensionPixelSize(R.dimen.expanded_shortcut_space_between_pagination);
                viewParent.setPaddingRelative(padding, 0, 0, 0);
            }
        }
    }

    private void setTabDisabled(TabLayout.Tab tab) {
        View view = tab.getCustomView();
        if (view != null) {
            ViewGroup viewParent = (ViewGroup) view.getParent();
            viewParent.setEnabled(false);
        }
    }

}
