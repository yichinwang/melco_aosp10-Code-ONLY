/**
 * @file        DynamicGridLayout.java
 * @brief       This file contains the custom grid view for dynamic alignment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praveen J
 */

package com.mitsubishielectric.ahu.app.normalrvc.common.utilities;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.GridLayout;

/**
 * @brief   Implementation for DynamicGridLayout class.
 *          DynamicGridLayout contains the implementations required for DynamicGridLayout class
 *          such as dynamically rearranging the grid items
 */

public class DynamicGridLayout extends GridLayout {

    private View[] mChild = null;

    /**
     * @brief DynamicGridLayout Constructor.
     * @param context context.
     * @param attrs AttributeSet.
     * @param defStyle layout style.
     */
    public DynamicGridLayout(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
    }

    /**
     * @brief DynamicGridLayout Constructor.
     * @param context context.
     * @param attrs AttributeSet.
     */
    public DynamicGridLayout(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    /**
     * @brief DynamicGridLayout Constructor.
     * @param context context.
     */
    public DynamicGridLayout(Context context) {
        this(context, null);
    }

    /**
     * @brief This method is for dynamically rearranging the grid items.
     */
    private void arrangeElements() {

        mChild = new View[getChildCount()];
        for (int i = 0; i < getChildCount(); i++) {
            mChild[i] = getChildAt(i);
        }

        removeAllViews();
        for (int i = 0; i < mChild.length; i++) {
            if (mChild[i].getVisibility() != GONE) {
                addView(mChild[i]);
            }
        }
        for (int i = 0; i < mChild.length; i++) {
            if (mChild[i].getVisibility() == GONE) {
                addView(mChild[i]);
            }
        }

    }

    /**
     * @brief onLayout method
     * @param changed :           object of layout changed
     * @param left :          left margin
     * @param top : top margin
     * @param right : right margin
     * @param bottom : bottom margin
     */
    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {

        arrangeElements();
        super.onLayout(changed, left, top, right, bottom);

    }
}
