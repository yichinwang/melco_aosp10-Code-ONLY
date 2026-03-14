/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.lib.commonappdrawer.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.widget.LinearLayout;
import android.widget.RemoteViews;

import java.util.Calendar;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
@RemoteViews.RemoteView
public class R1LinearLayout extends LinearLayout {

    private static final int CLICK_DURATION_MS = 200;
    /**
     * This is an {@link OnClickListener}
     * for disabled state of this view.
     *
     * @see android.view.View#setEnabled(boolean)
     */
    private OnClickListener mOnDisabledStateClickListener;

    private long mStartClickTime;

    public R1LinearLayout(Context context) {
        super(context);
    }

    public R1LinearLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public R1LinearLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public R1LinearLayout(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    public final void setOnDisabledStateClickListener(OnClickListener listener) {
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
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN: {
                    mStartClickTime = Calendar.getInstance().getTimeInMillis();
                    return true;
                }
                case MotionEvent.ACTION_UP: {
                    long clickDuration = Calendar.getInstance().getTimeInMillis() - mStartClickTime;
                    if (clickDuration < CLICK_DURATION_MS) {
                        if (mOnDisabledStateClickListener != null) {
                            mOnDisabledStateClickListener.onClick(this);
                        }
                        return true;
                    }
                }
            }
        }
        return super.onTouchEvent(event);
    }
}

