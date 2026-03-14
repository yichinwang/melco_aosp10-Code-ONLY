/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.view;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Point;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import androidx.annotation.NonNull;
import android.util.TypedValue;
import android.view.View;

import com.android.systemui.R;
import com.android.systemui.service.statusbar.utils.GraphicUtils;

/**
 * Created by Andrii Dyptan (andrii.dyptan@globallogic.com)
 * <p>
 * Creates the view shadow with defined scale factor
 * See: R.dimen.status_bar_item_drag_shadow_scale_factor
 */

public class StatusBarItemDragShadow extends View.DragShadowBuilder {

    private final BitmapDrawable mShadow;
    private final int mShadowSize;

    public StatusBarItemDragShadow(@NonNull View v, @NonNull Drawable d) {
        super(v);

        Resources res = getView().getContext().getResources();

        TypedValue typedValue = new TypedValue();
        res.getValue(R.dimen.status_bar_item_drag_shadow_scale_factor, typedValue, true);

        double scaleFactor = typedValue.getFloat();
        int imageSize = res.getDimensionPixelSize(R.dimen.expanded_item_image_size)
                - res.getDimensionPixelSize(R.dimen.expanded_item_image_padding) * 2;

        mShadowSize = Math.toIntExact(Math.round(imageSize * scaleFactor));

        Bitmap bitmap = GraphicUtils.createBitmapFromDrawable(d, mShadowSize, mShadowSize);
        mShadow = new BitmapDrawable(res, bitmap);
        mShadow.setBounds(0, 0, mShadowSize, mShadowSize);
    }

    @Override
    public void onProvideShadowMetrics(Point size, Point touch) {
        size.set(mShadowSize, mShadowSize);
        touch.set(mShadowSize / 2, mShadowSize / 2);
    }

    @Override
    public void onDrawShadow(Canvas canvas) {
        mShadow.draw(canvas);
    }
}
