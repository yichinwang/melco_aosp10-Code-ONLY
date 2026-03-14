/**
 * @file        FastScrollPopup.java
 * @brief       This class is to create the letter pop up as part of FastScrollRecyclerView.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Suhail KK
 */

package com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view;

import android.animation.ObjectAnimator;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Handler;
import android.text.TextUtils;

import androidx.annotation.Keep;

import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;


/**
 * @brief : This class is to create the letter pop up as part of FastScrollRecyclerView
 */
public class FastScrollPopup {
    /**
     * Co-ordinate with axis 0
     */
    private static final int CO_ORDINATE_ORIGIN = 0;
    /**
     * Default Minimum duration for scrollbar
     */
    private static final int DEFAULT_MIN_DURATION_FOR_SCROLLBAR = 0;
    /**
     * Alpha value with FF
     */
    private static final int ALPHA = 255;
    /**
     * Default background color for letter popup
     */
    private static final  int DEFAULT_BACKGROUND_COLOR = 0xff000000;
    /**
     * Default letter popup text size
     */
    private static final int DEFAULT_LETTER_POPUP_TEXT_SIZE = 44;
    /**
     * Default letter popup background size
     */
    private static final int DEFAULT_LETTER_POPUP_BG_SIZE = 88;
    /**
     * Default letter popup background size
     */
    private static final int DEFAULT_LETTER_POPUP_MARGIN_LEFT = 44;
    /**
     * Default letter popup background size
     */
    private static final int DEFAULT_LETTER_POPUP_MARGIN_RIGHT = 44;
    /**
     * Default Alpha
     */
    private static final int DEFAULT_ALPHA = 88;
    /**
     * Letter popup visibility duration
     */
    private static final int DURATION_FOR_LETTER_POPUP_VISIBILITY_WHEN_VISIBLE = 200;
    /**
     * Letter popup visibility duration
     */
    private static final int DURATION_FOR_LETTER_POPUP_VISIBILITY = 150;
    /**
     * Letter popup visibility duration
     */
    private static final int LETTER_POP_UP_MARGIN = 200;
    /**
     * Transperent Alpha value
     */
    private static final float TRANSPERENT = 0F;
    /**
     * Transperent Alpha value
     */
    private static final float OPAQUE = 1F;
    /**
     * Instance of Handler to display the scroll bar
     */
    private static Handler sHandler = new Handler();
    /**
     * Fast scrollRecyclerView on which letter pop will be drawn and displayed
     */
    private FastScrollRecyclerView mRecyclerView;
    /**
     * Resources for drawing letter pop up
     */
    private Resources mRes;
    /**
     * Letter pop up background size
     */
    private int mBackgroundSize;

    /**
     *Path for letter pop up
     */
    private Path mBackgroundPath = new Path();
    /**
     * Letter pop up background rect
     */
    private RectF mBackgroundRect = new RectF();
    /**
     * Letter pop up background paint color
     */
    private Paint mBackgroundPaint;
    /**
     * Letter pop up background color
     */
    private int mBackgroundColor;
    /**
     * Letter pop up invalidator
     */
    private Rect mInvalidateRect = new Rect();
    /**
     * Letter popup temp rect
     */
    private Rect mTmpRect = new Rect(CO_ORDINATE_ORIGIN, CO_ORDINATE_ORIGIN,
            LETTER_POP_UP_MARGIN, LETTER_POP_UP_MARGIN);
    /**
     * The absolute bounds of the fast scroller bg
     */
    private Rect mBgBounds = new Rect();
    /**
     * Letter that should be shown on the letter popup
     */
    private String mSectionName;
    /**
     * Letter pop up text paint
     */
    private Paint mTextPaint;
    /**
     * Rect parameter for letter on the letter popup
     */
    private Rect mTextBounds = new Rect(12, -106, -95, CO_ORDINATE_ORIGIN);
    /**
     * Alpha for letter pop up color
     */
    private float mAlpha = 1;
    /**
     * For animating the letter popup
     */
    private ObjectAnimator mAlphaAnimator;
    /**
     * Flag for letter popup visibility
     */
    private boolean mVisible;
    /**
     * Page count limit for FastScrollRecyclerView
     */
    private int mLetterPopupPageLimit;
    /**
     * Letter pop up position
     */
    @FastScroller.FastScrollerPopupPosition private int mPosition;
    /**
     * Letter pop up enabled or not.True-Enabled,False otherwise
     */
    private boolean mLetterPopUpEnabled;

    /**
     * @brief Runnable to hide scrollbar visibility
     */
    private final Runnable mHideLetterPopupRunnable = () -> {
        animateVisibility(false);
    };


