/**
 * @file       OrientationHelper.java.
 * @brief      Helper class for LayoutManagers to abstract measurements
 *             depending on the View's orientation.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Abhijith.
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.layoutmanager;

import android.graphics.Rect;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

/**
 * @brief Helper class for LayoutManagers to abstract measurements depending on the View's orientation.
 */
public abstract class OrientationHelper {

    /**
     * Variable to store horizontal offset.
     */
    public static final int HORIZONTAL = RecyclerView.HORIZONTAL;

    /**
     * Variable to store vertical offset.
     */
    public static final int VERTICAL = RecyclerView.VERTICAL;

    /**
     * Variable to store the invalid size.
     */
    private static final int INVALID_SIZE = Integer.MIN_VALUE;

    /**
     * Variable to store RecyclerView LayoutManager.
     */
    protected final RecyclerView.LayoutManager mLayoutManager;

    /**
     * Variable to store Rect graphics object.
     */
    final Rect mTmpRect = new Rect();

    /**
     * Variable to store last total space.
     */
    private int mLastTotalSpace = INVALID_SIZE;

    /**
     * @brief Constructor for OrientationHelper.
     * @param layoutManager : Object of LayoutManager.
     */
    private OrientationHelper(RecyclerView.LayoutManager layoutManager) {
        mLayoutManager = layoutManager;
    }

    /**
     * @brief  To get the Layout Manager associated with Recyclerview.
     * @return LayoutManager : Object of Layout Manager.
     */
    public RecyclerView.LayoutManager getLayoutManager() {
        return mLayoutManager;
    }

    /**
     * @brief  This method records information like layout bounds that might be useful in the next layout
     *          calculations.
     */
    public void onLayoutComplete() {
        mLastTotalSpace = getTotalSpace();
    }

    /**
     * @brief  Returns the layout space change between the previous layout pass and current layout pass.
     * @return int : The difference between the current total space and previous layout's total space.
     */
    public int getTotalSpaceChange() {
        return INVALID_SIZE == mLastTotalSpace ? 0 : (getTotalSpace() - mLastTotalSpace);
    }

    /**
     * @brief  Returns the start of the view including its decoration and margin.
     * @param  view : The view element to check
     * @return int : The first pixel of the element
     */
    public abstract int getDecoratedStart(View view);

    /**
     * @brief  Returns the end of the view including its decoration and margin.
     * @param  view : The view element to check
     * @return int : The last pixel of the element
     */
    public abstract int getDecoratedEnd(View view);

    /**
     * @brief  Returns the end of the View after its matrix transformations are applied to its layout
     *         position.
     * @param  view : The view whose transformed end will be returned
     * @return int : The end of the View after its decor insets and transformation matrix is applied to
     *         its position
     */
    public abstract int getTransformedEndWithDecoration(View view);

    /**
     * @brief  Returns the start of the View after its matrix transformations are applied to its layout
     *         position.
     * @param  view : The view whose transformed start will be returned
     * @return int : The start of the View after its decor insets and transformation matrix is applied to
     *         its position
     */
    public abstract int getTransformedStartWithDecoration(View view);

    /**
     * @brief Returns the space occupied by this View in the current orientation including decorations and
     *          margins.
     * @param  view : The view element to check
     * @return int : Total space occupied by this view
     */
    public abstract int getDecoratedMeasurement(View view);

    /**
     * @brief  Returns the space occupied by this View in the perpendicular orientation including
     *          decorations and margins.
     * @param  view : The view element to check
     * @return int : Total space occupied by this view in the perpendicular orientation to current one
     */
    public abstract int getDecoratedMeasurementInOther(View view);

    /**
     * @brief  Returns the start position of the layout after the start padding is added.
     * @return int : The very first pixel we can draw.
     */
    public abstract int getStartAfterPadding();

    /**
     * @brief  Returns the end position of the layout after the end padding is removed.
     * @return int : The end boundary for this layout.
     */
    public abstract int getEndAfterPadding();

    /**
     * @brief  Returns the end position of the layout without taking padding into account.
     * @return int : The end boundary for this layout without considering padding.
     */
    public abstract int getEnd();

    /**
     * @brief Offsets all children's positions by the given amount.
     * @param amount : Value to add to each child's layout parameters
     */
    public abstract void offsetChildren(int amount);

    /**
     * @brief  Returns the total space to layout. This number is the difference between
     * @return int : Total space to layout children
     */
    public abstract int getTotalSpace();

    /**
     * @brief Offsets the child in this orientation.
     * @param view : View to offset
     * @param offset : offset amount
     */
    public abstract void offsetChild(View view, int offset);

    /**
     * @brief  Returns the padding at the end of the layout.
     * @return int : The padding at the end of the layout.
     */
    public abstract int getEndPadding();

