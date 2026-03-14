/*
 * COPYRIGHT (c) 2021. MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.demo.ui.main;

import android.content.Context;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.annotation.StringRes;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentStatePagerAdapter;

import com.mitsubishielectric.ahu.efw.cms.demo.R;
import com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.MainMenuTabItem;

import java.util.HashMap;
import java.util.Map;

/**
 * A [FragmentPagerAdapter] that returns a fragment corresponding to one of the
 * sections/tabs/pages.
 */
public class SectionsPagerAdapter extends FragmentStatePagerAdapter {


    private final Map<Integer, com.mitsubishielectric.ahu.efw.cms.demo.ui.main.PlaceholderFragment>
            mTabs = new HashMap<>();

    @StringRes
    private static final int[] TAB_TITLES = new int[]{
            R.string.tab_dev_info,
            R.string.tab_general_api,
            R.string.tab_wifi_api,
            R.string.tab_bt_api,
            R.string.tab_usb_api,
            };
    private static final int TAB_MAIN_NUMBER = TAB_TITLES.length;
    private final Context mContext;

    public SectionsPagerAdapter(Context context, FragmentManager fm) {
        super(fm);
        mContext = context;
    }

    @Override
    @NonNull
    public Fragment getItem(int position) {
        mTabs.computeIfAbsent(position,
         i -> com.mitsubishielectric.ahu.efw.cms.demo.ui.main.PlaceholderFragment.newInstance(position));
        return mTabs.get(position);
    }

    @NonNull
    public MainMenuTabItem getAsMainMenuTabItem(int position) {
        return ((com.mitsubishielectric.ahu.efw.cms.demo.ui.main.PlaceholderFragment)getItem(position)).getMainMenuTabItem();
    }

    @Nullable
    @Override
    public CharSequence getPageTitle(int position) {
        return mContext.getResources().getString(TAB_TITLES[position]);
    }

    @Override
    public int getCount() {
        return TAB_MAIN_NUMBER;
    }
}
