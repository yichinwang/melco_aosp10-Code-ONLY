/**
 * @file       CenterLayoutManager.java.
 * @brief      This file contains CenterLayoutManager implementation
 *             for displaying channel list.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Hemen.
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.layoutmanager;

import android.content.Context;
import android.graphics.PointF;
import android.util.DisplayMetrics;
import android.view.View;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSmoothScroller;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @brief Implementation of CenterLayoutManager.
 *        It controls the speed of smoothScrollToPosition also
 *        responsible for Carousel effect.
 */
public class CenterLayoutManager extends LinearLayoutManager {

    /**
     * Constant for balancing scale factor during scroll
     * and child scaling calculation.
     */
    private static final float COMMON_BALANCING_FACTOR = 0.78F;

    /**
     * Constant for balancing scale factor during scroll
     * and child scaling calculation for seven inch
     */
    private static final float SEVEN_BALANCING_FACTOR = 120;

    /**
     * Balancing Threshold during child scaling operation.
     */
    private static final float CHILD_THRESHOLD_FACTOR = 0.9F;

    /**
     * Variable to store shrink amount of unfocused tiles during swipe.
     */
    private static final float SHRINK_AMOUNT = 0.7F;

    /**
     * Variable to store shrink distance of unfocused tiles during swipe.
     */
    private static final float SHRINK_DISTANCE = 1F;

    /**
     * Variable to store speed, when crossing 1 pixel.
     */
    private static final float SPEED_PER_PIXEL = 120F;

    /**
     * Variable to store x axis common scale value for 7 inch screen.
     */
    private static final float COMMON_X_SCALE = 0.9447F;

    /**
     * Variable to store context instance.
     */
    private Context mContext;

    /**
     * Variable to store balancing scale factor during scroll
     * and child scaling calculation.
     */
    private double mBalancingFactor;

    /**
     * Variable to store whether screen size is seven or not.
     */
    private boolean mIsSevenScreen;

    /**
     * Constants for screen size
     */
    @Retention(RetentionPolicy.SOURCE)
    private @interface BalancingFactor {
        double SEVEN_INCH = SEVEN_BALANCING_FACTOR;
        double TEN_POINT_TWO_FIVE_INCH = COMMON_BALANCING_FACTOR;
        double EIGHT_POINT_FOUR = 120;
        double TEN_POINT_ONE = 200;
    }


    /**
     * @brief CenterLayoutManager constructor.
     * @param context : Context instance.
     * @param orientation : Orientation of Layout manager.
     * @param reverseLayout : Reverse layout implementation.
     */
    public CenterLayoutManager(Context context, int orientation, boolean reverseLayout) {
        super(context, orientation, reverseLayout);
        this.mContext = context;
        mBalancingFactor = setScreenSize();
    }

    /**
     * @brief Overridden method,to go to smoothScrollToPosition.
     * @param recyclerView : RecyclerView, current instance of Recycler view to be hooked on.
     * @param state : RecyclerView.state. current state of recycler to be hooked on.
     * @param position : int, smooth scrolled position.
     */
    @Override
    public void smoothScrollToPosition(RecyclerView recyclerView, RecyclerView.State state,
                                       int position) {

        // Default smooth scroll to position to specif index,say channel index of 200
        // so going to that position with default speed, will show transition animation
        // and will consume time.
        // By overriding and placing a lower value, makes it faster to go to that position.
        // Even though lower values makes faster, but occasionally might skip target position.

        RecyclerView.SmoothScroller smoothScroller =
                new CenterSmoothScroller(recyclerView.getContext());

        smoothScroller.setTargetPosition(position);
        startSmoothScroll(smoothScroller);
    }

