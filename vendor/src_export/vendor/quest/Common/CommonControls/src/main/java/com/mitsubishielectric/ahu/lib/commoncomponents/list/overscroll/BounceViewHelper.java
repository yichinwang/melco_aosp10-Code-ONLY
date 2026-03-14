/**
 * @file BounceViewHelper.java
 * @brief This file contains implementation of BounceViewHelper class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Jinu J
 */

package com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll;

import static com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants.TAG;

import android.util.Log;
import android.widget.AbsListView;
import android.widget.ScrollView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.ViewPager;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class contains implementation of for BounceViewHelper class
 */
public final class BounceViewHelper {

    private BounceViewHelper() {
    }

    /**
     * @brief Method to set bounce effect to the recycler view.
     * @param recyclerView : recycler view to add bounce effect.
     */
    public static void addRecyclerView(RecyclerView recyclerView) {
        addRecyclerView(recyclerView, true);
    }

    /**
     * @brief Method to set bounce effect to the recycler view.
     * @param recyclerView : recycler view to add bounce effect.
     * @param enableTouchListener : enables internal touch event listener.
     * @return BounceViewListener : for writing own touch states.
     */
    public static BounceViewListener addRecyclerView(RecyclerView recyclerView,
                                                     boolean enableTouchListener) {
        int orientation = BounceEffect.Orientation.VERTICAL;
        if (recyclerView != null) {
            final RecyclerView.LayoutManager layoutManager = recyclerView.getLayoutManager();
            if (layoutManager instanceof LinearLayoutManager) {
                orientation = ((LinearLayoutManager) layoutManager).getOrientation();
                if (orientation == LinearLayoutManager.HORIZONTAL) {
                    orientation = BounceEffect.Orientation.HORIZONTAL;
                } else {
                    orientation = BounceEffect.Orientation.VERTICAL;
                }
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, "recyclerView is null");
        }
        return new BounceEffect(orientation, recyclerView, enableTouchListener);
    }

    /**
     * @brief Method to set bounce effect to the view pager.
     * @param viewPager : view pager to add bounce effect.
     */
    public static void addViewPager(ViewPager viewPager) {
        addViewPager(viewPager, true);
    }

    /**
     * @brief Method to set bounce effect to the view pager.
     * @param viewPager : view pager to add bounce effect.
     * @param enableTouchListener : enables internal touch event listener.
     * @return BounceViewListener : for writing own touch states.
     */
    public static BounceViewListener addViewPager(ViewPager viewPager,
                                                  boolean enableTouchListener) {
        return new BounceEffect(BounceEffect.Orientation.HORIZONTAL, viewPager, enableTouchListener);
    }

    /**
     * @brief Method to set bounce effect to the list view.
     * @param listView : list view to add bounce effect.
     */
    public static void addListVew(AbsListView listView) {
        addListVew(listView, true);
    }

    /**
     * @brief Method to set bounce effect to the list view.
     * @param listView : list view to add bounce effect.
     * @param enableTouchListener : enables internal touch event listener.
     * @return BounceViewListener : for writing own touch states.
     */
    public static BounceViewListener addListVew(AbsListView listView,
                                                boolean enableTouchListener) {
        return new BounceEffect(BounceEffect.Orientation.VERTICAL, listView, enableTouchListener);
    }

    /**
     * @brief Method to set bounce effect to the scroll view.
     * @param scrollView : scroll view to add bounce effect.
     * @param enableTouchListener : enables internal touch event listener.
     * @return BounceViewListener : for writing own touch states.
     */
    public static BounceViewListener addScrollView(ScrollView scrollView,
                                                   boolean enableTouchListener) {
        return new BounceEffect(BounceEffect.Orientation.VERTICAL, scrollView, enableTouchListener);
    }

    /**
     * @brief Method to set bounce effect to the scroll view.
     * @param scrollView : scroll view to add bounce effect.
     * @return BounceViewListener : for writing own touch states.
     */
    public static BounceViewListener addScrollView(ScrollView scrollView) {
        return new BounceEffect(BounceEffect.Orientation.VERTICAL, scrollView, true);
    }
}
