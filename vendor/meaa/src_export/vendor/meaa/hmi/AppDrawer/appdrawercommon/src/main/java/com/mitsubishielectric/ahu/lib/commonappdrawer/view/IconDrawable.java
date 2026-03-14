/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.lib.commonappdrawer.view;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.drawable.Drawable;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public final class IconDrawable extends Drawable {
    private static final String LOG_TAG = IconDrawable.class.getSimpleName();

    private final Drawable mDrawable;
    private final int mWidth;
    private final int mHeight;

    /**
     * Wrapper of drawable based on {@link Drawable} to have
     * original drawable with fixed width and height
     *
     * @param drawable original drawable
     * @param width    width of wrapped drawable
     * @param height   height of wrapped drawable
     */
    public IconDrawable(@NonNull Drawable drawable, int width, int height) {
        mDrawable = drawable;
        mWidth = width;
        mHeight = height;
        GLog.d(LOG_TAG, "icnDrw=" + mDrawable + ",width=" + mWidth + ",height=" + mHeight);
    }

    @Override
    public void setBounds(int left, int top, int right, int bottom) {
        super.setBounds(left, top, right, bottom);
        mDrawable.setBounds(left, top, right, bottom);
    }

    @Override
    public void setAlpha(int alpha) {
        mDrawable.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter colorFilter) {
        mDrawable.setColorFilter(colorFilter);
    }

    @Override
    public int getOpacity() {
        return mDrawable.getOpacity();
    }

    @Override
    public void draw(Canvas canvas) {
        mDrawable.draw(canvas);
    }

    @Override
    public int getIntrinsicWidth() {
        return mWidth;
    }

    @Override
    public int getIntrinsicHeight() {
        return mHeight;
    }

    @Override
    protected boolean onLevelChange(int level) {
        return mDrawable.setLevel(level);
    }
}
