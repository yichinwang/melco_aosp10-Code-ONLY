
/**
 * @file        FastScroller.java
 * @brief       This class creates a fast scroller for FastScrollRecyclerView.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Suhail KK
 */

package com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view;

import static java.lang.annotation.RetentionPolicy.SOURCE;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Point;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.os.Handler;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.ViewConfiguration;

import androidx.annotation.ColorInt;
import androidx.annotation.IntDef;
import androidx.annotation.Keep;
import androidx.interpolator.view.animation.FastOutLinearInInterpolator;
import androidx.interpolator.view.animation.LinearOutSlowInInterpolator;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.lib.commoncomponents.R;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;

import java.lang.annotation.Retention;

/**
 * @brief : This class creates a fast scroller for FastScrollRecyclerView.
 */
public class FastScroller {
    /**
     * Scrollbar scrubber height
     */
    public static final int SCROLLBAR_THUMB_HEIGHT = 48;
    /**
     * Default value for auto hide delay for fast Scroller
     */
    private static final int DEFAULT_AUTO_HIDE_DELAY = 1500;
    /**
     * Default color for fast scroll scrubber when it is in active
     */
    private static final int DEFAULT_INACTIVE_COLOR = 0x79000000;
    /**
     * Default style attribute value
     */
    private static final int DEFAULT_STYLE_ATTRIBUTE = 0;
    /**
     * Default color for fast scroll scrubber when it is active
     */
    private static final int DEFAULT_ACTIVE_COLOR = 0x79000000;
    /**
     * Default color for fast scroll scrubber when it is active
     */
    private static final int DEFAULT_TRACK_COLOR = 0x28000000;
    /**
     * Default color for fast scroll scrubber when it is active
     */
    private static final int DEFAULT_LETTER_POPUP_BG_COLOR = 0xff000000;
    /**
     * Default color for fast scroll scrubber when it is active
     */
    private static final int DEFAULT_LETTER_POPUP_TEXT_COLOR = 0xffffffff;
    /**
     * Default letter popup text size
     */
    private static final int DEFAULT_LETTER_POPUP_TEXT_SIZE = 44;
    /**
     * Default letter popup background size
     */
    private static final int DEFAULT_LETTER_POPUP_BG_SIZE = 88;
    /**
     * Letter popup visibility duration
     */
    private static final int DURATION_FOR_LETTER_POPUP_VISIBILITY = 200;
    /**
     *  Scrollbar scrubber width
     */
    private static final int SCROLLBAR_THUMB_WIDTH = 8;
    /**
     *  Scrollbar scrubber inset
     */
    private static final int SCROLLBAR_THUMB_INSET = -24;
    /**
     * Multiplier for Right to Left layout direction
     */
    private static final int LEFT_TO_RIGHT_MULTIPLIER = -1;
    /**
     * Multiplier for Left to right layout direction
     */
    private static final int RIGHT_TO_LEFT_MULTIPLIER = 1;
    /**
     * FastScroll RecyclerView on which the fast scroller will be drawn
     */
    private FastScrollRecyclerView mRecyclerView;
    /**
     * Fast scroller letter pop up
     */
    private FastScrollPopup mPopup;
    /**
     * Height for scroll scrubber
     */
    private int mThumbHeight;
    /**
     * Width for scroll scrubber
     */
    private int mThumbWidth;
    /**
     * For fast scroll thumb
     */
    private Paint mThumb;
    /**
     * For fast scroll track
     */
    private Paint mTrack;
    /**
     *For redraw the thumb in Scrollbar
     */
    private Rect mInvalidateRect = new Rect();
    /**
     * For keeping temporary values for redraw the thumb in Scrollbar
     */
    private Rect mInvalidateTmpRect = new Rect();
    /**
     * The inset is the buffer around which a point will still register as a click on the scrollbar
     */
    private int mTouchInset;

