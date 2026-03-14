/**
 * @file        CustomMultiPager.java
 * @brief       CustomMultiPager class for disabling multipager scrolling behavior
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jerin Jose
 */

package com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;

import androidx.viewpager.widget.ViewPager;

import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief This class extends ViewPager and disables scrolling behavior of viewpager
 */
public class CustomMultiPager extends ViewPager {

    /**
     * parameter to enable and disable the MultiPager swipe
     */
    private boolean mMultiPagerSwipeEnabled;

    /**
     * Instance of ITabSelectedListener to notify tab status.
     */
    private TabView.ITabSelectedListener mTabSelectedListener;

    /**
     * @brief Constructor for CustomMultiPager
     * @param context : Pass the multipager fragment context.
     */
    public CustomMultiPager(Context context) {
        super(context);
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Constructor for CustomMultiPager
     * @param context : Pass the multipager fragment context.
     * @param attrs : The attributes of the XML tag that is inflating the view.
     */
    public CustomMultiPager(Context context, AttributeSet attrs) {
        super(context, attrs);
        mMultiPagerSwipeEnabled = true;
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief : Setter for MultiPager swipe
     * @param mMultiPagerSwipeEnabled : true -Enable swipe, false otherwise
     */
    public void setMultiPagerSwipeEnabled(boolean mMultiPagerSwipeEnabled) {
        TraceLog.entryLog();
        this.mMultiPagerSwipeEnabled = mMultiPagerSwipeEnabled;
        TraceLog.exitLog();
    }

    /**
     * @brief : Getter for MultiPager swipe
     * @return boolean : MultiPager swipe status
     */
    public boolean getMultiPagerSwipeEnabled() {
        TraceLog.entryLog();
        return mMultiPagerSwipeEnabled;
    }

    /**
     * @brief this method to intercept all touch screen motion events.
     *        Overrides base method to block scrolling behaviour.
     *        This allows you to watch events as they are dispatched to your children, and
     *        take ownership of the current gesture at any point.
     * @param event : The motion event being dispatched down the hierarchy.
     * @return boolean : true to steal motion events from the children and have
     *         them dispatched to this MultiPager through onTouchEvent().
     *         false for avoiding receiving further onInterceptTouchEvent()
     */
    @Override
    public boolean onInterceptTouchEvent(MotionEvent event) {
        // Never allow swiping to switch between pages
        TraceLog.entryLog();
        boolean flag = true;
        try {
            flag = mMultiPagerSwipeEnabled && super.onInterceptTouchEvent(event);
        } catch (IllegalArgumentException ex) {
            TraceLog.exceptionLog(CommonControlConstants.TAG, ex);
        }
        return flag;
    }

    /**
     * @brief this method handles scrolling behaviour of multipager.
     *        Overrides base method to block scrolling behaviour.
     * @param event : The motion event being dispatched down the hierarchy.
     * @return boolean : true  for receiving further touch events,
     *         false for avoiding receiving further onTouchEvent()
     */
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        // Never allow swiping to switch between pages
        TraceLog.entryLog();
        try {
            return mMultiPagerSwipeEnabled && super.onTouchEvent(event);
        } catch (Exception e) {
            TraceLog.exceptionLog(CommonControlConstants.TAG, e);
        }
        return true;
    }

    /**
     * @brief : This method will be invoked when a tab in the MultiPager is clicked.
     * @param tabPosition : Position of the selected Tab
     * @param tabStatus : Status of the tab. tabStatus - True, enabled Else false.
     */
    public void onTabClicked(int tabPosition, final boolean tabStatus) {
        TraceLog.entryLog();
        if (null != mTabSelectedListener) {
            mTabSelectedListener.onTabClicked(tabPosition, tabStatus);
        }
    }

    /**
     * @brief : This method will be invoked when a tab in the MultiPager is clicked.
     * @param tab : Tabview on which click event happened
     * @param tabPosition : Position of the selected Tab
     * @param tabStatus : Status of the tab. tabStatus - True, enabled Else false.
     */
    public void onTabClicked(TabItemView tab, int tabPosition, final boolean tabStatus) {
        TraceLog.entryLog();
        if (null != mTabSelectedListener && null != tab) {
            mTabSelectedListener.onTabClicked(tab, tabPosition, tabStatus);
        }
    }

    /**
     * Listener for MultiPager tabView.
     * @param listener : listener for getting call back for different action on Tabview like
     *                   click, select etc.
     */
    public void addOnTabSelectedListener(TabView.ITabSelectedListener listener) {
        if (listener != null && mTabSelectedListener != listener) {
            mTabSelectedListener = listener;
        }
    }

    /**
     * @brief : This method will be called when a page in the view pager start swiping.
     * @param position : Currently selected page position.
     */
    public void onPageSwipeInitiated(int position) {
        TraceLog.entryLog();
        if (null != mTabSelectedListener) {
            mTabSelectedListener.onPageSwipeInitiated(position);
        }
    }

    /**
     * @brief : This method will be invoked when a tab in the MultiPager is touched.
     * @param tabPosition : Position of the selected Tab
     * @param tabStatus : Status of the tab. tabStatus - True, enabled Else false.
     */
    public void onTabTouched(TabItemView tab, int tabPosition, final boolean tabStatus) {
        TraceLog.entryLog();
        if (null != mTabSelectedListener) {
            mTabSelectedListener.onTabTouched(tab, tabPosition, tabStatus);
        }
    }
}
