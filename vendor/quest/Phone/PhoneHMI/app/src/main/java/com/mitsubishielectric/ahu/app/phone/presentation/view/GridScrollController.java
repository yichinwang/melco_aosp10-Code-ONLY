/**
 * @file      GridScrollController.java
 * @brief Class used to Sroll the parent recyclerview while drag the viewholder list element in
 * child recyclerview
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Saji S A
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.graphics.Rect;
import android.util.Log;
import android.view.View;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class used to Sroll the parent recyclerview while drag the viewholder list
 *        element in child recyclerview.
 */
public class GridScrollController {
    /**
     * Instance of parent RecyclerView.
     */
    private RecyclerView mParentRecyclerView;

    /**
     * Variable to store the element height.
     */
    private int mListHeight = 450;

    /**
     * Variable to store the Rect of viewHolder in child recyclerView .
     */
    private Rect mRectChild;

    /**
     * Variable to store the Rect of Parent RecyclerView .
     */
    private  Rect mRectParent;


    /**
     * Variable to store the column count .
     */
    private  int  mColumnCount = PhoneHmiConstants.DEFAULT_INDEX_THREE;

    /**
     * @brief Constructor of the GridScrollController class.
     * @param parent : Instance of parent recyclerView .
     */
    public GridScrollController(RecyclerView parent) {
        TraceLog.entryLog();
        this.mParentRecyclerView = parent;
        TraceLog.exitLog();
    }

    /**
     * @breif Method will trigger while list element highlighted by tune nobe.
     * @param view : highlighted view holder.
     */
    public void tuneNobeSelected(View view) {
        TraceLog.entryLog();
        scrollParent(view);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to scroll the parent recyclerView while child viewHolder highlight by
     *        tune nobe occurs.
     * @param view : Instance of selected viewHolder in child recyclerView .
     */
    private void scrollParent(View view) {
        TraceLog.entryLog();
        mRectChild = new Rect();
        view.getGlobalVisibleRect(mRectChild);
        mRectParent = new Rect();
        mParentRecyclerView.getGlobalVisibleRect(mRectParent);
        if (mRectChild.bottom >= mRectParent.bottom) {
            mParentRecyclerView.post(new Runnable() {
                @Override
                public void run() {
                    mParentRecyclerView.smoothScrollBy(PhoneHmiConstants.ContactsDefaultItemCount
                            .ITEM_COUNT_ZERO, mListHeight);
                }
            });
        } else if (mRectChild.top <= mRectParent.top) {
            mParentRecyclerView.post(new Runnable() {
                @Override
                public void run() {
                    mParentRecyclerView.smoothScrollBy(PhoneHmiConstants.ContactsDefaultItemCount
                            .ITEM_COUNT_ZERO, -mListHeight);
                }
            });
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "child viewholder is not in top or bottom");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method will trigger, while viewHolder item moving inside the child recyclerView
     * @param recyclerView : Instance of child recyclerView .
     * @param viewHolder : Instance of maoving viewHolder in child recyclerView .
     * @param dY : The amount of vertical displacement caused by user's action
     */
    public void itemMoving(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder, float dY) {
        TraceLog.entryLog();
        scroll(recyclerView, viewHolder, dY);
        TraceLog.exitLog();
    }


    /**
     * @brief Method to scroll the parent recyclerView while child viewHolder movement occurs.
     * @param recyclerView : Instance of child recyclerView .
     * @param viewHolder : Instance of maoving viewHolder in child recyclerView .
     * @param dY : The amount of vertical displacement caused by user's action
     */
    private void scroll(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder, float dY) {
        TraceLog.entryLog();
        int numberOfElements = recyclerView.getAdapter().getItemCount();
        mRectChild = new Rect();
        viewHolder.itemView.getGlobalVisibleRect(mRectChild);
        mRectParent = new Rect();
        mParentRecyclerView.getGlobalVisibleRect(mRectParent);
        if (dY > PhoneHmiConstants.ContactsDefaultItemCount.ITEM_COUNT_ZERO) {
            //Scroll down
            //check selected view holder bottom reached to parent recyclerview's bottom
            //if reached check if it is in the last row of childrecyclerview  then no
            //need to scroll otherwise scroll to element height towards bottom
            if (mRectChild.bottom == mRectParent.bottom) {
                if ((numberOfElements - mColumnCount) > viewHolder.getAdapterPosition()) {
                    mParentRecyclerView.post(new Runnable() {
                        @Override
                        public void run() {
                            mParentRecyclerView.smoothScrollBy(PhoneHmiConstants.ContactsDefaultItemCount
                                    .ITEM_COUNT_ZERO, mListHeight);
                        }
                    });

                }
            }
        } else {
            //Scroll up
            //check selected view holder top reached to parent recyclerview's top
            //if reached check if it is in the first row of childrecyclerview  then no
            //need to scroll otherwise scroll to element height towards top
            if (mRectChild.top == mRectParent.top) {
                if ((viewHolder.getAdapterPosition() > (mColumnCount - PhoneHmiConstants.DEFAULT_INDEX_ONE))) {

                    mParentRecyclerView.post(new Runnable() {
                        @Override
                        public void run() {
                            mParentRecyclerView.smoothScrollBy(PhoneHmiConstants.ContactsDefaultItemCount
                                    .ITEM_COUNT_ZERO, -mListHeight);
                        }
                    });

                }
            }
        }
        TraceLog.exitLog();
    }


}
