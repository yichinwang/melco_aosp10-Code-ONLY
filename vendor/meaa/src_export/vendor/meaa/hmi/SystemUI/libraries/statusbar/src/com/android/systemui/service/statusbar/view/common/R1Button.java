/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.view.common;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import com.android.systemui.service.statusbar.view.utils.AudioManager;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 *
 * Supports rejection tone for disabled state
 */
public final class R1Button extends com.mitsubishielectric.ahu.textviewsupportlib.R1Button {
    /**
     * This is an {@link android.view.View.OnClickListener}
     * for disabled state of this view.
     *
     * @see android.view.View#setEnabled(boolean)
     */
    private View.OnClickListener mOnDisabledStateClickListener;


    public R1Button(Context context) {
        super(context);
    }

    public R1Button(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public R1Button(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }


    public void setOnDisabledStateClickListener(View.OnClickListener listener) {
        mOnDisabledStateClickListener = listener;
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
            if (event.getActionMasked() == MotionEvent.ACTION_UP) {
                AudioManager.getInstance().playRejectionTone();
                if (mOnDisabledStateClickListener != null) {
                    mOnDisabledStateClickListener.onClick(this);
                }
            }
            return true;
        }
        return super.onTouchEvent(event);
    }
}