    /**
     * @brief  Returns the MeasureSpec mode for the current orientation from the LayoutManager.
     * @return int : The current measure spec mode.
     */
    public abstract int getMode();

    /**
     * @brief  Returns the MeasureSpec mode for the perpendicular orientation from the LayoutManager.
     * @return int : The current measure spec mode.
     */
    public abstract int getModeInOther();

    /**
     * @brief  Creates a horizontal OrientationHelper for the given LayoutManager.
     * @param  layoutManager The LayoutManager to attach to.
     * @return OrientationHelper : A new OrientationHelper.
     */
    public static OrientationHelper createHorizontalHelper(
            RecyclerView.LayoutManager layoutManager) {
        return new OrientationHelper(layoutManager) {

            /**
             * @brief  This method is used to get end after padding.
             * @return int : Width of a Layout.
             */
            @Override
            public int getEndAfterPadding() {
                return mLayoutManager.getWidth() - mLayoutManager.getPaddingRight();
            }

            /**
             * @brief  This method is used to get the end.
             * @return int : Width of the layout.
             */
            @Override
            public int getEnd() {
                return mLayoutManager.getWidth();
            }

            /**
             * @brief Method to get the offset of child.
             * @param amount : Value to add to each child's layout parameters.
             */
            @Override
            public void offsetChildren(int amount) {
                mLayoutManager.offsetChildrenHorizontal(amount);
            }

            /**
             * @brief  Method to get start aftyer padding.
             * @return int : Layout padding left.
             */
            @Override
            public int getStartAfterPadding() {
                return mLayoutManager.getPaddingLeft();
            }

            /**
             * @brief  Method to get the decorated measurement.
             * @param  view : The view element to check.
             * @return int : Margin width.
             */
            @Override
            public int getDecoratedMeasurement(View view) {
                final RecyclerView.LayoutParams params = (RecyclerView.LayoutParams)
                        view.getLayoutParams();
                return mLayoutManager.getDecoratedMeasuredWidth(view) + params.leftMargin
                        + params.rightMargin;
            }

            /**
             * @brief  Method to get the decorated measurement.
             * @param  view : The view element to check.
             * @return int : Layout margin height.
             */
            @Override
            public int getDecoratedMeasurementInOther(View view) {
                final RecyclerView.LayoutParams params = (RecyclerView.LayoutParams)
                        view.getLayoutParams();
                return mLayoutManager.getDecoratedMeasuredHeight(view) + params.topMargin
                        + params.bottomMargin;
            }

            /**
             * @brief  Method to get decorated end.
             * @param  view : The view element to check.
             * @return int : Layout manager height.
             */
            @Override
            public int getDecoratedEnd(View view) {
                final RecyclerView.LayoutParams params = (RecyclerView.LayoutParams)
                        view.getLayoutParams();
                return mLayoutManager.getDecoratedRight(view) + params.rightMargin;
            }

            /**
             * @brief  Method to get decorated start.
             * @param  view : The view element to check.
             * @return int : Layout manager height.
             */
            @Override
            public int getDecoratedStart(View view) {
                final RecyclerView.LayoutParams params = (RecyclerView.LayoutParams)
                        view.getLayoutParams();
                return mLayoutManager.getDecoratedLeft(view) - params.leftMargin;
            }

            /**
             * @brief  Method to get the transformed end decoration.
             * @param  view : The view whose transformed end will be returned.
             * @return int : Right height.
             */
            @Override
            public int getTransformedEndWithDecoration(View view) {
                mLayoutManager.getTransformedBoundingBox(view, true, mTmpRect);
                return mTmpRect.right;
            }

            /**
             * @brief  method to get the transformed decoration.
             * @param  view : The view whose transformed start will be returned.
             * @return int : Left height.
             */
            @Override
            public int getTransformedStartWithDecoration(View view) {
                mLayoutManager.getTransformedBoundingBox(view, true, mTmpRect);
                return mTmpRect.left;
            }

            /**
             * @brief  Method to get total space.
             * @return int : Padding height.
             */
            @Override
            public int getTotalSpace() {
                return mLayoutManager.getWidth() - mLayoutManager.getPaddingLeft()
                        - mLayoutManager.getPaddingRight();
            }

            /**
             * @brief Method to get offset child.
             * @param view : View to offset.
             * @param offset : offset amount.
             */
            @Override
            public void offsetChild(View view, int offset) {
                view.offsetLeftAndRight(offset);
            }

            /**
             * @brief Method to get end padding.
             * @return int : Padding right.
             */
            @Override
            public int getEndPadding() {
                return mLayoutManager.getPaddingRight();
            }

            /**
             * @brief  Method to get mode.
             * @return int : Width of mode.
             */
            @Override
            public int getMode() {
                return mLayoutManager.getWidthMode();
            }

            /**
             * @brief  Method to get the mode.
             * @return int : Height mode.
             */
            @Override
            public int getModeInOther() {
                return mLayoutManager.getHeightMode();
            }
        };
    }

