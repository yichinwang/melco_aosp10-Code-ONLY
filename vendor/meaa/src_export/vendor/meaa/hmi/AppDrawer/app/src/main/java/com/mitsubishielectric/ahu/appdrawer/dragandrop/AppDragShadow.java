/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appdrawer.dragandrop;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import androidx.annotation.NonNull;
import android.graphics.Point;
import android.view.View;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 22.07.20
 */
public class AppDragShadow extends View.DragShadowBuilder {

    private static final int ACTIVE_ALPHA = 255;
    private static final int INACTIVE_ALPHA = 75;
    private static final float SCALE_FACTOR = 1.1F;

    private final Bitmap mBitmap;
    private boolean mStateDragged = true;

    public AppDragShadow(@NonNull View view) {
        super(view);
        mBitmap = createBitmapFromView(view);
    }

    @Override
    public void onProvideShadowMetrics(Point shadowSize, Point shadowTouchPoint) {
        View v = getView();
        final int width = (int) (v.getWidth() * SCALE_FACTOR);
        final int height = (int) (v.getHeight() * SCALE_FACTOR);
        shadowSize.set(width, height);
        shadowTouchPoint.set(width / 2, height / 2);
    }

    @Override
    public void onDrawShadow(Canvas canvas) {
        Paint paint;
        if (mStateDragged) {
            paint = updateAlpha(ACTIVE_ALPHA);
        } else {
            paint = updateAlpha(INACTIVE_ALPHA);
        }

        canvas.drawBitmap(mBitmap, 0, 0, paint);
    }

    private Bitmap createBitmapFromView(View v) {
        Bitmap bitmap = Bitmap.createBitmap((int)(v.getMeasuredWidth() * SCALE_FACTOR),
                (int) (v.getMeasuredHeight() * SCALE_FACTOR), Bitmap.Config.ARGB_8888);

        Canvas c = new Canvas(bitmap);
        c.scale(SCALE_FACTOR, SCALE_FACTOR);
        v.draw(c);

        return bitmap;
    }

    private Paint updateAlpha(int alpha) {
        Paint alphaPaint = new Paint();
        alphaPaint.setAlpha(alpha);

        return alphaPaint;
    }

    public void setDragShadowState(boolean stateDragged) {
        mStateDragged = stateDragged;
    }
}
