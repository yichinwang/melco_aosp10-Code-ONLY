/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package  com.mitsubishielectric.ahu.verticalscroll;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import androidx.annotation.NonNull;
import androidx.core.math.MathUtils;

import android.util.AttributeSet;
import android.view.MotionEvent;
import android.widget.SeekBar;

import com.mitsubishielectric.ahu.textviewsupportlib.R;

/**
 * Created by Andrii Dyptan (andrii.dyptan@globallogic.com)
 *
 * @brief Vertical ScrollBar implements scrollbar
 * This implementation of the SeekBar rotated by -90
 * with a scale of 0 to 100
 */

public class VerticalScrollBar extends SeekBar {
    /**
     * The angle by which the SeekBar view should be rotated.
     */
    private static final int ROTATION_ANGLE = -90;
    private static final int DEFAULT_SCROLLBAR_WIDTH = 8;

    /**
     * A change listener registrating start and stop of tracking. Need an own listener because the listener in SeekBar
     * is private.
     */
    private OnSeekBarChangeListener mOnSeekBarChangeListener;
    private LayerDrawable mThumb;
    private int mThumbHeight;
    private int mRange;
    private int mOffset;
    private int mExtent;
    private static final int SCROLL_BAR_THUMB_OFFSET = 0;
    private int mScrollBarWidth;

    /**
     * Standard constructor to be implemented for all views.
     *
     * @param context The Context the view is running in, through which it can access the current theme, resources, etc.
     * @see android.view.View#View(Context)
     */
    public VerticalScrollBar(final Context context) {
        super(context);
        init(context, null);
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
        init(context, attrs);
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
        init(context, attrs);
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
    protected final void onDraw(@NonNull final Canvas c) {
        c.rotate(ROTATION_ANGLE);
        c.translate(-getHeight(), 0);

        super.onDraw(c);
    }


    @Override
    public final void setOnSeekBarChangeListener(final OnSeekBarChangeListener listener) {
        mOnSeekBarChangeListener = listener;
    }

    @Override
    public final boolean onTouchEvent(@NonNull final MotionEvent event) {
        if (!isEnabled()) {
            return false;
        }

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                if (mOnSeekBarChangeListener != null) {
                    mOnSeekBarChangeListener.onStartTrackingTouch(this);
                }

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

    private void init(Context context, AttributeSet attrs) {
        Drawable thumbDrawable = getThumb();
        mThumb = new LayerDrawable(new Drawable[] {thumbDrawable});
        mScrollBarWidth = DEFAULT_SCROLLBAR_WIDTH;
        if (attrs != null) {
            TypedArray a = context.getTheme().obtainStyledAttributes(
                    attrs,
                    R.styleable.VerticalScrollBar,
                    0, 0);
            try {
                mScrollBarWidth = a.getInteger(R.styleable.VerticalScrollBar_scrollbar_width,
                        DEFAULT_SCROLLBAR_WIDTH);
            } finally {
                a.recycle();
            }
        }
    }

    /**
     * Set the progress by the user. (Unfortunately, Seekbar.setProgressInternally(int, boolean) is not accessible.)
     *
     * @param progress the progress.
     * @param fromUser flag indicating if the change was done by the user.
     */
    private void setProgressInternally(int progress, boolean fromUser) {
        if (progress != getProgress()) {
            progress = MathUtils.clamp(progress, getMin(), getMax());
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

    public void setParameters(int range, int offset, int extent) {
        if ((mRange != range || mOffset != offset) && extent != 0) {
            mRange = range;
            mOffset = offset;
            mExtent = extent;
            calculateProgress();
        }
    }

    private void calculateProgress() {
        final int max = getMax();
        int progress = (int) (max - (max * ((double) mOffset / (mRange - mExtent))));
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

    public void calculateThumbHeight(int recyclerViewHeight, int range) {
        if (recyclerViewHeight != 0 & range != 0 & getHeight() != 0) {
            int thumbHeight = (recyclerViewHeight * getHeight()) / range;
            if (thumbHeight > getHeight()) {
                thumbHeight = getHeight();
            }
            if (thumbHeight != mThumbHeight) {
                mThumbHeight = thumbHeight;

                mThumb.setLayerSize(0, thumbHeight, mScrollBarWidth);
                setThumb(mThumb);
                setThumbOffset(SCROLL_BAR_THUMB_OFFSET);
            }
            onSizeChanged(getWidth(), getHeight(), 0, 0);
        }
    }
}