/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.manageshortcuts;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;
import androidx.recyclerview.widget.RecyclerView;
import android.view.DragEvent;
import android.view.View;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.Utils;

import java.lang.ref.WeakReference;

import static com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.manageshortcuts.DragAnimationHelper.ANIMATION_DURATION;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 07.07.20
 */
class DragHelper {

    private static final String TAG = DragHelper.class.getSimpleName();
    private static final int POSITION_UNDEFINED = -1;

    interface ActionListener {
        void swap(int source, int target);

        void move(int source, int target);
    }

    private final RecyclerView mRecyclerView;
    private final DragAnimationHelper mAnimationHelper;
    private final ActionListener mActionListener;
    private final Utils mUtils;
    private WeakReference<View> mDraggedView;

    DragHelper(final RecyclerView recyclerView,
               final Utils utils,
               final DragAnimationHelper animationHelper,
               final ActionListener actionListener) {
        mRecyclerView = recyclerView;
        mUtils = utils;
        mAnimationHelper = animationHelper;
        mActionListener = actionListener;
    }

    void dragStart(final View dragView) {
        GLog.d(TAG, "dragStart()");

        mDraggedView = new WeakReference<>(dragView);
        Bitmap bitmap = Bitmap.createBitmap(dragView.getWidth(), dragView.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        dragView.draw(canvas);

        mAnimationHelper.getAnimatedView().setImageBitmap(bitmap);

        dragView.setAlpha(0F);
    }

    void dragEnd(final View dragView, boolean dropResult) {
        GLog.d(TAG, "dragEnd()");
        if (dropResult) {
            dragView.postDelayed(() -> dragView.setAlpha(1F), ANIMATION_DURATION);
        } else {
            dragView.setAlpha(1F);
        }
        mDraggedView.clear();
    }

    void dragDrop(final View dragView, int draggedPosition, final View dropView, final DragEvent event) {
        GLog.d(TAG, "dragDrop()");

        mDraggedView.clear();
        int targetPosition = mRecyclerView.indexOfChild(dropView);

        if (targetPosition == POSITION_UNDEFINED || draggedPosition == POSITION_UNDEFINED) {
            GLog.d(TAG, "wrong position: draggedPosition=" + draggedPosition +
                    "; targetPosition=" + targetPosition);
            return;
        }

        HorizontalDropLocation horizontalDropLocation = HorizontalDropLocation.create(
                event.getX(), dropView.getWidth());
        switch (horizontalDropLocation) {
            case CENTER:
                mActionListener.swap(draggedPosition, targetPosition);
                break;
            case LEFT:
            case RIGHT:
                mActionListener.move(draggedPosition, targetPosition);
                break;
            default:
            case OUTSIDE:
                return;
        }

        View targetView = mRecyclerView.getChildAt(targetPosition);

        Rect dropRect = mUtils.getRectOnScreen(dropView);
        Rect targetRect = mUtils.getRectOnScreen(targetView);

        Rect shadowRect = new Rect(dropRect);
        shadowRect.offset(
                (int) event.getX() - dropRect.width() / 2,
                (int) event.getY() - dropRect.height() / 2);

        mAnimationHelper.animateDropView(dragView, shadowRect, targetRect);
    }

    void stopDrag() {
        GLog.d(TAG,"stopDrag()");
        if (isDragged()) {
            mDraggedView.get().cancelDragAndDrop();
            dragEnd(mDraggedView.get(), false);
        }
    }

    boolean isDragged() {
        return mDraggedView != null && mDraggedView.get() != null;
    }
}
