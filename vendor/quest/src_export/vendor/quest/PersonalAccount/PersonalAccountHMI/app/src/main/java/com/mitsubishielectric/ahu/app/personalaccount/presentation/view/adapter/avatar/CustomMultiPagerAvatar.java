/**
 * @file EditMenuItem.java
 * @brief Edit menu item object class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Fayaz Nizar
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.avatar;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import androidx.viewpager.widget.ViewPager;

/**
 * @brief This class extends ViewPager and disables scrolling behavior of viewpager
 */
public class CustomMultiPagerAvatar extends ViewPager {

    /**
     * parameter to enable and disable the MultiPager swipe
     */
    private boolean mMultiPagerSwipeEnabled;

    /**
     * @brief Constructor for CustomMultiPager
     * @param context : Pass the multipager fragment context.
     */
    public CustomMultiPagerAvatar(Context context) {
        super(context);
    }

    /**
     * @brief Constructor for CustomMultiPager
     * @param context : Pass the multipager fragment context.
     * @param attrs : The attributes of the XML tag that is inflating the view.
     */
    public CustomMultiPagerAvatar(Context context, AttributeSet attrs) {
        super(context, attrs);
        mMultiPagerSwipeEnabled = true;
    }

    /**
     * @brief : Setter for MultiPager swipe
     * @param mMultiPagerSwipeEnabled : true -Enable swipe, false otherwise
     */
    public void setMultiPagerSwipeEnabled(boolean mMultiPagerSwipeEnabled) {
        this.mMultiPagerSwipeEnabled = mMultiPagerSwipeEnabled;
    }

    /**
     * @brief : Getter for MultiPager swipe
     * @return boolean : MultiPager swipe status
     */
    public boolean getMultiPagerSwipeEnabled() {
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
        return mMultiPagerSwipeEnabled && super.onInterceptTouchEvent(event);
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
        return mMultiPagerSwipeEnabled && super.onTouchEvent(event);
    }
}