    /**
     * This is the offset from the top of the scrollbar when the user first starts touching.  To
       prevent jumping, this offset is applied as the user scrolls.
     */
    private int mTouchOffset;
    /**
     *The (x,y) co-ordinate of the scroll bar thumb.
     */
    private Point mThumbPosition = new Point(-1, -1);
    /**
     *The (x,y) co-ordinate of the thumb offset from the track.
     */
    private Point mOffset = new Point(DEFAULT_STYLE_ATTRIBUTE, DEFAULT_STYLE_ATTRIBUTE);
    /**
     *Flag to know whether user is scrolling the list using scrubber
     */
    private boolean mIsDragging;
    /**
     *Animation for Auto hiding the scrollbar
     */
    private Animator mAutoHideAnimator;
    /**
     *Flag for preventing concurrent animations.
     */
    private boolean mAnimatingShow;
    /**
     *Auto hide delay for fast Scroller
     */
    private int mAutoHideDelay;
    /**
     *Flag for auto hiding the scrollbar is required or not
     */
    private boolean mAutoHideEnabled;
    /**
     *For hiding the scroll bar after idle defined delay time.
     */
    private final Runnable mHideRunnable;
    /**
     *Fast scroll thumb color when it is active
     */
    private int mThumbActiveColor;
    /**
     *Fast scroll thumb color when it is inactive
     */
    private int mThumbInactiveColor;
    /**
     *Flag for checking the status of thumb, whether it is active or not.
     */
    private boolean mThumbInactiveState;
    /**
     * Distance in pixels a touch can wander before we think the user is scrolling
     */
    private int mTouchSlop;
    /**
     * Keep track of the y- co-ordinate of the scrubber during the scroll
     */
    private int mLastY;
    /**
     * Page count limit for FastScrollRecyclerView
     */
    private int mLetterPopupPageLimit;

    /**
     * recycle view scroll state
     */
    private int mScrollState;

    /**
     * handler
     */
    private Handler mHandler = new Handler();

    /**
     * Value to identify the thumb shape
     */
    private boolean mIsThumbRoundRect = false;

    @Retention(SOURCE)
    @IntDef({FastScrollerPopupPosition.ADJACENT, FastScrollerPopupPosition.CENTER})
    public @interface FastScrollerPopupPosition {
        int ADJACENT = 0;
        int CENTER = 1;
    }

    /**
     * runnable to rset recycle view state
     */
    private final Runnable mResetRecycleViewState = () -> {
        mScrollState = RecyclerView.SCROLL_STATE_IDLE;
    };

