/**
 * @file      RadioButton.java
 * @brief     RadioButton class provides radio button view.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praveen Dewangan
 */

package com.mitsubishielectric.ahu.app.vehicle.common.components;

import android.content.Context;
import android.util.AttributeSet;

import androidx.appcompat.widget.AppCompatRadioButton;

/**
 * @brief RadioButton class provides radio button view.
 */
public class RadioButton extends AppCompatRadioButton {

    /**
     * @brief Constructor class
     * @param context : Pass the NumberPicker a context from calling Class.
     */
    public RadioButton(Context context) {
        super(context);
    }

    /**
     * @brief Constructor class
     * @param context : Pass the NumberPicker a context from calling Class.
     * @param attrs : Attributes for radio button
     */
    public RadioButton(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    /**
     * @brief Constructor class
     * @param context : Pass the NumberPicker a context from calling Class.
     * @param attrs : Attributes for radio button
     * @param defStyleAttr : Style attributes for constructor
     */
    public RadioButton(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

}
