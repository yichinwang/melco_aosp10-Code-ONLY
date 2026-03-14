/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Created by Vladyslav Naminas (vladyslav.naminas@globallogic.com)
 */
public class OutsideAreaFrameLayout extends FrameLayout {
    private OnTouchDispatchedListener mOnTouchDispatchedListener;

    public OutsideAreaFrameLayout(@NonNull Context context) {
        super(context);
    }

    public OutsideAreaFrameLayout(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public OutsideAreaFrameLayout(@NonNull Context context, @Nullable AttributeSet attrs,
            int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public OutsideAreaFrameLayout(@NonNull Context context, @Nullable AttributeSet attrs,
            int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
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