    /**
     * @brief : constructor for FastScroller
     * @param context : Context
     * @param recyclerView : FastScrollview object
     * @param attrs : fast scrollview attributes defined in xml
     */
    public FastScroller(Context context, FastScrollRecyclerView recyclerView, AttributeSet attrs) {

        Resources resources = context.getResources();

        mRecyclerView = recyclerView;
        mPopup = new FastScrollPopup(resources, recyclerView);

        mThumbHeight = Utils.toPixels(resources, SCROLLBAR_THUMB_HEIGHT);
        mThumbWidth = Utils.toPixels(resources, SCROLLBAR_THUMB_WIDTH);

        mTouchInset = Utils.toPixels(resources, SCROLLBAR_THUMB_INSET);

        mThumb = new Paint(Paint.ANTI_ALIAS_FLAG);
        mTrack = new Paint(Paint.ANTI_ALIAS_FLAG);

        int thumbShape = context.getResources().getInteger(hmi.common.resources
                .R.integer.integer_master_scroll_bar_slider_bg_corner_default);
        if (thumbShape == CommonControlConstants.CONST_ONE) {
            mIsThumbRoundRect = true;
        } else {
            mIsThumbRoundRect = false;
        }

        mTouchSlop = ViewConfiguration.get(context).getScaledTouchSlop();

        TypedArray typedArray = context.getTheme().obtainStyledAttributes(
                attrs, R.styleable.FastScrollRecyclerView, DEFAULT_STYLE_ATTRIBUTE, DEFAULT_STYLE_ATTRIBUTE);
        try {
            mAutoHideEnabled = typedArray.getBoolean(R.styleable.FastScrollRecyclerView_fastScrollAutoHide,
                    true);
            mAutoHideDelay = typedArray.getInteger(R.styleable.FastScrollRecyclerView_fastScrollAutoHideDelay,
                    DEFAULT_AUTO_HIDE_DELAY);
            mThumbInactiveState = typedArray.getBoolean(
                    R.styleable.FastScrollRecyclerView_fastScrollEnableThumbInactiveColor,  true);
            mThumbActiveColor = typedArray.getColor(R.styleable.FastScrollRecyclerView_fastScrollThumbColor,
                    DEFAULT_ACTIVE_COLOR);
            mThumbInactiveColor = typedArray.getColor(R.styleable.FastScrollRecyclerView_fastScrollThumbInactiveColor,
                    DEFAULT_INACTIVE_COLOR);

            int trackColor = typedArray.getColor(R.styleable.FastScrollRecyclerView_fastScrollTrackColor,
                    DEFAULT_TRACK_COLOR);


            trackColor = context.getResources().getColor(hmi.common.resources
                    .R.color.color_scroll_bar_slider_bg_active_bg_grad_start);
            mThumbInactiveColor = context.getResources().getColor(hmi.common.resources
                    .R.color.color_scroll_bar_slider_active_bg_grad_start);
            mThumbActiveColor = context.getResources().getColor(hmi.common.resources
                    .R.color.color_scroll_bar_slider_pressed_bg_grad_start);

            mTrack.setColor(trackColor);
            int popupBgColor = typedArray.getColor(R.styleable.FastScrollRecyclerView_fastScrollPopupBgColor,
                    context.getResources().getColor(hmi.common.resources
                            .R.color.color_master_background_quick_scroll));
            mPopup.setBgColor(popupBgColor);
            int popupTextColor = typedArray.getColor(R.styleable.FastScrollRecyclerView_fastScrollPopupTextColor,
                    context.getResources().getColor(hmi.common.resources
                            .R.color.color_master_foreground_active_1));
            mPopup.setTextColor(popupTextColor);
            mLetterPopupPageLimit = typedArray.getInteger(R.styleable
                            .FastScrollRecyclerView_fastScrollLetterPopupPageLimit,
                    FastScrollRecyclerView.DEFAULT_PAGE_LIMIT_FOR_LETTER_POPUP);
            mPopup.setLetterPopupPageLimit(mLetterPopupPageLimit);
            int popupTextSize = typedArray
                    .getDimensionPixelSize(R.styleable.FastScrollRecyclerView_fastScrollPopupTextSize,
                            Utils.toScreenPixels(resources, DEFAULT_LETTER_POPUP_TEXT_SIZE));
            mPopup.setTextSize(popupTextSize);
            int popupBackgroundSize = typedArray
                    .getDimensionPixelSize(R.styleable.FastScrollRecyclerView_fastScrollPopupBackgroundSize,
                            Utils.toPixels(resources, DEFAULT_LETTER_POPUP_BG_SIZE));
            @FastScrollerPopupPosition int popupPosition = typedArray.getInteger(
                    R.styleable.FastScrollRecyclerView_fastScrollPopupPosition, FastScrollerPopupPosition.ADJACENT);
            mThumb.setColor(mThumbInactiveState ? mThumbInactiveColor : mThumbActiveColor);
            boolean isLetterPopUpEnabled = typedArray.getBoolean(
                    R.styleable.FastScrollRecyclerView_fastScrollEnableLetterPopup, false);
            mPopup.setBackgroundSize(popupBackgroundSize);
            mPopup.setPopupPosition(popupPosition);
            mPopup.setLetterPopupEnabled(isLetterPopUpEnabled);

        } finally {
            typedArray.recycle();
        }

        mHideRunnable = () -> {
            if (!mIsDragging) {
                if (mAutoHideAnimator != null) {
                    mAutoHideAnimator.cancel();
                }
                mAutoHideAnimator = ObjectAnimator.ofInt(FastScroller.this, "offsetX",
                        (Utils.isRtl(mRecyclerView.getResources())
                                ? LEFT_TO_RIGHT_MULTIPLIER : RIGHT_TO_LEFT_MULTIPLIER) * mThumbWidth);
                mAutoHideAnimator.setInterpolator(new FastOutLinearInInterpolator());
                mAutoHideAnimator.setDuration(DURATION_FOR_LETTER_POPUP_VISIBILITY);
                mAutoHideAnimator.start();
            }
        };

        mRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {

            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                mScrollState = newState;
            }

            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                mScrollState = RecyclerView.SCROLL_STATE_DRAGGING;
                if (!mRecyclerView.isInEditMode()) {
                    show();
                }
                mHandler.removeCallbacks(mResetRecycleViewState);
                mHandler.postDelayed(mResetRecycleViewState, 5000);
            }
        });

        if (mAutoHideEnabled) {
            postAutoHideDelayed();
        }
    }

    /**
     * @brief : Setter for scrubber inactive color
     * @param thumbInactiveColor : color
     * @deprecated : deprecated method
     */
    @Deprecated
    public void setThumbInactiveColor(boolean thumbInactiveColor) {
        enableThumbInactiveColor(thumbInactiveColor);
    }

    /**
     * @brief : Set the inactive color of scrubber
     * @param color : int- color
     */
    public void setThumbInactiveColor(@ColorInt int color) {
        mThumbInactiveColor = color;
        enableThumbInactiveColor(true);
    }

    /**
     * @brief : Get the height of the scrubber
     * @return : int -scrubber height
     */
    public int getThumbHeight() {
        return mThumbHeight;
    }

    /**
     * @brief : Set thumb Height
     */
    public void setThumbHeight(int thumbHeight) {
        this.mThumbHeight = thumbHeight;
    }

    /**
     * @brief :fet the width of the scrubber
     * @return : int -scrubber width
     */
    public int getWidth() {
        return mThumbWidth;
    }

    /**
     * @brief : Is fast scroll scrubber is currently dragging or not
     * @return : boolean -fast scroll scrubber is running or not
     */
    public boolean isDragging() {
        return mIsDragging;
    }

    /**
     * @brief : Handles the touch event and determines whether to show the fast scroller (or updates it if
     *          it is already showing).
     * @param ev : Motion event
     * @param downX : X-Coordinate
     * @param downY : Y-Coordinate
     * @param lastY : Previous Y-Coordinate
     * @param stateChangeListener : fast scroll state change listener object
     */
    public void handleTouchEvent(MotionEvent ev, int downX, int downY, int lastY,
                                 OnFastScrollStateChangeListener stateChangeListener) {
        int action = ev.getAction();
        int y = (int) ev.getY();
        switch (action) {
            case MotionEvent.ACTION_DOWN:
                if (isNearPoint(downX, downY)) {
                    mTouchOffset = downY - mThumbPosition.y;
                }
                break;
            case MotionEvent.ACTION_MOVE:
                // Check if we should start scrolling
                if (!mIsDragging && isNearPoint(downX, downY) && Math.abs(y - downY) > mTouchSlop) {
                    mRecyclerView.getParent().requestDisallowInterceptTouchEvent(true);
                    mIsDragging = true;
                    mTouchOffset += (lastY - downY);
                    if (mRecyclerView.getPageCount() > mLetterPopupPageLimit) {
                        mPopup.animateVisibility(true);
                    } else {
                        mPopup.animateVisibilityToZero(true);
                    }
                    if (stateChangeListener != null) {
                        stateChangeListener.onFastScrollStart();
                    }
                    if (mThumbInactiveState) {
                        mThumb.setColor(mThumbActiveColor);
                    }
                }
                if (mIsDragging  && (mLastY == 0 || Math.abs(mLastY - y) >= mTouchSlop)) {
                    mLastY = y;
                    // Update the fastscroller section name at this touch position
                    int top = 0;
                    int bottom = mRecyclerView.getHeight() - mThumbHeight;
                    double boundedY = (float) Math.max(top, Math.min(bottom, y - mTouchOffset));
                    String sectionName = mRecyclerView.scrollToPositionAtProgress(
                            (boundedY - top) / (bottom - top));
                    if (mRecyclerView.getPageCount() > mLetterPopupPageLimit) {
                        if (sectionName != null) {
                            mPopup.setSectionName(sectionName);
                            mPopup.animateVisibility(!sectionName.isEmpty());
                        }
                    } else {
                        mPopup.animateVisibilityToZero(true);
                    }
                    mRecyclerView.invalidate(mPopup.updateFastScrollerBounds(mRecyclerView, mThumbPosition.y));
                }
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                mTouchOffset = 0;
                mLastY = 0;
                if (mIsDragging) {
                    mIsDragging = false;
                    if (mRecyclerView.getPageCount() > mLetterPopupPageLimit) {
                        mPopup.animateVisibility(false);
                    }
                    if (stateChangeListener != null) {
                        stateChangeListener.onFastScrollStop();
                    }
                }
                if (mThumbInactiveState) {
                    mThumb.setColor(mThumbInactiveColor);
                }
                break;
            default:
        }
    }

    /**
     * @brief : API to show letter popup
     * @param popupText : popup text
     */
    public void showLetterPopup(String popupText) {
        if (popupText != null && !popupText.isEmpty()) {
            mPopup.setSectionName(popupText);
            mPopup.animateVisibility(true);
            mRecyclerView.invalidate(mPopup.updateFastScrollerBounds(mRecyclerView, mThumbPosition.y));
        }
    }

    /**
     * @brief : API to Hide letter popup
     */
    public void hideLetterPopup() {
        mPopup.animateVisibility(false);
    }

    /**
     * @brief : Draw the Scroll bar track, scrubber and letter popup
     * @param canvas : canvas
     */
    public void draw(Canvas canvas) {
        //CACDF-118291 : checking recycle view state to avoid un necessery
        // draw of thumb if recycle view dont have any move
        if (mThumbPosition.x < 0 || mThumbPosition.y < 0
                || mScrollState == RecyclerView.SCROLL_STATE_IDLE) {
            return;
        }
        //Background
        canvas.drawRect(mThumbPosition.x + mOffset.x, mOffset.y, mThumbPosition.x + mOffset.x + mThumbWidth,
                mRecyclerView.getHeight() + mOffset.y, mTrack);

        //Handle
        if (mIsThumbRoundRect) {
            canvas.drawRoundRect(mThumbPosition.x + mOffset.x, mThumbPosition.y + mOffset.y,
                    mThumbPosition.x + mOffset.x + mThumbWidth,
                    mThumbPosition.y + mOffset.y + mThumbHeight, 5, 5, mThumb);
        } else {
            canvas.drawRect(mThumbPosition.x + mOffset.x, mThumbPosition.y + mOffset.y,
                    mThumbPosition.x + mOffset.x + mThumbWidth,
                    mThumbPosition.y + mOffset.y + mThumbHeight, mThumb);
        }
        //Popup
        if (mPopup.isLetterPopUpEnabled()) {
            mPopup.draw(canvas);
        }
    }

    /**
     * @brief : Returns whether the specified points are near the scroll bar bounds.
     */
    private boolean isNearPoint(int x, int y) {
        Rect mTmpRect = new Rect();
        mTmpRect.set(mThumbPosition.x, mThumbPosition.y, mThumbPosition.x + mThumbWidth,
                mThumbPosition.y + mThumbHeight);
        mTmpRect.inset(mTouchInset, mTouchInset);
        return mTmpRect.contains(x, y);
    }

    /**
     * @brief : Set the position of the scrubber
     * @param x : x co-ordinate
     * @param y : y co-ordinate
     */
    public void setThumbPosition(int x, int y) {
        if (mThumbPosition.x == x && mThumbPosition.y == y) {
            return;
        }
        // do not create new objects here, this is called quite often
        mInvalidateRect.set(mThumbPosition.x + mOffset.x, mOffset.y, mThumbPosition.x + mOffset.x + mThumbWidth,
                mRecyclerView.getHeight() + mOffset.y);
        mThumbPosition.set(x, y);
        mInvalidateTmpRect.set(mThumbPosition.x + mOffset.x, mOffset.y, mThumbPosition.x + mOffset.x + mThumbWidth,
                mRecyclerView.getHeight() + mOffset.y);
        mInvalidateRect.union(mInvalidateTmpRect);
        mRecyclerView.invalidate(mInvalidateRect);
    }

    /**
     * @brief : Set the offset of the scrubber
     * @param x : x-co-ordinate
     * @param y : y-co-ordinate
     */
    public void setOffset(int x, int y) {
        if (mOffset.x == x && mOffset.y == y) {
            return;
        }
        // do not create new objects here, this is called quite often
        mInvalidateRect.set(mThumbPosition.x + mOffset.x, mOffset.y, mThumbPosition.x + mOffset.x + mThumbWidth,
                mRecyclerView.getHeight() + mOffset.y);
        mOffset.set(x, y);
        mInvalidateTmpRect.set(mThumbPosition.x + mOffset.x, mOffset.y, mThumbPosition.x + mOffset.x + mThumbWidth,
                mRecyclerView.getHeight() + mOffset.y);
        mInvalidateRect.union(mInvalidateTmpRect);
        mRecyclerView.invalidate(mInvalidateRect);
    }

    /**
     * @brief : Setter for the popup alpha for animations
     * @param x offset
     */
    @Keep
    public void setOffsetX(int x) {
        setOffset(x, mOffset.y);
    }

    /**
     * @brief : Getter for the popup alpha for animations
     * @return : int - offset for x- co-ordinate
     */
    @Keep
    public int getOffsetX() {
        return mOffset.x;
    }

    /**
     * @brief : To show the scrollbar
     */
    public void show() {
        if (!mAnimatingShow) {
            if (mAutoHideAnimator != null) {
                mAutoHideAnimator.cancel();
            }
            mAutoHideAnimator = ObjectAnimator.ofInt(this, "offsetX", DEFAULT_STYLE_ATTRIBUTE);
            mAutoHideAnimator.setInterpolator(new LinearOutSlowInInterpolator());
            mAutoHideAnimator.setDuration(DURATION_FOR_LETTER_POPUP_VISIBILITY);
            mAutoHideAnimator.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationCancel(Animator animation) {
                    super.onAnimationCancel(animation);
                    mAnimatingShow = false;
                }

                @Override
                public void onAnimationEnd(Animator animation) {
                    super.onAnimationEnd(animation);
                    mAnimatingShow = false;
                }
            });
            mAnimatingShow = true;
            mAutoHideAnimator.start();
        }
        if (mAutoHideEnabled) {
            postAutoHideDelayed();
        } else {
            cancelAutoHide();
        }
    }

    /**
     * @brief : Handler for Auto hiding the scrollbar after defined time
     */
    protected void postAutoHideDelayed() {
        if (mRecyclerView != null) {
            cancelAutoHide();
            mRecyclerView.postDelayed(mHideRunnable, mAutoHideDelay);
        }
    }

    /**
     * @brief : Cancel the handler for Auto hiding the scrollbar after defined time
     */
    protected void cancelAutoHide() {
        if (mRecyclerView != null) {
            mRecyclerView.removeCallbacks(mHideRunnable);
        }
    }

    /**
     * @brief : Setter for scrubber color
     * @param color : color
     */
    public void setThumbColor(@ColorInt int color) {
        mThumbActiveColor = color;
        mThumb.setColor(color);
        mRecyclerView.invalidate(mInvalidateRect);
    }

    /**
     * Setter for scrollbar track color
     * @param color : color
     */
    public void setTrackColor(@ColorInt int color) {
        mTrack.setColor(color);
        mRecyclerView.invalidate(mInvalidateRect);
    }

    /**
     * @brief : Setter for letter popup background color for.
     * @param color : color
     */
    public void setPopupBgColor(@ColorInt int color) {
        mPopup.setBgColor(color);
    }

    /**
     * @brief : Setter for letter pop up text color
     * @param color : color
     */
    public void setPopupTextColor(@ColorInt int color) {
        mPopup.setTextColor(color);
    }

    /**
     * Setter for letter pop up background color
     * @param size : size
     */
    public void setPopupBackgroundSize(int size) {
        mPopup.setBackgroundSize(size);
    }

    /**
     * @brief : Setter for letter popup type face
     * @param typeface : property
     */
    public void setPopupTypeface(Typeface typeface) {
        mPopup.setTypeface(typeface);
    }

    /**
     * @brief : Setter for letter popup text size
     * @param size : size
     */
    public void setPopupTextSize(int size) {
        mPopup.setTextSize(size);
    }

    /**
     * @brief : Setter auto hide delay for scrollbar
     * @param hideDelay : hide delay
     */
    public void setAutoHideDelay(int hideDelay) {
        mAutoHideDelay = hideDelay;
        if (mAutoHideEnabled) {
            postAutoHideDelayed();
        }
    }

    /**
     * @brief : Setter for scrollbar auto hiding
     * @param autoHideEnabled : enabled
     */
    public void setAutoHideEnabled(boolean autoHideEnabled) {
        mAutoHideEnabled = autoHideEnabled;
        if (autoHideEnabled) {
            postAutoHideDelayed();
        } else {
            cancelAutoHide();
        }
    }

    /**
     * @brief : Setter for letter popup position
     * @param popupPosition : pop position
     */
    public void setPopupPosition(@FastScrollerPopupPosition int popupPosition) {
        mPopup.setPopupPosition(popupPosition);
    }

    /**
     * @brief : Setter for Scrubber inactive color
     * @param enableInactiveColor : color
     */
    public void enableThumbInactiveColor(boolean enableInactiveColor) {
        mThumbInactiveState = enableInactiveColor;
        mThumb.setColor(mThumbInactiveState ? mThumbInactiveColor : mThumbActiveColor);
    }

    /**
     * @brief : Setter for letter pop up page limit.
     * @param pageLimit : If total page in the list is > pageLimit, letter pop up will show.
     */
    public void setLetterPopupPageLimit(int pageLimit) {
        mLetterPopupPageLimit = pageLimit;
        mPopup.setLetterPopupPageLimit(pageLimit);
    }

    /**
     * @brief : Set Letter pop up enabled or not
     * @param letterPopupEnabled : true-Enable , false-Disable
     */
    public void setLetterPopupEnabled(boolean letterPopupEnabled) {
        mPopup.setLetterPopupEnabled(letterPopupEnabled);
    }
}
