/**
 * @file        RecyclerListItemClickListener.java
 * @brief       Class for Recycler List Item click Listener.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Gina Mathew
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter;

import android.content.Context;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;


/**
 * @brief Method to set click listener to recycler view
 */
public class RecyclerListItemClickListener implements RecyclerView.OnItemTouchListener {

    /**
     * Instance of click listener.
     */
    private OnItemClickListener mListener;

    /**
     * Instance of GestureDetector.
     */
    private GestureDetector mGestureDetector;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * @brief Method to implement Recycler List Click Listener
     * @param context : Context of current state of the application/object
     */
    public RecyclerListItemClickListener(Context context, OnItemClickListener listener) {
        mListener = listener;
        mGestureDetector = new GestureDetector(context, new GestureDetector
                .SimpleOnGestureListener() {
            @Override
            public boolean onSingleTapUp(MotionEvent e) {
                return true;
            }
        });
    }

    /**
     * @brief Method to intercept touch event.
     * @param view : Recycler view
     * @param motionEvent : Motion event
     * @return boolean : intercept touch event status
     */
    @Override
    public boolean onInterceptTouchEvent(RecyclerView view, MotionEvent motionEvent) {
        View childView = view.findChildViewUnder(motionEvent.getX(), motionEvent.getY());
        if (childView != null && mListener != null
                && mGestureDetector.onTouchEvent(motionEvent)) {
            // Check and disable touch in list item.
            boolean isClickable = childView.isClickable();
            mLogUtility.info(LogUtilityConstants.RECYCLER_LIST_CLICK_LISTENER_IS_CLICKABLE, isClickable);
            if (isClickable) {
                mListener.onItemClick(childView, view.getChildAdapterPosition(childView));
            } else {
                mLogUtility.info(LogUtilityConstants.RECYCLER_LIST_ITEM_ON_INTERCEPT_TCH_EVENT_VIEW_NOT_CLICKABLE);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.RECYCLER_LIST_ITEM_ON_INTERCEPT_TCH_EVENT_NULL);
        }
        return false;
    }

    /**
     * @brief Method to identify touch event.
     * @param view : Recycler view
     * @param motionEvent : Motion event
     */
    @Override
    public void onTouchEvent(RecyclerView view, MotionEvent motionEvent) {
        // Do nothing
    }

    /**
     * @brief Method to disallow intercept touch event
     * @param disallowIntercept : bool to disallow intercept
     */
    @Override
    public void onRequestDisallowInterceptTouchEvent(boolean disallowIntercept) {
        // Do nothing
    }

    /**
     * @brief Interface for click listener.
     */
    public interface OnItemClickListener {
        void onItemClick(View view, int position);
    }
}
