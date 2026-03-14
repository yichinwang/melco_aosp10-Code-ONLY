/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appdrawer.dragandrop;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.view.DragEvent;
import android.view.View;

import androidx.recyclerview.widget.GridLayoutManager;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.commonappdrawer.Utils;

import static com.mitsubishielectric.ahu.appdrawer.dragandrop.DragAnimationHelper.ANIMATION_DURATION;


/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 07.07.20
 */
public class DragHelper {

    private static final String TAG = DragHelper.class.getSimpleName();
    public static final int VIEW_POSITION_UNDEFINED = -1;

    public interface ActionListener {
        /**
         * Action to swap two items in the list changing only source and target indexes
         */
        void swap(int source, int target);

        /**
         * Moves an item in the list from one position to another
         * When x < y: Moving x->y shifts all items in range (x+1,y) one position backward (i-1)
         * When x > y: Moving x->y shifts all items in range (y,x-1) one position forward (i+1)
         **/
        void move(int source, int target);
    }

    private GridLayoutManager mLayoutManager;
    private DragAnimationHelper mAnimationHelper;
    private ActionListener mActionListener;
    private Utils mUtils;

    public DragHelper(GridLayoutManager layoutManager,
                      final Utils utils,
                      final DragAnimationHelper animationHelper,
                      final ActionListener actionListener) {
        mLayoutManager = layoutManager;
        mUtils = utils;
        mAnimationHelper = animationHelper;
        mActionListener = actionListener;
    }

    /**
     * DragEvent.ACTION_DRAG_STARTED event action
     *
     * @param dragView - Original View that was used to create DragShadow from
     */
    public void dragStart(final View dragView) {
        GLog.d(TAG, "dragStart()");

        Bitmap bitmap = Bitmap.createBitmap(dragView.getWidth(), dragView.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        dragView.draw(canvas);

        mAnimationHelper.getAnimatedView().setImageBitmap(bitmap);

        dragView.setAlpha(0F);
    }

    /**
     * DragEvent.ACTION_DRAG_ENDED event action
     *
     * @param dragView - Original View that was used to create DragShadow from
     * @param dropResult - Indication of the result of the drag and drop operation.
     */
    public void dragEnd(final View dragView, boolean dropResult) {
        GLog.d(TAG, "dragEnd()");

        if (dropResult) {
            dragView.postDelayed(() -> dragView.setAlpha(1F), ANIMATION_DURATION);
        } else {
            dragView.setAlpha(1F);
        }
    }


    /**
     * Calculates the absolute index of the view inside the list
     * It is not the index of ViewHolder
     */
    private int getIndexOfView(View view) {
        int firstVisibleIndex = mLayoutManager.findFirstVisibleItemPosition();

        final int count = mLayoutManager.getChildCount();
        for (int i = 0; i < count; i++) {
            if (mLayoutManager.getChildAt(i) == view) {
                return i + firstVisibleIndex;
            }
        }
        return VIEW_POSITION_UNDEFINED;
    }

    /**
     * DragEvent.ACTION_DROP event action
     *
     * @param dragView - Original View that was used to create DragShadow from
     * @param draggedPosition - Original View position
     * @param dropView - The View user dropped at
     * @param event    - DragEvent object
     */
    public void dragDrop(final View dragView,  final int draggedPosition, final View dropView,
            final DragEvent event) {
        GLog.d(TAG, "dragDrop()");

        int targetPosition = getIndexOfView(dropView);

        if (targetPosition == VIEW_POSITION_UNDEFINED || draggedPosition == VIEW_POSITION_UNDEFINED) {
            GLog.d(TAG, "dragDrop: wrong position: draggedPosition=" + draggedPosition +
                    "; targetPosition=" + targetPosition);
            return;
        }

        if (Math.abs(targetPosition - draggedPosition) == 1) {
            mActionListener.swap(draggedPosition, targetPosition);
        } else {
            final double relativeXCoordinate = event.getX();
            final double viewWidth = dropView.getWidth();
            final double viewCenterPartDelta = 0.0;
            final double shiftedCenterXCoordinate = (viewWidth) / 2;
            HorizontalDropLocation horizontalDropLocation = HorizontalDropLocation.create(
                    relativeXCoordinate, viewWidth, viewCenterPartDelta, shiftedCenterXCoordinate);
            if (Utils.isLocaleRtL()) {
                switch (horizontalDropLocation) {
                    case LEFT:
                        // Depends on target position
                        if (draggedPosition > targetPosition) {
                            targetPosition = targetPosition + 1;
                        }
                        mActionListener.move(draggedPosition, targetPosition);
                        break;
                    case CENTER:
                    case RIGHT:
                        // Depends on target position
                        if (draggedPosition < targetPosition) {
                            targetPosition = targetPosition - 1;
                        }
                        mActionListener.move(draggedPosition, targetPosition);
                        break;
                    default:
                    case OUTSIDE:
                        return;
                }
            } else {
                switch (horizontalDropLocation) {
                    case CENTER:
                    case LEFT:
                        // Depends on target position
                        // e.g. 1 -> 4 leads to move 1 to 3; 4 -> 1 leads to move 4 to 1
                        if (draggedPosition < targetPosition) {
                            targetPosition = targetPosition - 1;
                        }
                        mActionListener.move(draggedPosition, targetPosition);
                        break;
                    case RIGHT:
                        // Depends on target position
                        // e.g. 1 -> 4 leads to move 1 to 4; 4 -> 1 leads to move 4 to 2
                        if (draggedPosition > targetPosition) {
                            targetPosition = targetPosition + 1;
                        }
                        mActionListener.move(draggedPosition, targetPosition);
                        break;
                    default:
                    case OUTSIDE:
                        return;
                }
            }
        }

        View targetView = mLayoutManager.getChildAt(targetPosition - mLayoutManager.findFirstVisibleItemPosition());

        Rect dropRect = mUtils.getRectOnScreen(dropView);
        Rect targetRect = mUtils.getRectOnScreen(targetView);

        Rect shadowRect = new Rect(dropRect);
        shadowRect.offset(
                (int) event.getX() - dropRect.width() / 2,
                (int) event.getY() - dropRect.height() / 2);

        mAnimationHelper.animateDropView(dragView, shadowRect, targetRect);
    }

    public void clear() {
        mLayoutManager = null;
        mUtils = null;
        mAnimationHelper = null;
        mActionListener = null;
    }
}
