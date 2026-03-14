/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.common.overscroll;

import androidx.viewpager.widget.ViewPager;
import android.view.View;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 22.05.20
 */
class BounceOverScrollDecoratorAdapter {

    private final ViewPager mViewPager;

    private int mLastPagerPosition;
    private float mLastPagerScrollOffset;

    BounceOverScrollDecoratorAdapter(final ViewPager viewPager) {
        mViewPager = viewPager;
        mViewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
                mLastPagerPosition = position;
                mLastPagerScrollOffset = positionOffset;
            }

            @Override
            public void onPageSelected(int position) {

            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });
        mLastPagerPosition = mViewPager.getCurrentItem();
        mLastPagerScrollOffset = 0F;
    }

    View getView() {
        return mViewPager;
    }

    boolean isInAbsoluteStart() {
        return mLastPagerPosition == 0 && mLastPagerScrollOffset == 0F;
    }

    boolean isInAbsoluteEnd() {
        if (mViewPager.getAdapter() == null) {
            return true;
        } else {
            return mLastPagerPosition == mViewPager.getAdapter().getCount() - 1 &&
                    mLastPagerScrollOffset == 0F;
        }
    }
}