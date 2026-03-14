/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.navigationbar.draganddrop;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import com.android.systemui.R;
import com.android.systemui.service.navigationbar.apps.model.AppItem;


/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public final class NavBarItemView extends RelativeLayout {
    @AppItem.AppState
    private int mCurrentState = AppItem.NORMAL;

    public NavBarItemView(Context context) {
        super(context);
    }

    public NavBarItemView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public NavBarItemView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public int getState() {
        return mCurrentState;
    }

    public final void updateState(@AppItem.AppState int state) {
        mCurrentState = state;
    }

    public final Drawable getImageDrawable() {
        ImageView iconImageView = findViewById(R.id.item_icon);
        return iconImageView != null ? iconImageView.getDrawable() : null;
    }
}