    /**
     * @brief  Overridden method, for listening Horizontal scroll.
     *         Custom logic implementation for Carousel Effect.
     * @param  dx : Horizontal direction coordinates on scroll.
     * @param  recycler : Current instance of Recycler view to be hooked on and
     *         calculate mid point from currently displaying views.
     * @param  state : RecyclerView State, current state of recycler that has hooked into it.
     * @return int : Actual distance covered during scroll.
     */
    @Override
    public int scrollHorizontallyBy(int dx, RecyclerView.Recycler recycler,
                                    RecyclerView.State state) {
        int scrolled = super.scrollHorizontallyBy(dx, recycler, state);

        // Get the mid point of layout manager.
        double midpoint = (double) getWidth() / 2.F;

        double initialDistance = 0.F;
        double shrinkDistance = SHRINK_DISTANCE * midpoint;
        double initialAmount = 1.F;
        double shrinkAmount = 1.F - (double) SHRINK_AMOUNT;
        for (int i = 0; i < getChildCount(); i++) {
            View childView = getChildAt(i);

            double childOffset = (getDecoratedRight(childView) + (double) getDecoratedLeft(childView)) / 2.F;
            double minimumDistance = Math.min(shrinkDistance, Math.abs(midpoint - childOffset));
            double scale = initialAmount + (shrinkAmount - initialAmount)
                    * (minimumDistance - initialDistance) / (shrinkDistance - initialDistance);
            // If scale factor below shrinkAmount 0.75, 3/4th of 100% then
            // distance between child views increases, so by setting a hard coded value
            // makes child views, keeps in slightly proper distance.
            View tileLayout = childView
                    .findViewById(R.id.relative_child_layout_item_linear_tuner_normal);
            if (scale < CHILD_THRESHOLD_FACTOR) {
                double scale1 = initialAmount + (shrinkAmount - initialAmount)
                        * (mBalancingFactor - initialDistance) / (shrinkDistance - initialDistance);
                setTileXScale(childView, (float) scale1);
                childView.setScaleY((float) scale1);
                if (tileLayout != null) {
                    tileLayout.setSelected(false);
                }
            } else {
                setTileXScale(childView, (float) scale);
                childView.setScaleY((float) scale);
                if (tileLayout != null) {
                    tileLayout.setSelected(true);

                }
            }
        }
        return scrolled;
    }

    /**
     * @brief This method used to set X axis scale of each tile.
     * @param childView : Tile view variable.
     * @param scale : scale value for x axis.
     */
    private void setTileXScale(View childView, float scale) {
        if (mIsSevenScreen) {
            childView.setScaleX(COMMON_X_SCALE);
        } else {
            childView.setScaleX(scale);
        }
    }

    /**
     * @brief Overridden method, for Detail out all children in Layout
     *        Used initially to display centered view as Zoomed in.
     * @param recycler : RecyclerView, current recycler to be hooked into.
     * @param state : RecyclerView State, current state to be hooked into.
     */
    @Override
    public void onLayoutChildren(RecyclerView.Recycler recycler, RecyclerView.State state) {
        super.onLayoutChildren(recycler, state);
        scrollHorizontallyBy(0, recycler, state);
    }

    /**
     * @brief  Implementation of CenterSmoothListener.
     *         Used to calculate the horizontal amount of scroll for visibility of items.
     */
    private class CenterSmoothScroller extends LinearSmoothScroller {

        /**
         * @brief  CenterSmoothScroller constructor
         * @param  context : Context.
         */
        CenterSmoothScroller(Context context) {
            super(context);
        }

        /**
         * @brief  Method to calculate the horizontal amount of scroll done to get full
         *         visibility of items.
         * @param  viewStart : Initial view displayed in Recycler view.
         * @param  viewEnd : End view displayed in Recycler view.
         * @param  boxStart : Screen size from start, which is 0px
         * @param  boxEnd : Screen size from end, which is 1280px
         * @param  snapPreference : Snapping state of view during visibility in screen.
         * @return int : The amount of scroll necessary to make the view visible within the given
         *               snap preference.
         */
        @Override
        public int calculateDtToFit(int viewStart, int viewEnd, int boxStart,
                                    int boxEnd, int snapPreference) {

            return (boxStart + (boxEnd - boxStart) / 2) - (viewStart + (viewEnd - viewStart) / 2);
        }

        /**
         * @brief  This controls the direction in which smoothScroll looks for list item
         *         Layout Manger will by default calculate its target position.
         * @param  targetPosition : Target position.
         * @return pointF: Vector position per x and y coordinates for target position.
         */
        @Override
        public PointF computeScrollVectorForPosition(int targetPosition) {
            return CenterLayoutManager.this
                    .computeScrollVectorForPosition(targetPosition);
        }

        /**
         * @brief  This calculates number of pixels to cross per mili second.
         * @param  displayMetrics : {@link DisplayMetrics} for device density 213.
         * @return float: Time taken for scroll to go to target position.
         */
        @Override
        protected float calculateSpeedPerPixel(DisplayMetrics displayMetrics) {
            return (float) ((double) SPEED_PER_PIXEL / (double) displayMetrics.densityDpi);

        }
    }

    /**
     * @brief  Implementation of set screen size for balancing factor.
     * @return double: balancing factor.
     */
    private double setScreenSize() {
        double customBalancingFactor;
        if (MediaUtils.isEightPointFour(mContext)) {
            customBalancingFactor = BalancingFactor.EIGHT_POINT_FOUR;
        } else if (MediaUtils.isTenPointOneL(mContext)) {
            customBalancingFactor = BalancingFactor.TEN_POINT_ONE;
        } else {
            mIsSevenScreen = true;
            customBalancingFactor = BalancingFactor.SEVEN_INCH;
        }
        return customBalancingFactor;
    }
}
