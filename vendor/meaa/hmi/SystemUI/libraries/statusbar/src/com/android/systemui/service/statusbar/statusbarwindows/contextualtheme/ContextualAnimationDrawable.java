/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.statusbarwindows.contextualtheme;

import android.graphics.drawable.AnimationDrawable;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import androidx.annotation.NonNull;

import java.lang.ref.WeakReference;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
final class ContextualAnimationDrawable extends AnimationDrawable {

    private boolean mFinished = false;
    private WeakReference<OnAnimationFinishedListener> mListener = new WeakReference<>(null);
    private final ContextualTheme mContextualTheme;

    /**
     * @param drawable        The frames data from animation will be copied into this instance.
     *                        The animation object will be unchanged.
     * @param contextualTheme the contextual theme
     */
    ContextualAnimationDrawable(AnimationDrawable drawable, ContextualTheme contextualTheme) {
        mContextualTheme = contextualTheme;
        for (int i = 0; i < drawable.getNumberOfFrames(); i++) {
            addFrame(drawable.getFrame(i), drawable.getDuration(i));
        }
        setOneShot(drawable.isOneShot());
    }

    /**
     * @return The registered animation listener, or null if none exists.
     */
    OnAnimationFinishedListener getAnimationFinishedListener() {
        return mListener == null ? null : mListener.get();
    }

    /**
     * Sets a listener that will be called when the last frame of the animation is rendered.
     * If the animation is continuous, the listener will be called repeatedly while the animation
     * is running.
     *
     * @param listener The listener to register.
     */
    void setAnimationFinishedListener(OnAnimationFinishedListener listener) {
        mListener = new WeakReference<>(listener);
    }

    /**
     * Indicates whether the animation has ever finished.
     */
    boolean isFinished() {
        return mFinished;
    }

    @Override
    public boolean selectDrawable(int index) {
        boolean result = super.selectDrawable(index);
        if (index != 0 && index == (getNumberOfFrames() - 1)) {
            if (!mFinished || !isOneShot()) {
                mFinished = true;
                if (mListener != null) {
                    OnAnimationFinishedListener listener = mListener.get();
                    if (listener != null) {
                        listener.onAnimationFinished(mContextualTheme);
                    }
                }
            }
        }
        return result;
    }

    interface OnAnimationFinishedListener {
        void onAnimationFinished(@NonNull ContextualTheme contextualTheme);
    }

    public final void recycle() {
        for (int i = 0; i < getNumberOfFrames(); ++i) {
            Drawable frame = getFrame(i);
            if (frame instanceof BitmapDrawable) {
                ((BitmapDrawable) frame).getBitmap().recycle();
            }
            frame.setCallback(null);
        }
        setCallback(null);
    }
}
