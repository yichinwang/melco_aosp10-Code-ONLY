/**
 * @file       CustomSegmentProgress.java
 * @brief      CustomSegmentProgress class manage Segment Progress.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Merly D.
 */

package com.mitsubishielectric.ahu.app.climate.common.components;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;

import androidx.annotation.Nullable;


public class CustomSegmentProgress extends SegmentProgress implements ITouchToneHelper {

    private ITouchToneListener mListener;

    public CustomSegmentProgress(Context context) {
        super(context);
    }

    public CustomSegmentProgress(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public CustomSegmentProgress(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public CustomSegmentProgress(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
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
