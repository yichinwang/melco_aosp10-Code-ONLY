/**
 * @file      WidgetItemDecorator.java
 * @brief     Decoration class to draw separator recycler view items
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praseeda T
 */

package com.mitsubishielectric.ahu.app.phone;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.TypedValue;
import android.view.View;
import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief  Decoration class to draw separator recycler view items
 */
public class WidgetItemDecorator extends RecyclerView.ItemDecoration {

    /**
     * Instance of Paint
     */
    private final Paint mPaint;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogUtility;

    /**
     * @brief Create a decoration that draws a line in the given color and width between the items in the view.
     * @param context : a context to access the resources.
     * @param color   : the color of the separator to draw.
     * @param heightDp : the height of the separator in dp.
     */
    public WidgetItemDecorator(@NonNull Context context, @ColorInt int color, float heightDp) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mPaint = new Paint();
        mPaint.setColor(color);
        final float thickness = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP,
                heightDp, context.getResources().getDisplayMetrics());
        mPaint.setStrokeWidth(thickness);
    }

    /**
     * @brief Method to set offsets for separator views.
     * @param outRect : Rectangle containing view dimensions.
     * @param view  :  view to be drawn.
     * @param parent : recycler view parent.
     * @param state : recycler view state.
     */
    @Override
    public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
        if (view != null) {
            final RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) view.getLayoutParams();

            // we want to retrieve the position in the list
            final int position = params.getViewAdapterPosition();

            // and add a separator to any view but the last one
            if (position < state.getItemCount()) {
                // left, top, right, bottom
                outRect.set(PhoneHmiConstants.DEFAULT_INDEX_ZERO, PhoneHmiConstants.DEFAULT_INDEX_ZERO,
                        PhoneHmiConstants.DEFAULT_INDEX_ZERO, (int) mPaint.getStrokeWidth());
            } else {
                outRect.setEmpty(); // 0, 0, 0, 0
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.GET_ITEM_OFFSETS_VIEW_IS_NULL,
                    "WidgetItemDecorator_getItemOffsets view is null");
        }
    }

    /**
     * @brief Method to draw separator for recycler items.
     * @param c  :  canvas object.
     * @param parent : recycler view parent.
     * @param state : recycler view state.
     */
    @Override
    public void onDraw(Canvas c, RecyclerView parent, RecyclerView.State state) {
        // we set the stroke width before, so as to correctly draw the line we have to offset by width / 2
        final double offset = (int) (mPaint.getStrokeWidth() / PhoneHmiConstants.DEFAULT_FLOAT_TWO);

        // this will iterate over every visible view
        for (int i = PhoneHmiConstants.DEFAULT_INDEX_ZERO; i < parent.getChildCount(); i++) {
            // get the view
            if (parent.getChildAt(i) != null) {
                final View view = parent.getChildAt(i);
                final RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) view.getLayoutParams();

                // get the position
                final int position = params.getViewAdapterPosition();

                // and finally draw the separator
                if (position < state.getItemCount()) {
                    c.drawLine(view.getLeft(), (float) (view.getBottom() + offset), view.getRight(),
                            (float) (view.getBottom() + offset), mPaint);
                }
            } else {
                mLogUtility.warn(PhoneHmiLogIds.WID_OD_GET_ITEM_OFFSETS_VIEW_NULL);
            }
        }
    }
}

