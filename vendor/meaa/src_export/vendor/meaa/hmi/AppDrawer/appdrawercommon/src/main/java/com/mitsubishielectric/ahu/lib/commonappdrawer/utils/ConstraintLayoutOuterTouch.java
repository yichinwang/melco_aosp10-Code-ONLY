/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.lib.commonappdrawer.utils;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com)
 * This class is used to dispatch all outer touches to the
 * subscribers
 */
public class ConstraintLayoutOuterTouch extends ConstraintLayout {
    private OnTouchDispatchedListener mOnTouchDispatchedListener;

    public ConstraintLayoutOuterTouch(@NonNull Context context) {
        super(context);
    }

    public ConstraintLayoutOuterTouch(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public ConstraintLayoutOuterTouch(@NonNull Context context, @Nullable AttributeSet attrs,
                                      int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }


    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (mOnTouchDispatchedListener != null) {
            mOnTouchDispatchedListener.onTouchDispatched(ev);
        }
        return super.dispatchTouchEvent(ev);
    }

    public void setOnTouchDispatchedListener(OnTouchDispatchedListener listener) {
        mOnTouchDispatchedListener = listener;
    }

    public interface OnTouchDispatchedListener {
        void onTouchDispatched(MotionEvent event);
    }
}