    /**
     *@brief : Constructor for FastScrollPopup
     * @param resources : Resources
     * @param recyclerView : fastScroll RecyclerView object
     */
    public FastScrollPopup(Resources resources, FastScrollRecyclerView recyclerView) {

        mRes = resources;

        mRecyclerView = recyclerView;

        mBackgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        mTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        mTextPaint.setAlpha(DEFAULT_ALPHA);
        mBackgroundColor = DEFAULT_BACKGROUND_COLOR;
        setTextSize(Utils.toScreenPixels(mRes, DEFAULT_LETTER_POPUP_TEXT_SIZE));
        setBackgroundSize(Utils.toPixels(mRes, DEFAULT_LETTER_POPUP_BG_SIZE));
    }

    /**
     * @brief : Set background color for latter pop up
     * @param color :int  color
     */
    public void setBgColor(int color) {
        mBackgroundColor = color;
        mBackgroundPaint.setColor(color);
        mRecyclerView.invalidate(mBgBounds);
    }

    /**
     * @brief : Set letter popup text color
     * @param color : color
     */
    public void setTextColor(int color) {
        mTextPaint.setColor(color);
        mRecyclerView.invalidate(mBgBounds);
    }

    /**
     * @brief : Set letter pop up text size
     * @param size :text size in pixel
     */
    public void setTextSize(int size) {
        mTextPaint.setTextSize(size);
        mRecyclerView.invalidate(mBgBounds);
    }

    /**
     * @brief Set background size in pixel
     * @param size : background size in pixel
     */
    public void setBackgroundSize(int size) {
        mBackgroundSize = size;
        mRecyclerView.invalidate(mBgBounds);
    }

    /**
     * @brief : Set type face
     * @param typeface : typeface
     */
    public void setTypeface(Typeface typeface) {
        mTextPaint.setTypeface(typeface);
        mRecyclerView.invalidate(mBgBounds);
    }

    /**
     * Animates the visibility of the fast scroller popup.
     * @param visible : true- animation is visible else otherwise
     */
    public void animateVisibility(boolean visible) {
        if (mVisible != visible) {
            mVisible = visible;
            if (mAlphaAnimator != null) {
                mAlphaAnimator.cancel();
            }
            mAlphaAnimator = ObjectAnimator.ofFloat(this, "alpha", visible ? OPAQUE : TRANSPERENT);
            mAlphaAnimator.setDuration(visible ? DURATION_FOR_LETTER_POPUP_VISIBILITY_WHEN_VISIBLE :
                    DURATION_FOR_LETTER_POPUP_VISIBILITY);
            mAlphaAnimator.start();
        }
    }

    /**
     * Animates the visibility without zero duration.
     * @param visible : true- animation is visible else otherwise
     */
    public void animateVisibilityToZero(boolean visible) {
        if (mVisible != visible) {
            mVisible = visible;
            if (mAlphaAnimator != null) {
                mAlphaAnimator.cancel();
            }
            mAlphaAnimator = ObjectAnimator.ofFloat(this, "alpha", visible ? OPAQUE : TRANSPERENT);
            if (visible) {
                mAlphaAnimator.setDuration(DEFAULT_MIN_DURATION_FOR_SCROLLBAR);
            }
            mAlphaAnimator.start();
        }
    }

    /**
     * @brief : Setter for the popup alpha for animations
     */
    @Keep
    public void setAlpha(float alpha) {
        mAlpha = alpha;
        mRecyclerView.invalidate(mBgBounds);
    }

    /**
     * @brief : Getter for the popup alpha for animations
     * @return : float - alpha value
     */
    @Keep
    public float getAlpha() {
        return mAlpha;
    }

    /**
     * @brief : Setter for letter popup position
     * @param position : int
     */
    public void setPopupPosition(@FastScroller.FastScrollerPopupPosition int position) {
        mPosition = position;
    }

    /**
     * @brief : Setter method for enabling and disabling the letter pop up
     * @param status : boolean -True-Letter pop up is enabled, False- Otherwise
     */
    public void setLetterPopupEnabled(boolean status) {
        mLetterPopUpEnabled = status;
    }

    /**
     * @brief : Getter method for letter pop up enabled/disabled status.
     * @return : boolean -True-Letter pop up is enabled, False- Otherwise
     */
    public boolean isLetterPopUpEnabled() {
        return mLetterPopUpEnabled;
    }

    /**
     * @brief : Getter for letter popup position
     * @return int: position
     */
    @FastScroller.FastScrollerPopupPosition
    public int getPopupPosition() {
        return mPosition;
    }

