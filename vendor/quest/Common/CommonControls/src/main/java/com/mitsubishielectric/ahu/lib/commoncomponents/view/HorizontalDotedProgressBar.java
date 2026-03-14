/**
 * @file HorizontalDotedProgressBar.java
 * @brief This class creates a horizontal progress bar
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author shanooj p p
 */

package com.mitsubishielectric.ahu.lib.commoncomponents.view;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.lib.commoncomponents.R;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;

@RemoteViews.RemoteView
public class HorizontalDotedProgressBar extends View {

    /**
     * Min number of dots in progressbar
     */
    private static final int MIN_COUNT = 1;

    /**
     * Defined number of dots in progressbar
     */
    private static final int DEF_COUNT = 5;

    /**
     * Max number of dots in progressbar
     */
    private static final int MAX_COUNT = 10;

    /**
     * Min timeout of animation in progressbar
     */
    private static final int MIN_TIMEOUT = 1000;

    /**
     * Defined timeout of animation in progressbar
     */
    private static final int DEF_TIMEOUT = 1000;

    /**
     * Max timeout of animation in progressbar
     */
    private static final int MAX_TIMEOUT = 3000;

    /**
     * Integer instance to store distance between neighbour dot centres
     */
    private int mDotStep = 50;

    /**
     * Number of dots in progressbar
     */
    private int mDotCount = DEF_COUNT;

    /**
     * Integer instance to keep actual dot radius
     */
    private int mDotRadius = 16;

    /**
     * Integer instance to hold Bounced Dot Radius
     */
    private int mBigDotRadius = 16;

    /**
     * Integer Instance to get identified in which position dot has to bounce
     */
    private int mDotPosition;

    /**
     * Timeout of animation in progressbar
     */
    private int mTimeout = DEF_TIMEOUT;

    /**
     * Animation status
     */
    private boolean mIsAnimationRunning = false;
    /**
     * Color of dots in progressbar
     */
    private int mDotColor;

    /**
     * Color of Highlighter dots in progressbar
     */
    private int mBigDotColor;

    /**
     * Paint object to draw circle.
     */
    private  Paint mPaint;

    /**
     * @brief : Constructor
     * @param context Context
     */
    public HorizontalDotedProgressBar(Context context) {
        super(context);
        initDotSize();
    }

    /**
     * @brief : Constructor
     * @param context : context
     * @param attrs : Attributes
     */
    public HorizontalDotedProgressBar(Context context, AttributeSet attrs) {
        super(context, attrs);
        initDotSize();
        applyAttrs(context, attrs);
    }

    /**
     * @brief : Constructor
     * @param context : context
     * @param attrs : Attributes
     * @param defStyleAttr : Attributes
     */
    public HorizontalDotedProgressBar(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initDotSize();
        applyAttrs(context, attrs);
    }

    /**
     * @brief : Method to initialize the dot size
     */
    private void initDotSize() {
        final double scale = getResources().getDisplayMetrics().density;
        mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        mDotStep = (int) (mDotStep * scale);
        mDotRadius = (int) (mDotRadius * scale);
        mBigDotRadius = (int) (mBigDotRadius * scale);
        mDotColor = getContext().getResources()
                .getColor(hmi.common.resources.R.color.color_master_loading_dot_indicator_1, null);
        mBigDotColor = getContext().getResources()
                .getColor(hmi.common.resources.R.color.color_master_loading_dot_indicator_2, null);
        Configuration config = getResources().getConfiguration();
        if (config.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL) {
            //in Right To Left layout
            mDotPosition = mDotCount - CommonControlConstants.CONST_ONE;
        }
    }

    /**
     * @brief : Method to apply the attributes
     */
    private void applyAttrs(Context context, AttributeSet attrs) {
        TypedArray typedArray = context.getTheme().obtainStyledAttributes(
                attrs, R.styleable.HorizontalDotedProgressBar, 0, 0);

        try {
            mDotColor = typedArray.getColor(R.styleable.HorizontalDotedProgressBar_dotColor, mDotColor);
            mBigDotColor = typedArray.getColor(R.styleable.HorizontalDotedProgressBar_highlighterDotColor,
                    mBigDotColor);
            mDotCount = typedArray.getInteger(R.styleable.HorizontalDotedProgressBar_dotCount, mDotCount);
            mDotCount = Math.min(Math.max(mDotCount, MIN_COUNT), MAX_COUNT);
            mTimeout = typedArray.getInteger(R.styleable.HorizontalDotedProgressBar_animationTimeout, mTimeout);
            mTimeout = Math.min(Math.max(mTimeout, MIN_TIMEOUT), MAX_TIMEOUT);
        } finally {
            typedArray.recycle();
        }
    }

    /**
     * @brief : Method to draw your customized dot on the canvas
     */
    @Override
    protected void onDraw(Canvas canvas) {
        if (mIsAnimationRunning) {
            mPaint.setColor(mDotColor);
            createDots(canvas, mPaint);
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        startAnimation();
    }

    /**
     * @param canvas : canvas to draw dots
     * @param paint  : paint object to draw
     * @brief : Method to draw your customized dot on the canvas
     */
    private void createDots(Canvas canvas, Paint paint) {
        int radius;
        for (int i = 0; i < mDotCount; i++) {
            if (i == mDotPosition) {
                paint.setColor(mBigDotColor);
            } else {
                paint.setColor(mDotColor);
            }
            radius = (i == mDotPosition) ? mBigDotRadius : mDotRadius;
            canvas.drawCircle(mDotStep / 2 + (i * mDotStep), mBigDotRadius, radius, paint);
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);

        /**
         *MUST CALL THIS
         */
        setMeasuredDimension(mDotStep * mDotCount, mBigDotRadius * 2);
    }


    /**
     * @brief : Method to start animation on dots.
     */
    public void startAnimation() {
        if (!mIsAnimationRunning) {
            mIsAnimationRunning = true;
            Thread t1 = new Thread(new Runnable() {
                @Override
                public void run() {
                    if (mIsAnimationRunning) {
                        Configuration config = getResources().getConfiguration();
                        if (config.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL) {
                            //in Right To Left layout
                            --mDotPosition;
                            if (mDotPosition < CommonControlConstants.INDEX_ZERO) {
                                mDotPosition = mDotCount - CommonControlConstants.CONST_ONE;
                            }
                        } else {
                            ++mDotPosition;
                            if (mDotPosition >= mDotCount) {
                                mDotPosition = CommonControlConstants.INDEX_ZERO;
                            }
                        }
                        if (isAttachedToWindow()) {
                            invalidate();
                            postDelayed(this, mTimeout);
                        }
                    }
                }
            });
            t1.setPriority(Thread.MAX_PRIORITY);
            t1.start();
        }
    }

    public void stopAnimation() {
        mIsAnimationRunning = false;
    }

    /**
     * @brief : Method to set Progress.
     */
    public void setProgress(int progress) {
        if (progress < CommonControlConstants.INDEX_ZERO) {
            startAnimation();

        } else {
            if (progress > 100) {
                stopAnimation();
            }
        }
    }

    /**
     * @brief : Method to set Progress.
     */
    public void setProgress(int progress, boolean animate) {
        if (progress < 0) {
            startAnimation();
        } else {
            if (progress > 100) {
                stopAnimation();
            }
        }
    }
}