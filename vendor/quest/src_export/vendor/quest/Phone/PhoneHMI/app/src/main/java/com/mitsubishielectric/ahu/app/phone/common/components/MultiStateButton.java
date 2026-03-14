/**
 * @file      MultiStateButton.java
 * @brief     MultiStateButton class provides an interface to create Multi State Buttons
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Nimitha
 */

package com.mitsubishielectric.ahu.app.phone.common.components;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief MultiStateButton class provides an interface to create Multi State Buttons.
 */
public class MultiStateButton extends LinearLayout implements View.OnClickListener {

    /**
     * Constant for storing style attribute value zero.
     */
    public static final int ATTRIBUTE_STYLE_ZERO = 0;

    /**
     * Constant for storing drawable extra space value one.
     */
    public static final int EXTRA_SPACE_ONE = 1;

    /**
     * Denote attribute value.
     */
    private int[] mAttributeValue;

    /**
     * Click listener for button click.
     */
    private OnClickListener mOnClickListener;

    /**
     * Image view object.
     */
    private ImageView mImgView;

    /**
     * Drawable object to hold background image.
     */
    private Drawable mBackgroundDrawable;

    /**
     * @brief Method invokes when view is created.
     * @param context : Application Context.
     */
    public MultiStateButton(Context context) {
        super(context);
        init(context);
    }

    /**
     * @brief Method invokes when view is created.
     * @param context : Application Context.
     * @param attrs : AttributeSet
     */
    public MultiStateButton(Context context, AttributeSet attrs) {
        super(context, attrs);
        TraceLog.entryLog();
        TypedArray typedArray = context.getTheme().obtainStyledAttributes(
                attrs, R.styleable.ThreeStateDrawable, ATTRIBUTE_STYLE_ZERO,
                ATTRIBUTE_STYLE_ZERO);
        if (typedArray != null) {
            try {
                mBackgroundDrawable = typedArray.getDrawable(
                        R.styleable.ThreeStateDrawable_drawableImage);
            } finally {
                typedArray.recycle();
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "typedArray is null");
        }

        TraceLog.exitLog();
        init(context);
    }

    /**
     * @brief Method invokes when view is created.
     * @param context : Application Context.
     * @param attrs : AttributeSet, additional information/attribute for button.
     * @param defStyle : Default button style.
     */
    public MultiStateButton(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        init(context);
    }

    /**
     * @brief Method invokes when state is changed.
     * @param extraSpace : Integer to denote extra space required.
     * @return int : States.
     */
    @Override
    public int[] onCreateDrawableState(int extraSpace) {
        TraceLog.entryLog();
        int[] drawableState = super.onCreateDrawableState(extraSpace + EXTRA_SPACE_ONE);

        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "extraSpace" + extraSpace);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mAttributeValue : " + mAttributeValue);
        if (mAttributeValue != null) {
            mergeDrawableStates(drawableState, mAttributeValue);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mAttributeValue is null");
        }
        mImgView.setImageState(drawableState, true);
        TraceLog.exitLog();
        return drawableState;
    }

    /**
     * @brief Create the text and image components for layout.
     * @param context : Application context.
     */
    private void init(Context context) {
        TraceLog.entryLog();
        setOrientation(LinearLayout.VERTICAL);
        mImgView = new ImageView(context);
        this.addView(mImgView);
        if (mBackgroundDrawable != null) {
            mImgView.setImageDrawable(mBackgroundDrawable);
        }
        TraceLog.exitLog();
        super.setOnClickListener(this);
    }

    /**
     * @brief Method used to get the drawable object of background image.
     * @return Drawable : Return the drawable object.
     */
    public Drawable getDrawableImage() {
        return mBackgroundDrawable;
    }

    /**
     * @brief Method used to set the drawable object of background image.
     * @param drawable : Drawable object of background image.
     */
    public void setDrawableImage(Drawable drawable) {
        TraceLog.entryLog();
        mBackgroundDrawable = drawable;
        if (mBackgroundDrawable != null && mImgView != null) {
            mImgView.setImageDrawable(mBackgroundDrawable);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mBackgroundDrawable or "
                    + "mImgView is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get custom attribute of button.
     * @return int[] : Return custom state.
     */
    public int[] getCustomAttribute() {
        return mAttributeValue.clone();
    }

    /**
     * @brief Method used to set custom attribute of button.
     * @param customAttribute : Contains custom attribute value.
     */
    public void setCustomAttribute(int[] customAttribute) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, ">>> state : " + customAttribute);
        if (customAttribute != null) {
            mAttributeValue = customAttribute.clone();
            refreshDrawableState();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to set the event listener for click functionality.
     * @param listener : instance of OnClickListener.
     */
    @Override
    public void setOnClickListener(OnClickListener listener) {
        TraceLog.entryLog();
        mOnClickListener = listener;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle click events.
     * @param view : Variable to hold the view object.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        setCustomAttribute(mAttributeValue);
        if (mOnClickListener != null) {
            mOnClickListener.onClick(view);
        }
        TraceLog.exitLog();
    }
}
