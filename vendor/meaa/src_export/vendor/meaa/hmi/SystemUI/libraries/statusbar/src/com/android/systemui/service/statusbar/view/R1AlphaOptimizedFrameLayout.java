/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.view;

import android.content.Context;
import android.content.Intent;
import android.util.AttributeSet;
import android.view.MotionEvent;

import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.android.systemui.statusbar.AlphaOptimizedFrameLayout;

import static com.android.systemui.service.statusbar.StatusBarStateManager.Constants.COLLAPSE_EXPANDED_BAR_ACTION;

/**
 * Created by Stepan Tarasenko (stepan.tarasenko@globallogic.com)
 */
public class R1AlphaOptimizedFrameLayout extends AlphaOptimizedFrameLayout {

    private static final int CLICK_THRESHOLD = 200;

    public R1AlphaOptimizedFrameLayout(Context context) {
        super(context);
    }

    public R1AlphaOptimizedFrameLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public R1AlphaOptimizedFrameLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public R1AlphaOptimizedFrameLayout(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_UP:
                long duration = event.getEventTime() - event.getDownTime();
                if (event.getAction() == MotionEvent.ACTION_UP && duration < CLICK_THRESHOLD) {
                    LocalBroadcastManager.getInstance(getContext())
                            .sendBroadcast(new Intent(COLLAPSE_EXPANDED_BAR_ACTION));
                }
                super.dispatchTouchEvent(event);
        }
        return true;
    }
}
