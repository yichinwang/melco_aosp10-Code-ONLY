/**
 * @file       CustomFrameLayout.java
 * @brief      CustomFrameLayout class manage frame layout.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Merly D.
 */

package com.mitsubishielectric.ahu.app.climate.common.components;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.widget.FrameLayout;

public class CustomFrameLayout extends FrameLayout implements ITouchToneHelper {

    private ITouchToneListener mListener;

    public CustomFrameLayout(Context context) {
        super(context);
    }

    public CustomFrameLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public CustomFrameLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public CustomFrameLayout(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    public void setOnTouchToneListener(ITouchToneListener callback) {
        mListener = callback;
        disableDefaultSoundEffects(this);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        handleTouchTone(this, event, mListener);
        return super.dispatchTouchEvent(event);
    }
}
