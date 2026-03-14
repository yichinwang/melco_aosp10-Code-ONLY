/**
 * @file       CustomConstraintLayout.java
 * @brief      CustomConstraintLayout class manage constraint layout.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Merly D.
 */

package com.mitsubishielectric.ahu.app.climate.common.components;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;

import androidx.constraintlayout.widget.ConstraintLayout;

public class CustomConstraintLayout extends ConstraintLayout  implements ITouchToneHelper {

    private ITouchToneListener mListener;

    public CustomConstraintLayout(Context context) {
        super(context);
    }

    public CustomConstraintLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public CustomConstraintLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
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
