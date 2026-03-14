/**
 * @file      INumberPicker.java
 * @brief     INumberPicker This class provides interfaces to NumberPicker class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praveen Dewangan
 */

package com.mitsubishielectric.ahu.app.vehicle.common.components;

import android.view.MotionEvent;

/**
 * @brief INumberPicker This class provides interface to NumberPicker class.
 */
public interface INumberPicker {

    /**
     * @brief To Listen the Click event of NumberPicker Button.
     */
    void onClick();

    /**
     * @brief Method to handle long click event
     * @param value : Item value.
     */
    void onLongClick(int value);

    /**
     * @brief Method to handle long click release event
     */
    void onLongClickRelease();

    /**
     * @brief Method for On touch listener.
     * @param event : View for touch to be listened .
     */
    void onTouch(MotionEvent event);


}
