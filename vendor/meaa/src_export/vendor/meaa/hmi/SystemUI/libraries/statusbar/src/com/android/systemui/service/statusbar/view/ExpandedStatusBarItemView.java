/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.view;

import android.content.Context;
import androidx.annotation.FloatRange;
import androidx.annotation.Nullable;
import android.util.AttributeSet;
import android.widget.ImageView;
import android.widget.LinearLayout;

import com.android.systemui.R;

/**
 * Created by Andrii Dyptan (andrii.dyptan@globallogic.com)
 *
 * This view used to display items in Expanded panel
 *
 */

public final class ExpandedStatusBarItemView extends LinearLayout {
    private ImageView mAppIcon;

    public ExpandedStatusBarItemView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public ExpandedStatusBarItemView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();
        mAppIcon = findViewById(R.id.item_icon);
    }

    @Nullable
    public ImageView getAppIcon() {
        return mAppIcon;
    }
}
