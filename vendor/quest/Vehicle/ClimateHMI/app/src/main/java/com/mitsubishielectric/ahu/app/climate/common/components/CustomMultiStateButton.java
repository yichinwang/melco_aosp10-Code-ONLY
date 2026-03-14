/**
 * @file       CustomMultiStateButton.java
 * @brief      CustomMultiStateButton class manage multi state button.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Merly D.
 */

package com.mitsubishielectric.ahu.app.climate.common.components;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;

public class CustomMultiStateButton extends MultiStateButton implements ITouchToneHelper {

    private ITouchToneListener mListener;

    public CustomMultiStateButton(Context context) {
        super(context);
    }

    public CustomMultiStateButton(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public CustomMultiStateButton(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
    }

    public CustomMultiStateButton(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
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
