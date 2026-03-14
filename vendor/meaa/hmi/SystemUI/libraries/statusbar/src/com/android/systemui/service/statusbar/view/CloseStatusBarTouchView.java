/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.view;

import android.content.Context;
import android.content.Intent;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import static com.android.systemui.service.statusbar.StatusBarStateManager.
        Constants.COLLAPSE_EXPANDED_BAR_ACTION;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com) on 08.06.2021
 */

public class CloseStatusBarTouchView extends View {
    public CloseStatusBarTouchView(@NonNull Context context) {
        super(context);
    }

    public CloseStatusBarTouchView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public CloseStatusBarTouchView(@NonNull Context context, @Nullable AttributeSet attrs,
                                   int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public CloseStatusBarTouchView(@NonNull Context context, @Nullable AttributeSet attrs,
                                   int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (MotionEvent.ACTION_DOWN == event.getAction()) {
            LocalBroadcastManager.getInstance(getContext())
                    .sendBroadcast(new Intent(COLLAPSE_EXPANDED_BAR_ACTION));
        }
        return false;
    }
}