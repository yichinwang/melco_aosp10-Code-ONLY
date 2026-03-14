/**
 * @file      WidgetSpacingDecorator.java
 * @brief     Decoration class to draw separator recycler view items
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Aju P
 */

package com.mitsubishielectric.ahu.app.phone;

import android.graphics.Rect;
import android.text.TextUtils;
import android.view.View;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Locale;

/**
 * @brief  Decoration class to draw grid separator recycler view items
 */
public class WidgetSpacingDecorator extends RecyclerView.ItemDecoration {

    /**
     * Instance of gridlayout mananger
     */
    private GridLayoutManager mLayoutManager;

    /**
     * Instance to store the horizontal spacing value
     */
    private int mHorizontalSpace = PhoneConstants.DEFAULT_INDEX_ZERO;

    /**
     * Instance to store the vertical spacing value
     */
    private int mVerticalSpace = PhoneConstants.DEFAULT_INDEX_ZERO;

    /**
     *Instance of Cyclic Log
     */
    private LogUtility mLogUtility;

    /**
     *Instance to store current language is RTL or not
     */
    private boolean mIsRightToLeft;

    /**
     * @@brief  constructor
     * @param verticalSpace : vertical spacing for the cell
     * @param horizontalSpace : horizontal spacing for the cell
     */
    public WidgetSpacingDecorator(int verticalSpace, int horizontalSpace) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

        mHorizontalSpace = horizontalSpace;
        mVerticalSpace = verticalSpace;

        mIsRightToLeft = TextUtils.getLayoutDirectionFromLocale(Locale.getDefault())
                == ViewCompat.LAYOUT_DIRECTION_RTL;
        mLogUtility.info(PhoneHmiLogIds.WGSID_IS_RIGHT_TO_LEFT, mIsRightToLeft);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set offsets for separator views
     * @param outRect : Rectangle containing view dimensions.
     * @param view  :  view to be drawn.
     * @param parent : recycler view parent.
     * @param state : recycler view state.
     */
    @Override
    public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
        mLogUtility.info(PhoneHmiLogIds.WGSID_GETITEMOFFESTS_ENTRY);
        if (mLayoutManager == null) {
            mLayoutManager = (GridLayoutManager) parent.getLayoutManager();
        }
        int itemPos = parent.getChildAdapterPosition(view);
        int size = mLayoutManager.getSpanSizeLookup().getSpanSize(itemPos);
        int count = mLayoutManager.getSpanCount();
        int column = mLayoutManager.getSpanSizeLookup().getSpanIndex(itemPos, count);

        if (mIsRightToLeft) { // adjusting margins for RTL languages
            outRect.right = column * mHorizontalSpace / count;
            outRect.left = mHorizontalSpace - (column + size) * mHorizontalSpace / count;
        } else {
            outRect.left = column * mHorizontalSpace / count;
            outRect.right = mHorizontalSpace - (column + size) * mHorizontalSpace / count;
        }
        boolean isFirstRowItem = mLayoutManager.getSpanSizeLookup().getSpanGroupIndex(itemPos,
                count) == PhoneConstants.DEFAULT_INDEX_ZERO;
        outRect.top = isFirstRowItem ? PhoneConstants.DEFAULT_INDEX_ZERO : mVerticalSpace;
    }
}




