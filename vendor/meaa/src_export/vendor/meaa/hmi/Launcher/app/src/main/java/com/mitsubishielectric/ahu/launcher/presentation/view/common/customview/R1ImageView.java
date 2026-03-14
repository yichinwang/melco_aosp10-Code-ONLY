/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.common.customview;

import android.annotation.SuppressLint;
import android.content.Context;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.widget.ImageView;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.LauncherAudioManager;

/**
 * Created by Yelyzaveta Arkhypska (yelyzaveta.arkhypska@globallogic.com)
 * <p>
 * This class adds to {@link ImageView} the ability to have
 * {@link android.view.View.OnClickListener} for disabled state.
 * In disabled state when view is pushed plays rejection tone and after that
 * performs click listener for disabled state.
 */

@SuppressLint("AppCompatCustomView")
public class R1ImageView extends ImageView {

    /**
     * This is an {@link android.view.View.OnClickListener}
     * for disabled state of this view.
     *
     * @see android.view.View#setEnabled(boolean)
     */
    private OnClickListener mOnDisabledStateClickListener;

    public R1ImageView(@NonNull Context context) {
        super(context);
    }

    public R1ImageView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public R1ImageView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public void setOnDisabledStateClickListener(OnClickListener listener) {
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
                setPressed(false);
                LauncherAudioManager.getInstance().playRejectionTone();
                if (mOnDisabledStateClickListener != null) {
                    mOnDisabledStateClickListener.onClick(this);
                }
            }
            return true;
        }
        return super.onTouchEvent(event);
    }
}