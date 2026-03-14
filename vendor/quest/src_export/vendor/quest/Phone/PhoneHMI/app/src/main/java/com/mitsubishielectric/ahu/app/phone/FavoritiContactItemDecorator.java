/**
 * @file      FavoritiContactItemDecorator.java
 * @brief     Class used to align the favorite contact list items.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Saji S A
 */

package com.mitsubishielectric.ahu.app.phone;

import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class used to align the favorite contact list items.
 */
public class FavoritiContactItemDecorator extends RecyclerView.ItemDecoration {

    /**
     * Variable to store the margin size in px
     */
    private int mMargin;

    /**
     * @brief Constructor
     * @param margin : Desirable margin size in px between the views in the recyclerView
     */
    public FavoritiContactItemDecorator(int margin) {
        this.mMargin = margin;
    }

    /**
     * @brief Set different margins for the items inside the recyclerView
     * @param outRect : Rect to receive the output.
     * @param view : The child view to decorate
     * @param parent : RecyclerView this ItemDecoration is decorating
     * @param state : The current state of RecyclerView.
     */
    @Override
    public void getItemOffsets(Rect outRect, View view,
                               RecyclerView parent, RecyclerView.State state) {
        TraceLog.entryLog();
        if (view != null) {
            setMargins(view, CommonControlConstants.LENGTH_ZERO, CommonControlConstants.LENGTH_ZERO,
                    CommonControlConstants.LENGTH_ZERO, mMargin);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Set specific margin(in px) to the view
     * @param view : The child view to decorate
     * @param left : Margin left in px
     * @param top : Margin top in px
     * @param right : Margin right in px
     * @param bottom : Margin bottom in px
     */
    private void setMargins(View view, int left, int top, int right, int bottom) {
        TraceLog.entryLog();
        if (view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
            marginLayoutParams.setMargins(left, top, right, bottom);
            view.requestLayout();
        }
        TraceLog.exitLog();
    }
}
