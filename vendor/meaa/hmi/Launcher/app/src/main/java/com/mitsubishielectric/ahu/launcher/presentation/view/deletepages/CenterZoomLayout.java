/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.deletepages;

import android.content.Context;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.TypedValue;
import android.view.View;

import com.mitsubishielectric.ahu.launcher.R;

/**
 * Created by Sergii Muzychuk (sergii.muzychuk@globallogic.com) on 28.05.19.
 */
class CenterZoomLayout extends LinearLayoutManager {
    private final int mItemWidth;
    private final double mItemHeight;
    private final double mScaledDownItemHeight;

    CenterZoomLayout(Context context, int itemWidth, double itemHeight,
                     double scaledDownItemHeight) {
        super(context, HORIZONTAL, false);
        mItemWidth = itemWidth;
        mItemHeight = itemHeight;
        mScaledDownItemHeight = scaledDownItemHeight;
    }

    @Override
    public int getPaddingLeft() {
        return (int) (getWidth() / 2 - mItemWidth / 2);
    }

    @Override
    public int getPaddingRight() {
        return getPaddingLeft();
    }

    @Override
    public void onLayoutCompleted(RecyclerView.State state) {
        super.onLayoutCompleted(state);
        updateChildren();
    }

    @Override
    public int scrollHorizontallyBy(int dx, RecyclerView.Recycler recycler, RecyclerView.State state) {
        int scrollHorizontallyBy = super.scrollHorizontallyBy(dx, recycler, state);
        updateChildren();
        return scrollHorizontallyBy;
    }


    private void updateChildren() {
        for (int i = 0; i < getChildCount(); i++) {
            View view = getChildAt(i);
            scaleView(view);
            offsetView(view);
        }
    }

    private void scaleView(View view) {
        int viewLeft = view.getLeft();
        int viewRight = view.getRight();
        int parentCenter = getWidth() / 2;

        double scaleFactor = mScaledDownItemHeight / mItemHeight;

        if (parentCenter >= viewLeft && parentCenter <= viewRight) {
            int viewCenter = (viewLeft + viewRight) / 2;
            int distanceBetweenCenters = Math.abs(parentCenter - viewCenter);
            double halfOfViewWidth = view.getWidth() / 2F;
            double shiftedFromCenterOn = Math.abs(distanceBetweenCenters / halfOfViewWidth - 1);
            scaleFactor =
                    ((mItemHeight - mScaledDownItemHeight) * shiftedFromCenterOn + mScaledDownItemHeight)
                            / mItemHeight;
        }
        view.setScaleY((float) scaleFactor);
        view.setScaleX((float)scaleFactor);
    }

    private void offsetView(View view) {
        int viewCenter = (view.getLeft() + view.getRight()) / 2;
        int parentCenter = getWidth() / 2;
        int distanceBetweenCenters = Math.abs(parentCenter - viewCenter);
        int viewWidth = view.getWidth();
        double overlapWidth = viewWidth * getStartOffsetCoefficient(view);
        double offsetWidth = viewWidth * getEndOffsetCoefficient(view);

        double translationX = 0F;
        double translationZ = 0F;
        if (distanceBetweenCenters >= overlapWidth) {
            if (distanceBetweenCenters >= viewWidth) {
                translationX = offsetWidth;
                translationZ = -2F;
            } else {
                translationX = distanceBetweenCenters - overlapWidth;
                translationZ = -1F;
            }
            if (parentCenter < viewCenter) {
                translationX = -translationX;
            }
        }
        view.setTranslationX((float) translationX);
        view.setTranslationZ((float) translationZ);
    }

    private double getStartOffsetCoefficient(View view) {
        TypedValue typedValue = new TypedValue();
        view.getContext().getResources().getValue(R.dimen.offset_coefficient_first, typedValue, true);
        return typedValue.getFloat();
    }

    private double getEndOffsetCoefficient(View view) {
        TypedValue typedValue = new TypedValue();
        view.getContext().getResources().getValue(R.dimen.offset_coefficient_second, typedValue, true);
        return typedValue.getFloat();
    }
}