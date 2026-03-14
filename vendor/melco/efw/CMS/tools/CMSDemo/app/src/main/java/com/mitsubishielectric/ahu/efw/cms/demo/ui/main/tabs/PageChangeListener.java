/*
 * COPYRIGHT (c) 2021. MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs;

import android.support.v4.view.ViewPager;

import com.mitsubishielectric.ahu.efw.cms.demo.ui.main.SectionsPagerAdapter;

public class PageChangeListener implements
        ViewPager.OnPageChangeListener {

    private final SectionsPagerAdapter mSectionsPagerAdapter;

    public PageChangeListener(SectionsPagerAdapter adapter) {
        mSectionsPagerAdapter = adapter;
    }

    @Override
    public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
        // do nothing
    }

    @Override
    public void onPageSelected(int position) {
    }

    @Override
    public void onPageScrollStateChanged(int state) {
        // do nothing
    }
}