    /**
     * @brief  Creates a vertical OrientationHelper for the given LayoutManager.
     * @param  layoutManager The LayoutManager to attach to.
     * @return OrientationHelper : A new OrientationHelper
     */
    public static OrientationHelper createVerticalHelper(RecyclerView.LayoutManager layoutManager) {
        return new OrientationHelper(layoutManager) {
            /**
             * @brief  This method is used to get end after padding.
             * @return int : Width of a Layout.
             */
            @Override
            public int getEndAfterPadding() {
                return mLayoutManager.getHeight() - mLayoutManager.getPaddingBottom();
            }

            /**
             * @brief  This method is used to get the end.
             * @return int : Width of the layout.
             */
            @Override
            public int getEnd() {
                return mLayoutManager.getHeight();
            }

            /**
             * @brief Method to get the offset of child.
             * @param amount : Value to add to each child's layout parameters.
             */
            @Override
            public void offsetChildren(int amount) {
                mLayoutManager.offsetChildrenVertical(amount);
            }

            /**
             * @brief  Method to get start aftyer padding.
             * @return int : Layout padding left.
             */
            @Override
            public int getStartAfterPadding() {
                return mLayoutManager.getPaddingTop();
            }

            /**
             * @brief  Method to get the decorated measurement.
             * @param  view : The view element to check.
             * @return int : Margin width.
             */
            @Override
            public int getDecoratedMeasurement(View view) {
                final RecyclerView.LayoutParams params = (RecyclerView.LayoutParams)
                        view.getLayoutParams();
                return mLayoutManager.getDecoratedMeasuredHeight(view) + params.topMargin
                        + params.bottomMargin;
            }

            /**
             * @brief  Method to get the decorated measurement.
             * @param  view : The view element to check.
             * @return int : Layout margin height.
             */
            @Override
            public int getDecoratedMeasurementInOther(View view) {
                final RecyclerView.LayoutParams params = (RecyclerView.LayoutParams)
                        view.getLayoutParams();
                return mLayoutManager.getDecoratedMeasuredWidth(view) + params.leftMargin
                        + params.rightMargin;
            }

            /**
             * @brief  Method to get decorated start.
             * @param  view : The view element to check.
             * @return int : Layout manager height.
             */
            @Override
            public int getDecoratedEnd(View view) {
                final RecyclerView.LayoutParams params = (RecyclerView.LayoutParams)
                        view.getLayoutParams();
                return mLayoutManager.getDecoratedBottom(view) + params.bottomMargin;
            }

            /**
             * @brief  Method to get decorated end.
             * @param  view : The view element to check.
             * @return int : Layout manager height.
             */
            @Override
            public int getDecoratedStart(View view) {
                final RecyclerView.LayoutParams params = (RecyclerView.LayoutParams)
                        view.getLayoutParams();
                return mLayoutManager.getDecoratedTop(view) - params.topMargin;
            }

            /**
             * @brief  Method to get the transformed end decoration.
             * @param  view : The view whose transformed end will be returned.
             * @return int : Right height.
             */
            @Override
            public int getTransformedEndWithDecoration(View view) {
                mLayoutManager.getTransformedBoundingBox(view, true, mTmpRect);
                return mTmpRect.bottom;
            }

            /**
             * @brief  method to get the transformed decoration.
             * @param  view : The view whose transformed start will be returned.
             * @return int : Left height.
             */
            @Override
            public int getTransformedStartWithDecoration(View view) {
                mLayoutManager.getTransformedBoundingBox(view, true, mTmpRect);
                return mTmpRect.top;
            }

            /**
             * @brief  Method to get total space.
             * @return int : Padding height.
             */
            @Override
            public int getTotalSpace() {
                return mLayoutManager.getHeight() - mLayoutManager.getPaddingTop()
                        - mLayoutManager.getPaddingBottom();
            }

            /**
             * @brief Method to get offset child.
             * @param view : View to offset.
             * @param offset : offset amount.
             */
            @Override
            public void offsetChild(View view, int offset) {
                view.offsetTopAndBottom(offset);
            }

            /**
             * @brief Method to get end padding.
             * @return int : Padding right.
             */
            @Override
            public int getEndPadding() {
                return mLayoutManager.getPaddingBottom();
            }

            /**
             * @brief  Method to get mode.
             * @return int : Width of mode.
             */
            @Override
            public int getMode() {
                return mLayoutManager.getHeightMode();
            }

            /**
             * @brief  Method to get the mode.
             * @return int : Height mode.
             */
            @Override
            public int getModeInOther() {
                return mLayoutManager.getWidthMode();
            }
        };
    }
}
