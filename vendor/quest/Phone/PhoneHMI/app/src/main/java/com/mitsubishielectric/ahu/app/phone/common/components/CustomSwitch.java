/**
 * @file        CustomSwitch.java
 * @brief       CustomSwitch class used to display custom switch component.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      M Ganesh.
 */

package com.mitsubishielectric.ahu.app.phone.common.components;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import androidx.appcompat.widget.SwitchCompat;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;


/**
 * @brief SwitchCompat class used to display the custom switch component.
 */
public final class CustomSwitch extends SwitchCompat {

    /**
     * Instance of Paint.
     */
    private final Paint mPaint = new Paint();

    /**
     * Variable to store the padding.
     */
    private int mPadding;

    /**
     * @brief Method invokes when view is created.
     *
     * @param context : Application Context.
     */
    public CustomSwitch(Context context) {
        super(context);
    }

    /**
     * @brief Method invokes when view is created.
     *
     * @param context : Application Context.
     * @param attrs   : AttributeSet
     */
    public CustomSwitch(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    /**
     * @brief Method invokes when view is created.
     *
     * @param context      : Application Context.
     * @param attrs        : AttributeSet , additional information/attribute for button.
     * @param defStyleAttr : Default button style.
     */
    public CustomSwitch(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    /**
     * @brief Method called when the view is attached to a window.
     */
    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();

        mPaint.setColor(Color.WHITE);
        mPaint.setStyle(Paint.Style.FILL);
        mPaint.setTextSize(getResources().getDimensionPixelSize(R.dimen.custom_switch_text_size));
        mPaint.setAntiAlias(true);
        mPadding = getResources().getDimensionPixelOffset(R.dimen.custom_switch_padding);
    }

    /**
     * @brief Method called when the view should render its content.
     *
     * @param canvas : Canvas on which the background will be drawn.
     */
    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int canvasPositionY = (int) ((canvas.getHeight() / PhoneHmiConstants.CUSTOM_SWITCH_INDEX_TWO)
                - (((double) mPaint.descent() + mPaint.ascent()) / PhoneHmiConstants
                .CUSTOM_SWITCH_INDEX_TWO));

        if (isChecked()) {
            canvas.drawText(PhoneUtilities.getResourceString(getContext(), PhoneStringConstants
                            .DndSettingsScreen.SWITCH_ON),
                    mPadding, canvasPositionY, mPaint);
        } else {
            String offText = PhoneUtilities.getResourceString(getContext(), PhoneStringConstants
                    .DndSettingsScreen.SWITCH_OFF);
            canvas.drawText(offText, (float) (getWidth()
                                - mPadding - (double) mPaint.measureText(offText)), canvasPositionY, mPaint);
        }
    }

}
