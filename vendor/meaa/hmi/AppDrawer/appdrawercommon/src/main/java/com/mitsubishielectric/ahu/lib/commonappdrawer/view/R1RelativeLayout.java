/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.commonappdrawer.view;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.RelativeLayout;

import com.mitsubishielectric.ahu.lib.commonappdrawer.utils.AudioManager;


/**
 * Created by Yelyzaveta Arkhypska (yelyzaveta.arkhypska@globallogic.com)
 * <p>
 * This class adds to {@link RelativeLayout} the ability to have
 * {@link android.view.View.OnClickListener} for disabled state.
 * In disabled state when view is pushed plays rejection tone and after that
 * performs click listener for disabled state.
 */
public class R1RelativeLayout extends RelativeLayout {
    /**
     * This is an {@link OnClickListener}
     * for disabled state of this view.
     *
     * @see View#setEnabled(boolean)
     */
    private OnClickListener mOnDisabledStateClickListener;

    public R1RelativeLayout(@NonNull Context context) {
        super(context);
    }

    public R1RelativeLayout(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public R1RelativeLayout(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public void setOnDisabledStateClickListener(OnClickListener listener) {
        mOnDisabledStateClickListener = listener;
    }

    /**
     * This method allows to intercept
     * touch screen motion events in disabled state.
     *
     * @see View#setEnabled(boolean)
     */
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!isEnabled()) {
            if (event.getActionMasked() == MotionEvent.ACTION_UP) {
                AudioManager.getInstance().playRejectionTone(R1RelativeLayout.class.getSimpleName());
                if (mOnDisabledStateClickListener != null) {
                    mOnDisabledStateClickListener.onClick(this);
                }
            }
            return true;
        }
        return super.onTouchEvent(event);
    }
}

