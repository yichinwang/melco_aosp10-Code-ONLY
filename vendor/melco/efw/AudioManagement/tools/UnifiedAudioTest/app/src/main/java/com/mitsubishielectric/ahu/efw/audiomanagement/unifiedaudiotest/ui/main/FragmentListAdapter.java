package com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.ui.main;


import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentPagerAdapter;

public class FragmentListAdapter extends FragmentPagerAdapter {

    private PageFragment[] mFragments;

    public FragmentListAdapter(FragmentManager fm, @NonNull PageFragment... fragments) {
        super(fm);
        mFragments = fragments;
    }

    @Override
    public Fragment getItem(int position) {
        return mFragments[position];
    }

    @Nullable
    @Override
    public CharSequence getPageTitle(int position) {
        return mFragments[position].getTitle();
    }

    @Override
    public int getCount() {
        return mFragments.length;
    }
}
