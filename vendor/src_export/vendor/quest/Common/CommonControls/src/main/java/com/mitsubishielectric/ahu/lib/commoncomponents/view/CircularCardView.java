/**
 * @file        CircularCardView.java
 * @brief       This class creates a Circular card view
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      shanooj p p
 */

package com.mitsubishielectric.ahu.lib.commoncomponents.view;

import android.content.Context;

import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;

public class CircularCardView extends CardView {

    /**
     * Constructor
     */
    public CircularCardView(@NonNull Context context) {
        super(context);
    }

    /**
     * Constructor
     */
    public CircularCardView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    /**
     * Constructor
     */
    public CircularCardView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int parentWidth = View.MeasureSpec.getSize(widthMeasureSpec);
        int parentHeight = MeasureSpec.getSize(heightMeasureSpec);
        this.setMeasuredDimension(parentWidth, parentHeight);
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        drawCircle();
    }

    /**
     * @brief Method to make the card view circle
     */
    private void drawCircle() {
        int mCardViewWidth = getMeasuredWidth();
        int mCardViewHeight = getMeasuredHeight();
        int mRadius;
        if (mCardViewWidth > mCardViewHeight) {
            mRadius = mCardViewWidth / 2;
        } else {
            mRadius = mCardViewHeight / 2;
        }

        /** Setting the calculated radius to the card view
         */
        setRadius(mRadius);
    }
}
