/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.common.customview;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.widget.FrameLayout;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.LauncherAudioManager;

/**
 * Created by Yelyzaveta Arkhypska (yelyzaveta.arkhypska@globallogic.com)
 * <p>
 * This class adds to {@link FrameLayout} the ability to have
 * {@link android.view.View.OnClickListener} for disabled state.
 * In disabled state when view is pushed plays rejection tone and after that
 * performs click listener for disabled state.
 */

public final class R1FrameLayout extends FrameLayout {

    /**
     * This is an {@link android.view.View.OnClickListener}
     * for disabled state of this view.
     *
     * @see android.view.View#setEnabled(boolean)
     */
    private OnClickListener mOnDisabledStateClickListener;
    private OnLongClickListener mOnDisabledStateLongClickListener;

    private final GestureDetector mGestureDetector = new GestureDetector(getContext(),
            new GestureDetector.OnGestureListener() {
        @Override
        public boolean onDown(MotionEvent e) {
            return false;
        }

        @Override
        public void onShowPress(MotionEvent e) {

        }

        @Override
        public boolean onSingleTapUp(MotionEvent e) {
            LauncherAudioManager.getInstance().playRejectionTone();
            if (mOnDisabledStateClickListener != null) {
                mOnDisabledStateClickListener.onClick(R1FrameLayout.this);
            }
            return true;
        }

        @Override
        public boolean onScroll(MotionEvent e1, MotionEvent e2, float distanceX, float distanceY) {
            return false;
        }

        @Override
        public void onLongPress(MotionEvent e) {
            LauncherAudioManager.getInstance().playRejectionTone();
            if (mOnDisabledStateLongClickListener != null) {
                mOnDisabledStateLongClickListener.onLongClick(R1FrameLayout.this);
            }
        }

        @Override
        public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
            return false;
        }
    });

    public R1FrameLayout(@NonNull Context context) {
        super(context);
    }

    public R1FrameLayout(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public R1FrameLayout(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public void setOnDisabledStateClickListener(OnClickListener listener) {
        mOnDisabledStateClickListener = listener;
    }

    public void setOnDisabledLongClickListener(OnLongClickListener listener) {
        mOnDisabledStateLongClickListener = listener;
    }

    /**
     * This method allows to intercept
     * touch screen motion events in disabled state.
     *
     * @see android.view.View#setEnabled(boolean)
     */
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!isEnabled()) {
            mGestureDetector.onTouchEvent(event);
            return true;
        }
        return super.onTouchEvent(event);
    }
}
