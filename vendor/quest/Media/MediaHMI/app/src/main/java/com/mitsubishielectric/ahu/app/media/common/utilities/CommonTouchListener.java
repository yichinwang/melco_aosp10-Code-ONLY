/**
 * @file CommonTouchListener.java
 * @brief This file contains implementation of abstract class Touch listener
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author Rajan Peter
 */

package com.mitsubishielectric.ahu.app.media.common.utilities;

import android.graphics.Rect;
import android.view.MotionEvent;
import android.view.View;

/**
 * @brief Implementation for Touch listener class.
 */
public abstract class CommonTouchListener implements View.OnTouchListener {

    /**
     * Flag determining whether the down touch has stayed with the bounds of the view.
     */
    private boolean mTouchStayedWithinViewBounds;

    /**
     * @brief Touch listeners of the class.
     * @param view : object of View.
     * @param event : object of MotionEvent.
     */
    @Override
    public boolean onTouch(View view, MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                mTouchStayedWithinViewBounds = true;
                onTouchAction(view, event);
                break;
            case MotionEvent.ACTION_UP:
                if (mTouchStayedWithinViewBounds) {
                    onTouchAction(view, event);
                }
                break;
            case MotionEvent.ACTION_MOVE:
                if (mTouchStayedWithinViewBounds
                        && !isMotionEventInsideView(view, event)) {
                    event.setAction(MotionEvent.ACTION_CANCEL);
                    onTouchAction(view, event);
                    mTouchStayedWithinViewBounds = false;
                }
                break;
            case MotionEvent.ACTION_CANCEL:
                onTouchAction(view, event);
                break;
            default:
                break;
        }
        return false;
    }

    /**
     * Abstract method to notify onTouchAction
     */
    public abstract void onTouchAction(View view, MotionEvent event);

    /**
     * Method to check the touch event that occurred within the bounds or not
     * @param view : object of View.
     * @param event : object of MotionEvent.
     * @return int : touch event that occurred within the bounds or not
     */
    private boolean isMotionEventInsideView(View view, MotionEvent event) {
        Rect viewRect = new Rect(
                view.getLeft(),
                view.getTop(),
                view.getRight(),
                view.getBottom()
        );

        return viewRect.contains(
                view.getLeft() + (int) event.getX(),
                view.getTop() + (int) event.getY()
        );
    }

}
