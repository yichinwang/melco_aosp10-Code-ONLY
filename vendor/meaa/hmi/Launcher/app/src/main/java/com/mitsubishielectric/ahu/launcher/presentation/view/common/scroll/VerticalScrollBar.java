/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.common.scroll;

import android.content.Context;
import android.graphics.Canvas;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.widget.SeekBar;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com> on 10/03/20.
 *
 * Implementation of the SeekBar rotated by -90
 * with a scale of 0 to 100
 */

public class VerticalScrollBar extends SeekBar {
    /**
     * The angle by which the SeekBar view should be rotated.
     */
    private static final int ROTATION_ANGLE = -90;

    /**
     * A change listener registering start and stop of tracking. Need an own listener because the listener in SeekBar
     * is private.
     */
    private OnSeekBarChangeListener mOnSeekBarChangeListener;
    private int mRange;
    private int mOffset;

    /**
     * Standard constructor to be implemented for all views.
     *
     * @param context The Context the view is running in, through which it can access the current theme, resources, etc.
     * @see android.view.View#View(Context)
     */
    public VerticalScrollBar(final Context context) {
        super(context);
    }

    /**
     * Standard constructor to be implemented for all views.
     *
     * @param context The Context the view is running in, through which it can access the current theme, resources, etc.
     * @param attrs   The attributes of the XML tag that is inflating the view.
     * @see android.view.View#View(Context, AttributeSet)
     */
    public VerticalScrollBar(final Context context, final AttributeSet attrs) {
        super(context, attrs);
    }

    /**
     * Standard constructor to be implemented for all views.
     *
     * @param context  The Context the view is running in, through which it can access the current theme, resources, etc.
     * @param attrs    The attributes of the XML tag that is inflating the view.
     * @param defStyle An attribute in the current theme that contains a reference to a style resource that supplies default
     *                 values for the view. Can be 0 to not look for defaults.
     * @see android.view.View#View(Context, AttributeSet, int)
     */
    public VerticalScrollBar(final Context context, final AttributeSet attrs, final int defStyle) {
        super(context, attrs, defStyle);
    }

    @Override
    protected final void onSizeChanged(final int width, final int height, final int oldWidth, final int oldHeight) {
        super.onSizeChanged(height, width, oldHeight, oldWidth);
    }

    @Override
    protected final synchronized void onMeasure(final int widthMeasureSpec, final int heightMeasureSpec) {
        super.onMeasure(heightMeasureSpec, widthMeasureSpec);
        setMeasuredDimension(getMeasuredHeight(), getMeasuredWidth());
    }

    @Override
    protected final void onDraw(final Canvas c) {
        c.rotate(ROTATION_ANGLE);
        c.translate(-getHeight(), 0);

        super.onDraw(c);
    }

    @Override
    public final void setOnSeekBarChangeListener(final OnSeekBarChangeListener listener) {
        mOnSeekBarChangeListener = listener;
    }

    @Override
    public final boolean onTouchEvent(final MotionEvent event) {
        if (!isEnabled()) {
            return false;
        }

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                if (mOnSeekBarChangeListener != null) {
                    mOnSeekBarChangeListener.onStartTrackingTouch(this);
                }
                break;

            case MotionEvent.ACTION_MOVE:
                final int y = (int) event.getY();
                final int height = getHeight();
                final int paddingTop = getPaddingTop();
                final int paddingBottom = getPaddingBottom();
                final int availableHeight = height - paddingTop - paddingBottom;
                final int max = getMax();
                int progress;

                if (y > height - paddingBottom) {
                    progress = 0;
                } else if (y < paddingTop) {
                    progress = max;
                } else {
                    progress = max - (int) ((y - paddingTop) / (double) availableHeight * max);
                }

                setProgressInternally(progress, true);
                break;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (mOnSeekBarChangeListener != null) {
                    mOnSeekBarChangeListener.onStopTrackingTouch(this);
                }
                break;

            default:
                break;
        }

        return true;
    }

    /**
     * Set the progress by the user. (Unfortunately, Seekbar.setProgressInternally(int, boolean) is not accessible)
     *
     * @param progress the progress.
     * @param fromUser flag indicating if the change was done by the user.
     */
    private void setProgressInternally(final int progress, final boolean fromUser) {
        if (progress != getProgress()) {
            super.setProgress(progress);
            if (mOnSeekBarChangeListener != null) {
                mOnSeekBarChangeListener.onProgressChanged(this, progress, fromUser);
            }
            onSizeChanged(getWidth(), getHeight(), 0, 0);
        }
    }

    @Override
    public final void setProgress(final int progress) {
        setProgressInternally(progress, false);
    }

    public void setParameters(int range, int offset) {
        if (mRange != range || mOffset != offset) {
            mRange = range;
            mOffset = offset;
            calculateProgress();
        }
    }

    public void setOffset(int offset) {
        if (mOffset != offset) {
            mOffset = offset;
            calculateProgress();
        }
    }

    private void calculateProgress() {
        final int max = getMax();
        final int progress = (int) (max - (max * ((double) mOffset / mRange)));

        setProgress(progress);
    }

    @Override
    public synchronized void setMin(int min) {
        //Prevents changing value
    }

    @Override
    public synchronized void setMax(int max) {
        //Prevents changing value
    }
}
