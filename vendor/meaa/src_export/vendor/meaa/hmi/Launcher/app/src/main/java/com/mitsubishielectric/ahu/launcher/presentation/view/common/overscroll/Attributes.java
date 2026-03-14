/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.common.overscroll;

import android.util.Property;
import android.view.MotionEvent;
import android.view.View;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 22.05.20
 */
class Attributes {

    /**
     * Motion attributes: keeps data describing current motion event.
     */
    static class MotionAttributes {
        float mAbsOffset;
        float mDeltaOffset;
        boolean mIsForwardDirection;

        boolean init(View view, MotionEvent event) {
            // We must have history available to calc the dx.
            // Normally it's there - if it isn't temporarily,
            // we declare the event 'invalid' and expect it in consequent events.
            if (event.getHistorySize() == 0) {
                return false;
            }

            // Allow for counter-orientation-direction operations (e.g. item swipe) to run fluently.
            final float dy = event.getY(0) - event.getHistoricalY(0, 0);
            final float dx = event.getX(0) - event.getHistoricalX(0, 0);
            if (Math.abs(dx) < Math.abs(dy)) {
                return false;
            }

            mAbsOffset = view.getTranslationX();
            mDeltaOffset = dx;
            mIsForwardDirection = mDeltaOffset > 0;

            if (view.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL) {
                mDeltaOffset *= -1;
            }

            return true;
        }
    }

    static class OverScrollStartAttributes {
        int mPointerId;
        float mAbsOffset;
        boolean mIsForwardDirection;
    }

    static class AnimationAttributes {
        Property<View, Float> mProperty;
        float mAbsOffset;
        float mMaxOffset;

        AnimationAttributes() {
            mProperty = View.TRANSLATION_X;
        }

        void init(View view) {
            mAbsOffset = view.getTranslationX();
            mMaxOffset = view.getWidth();
        }
    }
}
