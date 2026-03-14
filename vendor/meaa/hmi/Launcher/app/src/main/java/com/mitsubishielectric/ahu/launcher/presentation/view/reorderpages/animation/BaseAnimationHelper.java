/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.reorderpages.animation;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Rect;
import android.graphics.RectF;
import androidx.annotation.NonNull;
import android.view.View;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.R;
import com.mitsubishielectric.ahu.launcher.presentation.model.HomePagesManager;
import com.mitsubishielectric.ahu.launcher.presentation.view.reorderpages.ReorderPagesAdapter;

import java.util.Locale;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 01.07.20
 */

/**
 * This AnimationHelper is a Base class for LaunchAnimationHelper and CloseAnimationHelper
 * It will work ONLY for Launch/Close animations.
 * <p>
 * Assists with animating page (Fragment in ViewPager in Launcher)
 * into pagePreview (ViewHolder in RecyclerView in ReorderPagesFragment)
 * and back
 */
abstract class BaseAnimationHelper {

    private static String TAG = BaseAnimationHelper.class.getSimpleName();

    private final HomePagesManager mHomePagesManager;
    private final RectF mHomePageImagePadding;

    private ReorderPagesItemAnimator.Listener mListener;

    BaseAnimationHelper(final Context context) {
        mHomePagesManager = HomePagesManager.getInstance();

        Resources resources = context.getResources();
        mHomePageImagePadding = new RectF(
                resources.getDimension(R.dimen.reorder_pages_item_image_padding_horizontal),
                resources.getDimension(R.dimen.reorder_pages_item_image_padding_vertical),
                resources.getDimension(R.dimen.reorder_pages_item_image_padding_horizontal),
                resources.getDimension(R.dimen.reorder_pages_item_image_padding_vertical));
    }

    void setListener(final ReorderPagesItemAnimator.Listener listener) {
        String logString = String.format(Locale.US, "setListener(%s)", listener);
        GLog.d(TAG, logString);

        mListener = listener;
    }

    protected HomePagesManager getHomePagesManager() {
        return mHomePagesManager;
    }

    protected RectF getHomePageImagePadding() {
        return mHomePageImagePadding;
    }

    protected void onAnimationFinished() {
        GLog.d(TAG, "onAnimationFinished() ");
        if (mListener != null) {
            mListener.onAnimationFinished();
            mListener = null;
        }
    }

    /**
     * Calculates the rectangle coordinates of pagePreview (ViewHolder in RecyclerView)
     */
    protected Rect calculatePagePreviewRect(@NonNull final ReorderPagesAdapter.ViewHolder viewHolder) {
        View view = viewHolder.itemView;
        Rect rect = new Rect();

        int[] locationOnScreen = new int[2];
        view.getLocationOnScreen(locationOnScreen);
        view.getLocalVisibleRect(rect);
        rect.offsetTo(locationOnScreen[0], locationOnScreen[1]);

        rect.left += mHomePageImagePadding.left;
        rect.top += mHomePageImagePadding.top;
        rect.right -= mHomePageImagePadding.right;
        rect.bottom -= mHomePageImagePadding.bottom;

        String logString = String.format(Locale.US, "calculatePagePreviewRect(%d) => %s",
                viewHolder.getIndex(), rect);
        GLog.d(TAG, logString);

        return rect;
    }

    protected abstract void startAnimation(ReorderPagesAdapter.ViewHolder viewHolder);
}
