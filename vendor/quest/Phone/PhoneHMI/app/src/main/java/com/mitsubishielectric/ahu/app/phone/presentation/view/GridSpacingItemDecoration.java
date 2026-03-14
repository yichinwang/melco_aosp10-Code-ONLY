/**
 * @author Saji S A
 * @file  GridSpacingItemDecoration.java
 * @brief Class used to add decoration to the views comes under the recyclerviw
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.graphics.Rect;
import android.util.Log;
import android.view.View;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.presentation.view.adapters.ContactListAdapterPortrait;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class used to add decoration to the views comes under the recyclerviw
 */
public class GridSpacingItemDecoration extends RecyclerView.ItemDecoration {

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility;

    /**
     * Variable to store the column count.
     */
    private int mSpanCount;

    /**
     * Variable to store the margin value.
     */
    private int mMarginZero = 0;

    /**
     * Variable to store the margin value.
     */
    private int mMarginThree = 3;

    /**
     * Variable to store the margin value.
     */
    private int mMarginSeven = 7;

    /**
     * Variable to store the margin value.
     */
    private int mMarginTen = 10;

    /**
     * @brief Constructor class.
     * @param spanCount : number of columns.
     */
    public GridSpacingItemDecoration(int spanCount) {
        TraceLog.entryLog();
        this.mSpanCount = spanCount;
        sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief Overriden method ,Retrieve any offsets for the given item..
     * @param outRect Rect to receive the output.
     * @param view    The child view to decorate
     * @param parent  RecyclerView this ItemDecoration is decorating
     * @param state   The current state of RecyclerView.
     */
    @Override
    public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
        TraceLog.entryLog();
        ContactListAdapterPortrait contactListAdapterPortrait = (ContactListAdapterPortrait) parent.getAdapter();
        int position = parent.getChildAdapterPosition(view); // item position
        if (contactListAdapterPortrait != null) {
            if (contactListAdapterPortrait.getItemViewType(position)
                    == PhoneHmiConstants.ContactsList.CONTACT_TYPE_FAVOURITES) {
                position = position - PhoneHmiConstants.DEFAULT_INDEX_TWO;
                int column = position % mSpanCount; // item column
                /*switch method to decide margin*/
                switch (column) {
                    case PhoneHmiConstants.DEFAULT_INDEX_ZERO:
                        outRect.left = mMarginZero;
                        outRect.right = mMarginSeven;
                        outRect.top = mMarginZero;
                        outRect.bottom = mMarginTen;
                        break;
                    case PhoneHmiConstants.DEFAULT_INDEX_ONE:
                        outRect.left = mMarginThree;
                        outRect.right = mMarginThree;
                        outRect.top = mMarginZero;
                        outRect.bottom = mMarginTen;
                        break;

                    case PhoneHmiConstants.DEFAULT_INDEX_TWO:
                        outRect.left = mMarginSeven;
                        outRect.right = mMarginZero;
                        outRect.top = mMarginZero;
                        outRect.bottom = mMarginTen;
                        break;
                    default:
                        break;
                }
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.GRID_SPACING_ITEM_CONTACTLIST_ADAPATER_NULL);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "getItemOffsets "
                    + "contactListAdapterPortrait null");
        }
        TraceLog.exitLog();
    }
}