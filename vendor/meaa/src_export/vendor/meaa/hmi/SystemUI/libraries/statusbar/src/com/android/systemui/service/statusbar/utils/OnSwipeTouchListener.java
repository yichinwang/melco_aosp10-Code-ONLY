/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.utils;

import android.content.Context;
import android.view.GestureDetector;
import android.view.GestureDetector.SimpleOnGestureListener;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnTouchListener;

/**
 * The {@link OnSwipeTouchListener} callback will notify users when a particular
 * motion event has occurred.
 * Detects swipe gestures using the supplied {@link MotionEvent}s.
 */

public class OnSwipeTouchListener implements OnTouchListener {

    private final GestureDetector mGestureDetector;

    public OnSwipeTouchListener(Context context) {
        mGestureDetector = new GestureDetector(context, new GestureListener());
    }

    @Override
    public boolean onTouch(View v, MotionEvent event) {
        return mGestureDetector.onTouchEvent(event);
    }

    private final class GestureListener extends SimpleOnGestureListener {

        private static final int SWIPE_THRESHOLD = 100;
        private static final int SWIPE_VELOCITY_THRESHOLD = 100;

        @Override
        public boolean onDown(MotionEvent e) {
            return true;
        }

        @Override
        public boolean onSingleTapConfirmed(MotionEvent e) {
            onSingleTap();
            return true;
        }

        @Override
        public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
            boolean result = false;
            if (e1 == null || e2 == null) {
                return result;
            }
            float diffY = e2.getY() - e1.getY();
            if (Math.abs(diffY) > SWIPE_THRESHOLD && Math.abs(velocityY) > SWIPE_VELOCITY_THRESHOLD) {
                if (diffY > 0) {
                    onSwipeBottom();
                } else {
                    onSwipeTop();
                }
                result = true;
            }

            return result;
        }

        @Override
        public void onLongPress(MotionEvent e) {
            onLongClick();
        }
    }

    /**
     * Called when a view has been swiped top.
     */
    public void onSwipeTop() {
    }

    /**
     * Called when a view has been swiped bottom.
     */
    public void onSwipeBottom() {
    }

    /**
     * This method will only be called after the detector is confident
     * that the user's first tap is not followed by a second tap
     * leading to a double-tap gesture.
     */
    public void onSingleTap() {

    }

    /**
     * Called when a view has been long clicked.
     */
    public void onLongClick() {

    }
}