    /**
     * @brief : Draw letter popup on fastScrollRecyclerView
     * @param canvas : Canvas on which letter pop up will draw
     */
    public void draw(Canvas canvas) {
        if (isVisible() && mRecyclerView.getPageCount() > mLetterPopupPageLimit && mBgBounds
                .width() > 0) {
            // Draw the fast scroller popup
            final int  restoreCount = canvas.save();
            canvas.translate(mBgBounds.left, mBgBounds.top);
            mTmpRect.set(mBgBounds);
            mTmpRect.offsetTo(CO_ORDINATE_ORIGIN, CO_ORDINATE_ORIGIN);

            mBackgroundPath.reset();
            mBackgroundRect.set(mTmpRect);
            mBackgroundPath.addRect(mBackgroundRect, Path.Direction.CW);
            mBackgroundPaint.setAlpha((int) (Color.alpha(mBackgroundColor) * mAlpha));
            mTextPaint.setAlpha((int) (mAlpha * ALPHA));
            canvas.drawPath(mBackgroundPath, mBackgroundPaint);
            canvas.drawText(mSectionName, (mBgBounds.width() - DEFAULT_LETTER_POPUP_MARGIN_LEFT) / 2,
                    mBgBounds.height() - (mBgBounds.height() - DEFAULT_LETTER_POPUP_MARGIN_RIGHT) / 2,
                    mTextPaint);
            canvas.restoreToCount(restoreCount);
        }
    }

    /**
     * @brief : Set the letter on the letter popup
     * @param sectionName :Letter to show on letter popup
     */
    public void setSectionName(String sectionName) {
        if (mRecyclerView.getPageCount() > mLetterPopupPageLimit
                && !TextUtils.isEmpty(sectionName)) {
            if (Character.isDigit(sectionName.charAt(0))
                    || Character.isLetter(sectionName.charAt(0))) {
                mSectionName = sectionName.toUpperCase();
            } else {
                mSectionName = "!#;";
            }
            //mSectionName = sectionName;
            mTextPaint.getTextBounds(sectionName, CO_ORDINATE_ORIGIN, sectionName.length(), mTextBounds);
            // Update the width to use measureText since that is more accurate
            mTextBounds.right = (int) (mTextBounds.left);
        }
    }

    /**
     * @brief : Updates the bounds for the fast scroller.
     * @return : Rect - The invalidation rect for this update.
     */
    public Rect updateFastScrollerBounds(FastScrollRecyclerView recyclerView, int thumbOffsetY) {
        mInvalidateRect.set(mBgBounds);

        if (isVisible() && mRecyclerView.getPageCount() > mLetterPopupPageLimit) {
            // Calculate the dimensions and position of the fast scroller popup
            int edgePadding = recyclerView.getScrollBarWidth();
            int bgHeight = 120;
            int bgWidth = 120;
            if (mPosition == FastScroller.FastScrollerPopupPosition.CENTER) {
                mBgBounds.left = (recyclerView.getWidth() - bgWidth) / 2;
                mBgBounds.right = mBgBounds.left + bgWidth;
                mBgBounds.top = (recyclerView.getHeight() - bgHeight) / 2;
            } else {
                if (Utils.isRtl(mRes)) {
                    mBgBounds.left = (2 * recyclerView.getScrollBarWidth());
                    mBgBounds.right = mBgBounds.left + bgWidth;
                } else {
                    mBgBounds.right = recyclerView.getWidth() - (recyclerView.getScrollBarWidth() + 24);
                    mBgBounds.left = mBgBounds.right - bgWidth;
                }
                //mBgBounds.top = thumbOffsetY - bgHeight + recyclerView.getScrollBarThumbHeight();
                mBgBounds.top = ((thumbOffsetY + (recyclerView.getScrollBarThumbHeight() / 2)) - (bgHeight / 2));
                mBgBounds.top = Math.max(edgePadding, Math.min(mBgBounds.top,
                        recyclerView.getHeight() - edgePadding - bgHeight));
            }
            mBgBounds.bottom = mBgBounds.top + bgHeight;
        } else {
            mBgBounds.setEmpty();
        }

        // Combine the old and new fast scroller bounds to create the full invalidate rect
        mInvalidateRect.union(mBgBounds);
        return mInvalidateRect;
    }

    /**
     * @brief : Check is letter pop up visible or not
     * @return : boolean-visibility status
     */
    public boolean isVisible() {
        return (mAlpha > TRANSPERENT) && (!TextUtils.isEmpty(mSectionName));
    }

    /**
     * @brief : Setter for letter pop up page limit.
     * @param pageLimit : If total page in the list is > pageLimit, letter pop up will show.
     */
    public void setLetterPopupPageLimit(int pageLimit) {
        mLetterPopupPageLimit = pageLimit;
    }
}