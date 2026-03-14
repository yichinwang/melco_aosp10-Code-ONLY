/**
 * @file       CustomLinearSnapHelper.java.
 * @brief      This file contains Custom LinearSnapHelper implementation
 *             for displaying channel list.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Abhijith.
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.layoutmanager;

import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SnapHelper;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation of the {@link SnapHelper} supporting snapping in either vertical or horizontal
 *        orientation.The implementation will snap the center of the target child view to the center of
 *        the attached {@link RecyclerView}. If you intend to change this behavior then override
 *        {@link SnapHelper#calculateDistanceToFinalSnap}.
 */
public class CustomLinearSnapHelper extends SnapHelper {

    /**
     * Variable to store TAG of class name.
     */
    private static final String TAG = SiriusXmConstants.XM_TAG;

    /**
     * Variable to store boolean variable of snap scroll movement.
     */
    private boolean mIsSnapScroll = false;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store vertical helper orientation.
     */
    @Nullable
    private OrientationHelper mVerticalHelper;

    /**
     * Variable to store horizontal helper orientataion.
     */
    @Nullable
    private OrientationHelper mHorizontalHelper;

    /**
     * @brief  Method to calculate the distance to final snap.
     * @param  layoutManager : LayoutManager object.
     * @param  targetView : Object of View.
     * @return int : Array of integers.
     */
    @Override
    public int[] calculateDistanceToFinalSnap(
            @NonNull RecyclerView.LayoutManager layoutManager, @NonNull View targetView) {
        int[] out = new int[MediaConstants.CONST_TWO];
        if (layoutManager.canScrollHorizontally()) {
            out[MediaConstants.CONST_ZERO] = distanceToCenter(layoutManager, targetView,
                    getHorizontalHelper(layoutManager));
        } else {
            out[MediaConstants.CONST_ZERO] = MediaConstants.CONST_ZERO;
        }

        if (layoutManager.canScrollVertically()) {
            out[MediaConstants.CONST_ONE] = distanceToCenter(layoutManager, targetView,
                    getVerticalHelper(layoutManager));
        } else {
            out[MediaConstants.CONST_ONE] = MediaConstants.CONST_ZERO;
        }
        return out;
    }

    /**
     * @brief  Method to find the target snap position.
     * @param  layoutManager : Object of LayoutManager.
     * @param  velocityX : Position of X.
     * @param  velocityY : Position of Y
     * @return int : Integer position.
     */
    @Override
    public int findTargetSnapPosition(RecyclerView.LayoutManager layoutManager, int velocityX,
                                      int velocityY) {
        // Changed here, no more fling additonal scroll.
        return RecyclerView.NO_POSITION;
    }

    /**
     * @brief  Method to find the snapView.
     * @param  layoutManager : Object of layoutManager.
     * @return View : Object of the view.
     */
    @Override
    public View findSnapView(RecyclerView.LayoutManager layoutManager) {
        View view = null;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        if (layoutManager.canScrollVertically()) {
            view = findCenterView(layoutManager, getVerticalHelper(layoutManager));
        } else if (layoutManager.canScrollHorizontally()) {
            view = findCenterView(layoutManager, getHorizontalHelper(layoutManager));
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_SETUP_SNAP_HELPER,
                    "findSnapView : Invalid scroll direction");
        }
        return view;
    }

    /**
     * @brief  Method to calculate the distance to center.
     * @param  layoutManager : Object of LayoutManager.
     * @param  targetView : Object of the view.
     * @param  helper : OrientationHelper for the layout.
     * @return int : Calculated distance.
     */
    private int distanceToCenter(@NonNull RecyclerView.LayoutManager layoutManager,
                                 @NonNull View targetView, OrientationHelper helper) {
        TraceLog.log(Log.INFO, TAG, "distanceToCenter");
        mIsSnapScroll = true;
        final int childCenter = helper.getDecoratedStart(targetView)
                + (helper.getDecoratedMeasurement(targetView) / MediaConstants.CONST_TWO);
        final int containerCenter;
        if (layoutManager.getClipToPadding()) {
            containerCenter = helper.getStartAfterPadding() + helper.getTotalSpace() / MediaConstants.CONST_TWO;
        } else {
            containerCenter = helper.getEnd() / MediaConstants.CONST_TWO;
        }
        return childCenter - containerCenter;
    }

    /**
     * @brief  Method to check if snap movement is occurring.
     * @return  boolean : Status of snap movement.
     */
    public boolean isSnappingScroll() {
        return mIsSnapScroll;
    }

    /**
     * @brief  Method to set snap movement is occurring.
     * @param snapScroll : Boolean value to set to flag.
     */
    public void setSnapScrollFlag(boolean snapScroll) {
        mIsSnapScroll = snapScroll;
    }

    /**
     * @brief  Return the child view that is currently closest to the center of this parent.
     * @param  layoutManager : The {@link RecyclerView.LayoutManager} associated with the attached
     *                      {@link RecyclerView}.
     * @param  helper : The relevant {@link OrientationHelper} for the attached {@link RecyclerView}.
     * @return View : the child view that is currently closest to the center of this parent.
     */
    @Nullable
    private View findCenterView(RecyclerView.LayoutManager layoutManager,
                                OrientationHelper helper) {
        boolean countZero = false;
        int childCount = layoutManager.getChildCount();
        if (childCount == MediaConstants.CONST_ZERO) {
            countZero = true;
        }
        View closestChild = null;

        final int center;
        if (layoutManager.getClipToPadding()) {
            center = helper.getStartAfterPadding() + helper.getTotalSpace() / MediaConstants.CONST_TWO;
        } else {
            center = helper.getEnd() / MediaConstants.CONST_TWO;
        }
        int absClosest = Integer.MAX_VALUE;

        for (int i = MediaConstants.CONST_ZERO; i < childCount; i++) {
            final View child = layoutManager.getChildAt(i);
            int childCenter = helper.getDecoratedStart(child)
                    + (helper.getDecoratedMeasurement(child) / MediaConstants.CONST_TWO);
            int absDistance = Math.abs(childCenter - center);

            if (absDistance < absClosest) {
                absClosest = absDistance;
                closestChild = child;
            }
        }
        if (countZero) {
            closestChild = null;
        }
        return closestChild;
    }

    /**
     * @brief  This method is used to get the vertical helper.
     * @param  layoutManager : Object of layout manager.
     * @return OrientationHelper : Object of OrientationHelper.
     */
    @NonNull
    private OrientationHelper getVerticalHelper(@NonNull RecyclerView.LayoutManager layoutManager) {
        if (mVerticalHelper == null || mVerticalHelper.mLayoutManager != layoutManager) {
            mVerticalHelper = OrientationHelper.createVerticalHelper(layoutManager);
        }
        return mVerticalHelper;
    }

    /**
     * @brief  This method is used to get the horizontal helper.
     * @param  layoutManager : Object of layout manager.
     * @return OrientationHelper : Object of OrientationHelper.
     */
    @NonNull
    private OrientationHelper getHorizontalHelper(
            @NonNull RecyclerView.LayoutManager layoutManager) {
        if (mHorizontalHelper == null || mHorizontalHelper.mLayoutManager != layoutManager) {
            mHorizontalHelper = OrientationHelper.createHorizontalHelper(layoutManager);
        }
        return mHorizontalHelper;
    }
}
