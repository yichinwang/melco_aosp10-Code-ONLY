/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.manageshortcuts;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

/**
 * Created by Volodymyr Maifet (volodymyr.maifet@globallogic.com)
 */
public class DragShadow extends View.DragShadowBuilder {
    private static final int ACTIVE_ALPHA = 255;
    private static final int INACTIVE_ALPHA = 75;

    private final Bitmap mBitmap;
    private boolean mIsActive = true;

    public DragShadow(View view) {
        super(view);
        mBitmap = createBitmapFromView(view);
    }

    @Override
    public void onDrawShadow(Canvas canvas) {
        Paint paint = new Paint();
        paint.setAlpha(mIsActive ? ACTIVE_ALPHA : INACTIVE_ALPHA);
        canvas.drawBitmap(mBitmap, 0, 0, paint);
    }

    public void setDragShadowState(boolean isActive) {
        mIsActive = isActive;
    }

    private Bitmap createBitmapFromView(View v) {
        Bitmap bitmap = Bitmap.createBitmap(v.getMeasuredWidth(),
                v.getMeasuredHeight(), Bitmap.Config.ARGB_8888);

        Canvas c = new Canvas(bitmap);
        v.draw(c);

        return bitmap;
    }
}
