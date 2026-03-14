/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.pageslist;

import android.content.Context;
import android.graphics.drawable.Drawable;
import com.google.android.material.tabs.TabLayout;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import com.mitsubishielectric.ahu.launcher.R;

import java.util.Objects;

/*
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

final class TabLayoutViewHandler {
    private TabLayout mTabLayout;
    private Context mContext;
    private boolean mIsAddManagePageToPagesList;

    TabLayoutViewHandler(View view) {
        initialize(view);
    }

    private void initialize(View view) {
        mTabLayout = view.findViewById(R.id.home_tab_layout);
        mContext = mTabLayout.getContext();
        mIsAddManagePageToPagesList = mContext.getResources().getBoolean(R.bool.add_manage_page_to_list_of_pages);
    }

    void updatePagination() {
        int tabCount = mTabLayout.getTabCount();
        mTabLayout.setVisibility(tabCount == 1 ? View.INVISIBLE : View.VISIBLE);

        if (tabCount > 1) {
            for (int i = 0; i < tabCount; i++) {
                TabLayout.Tab tab = mTabLayout.getTabAt(i);
                if (tab != null) {
                    setTabIcon(tab, tabCount, i);
                    setTabPadding(tab, i);
                    setTabEnable(tabCount, tab, i);
                }
            }
        }
    }

    private void setTabIcon(TabLayout.Tab tab, int tabCount, int currentIndex) {
        if (tab != null) {

            int iconResourceId = currentIndex == tabCount - 1 && mIsAddManagePageToPagesList ?
                    hmi.common.resources.R.drawable.pagination_plus_bg :
                    hmi.common.resources.R.drawable.pagination_dot_bg;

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
                                .getDimensionPixelSize(R.dimen.pages_list_space_between_pagination);
                viewParent.setPaddingRelative(padding, 0, 0, 0);
            }
        }
    }

    private void setTabEnable(int tabCount, TabLayout.Tab tab, int currentIndex) {
        View view = tab.getCustomView();
        if (view != null) {
            ViewGroup viewParent = (ViewGroup) view.getParent();

            boolean isLastPageIsAddPage = currentIndex == tabCount - 1 && mIsAddManagePageToPagesList;
//            for click enable only ManagePage (7", 10.1"P, 10.25" screens)
            viewParent.setEnabled(isLastPageIsAddPage);
        }
    }
}
