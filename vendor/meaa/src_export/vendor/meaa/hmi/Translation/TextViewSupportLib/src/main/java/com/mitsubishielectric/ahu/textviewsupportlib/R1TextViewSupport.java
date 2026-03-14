/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.textviewsupportlib;

import android.graphics.Canvas;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
interface R1TextViewSupport {

    /**
     * This is called before {@link android.support.v7.widget.AppCompatTextView#onDraw(Canvas)}
     *
     * See overview {@link android.support.v7.widget.AppCompatTextView#onDraw(Canvas)}
     */
    default void onPreDraw(Canvas canvas) {
    }

    /**
     * This is called after {@link android.support.v7.widget.AppCompatTextView#onDraw(Canvas)}
     *
     * See overview {@link android.support.v7.widget.AppCompatTextView#onDraw(Canvas)}
     */
    default void onPostDraw(Canvas canvas) {
    }

    /**
     * This is called during layout when the size of this view has changed.
     *
     * See overview {@link android.view.View#onSizeChanged(int, int, int, int)}
     *
     */
    default void onSizeChangedSupport(int w, int h, int oldw, int oldh) {
    }

    /**
     * Set stringId to bind common string resource with R1 views
     *
     * @param value {@link StringConst}
     */
    default void setStringId(String value) {
    }
}
